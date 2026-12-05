package medlogix;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Feature (b): flag late deliveries and apply the flat 5% penalty on that delivery's payout. */
public class PenaltyCalculator {
    private static final BigDecimal PENALTY_RATE = new BigDecimal("0.05");
    private static final DateTimeFormatter TS = DeliveryIngestor.TS;

    public AuditRecord calculate(Delivery d) {
        boolean late = d.actual.isAfter(d.scheduled);
        BigDecimal penalty = late
                ? d.payout.multiply(PENALTY_RATE).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2);
        BigDecimal gross = d.payout.setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = gross.subtract(penalty);

        return new AuditRecord(d.id, d.vendor, d.scheduled.format(TS), d.actual.format(TS),
                late, gross, penalty, net, LocalDateTime.now().format(TS));
    }
}
