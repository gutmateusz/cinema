package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatResponseDto {
    private Integer seatsPerRow;

    private Integer rowCounts;

    private Set<SeatDto> takenSeats;
}
