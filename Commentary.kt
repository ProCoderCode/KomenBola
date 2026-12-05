package com.komen.bola

import kotlin.math.abs

object Commentary {
    private val recent = ArrayDeque<String>()

    private fun pick(l: List<String>): String {
        val c = l.filter { it !in recent }.ifEmpty { l }
        val s = c.random()
        recent.addLast(s)
        if (recent.size > 12) recent.removeFirst()
        return s
    }

    private fun fill(s: String, who: String, h: Int, a: Int) =
        s.replace("{S}", who).replace("{H}", h.toString()).replace("{A}", a.toString())

    private val kickoff = listOf(
        "Perlawanan bermula! Bola sudah digelek di bulatan tengah, jom kita tengok apa yang kedua-dua pasukan ada malam ni!",
        "Wisel dibunyikan, aksi bermula! Suasana memang hangat, penyokong dah tak sabar!"
    )

    private val first = listOf(
        "Gooool! {S} yang membuka tirai jaringan! Kedudukan {H} lawan {A}!",
        "Masuk! Masuk! {S} dah mendahului! Penyudah yang cukup tenang, {H} lawan {A}!",
        "Gol pertama perlawanan! {S} tak bagi peluang terlepas, {H} lawan {A}!",
        "Gooool! Jaring bergegar! {S} yang menjaringkan gol pembukaan, {H} lawan {A}!"
    )
    private val equal = listOf(
        "Gooool! {S} balas semula! Kedudukan seri {H} sama {A}, perlawanan jadi terbuka balik!",
        "Itu dia gol penyamaan! {S} tak mahu mengalah, {H} sama {A}!",
        "Bangkit semula! {S} samakan kedudukan, {H} sama {A}! Semangat juang yang hebat!",
        "Gooool! Sekejap je dah berbalas! {H} sama {A}, tegang betul perlawanan ni!"
    )
    private val lead = listOf(
        "Gooool! {S} ke depan! Kedudukan {H} lawan {A}, mereka ambil alih kendali!",
        "Penyudah yang bersih! {S} mendahului {H} lawan {A}, kelas betul!",
        "Gol penentu arah? {S} di depan, {H} lawan {A}!",
        "Masuk lagi! {S} kini mendahului, {H} lawan {A}, pertahanan lawan tersilap tadi!"
    )
    private val extend = listOf(
        "Gooool! {S} tambah lagi! Jurang makin melebar, {H} lawan {A}!",
        "Dua gol di depan! {S} semakin yakin, {H} lawan {A}!",
        "Pertahanan lawan nampak goyah! {S} jaring lagi, {H} lawan {A}!",
        "Kelas! {S} menggandakan kelebihan, {H} lawan {A}!"
    )
    private val rout = listOf(
        "Ya Allah, hujan gol! {S} benar-benar mengamuk, {H} lawan {A}! Ini dah jadi pesta jaringan!",
        "Sudah tak terkejar! {S} mara tanpa belas kasihan, {H} lawan {A}!",
        "Gooool lagi! {H} lawan {A}, pertahanan lawan dah berkecai!"
    )
    private val pullBack = listOf(
        "Gooool! {S} kurangkan defisit, {H} lawan {A}! Masih ada harapan!",
        "Gol saguhati? Jangan cakap macam tu, {S} masih bernyawa! {H} lawan {A}!",
        "Satu gol dibalas! {S} bangkit sikit demi sedikit, {H} lawan {A}!"
    )
    private val halfTime = listOf(
        "Wisel separuh masa dibunyikan! Masa untuk kedua-dua jurulatih menukar taktik di bilik persalinan.",
        "Separuh masa pertama tamat! Banyak yang boleh diperbaiki, kita jumpa semula sebentar lagi.",
        "Rehat! Pemain ambil nafas, kita tengok apa strategi baru di separuh masa kedua."
    )
    private val filler = listOf(
        "Bola dikawal kemas di tengah padang, kedua-dua pasukan masih mencari ruang.",
        "Tekanan tinggi daripada barisan penyerang, pertahanan perlu lebih berhati-hati.",
        "Hantaran pendek, sabar membina serangan, itu yang kita mahu tengok.",
        "Penyokong di stadium mula bising, mereka mahukan gol!",
        "Tempo permainan semakin laju sekarang, nafas pemain mula kedengaran.",
        "Bola lencong keluar, sepakan dari tepi untuk pasukan yang menyerang.",
        "Penjaga gol sentiasa berjaga-jaga, tak boleh leka walau sesaat.",
        "Kedua-dua pasukan bertukar-tukar serangan, perlawanan ini memang seronok ditonton.",
        "Jarak antara barisan pertahanan dan tengah mula renggang, ruang yang bagus untuk dieksploitasi.",
        "Pemain tengah cuba menggerakkan bola ke sayap, nampak ada peluang di situ.",
        "Disiplin pertahanan perlu dijaga, satu kesilapan kecil boleh jadi mahal.",
        "Aksi sengit di tengah padang, setiap inci diperebutkan!"
    )

