package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dto.ApiErrorCodeEnum;
import pl.gut.mateusz.domain.dto.ApiResponseDto;
import pl.gut.mateusz.domain.dto.CinemaDto;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotValidCinemaException;
import pl.gut.mateusz.mapper.CinemaMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.CinemaService;

import javax.validation.Valid;
import java.util.Set;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/cinemas")
public class CinemaController {

    private final CinemaService cinemaService;
    private final CinemaMapper cinemaMapper;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<CinemaDto>> addCinema(@RequestBody @Valid CinemaDto cinemaDto) {
        Cinema cinema = cinemaMapper.cinemaDtoToCinema(cinemaDto);
        Cinema cinemaToReturn;

        try {
            cinemaToReturn = cinemaService.save(cinema);
        } catch (NotValidCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        }

        CinemaDto dto = cinemaMapper.cinemaToCinemaDto(cinemaToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{cinemaId}")
    public ResponseEntity<ApiResponseDto<CinemaDto>> updateCinema(@PathVariable Long cinemaId,
                                                                  @RequestBody @Valid CinemaDto cinemaDto) {
        Cinema cinema = cinemaMapper.cinemaDtoToCinema(cinemaDto);
        Cinema cinemaToReturn;

        try {
            cinemaToReturn = cinemaService.update(cinemaId, cinema);
        } catch (NotValidCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        CinemaDto dto = cinemaMapper.cinemaToCinemaDto(cinemaToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize(" isAuthenticated() || hasRole('ROLE_ADMIN')")
    @GetMapping("/{cinemaId}")
    public ResponseEntity<ApiResponseDto<CinemaDto>> getCinemaById(@PathVariable Long cinemaId) {
        Cinema cinemaToReturn;

        try {
            cinemaToReturn = cinemaService.getById(cinemaId);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        CinemaDto dto = cinemaMapper.cinemaToCinemaDto(cinemaToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{cinemaId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteCinemaById(@PathVariable Long cinemaId) {
        try {
            cinemaService.deleteById(cinemaId);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<CinemaDto>>> getCinemaPageByCity(@RequestParam String city,
                                                                               @RequestParam Integer page,
                                                                               @RequestParam Integer size) {
        Page<Cinema> cinemaPage = cinemaService.getCinemaPage(city, PageRequest.of(page, size));

        Page<CinemaDto> dto = cinemaMapper.pageCinemaToPageCinemaDto(cinemaPage);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @GetMapping("/cities")
    public ResponseEntity<ApiResponseDto<Set<CinemaDto>>> getByCity(@RequestParam String city) {
        Set<Cinema> cinemas = cinemaService.findByCity(city);

        Set<CinemaDto> dto = cinemaMapper.setCinemaToSetCinemaDto(cinemas);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponseDto<Set<CinemaDto>>> getAllCinemas() {
        Set<Cinema> cinemas = cinemaService.getAllCinemas();

        Set<CinemaDto> dto = cinemaMapper.setCinemaToSetCinemaDto(cinemas);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }
}
