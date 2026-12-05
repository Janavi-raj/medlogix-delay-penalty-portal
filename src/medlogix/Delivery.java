package medlogix;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One validated delivery record from the input log. */
public class Delivery {
    public final String id;
    public final String vendor;
    public final LocalDateTime scheduled;
    public final LocalDateTime actual;
    public final BigDecimal payout;

    public Delivery(String id, String vendor, LocalDateTime scheduled,
                    LocalDateTime actual, BigDecimal payout) {
        this.id = id;
        this.vendor = vendor;
        this.scheduled = scheduled;
        this.actual = actual;
        this.payout = payout;
    }
}
