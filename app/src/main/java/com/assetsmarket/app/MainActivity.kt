package com.assetsmarket.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.assetsmarket.app.data.MarketState
import com.assetsmarket.app.data.Product
import com.assetsmarket.app.ui.theme.MarketBackground
import com.assetsmarket.app.ui.theme.MarketColorScheme
import com.assetsmarket.app.ui.theme.MarketGold
import com.assetsmarket.app.ui.theme.MarketMuted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.snapshotFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme(colorScheme = MarketColorScheme) {
                AssetsMarketApp()
            }
        }
    }
}

@Composable
private fun AssetsMarketApp(
    marketViewModel: MarketViewModel = viewModel()
) {
    val state by marketViewModel.state.collectAsState()

    Scaffold(
        containerColor = MarketBackground,
        bottomBar = {
            BottomNavigation(state = state, onNavigate = marketViewModel::navigate)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AppHeader(
                state = state,
                onFavorites = { marketViewModel.navigate("favorites") },
                onCart = { marketViewModel.navigate("cart") }
            )

            when (state.screen) {
                "details" -> ProductDetailsScreen(
                    state = state,
                    onCart = marketViewModel::toggleCart,
                    onFavorite = marketViewModel::toggleFavorite
                )

                "cart" -> ProductCollectionScreen(
                    title = "سلة المشتريات",
                    products = state.products.filter { it.id in state.cart },
                    emptyMessage = "سلتك فارغة حالياً",
                    actionLabel = "إزالة",
                    onProductClick = marketViewModel::openProduct,
                    onAction = marketViewModel::toggleCart
                )

                "favorites" -> ProductCollectionScreen(
                    title = "قائمة الأمنيات",
                    products = state.products.filter { it.id in state.favorites },
                    emptyMessage = "لم تضف أي منتج للمفضلة",
                    actionLabel = "إزالة",
                    onProductClick = marketViewModel::openProduct,
                    onAction = marketViewModel::toggleFavorite
                )

                "orders" -> EmptySection(
                    title = "طلباتي",
                    message = "ستظهر مشترياتك الرقمية هنا بعد إتمام الدفع.",
                    symbol = "▣"
                )

                "profile" -> ProfileScreen()

                else -> HomeScreen(
                    state = state,
                    onQueryChange = marketViewModel::search,
                    onCategoryChange = marketViewModel::selectCategory,
                    onProductClick = marketViewModel::openProduct,
                    onFavorite = marketViewModel::toggleFavorite,
                    onCart = marketViewModel::toggleCart,
                    onLoadMore = marketViewModel::loadNextPage
                )
            }
        }
    }
}

