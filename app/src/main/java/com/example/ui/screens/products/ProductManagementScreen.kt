package com.example.ui.screens.products

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.*
import com.example.ui.screens.viewmodels.ProductViewModel
import com.example.ui.screens.viewmodels.ceyvanaViewModel
import com.example.di.ServiceLocator
import java.text.NumberFormat
import java.util.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProductViewModel = ceyvanaViewModel {
        ProductViewModel(ServiceLocator.provideProductRepository())
    }
) {
    val context = LocalContext.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val filteredProducts by viewModel.filteredProducts.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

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
                    title = { Text("Ceylon Spices Catalogue", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = Gold) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Gold)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = Gold,
                    contentColor = ExtraDarkGreen
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Product")
                }
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
            // 1. Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                placeholder = { Text("Search by name, SKU, or ingredients...", color = Ivory.copy(alpha = 0.5f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Gold) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = GlassCardBorder,
                    focusedTextColor = Ivory,
                    unfocusedTextColor = Ivory,
                    focusedContainerColor = GlassCardColor,
                    unfocusedContainerColor = GlassCardColor,
                    focusedLabelColor = Gold,
                    unfocusedLabelColor = Ivory.copy(alpha = 0.6f)
                )
            )

            // 2. Categories Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoryChip(
                        label = "All Spices",
                        isSelected = selectedCategory == null,
                        onClick = { viewModel.onCategorySelected(null) }
                    )
                }
                items(SpiceCategory.values()) { category ->
                    CategoryChip(
                        label = category.displayName,
                        isSelected = selectedCategory == category,
                        onClick = { viewModel.onCategorySelected(category) }
                    )
                }
            }

            // 3. Product Grid/List
            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🌱", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No spices found matching criteria.",
                            color = Ivory.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredProducts) { product ->
                        ProductItemCard(
                            product = product,
                            currencyFormat = currencyFormat,
                            onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                            onDelete = {
                                viewModel.deleteProduct(product.id)
                                Toast.makeText(context, "Product removed", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }

        // Add Product Dialog Form
        if (showAddDialog) {
            AddProductDialog(
                onDismiss = { showAddDialog = false },
                onSave = { newProduct ->
                    viewModel.saveProduct(newProduct)
                    showAddDialog = false
                    Toast.makeText(context, "New Spice Added!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}
}

@Composable
fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (isSelected) Gold else GlassCardColor,
        border = BorderStroke(1.dp, if (isSelected) Gold else GlassCardBorder),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) ExtraDarkGreen else Ivory,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun ProductItemCard(
    product: Product,
    currencyFormat: NumberFormat,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GlassCardColor),
        border = BorderStroke(1.dp, GlassCardBorder),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Chip Tag
                Box(
                    modifier = Modifier
                        .background(Gold.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = product.category.displayName,
                        color = Gold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (product.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (product.isFavorite) Color.Red else Ivory.copy(alpha = 0.6f)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete",
                            tint = Color(0xFFE74C3C)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                fontSize = 16.sp,
                color = Ivory
            )

            Text(
                text = "SKU: ${product.sku} | Supplier: ${product.supplier}",
                fontSize = 11.sp,
                color = Ivory.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.shortDescription,
                fontSize = 12.sp,
                color = Ivory.copy(alpha = 0.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Price Range Display
                val minPrice = product.variants.minOfOrNull { it.retailPrice } ?: 0.0
                val maxPrice = product.variants.maxOfOrNull { it.retailPrice } ?: 0.0
                val priceText = if (minPrice == maxPrice) {
                    currencyFormat.format(minPrice)
                } else {
                    "${currencyFormat.format(minPrice)} - ${currencyFormat.format(maxPrice)}"
                }

                Text(
                    text = priceText,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 14.sp,
                    color = Gold
                )

                // Stock Indicator
                val isLow = product.currentStock <= product.minStock
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isLow) Color(0x33E74C3C) else Color(0x2627AE60),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${product.currentStock} in stock",
                        color = if (isLow) Color(0xFFE74C3C) else Color(0xFF27AE60),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductDialog(
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(SpiceCategory.CINNAMON) }
    var shortDesc by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("Ceylomira Estates") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register New Premium Spice", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Product Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = sku,
                        onValueChange = { sku = it },
                        label = { Text("SKU Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Retail Price (LKR)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it },
                        label = { Text("Initial Stock Units") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = shortDesc,
                        onValueChange = { shortDesc = it },
                        label = { Text("Short Description") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Text("Select Spice Category", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SpiceCategory.values()) { cat ->
                            Surface(
                                color = if (category == cat) Color(0xFF1B4332) else Color(0xFFECEFF1),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.clickable { category = cat }
                            ) {
                                Text(
                                    text = cat.displayName,
                                    color = if (category == cat) Color.White else Color.Black,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && sku.isNotBlank()) {
                        val parsedPrice = price.toDoubleOrNull() ?: 500.0
                        val parsedStock = stock.toIntOrNull() ?: 50
                        val newProduct = Product(
                            name = name,
                            sku = sku,
                            category = category,
                            shortDescription = shortDesc.ifBlank { "Premium Ceylon Spice" },
                            longDescription = "Harvested under authentic Ceylon sun.",
                            ingredients = listOf(name),
                            healthBenefits = listOf("Aromatic booster"),
                            storageInstructions = "Dry storage",
                            shelfLife = "24 Months",
                            cookingUses = listOf("Seasoning"),
                            certifications = listOf(Certification.ISO_22000),
                            currentStock = parsedStock,
                            supplier = supplier,
                            warehouse = "Colombo HQ",
                            variants = listOf(
                                ProductVariant(
                                    weightGrams = 100,
                                    weightDisplay = "100g Jar",
                                    retailPrice = parsedPrice,
                                    wholesalePrice = parsedPrice * 0.8,
                                    stockQuantity = parsedStock
                                )
                            )
                        )
                        onSave(newProduct)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
            ) {
                Text("Register Spice")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}
