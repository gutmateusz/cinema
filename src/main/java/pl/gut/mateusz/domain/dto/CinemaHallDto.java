package pl.gut.mateusz.domain.dto;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CinemaHallDto {
    private Long id;
    @NotBlank(message = "name can not be blank")
    private String name;

    @Positive(message = "width must be positive")
    private Integer width;

    @Positive(message = "height must be positive")
    private Integer height;

    @Positive(message = "cinema id must be positive")
    private Long cinemaId;
}
