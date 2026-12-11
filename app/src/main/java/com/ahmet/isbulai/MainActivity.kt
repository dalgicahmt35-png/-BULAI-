package com.ahmet.isbulai

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

private val Navy = Color(0xFF14243A)
private val Teal = Color(0xFF087E8B)
private val Mist = Color(0xFFF3F6FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { IsBulAiApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsBulAiApp() {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("İstanbul") }
    var experience by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }
    var workType by remember { mutableStateOf("Tam zamanlı") }
    var cvUri by remember { mutableStateOf<Uri?>(null) }
    var cvName by remember { mutableStateOf("") }
    var cvAnalysis by remember { mutableStateOf<CvAnalysis?>(null) }
    var isAnalyzingCv by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    var jobs by remember { mutableStateOf<List<JobListing>>(emptyList()) }
    var isSearchingJobs by remember { mutableStateOf(false) }
    var jobSearchError by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var contactName by remember { mutableStateOf("") }
    var contactTitle by remember { mutableStateOf("İnsan Kaynakları") }
    var contactEmail by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf("Merhaba, yayınladığınız pozisyonla ilgileniyorum. Özgeçmişimi değerlendirmeye alabilir misiniz? Uygunluk ve başvuru süreci hakkında bilgi rica ederim. İyi çalışmalar.") }
    var pendingAction by remember { mutableStateOf("") }
    val context = LocalContext.current
    val welcomeSpeech = "Mühendis Ahmet’in yapay zekâ destekli iş arama uygulamasına hoş geldin. CV’ni yükle, senin için en uygun iş ilanlarını bulalım."
    var speechEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        var disposed = false
        lateinit var engine: TextToSpeech
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS && !disposed) {
                engine.language = Locale("tr", "TR")
                engine.setSpeechRate(0.92f)
                engine.speak(welcomeSpeech, TextToSpeech.QUEUE_FLUSH, null, "isbulai-welcome")
            }
        }
        speechEngine = engine
        onDispose {
            disposed = true
            engine.stop()
            engine.shutdown()
            speechEngine = null
        }
    }

    val cvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            cvUri = uri
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            cvName = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
            } ?: (uri.lastPathSegment ?: "CV dosyası")
            cvAnalysis = null
            isAnalyzingCv = true
            Thread {
                try {
                    val result = CvAnalyzer.analyze(context, uri)
                    (context as? Activity)?.runOnUiThread {
                        cvAnalysis = result
                        isAnalyzingCv = false
                        if (result.name.isNotBlank()) fullName = result.name
                        if (result.email.isNotBlank()) email = result.email
                        if (result.phone.isNotBlank()) phone = result.phone
                        if (result.role.isNotBlank()) role = result.role
                        if (result.experience.isNotBlank()) experience = result.experience
                        if (result.skills.isNotBlank()) skills = result.skills
                        speechEngine?.speak(result.speech, TextToSpeech.QUEUE_FLUSH, null, "cv-analysis")
                    }
                } catch (e: Exception) {
                    (context as? Activity)?.runOnUiThread {
                        isAnalyzingCv = false
                        cvAnalysis = CvAnalysis("", "", "", "", "", "", "", "",
                            "CV okunamadı: ${e.message ?: "Dosya biçimini kontrol et."}",
                            "CV dosyasını okuyamadım. Lütfen metin içeren bir PDF veya DOCX dosyası seç.")
                        speechEngine?.speak("CV dosyasını okuyamadım. Lütfen metin içeren bir PDF veya DOCX dosyası seç.", TextToSpeech.QUEUE_FLUSH, null, "cv-error")
                    }
                }
            }.start()
        }
    }

    fun launchJobApplication(job: JobListing) { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(job.applicationLink))) }
    fun shareJobMessage(job: JobListing) {
        val message = "Merhaba, ${job.company} şirketinin ${job.title} ilanıyla ilgileniyorum. Başvuru bağlantısı: ${job.applicationLink}"
        val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, message) }
        context.startActivity(Intent.createChooser(intent, "İlanı hangi uygulamayla paylaşmak istersin?"))
    }
    fun searchJobsInApp() {
        searched = true; isSearchingJobs = true; jobSearchError = ""; jobs = emptyList()
        val activity = context as? Activity
        Thread {
            try {
                val result = JobSearchService.search(role, skills, experience)
                activity?.runOnUiThread {
                    jobs = result; isSearchingJobs = false
                    if (result.isEmpty()) jobSearchError = "Bu aramada Türkiye'den başvurulabilen ilan bulunamadı."
                    speechEngine?.speak(if (result.isEmpty()) "Aramana uygun ilan bulamadım." else "${result.size} ilan buldum. Eşleşme puanına göre sıraladım.", TextToSpeech.QUEUE_FLUSH, null, "job-results")
                }
            } catch (e: Exception) {
                activity?.runOnUiThread { isSearchingJobs = false; jobSearchError = "İlanlar alınamadı: ${e.message ?: "Bağlantını kontrol et."}" }
            }
        }.start()
    }
    fun launchEmail() {
        val address = contactEmail.ifBlank { email }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$address")).apply {
            putExtra(Intent.EXTRA_SUBJECT, "İş başvurusu - $role")
            putExtra(Intent.EXTRA_TEXT, draft)
        }
        context.startActivity(Intent.createChooser(intent, "E-posta uygulaması seç"))
    }
    fun launchDialer() {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contactPhone")))
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Teal, secondary = Navy, background = Mist)) {
        Scaffold(
            containerColor = Mist,
            topBar = { TopAppBar(title = { Column {
                Text("İşBul AI", fontWeight = FontWeight.ExtraBold, color = Navy, fontSize = 22.sp)
                Text("Kişisel iş bulma ve başvuru asistanın", color = Color.Gray, fontSize = 12.sp)
            } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)) }
        ) { padding ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Navy)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            RobotMascot(Modifier.size(width = 126.dp, height = 146.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Merhaba Ahmet!", color = Color(0xFF75E5E0), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Ben senin kariyer robotunum.", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                                Text("CV’ni inceleyip sana uygun fırsatları bulmana yardımcı olacağım.", color = Color(0xFFDCE6F2), fontSize = 13.sp)
                                OutlinedButton(
                                    onClick = {
                                        speechEngine?.speak(welcomeSpeech, TextToSpeech.QUEUE_FLUSH, null, "isbulai-welcome-repeat")
                                    },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) { Text("🔊 Beni dinle", fontSize = 12.sp) }
                            }
                        }
                    }
                }
                item {
                    SectionCard("1. Kişisel bilgilerin") {
                        OutlinedTextField(fullName, { fullName = it }, Modifier.fillMaxWidth(), label = { Text("Ad soyad") }, singleLine = true)
                        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("E-posta") }, singleLine = true)
                        OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(), label = { Text("Telefon") }, singleLine = true)
                    }
                }
                item {
                    SectionCard("2. İş ve deneyim tercihlerin") {
                        OutlinedTextField(role, { role = it }, Modifier.fillMaxWidth(), label = { Text("Aradığın meslek / pozisyon") }, placeholder = { Text("Örn. Makine mühendisi") }, singleLine = true)
                        OutlinedTextField(city, { city = it }, Modifier.fillMaxWidth(), label = { Text("Şehir / ilçe") }, singleLine = true)
                        OutlinedTextField(experience, { experience = it }, Modifier.fillMaxWidth(), label = { Text("Deneyim süren ve geçmiş işlerin") }, minLines = 2)
                        OutlinedTextField(skills, { skills = it }, Modifier.fillMaxWidth(), label = { Text("Yetkinlikler ve bildiğin programlar") }, placeholder = { Text("Örn. AutoCAD, SolidWorks, üretim...") }, minLines = 2)
                        OutlinedTextField(workType, { workType = it }, Modifier.fillMaxWidth(), label = { Text("Çalışma tercihi") }, singleLine = true)
                    }
                }
                item {
                    SectionCard("3. CV dosyanı yükle") {
                        Text("Metin içeren PDF veya DOCX özgeçmişini telefonundan seçebilirsin. CV cihaz üzerinde okunur; otomatik bilgiler forma aktarılır.", color = Color.DarkGray)
                        OutlinedButton(onClick = { cvPicker.launch(arrayOf("application/pdf", "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.UploadFile, null); Spacer(Modifier.width(8.dp)); Text("CV seç / yükle")
                        }
                        if (cvName.isNotBlank()) Text("Seçilen dosya: $cvName", color = Teal, fontWeight = FontWeight.SemiBold)
                        if (isAnalyzingCv) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                            Text("CV okunuyor ve bilgiler çıkarılıyor...", color = Teal)
                        }
                        cvAnalysis?.let { result ->
                            Divider()
                            Text("CV ön analizi", color = Navy, fontWeight = FontWeight.Bold)
                            Text(result.summary, color = Color.DarkGray)
                            if (result.education.isNotBlank()) Text("Eğitim: ${result.education}")
                            Text("Otomatik doldurulan alanları lütfen kontrol et. Taranmış görüntü PDF'lerinde metin çıkarılamayabilir.", color = Color(0xFF9A5B00), fontSize = 12.sp)
                            OutlinedButton(onClick = {
                                speechEngine?.speak(result.speech, TextToSpeech.QUEUE_FLUSH, null, "cv-analysis-repeat")
                            }, modifier = Modifier.fillMaxWidth()) { Text("🔊 CV analizini tekrar dinle") }
                        }
                    }
                }
                item {
                    Button(onClick = { searchJobsInApp() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Default.Search, null); Spacer(Modifier.width(8.dp)); Text("Profilimi kaydet ve uygun iş ara")
                    }
                }
                item {
                    SectionCard("4. İş ilanları ve CV eşleşmesi") {
                        Text("İlanlar uygulama içinde listelenir; arama sırasında tarayıcı açılmaz. İlk kaynak Himalayas olup Türkiye'den başvurulabilen uzaktan işleri kapsar; tüm yerel ilanları içermez.", color = Color.DarkGray, fontSize = 12.sp)
                        if (isSearchingJobs) { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Güncel ilanlar getiriliyor...", color = Teal) }
                        if (jobSearchError.isNotBlank()) Text(jobSearchError, color = Color(0xFF9A5B00))
                        jobs.forEach { job ->
                            Card(colors = CardDefaults.cardColors(containerColor = Mist), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text(job.title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(job.company, color = Teal, fontWeight = FontWeight.SemiBold)
                                    Text("Konum: ${job.location} • ${job.employmentType.ifBlank { "Belirtilmemiş" }}", fontSize = 12.sp)
                                    if (job.salary.isNotBlank()) Text("Ücret: ${job.salary}", fontSize = 12.sp)
                                    if (job.publishedAt > 0) Text("Yayın/güncelleme: ${SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR")).format(Date(job.publishedAt * 1000))}", fontSize = 11.sp)
                                    if (job.matchScore > 0) Text("CV anahtar kelime eşleşmesi: %${job.matchScore}", color = Teal, fontWeight = FontWeight.Bold)
                                    if (job.excerpt.isNotBlank()) Text(job.excerpt, fontSize = 13.sp)
                                    Text("Kaynak: Himalayas", fontSize = 11.sp, color = Color.Gray)
                                    Button(onClick = { launchJobApplication(job) }, modifier = Modifier.fillMaxWidth()) { Text("İlanın başvuru sayfasına git") }
                                    OutlinedButton(onClick = { shareJobMessage(job) }, modifier = Modifier.fillMaxWidth()) { Text("İlanı mesajla paylaş") }
                                    Text("Kaynak telefon/e-posta vermiyor; doğrudan arama veya e-posta bilgisi bu ilanda mevcut değil.", fontSize = 11.sp, color = Color(0xFF9A5B00))
                                }
                            }
                        }
                        OutlinedButton(onClick = { searchJobsInApp() }, modifier = Modifier.fillMaxWidth()) { Text("İlanları yenile") }
                        Text("Veri kaynağı: himalayas.app", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                item {
                    SectionCard("5. İşveren ve iletişim kişisi") {
                        Text("İlan kaynağı iletişim bilgisi sağlarsa gösterilecek. Bulunmayan telefon veya e-posta uydurulmaz.", color = Color.DarkGray, fontSize = 13.sp)
                        OutlinedTextField(company, { company = it }, Modifier.fillMaxWidth(), label = { Text("Şirket adı") }, singleLine = true)
                        OutlinedTextField(contactName, { contactName = it }, Modifier.fillMaxWidth(), label = { Text("İlgili kişinin adı") }, singleLine = true)
                        OutlinedTextField(contactTitle, { contactTitle = it }, Modifier.fillMaxWidth(), label = { Text("Görevi") }, singleLine = true)
                        OutlinedTextField(contactEmail, { contactEmail = it }, Modifier.fillMaxWidth(), label = { Text("İş e-postası") }, singleLine = true)
                        OutlinedTextField(contactPhone, { contactPhone = it }, Modifier.fillMaxWidth(), label = { Text("Telefon numarası") }, singleLine = true)
                    }
                }
                item {
                    SectionCard("6. Başvuru mesajı ve senin onayın") {
                        OutlinedTextField(draft, { draft = it }, Modifier.fillMaxWidth(), label = { Text("Başvuru mesajını düzenle") }, minLines = 4)
                        Button(onClick = { pendingAction = "email" }, enabled = contactEmail.isNotBlank() || email.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Mesajı incele ve e-posta gönder") }
                        OutlinedButton(onClick = { pendingAction = "call" }, enabled = contactPhone.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Telefonla aramak için onay ver") }
                        Text("Onay ekranını kabul edersen e-posta uygulaması veya telefon arama ekranı açılır. Arama doğrudan başlatılmaz; son işlemi sen yaparsın. WhatsApp gönderimi de ayrıca senin onayınla ve uygulama üzerinden yapılacak.", color = Color.DarkGray, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (pendingAction.isNotBlank()) {
        AlertDialog(
            onDismissRequest = { pendingAction = "" },
            title = { Text(if (pendingAction == "email") "E-posta gönderimini onaylıyor musun?" else "Telefon arama ekranını açalım mı?") },
            text = { Text(if (pendingAction == "email") "Alıcı: ${contactEmail.ifBlank { email }}\nŞirket: ${company.ifBlank { "Belirtilmedi" }}\nİlgili kişi: ${contactName.ifBlank { "Belirtilmedi" }}\nMesajı e-posta uygulamasında son kez kontrol edip kendin göndereceksin." else "Numara: $contactPhone\nOnaylarsan telefonun arama ekranı açılır. Aramayı sen başlatırsın.") },
            confirmButton = { TextButton(onClick = { val action = pendingAction; pendingAction = ""; if (action == "email") launchEmail() else launchDialer() }) { Text("Onayla") } },
            dismissButton = { TextButton(onClick = { pendingAction = "" }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun RobotMascot(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 140f
        val sy = size.height / 160f
        fun p(x: Float, y: Float) = Offset(x * sx, y * sy)
        drawLine(Color(0xFF72E4E0), p(70f, 18f), p(70f, 8f), strokeWidth = 4f * sx)
        drawCircle(Color(0xFFFFC857), radius = 6f * sx, center = p(70f, 7f))
        drawRoundRect(Color(0xFF0E5268), topLeft = p(18f, 24f), size = Size(104f * sx, 78f * sy), cornerRadius = CornerRadius(25f * sx, 25f * sy))
        drawRoundRect(Color(0xFFB9F5F0), topLeft = p(25f, 31f), size = Size(90f * sx, 64f * sy), cornerRadius = CornerRadius(19f * sx, 19f * sy))
        drawCircle(Color(0xFF12334A), radius = 7f * sx, center = p(49f, 58f))
        drawCircle(Color(0xFF12334A), radius = 7f * sx, center = p(91f, 58f))
        drawCircle(Color.White, radius = 2f * sx, center = p(51f, 56f))
        drawCircle(Color.White, radius = 2f * sx, center = p(93f, 56f))
        drawArc(Color(0xFF087E8B), 15f, 150f, false, topLeft = p(49f, 57f), size = Size(42f * sx, 24f * sy), style = Stroke(width = 3f * sx))
        drawRoundRect(Color(0xFF72E4E0), topLeft = p(55f, 102f), size = Size(30f * sx, 9f * sy), cornerRadius = CornerRadius(4f * sx))
        drawRoundRect(Color(0xFF167F91), topLeft = p(27f, 111f), size = Size(86f * sx, 43f * sy), cornerRadius = CornerRadius(16f * sx, 16f * sy))
        drawRoundRect(Color(0xFFFFC857), topLeft = p(59f, 119f), size = Size(22f * sx, 18f * sy), cornerRadius = CornerRadius(7f * sx, 7f * sy))
        drawLine(Color(0xFF72E4E0), p(27f, 119f), p(14f, 132f), strokeWidth = 6f * sx)
        drawLine(Color(0xFF72E4E0), p(113f, 119f), p(126f, 132f), strokeWidth = 6f * sx)
        drawLine(Color(0xFFB9F5F0), p(49f, 153f), p(44f, 159f), strokeWidth = 7f * sx)
        drawLine(Color(0xFFB9F5F0), p(91f, 153f), p(96f, 159f), strokeWidth = 7f * sx)
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}
