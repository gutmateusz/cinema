package pl.gut.mateusz.domain.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EmployeeDto extends UserDto {
    private CinemaDto cinemaDto;

    private boolean activatedByManager;
}
