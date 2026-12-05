package com.komen.bola

object Stance {
    private val recent = ArrayDeque<String>()

    private fun pick(l: List<String>): String {
        val c = l.filter { it !in recent }.ifEmpty { l }
        val s = c.random()
        recent.addLast(s)
        if (recent.size > 10) recent.removeFirst()
        return s
    }

    // Bila formasi bertukar
    private val change1 = listOf(
        "Jurulatih {T} menukar kepada formasi menyerang, semua pemain naik ke hadapan!",
        "{T} kini bermain menyerang sepenuhnya, barisan pemain mara ke hadapan!",
        "Formasi menyerang diaktifkan oleh {T}, mereka mahukan gol!",
        "{T} mengambil risiko dan menaikkan semua pemain ke hadapan!",
        "Perubahan taktik daripada {T}, kini dalam mod menyerang!",
        "{T} menekan tinggi dengan formasi menyerang."
    )
    private val change2 = listOf(
        "{T} bertukar ke formasi bertahan, semua pemain berundur ke bawah.",
        "Jurulatih {T} mahu mengunci pertahanan, semua pemain turun ke belakang.",
        "Formasi bertahan dipilih oleh {T}, mereka tak mahu mengambil risiko.",
        "{T} menyusun barisan rapat di bahagian bawah padang.",
        "Perubahan taktik daripada {T}, kini bertahan sepenuhnya!",
        "{T} memilih untuk lebih berhati-hati dengan formasi bertahan."
    )
    private val change3 = listOf(
        "{T} kembali ke formasi seimbang, stabil di semua bahagian.",
        "Jurulatih {T} memilih formasi seimbang, pertahanan dan serangan sama kuat.",
        "{T} menstabilkan permainan dengan formasi seimbang.",
        "Formasi seimbang diaktifkan, {T} bermain dengan lebih tersusun.",
        "Perubahan taktik daripada {T}, kini lebih seimbang.",
        "{T} tidak mahu terlalu berisiko, formasi seimbang dipilih."
    )

    // Bila formasi kekal (ulasan biasa)
    private val steady1 = listOf(
        "{T} terus bermain dengan formasi menyerang, ramai pemain di hadapan.",
        "Formasi menyerang {T} menolak barisan pemain jauh ke hadapan.",
        "{T} menekan tinggi, tapi ruang di belakang mereka terbuka luas.",
        "Gaya menyerang {T} memberi tekanan berterusan kepada lawan.",
        "{T} bermain berani dengan formasi menyerang."
    )
    private val steady2 = listOf(
        "{T} masih bertahan di bawah dengan barisan yang padat.",
        "Formasi bertahan {T} membuatkan ruang di kawasan mereka sangat sempit.",
        "{T} menunggu peluang untuk serangan balas dari formasi bertahan.",
        "Semua pemain {T} berada rapat di bahagian bawah padang.",
        "{T} bermain berhati-hati, tak mahu memberi ruang kepada lawan."
    )
    private val steady3 = listOf(
        "{T} kekal dengan formasi seimbang, permainan nampak stabil.",
        "Formasi seimbang {T} memberi keseimbangan antara serangan dan pertahanan.",
        "{T} bermain tersusun, tak terlalu naik dan tak terlalu turun.",
        "Struktur permainan {T} nampak kemas dengan formasi seimbang.",
        "{T} mengawal permainan dengan formasi yang stabil."
    )

    fun change(team: String, s: Int): String =
        pick(when (s) { 1 -> change1; 2 -> change2; else -> change3 }).replace("{T}", team)

    fun steady(team: String, s: Int): String =
        pick(when (s) { 1 -> steady1; 2 -> steady2; else -> steady3 }).replace("{T}", team)
}
