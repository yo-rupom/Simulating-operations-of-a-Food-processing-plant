package com.example.dummytest1.ashfak.common;

import com.example.dummytest1.ashfak.hr.AttendanceRecord;
import com.example.dummytest1.ashfak.hr.Department;
import com.example.dummytest1.ashfak.hr.Employee;
import com.example.dummytest1.ashfak.hr.LeaveRequest;
import com.example.dummytest1.ashfak.hr.PerformanceRecord;
import com.example.dummytest1.ashfak.hr.ShiftAssignment;
import com.example.dummytest1.ashfak.hr.ShiftTemplate;
import com.example.dummytest1.ashfak.supplychain.InventoryItem;
import com.example.dummytest1.ashfak.supplychain.MaterialLot;
import com.example.dummytest1.ashfak.supplychain.PurchaseOrder;
import com.example.dummytest1.ashfak.supplychain.PurchaseOrderLine;
import com.example.dummytest1.ashfak.supplychain.Supplier;
import com.example.dummytest1.ashfak.supplychain.WarehouseLocation;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Populates initial sample .bin files if they do not exist yet,
 * so every screen in User 5 and User 6 can be tested immediately.
 */
public class SampleDataGenerator {

    public static void initializeIfNeeded() {
        if (!FileHelper.fileExists("users.bin")) {
            ArrayList<UserAccount> users = new ArrayList<UserAccount>();
            users.add(new UserAccount("100001", "Fahad Ahmed", "Plant Manager", "Pass1234", "Active"));
            users.add(new UserAccount("100003", "Nafisa Haque", "Production Supervisor", "Pass1234", "Active"));
            users.add(new UserAccount("100004", "Karim Mia", "General Worker", "Pass1234", "Active"));
            users.add(new UserAccount("100005", "Ashfak Khan", "Supply Chain & Inventory Officer", "Pass1234", "Active"));
            users.add(new UserAccount("100006", "Ashfak HR", "HR Officer", "Pass1234", "Active"));
            users.add(new UserAccount("100007", "Waris Rahman", "Maintenance Technician", "Pass1234", "Active"));
            users.add(new UserAccount("100008", "Tariq Hasan", "Safety Officer", "Pass1234", "Active"));
            FileHelper.writeList("users.bin", users);
        }

        if (!FileHelper.fileExists("materials.bin")) {
            ArrayList<InventoryItem> materials = new ArrayList<InventoryItem>();

            InventoryItem sugar = new InventoryItem("RM-001", "Refined Sugar", "Sweeteners", "kg",
                    450.0, 50.0, 200.0, "Warehouse A - Rack 1", 90);
            sugar.getLots().add(new MaterialLot("LOT-SUG-01", LocalDate.now().plusDays(120), 200.0, 0.0));
            sugar.getLots().add(new MaterialLot("LOT-SUG-02", LocalDate.now().plusDays(210), 250.0, 50.0));

            InventoryItem mangoPulp = new InventoryItem("RM-002", "Mango Pulp", "Fruits", "kg",
                    80.0, 0.0, 150.0, "Cold Room 1", 45);
            mangoPulp.getLots().add(new MaterialLot("LOT-MNG-01", LocalDate.now().plusDays(60), 80.0, 0.0));

            InventoryItem flour = new InventoryItem("RM-003", "Wheat Flour", "Grains", "kg",
                    500.0, 0.0, 250.0, "Warehouse A - Rack 3", 60);
            flour.getLots().add(new MaterialLot("LOT-FLR-01", LocalDate.now().plusDays(140), 500.0, 0.0));

            InventoryItem foil = new InventoryItem("RM-004", "Packaging Foil Roll", "Packaging", "pcs",
                    40.0, 0.0, 100.0, "Warehouse B - Shelf 2", 180);
            foil.getLots().add(new MaterialLot("LOT-FOL-01", LocalDate.now().plusDays(365), 40.0, 0.0));

            InventoryItem citric = new InventoryItem("RM-005", "Citric Acid", "Additives", "kg",
                    65.0, 10.0, 30.0, "Dry Store - Bin 4", 120);
            citric.getLots().add(new MaterialLot("LOT-CIT-01", LocalDate.now().plusDays(240), 65.0, 10.0));

            materials.add(sugar);
            materials.add(mangoPulp);
            materials.add(flour);
            materials.add(foil);
            materials.add(citric);
            FileHelper.writeList("materials.bin", materials);
        }

        if (!FileHelper.fileExists("suppliers.bin")) {
            ArrayList<Supplier> suppliers = new ArrayList<Supplier>();
            suppliers.add(new Supplier("SUP-001", "Dhaka Agro Supplies", "Kamrul Islam", "01711223344",
                    "kamrul@dhakaagro.com", "Tejgaon, Dhaka", "Net-30", "Sweeteners, Fruits, Grains", "Active", 3));
            suppliers.add(new Supplier("SUP-002", "Bengal PackTech Ltd", "Sadia Rahman", "01812345678",
                    "sadia@bengalpack.com", "Gazipur Industrial Area", "Net-15", "Packaging", "Active", 4));
            suppliers.add(new Supplier("SUP-003", "Padma Food Additives", "Rashed Chowdhury", "01911998877",
                    "rashed@padmaadditives.com", "Narayanganj", "Cash", "Additives, Sweeteners", "Active", 2));
            FileHelper.writeList("suppliers.bin", suppliers);
        }

        if (!FileHelper.fileExists("purchaseOrders.bin")) {
            ArrayList<PurchaseOrder> orders = new ArrayList<PurchaseOrder>();

            ArrayList<PurchaseOrderLine> lines1 = new ArrayList<PurchaseOrderLine>();
            lines1.add(new PurchaseOrderLine("L1", "RM-002", "Mango Pulp", "kg", 300.0, 140.0));
            lines1.add(new PurchaseOrderLine("L2", "RM-001", "Refined Sugar", "kg", 200.0, 110.0));
            double sub1 = 300.0 * 140.0 + 200.0 * 110.0;
            double vat1 = sub1 * 0.05;
            PurchaseOrder po1 = new PurchaseOrder("PO-2026-0001", "SUP-001", "Dhaka Agro Supplies",
                    LocalDate.now().minusDays(4), LocalDate.now().plusDays(2), "Net-30",
                    "Urgent mango pulp restock", "Open", sub1, vat1, sub1 + vat1, "100005", lines1);

            ArrayList<PurchaseOrderLine> lines2 = new ArrayList<PurchaseOrderLine>();
            lines2.add(new PurchaseOrderLine("L1", "RM-004", "Packaging Foil Roll", "pcs", 150.0, 220.0));
            double sub2 = 150.0 * 220.0;
            double vat2 = sub2 * 0.05;
            PurchaseOrder po2 = new PurchaseOrder("PO-2026-0002", "SUP-002", "Bengal PackTech Ltd",
                    LocalDate.now().minusDays(7), LocalDate.now().minusDays(1), "Net-15",
                    "Foil roll order", "Open", sub2, vat2, sub2 + vat2, "100005", lines2);

            orders.add(po1);
            orders.add(po2);
            FileHelper.writeList("purchaseOrders.bin", orders);
        }

        if (!FileHelper.fileExists("products.bin")) {
            ArrayList<Product> products = new ArrayList<Product>();
            products.add(new Product("PRD-001", "Mango Juice 250ml", "packs", 180, "Ambient"));
            products.add(new Product("PRD-002", "Milk Toast Biscuit", "packs", 120, "Ambient"));
            products.add(new Product("PRD-003", "Chilled Yogurt Cup", "cups", 21, "Chilled"));
            FileHelper.writeList("products.bin", products);
        }

        if (!FileHelper.fileExists("recipes.bin")) {
            ArrayList<RecipeLine> recipes = new ArrayList<RecipeLine>();
            recipes.add(new RecipeLine("PRD-001", "RM-002", "Mango Pulp", 0.15, 0.05));
            recipes.add(new RecipeLine("PRD-001", "RM-001", "Refined Sugar", 0.08, 0.02));
            recipes.add(new RecipeLine("PRD-001", "RM-005", "Citric Acid", 0.01, 0.02));
            recipes.add(new RecipeLine("PRD-002", "RM-003", "Wheat Flour", 0.25, 0.03));
            recipes.add(new RecipeLine("PRD-002", "RM-001", "Refined Sugar", 0.10, 0.02));
            recipes.add(new RecipeLine("PRD-003", "RM-001", "Refined Sugar", 0.05, 0.02));
            FileHelper.writeList("recipes.bin", recipes);
        }

        if (!FileHelper.fileExists("batches.bin")) {
            ArrayList<Batch> batches = new ArrayList<Batch>();
            batches.add(new Batch("BT-2026-0001", "PRD-001", "Mango Juice 250ml", 400,
                    "Morning", "Created", "100003", "Nafisa Haque", LocalDate.now(), 0, LocalDate.now()));
            batches.add(new Batch("BT-2026-0002", "PRD-002", "Milk Toast Biscuit", 600,
                    "Evening", "Awaiting Materials", "100003", "Nafisa Haque", LocalDate.now(), 0, LocalDate.now()));
            batches.add(new Batch("BT-2026-0003", "PRD-001", "Mango Juice 250ml", 500,
                    "Morning", "QC Approved", "100003", "Nafisa Haque", LocalDate.now().minusDays(2), 485, LocalDate.now().minusDays(1)));
            FileHelper.writeList("batches.bin", batches);
        }

        if (!FileHelper.fileExists("qc_records.bin")) {
            ArrayList<QcRecord> qcRecords = new ArrayList<QcRecord>();
            qcRecords.add(new QcRecord("QC-2026-0001", "BT-2026-0003", "QC Approved", 485,
                    "100002", LocalDate.now().minusDays(1), "All parameters passed"));
            FileHelper.writeList("qc_records.bin", qcRecords);
        }

        if (!FileHelper.fileExists("warehouses.bin")) {
            ArrayList<WarehouseLocation> locations = new ArrayList<WarehouseLocation>();
            locations.add(new WarehouseLocation("Zone A", "Ambient", 5000, 1200));
            locations.add(new WarehouseLocation("Zone B", "Ambient", 4000, 800));
            locations.add(new WarehouseLocation("Cold Room", "Chilled", 2000, 400));
            locations.add(new WarehouseLocation("Freezer Bay", "Frozen", 1500, 200));
            FileHelper.writeList("warehouses.bin", locations);
        }

        if (!FileHelper.fileExists("departments.bin")) {
            ArrayList<Department> departments = new ArrayList<Department>();
            departments.add(new Department("D-01", "Production", 40, 2, 2, 1, "100003",
                    "Production Supervisor,General Worker,Line Operator"));
            departments.add(new Department("D-02", "Quality Control", 15, 1, 1, 1, "",
                    "Quality Control Officer,Lab Analyst"));
            departments.add(new Department("D-03", "Supply Chain", 15, 1, 1, 0, "100005",
                    "Supply Chain & Inventory Officer,Store Assistant"));
            departments.add(new Department("D-04", "HR", 10, 1, 0, 0, "100006",
                    "HR Officer,HR Executive"));
            departments.add(new Department("D-05", "Maintenance", 15, 1, 1, 1, "100007",
                    "Maintenance Technician"));
            departments.add(new Department("D-06", "Safety", 10, 1, 1, 0, "100008",
                    "Safety Officer"));
            FileHelper.writeList("departments.bin", departments);
        }

        if (!FileHelper.fileExists("shifts.bin")) {
            ArrayList<ShiftTemplate> shifts = new ArrayList<ShiftTemplate>();
            shifts.add(new ShiftTemplate("SH-M", "Morning", "06:00", "14:00", 8));
            shifts.add(new ShiftTemplate("SH-E", "Evening", "14:00", "22:00", 8));
            shifts.add(new ShiftTemplate("SH-N", "Night", "22:00", "06:00", 8));
            FileHelper.writeList("shifts.bin", shifts);
        }

        if (!FileHelper.fileExists("employees.bin")) {
            ArrayList<Employee> employees = new ArrayList<Employee>();
            employees.add(new Employee("100003", "Nafisa Haque", "19951234567890123", "01710000003",
                    "nafisa@pranfoods.com", "Narsingdi", "Female", "Production", "Production Supervisor",
                    "Permanent", "Morning", LocalDate.of(2023, 3, 15), null, "Active", 14, 10, 7));
            employees.add(new Employee("100004", "Karim Mia", "1998123456", "01710000004",
                    "karim@pranfoods.com", "Gazipur", "Male", "Production", "General Worker",
                    "Permanent", "Morning", LocalDate.of(2024, 1, 10), null, "Active", 14, 10, 7));
            employees.add(new Employee("100005", "Ashfak Khan", "1997123456", "01710000005",
                    "ashfak@pranfoods.com", "Dhaka", "Male", "Supply Chain", "Supply Chain & Inventory Officer",
                    "Permanent", "Morning", LocalDate.of(2023, 6, 1), null, "Active", 14, 10, 7));
            employees.add(new Employee("100006", "Ashfak HR", "1996123456", "01710000006",
                    "hr@pranfoods.com", "Dhaka", "Male", "HR", "HR Officer",
                    "Permanent", "Morning", LocalDate.of(2022, 11, 5), null, "Active", 14, 10, 7));
            employees.add(new Employee("100007", "Waris Rahman", "1994123456", "01710000007",
                    "waris@pranfoods.com", "Tongi", "Male", "Maintenance", "Maintenance Technician",
                    "Permanent", "Evening", LocalDate.of(2024, 5, 20), null, "Active", 12, 8, 5));
            employees.add(new Employee("100008", "Tariq Hasan", "1993123456", "01710000008",
                    "tariq@pranfoods.com", "Uttara, Dhaka", "Male", "Safety", "Safety Officer",
                    "Contract", "Morning", LocalDate.of(2025, 2, 1), null, "Active", 10, 8, 5));
            FileHelper.writeList("employees.bin", employees);
        }

        if (!FileHelper.fileExists("shiftAssignments.bin")) {
            ArrayList<ShiftAssignment> assigns = new ArrayList<ShiftAssignment>();
            LocalDate today = LocalDate.now();
            assigns.add(new ShiftAssignment("SA-001", "100003", "Nafisa Haque", "Production", today,
                    "Morning", "06:00", "14:00", 8, "Scheduled", false, "100006"));
            assigns.add(new ShiftAssignment("SA-002", "100004", "Karim Mia", "Production", today,
                    "Morning", "06:00", "14:00", 8, "Scheduled", false, "100006"));
            assigns.add(new ShiftAssignment("SA-003", "100005", "Ashfak Khan", "Supply Chain", today,
                    "Morning", "06:00", "14:00", 8, "Scheduled", false, "100006"));
            assigns.add(new ShiftAssignment("SA-004", "100007", "Waris Rahman", "Maintenance", today,
                    "Evening", "14:00", "22:00", 8, "Scheduled", false, "100006"));
            FileHelper.writeList("shiftAssignments.bin", assigns);
        }

        if (!FileHelper.fileExists("leaveRequests.bin")) {
            ArrayList<LeaveRequest> leaves = new ArrayList<LeaveRequest>();
            leaves.add(new LeaveRequest("LR-001", "100004", "Karim Mia", "Production", "Casual",
                    LocalDate.now().plusDays(2), LocalDate.now().plusDays(3), 2,
                    "Family function at village home", LocalDate.now().minusDays(1), "Pending", "", ""));
            leaves.add(new LeaveRequest("LR-002", "100007", "Waris Rahman", "Maintenance", "Sick",
                    LocalDate.now().plusDays(1), LocalDate.now().plusDays(1), 1,
                    "Doctor appointment", LocalDate.now(), "Pending", "", ""));
            FileHelper.writeList("leaveRequests.bin", leaves);
        }

        if (!FileHelper.fileExists("attendance.bin")) {
            ArrayList<AttendanceRecord> records = new ArrayList<AttendanceRecord>();
            records.add(new AttendanceRecord("ATT-001", "100004", "Karim Mia", "Production",
                    LocalDate.now().minusDays(2), "Morning", "Present", "06:02", "14:15",
                    8.2, 0.2, false, "On time", ""));
            records.add(new AttendanceRecord("ATT-002", "100004", "Karim Mia", "Production",
                    LocalDate.now().minusDays(1), "Morning", "Late", "06:20", "14:00",
                    7.7, 0.0, false, "Traffic delay", ""));
            records.add(new AttendanceRecord("ATT-003", "100007", "Waris Rahman", "Maintenance",
                    LocalDate.now().minusDays(1), "Evening", "Present", "14:00", "22:30",
                    8.5, 0.5, false, "Completed repair", ""));
            FileHelper.writeList("attendance.bin", records);
        }

        if (!FileHelper.fileExists("performance.bin")) {
            ArrayList<PerformanceRecord> perf = new ArrayList<PerformanceRecord>();
            double overall = PerformanceRecord.calculateOverall(4, 4, 4.5, 4, 5, 4);
            perf.add(new PerformanceRecord("PERF-001", "100004", "Karim Mia", "Production",
                    "Q3 2026", 4, 4, 4.5, 4, 5, 4, overall,
                    PerformanceRecord.calculateGrade(overall),
                    "Consistent machine operation", "Improve speed on packaging",
                    false, "100006", LocalDate.now().minusDays(10)));
            FileHelper.writeList("performance.bin", perf);
        }
    }
}
