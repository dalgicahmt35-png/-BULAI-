package com.ahmet.isbulai

import android.content.Context
import android.net.Uri
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.util.Locale
import java.util.zip.ZipInputStream

data class CvAnalysis(
    val text: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    val experience: String,
    val skills: String,
    val education: String,
    val summary: String,
    val speech: String
)

object CvAnalyzer {
    fun analyze(context: Context, uri: Uri): CvAnalysis {
        val mime = context.contentResolver.getType(uri).orEmpty()
        val text = when {
            mime.contains("pdf") || uri.toString().lowercase().endsWith(".pdf") -> {
                PDFBoxResourceLoader.init(context)
                context.contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input) { "CV dosyası açılamadı." }
                    PDDocument.load(input).use { PDFTextStripper().getText(it) }
                }
            }
            mime.contains("wordprocessingml") || uri.toString().lowercase().endsWith(".docx") -> {
                context.contentResolver.openInputStream(uri).use { input ->
                    requireNotNull(input) { "CV dosyası açılamadı." }
                    ZipInputStream(input).use { zip ->
                        var xml = ""
                        while (true) {
                            val entry = zip.nextEntry ?: break
                            if (entry.name == "word/document.xml") {
                                xml = zip.readBytes().toString(Charsets.UTF_8)
                                break
                            }
                        }
                        Regex("<w:t[^>]*>(.*?)</w:t>", setOf(RegexOption.DOT_MATCHES_ALL))
                            .findAll(xml).joinToString(" ") { unescape(it.groupValues[1]) }
                    }
                }
            }
            else -> throw IllegalArgumentException("Lütfen PDF veya DOCX formatında CV yükle. Eski DOC formatı desteklenmiyor.")
        }.replace(Regex("[\\t ]+"), " ").replace(Regex("\\n{3,}"), "\\n\\n").trim()

        require(text.length >= 40) { "CV metni okunamadı. Dosya taranmış görüntü olabilir veya metin içermiyor olabilir." }
        val lines = text.lines().map { it.trim() }.filter { it.length in 2..90 }
        val email = Regex("[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}", RegexOption.IGNORE_CASE)
            .find(text)?.value.orEmpty()
        val phone = Regex("(?:\\+?90\\s*)?(?:0?5\\d{2}|0\\d{3})[\\s().-]*\\d{3}[\\s.-]*\\d{2}[\\s.-]*\\d{2}")
            .find(text)?.value.orEmpty()
        val name = lines.firstOrNull {
            it.split(Regex("\\s+")).size in 2..4 &&
                !it.contains("@") && !it.any(Char::isDigit) &&
                !it.contains("özgeçmiş", true) && !it.contains("curriculum", true) &&
                !it.contains("cv", true)
        }.orEmpty()

        val lower = text.lowercase(Locale("tr", "TR"))
        val skillWords = listOf(
            "AutoCAD", "SolidWorks", "CATIA", "Inventor", "SketchUp", "Excel", "Word",
            "SAP", "CNC", "PLC", "Python", "Java", "SQL", " kalite kontrol", "5S",
            "Kaizen", "üretim planlama", "bakım", "proje yönetimi", "teknik çizim",
            "Lean Manufacturing", "ISO 9001"
        )
        val foundSkills = skillWords.filter { lower.contains(it.trim().lowercase(Locale("tr", "TR"))) }
        val role = when {
            listOf("makine mühendisi", "mechanical engineer").any { lower.contains(it) } -> "Makine mühendisi"
            listOf("elektrik mühendisi", "electrical engineer").any { lower.contains(it) } -> "Elektrik mühendisi"
            listOf("endüstri mühendisi", "industrial engineer").any { lower.contains(it) } -> "Endüstri mühendisi"
            listOf("inşaat mühendisi", "civil engineer").any { lower.contains(it) } -> "İnşaat mühendisi"
            listOf("tekniker", "teknisyen").any { lower.contains(it) } -> "Tekniker / Teknisyen"
            lower.contains("üretim") -> "Üretim alanı"
            lower.contains("kalite") -> "Kalite alanı"
            else -> ""
        }
        val years = Regex("(\\d{1,2})\\s*\\+?\\s*(?:yıl|sene)", RegexOption.IGNORE_CASE)
            .find(text)?.groupValues?.get(1)
        val experience = years?.let { "$it yıl deneyim" }.orEmpty()
        val educationLine = lines.firstOrNull {
            listOf("üniversite", "fakülte", "lisans", "yüksek lisans", "ön lisans", "meslek lisesi", "üniversitesi")
                .any { word -> it.contains(word, true) }
        }.orEmpty()

        val strengths = buildList {
            if (foundSkills.isNotEmpty()) add("Teknik yetkinlikler: ${foundSkills.joinToString(", ")}")
            if (experience.isNotBlank()) add("Deneyim bilgisi: $experience")
            if (educationLine.isNotBlank()) add("Eğitim bilgisi tespit edildi")
            if (role.isNotBlank()) add("Mesleki yönelim: $role")
        }
        val summary = buildString {
            append("CV metni okundu. ")
            if (role.isNotBlank()) append("Öne çıkan mesleki alan: $role. ")
            if (experience.isNotBlank()) append("$experience bilgisi bulundu. ")
            if (foundSkills.isNotEmpty()) append("Tespit edilen yetkinlikler: ${foundSkills.joinToString(", ")}. ")
            if (educationLine.isNotBlank()) append("Eğitim kaydı bulundu. ")
            val missing = buildList {
                if (email.isBlank()) add("e-posta")
                if (phone.isBlank()) add("telefon")
                if (role.isBlank()) add("hedef meslek")
                if (experience.isBlank()) add("deneyim süresi")
                if (foundSkills.isEmpty()) add("teknik yetkinlikler")
            }
            if (missing.isNotEmpty()) append("Kontrol edilmesi gereken veya bulunamayan bilgiler: ${missing.joinToString(", ")}.")
        }
        val speech = "CV analizini tamamladım. " +
            (if (name.isNotBlank()) "$name, " else "") +
            (if (role.isNotBlank()) "CV'nde öne çıkan meslek $role. " else "Net bir meslek unvanı tespit edemedim. ") +
            (if (experience.isNotBlank()) "$experience bilgisi buldum. " else "Deneyim süresini net olarak bulamadım. ") +
            (if (foundSkills.isNotEmpty()) "Öne çıkan yetkinliklerin: ${foundSkills.joinToString(", ")}. " else "Teknik yetkinlikleri ayrıca kontrol etmelisin. ") +
            "Eksik veya doğrulanması gereken alanları ekranda işaretledim. Bu analiz CV metnine dayalı ön değerlendirmedir; henüz canlı iş ilanlarıyla karşılaştırma yapılmadı."

        return CvAnalysis(text, name, email, phone, role, experience,
            foundSkills.joinToString(", "), educationLine, summary, speech)
    }

    private fun unescape(value: String): String = value
        .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
        .replace("&quot;", "\"").replace("&apos;", "'")
}
