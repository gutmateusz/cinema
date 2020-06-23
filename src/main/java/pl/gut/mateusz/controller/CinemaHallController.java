package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundCinemaHallException;
import pl.gut.mateusz.exception.NotValidCinemaHallException;
import pl.gut.mateusz.mapper.CinemaHallMapper;
import pl.gut.mateusz.service.CinemaHallService;

import javax.validation.Valid;
import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cinema-halls")
public class CinemaHallController {

    private final CinemaHallService cinemaHallService;
    private final CinemaHallMapper cinemaHallMapper;

    //@PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<CinemaHallDto>> saveCinemaHall(@RequestBody @Valid CinemaHallDto cinemaHallDto) {
        CinemaHall cinemaHall = cinemaHallMapper.cinemaHallDtoToCinemaHall(cinemaHallDto);
        CinemaHall cinemaHallToReturn = null;

        try {
            try {
                cinemaHallToReturn = cinemaHallService.save(cinemaHall);
            } catch (NotValidCinemaHallException e) {
                log.error(Errors.CINEMA_HALL.getDscNotValid(), e);
                ApiResponseDto<CinemaHallDto> responseDto = new ApiResponseDto<>();

                responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.CINEMA_HALL.getDscNotValid()));
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
            }
        } catch (NotFoundCinemaException e) {
            log.error(Errors.CINEMA_HALL.getDscExists(), e);
            ApiResponseDto<CinemaHallDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA_HALL.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        CinemaHallDto dto = cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallToReturn);
        ApiResponseDto<CinemaHallDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<CinemaHallDto>> updateCinemaHall(@RequestBody @Valid CinemaHallDto cinemaHallDto) {
        CinemaHall cinemaHall = cinemaHallMapper.cinemaHallDtoToCinemaHall(cinemaHallDto);
        CinemaHall cinemaHallToReturn = null;

        try {
            cinemaHallToReturn = cinemaHallService.update(cinemaHall);
        } catch (NotValidCinemaHallException e) {
            log.error(Errors.CINEMA_HALL.getDscNotValid(), e);
            ApiResponseDto<CinemaHallDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.CINEMA_HALL.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        CinemaHallDto dto = cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallToReturn);
        ApiResponseDto<CinemaHallDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //@PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<CinemaHallDto>> getCinemaHallById(@PathVariable Long id) {
        CinemaHall cinemaHallToReturn = null;

        try {
            cinemaHallToReturn = cinemaHallService.getById(id);
        } catch (NotFoundCinemaHallException e) {
            log.error(Errors.CINEMA_HALL.getDscExists(), e);
            ApiResponseDto<CinemaHallDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA_HALL.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        CinemaHallDto dto = cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallToReturn);
        ApiResponseDto<CinemaHallDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //@PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteCinemaHallById(@PathVariable Long id) {
        try {
            cinemaHallService.deleteCinemaHallFromCinema(id);
        } catch (NotFoundCinemaException e) {
            log.error(Errors.CINEMA.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.CINEMA.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundCinemaHallException e) {
            log.error(Errors.CINEMA_HALL.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA_HALL.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/cinemas/{cinemaId}")
    public ResponseEntity<ApiResponseDto<Set<CinemaHallDto>>> getCinemaHallsByCinemaId(@PathVariable Long cinemaId) {
        Set<CinemaHall> cinemaHalls = cinemaHallService.getByCinemaId(cinemaId);
        Set<CinemaHallDto> dto = cinemaHallMapper.setCinemaHallToSetCinemaHallDto(cinemaHalls);

        ApiResponseDto<Set<CinemaHallDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    private ApiErrorDto getErrorDto(ApiErrorCodeEnum apiErrorCode, String msg) {
        return ApiErrorDto.builder()
                .apiErrorCode(apiErrorCode)
                .msg(msg)
                .build();
    }
}
