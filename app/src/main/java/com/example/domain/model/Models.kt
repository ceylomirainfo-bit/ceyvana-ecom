package com.example.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
import java.util.UUID

@Entity(tableName = "products")
data class Product(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: SpiceCategory,
    val shortDescription: String,
    val longDescription: String,
    val ingredients: List<String>,
    val healthBenefits: List<String>,
    val origin: String = "Ceylon (Sri Lanka)",
    val storageInstructions: String,
    val shelfLife: String,
    val cookingUses: List<String>,
    val certifications: List<Certification>,
    val isOrganic: Boolean = false,
    val isExportQuality: Boolean = true,
    val imageUrls: List<String> = emptyList(),
    val variants: List<ProductVariant>,
    val sku: String,
    val barcode: String? = null,
    val qrCode: String? = null,
    val batchNumber: String? = null,
    val manufacturedDate: Date? = null,
    val expiryDate: Date? = null,
    val supplier: String,
    val warehouse: String,
    val currentStock: Int,
    val minStock: Int = 10,
    val maxStock: Int = 1000,
    val status: StockStatus = StockStatus.IN_STOCK,
    val isFavorite: Boolean = false,
    val viewCount: Int = 0,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

data class ProductVariant(
    val id: String = UUID.randomUUID().toString(),
    val weightGrams: Int,
    val weightDisplay: String,
    val retailPrice: Double,
    val wholesalePrice: Double,
    val discountPercent: Int = 0,
    val packageQuantity: Int = 1,
    val stockQuantity: Int,
    val isActive: Boolean = true
) {
    val discountedPrice: Double
        get() = retailPrice * (1 - discountPercent / 100.0)

    val isLowStock: Boolean
        get() = stockQuantity <= 5
}

enum class SpiceCategory(val displayName: String, val iconRes: String, val colorHex: String) {
    CINNAMON("Ceylon Cinnamon", "ic_cinnamon", "#8B4513"),
    BLACK_PEPPER("Black Pepper", "ic_pepper", "#2C2C2C"),
    CARDAMOM("Cardamom", "ic_cardamom", "#2E8B57"),
    CLOVES("Cloves", "ic_cloves", "#4A0E0E"),
    NUTMEG("Nutmeg", "ic_nutmeg", "#8B7355"),
    TURMERIC("Turmeric", "ic_turmeric", "#FF8C00"),
    GINGER("Ginger", "ic_ginger", "#DAA520"),
    VANILLA("Vanilla", "ic_vanilla", "#F5DEB3"),
    CURRY_POWDER("Curry Powder", "ic_curry", "#D2691E"),
    CHILI("Chili", "ic_chili", "#DC143C"),
    MIXED_SPICES("Mixed Spices", "ic_mixed", "#8B4513"),
    HERBS("Herbs", "ic_herbs", "#228B22"),
    ESSENTIAL_OILS("Essential Oils", "ic_oil", "#FFD700"),
    TEA("Ceylon Tea", "ic_tea", "#006400"),
    OTHER("Other", "ic_other", "#808080")
}

enum class StockStatus(val label: String, val color: String) {
    IN_STOCK("In Stock", "#27AE60"),
    LOW_STOCK("Low Stock", "#F39C12"),
    OUT_OF_STOCK("Out of Stock", "#E74C3C"),
    DISCONTINUED("Discontinued", "#95A5A6")
}

enum class Certification(val displayName: String, val logoUrl: String?) {
    USDA_ORGANIC("USDA Organic", null),
    EU_ORGANIC("EU Organic", null),
    FAIR_TRADE("Fair Trade Certified", null),
    ISO_22000("ISO 22000", null),
    HACCP("HACCP Certified", null),
    GMP("GMP Certified", null),
    SLSI("SLSI Certified", null),
    JAS_ORGANIC("JAS Organic", null)
}

enum class SyncStatus {
    SYNCED, PENDING_CREATE, PENDING_UPDATE, PENDING_DELETE, CONFLICT
}

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val fullName: String,
    val companyName: String? = null,
    val phoneNumber: String,
    val whatsappNumber: String? = null,
    val email: String? = null,
    val address: String,
    val city: String,
    val country: String = "Sri Lanka",
    val postalCode: String? = null,
    val customerType: CustomerType = CustomerType.RETAIL,
    val outstandingBalance: Double = 0.0,
    val creditLimit: Double = 0.0,
    val notes: String? = null,
    val purchaseHistory: List<String> = emptyList(),
    val totalPurchases: Double = 0.0,
    val lastPurchaseDate: Date? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

enum class CustomerType(val displayName: String) {
    RETAIL("Retail Customer"),
    WHOLESALE("Wholesale Buyer"),
    EXPORT("Export Partner"),
    DISTRIBUTOR("Distributor")
}

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val orderNumber: String,
    val customerId: String,
    val customerName: String,
    val items: List<OrderItem>,
    val subtotal: Double,
    val discountAmount: Double = 0.0,
    val discountPercent: Int = 0,
    val taxRate: Double = 0.0,
    val taxAmount: Double = 0.0,
    val shippingCost: Double = 0.0,
    val grandTotal: Double,
    val paymentMethod: PaymentMethod,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val orderStatus: OrderStatus = OrderStatus.PENDING,
    val notes: String? = null,
    val deliveryDate: Date? = null,
    val invoiceId: String? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val createdBy: String,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

data class OrderItem(
    val id: String = UUID.randomUUID().toString(),
    val productId: String,
    val productName: String,
    val variantId: String,
    val variantWeight: String,
    val unitPrice: Double,
    val quantity: Int,
    val discountPercent: Int = 0,
    val totalPrice: Double,
    val imageUrl: String? = null
)

enum class PaymentMethod(val displayName: String, val icon: String) {
    CASH("Cash", "ic_cash"),
    CREDIT_CARD("Credit Card", "ic_card"),
    BANK_TRANSFER("Bank Transfer", "ic_bank"),
    ONLINE_PAYMENT("Online Payment", "ic_online"),
    CHEQUE("Cheque", "ic_cheque")
}

enum class PaymentStatus(val label: String, val color: String) {
    PENDING("Pending", "#F39C12"),
    PARTIAL("Partially Paid", "#3498DB"),
    PAID("Paid", "#27AE60"),
    OVERDUE("Overdue", "#E74C3C"),
    REFUNDED("Refunded", "#95A5A6")
}

enum class OrderStatus(val label: String, val color: String) {
    PENDING("Pending", "#F39C12"),
    CONFIRMED("Confirmed", "#3498DB"),
    PROCESSING("Processing", "#9B59B6"),
    SHIPPED("Shipped", "#1ABC9C"),
    DELIVERED("Delivered", "#27AE60"),
    CANCELLED("Cancelled", "#E74C3C"),
    RETURNED("Returned", "#95A5A6")
}

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val invoiceNumber: String,
    val orderId: String,
    val customerId: String,
    val customerName: String,
    val customerAddress: String,
    val customerPhone: String,
    val customerEmail: String? = null,
    val items: List<InvoiceItem>,
    val subtotal: Double,
    val discountAmount: Double,
    val taxAmount: Double,
    val shippingCost: Double,
    val grandTotal: Double,
    val amountInWords: String,
    val termsAndConditions: String,
    val authorizedBy: String,
    val signatureUrl: String? = null,
    val companyLogoUrl: String? = null,
    val qrCodeData: String? = null,
    val pdfUrl: String? = null,
    val isSent: Boolean = false,
    val sentVia: List<String> = emptyList(),
    val createdAt: Date = Date(),
    val dueDate: Date? = null,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
)

