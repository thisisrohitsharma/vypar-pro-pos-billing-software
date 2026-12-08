package com.example.data.model

import java.util.concurrent.TimeUnit

object DemoDataSeeder {

    fun defaultSettings(): ShopSettings = ShopSettings(
        shopName = "Gupta General & Kirana Store",
        tagline = "Fresh Grocery, Dairy & Everyday Essentials",
        phone = "9839124560",
        email = "billing@guptakirana.in",
        address = "24 Main Market, Hazratganj, Lucknow, Uttar Pradesh - 226001",
        state = "Uttar Pradesh",
        gstin = "09AABCG4521K1Z8",
        pan = "AABCG4521K",
        licenseNo = "FSSAI-12724055001924",
        invoicePrefix = "INV-",
        nextInvoiceNumber = 1005,
        quotationPrefix = "QTN-",
        nextQuotationNumber = 201,
        defaultDueDays = 7,
        footerTerms = "1. Goods once sold can be exchanged within 3 days with bill.\n2. Subject to Lucknow Jurisdiction.\n3. Scan UPI QR for instant bill settlement.",
        signatoryName = "Vikram Gupta (Proprietor)",
        templateStyle = InvoiceTemplateStyle.THERMAL_80MM,
        showThumbnailsOnBill = true,
        showUpiQrOnBill = true,
        showPrevUdhaarOnBill = true,
        showGstSplitOnBill = true,
        invoiceAccentHex = "#ED1C24",
        upiId = "guptakirana@upi",
        upiPayeeName = "Gupta General & Kirana Store",
        bankName = "HDFC Bank",
        bankAccountNo = "50200048192734",
        bankIfsc = "HDFC0000296",
        openingCashInHand = 18400.0,
        openingBankBalance = 54600.0
    )

    fun defaultProducts(): List<Product> = listOf(
        Product(
            id = "prod_1",
            name = "Amul Butter Pasteurised 500g",
            category = "Dairy",
            sku = "AML-BTR500",
            barcode = "8901262010016",
            hsnCode = "0405",
            salePrice = 285.0,
            purchasePrice = 258.0,
            mrp = 295.0,
            gstRate = 12.0,
            isTaxInclusive = true,
            unit = "PCS",
            stockQty = 3.0, // Low Stock Alert #1
            lowStockThreshold = 10.0,
            batchNo = "AB26-04",
            expiryDate = "06/2027",
            rackLocation = "Chiller A1",
            accentColorHex = "#F59E0B"
        ),
        Product(
            id = "prod_2",
            name = "Aashirvaad Shudh Chakki Atta 10kg",
            category = "Staples",
            sku = "ASH-ATT10K",
            barcode = "8901725121105",
            hsnCode = "1101",
            salePrice = 445.0,
            purchasePrice = 398.0,
            mrp = 475.0,
            gstRate = 5.0,
            isTaxInclusive = true,
            unit = "BAG",
            stockQty = 2.0, // Low Stock Alert #2
            lowStockThreshold = 6.0,
            batchNo = "AT26-11",
            expiryDate = "04/2027",
            rackLocation = "Floor Bay B1",
            accentColorHex = "#D97706"
        ),
        Product(
            id = "prod_3",
            name = "Fortune Sunlite Refined Oil 1L",
            category = "Oil & Ghee",
            sku = "FRT-SUN1L",
            barcode = "8901058851427",
            hsnCode = "1512",
            salePrice = 148.0,
            purchasePrice = 132.0,
            mrp = 165.0,
            gstRate = 5.0,
            isTaxInclusive = true,
            unit = "LTR",
            stockQty = 38.0,
            lowStockThreshold = 10.0,
            batchNo = "FO26-09",
            expiryDate = "10/2027",
            rackLocation = "Shelf B2",
            accentColorHex = "#0EA5E9"
        ),
        Product(
            id = "prod_4",
            name = "Tata Tea Gold 500g Pack",
            category = "Beverages",
            sku = "TAT-TEA500",
            barcode = "8901052002313",
            hsnCode = "0902",
            salePrice = 310.0,
            purchasePrice = 272.0,
            mrp = 335.0,
            gstRate = 5.0,
            isTaxInclusive = true,
            unit = "PKT",
            stockQty = 24.0,
            lowStockThreshold = 8.0,
            batchNo = "TT26-02",
            expiryDate = "08/2028",
            rackLocation = "Shelf C1",
            accentColorHex = "#059669"
        ),
        Product(
            id = "prod_5",
            name = "Surf Excel Easy Wash 1kg",
            category = "Home Care",
            sku = "SRF-EW1KG",
            barcode = "8901030792151",
            hsnCode = "3402",
            salePrice = 136.0,
            purchasePrice = 114.0,
            mrp = 145.0,
            gstRate = 18.0,
            isTaxInclusive = true,
            unit = "PKT",
            stockQty = 31.0,
            lowStockThreshold = 8.0,
            batchNo = "SE26-14",
            expiryDate = "12/2028",
            rackLocation = "Shelf D3",
            accentColorHex = "#2563EB"
        ),
        Product(
            id = "prod_6",
            name = "Maggi 2-Min Masala Noodles 12-Pack",
            category = "Snacks",
            sku = "MAG-12PK",
            barcode = "8901058000290",
            hsnCode = "1902",
            salePrice = 164.0,
            purchasePrice = 142.0,
            mrp = 168.0,
            gstRate = 12.0,
            isTaxInclusive = true,
            unit = "PKT",
            stockQty = 27.0,
            lowStockThreshold = 10.0,
            batchNo = "MG26-07",
            expiryDate = "09/2027",
            rackLocation = "Shelf C4",
            accentColorHex = "#ED1C24"
        ),
        Product(
            id = "prod_7",
            name = "India Gate Basmati Rice Classic 5kg",
            category = "Staples",
            sku = "IGR-BAS5K",
            barcode = "8901505004128",
            hsnCode = "1006",
            salePrice = 690.0,
            purchasePrice = 610.0,
            mrp = 740.0,
            gstRate = 5.0,
            isTaxInclusive = false,
            unit = "BAG",
            stockQty = 16.0,
            lowStockThreshold = 5.0,
            batchNo = "IG26-19",
            expiryDate = "01/2028",
            rackLocation = "Floor Bay B2",
            accentColorHex = "#7C3AED"
        ),
        Product(
            id = "prod_8",
            name = "Colgate Strong Teeth 200g Saver",
            category = "Personal Care",
            sku = "CLG-ST200",
            barcode = "8901314010520",
            hsnCode = "3306",
            salePrice = 118.0,
            purchasePrice = 96.0,
            mrp = 125.0,
            gstRate = 18.0,
            isTaxInclusive = true,
            unit = "PCS",
            stockQty = 45.0,
            lowStockThreshold = 12.0,
            batchNo = "CG26-05",
            expiryDate = "11/2028",
            rackLocation = "Shelf D1",
            accentColorHex = "#DC2626"
        )
    )

