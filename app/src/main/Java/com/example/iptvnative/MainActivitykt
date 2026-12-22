package com.example.iptvnative
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.*
import org.videolan.libvlc.*
import org.videolan.libvlc.util.VLCVideoLayout
data class Ch(var name:String="",var url:String="",var group:String="Khác",var ua:String="",var ref:String="")
class MainActivity:AppCompatActivity(){
lateinit var vlc:LibVLC;lateinit var mp:MediaPlayer
var all=mutableListOf<Ch>()
var adp=Adp(mutableListOf()){play(it)}
val M3U="""
#EXTM3U
#EXTINF:-1 group-title="Test" ,Big Buck Bunny
#EXTVLCOPT:http-user-agent=Mozilla/5.0
https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
#EXTINF:-1 group-title="Test" ,Test 2
https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
""".trimIndent()
override fun onCreate(b:Bundle?){
super.onCreate(b);setContentView(R.layout.activity_main)
val v=findViewById<VLCVideoLayout>(R.id.videoLayout)
val rv=findViewById<RecyclerView>(R.id.recyclerView)
val gr=findViewById<ViewGroup>(R.id.groupRow)
vlc=LibVLC(this);mp=MediaPlayer(vlc);mp.attachViews(v,null,false,false)
rv.layoutManager=LinearLayoutManager(this);rv.adapter=adp
all=parse(M3U)
val gs=mutableListOf("Tất cả")+all.map{it.group}.distinct()
for(g in gs){val bt=Button(this).apply{text=g;setOnClickListener{filter(g)}};gr.addView(bt)}
filter("Tất cả")}
fun parse(t:String):MutableList<Ch>{
val l=mutableListOf<Ch>();var c=Ch();var ok=false
for(raw in t.lines()){val s=raw.trim();if(s.isEmpty())continue
when{
s.startsWith("#EXTINF")->{
c=Ch();c.group=Regex("""group-title="([^"]*)"""").find(s)?.groupValues?.get(1)?:"Khác"
c.name=s.substringAfterLast(",").trim();ok=true}
s.startsWith("#EXTVLCOPT:http-user-agent=")->c.ua=s.removePrefix("#EXTVLCOPT:http-user-agent=").trim()
s.startsWith("#EXTVLCOPT:http-referrer=")->c.ref=s.removePrefix("#EXTVLCOPT:http-referrer=").trim()
s.startsWith("#")->{};s.startsWith("http")->{if(ok){c.url=s;l.add(c);ok=false}}}}
return l}
fun filter(g:String){val f=if(g=="Tất cả")all else all.filter{it.group==g};adp.up(f)}
fun play(ch:Ch){
Toast.makeText(this,"Đang phát: ${ch.name}",Toast.LENGTH_SHORT).show()
try{mp.stop();val m=Media(vlc,Uri.parse(ch.url))
if(ch.ua.isNotEmpty())m.addOption(":http-user-agent=${ch.ua}")
if(ch.ref.isNotEmpty())m.addOption(":http-referrer=${ch.ref}")
m.addOption(":network-caching=1000");mp.media=m;m.release();mp.play()
}catch(e:Exception){Toast.makeText(this,"Lỗi: ${e.message}",Toast.LENGTH_LONG).show()}}
override fun onStop(){super.onStop();mp.stop()}
override fun onDestroy(){super.onDestroy();mp.detachViews();mp.release();vlc.release()}
class Adp(var l:List<Ch>,val ck:(Ch)->Unit):RecyclerView.Adapter<Adp.VH>(){
class VH(v:View):RecyclerView.ViewHolder(v){val tv:TextView=v.findViewById(android.R.id.text1)}
fun up(n:List<Ch>){l=n;notifyDataSetChanged()}
override fun onCreateViewHolder(p:ViewGroup,t:Int)=VH(LayoutInflater.from(p.context).inflate(android.R.layout.simple_list_item_1,p,false))
override fun onBindViewHolder(h:VH,p:Int){val c=l[p];h.tv.text="${c.name} [${c.group}]";h.tv.setTextColor(-1);h.tv.setPadding(20,30,20,30);h.itemView.setOnClickListener{ck(c)}}
override fun getItemCount()=l.size}}
