package pl.gut.mateusz.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class LoyaltyCardDto extends BaseEntityDto {
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotBlank(message = "expiration date can not be blank")
    private String expirationDate;

    private BigDecimal discount;

    @Positive(message = "customer id must be positive")
    private Long customerId;
}
