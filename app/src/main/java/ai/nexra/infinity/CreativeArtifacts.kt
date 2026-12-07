package ai.nexra.infinity
import android.graphics.*
import org.json.JSONObject
import org.json.JSONArray
import java.io.OutputStream
import java.util.Locale
import kotlin.math.*
object CreativeArtifacts {
    private fun parse(raw:String)=JSONObject(raw.substringAfterLast("</think>").trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim())
    fun kind(raw:String):String=runCatching{parse(raw).optString("artifact")}.getOrDefault("")
    fun image(raw:String,out:OutputStream){
        val p=parse(raw);require(p.getString("artifact")=="poster")
        val title=p.getString("title").take(80);val subtitle=p.optString("subtitle").take(140)
        val accent=Color.parseColor(p.optString("accent","#A69BFF").also{require(it.matches(Regex("#[0-9a-fA-F]{6}")))})
        val bg=Color.parseColor(p.optString("background","#101116").also{require(it.matches(Regex("#[0-9a-fA-F]{6}")))})
        val bitmap=Bitmap.createBitmap(1080,1350,Bitmap.Config.ARGB_8888)
        try{
            val c=Canvas(bitmap);c.drawColor(bg)
            val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{color=accent;style=Paint.Style.STROKE;strokeWidth=5f}
            c.drawCircle(850f,220f,160f,paint);c.drawCircle(850f,220f,120f,paint)
            paint.style=Paint.Style.FILL;paint.typeface=Typeface.create("sans-serif-medium",Typeface.BOLD);paint.textSize=94f
            fun draw(s:String,start:Float,maxLines:Int):Float{
                var y=start;var rem=s;var count=0
                while(rem.isNotEmpty()&&count<maxLines){val n=paint.breakText(rem,true,920f,null).coerceAtLeast(1);val cut=if(n<rem.length)rem.take(n).lastIndexOf(' ').takeIf{it>0}?:n else n;val line=rem.take(cut);c.drawText(line,80f,y,paint);rem=rem.drop(cut).trimStart();y+=paint.textSize*1.15f;count++}
                return y
            }
            val y=draw(title,550f,4)
            paint.textSize=42f;paint.typeface=Typeface.create("sans-serif",Typeface.NORMAL);paint.color=if((Color.red(bg)*299+Color.green(bg)*587+Color.blue(bg)*114)/1000>130)Color.BLACK else Color.WHITE
            draw(subtitle,y+70f,4)
            check(bitmap.compress(Bitmap.CompressFormat.PNG,100,out))
        }finally{bitmap.recycle()}
    }
    fun mesh(raw:String,out:OutputStream){
        val p=parse(raw);require(p.getString("artifact")=="mesh")
        val shape=p.getString("shape");require(shape in setOf("cube","cylinder","cone"))
        val radius=p.optDouble("radius",1.0);val height=p.optDouble("height",2.0);val segments=p.optInt("segments",32)
        require(radius.isFinite()&&height.isFinite()&&radius in .01..100.0&&height in .01..100.0&&segments in 3..128)
        val s=StringBuilder("# NEXRA procedural mesh\no Nexra\n")
        fun v(x:Double,y:Double,z:Double){s.append(String.format(Locale.US,"v %.6f %.6f %.6f%n",x,y,z))}
        if(shape=="cube"){
            for(y in listOf(-height/2,height/2)){v(-radius,y,-radius);v(radius,y,-radius);v(radius,y,radius);v(-radius,y,radius)}
            s.append("f 1 2 3 4\nf 8 7 6 5\nf 1 5 6 2\nf 2 6 7 3\nf 3 7 8 4\nf 4 8 5 1\n")
        }else{
            for(i in 0 until segments){val t=2*PI*i/segments;v(radius*cos(t),-height/2,radius*sin(t))}
            if(shape=="cone"){
                v(0.0,height/2,0.0)
                for(i in 0 until segments)s.append("f "+(i+1)+" "+(segments+1)+" "+((i+1)%segments+1)+"\n")
            }else{
                for(i in 0 until segments){val t=2*PI*i/segments;v(radius*cos(t),height/2,radius*sin(t))}
                for(i in 0 until segments){val a=i+1;val b=(i+1)%segments+1;s.append("f "+a+" "+(a+segments)+" "+(b+segments)+" "+b+"\n")}
                s.append("f "+(segments+1..segments*2).reversed().joinToString(" ")+"\n")
            }
            s.append("f "+(1..segments).joinToString(" ")+"\n")
        }
        out.write(s.toString().toByteArray())
    }
}
