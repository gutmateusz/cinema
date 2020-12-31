package pl.gut.mateusz.repository.projection;

import pl.gut.mateusz.domain.enums.Genre;

import java.math.BigDecimal;


public interface MovieGenreStatistics {
    Genre getGenre();

    BigDecimal getPrice();
}