    fun defaultParties(now: Long = System.currentTimeMillis()): List<Party> = listOf(
        Party(
            id = "party_1",
            name = "Rajesh Traders",
            phone = "9839011223",
            gstin = "09AAHCR4521K1Z8",
            state = "Uttar Pradesh",
            address = "Aminabad Crossing, Lucknow",
            type = PartyType.CUSTOMER,
            balance = 4500.0, // Overdue Udhaar alert
            lastActivityMillis = now - TimeUnit.DAYS.toMillis(3)
        ),
        Party(
            id = "party_2",
            name = "Sunita Sharma",
            phone = "9415077889",
            gstin = "",
            state = "Uttar Pradesh",
            address = "Gomti Nagar Sector 4, Lucknow",
            type = PartyType.CUSTOMER,
            balance = 1240.0,
            lastActivityMillis = now - TimeUnit.DAYS.toMillis(1)
        ),
        Party(
            id = "party_3",
            name = "Anil Verma Provision",
            phone = "9876543210",
            gstin = "09ABCPA9012M1Z2",
            state = "Uttar Pradesh",
            address = "Alambagh Market, Lucknow",
            type = PartyType.CUSTOMER,
            balance = 0.0,
            lastActivityMillis = now - TimeUnit.HOURS.toMillis(3)
        ),
        Party(
            id = "party_4",
            name = "Priya Mishra",
            phone = "9125456780",
            gstin = "",
            state = "Bihar", // Inter-state sample
            address = "Patna City, Bihar",
            type = PartyType.CUSTOMER,
            balance = 685.0,
            lastActivityMillis = now - TimeUnit.DAYS.toMillis(2)
        ),
        Party(
            id = "party_5",
            name = "Khandelwal FMCG Wholesale",
            phone = "9935099112",
            gstin = "09AADCK7761R1Z1",
            state = "Uttar Pradesh",
            address = "Yahiyaganj Wholesale Mandi, Lucknow",
            type = PartyType.SUPPLIER,
            balance = -9800.0,
            lastActivityMillis = now - TimeUnit.DAYS.toMillis(4)
        )
    )

