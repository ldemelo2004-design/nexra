package ai.nexra.infinity
object Guardian {
    const val RESERVE=1200L*1024*1024
    const val STORAGE_RESERVE=2L*1024*1024*1024
    // Installation capacity depends on free disk, not model parameter count.
    fun canImport(bytes:Long,free:Long):Boolean=bytes>0&&free>STORAGE_RESERVE&&bytes<free-STORAGE_RESERVE
    // Physical memory remains the admission constraint. Smaller contexts for big weights.
    fun canLoad(bytes:Long,available:Long,low:Boolean):Boolean=!low&&bytes>0&&available>RESERVE&&bytes<available-RESERVE
    fun context(bytes:Long,available:Long):Int=when{
        available-bytes>=2300L*1024*1024->4096
        available-bytes>=1600L*1024*1024->3072
        else->2048
    }
    fun outputLimit(context:Int)=if(context>=4096)1024 else if(context>=3072)768 else 384
}
