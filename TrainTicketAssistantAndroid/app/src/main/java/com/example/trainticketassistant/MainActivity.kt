package com.example.trainticketassistant

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RajaBhaiApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RajaBhaiApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("raja_bhai_passengers", 0) }
    var tab by remember { mutableStateOf("Journey") }
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var travelClass by remember { mutableStateOf("Sleeper (SL)") }
    var quota by remember { mutableStateOf("General") }
    var name by remember { mutableStateOf(prefs.getString("name", "") ?: "") }
    var age by remember { mutableStateOf(prefs.getString("age", "") ?: "") }
    var gender by remember { mutableStateOf(prefs.getString("gender", "Male") ?: "Male") }
    var pnr by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("अपनी यात्रा की जानकारी भरें।") }
    var showBooked by remember { mutableStateOf(false) }
    val classes = listOf("All Classes", "Sleeper (SL)", "AC 3 Tier (3A)", "AC 2 Tier (2A)", "AC First Class (1A)", "Chair Car (CC)", "Second Sitting (2S)")
    val quotas = listOf("General", "Tatkal", "Ladies", "Senior Citizen")

    MaterialTheme {
        Scaffold(topBar = { TopAppBar(title = { Text("🚆 Raja Bhai", fontWeight = FontWeight.Bold) }) }) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("आपका ट्रेन टिकट सहायक", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Journey", "Passengers", "Payment").forEach { item ->
                        FilterChip(selected = tab == item, onClick = { tab = item }, label = { Text(when(item) { "Journey" -> "यात्रा"; "Passengers" -> "यात्री"; else -> "पेमेंट" }) })
                    }
                }
                when (tab) {
                    "Journey" -> {
                        Text("यात्रा की जानकारी", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        OutlinedTextField(from, { from = it }, label = { Text("From स्टेशन कोड / नाम") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(to, { to = it }, label = { Text("To स्टेशन कोड / नाम") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(date, { date = it }, label = { Text("यात्रा की तारीख (DD-MM-YYYY)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        var classOpen by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = classOpen, onExpandedChange = { classOpen = !classOpen }) {
                            OutlinedTextField(travelClass, {}, readOnly = true, label = { Text("क्लास") }, modifier = Modifier.menuAnchor().fillMaxWidth())
                            ExposedDropdownMenu(expanded = classOpen, onDismissRequest = { classOpen = false }) { classes.forEach { ExposedDropdownMenuItem(text = { Text(it) }, onClick = { travelClass = it; classOpen = false }) } }
                        }
                        var quotaOpen by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = quotaOpen, onExpandedChange = { quotaOpen = !quotaOpen }) {
                            OutlinedTextField(quota, {}, readOnly = true, label = { Text("Quota") }, modifier = Modifier.menuAnchor().fillMaxWidth())
                            ExposedDropdownMenu(expanded = quotaOpen, onDismissRequest = { quotaOpen = false }) { quotas.forEach { ExposedDropdownMenuItem(text = { Text(it) }, onClick = { quota = it; quotaOpen = false }) } }
                        }
                        Button(onClick = {
                            if (from.isBlank() || to.isBlank() || date.isBlank()) status = "पहले From, To और तारीख भरें।"
                            else {
                                val i = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.irctc.co.in/nget/train-search"))
                                context.startActivity(i)
                                status = "IRCTC खुल गया है। वहाँ यात्रा विवरण भरकर उपलब्धता देखें।"
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("IRCTC खोलें") }
                        OutlinedButton(onClick = {
                            val share = "यात्रा: $from से $to\nतारीख: $date\nक्लास: $travelClass\nQuota: $quota"
                            val i = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, share) }
                            context.startActivity(Intent.createChooser(i, "यात्रा साझा करें"))
                        }, modifier = Modifier.fillMaxWidth()) { Text("यात्रा विवरण साझा करें") }
                    }
                    "Passengers" -> {
                        Text("यात्री की जानकारी", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        OutlinedTextField(name, { name = it }, label = { Text("यात्री का नाम") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(age, { age = it }, label = { Text("उम्र") }, modifier = Modifier.fillMaxWidth())
                        var genderOpen by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = genderOpen, onExpandedChange = { genderOpen = !genderOpen }) {
                            OutlinedTextField(gender, {}, readOnly = true, label = { Text("Gender") }, modifier = Modifier.menuAnchor().fillMaxWidth())
                            ExposedDropdownMenu(expanded = genderOpen, onDismissRequest = { genderOpen = false }) { listOf("Male", "Female", "Transgender").forEach { ExposedDropdownMenuItem(text = { Text(it) }, onClick = { gender = it; genderOpen = false }) } }
                        }
                        Button(onClick = {
                            prefs.edit().putString("name", name).putString("age", age).putString("gender", gender).apply()
                            status = "यात्री की जानकारी इस फोन में सेव हो गई।"
                        }, modifier = Modifier.fillMaxWidth()) { Text("यात्री सेव करें") }
                        Text("जानकारी केवल इसी फोन में सेव होती है। संवेदनशील पहचान या भुगतान जानकारी न भरें।", style = MaterialTheme.typography.bodySmall)
                    }
                    else -> {
                        Text("IRCTC पेमेंट सहायता", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("पेमेंट के समय QR कोड केवल तभी स्कैन करें जब वह IRCTC की आधिकारिक पेमेंट स्क्रीन पर दिखे।")
                        Text("1. IRCTC पर अपनी बुकिंग आगे बढ़ाएँ।\n2. उपलब्ध भुगतान विकल्पों में UPI QR चुनें, यदि IRCTC दिखाए।\n3. अपने UPI ऐप से उसी QR को स्कैन करें।\n4. राशि और व्यापारी का नाम जाँचकर भुगतान स्वयं मंजूर करें।")
                        Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.irctc.co.in/nget/train-search"))) }, modifier = Modifier.fillMaxWidth()) { Text("IRCTC पेमेंट पेज खोलें") }
                        HorizontalDivider()
                        Text("बुकिंग के बाद कन्फर्मेशन कार्ड", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(pnr, { pnr = it }, label = { Text("PNR (वैकल्पिक)") }, modifier = Modifier.fillMaxWidth())
                        Button(onClick = { showBooked = true }, modifier = Modifier.fillMaxWidth()) { Text("मेरी बुकिंग कन्फर्म हो गई") }
                        Text("यह बटन केवल आपके द्वारा IRCTC पर टिकट बुक होने के बाद दबाएँ।")
                    }
                }
                if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary)
                Text("सुरक्षा: Raja Bhai, IRCTC का आधिकारिक ऐप नहीं है। यह टिकट बुक नहीं करता और लाइव सीट उपलब्धता नहीं दिखाता। CAPTCHA, OTP, UPI PIN और भुगतान की मंजूरी केवल IRCTC/अपने UPI ऐप में स्वयं करें।", style = MaterialTheme.typography.bodySmall)
            }
        }
        if (showBooked) {
            AlertDialog(onDismissRequest = { showBooked = false }, confirmButton = { TextButton(onClick = { showBooked = false }) { Text("ठीक है") } }, title = { Text("RAJA BHAI", fontWeight = FontWeight.Black) }, text = {
                Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("BOOKED", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                    Text("आपकी बुकिंग कन्फर्म हो गई!")
                    if (pnr.isNotBlank()) Text("PNR: $pnr")
                    Text("BOOKED BY RAJA BHAI", fontWeight = FontWeight.Bold)
                }
            })
        }
    }
}
