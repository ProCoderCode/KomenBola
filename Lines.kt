package com.komen.bola

import kotlin.random.Random

object Lines {
    private val recent = ArrayDeque<String>()

    private fun pick(l: List<String>): String {
        val c = l.filter { it !in recent }.ifEmpty { l }
        val s = c.random()
        recent.addLast(s)
        if (recent.size > 20) recent.removeFirst()
        return s
    }

    // ---------- Pengenalan pasukan ({A} = pasukan kiri, {B} = pasukan kanan) ----------
    private val introL = listOf(
        "Selamat datang ke perlawanan malam ini! {A} berdepan {B}, dan ia bakal jadi pertembungan yang menarik!",
        "Para penyokong sudah memenuhi stadium untuk menyaksikan {A} menentang {B}!",
        "Dua pasukan sudah berada di terowong, {A} dan {B} bersedia untuk berentap!",
        "Inilah dia pertemuan yang dinanti-nantikan, {A} lawan {B}!",
        "Malam yang indah untuk bola sepak! {A} menjadi hos kepada {B}.",
        "Selamat malam semua! Kita bakal menyaksikan aksi antara {A} dan {B}.",
        "Pemain kedua-dua pasukan, {A} dan {B}, mula melangkah masuk ke padang!",
        "{A} dan {B} sedia bertarung. Siapa yang akan tersenyum pada akhir perlawanan?",
        "Atmosfera memang luar biasa menjelang wisel pertama antara {A} dan {B}!",
        "Seronok betul! {A} dan {B} bakal memberikan satu perlawanan yang menghiburkan malam ini."
    )

    // ---------- Kick-off ----------
    private val kickL = listOf(
        "Wisel pertama ditiup, dan bola mula bergolek!",
        "Aksi bermula! Kedua-dua pasukan terus bergerak.",
        "Bola disepak ke belakang, permulaan yang tenang.",
        "Perlawanan telah bermula, dan semua mata tertumpu ke padang!",
        "Dan kita mulakan aksi malam ini!",
        "Pengadil meniup wisel, dan perlawanan kini berjalan!",
        "Tiada masa untuk membazir, kedua-dua pasukan terus bergerak!",
        "Selamat menyaksikan, perlawanan sudah pun bermula!",
        "Wisel berbunyi, dan penyokong bangkit bersorak!",
        "Bola bergolek dari bulatan tengah, aksi pun bermula.",
        "Mari kita lihat siapa yang mampu menguasai tempo sejak minit pertama.",
        "Satu perlawanan yang penuh harapan bagi kedua-dua pasukan bermula sekarang!",
        "Tepat pada masanya, wisel permulaan dibunyikan!",
        "Kedua-dua jurulatih memerhati penuh tumpuan dari tepi padang.",
        "Tiada yang mahu melakukan kesilapan di minit-minit pertama ini."
    )

    // ---------- Minit-minit awal ----------
    private val earlyL = listOf(
        "Kedua-dua pasukan bermain dengan berhati-hati, meraba tempo lawan.",
        "Bola dimainkan perlahan di bahagian tengah padang.",
        "Tiada yang mahu terburu-buru di awal permainan.",
        "Masing-masing menilai kekuatan lawan di minit-minit pertama.",
        "Beberapa hantaran pendek untuk memanaskan permainan.",
        "Pemain tengah mula mengatur rentak permainan.",
        "Pertahanan kedua-dua pasukan masih tersusun rapi.",
        "Tiada tekanan lagi setakat ini, hanya permainan penguasaan bola.",
        "Mereka masih mencari jalan terbaik untuk membuka permainan.",
        "Para pemain masih dalam fasa memanaskan badan.",
        "Bola berlegar di separuh padang sendiri sebelum menyerang.",
        "Kedua-dua pihak nampak yakin dengan strategi masing-masing.",
        "Peluang awal masih belum muncul, tapi tempo mula meningkat.",
        "Aksi perlahan, tapi penuh perhitungan.",
        "Masih terlalu awal untuk menilai siapa yang lebih berbahaya."
    )

