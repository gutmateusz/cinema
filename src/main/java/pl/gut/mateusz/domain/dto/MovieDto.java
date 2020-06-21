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
public class MovieDto extends BaseEntityDto {
    @NotBlank(message = "title can not be blank")
    private String title;

    @NotBlank(message = "description can not be blank")
    private String description;

    @Positive(message = "duration must be positive")
    private Integer duration;

    @NotBlank(message = "price can not be blank")
    private String price;

    @NotBlank(message = "release date can not be blank")
    private String releaseDate;

    @NotBlank(message = "genre can not be blank")
    private String genre;
}
