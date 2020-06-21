package pl.gut.mateusz.domain.dto;


import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ApiResponseDto<T> {
    private T content;
    private ApiErrorDto error;
}
