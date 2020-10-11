package pl.gut.mateusz.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepertoireDto  {
    private Long id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotBlank(message = "price can not be blank")
    private String dateTimeStart;

    @Positive(message = "movie id must be positive")
    private Long movieId;

    @Positive(message = "cinema id must be positive")
    private CinemaHallDto cinemaHallDto;

    private Set<PriceDto> prices;
}
