# Simulating Operations of a Food Processing Plant

**Course:** CSE213 (Object Oriented Programming in Java) - Autumn 2026  
**Institution:** Independent University, Bangladesh (IUB)  
**Group:** 47  

## Overview
This JavaFX application simulates the operational workflows of a food processing plant (e.g., PRAN Foods). It features role-based authentication, interactive dashboards, and binary file persistence (`.bin`) for complete offline state management.

### Implemented Roles & Modules
- **Shared Authentication:**
  - Login system with 6-digit user ID validation, 8–20 character password verification, and role-based routing.
  - Sign-out and session tracking.
- **User 1: Plant Manager (8 Goals):**
  1. Plant Overview & Active Alerts
  2. Setting Monthly Production Targets
  3. Reviewing & Approving Production Plans
  4. Monitoring Production Performance vs. Targets
  5. Generating Plant-Wide Summary Reports
  6. Logging & Tracking Major Incidents
  7. Managing Operational Resource Requests
  8. Monitoring Plant & Equipment Efficiency
- **User 2: Quality Control Officer (8 Goals):**
  1. Inspecting Incoming Raw Materials
  2. Recording Raw Material Quality Test Results
  3. Inspecting In-Process Production Batches
  4. Performing Laboratory Quality Tests
  5. Approving Quality-Compliant Batches
  6. Rejecting Substandard Batches
  7. Issuing Batch Reprocessing Requests
  8. Viewing & Exporting Quality History Records

## Tech Stack & Architecture
- **Language:** Java 21
- **UI Framework:** JavaFX 21 (FXML + SceneBuilder skeleton layout)
- **Build System:** Maven
- **Persistence:** Java Object Serialization (`ObjectInputStream` / `ObjectOutputStream` saving to `.bin` files)

## How to Run
1. Open the project in IntelliJ IDEA as a Maven project.
2. Run `com.group47.foodplant.App` (or execute `mvn javafx:run`).
3. Login credentials for testing:
   - **Plant Manager:** ID `100001` | Password `Pass1234`
   - **Quality Control Officer:** ID `100002` | Password `Pass1234`
