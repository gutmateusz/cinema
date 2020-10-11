package pl.gut.mateusz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.domain.enums.PriceType;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

public interface PriceRepository extends JpaRepository<Price, Long> {

    Optional<Price> findByIdAndDeleted(Long id, boolean deleted);

    Optional<Price> findByPricePlnAndPriceValueAndTypeAndCurrency(BigDecimal pricePln, BigDecimal priceValue,
                                                                  PriceType type, ForeignCurrency currency);



    Set<Price> findAllByIdAndDeleted(Long id, boolean deleted);
}
