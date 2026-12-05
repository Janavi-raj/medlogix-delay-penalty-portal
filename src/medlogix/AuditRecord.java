package medlogix;

import java.math.BigDecimal;

/** One saved calculation (a row in the audit trail). */
public class AuditRecord {
    public final String deliveryId;
    public final String vendor;
    public final String scheduled;
    public final String actual;
    public final boolean late;
    public final BigDecimal gross;
    public final BigDecimal penalty;
    public final BigDecimal net;
    public final String processedAt;

    public AuditRecord(String deliveryId, String vendor, String scheduled, String actual,
                       boolean late, BigDecimal gross, BigDecimal penalty,
                       BigDecimal net, String processedAt) {
        this.deliveryId = deliveryId;
        this.vendor = vendor;
        this.scheduled = scheduled;
        this.actual = actual;
        this.late = late;
        this.gross = gross;
        this.penalty = penalty;
        this.net = net;
        this.processedAt = processedAt;
    }
}