data class InvoiceItem(
    val id: String = UUID.randomUUID().toString(),
    val productName: String,
    val description: String,
    val weight: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val uid: String,
    val email: String,
    val displayName: String,
    val phoneNumber: String? = null,
    val photoUrl: String? = null,
    val role: UserRole = UserRole.SALES,
    val permissions: List<Permission> = emptyList(),
    val isActive: Boolean = true,
    val lastLogin: Date = Date(),
    val sessionExpiry: Date? = null,
    val biometricEnabled: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

enum class UserRole(val displayName: String, val level: Int) {
    ADMIN("Administrator", 4),
    MANAGER("Manager", 3),
    SALES("Sales Representative", 2),
    CUSTOMER("Customer", 1)
}

enum class Permission {
    VIEW_PRODUCTS, CREATE_PRODUCT, EDIT_PRODUCT, DELETE_PRODUCT,
    VIEW_ORDERS, CREATE_ORDER, EDIT_ORDER, DELETE_ORDER,
    VIEW_CUSTOMERS, CREATE_CUSTOMER, EDIT_CUSTOMER, DELETE_CUSTOMER,
    VIEW_INVOICES, CREATE_INVOICE, EDIT_INVOICE, DELETE_INVOICE,
    VIEW_ANALYTICS, EXPORT_DATA, MANAGE_USERS, MANAGE_SETTINGS,
    MANAGE_INVENTORY, VIEW_PORTFOLIO, MANAGE_BACKUP
}

@Entity(tableName = "inventory_logs")
data class InventoryLog(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val productId: String,
    val productName: String,
    val variantId: String,
    val variantWeight: String,
    val previousStock: Int,
    val newStock: Int,
    val quantityChanged: Int,
    val movementType: StockMovementType,
    val referenceId: String? = null,
    val notes: String? = null,
    val performedBy: String,
    val performedAt: Date = Date()
)

enum class StockMovementType(val label: String) {
    SALE("Sale"),
    PURCHASE("Purchase"),
    RETURN("Return"),
    ADJUSTMENT("Adjustment"),
    DAMAGED("Damaged"),
    TRANSFER("Transfer"),
    INITIAL("Initial Stock")
}

data class AppSettings(
    val isDarkMode: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val currency: CurrencyCode = CurrencyCode.LKR,
    val notificationsEnabled: Boolean = true,
    val biometricLoginEnabled: Boolean = false,
    val autoBackupEnabled: Boolean = true,
    val backupFrequency: BackupFrequency = BackupFrequency.DAILY,
    val sessionTimeoutMinutes: Int = 30,
    val defaultTaxRate: Double = 0.0,
    val companyInfo: CompanyInfo = CompanyInfo()
)

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    SINHALA("si", "සිංහල"),
    TAMIL("ta", "தமிழ்")
}