    fun defaultInvoices(now: Long = System.currentTimeMillis()): List<Invoice> {
        val inv1Items = listOf(
            InvoiceItem("ii_1", "prod_7", "India Gate Basmati Rice Classic 5kg", "1006", 2.0, "BAG", 690.0, 610.0, gstRate = 5.0),
            InvoiceItem("ii_2", "prod_4", "Tata Tea Gold 500g Pack", "0902", 2.0, "PKT", 310.0, 272.0, gstRate = 5.0, isTaxInclusive = true),
            InvoiceItem("ii_3", "prod_1", "Amul Butter Pasteurised 500g", "0405", 1.0, "PCS", 285.0, 258.0, gstRate = 12.0, isTaxInclusive = true)
        )
        val t1 = TaxEngine.calculateInvoice(inv1Items, InvoiceType.TAX_INVOICE, "Uttar Pradesh", "Uttar Pradesh")

        val inv2Items = listOf(
            InvoiceItem("ii_4", "prod_3", "Fortune Sunlite Refined Oil 1L", "1512", 4.0, "LTR", 148.0, 132.0, gstRate = 5.0, isTaxInclusive = true),
            InvoiceItem("ii_5", "prod_5", "Surf Excel Easy Wash 1kg", "3402", 3.0, "PKT", 136.0, 114.0, gstRate = 18.0, isTaxInclusive = true),
            InvoiceItem("ii_6", "prod_6", "Maggi 2-Min Masala Noodles 12-Pack", "1902", 2.0, "PKT", 164.0, 142.0, gstRate = 12.0, isTaxInclusive = true)
        )
        val t2 = TaxEngine.calculateInvoice(inv2Items, InvoiceType.TAX_INVOICE, "Uttar Pradesh", "Uttar Pradesh")

        val inv3Items = listOf(
            InvoiceItem("ii_7", "prod_2", "Aashirvaad Shudh Chakki Atta 10kg", "1101", 6.0, "BAG", 445.0, 398.0, gstRate = 5.0, isTaxInclusive = true),
            InvoiceItem("ii_8", "prod_7", "India Gate Basmati Rice Classic 5kg", "1006", 2.0, "BAG", 690.0, 610.0, gstRate = 5.0),
            InvoiceItem("ii_9", "prod_8", "Colgate Strong Teeth 200g Saver", "3306", 3.0, "PCS", 118.0, 96.0, gstRate = 18.0, isTaxInclusive = true)
        )
        val t3 = TaxEngine.calculateInvoice(inv3Items, InvoiceType.TAX_INVOICE, "Uttar Pradesh", "Uttar Pradesh")

        val inv4Items = listOf(
            InvoiceItem("ii_10", "prod_4", "Tata Tea Gold 500g Pack", "0902", 3.0, "PKT", 310.0, 272.0, gstRate = 5.0, isTaxInclusive = true),
            InvoiceItem("ii_11", "prod_1", "Amul Butter Pasteurised 500g", "0405", 2.0, "PCS", 285.0, 258.0, gstRate = 12.0, isTaxInclusive = true)
        )
        val t4 = TaxEngine.calculateInvoice(inv4Items, InvoiceType.TAX_INVOICE, "Uttar Pradesh", "Bihar")

        return listOf(
            // Today - Paid via UPI
            Invoice(
                id = "inv_1004",
                invoiceNumber = "INV-1004",
                type = InvoiceType.TAX_INVOICE,
                dateMillis = now - TimeUnit.HOURS.toMillis(2),
                partyId = "party_3",
                partyName = "Anil Verma Provision",
                partyPhone = "9876543210",
                partyGstin = "09ABCPA9012M1Z2",
                partyState = "Uttar Pradesh",
                items = inv1Items,
                subtotal = t1.subtotal,
                totalDiscount = t1.totalDiscount,
                taxableAmount = t1.taxableAmount,
                cgstAmount = t1.cgstAmount,
                sgstAmount = t1.sgstAmount,
                igstAmount = t1.igstAmount,
                roundOff = t1.roundOff,
                grandTotal = t1.grandTotal,
                paidAmount = t1.grandTotal,
                upiPaid = t1.grandTotal,
                udhaarAmount = 0.0,
                paymentMode = PaymentMode.UPI,
                paymentStatus = PaymentStatus.PAID,
                upiRefId = "UPI4098234190"
            ),
            // Yesterday - Partial
            Invoice(
                id = "inv_1003",
                invoiceNumber = "INV-1003",
                type = InvoiceType.TAX_INVOICE,
                dateMillis = now - TimeUnit.DAYS.toMillis(1),
                dueDateMillis = now + TimeUnit.DAYS.toMillis(6),
                partyId = "party_2",
                partyName = "Sunita Sharma",
                partyPhone = "9415077889",
                partyState = "Uttar Pradesh",
                items = inv2Items,
                subtotal = t2.subtotal,
                totalDiscount = t2.totalDiscount,
                taxableAmount = t2.taxableAmount,
                cgstAmount = t2.cgstAmount,
                sgstAmount = t2.sgstAmount,
                igstAmount = t2.igstAmount,
                roundOff = t2.roundOff,
                grandTotal = t2.grandTotal,
                paidAmount = 500.0,
                cashPaid = 500.0,
                udhaarAmount = (t2.grandTotal - 500.0).coerceAtLeast(0.0),
                paymentMode = PaymentMode.SPLIT,
                paymentStatus = PaymentStatus.PARTIAL
            ),
            // 3 Days Ago - Overdue Udhaar
            Invoice(
                id = "inv_1002",
                invoiceNumber = "INV-1002",
                type = InvoiceType.TAX_INVOICE,
                dateMillis = now - TimeUnit.DAYS.toMillis(3),
                dueDateMillis = now - TimeUnit.DAYS.toMillis(1),
                partyId = "party_1",
                partyName = "Rajesh Traders",
                partyPhone = "9839011223",
                partyGstin = "09AAHCR4521K1Z8",
                partyState = "Uttar Pradesh",
                items = inv3Items,
                subtotal = t3.subtotal,
                totalDiscount = t3.totalDiscount,
                taxableAmount = t3.taxableAmount,
                cgstAmount = t3.cgstAmount,
                sgstAmount = t3.sgstAmount,
                igstAmount = t3.igstAmount,
                roundOff = t3.roundOff,
                grandTotal = t3.grandTotal,
                paidAmount = 0.0,
                udhaarAmount = t3.grandTotal,
                paymentMode = PaymentMode.UDHAAR,
                paymentStatus = PaymentStatus.UDHAAR
            ),
            // 2 Days Ago - Inter-state IGST Cash
            Invoice(
                id = "inv_1001",
                invoiceNumber = "INV-1001",
                type = InvoiceType.TAX_INVOICE,
                dateMillis = now - TimeUnit.DAYS.toMillis(2),
                partyId = "party_4",
                partyName = "Priya Mishra",
                partyPhone = "9125456780",
                partyState = "Bihar",
                items = inv4Items,
                subtotal = t4.subtotal,
                totalDiscount = t4.totalDiscount,
                taxableAmount = t4.taxableAmount,
                cgstAmount = t4.cgstAmount,
                sgstAmount = t4.sgstAmount,
                igstAmount = t4.igstAmount,
                roundOff = t4.roundOff,
                grandTotal = t4.grandTotal,
                paidAmount = t4.grandTotal,
                cashPaid = t4.grandTotal,
                udhaarAmount = 0.0,
                paymentMode = PaymentMode.CASH,
                paymentStatus = PaymentStatus.PAID
            )
        )
    }

