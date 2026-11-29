package com.group47.foodplant.util;

import com.group47.foodplant.model.*;

import java.io.File;
import java.util.ArrayList;

/**
 * Standalone generator to create initial sample .bin files.
 * You can right-click and run this once in IntelliJ, or delete it whenever you want!
 */
public class GenerateSampleData {

    public static void main(String[] args) {
        generateAllData();
        System.out.println("All initial sample binary data generated successfully!");
    }

    public static void generateIfMissing() {
        File userFile = new File("users.bin");
        if (!userFile.exists()) {
            generateAllData();
        }
    }

    public static void generateAllData() {
        // 1. users.bin (Plant Manager and Quality Control Officer accounts)
        ArrayList<UserAccount> users = new ArrayList<UserAccount>();
        users.add(new UserAccount("100001", "Manager123", "Plant Manager", true));
        users.add(new UserAccount("100002", "Quality123", "Quality Control Officer", true));
        users.add(new UserAccount("100003", "Super1234", "Production Supervisor", true));
        users.add(new UserAccount("100004", "Worker1234", "General Worker", true));
        users.add(new UserAccount("100005", "Supply1234", "Supply Chain & Inventory Officer", true));
        users.add(new UserAccount("100006", "Hrofficer1", "HR Officer", true));
        users.add(new UserAccount("100007", "Tech123456", "Maintenance Technician", true));
        users.add(new UserAccount("100008", "Safety1234", "Safety Officer", true));
        FileHelper.writeList("users.bin", users);

        // 2. products.bin
        ArrayList<Product> products = new ArrayList<Product>();
        products.add(new Product("PRD-01", "Mango Juice 250ml", "Bottles", 5000, 30000, true, 5.0));
        products.add(new Product("PRD-02", "Tomato Ketchup 500g", "Bottles", 4000, 24000, true, 4.0));
        products.add(new Product("PRD-03", "Mustard Oil 1L", "Bottles", 3000, 18000, false, 3.0));
        FileHelper.writeList("products.bin", products);

        // 3. materials.bin
        ArrayList<Material> materials = new ArrayList<Material>();
        materials.add(new Material("MAT-01", "Mango Pulp", 1200.0, 500.0, "kg", "Raw Ingredient", "Cold Room A"));
        materials.add(new Material("MAT-02", "Sugar", 350.0, 500.0, "kg", "Raw Ingredient", "Warehouse Dry 1")); // Low stock!
        materials.add(new Material("MAT-03", "Tomato Paste", 800.0, 300.0, "kg", "Raw Ingredient", "Cold Room B"));
        materials.add(new Material("MAT-04", "Mustard Seed", 1500.0, 400.0, "kg", "Raw Ingredient", "Warehouse Dry 2"));
        materials.add(new Material("MAT-05", "PET Bottles 250ml", 200.0, 1000.0, "pcs", "Packaging", "Packaging Zone")); // Low stock!
        materials.add(new Material("MAT-06", "Bottle Caps", 8000.0, 2000.0, "pcs", "Packaging", "Packaging Zone"));
        FileHelper.writeList("materials.bin", materials);

        // 4. machines.bin
        ArrayList<Machine> machines = new ArrayList<Machine>();
        machines.add(new Machine("M-01", "Washing Station 1", "Running", "Line 1", "15-12-2026", 2.5, "Water valve jammed"));
        machines.add(new Machine("M-02", "Industrial Mixing Tank", "Available", "Line 1", "20-12-2026", 0.0, "None"));
        machines.add(new Machine("M-03", "Cooker & Pasteurizer", "Faulty", "Line 2", "01-12-2026", 8.0, "Heating element failure"));
        machines.add(new Machine("M-04", "Bottling & Filling Unit", "Under Maintenance", "Line 1", "05-12-2026", 5.0, "Nozzle calibration"));
        machines.add(new Machine("M-05", "Automated Labeling Machine", "Running", "Line 1", "18-12-2026", 1.0, "Belt tension adjustment"));
        FileHelper.writeList("machines.bin", machines);

        // 5. batches.bin
        ArrayList<Batch> batches = new ArrayList<Batch>();
        Batch b1 = new Batch("BT-2026-0001", "PLN-101", "Mango Juice 250ml", 2000, 1950, "Running", "Morning", "100003", "25-11-2026");
        Batch b2 = new Batch("BT-2026-0002", "PLN-102", "Tomato Ketchup 500g", 1500, 1480, "Awaiting QC", "Morning", "100003", "26-11-2026");
        Batch b3 = new Batch("BT-2026-0003", "PLN-103", "Mustard Oil 1L", 1000, 980, "Inspected - Pending Tests", "Evening", "100003", "26-11-2026");
        Batch b4 = new Batch("BT-2026-0004", "PLN-104", "Mango Juice 250ml", 3000, 2920, "Tested - Pass", "Morning", "100003", "24-11-2026");
        Batch b5 = new Batch("BT-2026-0005", "PLN-105", "Tomato Ketchup 500g", 2500, 2300, "Tested - Fail", "Night", "100003", "24-11-2026");
        Batch b6 = new Batch("BT-2026-0006", "PLN-106", "Mango Juice 250ml", 1800, 1720, "QC Rejected", "Evening", "100003", "23-11-2026");
        b6.setRemarks("High acidity and foreign particle found in batch");
        batches.add(b1);
        batches.add(b2);
        batches.add(b3);
        batches.add(b4);
        batches.add(b5);
        batches.add(b6);
        FileHelper.writeList("batches.bin", batches);

        // 6. goodsReceipts.bin (for incoming raw material inspections)
        ArrayList<GoodsReceiptLine> grnLines = new ArrayList<GoodsReceiptLine>();
        grnLines.add(new GoodsReceiptLine("GRN-901", "L-01", "Mango Pulp", "Rajshahi Agro Ltd", "LOT-M201", 1000.0, "26-11-2026", "Pending Inspection", "15-05-2027", "Good"));
        grnLines.add(new GoodsReceiptLine("GRN-902", "L-02", "Sugar", "Desh Sugar Mills", "LOT-S305", 2000.0, "27-11-2026", "Pending Inspection", "20-11-2027", "Good"));
        grnLines.add(new GoodsReceiptLine("GRN-903", "L-01", "Tomato Paste", "Chittagong Farms", "LOT-T112", 500.0, "25-11-2026", "Awaiting Test", "30-08-2027", "Good"));
        FileHelper.writeList("goodsReceipts.bin", grnLines);

        // 7. plans.bin (for Plant Manager Goal 3)
        ArrayList<ProductionPlan> plans = new ArrayList<ProductionPlan>();
        plans.add(new ProductionPlan("PLN-201", "Mango Juice 250ml", 5000, "28-11-2026", "100003", "Pending Approval", "Mango Pulp 1000kg, Sugar 300kg", "Mixing Tank M-02, Filler M-04", 6, "8 Hours"));
        plans.add(new ProductionPlan("PLN-202", "Tomato Ketchup 500g", 3500, "29-11-2026", "100003", "Pending Approval", "Tomato Paste 700kg, Vinegar 100L", "Cooker M-03, Filler M-04", 4, "6 Hours"));
        FileHelper.writeList("plans.bin", plans);

        // 8. targets.bin (for Plant Manager Goal 2 & Goal 4)
        ArrayList<ProductionTarget> targets = new ArrayList<ProductionTarget>();
        targets.add(new ProductionTarget("TGT-01", "Mango Juice 250ml", "Daily", "27-11-2026", 4500, "100001", "Active"));
        targets.add(new ProductionTarget("TGT-02", "Tomato Ketchup 500g", "Daily", "27-11-2026", 3500, "100001", "Active"));
        targets.add(new ProductionTarget("TGT-03", "Mustard Oil 1L", "Weekly", "23-11-2026", 15000, "100001", "Active"));
        FileHelper.writeList("targets.bin", targets);

        // 9. incidents.bin (for Plant Manager Goal 6)
        ArrayList<Incident> incidents = new ArrayList<Incident>();
        incidents.add(new Incident("INC-101", "Machinery", "Cooker overheating beyond threshold", "Open", "Critical", "26-11-2026", "100003", "Production Floor Line 2", "M-03"));
        incidents.add(new Incident("INC-102", "Safety", "Ammonia leakage smell near chilling unit", "Open", "High", "27-11-2026", "100008", "Cold Storage Zone A", "None"));
        incidents.add(new Incident("INC-103", "Production", "Conveyor belt jam causing bottle breakage", "Under Review", "Medium", "25-11-2026", "100004", "Packaging Zone", "P-05"));
        FileHelper.writeList("incidents.bin", incidents);

        // 10. budget.bin (for Plant Manager Goal 7)
        ArrayList<Budget> budgets = new ArrayList<Budget>();
        budgets.add(new Budget("November 2026", 500000.0, 150000.0));
        budgets.add(new Budget("December 2026", 600000.0, 50000.0));
        FileHelper.writeList("budget.bin", budgets);

        // 11. requests.bin & purchaseOrders.bin (for Plant Manager Goal 7)
        ArrayList<ResourceRequest> requests = new ArrayList<ResourceRequest>();
        requests.add(new ResourceRequest("REQ-501", "Material", 85000.0, "Pending", "November 2026", "Emergency purchase of 2000kg Sugar", "100005"));
        requests.add(new ResourceRequest("REQ-502", "Maintenance", 45000.0, "Pending", "November 2026", "Replacement heating coils for Cooker M-03", "100007"));
        FileHelper.writeList("requests.bin", requests);

        ArrayList<PurchaseOrder> pos = new ArrayList<PurchaseOrder>();
        pos.add(new PurchaseOrder("PO-2026-001", "Rajshahi Agro Ltd", 120000.0, "Awaiting Approval", "November 2026", "26-11-2026", "30-11-2026", "Seasonal bulk pulp procurement"));
        FileHelper.writeList("purchaseOrders.bin", pos);

        // 12. notifications.bin
        ArrayList<Notification> notifs = new ArrayList<Notification>();
        notifs.add(new Notification("NOTIF-1", "Plant Manager", "100001", "Critical incident reported on Cooker M-03", "26-11-2026 10:30", false));
        notifs.add(new Notification("NOTIF-2", "Quality Control Officer", "100002", "Batch BT-2026-0002 is awaiting inspection", "26-11-2026 14:15", false));
        FileHelper.writeList("notifications.bin", notifs);

        // 13. Empty files to prevent missing file crashes
        FileHelper.writeList("rm_inspections.bin", new ArrayList<MaterialInspection>());
        FileHelper.writeList("rm_tests.bin", new ArrayList<MaterialTest>());
        FileHelper.writeList("batch_inspections.bin", new ArrayList<BatchInspection>());
        FileHelper.writeList("quality_tests.bin", new ArrayList<BatchTest>());
        FileHelper.writeList("qc_records.bin", new ArrayList<BatchQCDecision>());
        FileHelper.writeList("reprocess_requests.bin", new ArrayList<ReprocessingRequest>());
        FileHelper.writeList("reports.bin", new ArrayList<PlantReport>());
    }
}
