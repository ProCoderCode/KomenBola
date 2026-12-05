package com.komen.bola

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.util.DisplayMetrics
import android.view.Display
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale
import kotlin.random.Random

class CaptureService : Service(), TextToSpeech.OnInitListener {
    private var projection: MediaProjection? = null
    private var reader: ImageReader? = null
    private var vd: VirtualDisplay? = null
    private var thread: HandlerThread? = null
    private var handler: Handler? = null
    private val main = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private var wm: WindowManager? = null
    private var info: TextView? = null
    private var curW = 0
    private var curH = 0
    private var busy = false
    private var running = false

    private var h = -1
    private var a = -1
    private var candH = -1
    private var candA = -1
    private var candCount = 0
    private var maxMinute = 0
    private var ended = false
    private var halfDone = false
    private var missCount = 0
    private var nextFill = 0L

    private val ftRegex = Regex("\\bFT\\b|FULL\\s*TIME", RegexOption.IGNORE_CASE)
    private val htRegex = Regex("\\bHT\\b|HALF\\s*TIME", RegexOption.IGNORE_CASE)
    private val scoreRegex = Regex("(\\d{1,2})\\s*[-\u2013\u2014]\\s*(\\d{1,2})")
    private val timeRegex = Regex("(\\d{1,3})\\s*[:.]\\s*(\\d{2})")

    override fun onBind(i: Intent?): IBinder? = null

    @Suppress("DEPRECATION")
    override fun onStartCommand(i: Intent?, f: Int, s: Int): Int {
        when (i?.action) {
            "FINISH" -> { handler?.post { finishMatch() }; return START_NOT_STICKY }
            "HALF" -> { handler?.post { halfTime() }; return START_NOT_STICKY }
            "STOP" -> { stopSelf(); return START_NOT_STICKY }
        }
        if (running) return START_NOT_STICKY
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("komen", "Komen Bola", NotificationManager.IMPORTANCE_LOW))
        fun act(name: String, label: String): Notification.Action {
            val pi = PendingIntent.getService(
                this, name.hashCode(), Intent(this, CaptureService::class.java).setAction(name),
                PendingIntent.FLAG_IMMUTABLE
            )
            return Notification.Action.Builder(android.R.drawable.ic_media_pause, label, pi).build()
        }
        val n = Notification.Builder(this, "komen")
            .setContentTitle("Komen Bola aktif")
            .setContentText("Komentar membaca skrin game")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .addAction(act("HALF", "Separuh masa"))
            .addAction(act("FINISH", "Tamat"))
            .addAction(act("STOP", "Berhenti"))
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else startForeground(1, n)

