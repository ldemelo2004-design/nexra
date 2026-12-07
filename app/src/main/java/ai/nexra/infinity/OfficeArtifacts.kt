package ai.nexra.infinity
import java.io.OutputStream
import java.util.zip.ZipOutputStream
import java.util.zip.ZipEntry

object OfficeArtifacts {
    private fun esc(s:String)=s.filter{it=='\n'||it=='\t'||it=='\r'||it>=' '}.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;")
    private fun zip(out:OutputStream,entries:Map<String,String>){ZipOutputStream(out).use{z->entries.forEach{(name,data)->z.putNextEntry(ZipEntry(name));z.write(data.toByteArray());z.closeEntry()}}}
    private val header="<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
    private fun types(overrides:String)=header+"<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/>"+overrides+"</Types>"
    private fun rel(target:String)=header+"<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\""+target+"\"/></Relationships>"
    fun docx(text:String,out:OutputStream){
        val body=text.lines().joinToString(""){"<w:p><w:r><w:t xml:space=\"preserve\">"+esc(it)+"</w:t></w:r></w:p>"}
        zip(out,mapOf("[Content_Types].xml" to types("<Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>"),"_rels/.rels" to rel("word/document.xml"),"word/document.xml" to header+"<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"><w:body>"+body+"<w:sectPr/></w:body></w:document>"))
    }
    fun xlsx(text:String,out:OutputStream){
        val rows=text.lines().take(1000).mapIndexed{index,line->
            val cells=line.split('\t').take(26).mapIndexed{col,cell->
                val addr=('A'+col).toString()+(index+1)
                "<c r=\""+addr+"\" t=\"inlineStr\"><is><t xml:space=\"preserve\">"+esc(cell)+"</t></is></c>"
            }.joinToString("")
            "<row r=\""+(index+1)+"\">"+cells+"</row>"
        }.joinToString("")
        zip(out,mapOf("[Content_Types].xml" to types("<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/><Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"),"_rels/.rels" to rel("xl/workbook.xml"),"xl/workbook.xml" to header+"<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"NEXRA\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>","xl/_rels/workbook.xml.rels" to header+"<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/></Relationships>","xl/worksheets/sheet1.xml" to header+"<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>"+rows+"</sheetData></worksheet>"))
    }
}