@Composable
private fun AppHeader(
    state: MarketState,
    onFavorites: () -> Unit,
    onCart: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "ASSETS",
                color = MarketGold,
                fontSize = 21.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Text(
                text = "سوق الأصول الرقمية",
                color = MarketMuted,
                fontSize = 12.sp
            )
        }

        IconButton(onClick = onFavorites) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = "المفضلة",
                tint = MarketGold
            )
        }

        Box(contentAlignment = Alignment.TopEnd) {
            IconButton(onClick = onCart) {
                Icon(
                    imageVector = Icons.Default.ShoppingBag,
                    contentDescription = "سلة المشتريات",
                    tint = MarketGold
                )
            }

            if (state.cart.isNotEmpty()) {
                Text(
                    text = state.cart.size.toString(),
                    color = Color.Black,
                    fontSize = 9.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MarketGold)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    state: MarketState,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onFavorite: (Product) -> Unit,
    onCart: (Product) -> Unit,
    onLoadMore: () -> Unit
) {
    val gridState = rememberLazyGridState()
    val products = remember(state.products, state.query, state.category) {
        state.products.filter { product ->
            val categoryMatches =
                state.category == "الكل" || product.category == state.category
            val queryMatches = state.query.isBlank() ||
                product.title.contains(state.query, ignoreCase = true) ||
                product.category.contains(state.query, ignoreCase = true)
            categoryMatches && queryMatches
        }
    }

    LaunchedEffect(gridState, products.size, state.isLoading) {
        snapshotFlow {
            val layoutInfo = gridState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 4
        }
            .distinctUntilChanged()
            .filter { it && !state.isLoading }
            .collectLatest {
                onLoadMore()
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF241A14))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "اصنع شيئاً استثنائياً",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "أصول رقمية مختارة لمشاريعك",
                        color = MarketMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Text(text = "✦", fontSize = 46.sp, color = MarketGold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text("ابحث عن أصل رقمي...", color = MarketMuted)
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MarketGold
                )
            },
            shape = RoundedCornerShape(15.dp)
        )

        val categories = listOf("الكل", "قوالب", "تصميم", "صوت", "صور", "خطوط")

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 7.dp)
        ) {
            items(categories) { category ->
                AssistChip(
                    onClick = { onCategoryChange(category) },
                    label = { Text(category) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (category == state.category) {
                            MarketGold
                        } else {
                            Color(0xFF1C1B19)
                        },
                        labelColor = if (category == state.category) {
                            Color.Black
                        } else {
                            Color.White
                        }
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "مختارة لك",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${products.size} منتج",
                color = MarketMuted,
                fontSize = 12.sp
            )
        }

        if (products.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("لا توجد نتائج مطابقة", color = MarketMuted)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(
                    items = products,
                    key = { product -> product.id }
                ) { product ->
                    ProductCard(
                        product = product,
                        state = state,
                        onClick = { onProductClick(product) },
                        onFavorite = { onFavorite(product) },
                        onCart = { onCart(product) }
                    )
                }

                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    TextButton(
                        onClick = onLoadMore,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (state.isLoading) "جارٍ التحميل..." else "تحميل المزيد",
                            color = MarketGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    state: MarketState,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onCart: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF181715))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .background(Color(product.accent)),
                contentAlignment = Alignment.Center
            ) {
                Text(product.icon, fontSize = 48.sp, color = MarketGold)

                IconButton(
                    onClick = onFavorite,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = if (product.id in state.favorites) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = "إضافة للمفضلة",
                        tint = if (product.id in state.favorites) {
                            Color(0xFFFF7979)
                        } else {
                            Color.White
                        }
                    )
                }
            }

            Column(modifier = Modifier.padding(11.dp)) {
                Text(
                    text = product.title,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp
                )

                Text(
                    text = "★ ${product.rating} · ${product.category}",
                    color = MarketMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${product.price.toInt()}",
                        color = MarketGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "＋",
                        color = MarketGold,
                        fontSize = 20.sp,
                        modifier = Modifier.clickable(onClick = onCart)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductDetailsScreen(
    state: MarketState,
    onCart: (Product) -> Unit,
    onFavorite: (Product) -> Unit
) {
    val product = state.selectedProduct ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(product.accent)),
            contentAlignment = Alignment.Center
        ) {
            Text(product.icon, color = MarketGold, fontSize = 78.sp)
        }

        Text(
            text = product.category,
            color = MarketGold,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 20.dp)
        )

        Text(
            text = product.title,
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 7.dp)
        )

        Text(
            text = "★ ${product.rating} · ${product.downloads} عملية تنزيل",
            color = MarketMuted,
            modifier = Modifier.padding(top = 8.dp)
        )

        Text(
            text = product.description,
            color = Color(0xFFD2CEC7),
            fontSize = 15.sp,
            lineHeight = 24.sp,
            modifier = Modifier.padding(top = 18.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$${product.price.toInt()}",
                color = MarketGold,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { onCart(product) }) {
                Text(
                    if (product.id in state.cart) {
                        "إزالة من السلة"
                    } else {
                        "أضف إلى السلة"
                    }
                )
            }
        }

        TextButton(onClick = { onFavorite(product) }) {
            Text(
                if (product.id in state.favorites) {
                    "♥ محفوظ في المفضلة"
                } else {
                    "♡ أضف للمفضلة"
                },
                color = MarketGold
            )
        }
    }
}

@Composable
private fun ProductCollectionScreen(
    title: String,
    products: List<Product>,
    emptyMessage: String,
    actionLabel: String,
    onProductClick: (Product) -> Unit,
    onAction: (Product) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        if (products.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(emptyMessage, color = MarketMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(
                    items = products,
                    key = { product -> product.id }
                ) { product ->
                    Card(
                        onClick = { onProductClick(product) },
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF181715)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = product.icon,
                                fontSize = 32.sp,
                                modifier = Modifier.padding(end = 14.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.title, color = Color.White)
                                Text(
                                    text = "$${product.price.toInt()}",
                                    color = MarketGold
                                )
                            }
                            TextButton(onClick = { onAction(product) }) {
                                Text(actionLabel, color = MarketMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySection(
    title: String,
    message: String,
    symbol: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(symbol, fontSize = 54.sp, color = MarketGold)
            Text(
                text = title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = message,
                color = MarketMuted,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

@Composable
private fun ProfileScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = null,
            tint = MarketGold,
            modifier = Modifier
                .size(82.dp)
                .padding(top = 12.dp)
        )

        Text(
            text = "مرحباً بك",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 12.dp)
        )

        Text(
            text = "سجّل الدخول لمزامنة مشترياتك",
            color = MarketMuted,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("تسجيل الدخول")
        }

        TextButton(onClick = {}) {
            Text("إنشاء حساب جديد", color = MarketGold)
        }

        Text(
            text = "اربط هذه الشاشة بمزود مصادقة قبل استخدام حسابات حقيقية.",
            color = MarketMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun BottomNavigation(
    state: MarketState,
    onNavigate: (String) -> Unit
) {
    val destinations = listOf(
        Triple("home", "الرئيسية", Icons.Default.Home),
        Triple("orders", "طلباتي", Icons.Default.ListAlt),
        Triple("cart", "السلة", Icons.Default.ShoppingBag),
        Triple("profile", "حسابي", Icons.Default.AccountCircle)
    )

    NavigationBar(containerColor = Color(0xFF111110)) {
        destinations.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = state.screen == route ||
                    (route == "home" && state.screen == "details"),
                onClick = { onNavigate(route) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(label, fontSize = 10.sp)
                }
            )
        }
    }
}
