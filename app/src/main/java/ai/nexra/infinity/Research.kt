package ai.nexra.infinity
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import javax.net.ssl.HttpsURLConnection
object Research {
    fun wikipedia(query:String):String{
        require(query.length in 1..400)
        val q=URLEncoder.encode(query,"UTF-8")
        val url=URL("https://pt.wikipedia.org/w/api.php?action=query&generator=search&gsrsearch="+q+"&gsrlimit=3&prop=extracts%7Cinfo&exintro=1&explaintext=1&inprop=url&format=json&formatversion=2")
        val conn=url.openConnection() as HttpsURLConnection
        conn.connectTimeout=15000;conn.readTimeout=20000;conn.instanceFollowRedirects=false
        conn.setRequestProperty("User-Agent","NEXRA-Android/0.2 (personal research)")
        try{
            require(conn.responseCode==200){"Pesquisa HTTP "+conn.responseCode}
            val raw=conn.inputStream.bufferedReader().use{r->val b=CharArray(262145);var total=0;while(total<b.size){val n=r.read(b,total,b.size-total);if(n<0)break;total+=n};require(total<b.size){"Resposta de pesquisa excedeu o limite."};String(b,0,total)}
            val pages=JSONObject(raw).optJSONObject("query")?.optJSONArray("pages")?:return "Nenhum resultado encontrado."
            return (0 until pages.length()).joinToString("\n\n"){i->
                val p=pages.getJSONObject(i)
                p.optString("title")+"\n"+p.optString("extract").take(900)+"\nFonte: "+p.optString("fullurl")
            }.take(4000)
        }finally{conn.disconnect()}
    }
}
