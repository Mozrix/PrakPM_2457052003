package com.example.prakpm_2457052003

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.prakpm_2457052003.ui.theme.PrakPM_2457052003Theme
import data.model.GameGear
import data.model.GameGearResponse
import data.model.Product
import data.repository.GearRepo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrakPM_2457052003Theme {
                AppNavigation(navController = rememberNavController())
            }
        }
    }
}

@Composable
fun AppNavigation(navController: NavController) {
    var listProduk by remember { mutableStateOf<List<Product>>(emptyList()) }

    NavHost(
        navController = navController as NavHostController,
        startDestination = "home"
    ) {
        composable("home") {
            Greeting(navController) { fetchedProducts ->
                listProduk = fetchedProducts
            }
        }

        composable(
            route = "detail/{keyword}",
            arguments = listOf(navArgument("keyword") { type = NavType.StringType })
        ) { backStackEntry ->
            val keyword = backStackEntry.arguments?.getString("keyword") ?: ""
            DetailKategori(
                keyword = keyword,
                semuaProduk = listProduk,
                onBackClick = { navController.popBackStack() },
                onProductClick = { namaProduk ->
                    navController.navigate("produk/$namaProduk")
                }
            )
        }

        composable(
            route = "produk/{namaProduk}",
            arguments = listOf(navArgument("namaProduk") { type = NavType.StringType })
        ) { backStackEntry ->
            val namaProduk = backStackEntry.arguments?.getString("namaProduk") ?: ""

            val barangPilihan = listProduk.find { it.nama == namaProduk }

            if (barangPilihan != null) {
                DetailProduk(
                    produk = barangPilihan,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun Greeting(
    navController: NavController,
    onProductsLoaded: (List<Product>) -> Unit = {}
) {
    var inventory by remember { mutableStateOf<GameGearResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isError by remember { mutableStateOf(false) }
    var isEmpty by remember { mutableStateOf(false) }
    val repository = remember { GearRepo() } 

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            val response = repository.getInventory()
            inventory = response
            onProductsLoaded(response?.product ?: emptyList())
            isLoading = false
            if (response == null) {
                isError = true
            } else {
                isEmpty = response.brands.isEmpty() && response.gear.isEmpty() && response.product.isEmpty()
            }
        } catch (e: Exception) {
            Log.e("API_ERROR", "Gagal load data: ${e.message}")
            isLoading = false
            isError = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (isError) {
            Text(
                text = "Terjadi kesalahan saat memuat data",
                color = Color.Red,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
            )
        } else if (isEmpty) {
            Text(
                text = "Data kosong",
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                inventory?.let { data ->
                    item {
                        Text(
                            text = "Top Brands",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(data.brands) { brand ->
                                GameGearItems(
                                    item = brand,
                                    onDetailClick = { namaBrand ->
                                        navController.navigate("detail/$namaBrand")
                                    },
                                    modifier = Modifier.width(160.dp)
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Gaming Gear Kategori",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    items(data.gear) { kategori ->
                        GameGearItems(
                            item = kategori,
                            onDetailClick = { namaKategori ->
                                navController.navigate("detail/$namaKategori")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GameGearItems(
    item: GameGear,
    onDetailClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = { onDetailClick(item.nama) }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp).fillMaxWidth()
        ) {
            AsyncImage(
                model = item.imgurl,
                contentDescription = item.nama,
                modifier = Modifier.size(120.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.nama,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            item.deskripsi?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PrakPM_2457052003Theme {
        Greeting(rememberNavController()) {}
    }
}
