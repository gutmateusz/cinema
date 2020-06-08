package pl.gut.mateusz.service;

import javassist.NotFoundException;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;

import java.math.BigDecimal;
import java.util.Set;

public interface PriceService {

    Set<Price> getPrices(Long movieId, ForeignCurrency currency) throws NotFoundException;

    void deletePrices(Long movieId);
}