        val code = i?.getIntExtra("code", 0) ?: 0
        val data = i?.getParcelableExtra<Intent>("data")
        if (data == null) { stopSelf(); return START_NOT_STICKY }
        val mpm = getSystemService(MediaProjectionManager::class.java)
        projection = mpm.getMediaProjection(code, data)
        projection!!.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() { main.post { stopSelf() } }
        }, main)

        tts = TextToSpeech(this, this)
        thread = HandlerThread("cap").also { it.start() }
        handler = Handler(thread!!.looper)
        showOverlay()
        running = true
        nextFill = System.currentTimeMillis() + 40000
        handler!!.post(loop)
        return START_NOT_STICKY
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val t = tts ?: return
        val r = t.setLanguage(Locale("ms", "MY"))
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            t.setLanguage(Locale("id", "ID"))
        }
        t.setSpeechRate(1.05f)
        ttsReady = true
        say("Komentator sedia. Mulakan perlawanan!", true)
    }

    private fun say(text: String, flush: Boolean = false) {
        if (!ttsReady) return
        tts?.speak(
            text,
            if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
            null, "u" + System.nanoTime()
        )
    }

    private fun showOverlay() {
        if (!Settings.canDrawOverlays(this)) return
        try {
            wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
            info = TextView(this).apply {
                textSize = 11f
                setTextColor(0xFFFFFFFF.toInt())
                setBackgroundColor(0x88000000.toInt())
                typeface = Typeface.MONOSPACE
                text = "menunggu skrin..."
            }
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT
            )
            lp.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            wm!!.addView(info, lp)
        } catch (e: Exception) {
            info = null
        }
    }

    private fun show(msg: String) {
        main.post { info?.text = msg }
    }

    private val loop = object : Runnable {
        override fun run() {
            if (!running) return
            try { tick() } catch (e: Exception) { show("ralat: " + e.message) }
            handler?.postDelayed(this, 1000)
        }
    }

    @Suppress("DEPRECATION")
    private fun ensureReader() {
        val dm = DisplayMetrics()
        getSystemService(DisplayManager::class.java)
            .getDisplay(Display.DEFAULT_DISPLAY).getRealMetrics(dm)
        val w = (dm.widthPixels * 0.6f).toInt()
        val hh = (dm.heightPixels * 0.6f).toInt()
        if (w == curW && hh == curH) return
        curW = w; curH = hh
        reader?.close()
        reader = ImageReader.newInstance(w, hh, PixelFormat.RGBA_8888, 2)
        if (vd == null) {
            vd = projection!!.createVirtualDisplay(
                "komen", w, hh, dm.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader!!.surface, null, null
            )
        } else {
            vd!!.resize(w, hh, dm.densityDpi)
            vd!!.surface = reader!!.surface
        }
    }

    private fun tick() {
        ensureReader()
        if (busy) return
        val img = reader!!.acquireLatestImage() ?: return
        val crop: Bitmap
        try {
            val p = img.planes[0]
            val rowPad = p.rowStride - p.pixelStride * img.width
            val bmp = Bitmap.createBitmap(img.width + rowPad / p.pixelStride, img.height, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(p.buffer)
            val pr = getSharedPreferences("p", MODE_PRIVATE)
            val top = pr.getInt("top", 0); val bottom = pr.getInt("bottom", 18)
            val left = pr.getInt("left", 15); val right = pr.getInt("right", 85)
            val x = img.width * left / 100
            val y = img.height * top / 100
            val cw = (img.width * (right - left) / 100).coerceAtLeast(10).coerceAtMost(img.width - x)
            val ch = (img.height * (bottom - top) / 100).coerceAtLeast(10).coerceAtMost(img.height - y)
            crop = Bitmap.createBitmap(bmp, x, y, cw, ch)
        } finally {
            img.close()
        }
        busy = true
        recognizer.process(InputImage.fromBitmap(crop, 0))
            .addOnSuccessListener { r -> handler?.post { busy = false; handle(r.text) } }
            .addOnFailureListener { busy = false }
    }

    private fun handle(raw: String) {
        val t = raw.replace("\n", " ")
        show(if (t.isBlank()) "(tiada teks dikesan)" else "Baca: " + t.take(70) + "  [${h}-${a}]")

        if (ftRegex.containsMatchIn(t)) { finishMatch(); return }
        if (htRegex.containsMatchIn(t)) halfTime()

        timeRegex.find(t)?.let {
            val m = it.groupValues[1].toIntOrNull() ?: 0
            if (m in 0..130 && m > maxMinute) maxMinute = m
        }

        val m = scoreRegex.find(t)
        if (m == null) {
            missCount++
            if (missCount >= 8 && maxMinute >= 85) finishMatch()
            maybeFill()
            return
        }
        missCount = 0
        val nh = m.groupValues[1].toInt()
        val na = m.groupValues[2].toInt()
        if (nh > 15 || na > 15) return

        if (nh == candH && na == candA) candCount++ else { candH = nh; candA = na; candCount = 1 }
        if (candCount < 2) return

        if (h == -1) { h = nh; a = na; return }

        if (nh == 0 && na == 0 && h + a > 0 && candCount >= 3) {
            h = 0; a = 0; ended = false; halfDone = false; maxMinute = 0
            say(Commentary.kickoff(), true)
            return
        }
        if (ended) return
        if (nh == h && na == a) { maybeFill(); return }

        if (nh + na == h + a + 1 && nh >= h && na >= a) {
            val left = nh > h
            h = nh; a = na
            say(Commentary.goal(left, nh, na), true)
            nextFill = System.currentTimeMillis() + 40000
        } else if (candCount >= 4) {
            h = nh; a = na
        }
    }

    private fun maybeFill() {
        val pr = getSharedPreferences("p", MODE_PRIVATE)
        if (!pr.getBoolean("filler", true) || ended) return
        val now = System.currentTimeMillis()
        if (now < nextFill) return
        nextFill = now + 35000 + Random.nextLong(20000)
        if (tts?.isSpeaking == false) say(Commentary.filler())
    }

    private fun halfTime() {
        if (halfDone || ended) return
        halfDone = true
        say(Commentary.halfTime(), true)
    }

    private fun finishMatch() {
        if (ended) return
        ended = true
        if (h < 0) { say("Wisel penamat dibunyikan! Terima kasih kerana mengikuti perlawanan ini.", true); return }
        val lines = Commentary.fullTime(h, a)
        lines.forEachIndexed { idx, s ->
            say(s, idx == 0)
            if (idx == 1 || idx == 2) tts?.playSilentUtterance(500, TextToSpeech.QUEUE_ADD, "s$idx")
        }
    }

    override fun onDestroy() {
        running = false
        handler?.removeCallbacksAndMessages(null)
        try { info?.let { wm?.removeView(it) } } catch (_: Exception) {}
        try { vd?.release() } catch (_: Exception) {}
        try { reader?.close() } catch (_: Exception) {}
        try { projection?.stop() } catch (_: Exception) {}
        tts?.stop(); tts?.shutdown()
        recognizer.close()
        thread?.quitSafely()
        super.onDestroy()
    }
}
