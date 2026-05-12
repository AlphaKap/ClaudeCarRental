package gr.tuc.rentals.cli;

import gr.tuc.rentals.SystemClock;
import gr.tuc.rentals.managers.*;
import gr.tuc.rentals.model.contracts.Contract;
import gr.tuc.rentals.model.contracts.CarRental;
import gr.tuc.rentals.model.contracts.VanLease;
import gr.tuc.rentals.model.statements.Statement;
import gr.tuc.rentals.model.users.*;
import gr.tuc.rentals.model.vehicles.Vehicle;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class CLI {
    private static final String BANNER =
            "╔══════════════════════════════════════╗\n" +
            "║       TUC Rentals Inc.               ║\n" +
            "║   Vehicle Rental Management System   ║\n" +
            "╚══════════════════════════════════════╝";

    private final UserManager       userManager;
    private final VehicleManager    vehicleManager;
    private final ContractManager   contractManager;
    private final TransactionManager transactionManager;
    private final StatementManager  statementManager;
    private final RequestProcessor  requestProcessor;
    private final Scanner           scanner;

    public CLI(UserManager um, VehicleManager vm, ContractManager cm,
               TransactionManager tm, StatementManager sm, RequestProcessor rp) {
        this.userManager        = um;
        this.vehicleManager     = vm;
        this.contractManager    = cm;
        this.transactionManager = tm;
        this.statementManager   = sm;
        this.requestProcessor   = rp;
        this.scanner            = new Scanner(System.in, "UTF-8");
    }

    public void start() {
        System.out.println(BANNER);
        System.out.println("Current date: " + SystemClock.getCurrentDate());
        while (true) {
            User user = loginLoop();
            if (user == null) break;
            if (user instanceof Admin)      adminMenu((Admin) user);
            else if (user instanceof Individual) individualMenu((Individual) user);
            else if (user instanceof Company)    companyMenu((Company) user);
        }
        System.out.println("Goodbye!");
    }

    // ─── Login ───────────────────────────────────────────────────────────────

    private User loginLoop() {
        while (true) {
            System.out.println("\n─── Login ───");
            System.out.print("Username (or 'exit' to quit): ");
            String username = scanner.nextLine().trim();
            if ("exit".equalsIgnoreCase(username)) return null;
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            User user = userManager.authenticate(username, password);
            if (user != null) {
                System.out.println("Welcome, " + user.getName() + "! [" + user.getRole() + "]");
                return user;
            }
            System.out.println("Invalid credentials. Try again.");
        }
    }

    // ─── Individual Menu ──────────────────────────────────────────────────────

    private void individualMenu(Individual user) {
        while (true) {
            System.out.println("\n=== Customer Menu === [" + user.getName() + "]");
            System.out.println("1. Overview");
            System.out.println("2. Pay Balance");
            System.out.println("3. Transaction History");
            System.out.println("0. Logout");
            String choice = prompt("Choice");
            switch (choice) {
                case "1": showIndividualOverview(user);    break;
                case "2": payBalance(user);                break;
                case "3": showTransactionHistory(user);    break;
                case "0": return;
                default:  System.out.println("Invalid option.");
            }
        }
    }

    private void showIndividualOverview(Individual user) {
        System.out.println("\n── Overview: " + user.getName() + " ──");
        System.out.printf("Balance: %.2f EUR%n", user.getWallet().getBalance());
        List<Contract> contracts = contractManager.getActiveContractsForCustomer(user.getVat());
        System.out.println("Active & Upcoming Rentals:");
        if (contracts.isEmpty()) System.out.println("  (none)");
        else contracts.forEach(c -> System.out.println("  " + c));
    }

    private void payBalance(Customer user) {
        double balance = user.getWallet().getBalance();
        if (balance <= 0) {
            System.out.printf("No outstanding balance. Current: %.2f EUR%n", balance);
            return;
        }
        System.out.printf("Outstanding balance: %.2f EUR%n", balance);
        System.out.print("Enter amount to pay (or 'all'): ");
        String input = scanner.nextLine().trim();
        double amount;
        if ("all".equalsIgnoreCase(input)) amount = balance;
        else {
            try { amount = Double.parseDouble(input); }
            catch (NumberFormatException e) { System.out.println("Invalid amount."); return; }
        }
        if (amount <= 0) { System.out.println("Amount must be positive."); return; }
        if (amount > balance) amount = balance;
        transactionManager.creditPayment(user, amount, "PAY-" + System.currentTimeMillis());
        System.out.printf("Payment of %.2f EUR applied. New balance: %.2f EUR%n",
                amount, user.getWallet().getBalance());
    }

    private void showTransactionHistory(Customer user) {
        System.out.println("\n── Transaction History: " + user.getName() + " ──");
        List<Statement> stmts = statementManager.getStatements(user.getVat());
        if (stmts.isEmpty()) System.out.println("  (no transactions)");
        else stmts.forEach(s -> System.out.println("  " + s));
    }

    // ─── Company Menu ─────────────────────────────────────────────────────────

    private void companyMenu(Company user) {
        while (true) {
            System.out.println("\n=== Company Menu === [" + user.getName() + "]");
            System.out.println("1. Overview");
            System.out.println("2. Pay Balance");
            System.out.println("3. Active Leasing Contracts");
            System.out.println("0. Logout");
            String choice = prompt("Choice");
            switch (choice) {
                case "1": showCompanyOverview(user);         break;
                case "2": payBalance(user);                  break;
                case "3": showActiveLeasingContracts(user);  break;
                case "0": return;
                default:  System.out.println("Invalid option.");
            }
        }
    }

    private void showCompanyOverview(Company user) {
        System.out.println("\n── Overview: " + user.getName() + " ──");
        System.out.printf("Balance: %.2f EUR%n", user.getWallet().getBalance());
        List<Contract> contracts = contractManager.getActiveContractsForCustomer(user.getVat());
        System.out.println("Active & Upcoming Leases:");
        if (contracts.isEmpty()) System.out.println("  (none)");
        else contracts.forEach(c -> System.out.println("  " + c));
    }

    private void showActiveLeasingContracts(Company user) {
        System.out.println("\n── Active Leasing Contracts: " + user.getName() + " ──");
        List<Contract> contracts = contractManager.getActiveContractsForCustomer(user.getVat());
        if (contracts.isEmpty()) System.out.println("  (none)");
        for (Contract c : contracts) {
            if (c instanceof VanLease) {
                VanLease lease = (VanLease) c;
                System.out.printf("  [%s] %s | %d months | %s → %s | Charged: %.2f EUR%n",
                        lease.getContractId(), lease.getVehicle().getLicensePlate(),
                        lease.getLeaseDuration(), lease.getStartDate(),
                        lease.getEstimatedEndDate(), lease.getChargedCost());
            }
        }
    }

    // ─── Admin Menu ───────────────────────────────────────────────────────────

    private void adminMenu(Admin user) {
        while (true) {
            System.out.println("\n=== Admin Menu === [" + user.getName() + "]");
            System.out.println("Current date: " + SystemClock.getCurrentDate());
            System.out.println("1. Vehicles (Show Fleet)");
            System.out.println("2. Customers");
            System.out.println("3. Simulate Time Passing");
            System.out.println("0. Logout");
            String choice = prompt("Choice");
            switch (choice) {
                case "1": showFleet();        break;
                case "2": customersMenu();    break;
                case "3": simulateTime();     break;
                case "0": return;
                default:  System.out.println("Invalid option.");
            }
        }
    }

    private void showFleet() {
        System.out.println("\n── Fleet ──");
        List<Vehicle> vehicles = vehicleManager.getAllVehicles();
        if (vehicles.isEmpty()) System.out.println("  (no vehicles)");
        else vehicles.forEach(v -> System.out.println("  " + v));
    }

    private void customersMenu() {
        while (true) {
            System.out.println("\n── Customers ──");
            System.out.println("1. List Customers");
            System.out.println("2. Show Balances");
            System.out.println("3. Show Wallet Statements");
            System.out.println("0. Back");
            String choice = prompt("Choice");
            switch (choice) {
                case "1": listCustomers();         break;
                case "2": showBalances();          break;
                case "3": showWalletStatements();  break;
                case "0": return;
                default:  System.out.println("Invalid option.");
            }
        }
    }

    private void listCustomers() {
        System.out.println("\n── Customer List ──");
        List<Customer> customers = userManager.getAllCustomers();
        if (customers.isEmpty()) System.out.println("  (none)");
        for (Customer c : customers) {
            System.out.printf("  [%s] %s | VAT: %s | Balance: %.2f EUR%n",
                    c.getRole(), c.getName(), c.getVat(), c.getWallet().getBalance());
        }
    }

    private void showBalances() {
        System.out.println("\n── Customer Balances ──");
        for (Customer c : userManager.getAllCustomers()) {
            System.out.printf("  %-20s  VAT: %-12s  Balance: %8.2f EUR%n",
                    c.getName(), c.getVat(), c.getWallet().getBalance());
        }
    }

    private void showWalletStatements() {
        System.out.print("Enter customer VAT (or 'all'): ");
        String input = scanner.nextLine().trim();
        if ("all".equalsIgnoreCase(input)) {
            for (Customer c : userManager.getAllCustomers()) printStatements(c);
        } else {
            Customer c = userManager.findByVat(input);
            if (c == null) { System.out.println("Customer not found."); return; }
            printStatements(c);
        }
    }

    private void printStatements(Customer c) {
        System.out.println("\n── Statements: " + c.getName() + " (VAT: " + c.getVat() + ") ──");
        List<Statement> stmts = statementManager.getStatements(c.getVat());
        if (stmts.isEmpty()) System.out.println("  (no transactions)");
        else stmts.forEach(s -> System.out.println("  " + s));
        System.out.printf("  Current balance: %.2f EUR%n", c.getWallet().getBalance());
    }

    private void simulateTime() {
        System.out.println("\nCurrent date: " + SystemClock.getCurrentDate());
        System.out.print("Simulate until date (YYYY-MM-DD): ");
        String input = scanner.nextLine().trim();
        LocalDate target;
        try {
            target = LocalDate.parse(input);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format."); return;
        }
        if (!target.isAfter(SystemClock.getCurrentDate())) {
            System.out.println("Target date must be after current date."); return;
        }
        System.out.println("Simulating from " + SystemClock.getCurrentDate() + " to " + target + "...");
        LocalDate day = SystemClock.getCurrentDate();
        while (!day.isAfter(target)) {
            SystemClock.setCurrentDate(day);
            System.out.println("\n[" + day + "] Processing...");
            contractManager.processMonthlyLeaseCharges(day);
            requestProcessor.processDay(day);
            day = day.plusDays(1);
        }
        SystemClock.setCurrentDate(target);
        System.out.println("\nSimulation complete. Current date: " + SystemClock.getCurrentDate());
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private String prompt(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }
}
