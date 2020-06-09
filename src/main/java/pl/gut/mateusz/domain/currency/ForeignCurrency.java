package pl.gut.mateusz.domain.currency;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ForeignCurrency {
    PL("pl"), USD("usd"), EUR("eur"), GBP("gbp"), CHF("chf");

    private final String shortName;
}
