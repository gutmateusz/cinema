package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RepertoireDto {
    private String startDate;

    private String startTime;

    private Set<PriceDto> prices;

    private Long movieId;

    private Long cinemaHallId;
}
