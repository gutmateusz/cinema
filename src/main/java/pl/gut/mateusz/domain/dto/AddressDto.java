package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import pl.gut.mateusz.domain.enums.AddressType;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;


@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AddressDto extends BaseEntityDto {
    @NotBlank(message = "street can not be blank")
    private String street;

    @Positive(message = "number must be positive")
    private Integer number;

    @Positive(message = "second number must be positive")
    private Integer secondNumber;

    @Positive(message = "code must be positive")
    private Integer code;

    @NotBlank(message = "city can not be blank")
    private String city;

    @NotBlank(message = "country can not be blank")
    private String country;

    private AddressType type;

    private Long userId;

    private Long cinemaId;

}
