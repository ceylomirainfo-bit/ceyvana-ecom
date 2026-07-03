package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.CeyvanaDatabase
import com.example.data.pdf.InvoicePdfGenerator
import com.example.data.repository.*
import com.example.domain.repository.*

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.firstOrNull
import com.example.domain.model.*

object ServiceLocator {
    private var database: CeyvanaDatabase? = null
    private var productRepository: ProductRepository? = null
    private var orderRepository: OrderRepository? = null
    private var customerRepository: CustomerRepository? = null
    private var invoiceRepository: InvoiceRepository? = null
    private var authRepository: AuthRepository? = null
    private var pdfGenerator: InvoicePdfGenerator? = null

    fun initialize(context: Context) {
        if (database == null) {
            database = Room.databaseBuilder(
                context.applicationContext,
                CeyvanaDatabase::class.java,
                "ceyvana_database"
            ).fallbackToDestructiveMigration().build()

            pdfGenerator = InvoicePdfGenerator(context.applicationContext)
            
            val db = database!!
            productRepository = ProductRepositoryImpl(db.productDao())
            orderRepository = OrderRepositoryImpl(db.orderDao())
            customerRepository = CustomerRepositoryImpl(db.customerDao())
            invoiceRepository = InvoiceRepositoryImpl(db.invoiceDao())
            authRepository = AuthRepositoryImpl(db.userDao())

            seedIfEmpty(db)
        }
    }

