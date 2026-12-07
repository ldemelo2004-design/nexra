package ai.nexra.infinity
import android.graphics.Paint
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import java.io.OutputStream

object Artifacts {
    fun pdf(text:String, output:OutputStream){
        val doc=PdfDocument()
        try{
            val p=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=Color.BLACK;textSize=12f}
            var number=1
            var page=doc.startPage(PdfDocument.PageInfo.Builder(595,842,number).create())
            var y=48f
            for(line in text.lines()){
                var rest=line
                do {
                    if(y>790){doc.finishPage(page);number++;page=doc.startPage(PdfDocument.PageInfo.Builder(595,842,number).create());y=48f}
                    val count=if(rest.isEmpty())0 else p.breakText(rest,true,499f,null).coerceAtLeast(1)
                    page.canvas.drawText(rest.take(count),48f,y,p)
                    rest=rest.drop(count);y+=18
                }while(rest.isNotEmpty())
            }
            doc.finishPage(page);doc.writeTo(output)
        }finally{doc.close()}
    }
}
