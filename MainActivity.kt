package com.komen.bola

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.*

class MainActivity : Activity() {
    private val REQ = 42
    private val fields = linkedMapOf<String, EditText>()
    private lateinit var filler: CheckBox
    private val defs = linkedMapOf("top" to 0, "bottom" to 18, "left" to 15, "right" to 85)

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
            "1. Beri kebenaran overlay.\n2. Tekan Mula, benarkan rakaman skrin.\n3. Buka DLS dan MUTEKAN komentar asal dalam tetapan game.\n" +
            "Teks kecil di bawah skrin ialah apa yang app baca. Kalau skor tak nampak, laras kawasan papan markah di bawah (dalam % skrin)."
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
            text = "Komen sampingan (ayat suasana setiap ~40 saat)"
            isChecked = p.getBoolean("filler", true)
        }
        root.addView(filler)
        root.addView(Button(this).apply {
            text = "Beri kebenaran overlay"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        })
        root.addView(Button(this).apply {
            text = "Mula"
            setOnClickListener { start() }
        })
        setContentView(ScrollView(this).apply { addView(root) })
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        }
    }

    private fun start() {
        val ed = getSharedPreferences("p", MODE_PRIVATE).edit()
        for ((k, e) in fields) {
            ed.putInt(k, e.text.toString().toIntOrNull()?.coerceIn(0, 100) ?: defs[k]!!)
        }
        ed.putBoolean("filler", filler.isChecked).apply()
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
}
