package ai.nexra.infinity
import org.junit.Test
import org.junit.Assert.*
class GuardianTest {
    @Test fun refusesLowMemory(){assertFalse(Guardian.canLoad(1024,Long.MAX_VALUE,true))}
    @Test fun reservesMemory(){assertFalse(Guardian.canLoad(1024,Guardian.RESERVE+1024,false))}
    @Test fun acceptsBudget(){assertTrue(Guardian.canLoad(1024,Guardian.RESERVE+1025,false))}
    @Test fun storageIndependentFromRam(){assertTrue(Guardian.canImport(20L*1024*1024*1024,100L*1024*1024*1024))}
    @Test fun refusesFullStorage(){assertFalse(Guardian.canImport(1024,1024))}
    @Test fun reducesContext(){assertEquals(2048,Guardian.context(4000000000L,5500000000L))}
    @Test fun rejectsImpossibleLoad(){assertFalse(Guardian.canLoad(9000000000L,8000000000L,false))}
}
