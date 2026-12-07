package ai.nexra.infinity
import android.graphics.Paint
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import java.io.OutputStream

object Artifacts {
    // All archive paths and content are validated before opening a ZIP entry.
    fun projectFiles(text:String):List<Pair<String,String>> {
        val cleaned=text.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val array=org.json.JSONObject(cleaned).getJSONArray("files")
        require(array.length() in 1..100){"Projeto inválido ou grande demais."}
        val seen=mutableSetOf<String>()
        var total=0L
        return List(array.length()){index->
            val obj=array.getJSONObject(index)
            val path=obj.getString("path")
            val content=obj.getString("content")
            require(path.length in 1..180 && !path.startsWith("/") && !path.contains('\\') &&
                path.split('/').all{it.isNotEmpty()&&it!="."&&it!=".."&&it.matches(Regex("[A-Za-z0-9._ -]+"))} &&
                seen.add(path)){"Caminho inválido ou duplicado."}
            total+=content.toByteArray().size
            require(total<=5L*1024*1024){"Projeto excede limite."}
            path to content
        }.also { entries ->
            require(entries.none { a -> entries.any { b -> a.first!=b.first && b.first.startsWith(a.first+"/") } }){"Conflito de caminhos."}
        }
    }
    fun zip(text:String,output:OutputStream) {
        val files=projectFiles(text)
        java.util.zip.ZipOutputStream(output).use { zip ->
            files.forEach { (path,body) -> zip.putNextEntry(java.util.zip.ZipEntry(path));zip.write(body.toByteArray());zip.closeEntry() }
        }
    }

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
