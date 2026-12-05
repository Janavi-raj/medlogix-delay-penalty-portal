package medlogix;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.*;

/** Feature (c) part 1: every calculation is saved to a CSV so data survives a restart. */
public class AuditTrail {
    private static final String HEADER =
            "delivery_id,vendor,scheduled_time,actual_time,late,gross_payout,penalty,net_payout,processed_at";

    private final Path file;
    private final List<AuditRecord> records = new ArrayList<>();

    public AuditTrail(Path file) { this.file = file; }

    /** Load previously saved calculations (if the file exists). */
    public void load() throws IOException {
        if (!Files.exists(file)) return;
        List<String> lines = Files.readAllLines(file);
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) continue;
            String[] c = lines.get(i).split(",", -1);
            if (c.length != 9) continue;
            records.add(new AuditRecord(c[0], c[1], c[2], c[3], Boolean.parseBoolean(c[4]),
                    new BigDecimal(c[5]), new BigDecimal(c[6]), new BigDecimal(c[7]), c[8]));
        }
    }

    /** Append new records to disk and memory. */
    public void save(List<AuditRecord> newRecords) throws IOException {
        if (newRecords.isEmpty()) return;
        Files.createDirectories(file.getParent());
        StringBuilder sb = new StringBuilder();
        if (!Files.exists(file)) sb.append(HEADER).append(System.lineSeparator());
        for (AuditRecord r : newRecords) {
            sb.append(String.join(",", r.deliveryId, r.vendor, r.scheduled, r.actual,
                    String.valueOf(r.late), r.gross.toPlainString(), r.penalty.toPlainString(),
                    r.net.toPlainString(), r.processedAt)).append(System.lineSeparator());
        }
        Files.writeString(file, sb.toString(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        records.addAll(newRecords);
    }

    public List<AuditRecord> all() { return records; }

    public Set<String> processedIds() {
        Set<String> ids = new HashSet<>();
        for (AuditRecord r : records) ids.add(r.deliveryId);
        return ids;
    }
}
