package com.verideal.app.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.verideal.app.data.model.Proposal
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

object PdfGenerator {

    fun generateProposalPdf(context: Context, proposal: Proposal): File {
        val pdfDir = File(context.cacheDir, "proposals").apply { mkdirs() }
        val pdfFile = File(pdfDir, "Proposal_${proposal.id}_v${proposal.currentVersion}.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Standard A4 (595x842 pt)
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

        // 1. Header Banner
        paint.color = Color.parseColor("#14213D")
        canvas.drawRect(0f, 0f, 595f, 90f, paint)

        // Brand Title
        paint.color = Color.WHITE
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("VERIDEAL B2B ENTERPRISE PROPOSAL", 40f, 45f, paint)

        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Verified Capabilities. Transparent Proposals. Trusted Agreements.", 40f, 65f, paint)

        // Version & Date Badge (Right)
        paint.textAlign = Paint.Align.RIGHT
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("VERSION ${proposal.currentVersion}.0", 555f, 45f, paint)
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(proposal.lastUpdated, 555f, 65f, paint)
        paint.textAlign = Paint.Align.LEFT

        var y = 125f

        // 2. Proposal Title & Parties
        paint.color = Color.parseColor("#172033")
        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(proposal.title, 40f, y, paint)
        y += 24f

        // Parties Box
        paint.color = Color.parseColor("#F5F7FB")
        canvas.drawRoundRect(40f, y, 555f, y + 65f, 8f, 8f, paint)

        paint.color = Color.parseColor("#64748B")
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("SERVICE PROVIDER (AGENCY)", 55f, y + 22f, paint)
        canvas.drawText("PREPARED FOR (BUYER CLIENT)", 310f, y + 22f, paint)

        paint.color = Color.parseColor("#14213D")
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(proposal.providerName, 55f, y + 42f, paint)
        canvas.drawText(proposal.buyerName, 310f, y + 42f, paint)

        paint.color = Color.parseColor("#0F766E")
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Verified Capability Passport", 55f, y + 55f, paint)
        canvas.drawText("Procurement Authorized", 310f, y + 55f, paint)

        y += 85f

        // 3. Project Scope & Deliverables
        paint.color = Color.parseColor("#14213D")
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("PROJECT SCOPE & OBJECTIVES", 40f, y, paint)
        y += 18f

        paint.color = Color.parseColor("#334155")
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        val scopeText = if (proposal.scope.scopeOfWork.isNotBlank()) proposal.scope.scopeOfWork else proposal.scopeSummary
        val wrappedScope = if (scopeText.length > 95) scopeText.take(92) + "..." else scopeText
        canvas.drawText(wrappedScope, 40f, y, paint)
        y += 28f

        // 4. Itemized Service Blocks Table Header
        paint.color = Color.parseColor("#14213D")
        paint.textSize = 12f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("MODULAR SERVICE BLOCKS & PRICING", 40f, y, paint)
        y += 15f

        // Table Header Row
        paint.color = Color.parseColor("#E2E8F0")
        canvas.drawRect(40f, y, 555f, y + 22f, paint)

        paint.color = Color.parseColor("#14213D")
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("SERVICE DELIVERABLE", 50f, y + 15f, paint)
        canvas.drawText("QTY", 370f, y + 15f, paint)
        canvas.drawText("UNIT PRICE", 420f, y + 15f, paint)
        canvas.drawText("LINE TOTAL", 495f, y + 15f, paint)

        y += 22f

        // Table Rows
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        proposal.items.forEachIndexed { index, item ->
            if (index % 2 == 1) {
                paint.color = Color.parseColor("#F8FAFC")
                canvas.drawRect(40f, y, 555f, y + 22f, paint)
            }
            paint.color = Color.parseColor("#172033")
            paint.textSize = 9f
            val itemName = if (item.title.length > 45) item.title.take(42) + "..." else item.title
            canvas.drawText(itemName, 50f, y + 15f, paint)
            canvas.drawText("${item.quantity}", 375f, y + 15f, paint)
            canvas.drawText(currencyFormat.format(item.unitPrice), 420f, y + 15f, paint)
            canvas.drawText(currencyFormat.format(item.totalPrice), 495f, y + 15f, paint)
            y += 22f
        }

        // Table Divider
        paint.color = Color.parseColor("#CBD5E1")
        canvas.drawLine(40f, y, 555f, y, paint)
        y += 15f

        // 5. Financial Summary Breakdown (Right-aligned)
        paint.textAlign = Paint.Align.RIGHT
        paint.color = Color.parseColor("#64748B")
        paint.textSize = 9.5f
        canvas.drawText("Subtotal:  " + currencyFormat.format(proposal.subtotal), 545f, y, paint)
        y += 16f
        canvas.drawText("Discount (${proposal.discountPercent}%):  " + currencyFormat.format(proposal.subtotal * (proposal.discountPercent / 100.0)), 545f, y, paint)
        y += 16f
        canvas.drawText("Estimated Tax (${proposal.taxPercent}%):  " + currencyFormat.format(proposal.subtotal * (proposal.taxPercent / 100.0)), 545f, y, paint)
        y += 20f

        paint.color = Color.parseColor("#14213D")
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("TOTAL PROPOSAL AMOUNT:  " + currencyFormat.format(proposal.totalAmount), 545f, y, paint)
        paint.textAlign = Paint.Align.LEFT
        y += 35f

        // 6. Terms & Signatory Section
        paint.color = Color.parseColor("#14213D")
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("COMMERCIAL TERMS & VALIDITY", 40f, y, paint)
        y += 16f

        paint.color = Color.parseColor("#475569")
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("• Payment Milestones: 40% Upfront Kickoff, 40% Beta Delivery, 20% Final Sign-off", 40f, y, paint)
        y += 14f
        canvas.drawText("• Payment Net Terms: 15 Calendar Days from Milestone Invoice Receipt", 40f, y, paint)
        y += 14f
        canvas.drawText("• Revision Policy: Changes recorded as new proposal versions inside the VeriDeal Deal Room", 40f, y, paint)
        y += 14f
        canvas.drawText("• Cryptographic Integrity: Final executed agreement sealed with SHA-256 fingerprint", 40f, y, paint)
        y += 45f

        // Signature Line
        paint.color = Color.parseColor("#94A3B8")
        canvas.drawLine(40f, y, 240f, y, paint)
        canvas.drawLine(340f, y, 540f, y, paint)
        y += 14f

        paint.color = Color.parseColor("#14213D")
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Authorized Signatory (PixelCraft Studios)", 40f, y, paint)
        canvas.drawText("Authorized Approver (FreshMart Global)", 340f, y, paint)

        // Footer Note
        paint.color = Color.parseColor("#94A3B8")
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Generated cryptographically by VeriDeal B2B Platform • Document ID: " + proposal.id, 40f, 815f, paint)

        document.finishPage(page)

        FileOutputStream(pdfFile).use { out ->
            document.writeTo(out)
        }
        document.close()

        return pdfFile
    }
}
