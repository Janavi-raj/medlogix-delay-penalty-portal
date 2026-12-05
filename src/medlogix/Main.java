package medlogix;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Main {
    private static final Path AUDIT_FILE = Paths.get("data/audit_trail.csv");
    private static final Path DEFAULT_CSV = Paths.get("data/deliveries.csv");

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        try {
            AuditTrail audit = new AuditTrail(AUDIT_FILE);
            audit.load();                                   // restore earlier runs
            System.out.println("Previously saved calculations: " + audit.all().size());

            while (true) {
                System.out.println();
                System.out.println("=== MedLogix Delay Penalty Portal ===");
                System.out.println("1. Add a delivery (type it in)");
                System.out.println("2. Load deliveries from CSV file");
                System.out.println("3. Show vendor payout report");
                System.out.println("4. Exit");
                System.out.print("Choose: ");
                if (!in.hasNextLine()) break;
                String choice = in.nextLine().trim();

                switch (choice) {
                    case "1": addTyped(in, audit); break;
                    case "2": loadCsv(in, audit);  break;
                    case "3": PayoutReport.print(audit.all()); break;
                    case "4": System.out.println("Goodbye."); return;
                    default:  System.out.println("Please enter 1, 2, 3 or 4.");
                }
            }
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    private static void addTyped(Scanner in, AuditTrail audit) throws IOException {
        System.out.print("Delivery ID: ");                                   String id = in.nextLine().trim();
        System.out.print("Vendor name: ");                                   String vendor = in.nextLine().trim();
        System.out.print("Scheduled time (yyyy-MM-dd HH:mm): ");             String sched = in.nextLine().trim();
        System.out.print("Actual time    (yyyy-MM-dd HH:mm): ");             String actual = in.nextLine().trim();
        System.out.print("Vendor payout: ");                                 String payout = in.nextLine().trim();

        DeliveryIngestor ing = new DeliveryIngestor();
        String error = ing.addTyped(id, vendor, sched, actual, payout, audit.processedIds());
        if (error != null) {
            System.out.println("Rejected: " + error);
            return;
        }
        processAndSave(ing, audit);
    }

    private static void loadCsv(Scanner in, AuditTrail audit) throws IOException {
        System.out.print("CSV path (press Enter for " + DEFAULT_CSV + "): ");
        String text = in.nextLine().trim();
        Path file = text.isEmpty() ? DEFAULT_CSV : Paths.get(text);

        DeliveryIngestor ing = new DeliveryIngestor();
        try {
            ing.load(file, audit.processedIds());
        } catch (NoSuchFileException e) {
            System.out.println("File not found: " + e.getFile());
            return;
        }
        processAndSave(ing, audit);
        System.out.println("Rejected rows: " + ing.rejected.size());
        for (String r : ing.rejected) System.out.println("  ! " + r);
    }

    private static void processAndSave(DeliveryIngestor ing, AuditTrail audit) throws IOException {
        PenaltyCalculator calc = new PenaltyCalculator();
        List<AuditRecord> fresh = new ArrayList<>();
        for (Delivery d : ing.valid) fresh.add(calc.calculate(d));
        audit.save(fresh);
        for (AuditRecord r : fresh) {
            System.out.println("Saved " + r.deliveryId + " | " + r.vendor
                    + " | " + (r.late ? "LATE" : "on time")
                    + " | gross " + r.gross + " | penalty " + r.penalty + " | net " + r.net);
        }
        System.out.println("New deliveries processed: " + fresh.size());
    }
}
