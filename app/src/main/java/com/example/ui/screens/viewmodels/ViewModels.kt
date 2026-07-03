package com.example.ui.screens.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.*
import com.example.domain.repository.*
import com.example.data.pdf.InvoicePdfGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.util.Date
import java.util.UUID

// Helper custom delegate for Compose views
@androidx.compose.runtime.Composable
inline fun <reified VM : ViewModel> ceyvanaViewModel(
    crossinline creator: () -> VM
): VM {
    return androidx.lifecycle.viewmodel.compose.viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return creator() as T
            }
        }
    )
}

// ----------------------------------------------------------------------------
// 1. SPLASH VIEWMODEL
// ----------------------------------------------------------------------------
class SplashViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    val isLoggedIn: StateFlow<Boolean> = authRepository.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
}

// ----------------------------------------------------------------------------
// 2. LOGIN VIEWMODEL
// ----------------------------------------------------------------------------
class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _loginState = MutableStateFlow<Result<User>?>(null)
    val loginState: StateFlow<Result<User>?> = _loginState.asStateFlow()

    fun onEmailChanged(value: String) { _email.value = value }
    fun onPasswordChanged(value: String) { _password.value = value }

    fun login() {
        if (_email.value.isBlank() || _password.value.isBlank()) return
        viewModelScope.launch {
            val result = authRepository.login(_email.value, _password.value)
            _loginState.value = result
        }
    }

    fun resetState() {
        _loginState.value = null
    }
}

// ----------------------------------------------------------------------------
// 3. HOME VIEWMODEL
// ----------------------------------------------------------------------------
class HomeViewModel(
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val customerRepository: CustomerRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val products = productRepository.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentOrders = orderRepository.getRecentOrders(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockProducts = productRepository.getLowStockProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockCount = productRepository.getLowStockCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalCustomers = customerRepository.getTotalCustomerCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todayRevenue = orderRepository.getTodayRevenue()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val todayOrderCount = orderRepository.getTodayOrderCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}

// ----------------------------------------------------------------------------
// 4. PRODUCT VIEWMODEL
// ----------------------------------------------------------------------------
class ProductViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    val products = productRepository.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockProducts = productRepository.getLowStockProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<SpiceCategory?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    val filteredProducts = combine(products, _searchQuery, _selectedCategory) { list, query, cat ->
        var res = list
        if (cat != null) {
            res = res.filter { it.category == cat }
        }
        if (query.isNotBlank()) {
            res = res.filter { it.name.contains(query, ignoreCase = true) || it.sku.contains(query, ignoreCase = true) }
        }
        res
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: SpiceCategory?) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            productRepository.toggleFavorite(productId)
        }
    }

    fun saveProduct(product: Product) {
        viewModelScope.launch {
            productRepository.saveProduct(product)
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            productRepository.deleteProduct(productId)
        }
    }
}

