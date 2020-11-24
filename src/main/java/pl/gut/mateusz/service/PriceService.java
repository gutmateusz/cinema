package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.exception.NotFoundPriceException;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.PriceNotFoundException;

import java.util.Set;

public interface PriceService {
    Price add(Price price);

    Price getById(Long priceId) throws NotFoundPriceException;

    Price update(Price price);

    Set<Price> getByRepertoireId(ForeignCurrency currency, Long repertoireId) throws NotFoundRepertoireException, PriceNotFoundException;

    void delete(Long id) throws NotFoundPriceException;
}

