package ai.nexra.infinity
import android.app.ActivityManager
import android.app.Service
import android.content.Intent
import android.os.*
import java.io.File
import java.util.concurrent.Executors

class InferenceService : Service() {
    private val executor = Executors.newSingleThreadExecutor()
    private var busy = false
    private var active = false
    private var generation = 0L
    private val main = Handler(Looper.getMainLooper())
    private val incoming = Messenger(Handler(Looper.getMainLooper()) { msg ->
        when(msg.what) {
            1 -> {
                val client = msg.replyTo
                if (busy) { reply(client, 3, "Motor ocupado."); return@Handler true }
                busy = true
                val request=++generation
                val path = msg.data.getString("path").orEmpty()
                val prompt = msg.data.getString("prompt").orEmpty()
                try {
                    val f = File(path).canonicalFile
                    require(f.parentFile == File(filesDir, "models").canonicalFile && f.isFile)
                    val mi = ActivityManager.MemoryInfo()
                    getSystemService(ActivityManager::class.java).getMemoryInfo(mi)
                    require(Guardian.canLoad(f.length(),mi.availMem,mi.lowMemory)) { "Memória disponível insuficiente. Feche outros apps ou importe um modelo menor." }
                    val context=Guardian.context(f.length(),mi.availMem)
                    val output=Guardian.outputLimit(context)
                    NativeEngine.reset()
                    active = true
                    main.postDelayed({if(active&&generation==request){NativeEngine.cancel();main.postDelayed({if(active&&generation==request)Process.killProcess(Process.myPid())},15000)}},15*60*1000L)
                    executor.execute {
                        try {
                            NativeEngine.progress = { bytes -> reply(client,5,bytes.toString(Charsets.UTF_8)) }
                            val response = NativeEngine.generate(f.path.toByteArray(),prompt.toByteArray(),Runtime.getRuntime().availableProcessors().coerceIn(1,4),context,output).toString(Charsets.UTF_8)
                            reply(client,2,response.ifBlank { "O modelo não produziu texto." })
                        } catch(e: Throwable) { reply(client,3,e.message ?: "Falha no motor.") }
                        finally { NativeEngine.progress=null; Handler(Looper.getMainLooper()).post { busy=false; active=false } }
                    }
                } catch(e: Throwable) { busy=false; active=false; reply(client,3,e.message ?: "Falha ao iniciar motor.") }
            }
            4 -> if(active) {val request=generation;NativeEngine.cancel();main.postDelayed({if(active&&generation==request)Process.killProcess(Process.myPid())},15000)}
        }
        true
    })
    private fun reply(client: Messenger?, code:Int, value:String) {
        try { client?.send(Message.obtain(null,code).apply { data=Bundle().apply { putString("text",value) } }) } catch(_: RemoteException) {}
    }
    override fun onBind(intent: Intent?): IBinder = incoming.binder
    override fun onDestroy() { if(active) NativeEngine.cancel(); executor.shutdown(); super.onDestroy() }
    override fun onTrimMemory(level:Int) { super.onTrimMemory(level); if((level == TRIM_MEMORY_RUNNING_CRITICAL || level == TRIM_MEMORY_COMPLETE) && active) NativeEngine.cancel() }
}
