package pl.gut.mateusz.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public enum PriceType {
    NO_DISCOUNT(BigDecimal.ZERO), STUDENT(new BigDecimal("0.05")),
    BASIC_DISCOUNT(new BigDecimal("0.02")), LOYALTY_CARD_DISCOUNT(BigDecimal.ZERO);

    private final BigDecimal discount;
}
