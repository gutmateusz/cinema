package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import pl.gut.mateusz.domain.enums.AddressType;


@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AddressDto extends BaseEntityDto {
    private String street;

    private Integer number;

    private Integer secondNumber;

    private Integer code;

    private String city;

    private String country;

    private AddressType type;

    private Long userId;

    private Long cinemaId;

}
