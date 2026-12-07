package com.polabusana.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

enum class JenisPola(val label: String) {
    BAJU("Pola Baju"),
    CELANA("Pola Celana")
}

data class HasilPola(
    val ringkasan: List<Pair<String, String>>,
    val catatan: String
)

fun hitungPola(
    jenis: JenisPola,
    lingkarDadaOrPinggang: Double,
    lingkarPinggul: Double,
    panjang: Double,
    lebarBahu: Double,
    kelonggaranCm: Double
): HasilPola {
    val g = kelonggaranCm.coerceAtLeast(0.0)
    fun fmt(v: Double): String = String.format(Locale.US, "%.1f cm", v)

    return when (jenis) {
        JenisPola.BAJU -> {
            val dadaEfektif = lingkarDadaOrPinggang + g
            val pinggulEfektif = lingkarPinggul + g
            val seperempatDada = dadaEfektif / 4.0
            val seperempatPinggul = pinggulEfektif / 4.0
            val setengahBahu = lebarBahu / 2.0
            val turunLeher = 7.5
            val lebarLeher = (lingkarDadaOrPinggang / 6.0).coerceIn(6.5, 8.5)
            val lingkarKerungLengan = (dadaEfektif / 2.0) - 2.0

            HasilPola(
                ringkasan = listOf(
                    "1/4 Lingkar Dada (Muka/Belakang)" to fmt(seperempatDada),
                    "1/4 Lingkar Pinggul" to fmt(seperempatPinggul),
                    "1/2 Lebar Bahu" to fmt(setengahBahu),
                    "Lebar x Turun Leher Dasar" to "${fmt(lebarLeher)} x ${fmt(turunLeher)}",
                    "Perkiraan Kerung Lengan" to fmt(lingkarKerungLengan),
                    "Panjang Baju" to fmt(panjang)
                ),
                catatan = "Sudah termasuk kelonggaran ${fmt(g)} pada lingkar badan & pinggul. Sesuaikan kampuh jahitan (1–1,5 cm) saat memotong kain."
            )
        }

        JenisPola.CELANA -> {
            val pinggangEfektif = lingkarDadaOrPinggang + g
            val pinggulEfektif = lingkarPinggul + g
            val seperempatPinggang = pinggangEfektif / 4.0
            val seperempatPinggul = pinggulEfektif / 4.0
            val pesak = (pinggulEfektif / 4.0) + 2.0
            val lingkarPaha = (pinggulEfektif / 2.0) - 2.0
            val lebarLututBawah = (lingkarPaha / 2.0).coerceAtLeast(16.0)

            HasilPola(
                ringkasan = listOf(
                    "1/4 Lingkar Pinggang" to fmt(seperempatPinggang),
                    "1/4 Lingkar Pinggul" to fmt(seperempatPinggul),
                    "Tinggi Pesak (Duduk)" to fmt(pesak),
                    "Lingkar Paha Dasar" to fmt(lingkarPaha),
                    "Estimasi 1/2 Lingkar Kaki Bawah" to fmt(lebarLututBawah),
                    "Panjang Celana" to fmt(panjang)
                ),
                catatan = "Sudah termasuk kelonggaran ${fmt(g)} pada pinggang & pinggul. Tambahkan kampuh obras/jahit sesuai jenis bahan celana."
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("polabusana_prefs", Context.MODE_PRIVATE)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PolaBusanaScreen(
                        initialJenis = if (prefs.getString("jenis", "BAJU") == "CELANA") {
                            JenisPola.CELANA
                        } else {
                            JenisPola.BAJU
                        },
                        initialUkuran1 = prefs.getString("ukuran1", "92") ?: "92",
                        initialPinggul = prefs.getString("pinggul", "98") ?: "98",
                        initialPanjang = prefs.getString("panjang", "68") ?: "68",
                        initialBahu = prefs.getString("bahu", "38") ?: "38",
                        initialKelonggaran = prefs.getString("kelonggaran", "4") ?: "4",
                        onSavePrefs = { jenis, u1, pinggul, panjang, bahu, longgar ->
                            prefs.edit()
                                .putString("jenis", jenis.name)
                                .putString("ukuran1", u1)
                                .putString("pinggul", pinggul)
                                .putString("panjang", panjang)
                                .putString("bahu", bahu)
                                .putString("kelonggaran", longgar)
                                .apply()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PolaBusanaScreen(
    initialJenis: JenisPola,
    initialUkuran1: String,
    initialPinggul: String,
    initialPanjang: String,
    initialBahu: String,
    initialKelonggaran: String,
    onSavePrefs: (JenisPola, String, String, String, String, String) -> Unit
) {
    var jenis by remember { mutableStateOf(initialJenis) }
    var ukuran1 by remember { mutableStateOf(initialUkuran1) }
    var pinggul by remember { mutableStateOf(initialPinggul) }
    var panjang by remember { mutableStateOf(initialPanjang) }
    var bahu by remember { mutableStateOf(initialBahu) }
    var kelonggaran by remember { mutableStateOf(initialKelonggaran) }
    var hasil by remember { mutableStateOf<HasilPola?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "PolaBusana Studio",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Pilih Jenis Pola",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JenisPola.entries.forEach { item ->
                    FilterChip(
                        selected = jenis == item,
                        onClick = {
                            jenis = item
                            hasil = null
                        },
                        label = { Text(item.label) }
                    )
                }
            }

            OutlinedTextField(
                value = ukuran1,
                onValueChange = { ukuran1 = it },
                label = {
                    Text(
                        if (jenis == JenisPola.BAJU) "Lingkar Dada (cm)"
                        else "Lingkar Pinggang (cm)"
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = pinggul,
                onValueChange = { pinggul = it },
                label = { Text("Lingkar Pinggul (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = panjang,
                onValueChange = { panjang = it },
                label = {
                    Text(
                        if (jenis == JenisPola.BAJU) "Panjang Baju (cm)"
                        else "Panjang Celana (cm)"
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (jenis == JenisPola.BAJU) {
                OutlinedTextField(
                    value = bahu,
                    onValueChange = { bahu = it },
                    label = { Text("Lebar Bahu (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = kelonggaran,
                onValueChange = { kelonggaran = it },
                label = { Text("Kelonggaran (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val u1 = ukuran1.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val pg = pinggul.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val pj = panjang.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val bh = bahu.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val lg = kelonggaran.replace(",", ".").toDoubleOrNull() ?: 0.0

                        onSavePrefs(jenis, ukuran1, pinggul, panjang, bahu, kelonggaran)
                        hasil = hitungPola(
                            jenis = jenis,
                            lingkarDadaOrPinggang = u1,
                            lingkarPinggul = pg,
                            panjang = pj,
                            lebarBahu = bh,
                            kelonggaranCm = lg
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hitung Pola")
                }

                OutlinedButton(
                    onClick = {
                        ukuran1 = ""
                        pinggul = ""
                        panjang = ""
                        bahu = ""
                        kelonggaran = "4"
                        hasil = null
                    }
                ) {
                    Text("Reset")
                }
            }

            hasil?.let { dataHasil ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Hasil Perhitungan ${jenis.label}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        dataHasil.ringkasan.forEach { (namaBagian, nilaiUkuran) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = namaBagian)
                                Text(
                                    text = nilaiUkuran,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = dataHasil.catatan,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

