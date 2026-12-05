package com.komen.bola

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.widget.*

class MainActivity : Activity() {
    private val REQ = 42
    private val fields = linkedMapOf<String, EditText>()
    private lateinit var filler: CheckBox
    private lateinit var spinner: Spinner
    private lateinit var sideSpinner: Spinner
    private lateinit var pitchBar: SeekBar
    private lateinit var pitchLabel: TextView
    private var tts: TextToSpeech? = null
    private val voiceNames = mutableListOf("")
    private val defs = linkedMapOf("top" to 0, "bottom" to 12, "left" to 2, "right" to 40)

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val p = getSharedPreferences("p", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
        }
        fun tv(t: String, size: Float = 15f) = TextView(this).apply {
            text = t; textSize = size; setPadding(0, 12, 0, 12)
        }
        root.addView(tv("Komen Bola", 24f))
        root.addView(tv(
            "1. Pilih suara dan tekan Cuba suara.\n2. Tekan Mula, benarkan rakaman skrin.\n3. Buka DLS dan MUTEKAN komentar asal dalam tetapan game.\n" +
            "Kalau skor tak dibaca, laras kawasan papan markah di bawah (dalam % skrin). Teks bacaan nampak dalam notifikasi."
        ))
        val labels = mapOf(
            "top" to "Atas (%)", "bottom" to "Bawah (%)",
            "left" to "Kiri (%)", "right" to "Kanan (%)"
        )
        for ((k, v) in defs) {
            root.addView(tv(labels[k]!!))
            val e = EditText(this).apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                setText(p.getInt(k, v).toString())
            }
            fields[k] = e
            root.addView(e)
        }
        filler = CheckBox(this).apply {
            text = "Komen sampingan (ayat suasana)"
            isChecked = p.getBoolean("filler", true)
        }
        root.addView(filler)

        root.addView(tv("Pasukan yang awak kawal"))
        sideSpinner = Spinner(this)
        sideSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Pasukan kiri", "Pasukan kanan"))
        sideSpinner.setSelection(p.getInt("mySide", 0))
        root.addView(sideSpinner)

        root.addView(tv("Suara komentator"))
        spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Auto (Malay terbaik)"))
        root.addView(spinner)

        val startPitch = p.getInt("pitch", 100).coerceIn(70, 130)
        pitchLabel = tv("Nada: $startPitch% (rendah = lebih garau)")
        root.addView(pitchLabel)
        pitchBar = SeekBar(this).apply {
            max = 60
            progress = startPitch - 70
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, pr: Int, fromUser: Boolean) {
                    pitchLabel.text = "Nada: ${pr + 70}% (rendah = lebih garau)"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        root.addView(pitchBar)
        root.addView(Button(this).apply {
            text = "Cuba suara"
            setOnClickListener { trySpeak() }
        })

        root.addView(Button(this).apply {
            text = "Mula"
            setOnClickListener { start() }
        })
        setContentView(ScrollView(this).apply { addView(root) })

        tts = TextToSpeech(this) { st ->
            if (st == TextToSpeech.SUCCESS) {
                val list = tts?.voices
                    ?.filter { it.locale.language == "ms" || it.locale.language == "in" }
                    ?.sortedBy { it.name } ?: emptyList()
                runOnUiThread {
                    voiceNames.clear(); voiceNames.add("")
                    val names = mutableListOf("Auto (Malay terbaik)")
                    for (v in list) { voiceNames.add(v.name); names.add(v.name) }
                    spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
                    val idx = voiceNames.indexOf(p.getString("voiceName", "") ?: "")
                    if (idx > 0) spinner.setSelection(idx)
                }
            }
        }
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        }
    }

    private fun trySpeak() {
        val t = tts ?: return
        val name = voiceNames.getOrNull(spinner.selectedItemPosition) ?: ""
        val v = if (name.isNotEmpty()) t.voices?.firstOrNull { it.name == name }
        else t.voices?.filter { it.locale.language == "ms" }?.maxByOrNull { it.quality }
        if (v != null) t.voice = v
        t.setPitch((pitchBar.progress + 70) / 100f * 1.12f)
        t.setSpeechRate(1.2f)
        t.speak("Gooool! Tuan rumah menjaringkan gol! Kedudukan satu lawan kosong!", TextToSpeech.QUEUE_FLUSH, null, "try")
    }

    private fun start() {
        val ed = getSharedPreferences("p", MODE_PRIVATE).edit()
        for ((k, e) in fields) {
            ed.putInt(k, e.text.toString().toIntOrNull()?.coerceIn(0, 100) ?: defs[k]!!)
        }
        ed.putBoolean("filler", filler.isChecked)
        ed.putString("voiceName", voiceNames.getOrNull(spinner.selectedItemPosition) ?: "")
        ed.putInt("pitch", pitchBar.progress + 70)
        ed.putInt("mySide", sideSpinner.selectedItemPosition)
        ed.apply()
        val mpm = getSystemService(MediaProjectionManager::class.java)
        @Suppress("DEPRECATION")
        startActivityForResult(mpm.createScreenCaptureIntent(), REQ)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (req == REQ && res == RESULT_OK && data != null) {
            val i = Intent(this, CaptureService::class.java)
                .putExtra("code", res)
                .putExtra("data", data)
            startForegroundService(i)
            moveTaskToBack(true)
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
