package pl.gut.mateusz.domain.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class CinemaHallDto extends BaseEntityDto{
    @NotBlank(message = "name can not be blank")
    private String name;

    @Positive(message = "width must be positive")
    private Integer width;

    @Positive(message = "height must be positive")
    private Integer height;

    @Positive(message = "cinema id must be positive")
    private Long cinemaId;
}
