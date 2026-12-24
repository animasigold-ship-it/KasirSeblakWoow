package com.seblakwow.kasir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Cream = Color(0xFFFFF1D6)
private val Red = Color(0xFFB5161B)
private val Dark = Color(0xFF35231D)

data class Product(val name: String, val price: Int, val category: String, val isSeblak: Boolean = false)
data class CartItem(val name: String, val price: Int, var qty: Int = 1)
data class Sale(val time: Long, val total: Int, val method: String, val items: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KasirApp(getSales(), ::saveSales) }
    }

    private fun getSales(): MutableList<Sale> {
        val raw = getSharedPreferences("kasir", MODE_PRIVATE).getString("sales", "[]") ?: "[]"
        val arr = JSONArray(raw)
        val out = mutableListOf<Sale>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(Sale(o.getLong("time"), o.getInt("total"), o.getString("method"), o.getString("items")))
        }
        return out
    }

    private fun saveSales(sales: List<Sale>) {
        val arr = JSONArray()
        sales.forEach {
            arr.put(JSONObject().put("time", it.time).put("total", it.total)
                .put("method", it.method).put("items", it.items))
        }
        getSharedPreferences("kasir", MODE_PRIVATE).edit().putString("sales", arr.toString()).apply()
    }
}

private val products = listOf(
    Product("Seblak Biasa", 10000, "Paket", true),
    Product("Seblak Baso", 12000, "Paket", true),
    Product("Seblak Sosis", 13000, "Paket", true),
    Product("Seblak Ceker", 15000, "Paket", true),
    Product("Seblak Tulangan", 15000, "Paket", true),
    Product("Seblak Komplit", 35000, "Paket", true),
    Product("Kerupuk", 1000, "Topping"), Product("Mie", 2000, "Topping"),
    Product("Sayur", 1000, "Topping"), Product("Telur", 3000, "Topping"),
    Product("Jamur Enoki", 2000, "Topping"), Product("Ceker", 2000, "Topping"),
    Product("Tulangan", 2000, "Topping"), Product("Sosis Kecil", 2000, "Topping"),
    Product("Sosis Besar", 4000, "Topping"), Product("Bakso Daging", 2000, "Topping"),
    Product("Dumpling Keju", 2000, "Topping"), Product("Dumpling Ayam", 2000, "Topping"),
    Product("Twister", 2000, "Topping"), Product("Cikuwa", 2000, "Topping"),
    Product("Kembang Cumi", 2000, "Topping"),
    Product("Es Teh", 4000, "Minuman"), Product("Es Jeruk", 4000, "Minuman"),
    Product("Joshua", 6000, "Minuman"), Product("Matcha Latte", 10000, "Minuman")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirApp(sales: MutableList<Sale>, persist: (List<Sale>) -> Unit) {
    var page by remember { mutableStateOf("Kasir") }
    var category by remember { mutableStateOf("Paket") }
    val cart = remember { mutableStateListOf<CartItem>() }
    var spice by remember { mutableIntStateOf(1) }
    var spiceOpen by remember { mutableStateOf(false) }
    var cash by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Tunai") }

    val total = cart.sumOf { it.price * it.qty }
    val money: (Int) -> String = { "Rp" + "%,d".format(Locale("id", "ID"), it).replace(',', '.') }

    MaterialTheme(colorScheme = lightColorScheme(primary = Red, background = Cream, surface = Color.White)) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column { Text("SEBLAK WOW", fontWeight = FontWeight.Black); Text("Aplikasi Kasir Offline", fontSize = 12.sp) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Red, titleContentColor = Color.White)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Kasir", "Riwayat", "Laporan").forEach { p ->
                        NavigationBarItem(selected = page == p, onClick = { page = p },
                            icon = { Text(when(p) { "Kasir" -> "🛒"; "Riwayat" -> "🧾"; else -> "📊" }) },
                            label = { Text(p) })
                    }
                }
            },
            containerColor = Cream
        ) { pad ->
            when (page) {
                "Kasir" -> Column(Modifier.padding(pad).fillMaxSize().padding(12.dp)) {
                    Text("Pilih Menu", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Dark)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Paket", "Topping", "Minuman").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Level pedas: ", fontWeight = FontWeight.SemiBold)
                        Box {
                            OutlinedButton(onClick = { spiceOpen = true }) { Text("Level $spice ▾") }
                            DropdownMenu(expanded = spiceOpen, onDismissRequest = { spiceOpen = false }) {
                                (1..15).forEach { l -> DropdownMenuItem(text = { Text("Level $l") }, onClick = { spice = l; spiceOpen = false }) }
                            }
                        }
                        Text(if (spice <= 5) "Gratis" else if (spice <= 10) "+Rp1.000" else "+Rp2.000",
                            color = Red, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Daftar menu", fontWeight = FontWeight.Bold)
                        Text("Ketuk + untuk menambah", fontSize = 11.sp, color = Color.Gray)
                    }
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(products.filter { it.category == category }) { p ->
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(p.name, fontWeight = FontWeight.SemiBold)
                                        Text(money(p.price), color = Red, fontWeight = FontWeight.Bold)
                                    }
                                    Button(onClick = {
                                        val extra = if (p.isSeblak) when { spice <= 5 -> 0; spice <= 10 -> 1000; else -> 2000 } else 0
                                        val label = if (p.isSeblak) "${p.name} (Lv.$spice)" else p.name
                                        val idx = cart.indexOfFirst { it.name == label && it.price == p.price + extra }
                                        if (idx >= 0) cart[idx] = cart[idx].copy(qty = cart[idx].qty + 1)
                                        else cart.add(CartItem(label, p.price + extra))
                                    }) { Text("+ Tambah") }
                                }
                            }
                        }
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Text("Keranjang (${cart.sumOf { it.qty }} item)", fontWeight = FontWeight.Bold)
                            if (cart.isEmpty()) Text("Belum ada pesanan", color = Color.Gray)
                            cart.forEachIndexed { i, item ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${item.name}  x${item.qty}", Modifier.weight(1f), fontSize = 13.sp)
                                    Text(money(item.price * item.qty), fontSize = 13.sp)
                                    TextButton(onClick = { if (item.qty > 1) cart[i] = item.copy(qty = item.qty - 1) else cart.removeAt(i) }) { Text("−") }
                                }
                            }
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("TOTAL", fontWeight = FontWeight.Black, fontSize = 18.sp)
                                Text(money(total), fontWeight = FontWeight.Black, fontSize = 20.sp, color = Red)
                            }
                            OutlinedTextField(value = cash, onValueChange = { cash = it.filter(Char::isDigit) },
                                label = { Text("Uang diterima (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Pembayaran:")
                                Spacer(Modifier.width(8.dp))
                                listOf("Tunai", "QRIS").forEach { m ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = paymentMethod == m, onClick = { paymentMethod = m })
                                        Text(m, fontSize = 13.sp)
                                    }
                                }
                            }
                            val change = (cash.toIntOrNull() ?: 0) - total
                            if (paymentMethod == "Tunai" && cash.isNotBlank())
                                Text("Kembalian: ${money(change.coerceAtLeast(0))}", color = if (change >= 0) Color(0xFF26733A) else Red)
                            Button(
                                onClick = {
                                    if (cart.isEmpty()) message = "Keranjang masih kosong"
                                    else if (paymentMethod == "Tunai" && (cash.toIntOrNull() ?: 0) < total) message = "Uang diterima belum cukup"
                                    else {
                                        val desc = cart.joinToString(", ") { "${it.name} x${it.qty}" }
                                        sales.add(0, Sale(System.currentTimeMillis(), total, paymentMethod, desc))
                                        persist(sales)
                                        cart.clear(); cash = ""; message = "Transaksi berhasil disimpan!"
                                    }
                                },
                                enabled = cart.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Red)
                            ) { Text("SIMPAN TRANSAKSI") }
                            if (message.isNotBlank()) Text(message, color = Red, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                "Riwayat" -> Column(Modifier.padding(pad).fillMaxSize().padding(12.dp)) {
                    Text("Riwayat Transaksi", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    if (sales.isEmpty()) Text("Belum ada transaksi.")
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sales) { s ->
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                    Text(SimpleDateFormat("dd-MM-yyyy HH:mm", Locale("id", "ID")).format(Date(s.time)), color = Color.Gray)
                                    Text(money(s.total), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Red)
                                    Text("Pembayaran: ${s.method}")
                                    Text(s.items, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                else -> {
                    val now = System.currentTimeMillis()
                    val today = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(now))
                    val month = SimpleDateFormat("yyyyMM", Locale.US).format(Date(now))
                    val todaySales = sales.filter { SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(it.time)) == today }
                    val monthSales = sales.filter { SimpleDateFormat("yyyyMM", Locale.US).format(Date(it.time)) == month }
                    Column(Modifier.padding(pad).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Laporan Penjualan", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        SummaryCard("Omzet Hari Ini", money(todaySales.sumOf { it.total }))
                        SummaryCard("Transaksi Hari Ini", "${todaySales.size} transaksi")
                        SummaryCard("Omzet Bulan Ini", money(monthSales.sumOf { it.total }))
                        SummaryCard("Total Transaksi", "${sales.size} transaksi")
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(title, color = Color.Gray)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Red)
        }
    }
}
