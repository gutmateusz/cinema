package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class LoyaltyCardDto extends BaseEntityDto{
    private String expirationDate;

    private BigDecimal discount;

    private Integer moviesWithDiscount;

    private Long customerId;
}
