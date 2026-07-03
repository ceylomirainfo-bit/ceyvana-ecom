package com.example.data.repository

import com.example.data.local.*
import com.example.domain.model.*
import com.example.domain.repository.*
import kotlinx.coroutines.flow.*
import java.util.Date
import java.util.UUID

class ProductRepositoryImpl(
    private val productDao: ProductDao
) : ProductRepository {
    override fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()

    override fun getProductById(id: String): Flow<Product?> = productDao.getProductById(id)

    override fun getProductsByCategory(category: SpiceCategory): Flow<List<Product>> =
        productDao.getProductsByCategory(category)

    override fun searchProducts(query: String): Flow<List<Product>> =
        productDao.searchProducts(query)

    override fun getLowStockProducts(): Flow<List<Product>> =
        productDao.getLowStockProducts()

    override fun getLowStockCount(): Flow<Int> =
        productDao.getLowStockCount()

    override suspend fun saveProduct(product: Product) {
        productDao.insertProduct(product)
    }

    override suspend fun deleteProduct(id: String) {
        productDao.deleteProduct(id)
    }

    override suspend fun toggleFavorite(id: String) {
        productDao.toggleFavorite(id)
    }

    override suspend fun updateStock(id: String, quantity: Int) {
        productDao.getProductById(id).firstOrNull()?.let { product ->
            productDao.insertProduct(product.copy(currentStock = quantity, updatedAt = Date()))
        }
    }
}

class OrderRepositoryImpl(
    private val orderDao: OrderDao
) : OrderRepository {
    override fun getAllOrders(): Flow<List<Order>> = orderDao.getAllOrders()

    override fun getOrderById(id: String): Flow<Order?> = orderDao.getOrderById(id)

    override fun getRecentOrders(limit: Int): Flow<List<Order>> = orderDao.getRecentOrders(limit)

    override fun getTodayRevenue(): Flow<Double> = orderDao.getTodayRevenue()

    override fun getTodayOrderCount(): Flow<Int> = orderDao.getTodayOrderCount()

    override suspend fun createOrder(order: Order) {
        orderDao.insertOrder(order)
    }

    override suspend fun updateOrderStatus(id: String, status: OrderStatus) {
        orderDao.updateOrderStatus(id, status)
    }

    override suspend fun deleteOrder(id: String) {
        orderDao.deleteOrder(id)
    }
}

class CustomerRepositoryImpl(
    private val customerDao: CustomerDao
) : CustomerRepository {
    override fun getAllCustomers(): Flow<List<Customer>> = customerDao.getAllCustomers()

    override fun getCustomerById(id: String): Flow<Customer?> = customerDao.getCustomerById(id)

    override fun getTotalCustomerCount(): Flow<Int> = customerDao.getTotalCustomerCount()

    override suspend fun saveCustomer(customer: Customer) {
        customerDao.insertCustomer(customer)
    }

    override suspend fun deleteCustomer(id: String) {
        customerDao.deleteCustomer(id)
    }
}

class InvoiceRepositoryImpl(
    private val invoiceDao: InvoiceDao
) : InvoiceRepository {
    override fun getAllInvoices(): Flow<List<Invoice>> = invoiceDao.getAllInvoices()

    override fun getInvoiceById(id: String): Flow<Invoice?> = invoiceDao.getInvoiceById(id)

    override suspend fun saveInvoice(invoice: Invoice) {
        invoiceDao.insertInvoice(invoice)
    }

    override suspend fun deleteInvoice(id: String) {
        invoiceDao.deleteInvoice(id)
    }
}

class AuthRepositoryImpl(
    private val userDao: UserDao
) : AuthRepository {
    override val currentUser: Flow<User?> = userDao.getCurrentUser()

    override val isLoggedIn: Flow<Boolean> = currentUser.map { it != null }

    override suspend fun login(email: String, password: String): Result<User> {
        val name = email.substringBefore("@").replaceFirstChar { it.uppercase() }
        val user = User(
            uid = UUID.randomUUID().toString(),
            email = email,
            displayName = name,
            role = UserRole.ADMIN,
            permissions = Permission.values().toList(),
            isActive = true
        )
        userDao.insertUser(user)
        return Result.success(user)
    }

    override suspend fun logout() {
        userDao.clearUsers()
    }

    override suspend fun register(email: String, password: String, name: String): Result<User> {
        val user = User(
            uid = UUID.randomUUID().toString(),
            email = email,
            displayName = name,
            role = UserRole.ADMIN,
            permissions = Permission.values().toList(),
            isActive = true
        )
        userDao.insertUser(user)
        return Result.success(user)
    }
}
