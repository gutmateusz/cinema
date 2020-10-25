package pl.gut.mateusz.domain.dto;

import lombok.*;
import pl.gut.mateusz.domain.enums.PriceType;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceDto  {
    private Long id;

    @NotBlank(message = "price can not be blank")
    private String price;

    @NotBlank(message = "price in PLN can not be blank")
    private String pricePln;

    @NotNull
    private PriceType type;

    @NotBlank(message = "currency can not be blank")
    private String currency;
}
