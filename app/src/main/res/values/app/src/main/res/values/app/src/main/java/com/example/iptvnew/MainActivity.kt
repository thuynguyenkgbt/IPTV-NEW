package com.example.iptvnative

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout

data class Channel(
    var name: String = "",
    var url: String = "",
    var group: String = "Khác",
    var userAgent: String = "",
    var referrer: String = ""
)

class MainActivity : AppCompatActivity() {
    private lateinit var libVLC: LibVLC
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var videoLayout: VLCVideoLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var groupRow: ViewGroup
    private var allChannels = mutableListOf<Channel>()
    private var adapter = ChannelAdapter(mutableListOf()) { playChannel(it) }

    private val SAMPLE_M3U = """
#EXTM3U
#EXTINF:-1 group-title="Test" ,Big Buck Bunny Test
#EXTVLCOPT:http-user-agent=Mozilla/5.0
https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
#EXTINF:-1 group-title="Test" ,Test 2
https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
    """.trimIndent()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        videoLayout = findViewById(R.id.videoLayout)
        recyclerView = findViewById(R.id.recyclerView)
        groupRow = findViewById(R.id.groupRow)
        libVLC = LibVLC(this)
        mediaPlayer = MediaPlayer(libVLC)
        mediaPlayer.attachViews(videoLayout, null, false, false)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        allChannels = parseM3U(SAMPLE_M3U)
        setupGroups()
        filterGroup("Tất cả")
    }

    private fun parseM3U(text: String): MutableList<Channel> {
        val list = mutableListOf<Channel>()
        val lines = text.lines()
        var cur = Channel()
        var hasInfo = false
        for (raw in lines) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            when {
                line.startsWith("#EXTINF") -> {
                    cur = Channel()
                    val g = Regex("""group-title="([^"]*)"""").find(line)?.groupValues?.get(1)
                    if (!g.isNullOrEmpty()) cur.group = g
                    val name = line.substringAfterLast(",").trim()
                    if (name.isNotEmpty()) cur.name = name
                    hasInfo = true
                }
                line.startsWith("#EXTVLCOPT:http-user-agent=") -> {
                    cur.userAgent = line.removePrefix("#EXTVLCOPT:http-user-agent=").trim()
                }
                line.startsWith("#EXTVLCOPT:http-referrer=") -> {
                    cur.referrer = line.removePrefix("#EXTVLCOPT:http-referrer=").trim()
                }
                line.startsWith("#") -> {}
                line.startsWith("http") -> {
                    if (hasInfo) { cur.url = line; list.add(cur); hasInfo = false }
                }
            }
        }
        return list
    }

    private fun setupGroups() {
        groupRow.removeAllViews()
        val groups = mutableListOf("Tất cả")
        groups.addAll(allChannels.map { it.group }.distinct())
        for (g in groups) {
            val btn = Button(this).apply { text = g; setOnClickListener { filterGroup(g) } }
            groupRow.addView(btn)
        }
    }

    private fun filterGroup(g: String) {
        val filtered = if (g == "Tất cả") allChannels else allChannels.filter { it.group == g }
        adapter.update(filtered)
    }

    private fun playChannel(ch: Channel) {
        Toast.makeText(this, "Đang phát: ${ch.name}", Toast.LENGTH_SHORT).show()
        try {
            mediaPlayer.stop()
            val media = Media(libVLC, Uri.parse(ch.url))
            if (ch.userAgent.isNotEmpty()) media.addOption(":http-user-agent=${ch.userAgent}")
            if (ch.referrer.isNotEmpty()) media.addOption(":http-referrer=${ch.referrer}")
            media.addOption(":network-caching=1000")
            mediaPlayer.media = media
            media.release()
            mediaPlayer.play()
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onStop() { super.onStop(); mediaPlayer.stop() }
    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer.detachViews(); mediaPlayer.release(); libVLC.release()
    }

    class ChannelAdapter(
        private var list: List<Channel>,
        private val onClick: (Channel) -> Unit
    ) : RecyclerView.Adapter<ChannelAdapter.VH>() {
        class VH(v: View) : RecyclerView.ViewHolder(v) {
            val tv: TextView = v.findViewById(android.R.id.text1)
        }
        fun update(newList: List<Channel>) { list = newList; notifyDataSetChanged() }
        override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
            val v = LayoutInflater.from(p.context).inflate(android.R.layout.simple_list_item_1, p, false)
            return VH(v)
        }
        override fun onBindViewHolder(h: VH, pos: Int) {
            val ch = list[pos]
            h.tv.text = "${ch.name}  [${ch.group}]"
            h.tv.setTextColor(android.graphics.Color.WHITE)
            h.tv.setPadding(20, 30, 20, 30)
            h.itemView.setOnClickListener { onClick(ch) }
        }
        override fun getItemCount() = list.size
    }
}
