package pl.gut.mateusz.domain.dto;

import lombok.*;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CinemaDto  {
    private Long id;
    @NotBlank(message = "name can not be blank")
    private String name;

    private AddressDto address;
}
