package ai.nexra.infinity
import java.math.BigDecimal
import java.math.MathContext
object MathEngine {
    fun calculate(source:String):String{
        require(source.length in 1..300)
        val p=Parser(source)
        val result=p.expression()
        p.skip()
        require(p.pos==source.length){"Expressão inválida."}
        return result.stripTrailingZeros().toPlainString()
    }
    private class Parser(val s:String){
        var pos=0
        var depth=0
        private val mc=MathContext.DECIMAL128
        fun skip(){while(pos<s.length&&s[pos].isWhitespace())pos++}
        private fun eat(c:Char):Boolean{skip();return if(pos<s.length&&s[pos]==c){pos++;true}else false}
        fun expression():BigDecimal{
            require(++depth<=30){"Expressão profunda demais."}
            try{
                var x=term()
                while(true)x=when{eat('+')->x.add(term(),mc);eat('-')->x.subtract(term(),mc);else->return x}
            }finally{depth--}
        }
        private fun term():BigDecimal{
            var x=factor()
            while(true)x=when{eat('*')->x.multiply(factor(),mc);eat('/')->x.divide(factor(),mc);else->return x}
        }
        private fun factor():BigDecimal{
            require(++depth<=30){"Expressão profunda demais."}
            try{
                if(eat('+'))return factor()
                if(eat('-'))return factor().negate(mc)
                if(eat('(')){val v=expression();require(eat(')')){"Parêntese ausente."};return v}
                skip();val start=pos
                while(pos<s.length&&(s[pos].isDigit()||s[pos]=='.'))pos++
                require(pos>start){"Número esperado."}
                return BigDecimal(s.substring(start,pos),mc)
            }finally{depth--}
        }
    }
}
