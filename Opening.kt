package com.komen.bola

object Opening {
    private val recent = ArrayDeque<String>()

    private fun pick(l: List<String>): String {
        val c = l.filter { it !in recent }.ifEmpty { l }
        val s = c.random()
        recent.addLast(s)
        if (recent.size > 10) recent.removeFirst()
        return s
    }

    // Diucapkan sekali bila perlawanan bermula
    private val kickoff = listOf(
        "Dan wisel dibunyikan! Perlawanan kini bermula!",
        "Kedua-dua pasukan sudah bersedia untuk berentap.",
        "Kita bakal menyaksikan satu perlawanan yang cukup menarik.",
        "Inilah saat yang dinantikan oleh para penyokong!",
        "Pengadil memberikan isyarat dan permainan diteruskan.",
        "Kedua-dua pasukan kelihatan cukup bersemangat."
    )

    // Diucapkan semasa minit-minit awal permainan
    private val early = listOf(
        "Bola kini berada dalam kawalan pasukan tuan rumah.",
        "Permulaan yang cukup berhati-hati daripada kedua-dua pasukan.",
        "Pasukan pelawat cuba menguasai permainan sejak awal.",
        "Serangan pertama mula dibina dari bahagian tengah.",
        "Pasukan tuan rumah cuba mengawal tempo permainan.",
        "Bola dihantar ke bahagian sayap kanan.",
        "Permainan bermula dengan hantaran pendek yang kemas.",
        "Mereka tidak mahu mengambil sebarang risiko pada awal permainan.",
        "Suasana stadium semakin meriah!",
        "Kedua-dua pasukan sedang mencari rentak permainan.",
        "Satu permulaan yang cukup menarik setakat ini.",
        "Pasukan pelawat mula meningkatkan tekanan.",
        "Bola kini bergerak pantas dari satu pemain ke pemain lain.",
        "Perlawanan ini masih terbuka untuk kedua-dua pasukan."
    )

    fun kickoff(): String = pick(kickoff) + " " + pick(early)
    fun early(): String = pick(early)
}
