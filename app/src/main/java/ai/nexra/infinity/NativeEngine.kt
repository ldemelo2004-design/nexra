package ai.nexra.infinity
object NativeEngine {
    init { System.loadLibrary("nexra") }
    external fun generate(path: ByteArray, history: ByteArray, threads: Int, context: Int, limit: Int): ByteArray
    external fun cancel()
    external fun reset()
}
