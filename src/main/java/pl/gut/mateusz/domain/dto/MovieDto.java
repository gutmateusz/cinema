package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import pl.gut.mateusz.domain.enums.Genre;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class MovieDto extends BaseEntityDto{
    private String title;

    private String description;

    private Integer duration;

    private BigDecimal regularPrice;

    private String releaseDate;

    private Genre genre;
}
