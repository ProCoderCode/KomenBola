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
import com.google.mlkit.vision.text.Text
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
    private var running = false

    // keadaan perlawanan
    private var h = -1
    private var a = -1
    private var candH = -1
    private var candA = -1
    private var candCount = 0
    private var maxMinute = 0
    private var ended = false
    private var halfDone = false
    private var nextFill = Long.MAX_VALUE
    private var ftHits = 0
    private var htHits = 0
    private var nm: NotificationManager? = null
    private var nb: Notification.Builder? = null
    private var style: Notification.BigTextStyle? = null
    private var lastNotifAt = 0L
    private var lowCount = 0
    private var matchStart = 0L
    private var pending = 0
    private var tickN = 0
    private var homeName: String? = null
    private var awayName: String? = null
    private var candHome = ""
    private var candAway = ""
    private var candNames = 0
    private var poss = 0          // formasi pasukan awak: 1 = MENYERANG, 2 = BERTAHAN, 3 = SEIMBANG
    private var candStance = 0
    private var candStanceCount = 0
    private var holder: String? = null
    private var holderAt = 0L
    private var candName = ""
    private var candNameCount = 0
    private var lastHolderSay = 0L
    private var possAt = 0L
    private var subOut: String? = null
    private var subIn: String? = null
    private var subAt = 0L
    private val spoken = mutableSetOf<Int>()
    private val marks = listOf(5, 15, 30, 40, 60, 70, 80, 85, 88, 92, 105)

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
        nm = getSystemService(NotificationManager::class.java)
        nm!!.createNotificationChannel(NotificationChannel("komen", "Komen Bola", NotificationManager.IMPORTANCE_LOW))
        fun act(name: String, label: String): Notification.Action {
            val pi = PendingIntent.getService(
                this, name.hashCode(), Intent(this, CaptureService::class.java).setAction(name),
                PendingIntent.FLAG_IMMUTABLE
            )
            return Notification.Action.Builder(android.R.drawable.ic_media_pause, label, pi).build()
        }
        style = Notification.BigTextStyle().bigText("Menunggu skrin game...")
        nb = Notification.Builder(this, "komen")
            .setContentTitle("Komen Bola aktif")
            .setContentText("Menunggu skrin game...")
            .setStyle(style)
            .setOnlyAlertOnce(true)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .addAction(act("HALF", "Separuh masa"))
            .addAction(act("FINISH", "Tamat"))
            .addAction(act("STOP", "Berhenti"))
        val n = nb!!.build()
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
        try {
            val vn = getSharedPreferences("p", MODE_PRIVATE).getString("voiceName", "") ?: ""
            val chosen = if (vn.isNotEmpty()) t.voices?.firstOrNull { it.name == vn } else null
            if (chosen != null) {
                t.voice = chosen
            } else {
                val best = t.voices
                    ?.filter { it.locale.language == "ms" || it.locale.language == "in" }
                    ?.sortedWith(
                        compareByDescending<android.speech.tts.Voice> { it.locale.language == "ms" }
                            .thenByDescending { it.quality }
                    )
                    ?.firstOrNull()
                if (best != null) t.voice = best
            }
        } catch (_: Exception) {}
        ttsReady = true
        say("Komentator sedia. Mulakan perlawanan!", true)
    }

    // mood: 0 biasa, 1 teruja (gol, keputusan), 2 perlahan (pantun)
    private fun say(text0: String, flush: Boolean = false, mood: Int = 0) {
        if (!ttsReady) return
        val t = tts ?: return
        val text = local(text0)
        val base = getSharedPreferences("p", MODE_PRIVATE).getInt("pitch", 100) / 100f
        when (mood) {
            1 -> { t.setPitch(base * 1.12f); t.setSpeechRate(1.2f) }
            2 -> { t.setPitch(base * 0.95f); t.setSpeechRate(0.88f) }
            else -> { t.setPitch(base); t.setSpeechRate(1.03f) }
        }
        val splitter = if (mood == 2) Regex("(?<=[.!?,])\\s+") else Regex("(?<=[.!?])\\s+")
        val parts = text.split(splitter).filter { it.isNotBlank() }
        parts.forEachIndexed { i, p ->
            val q = if (flush && i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            t.speak(p, q, null, "u" + System.nanoTime())
            if (i < parts.size - 1) {
                t.playSilentUtterance(if (mood == 2) 350L else 180L, TextToSpeech.QUEUE_ADD, "p" + System.nanoTime())
            }
        }
    }

    private fun mineName(): String {
        val side = getSharedPreferences("p", MODE_PRIVATE).getInt("mySide", 0)
        return if (side == 0) (homeName ?: "tuan rumah") else (awayName ?: "pasukan tamu")
    }

    private fun nice(s: String): String =
        s.trim().lowercase().split(" ").filter { it.isNotEmpty() }
            .joinToString(" ") { w -> w.replaceFirstChar { c -> c.uppercase() } }

    private fun local(t: String): String {
        var s = t
        val hn = homeName
        val an = awayName
        if (hn != null) s = s.replace(Regex("(?i)(pasukan )?tuan rumah"), hn)
        if (an != null) {
            s = s.replace(Regex("(?i)\\btetamu\\b"), an)
            s = s.replace(Regex("(?i)(pasukan )?\\b(tamu|pelawat)\\b"), an)
        }
        return s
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
        val now = System.currentTimeMillis()
        if (now - lastNotifAt > 2000) {
            lastNotifAt = now
            try {
                style?.bigText(msg)
                nm?.notify(1, nb!!.setContentText(msg).build())
            } catch (_: Exception) {}
        }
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

    private fun crop(bmp: Bitmap, w: Int, hh: Int, l: Int, t: Int, r: Int, b: Int): Bitmap {
        val x = w * l / 100
        val y = hh * t / 100
        val cw = (w * (r - l) / 100).coerceAtLeast(10).coerceAtMost(w - x)
        val ch = (hh * (b - t) / 100).coerceAtLeast(10).coerceAtMost(hh - y)
        return Bitmap.createBitmap(bmp, x, y, cw, ch)
    }

    private fun tick() {
        ensureReader()
        if (pending > 0) return
        val img = reader!!.acquireLatestImage() ?: return
        val score: Bitmap
        val extra: Bitmap
        var kind = 0
        try {
            val p = img.planes[0]
            val rowPad = p.rowStride - p.pixelStride * img.width
            val bmp = Bitmap.createBitmap(img.width + rowPad / p.pixelStride, img.height, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(p.buffer)
            val pr = getSharedPreferences("p", MODE_PRIVATE)
            val w = img.width
            val hh = img.height
            score = crop(bmp, w, hh, pr.getInt("left", 2), pr.getInt("top", 0), pr.getInt("right", 40), pr.getInt("bottom", 12))
            tickN++
            // kawasan tambahan dibaca bergilir: 1 = kotak PENGGANTI, 2 = label formasi + nama pemain, 3 = skrin nama pasukan
            kind = when (tickN % 4) {
                0, 2 -> 2
                1 -> 1
                else -> if (homeName == null) 3 else 1
            }
            extra = when (kind) {
                1 -> crop(bmp, w, hh, 24, 62, 76, 93)
                2 -> crop(bmp, w, hh, 38, 88, 62, 100)
                else -> crop(bmp, w, hh, 18, 64, 82, 90)
            }
        } finally {
            img.close()
        }
        pending = 2
        val k = kind
        recognizer.process(InputImage.fromBitmap(score, 0))
            .addOnSuccessListener { r -> handler?.post { pending--; handle(r.text) } }
            .addOnFailureListener { handler?.post { pending-- } }
        recognizer.process(InputImage.fromBitmap(extra, 0))
            .addOnSuccessListener { r -> handler?.post { pending--; handleExtra(k, r) } }
            .addOnFailureListener { handler?.post { pending-- } }
    }

    private fun handleExtra(kind: Int, r: Text) {
        val now = System.currentTimeMillis()
        when (kind) {
            2 -> {
                val txt = r.text
                val u = txt.uppercase()
                val st = if (u.contains("MENYERANG")) 1 else if (u.contains("BERTAHAN")) 2 else if (u.contains("SEIMBANG")) 3 else 0
                if (st != 0) {
                    if (st == candStance) candStanceCount++ else { candStance = st; candStanceCount = 1 }
                    if (candStanceCount >= 2) {
                        if (poss != st) {
                            val prev = poss
                            poss = st
                            if (prev != 0 && !ended && h >= 0) say(Stance.change(mineName(), st))
                        }
                        possAt = now
                    }
                }
                val cand = txt.lines().map { it.replace(Regex("[0-9]+"), " ").trim() }
                    .filter { l ->
                        val up = l.uppercase()
                        l.length >= 3 && l.any { c -> c.isLetter() } &&
                            !up.contains("MENYERANG") && !up.contains("BERTAHAN") && !up.contains("SEIMBANG") &&
                            l.all { c -> c.isLetter() || c == ' ' || c == '.' || c == '\'' || c == '-' }
                    }
                val raw = cand.lastOrNull()
                if (raw != null) {
                    var nm2 = raw.replace(Regex("^[A-Za-z]\\.\\s*"), "").trim()
                    if (nm2.length > 20) nm2 = nm2.split(" ").last()
                    if (nm2.length >= 3) {
                        if (nm2 == candName) candNameCount++ else { candName = nm2; candNameCount = 1 }
                        if (candNameCount >= 2) {
                            if (holder != nm2) {
                                val prev = holder
                                holder = nm2
                                if (prev != null && now - lastHolderSay > 15000 &&
                                    tts?.isSpeaking != true && !ended && h >= 0
                                ) {
                                    lastHolderSay = now
                                    say(Players.change(nm2))
                                }
                            }
                            holderAt = now
                        }
                    }
                }
            }
            3 -> {
                if (homeName != null) return
                val names = r.textBlocks.flatMap { it.lines }.mapNotNull { ln ->
                    val s = ln.text.trim()
                    val bb = ln.boundingBox
                    if (bb == null || s.length < 3 || s.any { it.isDigit() } || s != s.uppercase()) null
                    else if (s.startsWith("DLS") || s.contains("FRIENDLY") || s.contains("KETUK")) null
                    else Pair(bb.centerX(), s)
                }.sortedBy { it.first }
                if (names.size >= 2) {
                    val hn = nice(names.first().second)
                    val an = nice(names.last().second)
                    if (hn == candHome && an == candAway) candNames++ else { candHome = hn; candAway = an; candNames = 1 }
                    if (candNames >= 2) {
                        homeName = hn; awayName = an
                        say(Lines.intro(hn, an), true)
                    }
                }
            }
            1 -> {
                val text = r.text
                if (!text.contains("GANTI", true)) return
                if (now - subAt > 15000) { subOut = null; subIn = null }
                subAt = now
                val team = Regex("(?i)GANTI\\s*[-\u2013\u2014]\\s*([A-Za-z ]+)").find(text)?.groupValues?.get(1)?.trim()
                val tm = if (team.isNullOrBlank()) "pasukan ini" else nice(team)
                val names = Regex("[A-Z]\\.\\s?([A-Za-z'\\-]{3,})").findAll(text).map { it.groupValues[1] }.distinct().toList()
                if (names.isEmpty()) return
                val o = subOut
                if (o == null) {
                    subOut = names[0]
                    say(Lines.subOut(tm, names[0]))
                } else if (subIn == null) {
                    val n2 = names.firstOrNull { !it.equals(o, true) }
                    if (n2 != null) { subIn = n2; say(Lines.subIn(tm, o, n2)) }
                }
            }
        }
    }
        private fun handle(raw: String) {
        val t = raw.replace("\n", " ")
        show((if (t.isBlank()) "(tiada teks dikesan)" else "Baca: " + t.take(80)) + "\nSkor ${h}-${a}  Minit $maxMinute\nPasukan: ${homeName} lwn ${awayName}  Formasi: $poss  Pemain: ${holder}")

        if (ftRegex.containsMatchIn(t)) ftHits++ else ftHits = 0
        if (htRegex.containsMatchIn(t)) htHits++ else htHits = 0
        if (htHits >= 2) halfTime()

        timeRegex.find(t)?.let {
            val m = it.groupValues[1].toIntOrNull() ?: 0
            val ok = (maxMinute == 0 && m in 1..125) || (m >= maxMinute && m <= maxMinute + 6)
            if (ok) {
                maxMinute = m; lowCount = 0
            } else if (m in 1..125 && m < maxMinute - 10) {
                lowCount++
                if (lowCount >= 5) { maxMinute = m; lowCount = 0; spoken.clear() }
            }
            checkMarks()
        }

        // tamat hanya bila teks FT dikesan 2 kali berturut-turut dan skor sudah diketahui
        if (ftHits >= 2 && h >= 0 && (maxMinute >= 80 || maxMinute == 0)) { finishMatch(); return }

        val m = scoreRegex.find(t) ?: return
        val nh = m.groupValues[1].toInt()
        val na = m.groupValues[2].toInt()
        if (nh > 15 || na > 15) return

        if (nh == candH && na == candA) candCount++ else { candH = nh; candA = na; candCount = 1 }
        if (candCount < 2) return

        if (h == -1) {
            h = nh; a = na
            matchStart = System.currentTimeMillis()
            nextFill = matchStart + 12000
            if (nh == 0 && na == 0 && maxMinute <= 3) say(Lines.kickoff(), true, 1)
            return
        }

        if (nh == 0 && na == 0 && h + a > 0 && candCount >= 3) {
            h = 0; a = 0; ended = false; halfDone = false; maxMinute = 0; spoken.clear()
            matchStart = System.currentTimeMillis()
            say(Lines.kickoff(), true, 1)
            nextFill = matchStart + 20000
            return
        }
        if (nh == h && na == a) { if (!ended) maybeFill(); return }

        if (nh + na == h + a + 1 && nh >= h && na >= a) {
            ended = false
            val left = nh > h
            h = nh; a = na
            say(Commentary.goal(left, nh, na), true, 1)
            nextFill = System.currentTimeMillis() + 15000
        } else if (!ended && candCount >= 4) {
            h = nh; a = na
        }
    }

    private fun maybeFill() {
        val pr = getSharedPreferences("p", MODE_PRIVATE)
        if (!pr.getBoolean("filler", true) || ended) return
        val now = System.currentTimeMillis()
        if (now < nextFill) return
        nextFill = now + 14000 + Random.nextLong(10000)
        if (tts?.isSpeaking == true) return
        val early = now - matchStart < 90000 && maxMinute <= 12
        val mine = mineName()
        val hd = holder
        val roll = Random.nextInt(100)
        val line = if (early && roll < 70) {
            Lines.early()
        } else if (hd != null && now - holderAt < 8000 && roll < 45) {
            Players.ball(hd)
        } else if (poss != 0 && now - possAt < 10000 && roll < 70) {
            when (poss) {
                1 -> if (Random.nextInt(100) < 60) Lines.attack(mine) else Stance.steady(mine, 1)
                2 -> if (Random.nextInt(100) < 60) Lines.defend(mine) else Stance.steady(mine, 2)
                else -> Stance.steady(mine, 3)
            }
        } else when (Random.nextInt(100)) {
            in 0..24 -> Extras.situation(h, a, maxMinute)
            in 25..64 -> Lines.general()
            in 65..84 -> Extras.filler()
            else -> Commentary.filler()
        }
        say(line)
    }

    private fun checkMarks() {
        if (h < 0 || ended) return
        for (mk in marks) {
            if (mk in spoken || mk > maxMinute) continue
            spoken.add(mk)
            if (maxMinute - mk <= 4) {
                say(if (mk >= 90) Lines.extraTime() else Extras.milestone(mk, h, a), false, 1)
                nextFill = System.currentTimeMillis() + 12000
            }
        }
    }

    private fun halfTime() {
        if (halfDone || ended) return
        halfDone = true
        say(Lines.halfTime(), true)
    }

    private fun finishMatch() {
        if (ended) return
        ended = true
        if (h < 0) { say("Wisel penamat dibunyikan! Terima kasih kerana mengikuti perlawanan ini.", true); return }
        val lines = Commentary.fullTime(h, a)
        lines.forEachIndexed { idx, s ->
            say(s, idx == 0, when (idx) { 0, 1 -> 1; 3 -> 2; else -> 0 })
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
