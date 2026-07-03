package com.example.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Order
import com.example.domain.model.Product
import com.example.ui.screens.viewmodels.HomeViewModel
import com.example.ui.screens.viewmodels.ceyvanaViewModel
import com.example.di.ServiceLocator
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    onNavigateToProducts: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToInvoices: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModel = ceyvanaViewModel {
        HomeViewModel(
            productRepository = ServiceLocator.provideProductRepository(),
            orderRepository = ServiceLocator.provideOrderRepository(),
            customerRepository = ServiceLocator.provideCustomerRepository(),
            authRepository = ServiceLocator.provideAuthRepository()
        )
    }
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val todayRevenue by viewModel.todayRevenue.collectAsState()
    val todayOrderCount by viewModel.todayOrderCount.collectAsState()
    val lowStockCount by viewModel.lowStockCount.collectAsState()
    val totalCustomers by viewModel.totalCustomers.collectAsState()
    val recentOrders by viewModel.recentOrders.collectAsState()
    val lowStockProducts by viewModel.lowStockProducts.collectAsState()

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "LK"))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ForestGreen, ExtraDarkGreen)
                )
            )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "CEYVANA",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Gold,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "PREMIUM CEYLON SPICES",
                                fontSize = 9.sp,
                                color = Ivory.copy(alpha = 0.7f),
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.5.sp
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            viewModel.logout()
                            onLogout()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "Sign Out",
                                tint = Color(0xFFE74C3C)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Welcome Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = GlassCardColor),
                    border = BorderStroke(1.dp, GlassCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(Cinnamon, CinnamonLight)
                                        ),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🌿", fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Ayubowan,",
                                    color = Ivory.copy(alpha = 0.6f),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = currentUser?.displayName ?: "Spices Manager",
                                    color = Ivory,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 18.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Manage your global Ceylon spices catalogue, sales invoices, and export logs seamlessly on-the-go.",
                            color = Ivory.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // 2. Metrics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "BUSINESS INSIGHTS",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        letterSpacing = 1.5.sp,
                        color = Gold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricCard(
                            title = "Total Sales",
                            value = currencyFormat.format(todayRevenue),
                            icon = Icons.Default.Payments,
                            backgroundColor = Color(0xFFE8F5E9),
                            iconColor = Color(0xFF2E7D32),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "Total Orders",
                            value = todayOrderCount.toString(),
                            icon = Icons.Default.ShoppingCart,
                            backgroundColor = Color(0xFFE3F2FD),
                            iconColor = Color(0xFF1565C0),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricCard(
                            title = "Low Stock Alert",
                            value = lowStockCount.toString(),
                            icon = Icons.Default.Warning,
                            backgroundColor = Color(0xFFFFF3E0),
                            iconColor = Color(0xFFEF6C00),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "Total Buyers",
                            value = totalCustomers.toString(),
                            icon = Icons.Default.People,
                            backgroundColor = Color(0xFFF3E5F5),
                            iconColor = Color(0xFF6A1B9A),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Quick Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "MANAGEMENT PORTALS",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        letterSpacing = 1.5.sp,
                        color = Gold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionCard(
                            label = "Spices\nCatalogue",
                            icon = Icons.Default.MenuBook,
                            color = Gold,
                            onClick = onNavigateToProducts,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCard(
                            label = "Wholesale\nOrders",
                            icon = Icons.Default.AddShoppingCart,
                            color = Color(0xFFE67E22),
                            onClick = onNavigateToOrders,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCard(
                            label = "Export\nInvoices",
                            icon = Icons.Default.ReceiptLong,
                            color = Color(0xFF2ECC71),
                            onClick = onNavigateToInvoices,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. Low Stock Critical Warnings
            if (lowStockProducts.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "CRITICAL LOW STOCK ALERTS",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 12.sp,
                                letterSpacing = 1.5.sp,
                                color = Color(0xFFE74C3C)
                            )
                            Box(
                                modifier = Modifier
                                    .background(Color(0x33E74C3C), shape = CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "ACTION REQUIRED",
                                    color = Color(0xFFE74C3C),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        lowStockProducts.take(3).forEach { product ->
                            LowStockRow(product = product)
                        }
                    }
                }
            }

            // 5. Recent Active Orders
            item {
                Text(
                    text = "RECENT WHOLESALE ORDERS",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 12.sp,
                    letterSpacing = 1.5.sp,
                    color = Gold
                )
            }

            if (recentOrders.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GlassCardColor),
                        border = BorderStroke(1.dp, GlassCardBorder),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No recent orders placed today.",
                                color = Ivory.copy(alpha = 0.5f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(recentOrders) { order ->
                    OrderDashboardItem(order = order, currencyFormat = currencyFormat)
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    val isSales = title.contains("Sales", ignoreCase = true) || title.contains("Revenue", ignoreCase = true)
    val isOrders = title.contains("Orders", ignoreCase = true)
    val isWarning = title.contains("Stock", ignoreCase = true) || title.contains("Alert", ignoreCase = true)

    val cardBrush = when {
        isSales -> Brush.linearGradient(
            colors = listOf(DarkGold, Gold, LightGold)
        )
        isOrders -> Brush.linearGradient(
            colors = listOf(Cinnamon, CinnamonLight)
        )
        else -> null
    }

    val containerColor = if (cardBrush != null) Color.Transparent else GlassCardColor
    val textColor = if (isSales) ForestGreen else Ivory
    val subTextColor = if (isSales) ForestGreen.copy(alpha = 0.7f) else Ivory.copy(alpha = 0.6f)
    val actualIconColor = if (isSales) ForestGreen else if (isOrders) Ivory else if (isWarning) Color(0xFFE74C3C) else Gold

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = if (cardBrush == null) BorderStroke(1.dp, if (isWarning) Color(0x4DE74C3C) else GlassCardBorder) else null,
        modifier = modifier
            .then(
                if (cardBrush != null) {
                    Modifier.background(brush = cardBrush, shape = RoundedCornerShape(24.dp))
                } else Modifier
            )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = if (isSales) ForestGreen.copy(alpha = 0.12f) else if (isOrders) Ivory.copy(alpha = 0.15f) else GlassCardColor,
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = actualIconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title.uppercase(),
                color = subTextColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun QuickActionCard(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardColor),
        border = BorderStroke(1.dp, GlassCardBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(color.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label,
                color = Ivory,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 15.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun LowStockRow(product: Product) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardColor),
        border = BorderStroke(1.dp, Color(0x33E74C3C)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Ivory
                )
                Text(
                    text = "SKU: ${product.sku} | Category: ${product.category.displayName}",
                    fontSize = 10.sp,
                    color = Ivory.copy(alpha = 0.5f)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${product.currentStock} Units",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = Color(0xFFE74C3C)
                )
                Text(
                    text = "Min: ${product.minStock}",
                    fontSize = 9.sp,
                    color = Ivory.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun OrderDashboardItem(order: Order, currencyFormat: NumberFormat) {
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardColor),
        border = BorderStroke(1.dp, GlassCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = order.orderNumber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Gold
                )
                Text(
                    text = order.customerName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Ivory
                )
                Text(
                    text = "Placed at ${sdf.format(order.createdAt)} | ${order.items.size} Items",
                    fontSize = 10.sp,
                    color = Ivory.copy(alpha = 0.5f)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = currencyFormat.format(order.grandTotal),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 14.sp,
                    color = Gold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0x2627AE60),
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = order.orderStatus.label,
                        color = Color(0xFF27AE60),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
