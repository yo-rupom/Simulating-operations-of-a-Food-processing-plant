package com.pranfoods.plant.util;

import com.pranfoods.plant.model.Area;
import com.pranfoods.plant.model.EmergencyEquipment;
import com.pranfoods.plant.model.Employee;
import com.pranfoods.plant.model.Hazard;
import com.pranfoods.plant.model.Machine;
import com.pranfoods.plant.model.MaintenanceRequest;
import com.pranfoods.plant.model.MaintenanceSchedule;
import com.pranfoods.plant.model.MaintenanceTechnician;
import com.pranfoods.plant.model.PartUsage;
import com.pranfoods.plant.model.PpeItem;
import com.pranfoods.plant.model.ProductionSchedule;
import com.pranfoods.plant.model.RepairRecord;
import com.pranfoods.plant.model.SafetyIncident;
import com.pranfoods.plant.model.SafetyInspection;
import com.pranfoods.plant.model.SafetyOfficer;
import com.pranfoods.plant.model.SparePart;
import com.pranfoods.plant.model.TrainingSession;
import com.pranfoods.plant.model.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Populates initial binary files with sample Pran Foods data if files do not exist yet.
 */
public class DummyDataGenerator {

    public static void initializeIfEmpty() {
        LocalDate today = LocalDate.now();

        if (!BinaryFileHelper.fileHasData("users.bin") || !BinaryFileHelper.fileHasData("employees.bin")) {
            ArrayList<User> users = new ArrayList<User>();
            ArrayList<Employee> employees = new ArrayList<Employee>();

            MaintenanceTechnician tech1 = new MaintenanceTechnician(
                    "700001", "Maint123", "Md. Waris Rahman",
                    "Maintenance", "Juice Line", "Senior Technician", "01711000001", true);
            MaintenanceTechnician tech2 = new MaintenanceTechnician(
                    "700002", "Maint123", "Tariqul Islam",
                    "Maintenance", "Packaging", "Maintenance Technician", "01711000002", true);
            SafetyOfficer safety1 = new SafetyOfficer(
                    "800001", "Safety123", "Md. Waris Rahman",
                    "Safety", "Plant Safety", "Safety Officer", "01711000003", true);

            Employee pm = new Employee("100001", "Plant123", "Khandaker Fahad",
                    "Plant Manager", "Management", "Admin", "Plant Manager", "01711000004", true);
            Employee sup = new Employee("300001", "Super123", "Nafisa Haque",
                    "Production Supervisor", "Production", "Production Floor", "Production Supervisor", "01711000005", true);
            Employee w1 = new Employee("400001", "Work1234", "Rahim Uddin",
                    "General Worker", "Production", "Washing", "General Worker", "01711000006", true);
            Employee w2 = new Employee("400002", "Work1234", "Karim Mia",
                    "General Worker", "Production", "Mixing", "General Worker", "01711000007", true);
            Employee w3 = new Employee("400003", "Work1234", "Salma Akter",
                    "General Worker", "Packaging", "Carton Line", "General Worker", "01711000008", true);
            Employee w4 = new Employee("400004", "Work1234", "Jamal Hossain",
                    "General Worker", "Warehouse", "Loading Dock", "General Worker", "01711000009", true);
            Employee w5 = new Employee("400005", "Work1234", "Nasrin Sultana",
                    "Quality Control Officer", "QC", "Quality Lab", "QC Assistant", "01711000010", true);

            users.add(tech1);
            users.add(tech2);
            users.add(safety1);
            users.add(pm);
            users.add(sup);
            users.add(w1);
            users.add(w2);
            users.add(w3);
            users.add(w4);
            users.add(w5);

            for (User u : users) {
                if (u instanceof Employee) {
                    employees.add((Employee) u);
                }
            }

            BinaryFileHelper.writeList("users.bin", users);
            BinaryFileHelper.writeList("employees.bin", employees);
        }

        if (!BinaryFileHelper.fileHasData("areas.bin")) {
            ArrayList<Area> areas = new ArrayList<Area>();
            areas.add(new Area("AR-001", "Production Floor"));
            areas.add(new Area("AR-002", "Cold Storage"));
            areas.add(new Area("AR-003", "Packaging"));
            areas.add(new Area("AR-004", "Boiler Room"));
            areas.add(new Area("AR-005", "Warehouse"));
            areas.add(new Area("AR-006", "Loading Dock"));
            BinaryFileHelper.writeList("areas.bin", areas);
        }

        if (!BinaryFileHelper.fileHasData("machines.bin")) {
            ArrayList<Machine> machines = new ArrayList<Machine>();
            machines.add(new Machine("M-01", "Mango Pulper Unit", "Line A", "Production Floor",
                    "Running", "Capacity 2000 kg/hr, 15 HP Stainless Steel",
                    today.minusYears(3), today.minusDays(40), today.minusDays(5)));
            machines.add(new Machine("M-02", "Juice Pasteurizer", "Line A", "Production Floor",
                    "Running", "Plate Heat Exchanger 95C, 3000 L/hr",
                    today.minusYears(2), today.minusDays(20), today.plusDays(10)));
            machines.add(new Machine("M-03", "PET Bottle Filler", "Line B", "Packaging",
                    "Under Maintenance", "Rotary 24-Head Filler, 6000 bottles/hr",
                    today.minusYears(2), today.minusDays(60), today.plusDays(15)));
            machines.add(new Machine("M-04", "Biscuit Tunnel Oven", "Line C", "Production Floor",
                    "Faulty", "Gas-fired 30m Tunnel Oven, 220C",
                    today.minusYears(4), today.minusDays(50), today.minusDays(2)));
            machines.add(new Machine("M-05", "Cold Room Chiller", "Utility", "Cold Storage",
                    "Idle", "Ammonia Compressor 50 TR, -5C to 4C",
                    today.minusYears(1), today.minusDays(15), today.plusDays(25)));
            machines.add(new Machine("M-06", "Automatic Carton Sealer", "Line B", "Packaging",
                    "Idle", "Top & Bottom Tape Sealer, 30 cartons/min",
                    today.minusYears(1), today.minusDays(10), today.plusDays(35)));
            BinaryFileHelper.writeList("machines.bin", machines);
        }

        if (!BinaryFileHelper.fileHasData("production_schedule.bin")) {
            ArrayList<ProductionSchedule> prodSchedules = new ArrayList<ProductionSchedule>();
            prodSchedules.add(new ProductionSchedule("PS-001", "Line A", today.plusDays(1),
                    "09:00 - 11:00", "BT-2026-0101", "Scheduled"));
            prodSchedules.add(new ProductionSchedule("PS-002", "Line B", today.plusDays(2),
                    "14:00 - 16:00", "BT-2026-0102", "Scheduled"));
            BinaryFileHelper.writeList("production_schedule.bin", prodSchedules);
        }

        if (!BinaryFileHelper.fileHasData("spare_parts.bin")) {
            ArrayList<SparePart> parts = new ArrayList<SparePart>();
            parts.add(new SparePart("SP-001", "Conveyor Drive Belt", "M-06", 12, 4, 850.0, today.minusDays(5)));
            parts.add(new SparePart("SP-002", "Stainless Ball Bearing", "M-01", 3, 5, 420.0, today.minusDays(12)));
            parts.add(new SparePart("SP-003", "Filling Nozzle Seal Kit", "M-03", 18, 6, 300.0, today.minusDays(3)));
            parts.add(new SparePart("SP-004", "Gas Burner Igniter", "M-04", 4, 2, 2400.0, today.minusDays(8)));
            parts.add(new SparePart("SP-005", "Temperature Sensor PT100", "M-02", 7, 3, 1500.0, today.minusDays(4)));
            BinaryFileHelper.writeList("spare_parts.bin", parts);
        }

        if (!BinaryFileHelper.fileHasData("maintenance_requests.bin")) {
            ArrayList<MaintenanceRequest> requests = new ArrayList<MaintenanceRequest>();
            requests.add(new MaintenanceRequest("MR-001", "M-04",
                    "Oven burner fails to ignite automatically during morning startup",
                    "Critical", "Pending", today.minusDays(1), "300001", "Urgent check needed"));
            requests.add(new MaintenanceRequest("MR-002", "M-03",
                    "Filling valve 4 leaking juice droplets during bottle sealing",
                    "High", "In Progress", today.minusDays(2), "700001", "Replacing seal kit"));
            requests.add(new MaintenanceRequest("MR-003", "M-01",
                    "Unusual belt vibration noise noticed near main drive pulley",
                    "Medium", "Completed", today.minusDays(7), "700001", "Belt tension adjusted"));
            BinaryFileHelper.writeList("maintenance_requests.bin", requests);
        }

        if (!BinaryFileHelper.fileHasData("repair_records.bin")) {
            ArrayList<RepairRecord> repairs = new ArrayList<RepairRecord>();
            ArrayList<PartUsage> used = new ArrayList<PartUsage>();
            used.add(new PartUsage("SP-002", "Stainless Ball Bearing", 1));
            repairs.add(new RepairRecord("RP-001", "MR-003", "M-01",
                    "Replaced worn pulley bearing and realigned drive belt",
                    used, 650.0, today.minusDays(6), "700001", "Tested 30 mins without vibration"));
            BinaryFileHelper.writeList("repair_records.bin", repairs);
        }

        if (!BinaryFileHelper.fileHasData("maintenance_schedule.bin")) {
            ArrayList<MaintenanceSchedule> schedules = new ArrayList<MaintenanceSchedule>();
            schedules.add(new MaintenanceSchedule("MS-001", "M-02", "Preventive",
                    today.plusDays(3), "11:00 - 13:00", "Descale pasteurizer plates",
                    "Scheduled", "700001"));
            schedules.add(new MaintenanceSchedule("MS-002", "M-05", "Calibration",
                    today.minusDays(15), "09:00 - 11:00", "Calibrated thermostat probe",
                    "Completed", "700001"));
            BinaryFileHelper.writeList("maintenance_schedule.bin", schedules);
        }

        if (!BinaryFileHelper.fileHasData("safety_inspections.bin")) {
            ArrayList<SafetyInspection> inspections = new ArrayList<SafetyInspection>();
            inspections.add(new SafetyInspection("SI-001", today.minusDays(5), "Production Floor",
                    "Pass", "All walkways clear and hygiene checks satisfied.", "800001", "Md. Waris Rahman"));
            inspections.add(new SafetyInspection("SI-002", today.minusDays(2), "Boiler Room",
                    "Minor Issues", "Pressure gauge glass dusty; needs cleaning.", "800001", "Md. Waris Rahman"));
            inspections.add(new SafetyInspection("SI-003", today.minusDays(45), "Raw Material Storage",
                    "Fail", "Blocked emergency exit near conveyor unit.", "800001", "Md. Waris Rahman"));
            BinaryFileHelper.writeList("safety_inspections.bin", inspections);
        }

        if (!BinaryFileHelper.fileHasData("hazards.bin")) {
            ArrayList<Hazard> hazards = new ArrayList<Hazard>();
            hazards.add(new Hazard("HZ-001", "Slippery Floor", "Packaging", "Medium",
                    "Water condensation pooling near bottle rinsing outlet.",
                    "Open", today.minusDays(3), LocalTime.of(10, 30), "800001"));
            hazards.add(new Hazard("HZ-002", "Missing Machine Guard", "Production Floor", "High",
                    "Side belt guard loose on Mango Pulper conveyor.",
                    "Under Review", today.minusDays(1), LocalTime.of(14, 15), "800001"));
            BinaryFileHelper.writeList("hazards.bin", hazards);
        }

        if (!BinaryFileHelper.fileHasData("incidents.bin")) {
            ArrayList<SafetyIncident> incidents = new ArrayList<SafetyIncident>();
            incidents.add(new SafetyIncident("SIN-001", "Near Miss", "400001",
                    "Rahim Uddin", "Washing", "Production Floor", today.minusDays(10),
                    "11:20", "Low", false,
                    "Worker slipped slightly near wet floor drain without falling.",
                    "Placed wet floor warning cone immediately.", "800001"));
            BinaryFileHelper.writeList("incidents.bin", incidents);
        }

        if (!BinaryFileHelper.fileHasData("ppe.bin")) {
            ArrayList<PpeItem> ppeList = new ArrayList<PpeItem>();
            ppeList.add(new PpeItem("PPE-001", "Food Grade Gloves", "M", 45, 20, today.minusDays(3)));
            ppeList.add(new PpeItem("PPE-002", "Hairnet", "Free Size", 15, 25, today.minusDays(4)));
            ppeList.add(new PpeItem("PPE-003", "Safety Boots", "42", 10, 5, today.minusDays(7)));
            ppeList.add(new PpeItem("PPE-004", "Face Mask", "Free Size", 60, 30, today.minusDays(2)));
            ppeList.add(new PpeItem("PPE-005", "Safety Helmet", "L", 8, 5, today.minusDays(6)));
            BinaryFileHelper.writeList("ppe.bin", ppeList);
        }

        if (!BinaryFileHelper.fileHasData("training_schedule.bin")) {
            ArrayList<TrainingSession> trainings = new ArrayList<TrainingSession>();
            ArrayList<String> participants = new ArrayList<String>();
            participants.add("400001");
            participants.add("400002");
            trainings.add(new TrainingSession("TR-001", "Food Hygiene", today.plusDays(4),
                    "10:00 - 12:00", "Training Room B", participants, "Scheduled", "800001"));
            BinaryFileHelper.writeList("training_schedule.bin", trainings);
        }

        if (!BinaryFileHelper.fileHasData("emergency_equipment.bin")) {
            ArrayList<EmergencyEquipment> eqList = new ArrayList<EmergencyEquipment>();
            eqList.add(new EmergencyEquipment("EQ-001", "CO2 Fire Extinguisher", "Boiler Room",
                    today.plusMonths(6), today.minusDays(10), "OK", "Gauge in green zone", "800001"));
            eqList.add(new EmergencyEquipment("EQ-002", "First-Aid Kit", "Production Floor",
                    today.plusDays(18), today.minusDays(20), "OK", "Expiring bandages soon", "800001"));
            eqList.add(new EmergencyEquipment("EQ-003", "Eyewash Station", "Cold Storage",
                    today.plusMonths(9), today.minusDays(5), "Needs Repair", "Low water pressure", "800001"));
            eqList.add(new EmergencyEquipment("EQ-004", "Foam Fire Extinguisher", "Warehouse",
                    today.minusDays(4), today.minusDays(35), "Expired", "Refill expired", "800001"));
            eqList.add(new EmergencyEquipment("EQ-005", "Emergency Exit Light", "Packaging",
                    today.plusMonths(12), today.minusDays(8), "OK", "Battery backup tested", "800001"));
            BinaryFileHelper.writeList("emergency_equipment.bin", eqList);
        }
    }
}
