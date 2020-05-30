package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import pl.gut.mateusz.domain.currency.ForeignCurrency;
import pl.gut.mateusz.domain.enums.PriceType;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PriceDto extends BaseEntityDto{
    private BigDecimal price;

    private PriceType type;

    private ForeignCurrency currency;
}
