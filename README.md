# Murukku ERP — Order-to-Audit Management System
> **NIT Tiruchirappalli Internship Selection Submission — Centre for Digital Infrastructure**  
> **South Indian Snacks Manufacturer (Murukku & Savoury Products)**

A full-stack ERP linking **Sales → Order Approval → GST Invoicing → Dispatch → Payments → Inventory → BOM/Production → Costing → Accounting → Audit Reports** with PostgreSQL as the single source of truth.

---

## 🚀 Quick Start (Direct on Windows — No Docker Required)

Your local machine already has:
- **Java 21 & Maven**
- **Node.js (v24) & npm**
- **PostgreSQL 18** (running on port `5433` with user `postgres` / password `root`)
- Database **`murukku_erp`** is already created!

### Option A: One-Click Startup (Easiest)
Just double-click:
```cmd
start-all.bat
```
This automatically launches both the Spring Boot Backend and the React Frontend in separate windows!

---

### Option B: Run via Terminal

#### Terminal 1 — Start Backend
```powershell
cd c:\Users\DELL\OneDrive\Desktop\NIT\murukku-erp\backend
mvn spring-boot:run
```
*Backend will be live at: **http://localhost:8080***  
*Swagger UI docs: **http://localhost:8080/swagger-ui.html***  
*Actuator health: **http://localhost:8080/actuator/health***

#### Terminal 2 — Start Frontend
```powershell
cd c:\Users\DELL\OneDrive\Desktop\NIT\murukku-erp\frontend
npm run dev
```
*Frontend will be live at: **http://localhost:5173***

---

## 🔑 Login Credentials (Pre-seeded)

All accounts share the default development password: **`Test@1234`**

| Role | Username | Purpose / Permitted Modules |
|---|---|---|
| **Owner** | `owner` | Executive Dashboard, KPIs, Full Financial & Stock Visibility, User Management |
| **Factory Admin** | `factory_admin` | Order Review & Approval, Sequential GST Invoicing, Dispatch & Payment Allocation |
| **Salesman A** | `salesman_a` | Mobile-first orders for assigned customers (Retailer A - Tamil Nadu) |
| **Salesman B** | `salesman_b` | Mobile-first orders for assigned customers (Distributor B - Karnataka) |
| **Production Supervisor**| `supervisor` | Batch Formulation, Actual Consumption, Variance Analysis (>3% Flags) |
| **Accountant / Auditor** | `accountant` | Read-only Sales Register, Outward GST Summary, Stock Ledgers, POI Excel & CSV Export |

---

## 🧪 Running the Verification & Benchmark Tests

```powershell
cd c:\Users\DELL\OneDrive\Desktop\NIT\murukku-erp\backend

# 1. Run unit tests (Variance flags, GST intra/inter-state, Unit conversions)
mvn test "-Dtest=VarianceServiceTest,GstCalculationServiceTest,UnitConversionServiceTest"

# 2. Run the complete mandatory benchmark integration test (asserts all 11 exact values)
mvn test "-Dtest=BenchmarkScenarioIT"
```

### ✅ Benchmark Assertions Verified
- **Flour closing stock:** 120 kg
- **Oil closing stock:** 19.5 L
- **Pouches closing stock:** 306 pcs
- **Cartons closing stock:** 21 pcs
- **Finished goods after production:** 238 packets
- **Finished goods after Retailer A dispatch:** 88 packets
- **Production yield variance:** -6.0% (Flagged)
- **Oil consumption variance:** +5.0% (Flagged)
- **Flour & spice variance:** 0.0% (Not flagged)
- **Retailer A invoice total:** ₹7,875.00 (Taxable ₹7,500 + CGST ₹187.50 + SGST ₹187.50)
- **Retailer A outstanding:** ₹3,875.00 (after ₹4,000 NEFT payment)
- **Distributor B shortage:** 32 packets (120 ordered vs 88 available stock)

---

## 📁 Technical Architecture
- **Backend:** Java 21, Spring Boot 3.3.4, Spring Security + JJWT 0.12.6, Spring Data JPA, Flyway migrations (V001–V099), OpenPDF, Apache POI.
- **Frontend:** React 18, Vite, Tailwind CSS, Lucide React icons, Recharts data visualization.
- **Database:** PostgreSQL 18 with an append-only stock ledger (`inventory_transactions`), pessimistic locking (`PESSIMISTIC_WRITE`) for orders and gap-free sequential invoicing (`INV/2026-27/0001`).
