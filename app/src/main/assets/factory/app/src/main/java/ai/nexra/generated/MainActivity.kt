package ai.nexra.generated
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.*
import android.view.ViewGroup
import org.json.JSONObject
import org.json.JSONArray

class MainActivity:Activity(){
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        val spec=JSONObject(assets.open("spec.json").bufferedReader().use{it.readText()})
        val prefs=getSharedPreferences("data",MODE_PRIVATE)
        val scroll=ScrollView(this).apply{setBackgroundColor(Color.rgb(246,245,252));clipToPadding=false}
        val body=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(24),dp(42),dp(24),dp(32))}
        scroll.addView(body);setContentView(scroll)
        fun label(s:String,size:Float=18f){body.addView(TextView(this).apply{text=s;textSize=size;setTextColor(Color.rgb(30,25,55));setPadding(0,dp(8),0,dp(8))})}
        fun button(s:String,action:()->Unit){body.addView(Button(this).apply{text=s;setOnClickListener{action()}})}
        label(spec.getString("title"),30f);label(spec.optString("description"),16f)
        when(spec.getString("kind")){
            "notes"->{
                val input=EditText(this).apply{hint="Escreva sua nota";minLines=6;setText(prefs.getString("notes",""));gravity=android.view.Gravity.TOP}
                body.addView(input);button("Salvar"){prefs.edit().putString("notes",input.text.toString()).apply();Toast.makeText(this,"Salvo",Toast.LENGTH_SHORT).show()}
            }
            "counter"->{
                var n=prefs.getLong("counter",0)
                val display=TextView(this).apply{text=n.toString();textSize=48f;setTextColor(Color.DKGRAY)};body.addView(display)
                fun change(v:Long){n=v;display.text=n.toString();prefs.edit().putLong("counter",n).apply()}
                button("+1"){if(n<Long.MAX_VALUE)change(n+1)};button("-1"){if(n>Long.MIN_VALUE)change(n-1)};button("Zerar"){change(0)}
            }
            else->{
                val entries=JSONArray(prefs.getString("items",null)?:spec.optJSONArray("items")?.toString()?:"[]")
                val list=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};body.addView(list)
                fun save(){prefs.edit().putString("items",entries.toString()).apply()}
                fun render(){list.removeAllViews();for(i in 0 until entries.length()){
                    val raw=entries.get(i);val entry=if(raw is JSONObject)raw else JSONObject().put("text",raw.toString()).put("done",false).also{entries.put(i,it)}
                    val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
                    row.addView(CheckBox(this).apply{text=entry.getString("text");isChecked=entry.optBoolean("done");setOnCheckedChangeListener{_,b->entry.put("done",b);save()}},LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
                    row.addView(Button(this).apply{text="Excluir";setOnClickListener{entries.remove(i);save();render()}});list.addView(row)
                }}
                render()
                val input=EditText(this).apply{hint="Nova tarefa";setSingleLine(true)};body.addView(input)
                button("Adicionar"){val text=input.text.toString().trim().take(300);if(text.isNotEmpty()&&entries.length()<200){entries.put(JSONObject().put("text",text).put("done",false));save();render();input.setText("")}}
            }
        }
    }
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
}
