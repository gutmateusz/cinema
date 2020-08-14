package pl.gut.mateusz.domain.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;
import pl.gut.mateusz.domain.enums.PriceType;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PriceDto extends BaseEntityDto {
    @NotBlank(message = "price can not be blank")
    private String price;

    @NotBlank(message = "price in PLN can not be blank")
    private String pricePln;

    private PriceType type;

    @NotBlank(message = "currency can not be blank")
    private String currency;
}