    private val winClose = listOf(
        "Kemenangan tipis tapi cukup manis untuk {S}! Tiga mata dikutip dengan penuh perjuangan.",
        "{S} mengerah segala tenaga dan hasilnya berbaloi! Menang dengan skor tipis, saraf memang tegang!",
        "Perlawanan yang sengit sampai ke minit akhir! {S} keluar sebagai pemenang."
    )
    private val winBig = listOf(
        "Satu persembahan dominan daripada {S}! Menang besar dengan skor {H} lawan {A}, lawan langsung tak berdaya!",
        "Pasukan lawan dibantai teruk! {S} benar-benar mengajar pelajaran malam ni!",
        "Kelas tersendiri! {S} menunjukkan siapa bos sebenar, kemenangan yang meyakinkan!"
    )
    private val draw00 = listOf(
        "Kosong sama kosong. Pertahanan kedua-dua pasukan memang kukuh, sukar ditembusi malam ni.",
        "Tiada gol, tapi bukan tak ada aksi! Kedua-dua penjaga gol layak dapat pujian."
    )
    private val drawScore = listOf(
        "Seri dan berkongsi mata! Kedua-dua pasukan memberikan segalanya, keputusan yang adil.",
        "Tiada pemenang malam ni! Perlawanan yang penuh debaran dan berakhir seri.",
        "Satu mata sebuah pasukan, kita lihat siapa yang lebih kecewa dengan keputusan ni."
    )

    private val pantunWin = listOf(
        "Burung merbuk terbang ke dahan, hinggap sekejap di pokok jati. Kemenangan ini satu kejayaan, lawan pun terpaksa memuji.",
        "Sirih pinang di atas dulang, dibawa pulang ke dalam rumah. Menang tipis pun tetap menang, janji pulang membawa tuah."
    )
    private val pantunBigWin = listOf(
        "Tinggi sungguh gunung Ledang, tempat orang berkelah ramai. Menang besar bukan kepalang, pertahanan lawan habis berkecai."
    )
    private val pantunDraw = listOf(
        "Kuih seri dimakan petang, hidang bersama teh dan kopi. Sama kuat sama garang, seri begini pun puas hati."
    )
    private val pantunLoss = listOf(
        "Pokok pulai di tepi telaga, daunnya gugur ditiup bayu. Kalah hari ini tak mengapa, esok bangkit dengan semangat baru.",
        "Anak ikan dimakan ikan, ikan kembung dalam raga. Kalah menang dalam permainan, semangat sukan jangan dilupa."
    )
    private val pantunBigLoss = listOf(
        "Layang-layang terbang di awan, putus tali jatuh ke paya. Kekalahan ini jadikan teladan, esok kita bangkit gagah perkasa."
    )

    fun kickoff() = pick(kickoff)
    fun halfTime() = pick(halfTime)
    fun filler() = pick(filler)

    fun goal(left: Boolean, h: Int, a: Int): String {
        val who = if (left) "tuan rumah" else "pasukan tamu"
        val s = if (left) h else a
        val o = if (left) a else h
        val after = s - o
        val list = when {
            h + a == 1 -> first
            after == 0 -> equal
            after < 0 -> pullBack
            after >= 3 -> rout
            after >= 2 -> extend
            else -> lead
        }
        return fill(pick(list), who, h, a)
    }

    fun fullTime(h: Int, a: Int): List<String> {
        val out = mutableListOf("Wisel penamat dibunyikan! Keputusan akhir, tuan rumah $h, pasukan tamu $a.")
        val diff = h - a
        val who = if (diff > 0) "tuan rumah" else "pasukan tamu"
        out += when {
            h == 0 && a == 0 -> pick(draw00)
            diff == 0 -> pick(drawScore)
            abs(diff) >= 3 -> fill(pick(winBig), who, h, a)
            else -> fill(pick(winClose), who, h, a)
        }
        val p = when {
            diff == 0 -> pantunDraw
            diff >= 3 -> pantunBigWin
            diff > 0 -> pantunWin
            diff <= -3 -> pantunBigLoss
            else -> pantunLoss
        }
        out += "Dan sebelum kita berpisah, ini pantun daripada saya."
        out += p.random()
        out += "Itulah dia! Jumpa lagi di perlawanan akan datang!"
        return out
    }
}