    // ---------- Menyerang ({T} = pasukan yang menyerang) ----------
    private val attackL = listOf(
        "{T} mara ke hadapan dengan penuh keyakinan.",
        "{T} menguasai bola dan membina serangan dari belakang.",
        "Barisan serangan {T} bergerak pantas ke kawasan lawan.",
        "{T} sabar menunggu ruang untuk menembusi pertahanan.",
        "Bola kini di kaki pemain {T}, mereka mencari jalan ke hadapan.",
        "{T} menekan dengan ramai pemain ke bahagian lawan.",
        "{T} mengawal tempo dan menguasai penguasaan bola.",
        "Serangan demi serangan dibina oleh {T}.",
        "{T} cuba membuka pertahanan lawan dengan hantaran pantas.",
        "Nampaknya {T} mahukan gol dan terus bergerak ke hadapan.",
        "{T} menyerang melalui sayap, mencari ruang untuk bawa masuk bola.",
        "Pemain tengah {T} mengatur langkah untuk serangan seterusnya.",
        "{T} membawa bola ke separuh padang lawan dengan yakin.",
        "{T} bermain dengan sabar, tidak tergesa-gesa.",
        "Tekanan daripada {T} semakin meningkat.",
        "{T} kini menguasai separuh padang lawan.",
        "Para penyerang {T} bergerak aktif mencari ruang.",
        "{T} cuba mencari celah di antara barisan pertahanan.",
        "{T} bergerak naik beramai-ramai, pertahanan lawan perlu berhati-hati.",
        "Aksi menyerang yang menarik daripada {T}.",
        "{T} masih mengekalkan tekanan ke atas lawan.",
        "Bola bergerak laju dalam kalangan pemain {T}.",
        "{T} sedang membina sesuatu yang berbahaya di sini.",
        "Gerakan balas yang pantas daripada {T}!",
        "{T} tidak memberi ruang kepada lawan untuk bernafas.",
        "{T} mencuba pelbagai cara untuk menembusi tembok pertahanan.",
        "Para penyokong {T} mula bersorak apabila pasukan mereka menyerang.",
        "{T} terus menekan, ada peluang yang bakal terbuka.",
        "{T} memintas lawan dengan gerakan yang licin.",
        "{T} kini dalam mod menyerang sepenuhnya."
    )

    // ---------- Bertahan ({T} = pasukan yang bertahan) ----------
    private val defendL = listOf(
        "{T} berundur ke belakang dan menutup ruang dengan kemas.",
        "Barisan pertahanan {T} berjaga-jaga dengan penuh tumpuan.",
        "{T} menahan asakan lawan dengan tenang.",
        "{T} bertahan dalam bentuk yang padat, tak beri ruang.",
        "Pertahanan {T} nampak kukuh buat masa ini.",
        "{T} tidak mahu mengambil risiko di kawasan sendiri.",
        "{T} menunggu peluang untuk melancarkan serangan balas.",
        "Pemain-pemain {T} turun membantu pertahanan.",
        "{T} cuba merampas bola dan menamatkan tekanan lawan.",
        "Barisan belakang {T} berkomunikasi dengan baik.",
        "{T} berusaha menutup setiap laluan hantaran.",
        "{T} bertahan dengan disiplin yang tinggi.",
        "{T} perlu lebih berhati-hati, lawan semakin menekan.",
        "{T} membersihkan bola dari kawasan bahaya.",
        "Penjaga gol {T} mengatur barisan pertahanan dengan penuh yakin.",
        "{T} menyusun semula barisan pertahanan selepas tekanan tadi.",
        "{T} berusaha memutuskan aliran hantaran lawan.",
        "{T} bertahan rapat, hanya menunggu masa yang sesuai untuk bertindak balas.",
        "Pemain tengah {T} membantu menutup ruang di depan pertahanan.",
        "{T} kini di bawah tekanan, mereka perlu kekal tenang.",
        "{T} memaksa lawan bermain ke tepi.",
        "Pertahanan {T} berjaya mengganggu rentak serangan lawan.",
        "{T} nampak bersedia untuk menerima tekanan seterusnya.",
        "{T} bertahan dalam, semua pemain berada di belakang bola.",
        "Susunan pertahanan {T} masih utuh setakat ini."
    )

