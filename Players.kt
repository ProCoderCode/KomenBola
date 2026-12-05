package com.komen.bola

object Players {
    private val recent = ArrayDeque<String>()

    private fun pick(l: List<String>): String {
        val c = l.filter { it !in recent }.ifEmpty { l }
        val s = c.random()
        recent.addLast(s)
        if (recent.size > 12) recent.removeFirst()
        return s
    }

    // Pemain yang memegang bola
    private val ballL = listOf(
        "{P} menguasai bola di tengah padang.",
        "Bola kini di kaki {P}, dia mencari pilihan hantaran.",
        "{P} mengiring bola dengan tenang, tak mahu cepat-cepat melepaskannya.",
        "{P} cuba melepasi pengadang dengan gerakan licik.",
        "Kawalan bola yang kemas daripada {P}.",
        "{P} memperlahankan rentak, menunggu rakan membuka ruang.",
        "{P} membaca permainan sebelum memutuskan langkah seterusnya.",
        "Dengan bola di kakinya, {P} mara ke hadapan!",
        "{P} mengambil alih bola dan mula membina serangan.",
        "{P} cuba mengelirukan lawan dengan perubahan arah mengejut.",
        "Perhatikan {P}, dia nampak penuh keyakinan dengan bola ini.",
        "{P} dikepung dua pemain, tapi bola masih selamat.",
        "{P} mengiring bola ke sayap, mencari ruang untuk bawa masuk.",
        "Sentuhan lembut {P}, bola kekal dalam kawalannya.",
        "{P} memandang ke hadapan, mencari rakan yang bebas.",
        "{P} menahan bola seketika sebelum melepaskan hantaran.",
        "{P} sedang menggerakkan serangan dari tengah padang.",
        "Bola bersama {P}, dan penonton mula bersorak!",
        "{P} tak tergesa-gesa, dia tahu apa yang dia mahukan.",
        "{P} mengawal bola dengan yakin di bawah tekanan."
    )

    // Pemain yang sedang bertahan
    private val defL = listOf(
        "{P} bertahan dengan tenang, cuba menutup ruang.",
        "{P} menekan pemain lawan yang memegang bola.",
        "{P} berundur menjaga kedudukan.",
        "{P} membaca arah hantaran lawan.",
        "{P} cuba merampas bola dari kaki lawan.",
        "{P} memberi tekanan di sini.",
        "{P} tidak mahu memberi ruang kepada lawan.",
        "{P} berjaga-jaga di barisan belakang.",
        "{P} mengekori lawan dengan rapat.",
        "{P} sedia untuk memintas hantaran."
    )

    // Bila pemegang bola bertukar
    private val changeL = listOf(
        "Bola kini bersama {P}.",
        "Sekarang {P} pula yang memegang bola.",
        "Hantaran sampai kepada {P}.",
        "{P} menerima bola.",
        "Bola bertukar kaki, kini {P} yang mengawalnya.",
        "{P} mengambil alih bola."
    )

    fun ball(p: String) = pick(ballL).replace("{P}", p)
    fun defend(p: String) = pick(defL).replace("{P}", p)
    fun change(p: String) = pick(changeL).replace("{P}", p)
}
