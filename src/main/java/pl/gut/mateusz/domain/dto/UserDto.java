package pl.gut.mateusz.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class UserDto extends BaseEntityDto {
    @NotBlank(message = "name can not be blank")
    private String name;

    @NotBlank(message = "surname can not be blank")
    private String surname;

    @NotBlank(message = "password can not be blank")
    private String password;

    @NotBlank(message = "email can not be blank")
    private String email;

    @NotBlank(message = "birthDate can not be blank")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String birthDate;

    private boolean agreedWithPolicy;
}