enum class CurrencyCode(val code: String, val symbol: String, val displayName: String) {
    LKR("LKR", "Rs.", "Sri Lankan Rupee"),
    USD("USD", "$", "US Dollar"),
    EUR("EUR", "€", "Euro"),
    GBP("GBP", "£", "British Pound")
}

enum class BackupFrequency {
    HOURLY, DAILY, WEEKLY, MONTHLY
}

data class CompanyInfo(
    val name: String = "CEYVANA PREMIUM CEYLON SPICES",
    val parentCompany: String = "By Ceylomira Global Export (PVT) Ltd",
    val address: String = "66, Sikaradeniya, Marapana, Ratnapura, Sri Lanka",
    val phone1: String = "+94 71 222 0905",
    val phone2: String = "+94 74 325 5339",
    val whatsapp: String = "+94 74 325 5339",
    val email: String = "ceyvanainfo@gmail.com",
    val website: String = "www.ceyvana.com",
    val facebook: String = "Ceyvana Premium Sri Lankan Spices",
    val instagram: String = "ceyvanainfo",
    val tiktok: String = "@ceyvanaspices",
    val x: String = "Ceyvana @CeyloMria",
    val youtube: String = "Ceyvana Spices – Authentic Ceylon Flavors",
    val logoUrl: String? = null,
    val registrationNumber: String? = null,
    val vatNumber: String? = null
)

data class ProductPortfolio(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "CEYVANA Premium Product Catalogue",
    val coverImageUrl: String? = null,
    val companyInfo: CompanyInfo = CompanyInfo(),
    val brandStory: String = "",
    val categories: List<PortfolioCategory> = emptyList(),
    val exportInformation: ExportInfo = ExportInfo(),
    val contactPage: ContactPage = ContactPage(),
    val generatedAt: Date = Date(),
    val pdfUrl: String? = null
)

data class PortfolioCategory(
    val category: SpiceCategory,
    val description: String,
    val products: List<PortfolioProduct>
)

data class PortfolioProduct(
    val productId: String,
    val name: String,
    val imageUrl: String? = null,
    val specifications: String,
    val packaging: String,
    val availableWeights: List<String>,
    val priceRange: String
)

data class ExportInfo(
    val exportMarkets: List<String> = emptyList(),
    val shippingTerms: String = "FOB Colombo",
    val paymentTerms: String = "LC at Sight / TT",
    val minimumOrder: String = "100kg per product",
    val certifications: List<String> = emptyList(),
    val packagingOptions: List<String> = emptyList()
)

data class ContactPage(
    val salesEmail: String = "sales@ceyvana.com",
    val exportEmail: String = "export@ceyvana.com",
    val emergencyContact: String = "+94 71 222 0905",
    val officeHours: String = "Monday - Saturday: 9:00 AM - 6:00 PM (Sri Lanka Time)"
)
