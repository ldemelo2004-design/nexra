package ai.nexra.infinity

import android.content.Context
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.security.MessageDigest

/** Offline model payload, packaged and signed as part of the APK. */
object BundledModel {
    data class Manifest(val name:String,val hash:String,val bytes:Long,val parts:Int)
    fun manifest(context:Context):Manifest?{
        val raw=try{context.assets.open("offline/manifest.json").bufferedReader().use{it.readText()}}
        catch(_:FileNotFoundException){return null}
        val j=JSONObject(raw)
        val hash=j.getString("sha256")
        val count=j.getInt("parts")
        val bytes=j.getLong("bytes")
        require(hash.matches(Regex("[a-f0-9]{64}"))&&count in 1..32&&bytes in 1..2050000000L)
        return Manifest(j.getString("name"),hash,bytes,count)
    }
    suspend fun extract(context:Context,dir:File,manifest:Manifest,progress:(Long)->Unit):File {
        val dest=File(dir,"bundled-"+manifest.hash.take(16)+".gguf")
        val marker=File(dir,dest.name+".verified")
        if(dest.isFile&&dest.length()==manifest.bytes&&marker.isFile&&marker.readText()==manifest.hash)return dest
        val temp=File(dir,dest.name+".part")
        if(temp.exists())check(temp.delete()){"Não foi possível limpar instalação interrompida."}
        require(Guardian.canImport(manifest.bytes,dir.usableSpace)){"Espaço insuficiente para preparar a IA incluída. Libere aproximadamente "+(manifest.bytes/1048576+2048)+" MiB."}
        val digest=MessageDigest.getInstance("SHA-256")
        var total=0L
        try {
            temp.outputStream().use{out->
                val buffer=ByteArray(1024*1024)
                repeat(manifest.parts){i->
                    val asset="offline/part-"+i.toString().padStart(3,'0')+".gguf"
                    context.assets.open(asset).use{input->
                        while(true){
                            currentCoroutineContext().ensureActive()
                            val n=input.read(buffer)
                            if(n<0)break
                            total+=n
                            require(total<=manifest.bytes&&dir.usableSpace>2L*1024*1024*1024){"Limite de espaço atingido."}
                            digest.update(buffer,0,n);out.write(buffer,0,n)
                            if(total%(16L*1024*1024)==0L)progress(total)
                        }
                    }
                }
                out.fd.sync()
            }
            require(total==manifest.bytes){"Modelo incluído incompleto."}
            val actual=digest.digest().joinToString(""){"%02x".format(it.toInt() and 255)}
            require(actual==manifest.hash){"Falha de integridade do modelo incluído."}
            java.io.RandomAccessFile(temp,"r").use{val magic=ByteArray(4);it.readFully(magic);require(magic.contentEquals("GGUF".toByteArray()))}
            if(dest.exists())check(dest.delete())
            check(temp.renameTo(dest)){"Não foi possível finalizar a preparação local."}
            marker.writeText(manifest.hash)
            return dest
        }finally{temp.delete()}
    }
}