    // ---------- Umum: mengiring bola, hantaran, suasana, momentum ----------
    private val generalL = listOf(
        "Pemain tengah mengiring bola dengan tenang, mencari ruang untuk hantaran.",
        "Bola dikawal rapat di kaki, pemain itu cuba melepasi pengadang.",
        "Dengan gerakan kaki yang licik, pemain itu mengiring bola ke tepi.",
        "Pemain sayap mengiring bola menyusuri garisan tepi.",
        "Bola diiring perlahan-lahan ke tengah padang.",
        "Satu gelecek yang cantik, tapi pertahanan masih berjaga-jaga.",
        "Pemain itu mengiring bola dengan yakin, tak mahu cepat-cepat melepaskannya.",
        "Dia memperlahankan rentak, menunggu rakan sepasukan membuka ruang.",
        "Bola melekat di kaki, kawalan yang cukup kemas.",
        "Pemain itu cuba mengelirukan lawan dengan perubahan arah mengejut.",
        "Mengiring bola ke kawasan pertahanan lawan, nampak penuh keyakinan.",
        "Dua pemain lawan mengepung, tapi bola masih selamat di kakinya.",
        "Dia menyorokkan bola daripada lawan dengan badannya, kawalan yang bagus.",
        "Pemain itu berpusing dan meneruskan larian, bola masih dalam kawalan.",
        "Gerakan yang licin, bola bergerak seiring langkah kakinya.",
        "Dia mengiring bola ke tengah, mencari sudut untuk hantaran seterusnya.",
        "Kawalan bola yang mengagumkan di bawah tekanan lawan.",
        "Pemain itu tak tergesa-gesa, dia membaca permainan dahulu.",
        "Bola diiring ke hadapan beberapa langkah, ruang mula terbuka.",
        "Larian yang bertenaga, bola dibawa laju menuju ke kawasan lawan.",
        "Dia cuba melepasi pemain pertahanan dengan satu gerakan tipu.",
        "Bola dibawa ke sayap, ada ruang luas di sebelah sana.",
        "Pemain itu menahan bola seketika, menunggu rakannya naik membantu.",
        "Satu sentuhan lembut dan bola kekal dalam kawalannya.",
        "Dia mengiring bola ke belakang untuk memulakan semula serangan.",
        "Pergerakan yang pintar, lawan tak sempat merampas bola.",
        "Bola terus dikawal, pemain itu mencari-cari pilihan hantaran.",
        "Mengiring bola dengan sabar, dia tahu apa yang dia mahukan.",
        "Satu gerakan yang menarik, penonton mula bersorak kecil.",
        "Dia menukar kaki dan membawa bola ke arah yang berlainan.",
        "Hantaran pendek yang kemas dari kaki ke kaki.",
        "Bola dihantar ke sayap, satu pilihan yang bijak.",
        "Hantaran diagonal ke ruang kosong, cukup berbahaya jika disambut.",
        "Pasukan ini bermain dengan sabar, bola bergerak dari satu pemain ke pemain lain.",
        "Satu hantaran menyusur ke tengah, mencari rakan yang bebas.",
        "Hantaran ke belakang untuk mengubah arah serangan.",
        "Bola dihantar jauh ke hadapan, harap-harap ada yang sempat mengejarnya.",
        "Hantaran satu-dua yang cantik di tengah padang.",
        "Bola bergerak laju, hantaran demi hantaran tanpa lawan sempat menyentuhnya.",
        "Hantaran lintang dilepaskan, tapi masih jauh dari sasaran.",
        "Pemain tengah mengatur hantaran dengan tenang.",
        "Bola dihantar ke kawasan kosong, tapi lawan sempat membaca.",
        "Hantaran yang agak lemah, hampir sahaja dirampas lawan.",
        "Bola berpindah dari sayap kiri ke sayap kanan dengan pantas.",
        "Mereka bermain dengan yakin, setiap hantaran nampak dirancang.",
        "Hantaran tinggi ke hadapan, tapi pertahanan lawan bersedia.",
        "Bola dimainkan semula ke penjaga gol untuk memulakan serangan dari belakang.",
        "Satu hantaran bijak membuka ruang di tengah padang.",
        "Hantaran terus ke penyerang, tetapi sudut agak sempit.",
        "Mereka masih mencari hantaran terakhir yang tepat.",
        "Penonton di stadium tak henti-henti menyanyi menyokong pasukan masing-masing.",
        "Suasana semakin hangat di tepi padang.",
        "Bunyi sorakan bergema di seluruh stadium.",
        "Lampu limpah menyinari padang, satu malam yang cukup sesuai untuk bola sepak.",
        "Jurulatih bangun dari bangku, memberi arahan dengan penuh semangat.",
        "Para penyokong bangun berdiri, mereka dapat merasakan sesuatu bakal berlaku.",
        "Kesesakan di tengah padang membuatkan perlawanan ini nampak sengit.",
        "Rumput padang nampak sempurna, permukaan yang bagus untuk permainan pantas.",
        "Gendang dan nyanyian penyokong terus memeriahkan suasana.",
        "Kamera menangkap wajah tegang para pemain simpanan di bangku.",
        "Satu malam yang menarik untuk menyaksikan bola sepak!",
        "Para pemain simpanan memanaskan badan di tepi padang.",
        "Seluruh stadium menahan nafas menunggu apa yang akan berlaku seterusnya.",
        "Perlawanan ini benar-benar mengundang debaran.",
        "Para penyokong tak kisah dengan keadaan, mereka tetap bersorak sepanjang masa.",
        "Tekanan mula dirasai oleh barisan pertahanan.",
        "Permainan kini bergerak lebih pantas daripada tadi.",
        "Salah satu pasukan mula menguasai tempo permainan.",
        "Momentum nampak mula berubah, kita lihat siapa yang mengambil kesempatan.",
        "Kedua-dua pasukan bertukar-tukar penguasaan bola dengan pantas.",
        "Tak ada pasukan yang mahu memberi ruang, perlawanan ini sengit.",
        "Setiap pertembungan di tengah padang dituntut dengan penuh semangat.",
        "Satu kesilapan kecil sahaja boleh mengubah segalanya malam ini.",
        "Pasukan yang tenang akan menang dalam perlawanan sebegini.",
        "Struktur permainan kedua-dua pasukan nampak kemas dan teratur.",
        "Mereka sedang mencari ruang untuk melakukan serangan balas.",
        "Tekanan tinggi di bahagian tengah padang membuatkan hantaran jadi sukar.",
        "Perlawanan ini boleh berpihak kepada sesiapa sahaja.",
        "Kedua-dua pasukan berhati-hati, tidak mahu membuat kesilapan.",
        "Satu perlawanan yang menuntut kecergasan dan ketenangan."
    )

