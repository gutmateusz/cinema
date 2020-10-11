package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatDto {
    @Positive(message = "height must be positive")
    private Integer columnIdTaken;

    @Positive(message = "width must be positive")
    private Integer rowIdTaken;
}
