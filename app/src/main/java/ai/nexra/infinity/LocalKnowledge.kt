package ai.nexra.infinity
import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase
import android.content.ContentValues
class LocalKnowledge(context:Context):SQLiteOpenHelper(context,"knowledge.db",null,1){
    override fun onCreate(db:SQLiteDatabase){db.execSQL("CREATE VIRTUAL TABLE notes USING fts4(title, body)")}
    override fun onUpgrade(db:SQLiteDatabase,oldVersion:Int,newVersion:Int){}
    fun add(title:String,body:String){
        require(body.isNotBlank()&&body.length<=200000)
        writableDatabase.beginTransaction()
        try{
            body.chunked(1800).forEach{chunk->writableDatabase.insertOrThrow("notes",null,ContentValues().apply{put("title",title.take(200));put("body",chunk)})}
            writableDatabase.setTransactionSuccessful()
        }finally{writableDatabase.endTransaction()}
    }
    fun find(query:String):String{
        val words=Regex("[\\p{L}\\p{N}]{3,}").findAll(query).map{it.value.take(32)}.distinct().take(8).toList()
        if(words.isEmpty())return ""
        val expr=words.joinToString(" OR "){ "\""+it+"\"" }
        return readableDatabase.rawQuery("SELECT title,body FROM notes WHERE notes MATCH ? LIMIT 3",arrayOf(expr)).use{c->
            buildString{while(c.moveToNext())append(c.getString(0)).append(": ").append(c.getString(1).take(500)).append('\n')}
        }.take(1300)
    }
    fun clear(){writableDatabase.delete("notes",null,null)}
}
