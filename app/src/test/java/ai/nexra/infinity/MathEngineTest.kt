package ai.nexra.infinity
import org.junit.Assert.*
import org.junit.Test
class MathEngineTest {
    @Test fun precedence(){assertEquals("14",MathEngine.calculate("2+3*4"))}
    @Test fun decimal(){assertEquals("0.3",MathEngine.calculate("0.1+0.2"))}
    @Test fun grouping(){assertEquals("-10",MathEngine.calculate("-(2+3)*2"))}
    @Test(expected=ArithmeticException::class) fun rejectsDivisionByZero(){MathEngine.calculate("1/0")}
    @Test(expected=IllegalArgumentException::class) fun rejectsInvalid(){MathEngine.calculate("1;rm")}
}
