package com.gecesablon.app.core.util

import java.util.Locale

/**
 * Utilitas murni untuk melokalisasi nama warna produk ke bahasa Inggris HANYA untuk tampilan.
 *
 * Aturan:
 * - Hanya menerjemahkan saat bahasa aktif adalah Inggris ([isEnglish] == true).
 * - Data asli, pesanan tersimpan, dan Nota PDF tetap memakai nama asli (bahasa Indonesia).
 * - Nama produk, kategori, dan bahan TIDAK boleh memakai fungsi ini.
 * - Kata yang tidak dikenal tetap dipertahankan apa adanya.
 */
object ColorNameLocalizer {

    // Frasa dua kata yang harus diterjemahkan lebih dulu sebelum kata tunggal.
    private val multiWordMap: List<Pair<String, String>> = listOf(
        "merah muda" to "Pink",
        "hijau botol" to "Bottle Green",
        "biru dongker" to "Navy",
        "putih tulang" to "Off-White",
        "abu abu" to "Gray",
        "abu-abu" to "Gray"
    )

    // Kamus kata tunggal Bahasa Indonesia -> Inggris (huruf kecil sebagai kunci).
    private val wordMap: Map<String, String> = mapOf(
        "hitam" to "Black",
        "putih" to "White",
        "merah" to "Red",
        "biru" to "Blue",
        "hijau" to "Green",
        "kuning" to "Yellow",
        "abu" to "Gray",
        "cokelat" to "Brown",
        "coklat" to "Brown",
        "ungu" to "Purple",
        "oranye" to "Orange",
        "jingga" to "Orange",
        "pekat" to "Deep",
        "muda" to "Light",
        "tua" to "Dark",
        "gelap" to "Dark",
        "terang" to "Bright",
        "lembut" to "Soft",
        "pucat" to "Pale",
        "cerah" to "Bright",
        "dongker" to "Navy",
        "langit" to "Sky",
        "laut" to "Ocean",
        "hutan" to "Forest",
        "lumut" to "Moss",
        "zaitun" to "Olive",
        "krem" to "Cream",
        "gading" to "Ivory",
        "tulang" to "Off-White",
        "emas" to "Gold",
        "perak" to "Silver",
        "marun" to "Maroon",
        "toska" to "Teal",
        "tosca" to "Teal",
        "nila" to "Indigo",
        "salem" to "Salmon",
        "bata" to "Brick",
        "karat" to "Rust",
        "pasir" to "Sand",
        "tanah" to "Earth",
        "kopi" to "Coffee",
        "moka" to "Mocha",
        "kayu" to "Wood",
        "jeruk" to "Tangerine",
        "lemon" to "Lemon",
        "anggur" to "Grape",
        "mawar" to "Rose",
        "fusia" to "Fuchsia",
        "fuschia" to "Fuchsia"
    )

    // Warna dasar; frasa ditulis lebih dahulu agar tidak terpecah.
    private const val BASE_COLORS =
        "merah[ \\t]+muda|hijau[ \\t]+botol|biru[ \\t]+dongker|putih[ \\t]+tulang|abu[- ]abu|" +
                "hitam|putih|merah|biru|hijau|kuning|abu|cokelat|coklat|ungu|oranye|jingga|krem"

    // Kata keterangan yang berada di depan warna dasar dalam bahasa Inggris.
    private const val DESCRIPTORS =
        "pekat|muda|tua|gelap|terang|lembut|pucat|cerah|langit|laut|hutan|lumut|zaitun|" +
                "emas|gading|marun|toska|tosca|nila|salem|bata|karat|pasir|tanah|kopi|moka|" +
                "kayu|jeruk|lemon|anggur|mawar"

    private val reorderRegex =
        Regex("(?i)\\b((?>$BASE_COLORS))((?:[ \\t]+(?:$DESCRIPTORS)\\b)+)")

    private val whitespaceRegex = Regex("\\s+")

    private fun moveDescriptorsToFront(name: String): String =
        reorderRegex.replace(name) { match ->
            val (base, descriptors) = match.destructured
            val reordered = descriptors.trim().split(whitespaceRegex).reversed()
            (reordered + base).joinToString(" ")
        }

    /**
     * Menerjemahkan [originalName] per kata ke bahasa Inggris jika [locale] berbahasa "en".
     */
    fun localize(originalName: String, locale: Locale): String =
        localize(originalName, locale.language.equals("en", ignoreCase = true))

    /**
     * Menerjemahkan [originalName] per kata ke bahasa Inggris jika [isEnglish] true.
     * Jika false, mengembalikan [originalName] tanpa perubahan.
     */
    fun localize(originalName: String, isEnglish: Boolean): String {
        if (!isEnglish || originalName.isBlank()) return originalName

        // Ganti frasa dua kata lebih dulu (case-insensitive, batas kata).
        var text = moveDescriptorsToFront(originalName)
        for ((phraseId, phraseEn) in multiWordMap) {
            val regex = Regex("(?i)\\b${Regex.escape(phraseId)}\\b")
            text = regex.replace(text) { match ->
                matchCase(match.value, phraseEn)
            }
        }

        // Terjemahkan sisa kata tunggal sambil mempertahankan pemisah (spasi, tanda hubung, kurung, dll.).
        val tokenRegex = Regex("[A-Za-z]+")
        return tokenRegex.replace(text) { match ->
            val word = match.value
            val translated = wordMap[word.lowercase(Locale.ROOT)] ?: return@replace word
            matchCase(word, translated)
        }
    }

    private fun matchCase(source: String, target: String): String {
        return when {
            source.length > 1 && source == source.uppercase(Locale.ROOT) -> target.uppercase(Locale.ROOT)
            source == source.lowercase(Locale.ROOT) -> target.lowercase(Locale.ROOT)
            else -> target
        }
    }
}
