package com.komen.bola

object Extras {
    private val recent = ArrayDeque<String>()

    private fun pick(l: List<String>): String {
        val c = l.filter { it !in recent }.ifEmpty { l }
        val s = c.random()
        recent.addLast(s)
        if (recent.size > 14) recent.removeFirst()
        return s
    }

    private fun f(s: String, h: Int, a: Int) =
        s.replace("{H}", h.toString()).replace("{A}", a.toString())

    private val fillers = listOf(
        "Bola bergolek ke sayap, ada ruang untuk bawa masuk umpan.",
        "Pemain tengah cuba mencari ruang untuk hantaran menembusi.",
        "Pertahanan berundur kemas, tak beri ruang langsung.",
        "Sepakan bebas di kawasan bahaya? Tak, hakim kata teruskan permainan.",
        "Bola lantun di tengah padang, kedua-dua pihak berebut.",
        "Barisan belakang berhati-hati, tak mahu ambil risiko.",
        "Serangan balas pantas! Tapi pertahanan sempat menutup ruang.",
        "Penyokong di tepi padang bersorak, mereka dah mula rasa debaran.",
        "Hantaran lintang ke kotak penalti, tapi dibersihkan pertahanan.",
        "Jurulatih di tepi padang tak henti memberi arahan.",
        "Rembatan dari jauh! Tapi melambung tinggi ke atas palang.",
        "Sepak sudut untuk pasukan penyerang, semua pemain naik ke kotak penalti.",
        "Tackle yang keras di tengah padang, nasib baik tiada pelanggaran.",
        "Penjaga gol cuba mengatur barisan pertahanan, nampak cemas sedikit.",
        "Tempo makin laju, kedua-dua pasukan nampak tak mahu mengalah."
    )

    fun filler() = pick(fillers)

    fun situation(h: Int, a: Int, min: Int): String {
        val d = h - a
        val late = min >= 75
        val l = when {
            late && d == 0 -> listOf(
                "Masa semakin suntuk dan kedudukan masih {H} sama {A}! Satu gol boleh jadi penentu!",
                "Tegang di minit-minit akhir, {H} sama {A}, siapa yang akan buat pecah dulu?"
            )
            late && d > 0 -> listOf(
                "Tuan rumah cuba mempertahankan kelebihan {H} lawan {A}, tetamu menekan hebat!",
                "Tuan rumah nampak mahu kunci perlawanan, tapi tetamu belum mengaku kalah!"
            )
            late -> listOf(
                "Masa semakin suntuk untuk tuan rumah yang ketinggalan {H} lawan {A}, mereka kena cari gol sekarang!",
                "Tuan rumah mara beramai-ramai, mereka tak ada pilihan lain, mesti jaring!"
            )
            d == 0 && h + a == 0 -> listOf(
                "Masih kosong sama kosong, belum ada yang berjaya menembusi pertahanan.",
                "Belum ada gol, tapi kedua-dua pasukan nampak berbahaya bila menyerang."
            )
            d == 0 -> listOf(
                "Kedudukan seri {H} sama {A}, perlawanan ini masih terbuka luas.",
                "Sama kuat {H} sama {A}, tak ada pasukan yang mahu memberi ruang."
            )
            d > 0 -> listOf(
                "Tuan rumah mendahului {H} lawan {A}, tapi tetamu masih berbahaya.",
                "Tuan rumah di depan {H} lawan {A}, jangan leka sekarang!"
            )
            else -> listOf(
                "Pasukan tamu mendahului {A} lawan {H}, tuan rumah perlu bangkit.",
                "Tuan rumah ketinggalan {H} lawan {A}, mereka perlu tingkatkan tekanan."
            )
        }
        return f(pick(l), h, a)
    }

    fun milestone(mark: Int, h: Int, a: Int): String {
        val intro = when (mark) {
            5 -> "Lima minit pertama berlalu."
            15 -> "Suku jam sudah berlalu."
            30 -> "Setengah jam berlalu."
            40 -> "Menjelang rehat."
            60 -> "Sejam sudah berlalu."
            70 -> "Dua puluh minit lagi."
            80 -> "Minit kelapan puluh!"
            85 -> "Minit-minit akhir!"
            else -> "Hampir tamat!"
        }
        return intro + " " + situation(h, a, mark)
    }
}
