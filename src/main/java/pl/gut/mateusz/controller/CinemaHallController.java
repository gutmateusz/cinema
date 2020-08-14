package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundCinemaHallException;
import pl.gut.mateusz.exception.NotValidCinemaHallException;
import pl.gut.mateusz.mapper.CinemaHallMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.CinemaHallService;

import javax.validation.Valid;
import java.util.Set;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cinema-halls")
public class CinemaHallController {

    private final CinemaHallService cinemaHallService;
    private final CinemaHallMapper cinemaHallMapper;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<CinemaHallDto>> saveCinemaHall(@RequestBody @Valid CinemaHallDto cinemaHallDto) {
        CinemaHall cinemaHall = cinemaHallMapper.cinemaHallDtoToCinemaHall(cinemaHallDto);
        CinemaHall cinemaHallToReturn;

        try {
            cinemaHallToReturn = cinemaHallService.save(cinemaHall);
        } catch (NotValidCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003,
                    HttpStatus.BAD_REQUEST);
        }

        CinemaHallDto dto = cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<CinemaHallDto>> updateCinemaHall(@RequestBody @Valid CinemaHallDto cinemaHallDto) {
        CinemaHall cinemaHall = cinemaHallMapper.cinemaHallDtoToCinemaHall(cinemaHallDto);
        CinemaHall cinemaHallToReturn;

        try {
            cinemaHallToReturn = cinemaHallService.update(cinemaHall);
        } catch (NotValidCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        } catch (NotFoundCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003, HttpStatus.BAD_REQUEST);
        }

        CinemaHallDto dto = cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<CinemaHallDto>> getCinemaHallById(@PathVariable Long id) {
        CinemaHall cinemaHallToReturn;

        try {
            cinemaHallToReturn = cinemaHallService.getById(id);
        } catch (NotFoundCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        CinemaHallDto dto = cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteCinemaHallById(@PathVariable Long id) {
        try {
            cinemaHallService.deleteCinemaHallFromCinema(id);
        } catch (NotFoundCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }
        return ApiResponseMapperNotificator.responseEntity((Boolean.TRUE));
    }

    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/cinemas/{cinemaId}")
    public ResponseEntity<ApiResponseDto<Set<CinemaHallDto>>> getCinemaHallsByCinemaId(@PathVariable Long cinemaId) {
        Set<CinemaHall> cinemaHalls = cinemaHallService.getByCinemaId(cinemaId);
        Set<CinemaHallDto> dto = cinemaHallMapper.setCinemaHallToSetCinemaHallDto(cinemaHalls);

        return ApiResponseMapperNotificator.responseEntity(dto);
    }
}
