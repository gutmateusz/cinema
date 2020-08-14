package pl.gut.mateusz.domain.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RepertoireDto extends BaseEntityDto {
    @NotBlank(message = "price can not be blank")
    private String dateTimeStart;

    @Positive(message = "movie id must be positive")
    private Long movieId;

    @Positive(message = "cinema id must be positive")
    private Long cinemaHallId;

    private Set<PriceDto> prices;
}
