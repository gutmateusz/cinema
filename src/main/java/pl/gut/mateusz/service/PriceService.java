package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;

import java.util.Set;

public interface PriceService {

    Set<Price> getPrices(ForeignCurrency currency, Long repertoireId);

    void deletePrices(Long movieId);
}
