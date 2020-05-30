package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CinemaHallDto extends BaseEntityDto{
    private String name;

    private Integer width;

    private Integer height;

    private Long cinemaId;
}
