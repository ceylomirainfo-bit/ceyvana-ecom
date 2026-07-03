package com.example.ui.screens.invoices

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.domain.model.*
import com.example.ui.screens.viewmodels.InvoiceViewModel
import com.example.ui.screens.viewmodels.ceyvanaViewModel
import com.example.di.ServiceLocator
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.material3.ExperimentalMaterial3Api

import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceScreen(
    onNavigateBack: () -> Unit,
    viewModel: InvoiceViewModel = ceyvanaViewModel {
        InvoiceViewModel(
            invoiceRepository = ServiceLocator.provideInvoiceRepository(),
            pdfGenerator = ServiceLocator.providePdfGenerator()
        )
    }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val invoices by viewModel.invoices.collectAsState()
    val generatedInvoiceFile by viewModel.generatedInvoiceFile.collectAsState()

    var showOrderSelectDialog by remember { mutableStateOf(false) }
    var availableOrders by remember { mutableStateOf<List<Order>>(emptyList()) }
    var availableCustomers by remember { mutableStateOf<List<Customer>>(emptyList()) }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "LK"))
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    // Fetch orders and customers for invoice generation dialog
    LaunchedEffect(showOrderSelectDialog) {
        if (showOrderSelectDialog) {
            val orderRepo = ServiceLocator.provideOrderRepository()
            val custRepo = ServiceLocator.provideCustomerRepository()
            availableOrders = orderRepo.getAllOrders().firstOrNull() ?: emptyList()
            availableCustomers = custRepo.getAllCustomers().firstOrNull() ?: emptyList()
        }
    }

    LaunchedEffect(generatedInvoiceFile) {
        generatedInvoiceFile?.let { file ->
            Toast.makeText(context, "Invoice PDF Generated successfully!", Toast.LENGTH_SHORT).show()
            // Standard action to view PDF file using FileProvider
            try {
                val authority = "${context.packageName}.fileprovider"
                val uri = FileProvider.getUriForFile(context, authority, file)
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Open Invoice PDF"))
            } catch (e: Exception) {
                Toast.makeText(context, "Saved to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
            }
        }
    }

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
                    title = { Text("Export Invoices Portal", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = Gold) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Gold)
                        }
                    },
                    actions = {
                        Button(
                            onClick = { showOrderSelectDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = ExtraDarkGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate Invoice", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
        if (invoices.isEmpty()) {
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
                        text = "No invoices issued in this period.",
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
                items(invoices) { invoice ->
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
                                    Text(invoice.invoiceNumber, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Gold)
                                    Text(invoice.customerName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Ivory)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color(0x2627AE60), shape = RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "AUTHORIZED",
                                        color = Color(0xFF27AE60),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Divider(color = Ivory.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                            // Item descriptions
                            invoice.items.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${item.quantity}x ${item.productName} (${item.weight})", fontSize = 11.sp, color = Ivory.copy(alpha = 0.6f))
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
                                    Text("Issued: ${dateFormat.format(invoice.createdAt)}", fontSize = 10.sp, color = Ivory.copy(alpha = 0.5f))
                                    Text("Authorized by: ${invoice.authorizedBy}", fontSize = 10.sp, color = Ivory.copy(alpha = 0.5f))
                                }
                                Text(
                                    text = currencyFormat.format(invoice.grandTotal),
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 16.sp,
                                    color = Gold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Generate Invoice Dialog
        if (showOrderSelectDialog) {
            AlertDialog(
                onDismissRequest = { showOrderSelectDialog = false },
                title = { Text("Choose Wholesale Order to Invoice", fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (availableOrders.isEmpty()) {
                            Text("No pending active orders found to invoice.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(vertical = 16.dp))
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                items(availableOrders) { order ->
                                    val customer = availableCustomers.find { it.id == order.customerId } ?: Customer(
                                        fullName = order.customerName,
                                        address = "Colombo, Sri Lanka",
                                        city = "Colombo",
                                        phoneNumber = "+94"
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.createAndGeneratePdf(
                                                    order = order,
                                                    customer = customer,
                                                    companyInfo = CompanyInfo(),
                                                    authorizedBy = "Mirai Admin"
                                                )
                                                showOrderSelectDialog = false
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(order.orderNumber, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1B4332))
                                            Text(order.customerName, fontSize = 11.sp, color = Color.DarkGray)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("${order.items.size} items", fontSize = 10.sp, color = Color.Gray)
                                                Text(currencyFormat.format(order.grandTotal), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showOrderSelectDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }
    }
}
}
