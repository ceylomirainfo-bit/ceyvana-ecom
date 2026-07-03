package com.example.ui.screens.orders

import android.widget.Toast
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.*
import com.example.ui.screens.viewmodels.OrderViewModel
import com.example.ui.screens.viewmodels.ceyvanaViewModel
import com.example.di.ServiceLocator
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderManagementScreen(
    onNavigateBack: () -> Unit,
    viewModel: OrderViewModel = ceyvanaViewModel {
        OrderViewModel(
            orderRepository = ServiceLocator.provideOrderRepository(),
            customerRepository = ServiceLocator.provideCustomerRepository(),
            productRepository = ServiceLocator.provideProductRepository()
        )
    }
) {
    val context = LocalContext.current
    val orders by viewModel.orders.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val products by viewModel.products.collectAsState()

    val selectedCustomer by viewModel.selectedCustomer.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val paymentMethod by viewModel.paymentMethod.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val cartSubtotal by viewModel.cartSubtotal.collectAsState()

    var isCreatingOrder by remember { mutableStateOf(false) }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "LK"))
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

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
                        Text(
                            text = if (isCreatingOrder) "Create Export Order" else "Wholesale Orders Ledger",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = Gold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (isCreatingOrder) {
                                isCreatingOrder = false
                            } else {
                                onNavigateBack()
                            }
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Gold)
                        }
                    },
                    actions = {
                        if (!isCreatingOrder) {
                            Button(
                                onClick = { isCreatingOrder = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = ExtraDarkGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("New Order", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
        if (isCreatingOrder) {
            // ORDER BUILDER UI FLOW
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Customer Selector
                    item {
                        Text("1. Select Wholesale Buyer", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Gold)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (selectedCustomer == null) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = GlassCardColor),
                                border = BorderStroke(1.dp, GlassCardBorder),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    customers.forEach { customer ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { viewModel.setCustomer(customer) }
                                                .padding(vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(customer.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Ivory)
                                                Text(customer.customerType.displayName, fontSize = 10.sp, color = Ivory.copy(alpha = 0.5f))
                                            }
                                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Ivory.copy(alpha = 0.3f))
                                        }
                                        Divider(color = Ivory.copy(alpha = 0.1f))
                                    }
                                }
                            }
                        } else {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Gold.copy(alpha = 0.15f)),
                                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(16.dp),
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
                                        Text(selectedCustomer!!.fullName, fontWeight = FontWeight.Black, fontSize = 14.sp, color = Gold)
                                        Text(selectedCustomer!!.companyName ?: selectedCustomer!!.address, fontSize = 11.sp, color = Ivory.copy(alpha = 0.8f))
                                    }
                                    IconButton(onClick = { viewModel.setCustomer(null) }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color(0xFFE74C3C))
                                    }
                                }
                            }
                        }
                    }

                    // 2. Product Variant / Cart Adders
                    item {
                        Text("2. Add Ceylon Spices to Cart", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Gold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GlassCardColor),
                            border = BorderStroke(1.dp, GlassCardBorder),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                products.forEach { product ->
                                    Text(product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Gold, modifier = Modifier.padding(top = 8.dp))
                                    product.variants.forEach { variant ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(variant.weightDisplay, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Ivory)
                                                Text(currencyFormat.format(variant.retailPrice), fontSize = 11.sp, color = Ivory.copy(alpha = 0.5f))
                                            }
                                            Button(
                                                onClick = {
                                                    viewModel.addToCart(product, variant, 1)
                                                    Toast.makeText(context, "Added 1x ${product.name} (${variant.weightDisplay})", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Gold),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text("Add +1", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ExtraDarkGreen)
                                            }
                                        }
                                    }
                                    Divider(color = Ivory.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))
                                }
                            }
                        }
                    }

                    // 3. Cart Summary
                    if (cartItems.isNotEmpty()) {
                        item {
                            Text("3. Wholesale Shopping Cart", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Gold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = GlassCardColor),
                                border = BorderStroke(1.dp, GlassCardBorder),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    cartItems.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.productName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Ivory)
                                                Text("${item.variantWeight} | Unit: ${currencyFormat.format(item.unitPrice)}", fontSize = 10.sp, color = Ivory.copy(alpha = 0.5f))
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = { viewModel.updateCartItemQuantity(item.productId, item.variantId, item.quantity - 1) }) {
                                                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFFE74C3C))
                                                }
                                                Text(item.quantity.toString(), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Ivory, modifier = Modifier.padding(horizontal = 6.dp))
                                                IconButton(onClick = { viewModel.updateCartItemQuantity(item.productId, item.variantId, item.quantity + 1) }) {
                                                    Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(20.dp), tint = Color(0xFF27AE60))
                                                }
                                            }
                                            Text(currencyFormat.format(item.totalPrice), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Ivory, modifier = Modifier.padding(start = 12.dp))
                                        }
                                        Divider(color = Ivory.copy(alpha = 0.1f))
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Wholesale Subtotal", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Ivory)
                                        Text(currencyFormat.format(cartSubtotal), fontWeight = FontWeight.Black, fontSize = 14.sp, color = Gold)
                                    }
                                }
                            }
                        }
                    }

                    // 4. Payment Methods Selector
                    item {
                        Text("4. Set Payment Terms", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Gold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PaymentMethod.values().forEach { method ->
                                val isSelected = paymentMethod == method
                                Surface(
                                    onClick = { viewModel.setPaymentMethod(method) },
                                    color = if (isSelected) Gold else GlassCardColor,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isSelected) Gold else GlassCardBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = method.displayName,
                                            color = if (isSelected) ExtraDarkGreen else Ivory,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Notes
                    item {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { viewModel.setNotes(it) },
                            label = { Text("Special Dispatch/Shipping Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Gold,
                                unfocusedBorderColor = GlassCardBorder,
                                focusedTextColor = Ivory,
                                unfocusedTextColor = Ivory,
                                focusedLabelColor = Gold,
                                unfocusedLabelColor = Ivory.copy(alpha = 0.6f),
                                focusedContainerColor = GlassCardColor,
                                unfocusedContainerColor = GlassCardColor
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // CHECKOUT ACTION BAR
                Button(
                    onClick = {
                        if (selectedCustomer == null) {
                            Toast.makeText(context, "Please pick a buyer", Toast.LENGTH_SHORT).show()
                        } else if (cartItems.isEmpty()) {
                            Toast.makeText(context, "Your cart is empty", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.checkout(
                                createdBy = "Mirai Admin",
                                onSuccess = {
                                    Toast.makeText(context, "Order created successfully!", Toast.LENGTH_SHORT).show()
                                    isCreatingOrder = false
                                }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = ExtraDarkGreen),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Place Wholesale Order (${currencyFormat.format(cartSubtotal)})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        } else {
            // GENERAL LEDGER VIEW
            if (orders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🌱", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No orders found in ledger.",
                            color = Ivory.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(orders) { order ->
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
                                    Column {
                                        Text(order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Gold)
                                        Text(order.customerName, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Ivory)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0x2627AE60), shape = RoundedCornerShape(6.dp))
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

                                Divider(color = Ivory.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                                // Cart Preview Items
                                order.items.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${item.quantity}x ${item.productName} (${item.variantWeight})", fontSize = 11.sp, color = Ivory.copy(alpha = 0.6f))
                                        Text(currencyFormat.format(item.totalPrice), fontSize = 11.sp, color = Ivory.copy(alpha = 0.6f))
                                    }
                                }

                                Divider(color = Ivory.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Date: ${dateFormat.format(order.createdAt)}", fontSize = 10.sp, color = Ivory.copy(alpha = 0.5f))
                                        Text("Payment: ${order.paymentMethod.displayName}", fontSize = 10.sp, color = Ivory.copy(alpha = 0.5f))
                                    }
                                    Text(
                                        text = currencyFormat.format(order.grandTotal),
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 15.sp,
                                        color = Gold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

