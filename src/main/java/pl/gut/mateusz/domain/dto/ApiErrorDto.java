package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class ApiErrorDto {
    private final String msg;
    private final ApiErrorCodeEnum apiErrorCode;
}
