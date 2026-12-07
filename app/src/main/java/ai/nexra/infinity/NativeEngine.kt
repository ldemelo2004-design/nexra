package ai.nexra.infinity
object NativeEngine {
    init { System.loadLibrary("nexra") }
    var progress: ((ByteArray)->Unit)? = null
    fun onProgress(bytes: ByteArray) { progress?.invoke(bytes) }
    external fun generate(path: ByteArray, history: ByteArray, threads: Int, context: Int, limit: Int): ByteArray
    external fun cancel()
    external fun reset()
}
