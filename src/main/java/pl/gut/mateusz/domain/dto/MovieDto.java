package pl.gut.mateusz.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.SuperBuilder;
import pl.gut.mateusz.domain.enums.Genre;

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

    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotBlank(message = "release date can not be blank")
    private String releaseDate;

    @NotBlank(message = "movie url can not be blank")
    private String movieUrl;

    @NotBlank(message = "movie url can not be blank")
    private String posterUrl;

    private Genre genre;
}
