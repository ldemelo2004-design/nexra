package ai.nexra.infinity
import android.content.Context
import org.json.JSONObject
import org.json.JSONArray
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection

object AppFactory {
    fun spec(raw:String):JSONObject{
        val cleaned=raw.substringAfterLast("</think>").trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val input=JSONObject(cleaned)
        val title=input.getString("title").trim()
        val kind=input.getString("kind")
        val description=input.optString("description").trim()
        require(title.length in 1..60 && title.none{it.isISOControl()||it in "<>&\\\"'"} && kind in setOf("checklist","notes","counter") && description.length<=500){"Especificação inválida."}
        val items=input.optJSONArray("items")?:JSONArray()
        require(items.length()<=30)
        val checked=JSONArray()
        for(i in 0 until items.length()){val item=items.getString(i);require(item.length in 1..150);checked.put(item)}
        return JSONObject().put("title",title).put("kind",kind).put("description",description).put("items",checked)
    }
    fun source(context:Context,raw:String,out:OutputStream){
        val value=spec(raw).toString()
        ZipOutputStream(out).use{zip->
            fun walk(path:String){
                val entries=context.assets.list(path).orEmpty()
                if(entries.isEmpty()){
                    val rel=path.removePrefix("factory/")
                    zip.putNextEntry(ZipEntry(rel))
                    if(rel=="app/src/main/assets/spec.json")zip.write(value.toByteArray())
                    else context.assets.open(path).use{it.copyTo(zip)}
                    zip.closeEntry()
                }else entries.forEach{walk(path+"/"+it)}
            }
            walk("factory")
        }
    }
    fun dispatch(raw:String,token:String){
        require(token.length in 20..300 && token.none{it.isWhitespace()})
        val value=spec(raw).toString()
        val conn=URL("https://api.github.com/repos/ldemelo2004-design/nexra/actions/workflows/factory.yml/dispatches").openConnection() as HttpsURLConnection
        conn.requestMethod="POST";conn.doOutput=true;conn.instanceFollowRedirects=false;conn.connectTimeout=15000;conn.readTimeout=20000
        conn.setRequestProperty("Authorization","Bearer "+token)
        conn.setRequestProperty("Accept","application/vnd.github+json")
        conn.setRequestProperty("X-GitHub-Api-Version","2022-11-28")
        conn.setRequestProperty("Content-Type","application/json")
        try{
            val payload=JSONObject().put("ref","main").put("inputs",JSONObject().put("spec",value))
            conn.outputStream.use{it.write(payload.toString().toByteArray())}
            require(conn.responseCode in listOf(200,201,204)){"GitHub HTTP "+conn.responseCode+"; confira permissão Actions: write."}
        }finally{conn.disconnect()}
    }
}
