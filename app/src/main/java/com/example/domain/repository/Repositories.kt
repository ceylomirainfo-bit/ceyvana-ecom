package com.example.domain.repository

import com.example.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getAllProducts(): Flow<List<Product>>
    fun getProductById(id: String): Flow<Product?>
    fun getProductsByCategory(category: SpiceCategory): Flow<List<Product>>
    fun searchProducts(query: String): Flow<List<Product>>
    fun getLowStockProducts(): Flow<List<Product>>
    fun getLowStockCount(): Flow<Int>
    suspend fun saveProduct(product: Product)
    suspend fun deleteProduct(id: String)
    suspend fun toggleFavorite(id: String)
    suspend fun updateStock(id: String, quantity: Int)
}

interface OrderRepository {
    fun getAllOrders(): Flow<List<Order>>
    fun getOrderById(id: String): Flow<Order?>
    fun getRecentOrders(limit: Int): Flow<List<Order>>
    fun getTodayRevenue(): Flow<Double>
    fun getTodayOrderCount(): Flow<Int>
    suspend fun createOrder(order: Order)
    suspend fun updateOrderStatus(id: String, status: OrderStatus)
    suspend fun deleteOrder(id: String)
}

interface CustomerRepository {
    fun getAllCustomers(): Flow<List<Customer>>
    fun getCustomerById(id: String): Flow<Customer?>
    fun getTotalCustomerCount(): Flow<Int>
    suspend fun saveCustomer(customer: Customer)
    suspend fun deleteCustomer(id: String)
}

interface InvoiceRepository {
    fun getAllInvoices(): Flow<List<Invoice>>
    fun getInvoiceById(id: String): Flow<Invoice?>
    suspend fun saveInvoice(invoice: Invoice)
    suspend fun deleteInvoice(id: String)
}

interface AuthRepository {
    val currentUser: Flow<User?>
    val isLoggedIn: Flow<Boolean>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun logout()
    suspend fun register(email: String, password: String, name: String): Result<User>
}
