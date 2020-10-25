package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.exception.NotFoundPriceException;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.PriceNotFoundException;

import java.util.Set;

public interface PriceService {
    Price savePrice(Price price);

    Price getPriceById(Long priceId) throws NotFoundPriceException;

    Price updatePrice(Long priceId, Price price);

    Set<Price> getPrices(ForeignCurrency currency, Long repertoireId) throws NotFoundRepertoireException, PriceNotFoundException;

    void deletePrice(Long id) throws NotFoundPriceException;
}

