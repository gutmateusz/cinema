package pl.gut.mateusz.repository.projection;

import java.math.BigDecimal;

public interface MoviePriceStatistics {
    Long getId();

    BigDecimal getPrice();
}