// ----------------------------------------------------------------------------
// 5. ORDER VIEWMODEL
// ----------------------------------------------------------------------------
class OrderViewModel(
    private val orderRepository: OrderRepository,
    private val customerRepository: CustomerRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    val orders = orderRepository.getAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers = customerRepository.getAllCustomers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products = productRepository.getAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart and order building state
    private val _selectedCustomer = MutableStateFlow<Customer?>(null)
    val selectedCustomer = _selectedCustomer.asStateFlow()

    private val _cartItems = MutableStateFlow<List<OrderItem>>(emptyList())
    val cartItems = _cartItems.asStateFlow()

    private val _paymentMethod = MutableStateFlow(PaymentMethod.CASH)
    val paymentMethod = _paymentMethod.asStateFlow()

    private val _notes = MutableStateFlow("")
    val notes = _notes.asStateFlow()

    val cartSubtotal = _cartItems.map { items ->
        items.sumOf { it.totalPrice }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartGrandTotal = cartSubtotal.map { sub ->
        sub // adding tax/shipping can go here
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun setCustomer(customer: Customer?) {
        _selectedCustomer.value = customer
    }

    fun addToCart(product: Product, variant: ProductVariant, quantity: Int) {
        val existing = _cartItems.value.find { it.productId == product.id && it.variantId == variant.id }
        if (existing != null) {
            val newQty = existing.quantity + quantity
            updateCartItemQuantity(product.id, variant.id, newQty)
        } else {
            val price = if (variant.discountPercent > 0) variant.discountedPrice else variant.retailPrice
            val item = OrderItem(
                productId = product.id,
                productName = product.name,
                variantId = variant.id,
                variantWeight = variant.weightDisplay,
                unitPrice = price,
                quantity = quantity,
                totalPrice = price * quantity,
                imageUrl = product.imageUrls.firstOrNull()
            )
            _cartItems.value = _cartItems.value + item
        }
    }

    fun updateCartItemQuantity(productId: String, variantId: String, qty: Int) {
        if (qty <= 0) {
            _cartItems.value = _cartItems.value.filterNot { it.productId == productId && it.variantId == variantId }
        } else {
            _cartItems.value = _cartItems.value.map {
                if (it.productId == productId && it.variantId == variantId) {
                    it.copy(quantity = qty, totalPrice = it.unitPrice * qty)
                } else {
                    it
                }
            }
        }
    }

    fun setPaymentMethod(method: PaymentMethod) {
        _paymentMethod.value = method
    }

    fun setNotes(notes: String) {
        _notes.value = notes
    }

    fun checkout(createdBy: String, onSuccess: () -> Unit) {
        val cust = _selectedCustomer.value ?: return
        val items = _cartItems.value
        if (items.isEmpty()) return

        viewModelScope.launch {
            val orderNum = "CEY-ORD-${(100000..999999).random()}"
            val sub = cartSubtotal.value
            val grand = cartGrandTotal.value
            val order = Order(
                orderNumber = orderNum,
                customerId = cust.id,
                customerName = cust.fullName,
                items = items,
                subtotal = sub,
                grandTotal = grand,
                paymentMethod = _paymentMethod.value,
                notes = _notes.value.ifBlank { null },
                createdBy = createdBy,
                paymentStatus = PaymentStatus.PENDING,
                orderStatus = OrderStatus.PENDING
            )
            orderRepository.createOrder(order)
            
            // Deduct stock levels and update
            items.forEach { item ->
                productRepository.updateStock(item.productId, item.quantity) // decrements or sets stock
            }

            // Clear state
            _selectedCustomer.value = null
            _cartItems.value = emptyList()
            _notes.value = ""
            onSuccess()
        }
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        viewModelScope.launch {
            orderRepository.updateOrderStatus(orderId, status)
        }
    }

    fun saveCustomer(customer: Customer) {
        viewModelScope.launch {
            customerRepository.saveCustomer(customer)
        }
    }
}

// ----------------------------------------------------------------------------
// 6. INVOICE VIEWMODEL
// ----------------------------------------------------------------------------
class InvoiceViewModel(
    private val invoiceRepository: InvoiceRepository,
    private val pdfGenerator: InvoicePdfGenerator
) : ViewModel() {

    val invoices = invoiceRepository.getAllInvoices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _generatedInvoiceFile = MutableStateFlow<File?>(null)
    val generatedInvoiceFile = _generatedInvoiceFile.asStateFlow()

    fun createAndGeneratePdf(order: Order, customer: Customer, companyInfo: CompanyInfo, authorizedBy: String) {
        viewModelScope.launch {
            val invNum = "CEY-INV-${(100000..999999).random()}"
            val invItems = order.items.map { item ->
                InvoiceItem(
                    productName = item.productName,
                    description = "Ceylon Premium Grade Spice",
                    weight = item.variantWeight,
                    quantity = item.quantity,
                    unitPrice = item.unitPrice,
                    totalPrice = item.totalPrice
                )
            }
            val invoice = Invoice(
                invoiceNumber = invNum,
                orderId = order.id,
                customerId = customer.id,
                customerName = customer.fullName,
                customerAddress = customer.address + ", " + customer.city,
                customerPhone = customer.phoneNumber,
                customerEmail = customer.email,
                items = invItems,
                subtotal = order.subtotal,
                discountAmount = order.discountAmount,
                taxAmount = order.taxAmount,
                shippingCost = order.shippingCost,
                grandTotal = order.grandTotal,
                amountInWords = convertAmountToWords(order.grandTotal),
                termsAndConditions = "Payment is due upon receipt. Goods once sold are not returnable.",
                authorizedBy = authorizedBy
            )
            invoiceRepository.saveInvoice(invoice)
            val file = pdfGenerator.generatePremiumInvoice(invoice, companyInfo)
            _generatedInvoiceFile.value = file
        }
    }

    private fun convertAmountToWords(amount: Double): String {
        val parts = amount.toString().split(".")
        val rupees = parts[0].toLong()
        val cents = if (parts.size > 1) parts[1].take(2).padEnd(2, '0').toInt() else 0
        
        val rupeesStr = if (rupees == 0L) "Zero" else numberToWords(rupees)
        val centsStr = if (cents == 0) "" else " and " + numberToWords(cents.toLong()) + " Cents"
        return "Sri Lankan Rupees $rupeesStr$centsStr Only"
    }

    private fun numberToWords(n: Long): String {
        val units = arrayOf("", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen")
        val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
        
        if (n < 20) return units[n.toInt()]
        if (n < 100) return tens[(n / 10).toInt()] + (if (n % 10 != 0L) " " + units[(n % 10).toInt()] else "")
        if (n < 1000) return units[(n / 100).toInt()] + " Hundred" + (if (n % 100 != 0L) " and " + numberToWords(n % 100) else "")
        if (n < 100000) return numberToWords(n / 1000) + " Thousand" + (if (n % 1000 != 0L) " " + numberToWords(n % 1000) else "")
        return n.toString()
    }
}
