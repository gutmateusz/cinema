package pl.gut.mateusz.mapper.apiresponse;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.gut.mateusz.domain.dto.ApiErrorCodeEnum;
import pl.gut.mateusz.domain.dto.ApiErrorDto;
import pl.gut.mateusz.domain.dto.ApiResponseDto;

@Slf4j
public class ApiResponseMapperNotificator {

    public static <T> ResponseEntity<ApiResponseDto<T>> responseEntityException(Exception e, HttpStatus httpStatus) {
        return responseEntityException(e, e.getMessage(), httpStatus);
    }

    public static <T> ResponseEntity<ApiResponseDto<T>> responseEntityException(Exception e, String message, HttpStatus httpStatus) {
        ApiErrorDto apiErrorDto =
                ApiErrorDto.builder()

                        .msg(message)
                        .build();

        log.error("{}" + message, e);
        ApiResponseDto<T> responseDto = new ApiResponseDto<>();

        responseDto.setError(apiErrorDto);
        return ResponseEntity.status(httpStatus).body(responseDto);
    }

    public static <T> ResponseEntity<ApiResponseDto<T>> responseEntity(T t) {
        ApiResponseDto<T> responseDto = new ApiResponseDto<>();
        responseDto.setContent(t);

        return ResponseEntity.ok(responseDto);
    }
}
