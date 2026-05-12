package gr.tuc.rentals.storage;

import gr.tuc.rentals.model.contracts.Contract;
import gr.tuc.rentals.model.enums.RequestStatus;
import gr.tuc.rentals.model.enums.VehicleCategory;
import gr.tuc.rentals.model.requests.*;
import gr.tuc.rentals.model.statements.Statement;
import gr.tuc.rentals.model.users.*;
import gr.tuc.rentals.model.vehicles.CommercialVan;
import gr.tuc.rentals.model.vehicles.PassengerCar;
import gr.tuc.rentals.model.vehicles.Vehicle;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StorageManager {
    private static final String BASE = "data";
    private static final String AGENTS_FILE    = BASE + "/agents/agents.csv";
    private static final String FLEET_FILE     = BASE + "/vehicles/fleet.csv";
    private static final String CONTRACTS_FILE = BASE + "/contracts/contracts.csv";

    // ─── Users ───────────────────────────────────────────────────────────────

    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        for (String line : readLines(AGENTS_FILE)) {
            String[] p = line.split(",", -1);
            if (p.length < 4) continue;
            String type = p[0].trim();
            String username = p[1].trim();
            String password = p[2].trim();
            String name     = p[3].trim();
            String vat      = p.length > 4 ? p[4].trim() : "";
            switch (type) {
                case "ADMIN":      users.add(new Admin(username, password, name)); break;
                case "INDIVIDUAL": users.add(new Individual(username, password, name, vat)); break;
                case "COMPANY":    users.add(new Company(username, password, name, vat)); break;
            }
        }
        return users;
    }

    public void saveUsers(List<User> users) {
        List<String> lines = new ArrayList<>();
        for (User u : users) lines.add(u.toCSV());
        writeLines(AGENTS_FILE, lines);
    }

    // ─── Vehicles ─────────────────────────────────────────────────────────────

    public List<Vehicle> loadVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        for (String line : readLines(FLEET_FILE)) {
            String[] p = line.split(",", -1);
            if (p.length < 4) continue;
            String type  = p[0].trim();
            String plate = p[1].trim();
            VehicleCategory cat = VehicleCategory.valueOf(p[2].trim());
            boolean avail = Boolean.parseBoolean(p[3].trim());
            if ("CAR".equals(type))  vehicles.add(new PassengerCar(plate, cat, avail));
            else if ("VAN".equals(type)) vehicles.add(new CommercialVan(plate, cat, avail));
        }
        return vehicles;
    }

    public void saveVehicles(List<Vehicle> vehicles) {
        List<String> lines = new ArrayList<>();
        for (Vehicle v : vehicles) lines.add(v.toCSV());
        writeLines(FLEET_FILE, lines);
    }

    // ─── Contracts ────────────────────────────────────────────────────────────

    public List<String[]> loadContractRaw() {
        List<String[]> rows = new ArrayList<>();
        for (String line : readLines(CONTRACTS_FILE)) {
            rows.add(line.split(",", -1));
        }
        return rows;
    }

    public void saveContracts(List<Contract> contracts) {
        List<String> lines = new ArrayList<>();
        for (Contract c : contracts) lines.add(c.toCSV());
        writeLines(CONTRACTS_FILE, lines);
    }

    // ─── Requests ─────────────────────────────────────────────────────────────

    public List<Request> loadPendingRequests(LocalDate date) {
        String path = BASE + "/requests/pending/" + date + ".csv";
        List<Request> requests = new ArrayList<>();
        for (String line : readLines(path)) {
            Request r = parseRequest(line);
            if (r != null) requests.add(r);
        }
        return requests;
    }

    public void saveProcessedRequests(LocalDate date, List<Request> processed) {
        String path = BASE + "/requests/processed/" + date + ".csv";
        List<String> lines = new ArrayList<>();
        for (Request r : processed) lines.add(r.toCSV());
        writeLines(path, lines);
    }

    public void saveFailedRequests(LocalDate date, List<Request> failed) {
        String path = BASE + "/requests/failed/" + date + ".csv";
        List<String> lines = new ArrayList<>();
        for (Request r : failed) lines.add(r.toCSV());
        writeLines(path, lines);
    }

    private Request parseRequest(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 3) return null;
        try {
            String type = p[0].trim();
            switch (type) {
                case "BOOKING": {
                    // BOOKING,reqId,ts,refId,vat,plate,startDate,endDate,leaseDuration,status
                    String reqId   = p[1].trim();
                    LocalDateTime ts = LocalDateTime.parse(p[2].trim());
                    String refId   = p[3].trim();
                    String vat     = p[4].trim();
                    String plate   = p[5].trim();
                    LocalDate start= LocalDate.parse(p[6].trim());
                    LocalDate end  = p[7].trim().isEmpty() ? null : LocalDate.parse(p[7].trim());
                    int dur        = Integer.parseInt(p[8].trim());
                    RentalBookingRequest r = new RentalBookingRequest(reqId, ts, refId, vat, plate, start, end, dur);
                    if (p.length > 9) r.setStatus(RequestStatus.valueOf(p[9].trim()));
                    return r;
                }
                case "CANCEL": {
                    // CANCEL,reqId,ts,refId,vat,status
                    String reqId = p[1].trim();
                    LocalDateTime ts = LocalDateTime.parse(p[2].trim());
                    String refId = p[3].trim();
                    String vat   = p[4].trim();
                    RentalCancelationRequest r = new RentalCancelationRequest(reqId, ts, refId, vat);
                    if (p.length > 5) r.setStatus(RequestStatus.valueOf(p[5].trim()));
                    return r;
                }
                case "RETURN": {
                    // RETURN,reqId,ts,refId,vat,plate,returnDate,status
                    String reqId  = p[1].trim();
                    LocalDateTime ts = LocalDateTime.parse(p[2].trim());
                    String refId  = p[3].trim();
                    String vat    = p[4].trim();
                    String plate  = p[5].trim();
                    LocalDate ret = LocalDate.parse(p[6].trim());
                    RentalReturnRequest r = new RentalReturnRequest(reqId, ts, refId, vat, plate, ret);
                    if (p.length > 7) r.setStatus(RequestStatus.valueOf(p[7].trim()));
                    return r;
                }
                case "FINE": {
                    // FINE,reqId,ts,noticeId,plate,noticeDate,fineAmount,status
                    String reqId  = p[1].trim();
                    LocalDateTime ts = LocalDateTime.parse(p[2].trim());
                    String noticeId = p[3].trim();
                    String plate  = p[4].trim();
                    LocalDate nd  = LocalDate.parse(p[5].trim());
                    double amount = Double.parseDouble(p[6].trim());
                    FinePaymentRequest r = new FinePaymentRequest(reqId, ts, noticeId, plate, nd, amount);
                    if (p.length > 7) r.setStatus(RequestStatus.valueOf(p[7].trim()));
                    return r;
                }
                case "PAYMENT": {
                    // PAYMENT,reqId,ts,refId,vat,amount,status
                    String reqId = p[1].trim();
                    LocalDateTime ts = LocalDateTime.parse(p[2].trim());
                    String refId = p[3].trim();
                    String vat   = p[4].trim();
                    double amt   = Double.parseDouble(p[5].trim());
                    CustomerPaymentRequest r = new CustomerPaymentRequest(reqId, ts, refId, vat, amt);
                    if (p.length > 6) r.setStatus(RequestStatus.valueOf(p[6].trim()));
                    return r;
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse request: " + line + " | " + e.getMessage());
        }
        return null;
    }

    // ─── Statements ───────────────────────────────────────────────────────────

    public List<Statement> loadStatements(String vat) {
        String path = BASE + "/statements/" + vat + ".csv";
        List<Statement> stmts = new ArrayList<>();
        for (String line : readLines(path)) {
            Statement s = parseStatement(line, vat);
            if (s != null) stmts.add(s);
        }
        return stmts;
    }

    public void appendStatement(Statement stmt) {
        String path = BASE + "/statements/" + stmt.getCustomerVat() + ".csv";
        appendLine(path, stmt.toCSV());
    }

    private Statement parseStatement(String line, String vat) {
        // statementId,timestamp,type,creator,amount,description,contractId,noticeId
        try {
            List<String> parts = splitCSV(line);
            if (parts.size() < 8) return null;
            String id   = parts.get(0).trim();
            LocalDateTime ts = LocalDateTime.parse(parts.get(1).trim());
            String type = parts.get(2).trim();
            String creator = parts.get(3).trim();
            double amount  = Double.parseDouble(parts.get(4).trim());
            String desc    = parts.get(5).trim();
            String contractId = parts.get(6).trim();
            String noticeId   = parts.get(7).trim();
            return new Statement(id, ts, type, creator, amount, desc, contractId, noticeId, vat);
        } catch (Exception e) {
            return null;
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private List<String> readLines(String path) {
        List<String> lines = new ArrayList<>();
        File f = new File(path);
        if (!f.exists()) return lines;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) lines.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading " + path + ": " + e.getMessage());
        }
        return lines;
    }

    private void writeLines(String path, List<String> lines) {
        ensureParentDir(path);
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(path), StandardCharsets.UTF_8))) {
            for (String line : lines) pw.println(line);
        } catch (IOException e) {
            System.err.println("Error writing " + path + ": " + e.getMessage());
        }
    }

    private void appendLine(String path, String line) {
        ensureParentDir(path);
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(path, true), StandardCharsets.UTF_8))) {
            pw.println(line);
        } catch (IOException e) {
            System.err.println("Error appending to " + path + ": " + e.getMessage());
        }
    }

    private void ensureParentDir(String path) {
        File f = new File(path);
        if (f.getParentFile() != null) f.getParentFile().mkdirs();
    }

    /** Simple CSV split that handles quoted fields */
    private List<String> splitCSV(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuote = false;
        for (char c : line.toCharArray()) {
            if (c == '"') { inQuote = !inQuote; }
            else if (c == ',' && !inQuote) { result.add(sb.toString()); sb.setLength(0); }
            else sb.append(c);
        }
        result.add(sb.toString());
        return result;
    }
}
