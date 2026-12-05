package medlogix;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/** Feature (a) + (d): reads the CSV log and rejects bad rows without crashing. */
public class DeliveryIngestor {
    public static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public final List<Delivery> valid = new ArrayList<>();
    public final List<String> rejected = new ArrayList<>();

    /** Reads a whole CSV file. alreadyProcessed = delivery IDs saved in earlier runs. */
    public void load(Path csv, Set<String> alreadyProcessed) throws IOException {
        List<String> lines = Files.readAllLines(csv);
        Set<String> seen = new HashSet<>(alreadyProcessed);
        for (int i = 1; i < lines.size(); i++) {           // line 0 = header
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            processLine(i + 1, line, seen);
        }
    }

    /** Validates one record typed in by the user. Returns the rejection reason, or null if accepted. */
    public String addTyped(String id, String vendor, String sched, String actual,
                           String payout, Set<String> alreadyProcessed) {
        String line = String.join(",", id, vendor, sched, actual, payout);
        int before = rejected.size();
        processLine(0, line, new HashSet<>(alreadyProcessed));
        return rejected.size() > before ? rejected.get(rejected.size() - 1) : null;
    }

    /** Validates one CSV line; adds to valid or rejected. */
    private void processLine(int row, String line, Set<String> seen) {
        String[] c = line.split(",", -1);

        if (c.length != 5) { reject(row, line, "wrong number of columns (no commas inside values)"); return; }

        String id = c[0].trim(), vendor = c[1].trim();
        if (id.isEmpty())     { reject(row, line, "missing delivery ID"); return; }
        if (vendor.isEmpty()) { reject(row, line, "missing vendor");      return; }
        if (seen.contains(id)) { reject(row, line, "duplicate delivery ID " + id); return; }

        if (c[2].trim().isEmpty()) { reject(row, line, "missing scheduled timestamp"); return; }
        if (c[3].trim().isEmpty()) { reject(row, line, "missing actual timestamp");    return; }

        LocalDateTime sched, actual;
        try {
            sched  = LocalDateTime.parse(c[2].trim(), TS);
            actual = LocalDateTime.parse(c[3].trim(), TS);
        } catch (DateTimeParseException e) {
            reject(row, line, "invalid timestamp format (use yyyy-MM-dd HH:mm)");
            return;
        }

        BigDecimal payout;
        try {
            payout = new BigDecimal(c[4].trim());
        } catch (NumberFormatException e) {
            reject(row, line, "payout is not a number");
            return;
        }
        if (payout.signum() < 0) { reject(row, line, "negative payout value"); return; }

        seen.add(id);
        valid.add(new Delivery(id, vendor, sched, actual, payout));
    }

    private void reject(int row, String line, String reason) {
        rejected.add((row > 0 ? "Row " + row + ": " : "Typed entry: ") + reason + "  -> " + line);
    }
}
