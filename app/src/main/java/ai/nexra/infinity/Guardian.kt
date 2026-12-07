package ai.nexra.infinity
object Guardian {
    const val RESERVE = 1200L * 1024 * 1024
    const val MAX_MODEL = 5L * 1024 * 1024 * 1024
    fun canLoad(bytes: Long, available: Long, low: Boolean): Boolean =
        !low && bytes in 1..MAX_MODEL && available > bytes + RESERVE
    fun canImport(bytes: Long, free: Long): Boolean =
        bytes in 1..MAX_MODEL && free > bytes + 2L * 1024 * 1024 * 1024
}
