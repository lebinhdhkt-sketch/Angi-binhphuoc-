package com.angi.binhphuoc

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.angi.binhphuoc.data.*
import kotlinx.coroutines.launch

private val Green = Color(0xFF176B45)
private val Cream = Color(0xFFF7F5EF)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                FoodApp()
            }
        }
    }
}

@Composable
fun FoodApp() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var categories by remember {
        mutableStateOf<List<FoodCategory>>(emptyList())
    }

    var restaurants by remember {
        mutableStateOf<List<Restaurant>>(emptyList())
    }

    var search by remember {
        mutableStateOf("")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf("")
    }

    var selectedCategory by remember {
        mutableStateOf("")
    }

    fun loadData() {
        scope.launch {
            loading = true
            error = ""

            try {
                categories =
                    SupabaseRepository.getCategories()

                restaurants =
                    SupabaseRepository.getRestaurants()

            } catch (e: Exception) {
                error = e.message ?: "Không thể tải dữ liệu"
            }

            loading = false
        }
    }

    LaunchedEffect(Unit) {
        loadData()
    }

    val filtered = restaurants.filter {
        val keyword = search.trim()

        (keyword.isEmpty() ||
            it.name.contains(keyword, true) ||
            it.description.contains(keyword, true) ||
            it.address.contains(keyword, true))
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                listOf(
                    "Trang chủ",
                    "Khám phá",
                    "Bản đồ",
                    "Tài khoản"
                ).forEachIndexed { index, label ->

                    NavigationBarItem(
                        selected = index == 0,
                        onClick = {
                            if (index == 1) {
                                search = ""
                            }
                            if (index == 2) {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(
                                        "https://www.google.com/maps/search/?api=1&query=quan+an+Binh+Long+Binh+Phuoc"
                                    )
                                )
                                context.startActivity(intent)
                            }
                        },
                        icon = {
                            Text(
                                listOf("⌂", "⌕", "⌖", "♙")[index],
                                fontSize = 22.sp
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(padding)
        ) {

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Green)
                        .padding(20.dp)
                ) {

                    Text(
                        "KHÁM PHÁ ẨM THỰC",
                        color = Color.White,
                        fontSize = 12.sp
                    )

                    Text(
                        "Ăn Gì Bình Phước?",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Khám phá món ngon tại Bình Long",
                        color = Color.White.copy(alpha = 0.8f)
                    )

                    Spacer(Modifier.height(18.dp))

                    BasicTextField(
                        value = search,
                        onValueChange = {
                            search = it
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(16.dp),
                        decorationBox = { inner ->
                            if (search.isEmpty()) {
                                Text(
                                    "Bạn muốn ăn món gì hôm nay?",
                                    color = Color.Gray
                                )
                            }
                            inner()
                        }
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        "Danh mục ẩm thực",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        items(categories) { category ->

                            Surface(
                                color = if (
                                    selectedCategory == category.name
                                ) Green else Color.White,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.clickable {
                                    selectedCategory =
                                        if (selectedCategory == category.name)
                                            "" else category.name
                                }
                            ) {
                                Text(
                                    category.name,
                                    color = if (
                                        selectedCategory == category.name
                                    ) Color.White else Green,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Quán ăn tại Bình Long",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(onClick = { loadData() }) {
                        Text("Làm mới")
                    }
                }
            }

            if (loading) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Green)
                    }
                }
            }

            if (error.isNotEmpty()) {
                item {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Chưa tải được dữ liệu",
                            color = Color.Red
                        )
                        Text(error, color = Color.Gray)
                        Button(onClick = { loadData() }) {
                            Text("Thử lại")
                        }
                    }
                }
            }

            if (!loading && error.isEmpty() && filtered.isEmpty()) {
                item {
                    Text(
                        if (search.isNotEmpty())
                            "Không tìm thấy quán phù hợp."
                        else
                            "Chưa có quán được duyệt. Hãy quay lại sau nhé!",
                        modifier = Modifier.padding(20.dp),
                        color = Color.Gray
                    )
                }
            }

            items(filtered) { restaurant ->

                RestaurantCard(
                    restaurant = restaurant,
                    onMapClick = {

                        val query = if (
                            restaurant.latitude != null &&
                            restaurant.longitude != null
                        ) {
                            "${restaurant.latitude},${restaurant.longitude}"
                        } else {
                            restaurant.name + " " +
                                restaurant.address
                        }

                        val url =
                            "https://www.google.com/maps/search/?api=1&query=" +
                                Uri.encode(query)

                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(url)
                            )
                        )
                    }
                )
            }

            item {
                Spacer(Modifier.height(20.dp))
                Text(
                    "Ăn ngon quanh ta – Khám phá Bình Phước",
                    color = Green,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun RestaurantCard(
    restaurant: Restaurant,
    onMapClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 7.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {

        Column(Modifier.padding(16.dp)) {

            Text(
                restaurant.name,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Green
            )

            Spacer(Modifier.height(6.dp))

            if (restaurant.description.isNotBlank()) {
                Text(restaurant.description)
            }

            Text(
                "📍 ${restaurant.address}",
                fontSize = 13.sp,
                color = Color.Gray
            )

            if (restaurant.priceMin > 0) {
                Text(
                    "Giá: ${restaurant.priceMin} – ${restaurant.priceMax} VNĐ",
                    fontSize = 13.sp
                )
            }

            if (restaurant.phone.isNotBlank()) {
                Text(
                    "Điện thoại: ${restaurant.phone}",
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            TextButton(onClick = onMapClick) {
                Text("Xem đường đi trên Google Maps")
            }
        }
    }
}