    fun defaultPayments(now: Long = System.currentTimeMillis()): List<PaymentRecord> = listOf(
        PaymentRecord(
            id = "pay_1",
            partyId = "party_3",
            partyName = "Anil Verma Provision",
            amount = 2354.0,
            mode = PaymentMode.UPI,
            isReceived = true,
            note = "UPI settlement for INV-1004",
            referenceId = "UPI4098234190",
            dateMillis = now - TimeUnit.HOURS.toMillis(2)
        ),
        PaymentRecord(
            id = "pay_2",
            partyId = "party_2",
            partyName = "Sunita Sharma",
            amount = 500.0,
            mode = PaymentMode.CASH,
            isReceived = true,
            note = "Cash part payment INV-1003",
            dateMillis = now - TimeUnit.DAYS.toMillis(1)
        )
    )

    fun defaultExpenses(now: Long = System.currentTimeMillis()): List<Expense> = listOf(
        Expense(
            id = "exp_1",
            title = "Shop Electricity & Chiller Bill",
            category = "Electricity",
            amount = 1650.0,
            mode = PaymentMode.UPI,
            dateMillis = now - TimeUnit.DAYS.toMillis(2),
            note = "Monthly UPPCL bill"
        ),
        Expense(
            id = "exp_2",
            title = "Mandi Auto Freight",
            category = "Transport & Freight",
            amount = 420.0,
            mode = PaymentMode.CASH,
            dateMillis = now - TimeUnit.HOURS.toMillis(5),
            note = "Atta & rice delivery"
        )
    )
}