    private fun seedIfEmpty(db: CeyvanaDatabase) {
        CoroutineScope(Dispatchers.IO).launch {
            val productDao = db.productDao()
            val customerDao = db.customerDao()
            val userDao = db.userDao()

            val existingProducts = productDao.getAllProducts().firstOrNull() ?: emptyList()
            if (existingProducts.isEmpty()) {
                val p1 = Product(
                    id = "prod_1",
                    name = "Ceylon Alba Cinnamon (Premium)",
                    category = SpiceCategory.CINNAMON,
                    shortDescription = "The highest grade of Ceylon Cinnamon, sweet and golden.",
                    longDescription = "Harvested from the southern coast of Sri Lanka, Ceyvana Alba Cinnamon represents the absolute pinnacle of quality. Exceptionally thin quills, delicate sweet taste, and high volatile oil content.",
                    ingredients = listOf("100% Pure Ceylon Alba Cinnamon"),
                    healthBenefits = listOf("Low in Coumarin", "Rich in Antioxidants", "Supports Blood Sugar Balance"),
                    storageInstructions = "Store in a cool, dry place away from direct sunlight.",
                    shelfLife = "24 Months",
                    cookingUses = listOf("Baking", "Tea Infusions", "Premium Desserts"),
                    certifications = listOf(Certification.USDA_ORGANIC, Certification.EU_ORGANIC, Certification.SLSI),
                    isOrganic = true,
                    sku = "CEY-CIN-ALB-01",
                    variants = listOf(
                        ProductVariant("var_1", 100, "100g Glass Jar", 1200.0, 1000.0, 0, 1, 80),
                        ProductVariant("var_2", 250, "250g Craft Bag", 2800.0, 2400.0, 5, 1, 40)
                    ),
                    supplier = "Ceylomira Southern Estates",
                    warehouse = "Colombo HQ Warehouse",
                    currentStock = 120,
                    minStock = 10
                )
                productDao.insertProduct(p1)

                val p2 = Product(
                    id = "prod_2",
                    name = "Ratnapura Black Pepper (Bold)",
                    category = SpiceCategory.BLACK_PEPPER,
                    shortDescription = "High-piperine sun-dried black pepper with an intense kick.",
                    longDescription = "Organically cultivated in the wet-zone rainforest region of Ratnapura, Sri Lanka. Hand-picked, carefully washed, and sun-dried on hygienic mesh beds to preserve maximum piperine.",
                    ingredients = listOf("100% Pure Ceylon Black Pepper"),
                    healthBenefits = listOf("Aids Digestion", "Enhances Nutrient Absorption", "Anti-inflammatory"),
                    storageInstructions = "Store in an airtight container.",
                    shelfLife = "24 Months",
                    cookingUses = listOf("Meat Seasoning", "Soups", "Marinades"),
                    certifications = listOf(Certification.USDA_ORGANIC, Certification.ISO_22000),
                    isOrganic = true,
                    sku = "CEY-PEP-RAT-02",
                    variants = listOf(
                        ProductVariant("var_3", 100, "100g Grinder Bottle", 650.0, 550.0, 0, 1, 150),
                        ProductVariant("var_4", 500, "500g Bulk Pouch", 3000.0, 2600.0, 10, 1, 15)
                    ),
                    supplier = "Sabaragamuwa Spice Co-op",
                    warehouse = "Colombo HQ Warehouse",
                    currentStock = 165,
                    minStock = 20
                )
                productDao.insertProduct(p2)

                val p3 = Product(
                    id = "prod_3",
                    name = "Kandy Green Cardamom (Jumbo Lg)",
                    category = SpiceCategory.CARDAMOM,
                    shortDescription = "Plump, premium jumbo green cardamom pods.",
                    longDescription = "Grown in the high altitudes of the Kandyan hill country. Handpicked when perfectly mature. Highly fragrant, lime-green pods packed with sweet, spicy black seeds.",
                    ingredients = listOf("100% Pure Ceylon Green Cardamom"),
                    healthBenefits = listOf("Freshens Breath", "Combats Bloating", "Supports Lung Health"),
                    storageInstructions = "Keep in a dark, airtight container to retain essential oils.",
                    shelfLife = "18 Months",
                    cookingUses = listOf("Chai Tea", "Biryani", "Cardamom Puddings"),
                    certifications = listOf(Certification.FAIR_TRADE, Certification.HACCP),
                    sku = "CEY-CAR-KAN-03",
                    variants = listOf(
                        ProductVariant("var_5", 50, "50g Pack", 1500.0, 1300.0, 0, 1, 4),
                        ProductVariant("var_6", 100, "100g Premium Pack", 2800.0, 2500.0, 0, 1, 3)
                    ),
                    supplier = "Central Hill Plantations",
                    warehouse = "Colombo HQ Warehouse",
                    currentStock = 7,
                    minStock = 10,
                    status = StockStatus.LOW_STOCK
                )
                productDao.insertProduct(p3)

                val p4 = Product(
                    id = "prod_4",
                    name = "Matale Cloves (Handpicked)",
                    category = SpiceCategory.CLOVES,
                    shortDescription = "Rich in eugenol oil, deep red-brown handpicked cloves.",
                    longDescription = "Sun-dried clove buds with a bright brown crown and high concentration of eugenol oil. Directly sourced from smallholder growers in Matale.",
                    ingredients = listOf("100% Pure Ceylon Cloves"),
                    healthBenefits = listOf("Natural Oral Care", "Regulates Blood Sugar", "Antiseptic Properties"),
                    storageInstructions = "Store in dry place.",
                    shelfLife = "24 Months",
                    cookingUses = listOf("Curries", "Baking Spices", "Pickles"),
                    certifications = listOf(Certification.GMP, Certification.HACCP),
                    sku = "CEY-CLV-MAT-04",
                    variants = listOf(
                        ProductVariant("var_7", 100, "100g Bag", 950.0, 850.0, 0, 1, 90)
                    ),
                    supplier = "Matale Farmers Association",
                    warehouse = "Colombo HQ Warehouse",
                    currentStock = 90,
                    minStock = 15
                )
                productDao.insertProduct(p4)
            }

            val existingCustomers = customerDao.getAllCustomers().firstOrNull() ?: emptyList()
            if (existingCustomers.isEmpty()) {
                val c1 = Customer(
                    id = "cust_1",
                    fullName = "Ceylon Spices UK Ltd",
                    companyName = "Ceylon Spices Importers Ltd",
                    phoneNumber = "+44 7911 123456",
                    whatsappNumber = "+44 7911 123456",
                    email = "orders@ceylonspices.co.uk",
                    address = "12 Spice Lane, Greenwich",
                    city = "London",
                    country = "United Kingdom",
                    customerType = CustomerType.EXPORT,
                    outstandingBalance = 450000.0,
                    creditLimit = 1000000.0,
                    totalPurchases = 3500000.0
                )
                customerDao.insertCustomer(c1)

                val c2 = Customer(
                    id = "cust_2",
                    fullName = "Anura Ranasinghe",
                    companyName = "Ranasinghe Retailers",
                    phoneNumber = "+94 77 123 4567",
                    whatsappNumber = "+94 77 123 4567",
                    email = "anura@ranasingheretail.lk",
                    address = "214 Galle Road",
                    city = "Colombo 03",
                    country = "Sri Lanka",
                    customerType = CustomerType.RETAIL,
                    outstandingBalance = 0.0,
                    creditLimit = 50000.0,
                    totalPurchases = 120000.0
                )
                customerDao.insertCustomer(c2)

                val c3 = Customer(
                    id = "cust_3",
                    fullName = "Lanka Wholesale Distributors",
                    companyName = "Lanka Whole Foods (Pvt) Ltd",
                    phoneNumber = "+94 11 255 1234",
                    whatsappNumber = "+94 71 888 9999",
                    email = "info@lankawholefoods.lk",
                    address = "45 Old Moor Street",
                    city = "Colombo 11",
                    country = "Sri Lanka",
                    customerType = CustomerType.WHOLESALE,
                    outstandingBalance = 150000.0,
                    creditLimit = 500000.0,
                    totalPurchases = 1850000.0
                )
                customerDao.insertCustomer(c3)
            }

            val existingUsers = userDao.getCurrentUser().firstOrNull()
            if (existingUsers == null) {
                val admin = User(
                    uid = "admin_uid",
                    email = "ceylomirainfo@gmail.com",
                    displayName = "Mirai Admin",
                    role = UserRole.ADMIN,
                    permissions = Permission.values().toList(),
                    isActive = true
                )
                userDao.insertUser(admin)
            }
        }
    }

    fun provideProductRepository(): ProductRepository =
        productRepository ?: throw IllegalStateException("ServiceLocator not initialized")

    fun provideOrderRepository(): OrderRepository =
        orderRepository ?: throw IllegalStateException("ServiceLocator not initialized")

    fun provideCustomerRepository(): CustomerRepository =
        customerRepository ?: throw IllegalStateException("ServiceLocator not initialized")

    fun provideInvoiceRepository(): InvoiceRepository =
        invoiceRepository ?: throw IllegalStateException("ServiceLocator not initialized")

    fun provideAuthRepository(): AuthRepository =
        authRepository ?: throw IllegalStateException("ServiceLocator not initialized")

    fun providePdfGenerator(): InvoicePdfGenerator =
        pdfGenerator ?: throw IllegalStateException("ServiceLocator not initialized")
}
