package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import pl.gut.mateusz.domain.currency.ExchangeRate;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.dto.CurrencyDto;
import pl.gut.mateusz.service.CurrencyService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class CurrencyServiceImpl implements CurrencyService {

    private final RestTemplate restTemplate;

    @Override
    public CurrencyDto getCurrency(ForeignCurrency currency) {
        CurrencyDto currencyToReturn = new CurrencyDto();

        if (currency.getShortName().equals("pl")) {
            currencyToReturn.setName("PL");
            currencyToReturn.setValue(BigDecimal.ONE);
        } else {
            String url = "http://api.nbp.pl/api/exchangerates/rates/c/" + currency + "/" + getExchangeDate() + "/?format=json";
            ExchangeRate exchangeRate = restTemplate.getForObject(url, ExchangeRate.class);
            currencyToReturn = new CurrencyDto(exchangeRate.getCode(), new BigDecimal(exchangeRate.getRates().get(0).getBid()));
        }
        return currencyToReturn;
    }

    private LocalDate getExchangeDate() {
        LocalTime firstCondition = LocalTime.of(0, 0, 0);
        LocalTime secondCondition = LocalTime.of(8, 16, 0);

        LocalDateTime now = LocalDateTime.now();
        LocalDate dateNow = now.toLocalDate();
        LocalTime timeNow = now.toLocalTime();

        int daysCounter = 0;

        if (timeNow.isAfter(firstCondition) && timeNow.isBefore(secondCondition)) {
            daysCounter = 1;

            if (dateNow.getDayOfWeek().getValue() == 1) {
                daysCounter = daysCounter + 2;
            } else if (dateNow.getDayOfWeek().getValue() == 7) {
                daysCounter = 2;
            } else if (dateNow.getDayOfWeek().getValue() == 6) {
                daysCounter = 1;
            }
        } else {
            if (dateNow.getDayOfWeek().getValue() == 7) {
                daysCounter = 2;
            } else if (dateNow.getDayOfWeek().getValue() == 6) {
                daysCounter = 1;
            }
        }
        return dateNow.minusDays(daysCounter);
    }
}
