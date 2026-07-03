package com.example.data.local

import androidx.room.*
import com.example.domain.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Database(
    entities = [Product::class, Customer::class, Order::class, Invoice::class, User::class, InventoryLog::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CeyvanaDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun orderDao(): OrderDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun userDao(): UserDao
    abstract fun inventoryLogDao(): InventoryLogDao
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE syncStatus != 'PENDING_DELETE' ORDER BY createdAt DESC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun getProductById(id: String): Flow<Product?>

    @Query("SELECT * FROM products WHERE category = :category AND syncStatus != 'PENDING_DELETE'")
    fun getProductsByCategory(category: SpiceCategory): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE (name LIKE '%' || :query || '%' OR shortDescription LIKE '%' || :query || '%') AND syncStatus != 'PENDING_DELETE'")
    fun searchProducts(query: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE currentStock <= minStock AND syncStatus != 'PENDING_DELETE'")
    fun getLowStockProducts(): Flow<List<Product>>

    @Query("SELECT COUNT(*) FROM products WHERE currentStock <= minStock AND syncStatus != 'PENDING_DELETE'")
    fun getLowStockCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Query("UPDATE products SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: String)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE syncStatus != 'PENDING_DELETE' ORDER BY fullName ASC")
    fun getAllCustomers(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun getCustomerById(id: String): Flow<Customer?>

    @Query("SELECT COUNT(*) FROM customers WHERE syncStatus != 'PENDING_DELETE'")
    fun getTotalCustomerCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer)

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteCustomer(id: String)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :id")
    fun getOrderById(id: String): Flow<Order?>

    @Query("SELECT * FROM orders ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentOrders(limit: Int): Flow<List<Order>>

    @Query("SELECT COALESCE(SUM(grandTotal), 0) FROM orders")
    fun getTodayRevenue(): Flow<Double>

    @Query("SELECT COUNT(*) FROM orders")
    fun getTodayOrderCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Query("UPDATE orders SET orderStatus = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateOrderStatus(id: String, status: OrderStatus, updatedAt: Date = Date())

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteOrder(id: String)
}

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY createdAt DESC")
    fun getAllInvoices(): Flow<List<Invoice>>

    @Query("SELECT * FROM invoices WHERE id = :id")
    fun getInvoiceById(id: String): Flow<Invoice?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice)

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteInvoice(id: String)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: String): User?

    @Query("SELECT * FROM users LIMIT 1")
    fun getCurrentUser(): Flow<User?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("DELETE FROM users")
    suspend fun clearUsers()
}

@Dao
interface InventoryLogDao {
    @Query("SELECT * FROM inventory_logs ORDER BY performedAt DESC")
    fun getAllLogs(): Flow<List<InventoryLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: InventoryLog)
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    @TypeConverter
    fun fromStringList(value: String?): List<String> {
        if (value == null) return emptyList()
        return Gson().fromJson(value, object : TypeToken<List<String>>() {}.type)
    }

    @TypeConverter
    fun toStringList(list: List<String>?): String = Gson().toJson(list)

    @TypeConverter
    fun fromProductVariantList(value: String?): List<ProductVariant> {
        if (value == null) return emptyList()
        return Gson().fromJson(value, object : TypeToken<List<ProductVariant>>() {}.type)
    }

    @TypeConverter
    fun toProductVariantList(list: List<ProductVariant>?): String = Gson().toJson(list)

    @TypeConverter
    fun fromOrderItemList(value: String?): List<OrderItem> {
        if (value == null) return emptyList()
        return Gson().fromJson(value, object : TypeToken<List<OrderItem>>() {}.type)
    }

    @TypeConverter
    fun toOrderItemList(list: List<OrderItem>?): String = Gson().toJson(list)

    @TypeConverter
    fun fromInvoiceItemList(value: String?): List<InvoiceItem> {
        if (value == null) return emptyList()
        return Gson().fromJson(value, object : TypeToken<List<InvoiceItem>>() {}.type)
    }

    @TypeConverter
    fun toInvoiceItemList(list: List<InvoiceItem>?): String = Gson().toJson(list)

    @TypeConverter
    fun fromCertificationList(value: String?): List<Certification> {
        if (value == null) return emptyList()
        return Gson().fromJson(value, object : TypeToken<List<Certification>>() {}.type)
    }

    @TypeConverter
    fun toCertificationList(list: List<Certification>?): String = Gson().toJson(list)

    @TypeConverter
    fun fromPermissionList(value: String?): List<Permission> {
        if (value == null) return emptyList()
        return Gson().fromJson(value, object : TypeToken<List<Permission>>() {}.type)
    }

    @TypeConverter
    fun toPermissionList(list: List<Permission>?): String = Gson().toJson(list)

    @TypeConverter
    fun fromSpiceCategory(value: String?): SpiceCategory? = value?.let { SpiceCategory.valueOf(it) }

    @TypeConverter
    fun toSpiceString(category: SpiceCategory?): String? = category?.name

    @TypeConverter
    fun fromStockStatus(value: String?): StockStatus? = value?.let { StockStatus.valueOf(it) }

    @TypeConverter
    fun toStockStatusString(status: StockStatus?): String? = status?.name

    @TypeConverter
    fun fromSyncStatus(value: String?): SyncStatus? = value?.let { SyncStatus.valueOf(it) }

    @TypeConverter
    fun toSyncStatusString(status: SyncStatus?): String? = status?.name

    @TypeConverter
    fun fromPaymentMethod(value: String?): PaymentMethod? = value?.let { PaymentMethod.valueOf(it) }

    @TypeConverter
    fun toPaymentMethodString(method: PaymentMethod?): String? = method?.name

    @TypeConverter
    fun fromPaymentStatus(value: String?): PaymentStatus? = value?.let { PaymentStatus.valueOf(it) }

    @TypeConverter
    fun toPaymentStatusString(status: PaymentStatus?): String? = status?.name

    @TypeConverter
    fun fromOrderStatus(value: String?): OrderStatus? = value?.let { OrderStatus.valueOf(it) }

    @TypeConverter
    fun toOrderStatusString(status: OrderStatus?): String? = status?.name

    @TypeConverter
    fun fromCustomerType(value: String?): CustomerType? = value?.let { CustomerType.valueOf(it) }

    @TypeConverter
    fun toCustomerTypeString(type: CustomerType?): String? = type?.name

    @TypeConverter
    fun fromUserRole(value: String?): UserRole? = value?.let { UserRole.valueOf(it) }

    @TypeConverter
    fun toUserRoleString(role: UserRole?): String? = role?.name

    @TypeConverter
    fun fromStockMovementType(value: String?): StockMovementType? = value?.let { StockMovementType.valueOf(it) }

    @TypeConverter
    fun toStockMovementTypeString(type: StockMovementType?): String? = type?.name
}
