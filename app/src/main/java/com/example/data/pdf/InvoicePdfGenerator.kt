package com.example.data.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.example.domain.model.CompanyInfo
import com.example.domain.model.Invoice
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

class InvoicePdfGenerator(private val context: Context) {
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "LK"))
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    fun generatePremiumInvoice(invoice: Invoice, companyInfo: CompanyInfo): File {
        val fileName = "CEYVANA_Invoice_${invoice.invoiceNumber}_${System.currentTimeMillis()}.pdf"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

        val pdfDocument = PdfDocument()
        // A4 size: 595 x 842 points
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            isAntiAlias = true
        }

        // Background
        canvas.drawColor(Color.parseColor("#FDFBF7")) // Ivory White

        var y = 50f

        // Draw Premium Header
        paint.color = Color.parseColor("#1B4332") // Deep Forest Green
        paint.style = Paint.Style.FILL
        canvas.drawRect(0f, 0f, 595f, 15f, paint)

        y += 20f
        // Brand Title
        textPaint.apply {
            color = Color.parseColor("#1B4332")
            textSize = 24f
            isFakeBoldText = true
        }
        canvas.drawText("CEYVANA", 40f, y, textPaint)
        
        textPaint.apply {
            color = Color.parseColor("#D4AF37") // Luxury Gold
            textSize = 10f
            isFakeBoldText = true
        }
        canvas.drawText("PREMIUM CEYLON SPICES", 40f, y + 15, textPaint)

        textPaint.apply {
            color = Color.parseColor("#3E2723") // Dark Brown
            textSize = 8f
            isFakeBoldText = false
        }
        canvas.drawText(companyInfo.parentCompany, 40f, y + 27, textPaint)

        // Contact Info (Right Aligned)
        textPaint.apply {
            color = Color.parseColor("#FF9933") // Saffron
            textSize = 10f
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("EXPORT QUALITY SPICES", 555f, y, textPaint)

        textPaint.apply {
            color = Color.parseColor("#3E2723")
            textSize = 8f
            isFakeBoldText = false
        }
        canvas.drawText(companyInfo.address, 555f, y + 15, textPaint)
        canvas.drawText("Tel: ${companyInfo.phone1}", 555f, y + 27, textPaint)
        canvas.drawText("Email: ${companyInfo.email}", 555f, y + 39, textPaint)

        y += 60f
        // Divider
        paint.color = Color.parseColor("#D4AF37")
        paint.strokeWidth = 2f
        canvas.drawLine(40f, y, 555f, y, paint)

        y += 20f
        // Details Bar Background
        paint.color = Color.parseColor("#1B4332")
        canvas.drawRect(40f, y, 555f, y + 40, paint)

        // Details Bar Text
        textPaint.apply {
            color = Color.WHITE
            textSize = 8f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = false
        }
        canvas.drawText("INVOICE NUMBER", 125f, y + 15, textPaint)
        canvas.drawText("DATE", 297f, y + 15, textPaint)
        canvas.drawText("DUE DATE", 470f, y + 15, textPaint)

        textPaint.apply {
            color = Color.parseColor("#D4AF37")
            textSize = 10f
            isFakeBoldText = true
        }
        canvas.drawText(invoice.invoiceNumber, 125f, y + 32, textPaint)
        canvas.drawText(dateFormat.format(invoice.createdAt), 297f, y + 32, textPaint)
        canvas.drawText(invoice.dueDate?.let { dateFormat.format(it) } ?: "Immediate", 470f, y + 32, textPaint)

        y += 60f
        // Customer Section
        textPaint.apply {
            color = Color.parseColor("#1B4332")
            textSize = 10f
            textAlign = Paint.Align.LEFT
            isFakeBoldText = true
        }
        canvas.drawText("BILL TO:", 40f, y, textPaint)
        canvas.drawText("SHIP TO:", 310f, y, textPaint)

        textPaint.apply {
            color = Color.parseColor("#3E2723")
            textSize = 10f
            isFakeBoldText = true
        }
        canvas.drawText(invoice.customerName, 40f, y + 15, textPaint)
        canvas.drawText(invoice.customerName, 310f, y + 15, textPaint)

        textPaint.apply {
            textSize = 8f
            isFakeBoldText = false
        }
        canvas.drawText(invoice.customerAddress, 40f, y + 27, textPaint)
        canvas.drawText("Tel: ${invoice.customerPhone}", 40f, y + 39, textPaint)
        invoice.customerEmail?.let { canvas.drawText("Email: $it", 40f, y + 51, textPaint) }

        canvas.drawText(invoice.customerAddress, 310f, y + 27, textPaint)

        y += 70f
        // Table Header
        paint.color = Color.parseColor("#1B4332")
        canvas.drawRect(40f, y, 555f, y + 20, paint)

        textPaint.apply {
            color = Color.WHITE
            textSize = 8f
            isFakeBoldText = true
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("#", 50f, y + 14, textPaint)
        canvas.drawText("Description", 80f, y + 14, textPaint)
        canvas.drawText("Weight", 280f, y + 14, textPaint)
        canvas.drawText("Qty", 350f, y + 14, textPaint)
        canvas.drawText("Unit Price", 410f, y + 14, textPaint)
        canvas.drawText("Total", 490f, y + 14, textPaint)

        y += 20f
        // Items
        invoice.items.forEachIndexed { index, item ->
            paint.color = if (index % 2 == 0) Color.WHITE else Color.parseColor("#F5F5F5")
            canvas.drawRect(40f, y, 555f, y + 25, paint)

            textPaint.apply {
                color = Color.parseColor("#3E2723")
                textSize = 8f
                isFakeBoldText = false
            }
            canvas.drawText((index + 1).toString(), 50f, y + 16, textPaint)
            canvas.drawText(item.productName, 80f, y + 16, textPaint)
            canvas.drawText(item.weight, 280f, y + 16, textPaint)
            canvas.drawText(item.quantity.toString(), 350f, y + 16, textPaint)
            canvas.drawText(currencyFormat.format(item.unitPrice), 410f, y + 16, textPaint)
            canvas.drawText(currencyFormat.format(item.totalPrice), 490f, y + 16, textPaint)

            y += 25f
        }

        y += 10f
        // Totals
        textPaint.apply {
            textAlign = Paint.Align.RIGHT
            textSize = 9f
            isFakeBoldText = false
        }
        canvas.drawText("Subtotal:  ${currencyFormat.format(invoice.subtotal)}", 540f, y, textPaint)
        
        if (invoice.discountAmount > 0) {
            y += 15f
            canvas.drawText("Discount: -${currencyFormat.format(invoice.discountAmount)}", 540f, y, textPaint)
        }
        if (invoice.taxAmount > 0) {
            y += 15f
            canvas.drawText("Tax:  ${currencyFormat.format(invoice.taxAmount)}", 540f, y, textPaint)
        }
        if (invoice.shippingCost > 0) {
            y += 15f
            canvas.drawText("Shipping:  ${currencyFormat.format(invoice.shippingCost)}", 540f, y, textPaint)
        }

        y += 15f
        // Grand Total Box
        paint.color = Color.parseColor("#D4AF37")
        canvas.drawRect(350f, y, 555f, y + 25, paint)

        textPaint.apply {
            color = Color.parseColor("#1B4332")
            textSize = 10f
            isFakeBoldText = true
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("GRAND TOTAL", 360f, y + 17, textPaint)

        textPaint.apply {
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(currencyFormat.format(invoice.grandTotal), 545f, y + 17, textPaint)

        y += 45f
        // Amount in Words Box
        paint.color = Color.parseColor("#F5F0E8")
        paint.style = Paint.Style.FILL
        canvas.drawRect(40f, y, 555f, y + 30, paint)

        paint.color = Color.parseColor("#D4AF37")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        canvas.drawRect(40f, y, 555f, y + 30, paint)

        textPaint.apply {
            color = Color.parseColor("#1B4332")
            textSize = 8f
            isFakeBoldText = true
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("Amount in Words:", 50f, y + 12, textPaint)

        textPaint.apply {
            color = Color.parseColor("#3E2723")
            textSize = 9f
            isFakeBoldText = false
        }
        canvas.drawText(invoice.amountInWords, 50f, y + 24, textPaint)

        y += 45f
        // Terms
        textPaint.apply {
            color = Color.parseColor("#1B4332")
            textSize = 8f
            isFakeBoldText = true
        }
        canvas.drawText("Terms & Conditions:", 40f, y, textPaint)

        textPaint.apply {
            color = Color.parseColor("#3E2723")
            textSize = 7f
            isFakeBoldText = false
        }
        canvas.drawText(invoice.termsAndConditions, 40f, y + 12, textPaint)

        y += 35f
        paint.color = Color.parseColor("#D4AF37")
        paint.strokeWidth = 1f
        canvas.drawLine(40f, y, 555f, y, paint)

        y += 15f
        textPaint.apply {
            color = Color.parseColor("#3E2723")
            textSize = 8f
            isFakeBoldText = false
        }
        canvas.drawText("Verified Authentic Ceylon Product", 40f, y, textPaint)

        textPaint.apply {
            color = Color.parseColor("#1B4332")
            textSize = 8f
            isFakeBoldText = true
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("Authorized by: ${invoice.authorizedBy}", 555f, y, textPaint)

        y += 25f
        textPaint.apply {
            color = Color.GRAY
            textSize = 7f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = false
        }
        canvas.drawText("This is a computer-generated invoice.", 297f, y, textPaint)
        canvas.drawText("CEYVANA PREMIUM CEYLON SPICES | By Ceylomira Global Export (PVT) Ltd", 297f, y + 10, textPaint)
        canvas.drawText("66, Sikaradeniya, Marapana, Ratnapura, Sri Lanka | www.ceyvana.com", 297f, y + 20, textPaint)

        pdfDocument.finishPage(page)

        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return file
    }
}
