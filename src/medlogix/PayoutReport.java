package medlogix;

import java.math.BigDecimal;
import java.util.*;

/** Feature (c) part 2: net payable per vendor + clear summary for the Operations Head. */
public class PayoutReport {

    public static void print(List<AuditRecord> records) {
        Map<String, int[]> counts = new TreeMap<>();            // [deliveries, late]
        Map<String, BigDecimal[]> money = new TreeMap<>();      // [gross, penalty, net]

        for (AuditRecord r : records) {
            counts.computeIfAbsent(r.vendor, k -> new int[2]);
            money.computeIfAbsent(r.vendor, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
            counts.get(r.vendor)[0]++;
            if (r.late) counts.get(r.vendor)[1]++;
            BigDecimal[] m = money.get(r.vendor);
            m[0] = m[0].add(r.gross);
            m[1] = m[1].add(r.penalty);
            m[2] = m[2].add(r.net);
        }

        String line = "=".repeat(92);
        System.out.println(line);
        System.out.println("  VANGUARD MEDLOGIX - VENDOR PAYOUT STATEMENT");
        System.out.println(line);
        System.out.printf("%-22s %10s %6s %14s %12s %14s%n",
                "Vendor", "Deliveries", "Late", "Gross (Rs)", "Penalty", "Net Payable");
        System.out.println("-".repeat(92));

        BigDecimal tg = BigDecimal.ZERO, tp = BigDecimal.ZERO, tn = BigDecimal.ZERO;
        int td = 0, tl = 0;
        for (String v : money.keySet()) {
            int[] c = counts.get(v);
            BigDecimal[] m = money.get(v);
            System.out.printf("%-22s %10d %6d %14s %12s %14s%n",
                    v, c[0], c[1], m[0].toPlainString(), m[1].toPlainString(), m[2].toPlainString());
            td += c[0]; tl += c[1];
            tg = tg.add(m[0]); tp = tp.add(m[1]); tn = tn.add(m[2]);
        }
        System.out.println("-".repeat(92));
        System.out.printf("%-22s %10d %6d %14s %12s %14s%n",
                "TOTAL", td, tl, tg.toPlainString(), tp.toPlainString(), tn.toPlainString());
        System.out.println(line);
    }
}
