package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
    @PostMapping("/cinemas/{cinemaId}")
    public ResponseEntity<ApiResponseDto<CinemaHallDto>> addCinemaHall(@PathVariable Long cinemaId, @RequestBody @Valid CinemaHallDto cinemaHallDto) {
        CinemaHall cinemaHall = cinemaHallMapper.cinemaHallDtoToCinemaHall(cinemaHallDto);
        CinemaHall cinemaHallToReturn;

        try {
            cinemaHallToReturn = cinemaHallService.add(cinemaId, cinemaHall);
        } catch (NotValidCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        CinemaHallDto dto = cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{cinemaHallId}/cinemas/{cinemaId}")
    public ResponseEntity<ApiResponseDto<CinemaHallDto>> updateCinemaHall(@PathVariable Long cinemaId, @PathVariable Long cinemaHallId,
                                                                          @RequestBody @Valid CinemaHallDto cinemaHallDto) {
        CinemaHall cinemaHall = cinemaHallMapper.cinemaHallDtoToCinemaHall(cinemaHallDto);
        CinemaHall cinemaHallToReturn;

        try {
            cinemaHallToReturn = cinemaHallService.update(cinemaId, cinemaHallId, cinemaHall);
        } catch (NotValidCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003, HttpStatus.BAD_REQUEST);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003, HttpStatus.NOT_FOUND);
        } catch (NotFoundCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        CinemaHallDto dto = cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{cinemaHallId}")
    public ResponseEntity<ApiResponseDto<CinemaHallDto>> getCinemaHallById(@PathVariable Long cinemaHallId) {
        CinemaHall cinemaHallToReturn;

        try {
            cinemaHallToReturn = cinemaHallService.getById(cinemaHallId);
        } catch (NotFoundCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        CinemaHallDto dto = cinemaHallMapper.cinemaHallToCinemaHallDto(cinemaHallToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{cinemaHallId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteCinemaHallById(@PathVariable Long cinemaHallId) {
        try {
            cinemaHallService.deleteCinemaHall(cinemaHallId);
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

    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/page/cinemas/{cinemaId}")
    public ResponseEntity<ApiResponseDto<Page<CinemaHallDto>>> getPageCinemaHallByCinemaId(@PathVariable Long cinemaId,
                                                                                           @RequestParam Integer page,
                                                                                           @RequestParam Integer size) {
        Page<CinemaHall> cinemaHalls = cinemaHallService.getPageCinemaHallByCinemaId(cinemaId, PageRequest.of(page, size));
        Page<CinemaHallDto> dto = cinemaHallMapper.pageCinemaHallToPageAuditorium(cinemaHalls);

        return ApiResponseMapperNotificator.responseEntity(dto);
    }
}
