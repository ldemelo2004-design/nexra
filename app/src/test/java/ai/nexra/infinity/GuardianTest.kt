package ai.nexra.infinity
import org.junit.Test
import org.junit.Assert.*
class GuardianTest {
    @Test fun refusesLowMemory() { assertFalse(Guardian.canLoad(1024,Long.MAX_VALUE,true)) }
    @Test fun refusesOversized() { assertFalse(Guardian.canLoad(Guardian.MAX_MODEL+1,Long.MAX_VALUE,false)) }
    @Test fun reserveRequired() { assertFalse(Guardian.canLoad(1024,Guardian.RESERVE+1024,false)) }
    @Test fun acceptsBudget() { assertTrue(Guardian.canLoad(1024,Guardian.RESERVE+1025,false)) }
    @Test fun refusesFullStorage() { assertFalse(Guardian.canImport(1024,1024)) }
}
