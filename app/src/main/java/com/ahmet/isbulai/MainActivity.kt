package com.ahmet.isbulai

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF14243A)
private val Teal = Color(0xFF087E8B)
private val Mist = Color(0xFFF3F6FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { IsBulAiApp() } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsBulAiApp() {
    var role by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("İstanbul") }
    var workType by remember { mutableStateOf("Tüm çalışma türleri") }
    var searched by remember { mutableStateOf(false) }
    val context = LocalContext.current
    MaterialTheme(colorScheme = lightColorScheme(primary = Teal, secondary = Navy, background = Mist)) {
        Scaffold(containerColor = Mist, topBar = { TopAppBar(title = { Column {
            Text("İşBul AI", fontWeight = FontWeight.ExtraBold, color = Navy, fontSize = 22.sp)
            Text("Akıllı iş arama asistanın", color = Color.Gray, fontSize = 12.sp)
        } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)) }) { padding ->
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item { Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Navy)) { Column(Modifier.padding(20.dp)) {
                    Text("Yeni fırsatını keşfet", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Türkiye genelindeki iş aramana hazırlan. Meslek ve konum bilgilerini gir.", color = Color(0xFFDCE6F2))
                } } }
                item { Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp)) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(role, { role = it }, Modifier.fillMaxWidth(), label = { Text("Meslek veya pozisyon") }, placeholder = { Text("Örn. Makine mühendisi") }, singleLine = true)
                    OutlinedTextField(city, { city = it }, Modifier.fillMaxWidth(), label = { Text("Şehir / İlçe") }, singleLine = true)
                    OutlinedTextField(workType, { workType = it }, Modifier.fillMaxWidth(), label = { Text("Çalışma tercihi") }, singleLine = true)
                    Button(onClick = { searched = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.Search, null); Spacer(Modifier.width(8.dp)); Text("İş ilanı ara") }
                } } }
                item { Text("Akıllı asistan", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Başvuru desteği", fontWeight = FontWeight.Bold, color = Navy)
                        Text("İlanı bulduğunda başvuru mesajını hazırlamana yardımcı olur. Mesajı sen inceleyip onaylamadan hiçbir yere göndermez.", color = Color.DarkGray)
                        OutlinedButton(onClick = { val i = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")); i.putExtra(Intent.EXTRA_SUBJECT, "İş başvurusu"); i.putExtra(Intent.EXTRA_TEXT, "Merhaba, ilanınızla ilgileniyorum. Pozisyon ve başvuru koşulları hakkında bilgi alabilir miyim?"); context.startActivity(Intent.createChooser(i, "E-posta uygulaması seç")) }, modifier = Modifier.fillMaxWidth()) { Text("Örnek başvuru e-postası hazırla") }
                    } } }
                item { Text("Arama sonucu", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (searched) { Text("Arama ölçütlerin hazır", fontWeight = FontWeight.Bold, color = Navy); Text("Pozisyon: ${role.ifBlank { "Belirtilmedi" }}\nKonum: ${city.ifBlank { "Türkiye geneli" }}\nTercih: $workType"); Text("Canlı ilan sağlayıcısı henüz bağlanmadı. Bu sürüm sahte ilan göstermez.", color = Color(0xFF9A5B00)) }
                        else Text("Henüz arama yapılmadı. Meslek ve konumunu girerek başlayabilirsin.", color = Color.DarkGray)
                    } } }
                item { Text("Güvenli başvuru ilkesi", color = Navy, fontWeight = FontWeight.Bold); Text("Telefon araması otomatik başlatılmaz. WhatsApp, Gmail veya LinkedIn üzerinden iletişim ancak senin seçimin ve onayınla yapılır.", color = Color.DarkGray, fontSize = 13.sp) }
            }
        }
    }
}
