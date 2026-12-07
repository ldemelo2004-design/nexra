package ai.nexra.infinity

import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.currentCoroutineContext
import java.io.File
import java.io.RandomAccessFile
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.security.MessageDigest

object ModelDownload {
    const val NAME = "Qwen3.5-4B Q4_K_M"
    const val SHA = "217002fa8008ef4fc6d548353a3aebef055a96e6ff8e0e2c0953ef8254a89c14"
    private const val URL_STRING = "https://huggingface.co/ggml-org/Qwen3.5-4B-GGUF/resolve/main/Qwen3.5-4B-Q4_K_M.gguf"
    private const val MAX = 3400000000L
    suspend fun install(dir:File, progress:(Long)->Unit):File {
        val dest=File(dir,"qwen35-4b-q4km.gguf")
        val partial=File(dir,"qwen35-4b-q4km.part")
        if(dest.isFile && hash(dest)==SHA)return dest
        require(dir.usableSpace>MAX-partial.length()+2L*1024*1024*1024){"Espaço insuficiente para o modelo e reserva."}
        if(partial.length()>MAX)partial.delete()
        var url=URL(URL_STRING)
        var connection:HttpsURLConnection?=null
        try {
            for(i in 0..7){
                currentCoroutineContext().ensureActive()
                require(url.protocol=="https"){"Redirecionamento inseguro."}
                val c=url.openConnection() as HttpsURLConnection
                connection=c
                c.instanceFollowRedirects=false;c.connectTimeout=20000;c.readTimeout=30000
                if(partial.length()>0)c.setRequestProperty("Range","bytes="+partial.length()+"-")
                val code=c.responseCode
                if(code in 300..399){
                    val location=c.getHeaderField("Location")?:error("Redirecionamento inválido.")
                    url=URL(url,location);c.disconnect();connection=null;continue
                }
                if(code==416 && partial.length()>0)break
                require(code==200||code==206){"Servidor retornou HTTP "+code}
                val start=if(code==206)partial.length() else 0L
                if(code==206)require(c.getHeaderField("Content-Range")?.startsWith("bytes "+start+"-")==true){"Intervalo inválido."}
                RandomAccessFile(partial,"rw").use { out ->
                    if(start==0L)out.setLength(0)
                    out.seek(start)
                    c.inputStream.use { input ->
                        val buffer=ByteArray(1024*1024)
                        var total=start;var last=0L
                        while(true){
                            currentCoroutineContext().ensureActive()
                            val n=input.read(buffer);if(n<0)break
                            total+=n
                            require(total<=MAX && dir.usableSpace>2L*1024*1024*1024){"Limite de espaço atingido."}
                            out.write(buffer,0,n)
                            if(total-last>=8L*1024*1024){progress(total);last=total}
                        }
                    }
                    out.fd.sync()
                }
                break
            }
        }finally{connection?.disconnect()}
        require(partial.isFile){"Download não concluído."}
        if(hash(partial)!=SHA){partial.delete();error("SHA-256 não corresponde. Baixe novamente.")}
        RandomAccessFile(partial,"r").use { val b=ByteArray(4);it.readFully(b);require(b.contentEquals("GGUF".toByteArray())) }
        if(dest.exists())check(dest.delete())
        check(partial.renameTo(dest)){"Não foi possível finalizar instalação."}
        return dest
    }
    private suspend fun hash(file:File):String{
        val md=MessageDigest.getInstance("SHA-256")
        file.inputStream().use{input->val b=ByteArray(1024*1024);while(true){currentCoroutineContext().ensureActive();val n=input.read(b);if(n<0)break;md.update(b,0,n)}}
        return md.digest().joinToString(""){ "%02x".format(it.toInt() and 255) }
    }
}
