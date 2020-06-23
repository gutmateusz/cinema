package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotValidCinemaException;
import pl.gut.mateusz.mapper.CinemaMapper;
import pl.gut.mateusz.service.CinemaService;

import javax.validation.Valid;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/cinemas")
public class CinemaController {

    private final CinemaService cinemaService;
    private final CinemaMapper cinemaMapper;

    //@PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<CinemaDto>> saveCinema(@RequestBody @Valid CinemaDto cinemaDto) {
        Cinema cinema = cinemaMapper.cinemaDtoToCinema(cinemaDto);
        Cinema cinemaToReturn = null;

        try {
            cinemaToReturn = cinemaService.save(cinema);
        } catch (NotFoundCinemaException e) {
            log.error(Errors.CINEMA.getDscExists(), e);
            ApiResponseDto<CinemaDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        CinemaDto dto = cinemaMapper.cinemaToCinemaDto(cinemaToReturn);
        ApiResponseDto<CinemaDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<CinemaDto>> updateCinema(@RequestBody @Valid CinemaDto cinemaDto) {
        Cinema cinema = cinemaMapper.cinemaDtoToCinema(cinemaDto);
        Cinema cinemaToReturn = null;

        try {
            try {
                cinemaToReturn = cinemaService.update(cinema);
            } catch (NotFoundCinemaException e) {
                log.error(Errors.CINEMA.getDscExists(), e);
                ApiResponseDto<CinemaDto> responseDto = new ApiResponseDto<>();

                responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA.getDscExists()));
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
            }
        } catch (NotValidCinemaException e) {
            log.error(Errors.CINEMA.getDscNotValid(), e);
            ApiResponseDto<CinemaDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        CinemaDto dto = cinemaMapper.cinemaToCinemaDto(cinemaToReturn);
        ApiResponseDto<CinemaDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //@PreAuthorize(" isAuthenticated() || hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<CinemaDto>> getCinemaById(@PathVariable Long id) {
        Cinema cinemaToReturn = null;

        try {
            cinemaToReturn = cinemaService.getById(id);
        } catch (NotFoundCinemaException e) {
            log.error(Errors.CINEMA.getDscExists(), e);
            ApiResponseDto<CinemaDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        CinemaDto dto = cinemaMapper.cinemaToCinemaDto(cinemaToReturn);
        ApiResponseDto<CinemaDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteCinemaById(@PathVariable Long id) {
        try {
            cinemaService.deleteById(id);
        } catch (NotFoundCinemaException e) {
            log.error(Errors.CINEMA.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/page")
    public ResponseEntity<ApiResponseDto<Page<CinemaDto>>> getCinemaPage(@RequestParam Integer page, @RequestParam Integer size) {
        Page<Cinema> cinemaPage = cinemaService.getCinemaPage(PageRequest.of(page, size));

        Page<CinemaDto> dto = cinemaMapper.pageCinemaToPageCinemaDto(cinemaPage);
        ApiResponseDto<Page<CinemaDto>> responseDto = new ApiResponseDto<>();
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
