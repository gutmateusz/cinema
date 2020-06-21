package pl.gut.mateusz.domain.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class LoyaltyCardDto extends BaseEntityDto{
    private String expirationDate;

    private BigDecimal discount;

    private Integer moviesWithDiscount;

    private Long customerId;
}