    // ---------- Masa tambahan ----------
    private val extraL = listOf(
        "Masa tambahan sudah bermula, setiap saat kini sangat berharga!",
        "Kita sudah memasuki masa tambahan, tekanan semakin memuncak!",
        "Perlawanan belum berakhir, masa tambahan masih berjalan!",
        "Kedua-dua pasukan nampak keletihan, tapi semangat masih tinggi di masa tambahan ini.",
        "Satu kesilapan di masa tambahan boleh menjadi harga yang mahal.",
        "Para penyokong menahan nafas, masa tambahan penuh debaran!",
        "Tenaga mula berkurangan, tetapi tiada pasukan yang mahu mengalah.",
        "Masa tambahan, semua pemain memberikan segala yang mereka ada.",
        "Setiap hantaran dan setiap rampasan bola kini jauh lebih bermakna.",
        "Jurulatih di tepi padang memberi arahan terakhir untuk masa tambahan ini."
    )

    // ---------- Separuh masa ----------
    private val halfL = listOf(
        "Separuh masa pertama berakhir, kedua-dua pasukan masuk ke bilik persalinan.",
        "Wisel rehat ditiup, masa untuk jurulatih menukar rancangan.",
        "Pemain keluar dari padang dengan nafas termengah-mengah.",
        "Rehat separuh masa! Banyak yang perlu dibincangkan oleh kedua-dua pasukan.",
        "Penyokong mengambil peluang ini untuk berehat sebentar.",
        "Separuh masa sudah tamat, apa kejutan yang menanti di separuh masa kedua?",
        "Rehat! Masa untuk mengisi tenaga dan menyusun semula strategi.",
        "Kita ke separuh masa, perlawanan masih terbuka untuk sesiapa sahaja."
    )

    // ---------- Pertukaran pemain ----------
    private val subOutL = listOf(
        "Pertukaran untuk {T}! {OUT} dipanggil keluar dari padang.",
        "{T} membuat pertukaran, {OUT} akan meninggalkan padang.",
        "Jurulatih {T} mengambil keputusan menukar pemain, {OUT} keluar.",
        "Pergantian pemain untuk {T}, giliran {OUT} untuk berehat.",
        "{OUT} diganti, jurulatih {T} mahu membawa tenaga baharu.",
        "Papan pertukaran diangkat, {OUT} meninggalkan padang untuk {T}.",
        "Satu pertukaran dibuat oleh {T}, {OUT} perlu keluar.",
        "{T} menukar pemain, tempat {OUT} akan diambil alih sebentar lagi."
    )
    private val subInL = listOf(
        "Masuk menggantikan {OUT} ialah {IN}!",
        "{IN} memasuki padang untuk menggantikan {OUT}.",
        "Tenaga baharu untuk {T}, {IN} kini di dalam padang!",
        "{IN} mengambil alih tempat {OUT}, mari lihat apa yang dia boleh lakukan.",
        "Pemain simpanan {IN} masuk, {T} berharap dia membawa perubahan.",
        "Dan {IN} sudah bersedia di padang menggantikan {OUT}."
    )

    // ---------- Fungsi ----------
    fun intro(a: String, b: String) = pick(introL).replace("{A}", a).replace("{B}", b)
    fun kickoff(): String =
        if (Random.nextInt(100) < 50) Opening.kickoff() else pick(kickL) + " " + pick(earlyL)
    fun early(): String = if (Random.nextBoolean()) Opening.early() else pick(earlyL)
    fun attack(team: String) = pick(attackL).replace("{T}", team)
    fun defend(team: String) = pick(defendL).replace("{T}", team)
    fun general() = pick(generalL)
    fun extraTime() = pick(extraL)
    fun halfTime(): String = if (Random.nextBoolean()) Commentary.halfTime() else pick(halfL)
    fun subOut(team: String, out: String) = pick(subOutL).replace("{T}", team).replace("{OUT}", out)
    fun subIn(team: String, out: String, inn: String) =
        pick(subInL).replace("{T}", team).replace("{OUT}", out).replace("{IN}", inn)
}
