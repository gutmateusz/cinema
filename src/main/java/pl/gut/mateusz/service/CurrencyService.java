package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dto.CurrencyDto;

public interface CurrencyService {

    CurrencyDto getCurrency(ForeignCurrency currency);
}
