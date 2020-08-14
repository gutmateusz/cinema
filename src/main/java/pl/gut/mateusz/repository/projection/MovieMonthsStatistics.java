package pl.gut.mateusz.repository.projection;

import java.time.Month;

public interface MovieMonthsStatistics {
    Month getMonth();

    Long getAmount();
}
