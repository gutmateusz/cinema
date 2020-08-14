package pl.gut.mateusz.repository.projection;

import java.time.Month;

public interface MoviePremiersStatistics {
    Month getDate();

    Integer getAmounts();
}
