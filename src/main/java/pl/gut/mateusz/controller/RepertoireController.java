package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dto.ApiErrorCodeEnum;
import pl.gut.mateusz.domain.dto.ApiResponseDto;
import pl.gut.mateusz.domain.dto.RepertoireDto;
import pl.gut.mateusz.exception.NotFoundCinemaHallException;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotFoundRepertoireException;
import pl.gut.mateusz.exception.NotValidRepertoireException;
import pl.gut.mateusz.mapper.RepertoireMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.RepertoireService;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/repertoires")
public class RepertoireController {

    private final RepertoireService repertoireService;
    private final RepertoireMapper repertoireMapper;


    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<RepertoireDto>> addRepertoire(@RequestBody @Valid RepertoireDto repertoireDto) {
        Repertoire repertoire = repertoireMapper.repertoireDtoToRepertoire(repertoireDto);
        Repertoire repertoireToReturn;

        try {
            repertoireToReturn = repertoireService.save(repertoire);
        } catch (NotValidRepertoireException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundCinemaHallException | NotFoundMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003,
                    HttpStatus.NOT_FOUND);
        }

        RepertoireDto dto = repertoireMapper.repertoireToRepertoireDto(repertoireToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{repertoireId}")
    public ResponseEntity<ApiResponseDto<RepertoireDto>> updateRepertoire(@PathVariable Long repertoireId,
                                                                          @RequestBody @Valid RepertoireDto repertoireDto) {
        Repertoire repertoire = repertoireMapper.repertoireDtoToRepertoire(repertoireDto);
        Repertoire repertoireToReturn;

        try {
            repertoireToReturn = repertoireService.update(repertoireId, repertoire);
        } catch (NotFoundCinemaHallException | NotFoundMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003,
                    HttpStatus.NOT_FOUND);
        } catch (NotValidRepertoireException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundRepertoireException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        RepertoireDto dto = repertoireMapper.repertoireToRepertoireDto(repertoireToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @GetMapping("/{repertoireId}")
    public ResponseEntity<ApiResponseDto<RepertoireDto>> getRepertoire(@PathVariable Long repertoireId) {
        Repertoire repertoireToReturn;

        try {
            repertoireToReturn = repertoireService.getById(repertoireId);
        } catch (NotFoundRepertoireException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        RepertoireDto dto = repertoireMapper.repertoireToRepertoireDto(repertoireToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{repertoireId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteRepertoire(@PathVariable Long repertoireId) {
        try {
            repertoireService.deleteById(repertoireId);
        } catch (NotFoundRepertoireException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @GetMapping("/date")
    public ResponseEntity<ApiResponseDto<Page<RepertoireDto>>> getRepertoiresByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam Integer page, @RequestParam Integer size
    ) {
        Page<Repertoire> repertoirePage = repertoireService.getRepertoirePageInPeriod(dateFrom, dateTo,
                PageRequest.of(page, size));
        Page<RepertoireDto> dto = repertoireMapper.pageRepertoireToPageRepertoireDto(repertoirePage);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<RepertoireDto>>> getRepertoirePageByMovieId(@RequestParam Long movieId,
                                                                                          @RequestParam Integer page,
                                                                                          @RequestParam Integer size) {
        Page<Repertoire> repertoirePage = repertoireService.getRepertoirePageByMovieId(movieId,
                PageRequest.of(page, size));

        Page<RepertoireDto> dto = repertoireMapper.pageRepertoireToPageRepertoireDto(repertoirePage);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }


    @GetMapping("/movies/{movieId}")
    public ResponseEntity<ApiResponseDto<Set<RepertoireDto>>> getRepertoiresByMovieIdAndDate(@PathVariable Long movieId,
                                                                                             @RequestParam @DateTimeFormat(
                                                                                                     iso = DateTimeFormat.ISO.DATE)
                                                                                                     LocalDate dateStart) {
        Set<Repertoire> repertoireSet = repertoireService.getByMovieIdAndDataTimeStartAndDeleted(movieId, dateStart);
        Set<RepertoireDto> dto = repertoireMapper.setRepertoireToSetRepertoireDto(repertoireSet);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }
}
