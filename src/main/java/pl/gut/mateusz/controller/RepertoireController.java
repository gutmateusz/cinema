package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.mapper.RepertoireMapper;
import pl.gut.mateusz.service.RepertoireService;

import javax.validation.Valid;
import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/repertoires")
public class RepertoireController {

    private final RepertoireService repertoireService;
    private final RepertoireMapper repertoireMapper;


    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<RepertoireDto>> saveRepertoire(@RequestBody @Valid RepertoireDto repertoireDto) {
        Repertoire repertoire = repertoireMapper.repertoireDtoToRepertoire(repertoireDto);
        Repertoire repertoireToReturn;

        try {
            repertoireToReturn = repertoireService.save(repertoire);
        } catch (NotFoundMovieException e) {
            log.error(Errors.MOVIE.getDscNotValid(), e);
            ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.MOVIE.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundCinemaHallException e) {
            log.error(Errors.CINEMA_HALL.getDscNotValid(), e);
            ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.CINEMA_HALL.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundRepertoireException e) {
            log.error(Errors.REPERTOIRE.getDscExists(), e);
            ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.REPERTOIRE.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        RepertoireDto dto = repertoireMapper.repertoireToRepertoireDto(repertoireToReturn);
        ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<RepertoireDto>> updateRepertoire(@RequestBody @Valid RepertoireDto repertoireDto) {
        Repertoire repertoire = repertoireMapper.repertoireDtoToRepertoire(repertoireDto);
        Repertoire repertoireToReturn = null;

        try {
            repertoireToReturn = repertoireService.update(repertoire);
        } catch (NotFoundRepertoireException e) {
            log.error(Errors.REPERTOIRE.getDscNotExists(), e);
            ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.REPERTOIRE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        } catch (NotFoundCinemaHallException e) {
            log.error(Errors.CINEMA_HALL.getDscNotValid(), e);
            ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.CINEMA_HALL.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundMovieException e) {
            log.error(Errors.MOVIE.getDscNotValid(), e);
            ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.MOVIE.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        RepertoireDto dto = repertoireMapper.repertoireToRepertoireDto(repertoireToReturn);
        ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<RepertoireDto>> getRepertoire(@PathVariable Long id) {
        Repertoire repertoireToReturn;

        try {
            repertoireToReturn = repertoireService.getById(id);
        } catch (NotFoundRepertoireException e) {
            log.error(Errors.REPERTOIRE.getDscNotExists(), e);
            ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.REPERTOIRE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        RepertoireDto dto = repertoireMapper.repertoireToRepertoireDto(repertoireToReturn);
        ApiResponseDto<RepertoireDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteRepertoire(@PathVariable Long id) {
        try {
            repertoireService.deleteById(id);
        } catch (NotFoundRepertoireException e) {
            log.error(Errors.REPERTOIRE.getDscNotExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.REPERTOIRE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/page")
    public ResponseEntity<ApiResponseDto<Page<RepertoireDto>>> getRepertoirePage(@RequestParam Long movieId, @RequestParam Integer page, @RequestParam Integer size) {
        Page<Repertoire> repertoirePage = repertoireService.getRepertoirePageByMovieId(movieId, PageRequest.of(page, size));

        Page<RepertoireDto> dto = repertoireMapper.pageRepertoireToPageRepertoireDto(repertoirePage);
        ApiResponseDto<Page<RepertoireDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponseDto<Set<RepertoireDto>>> getRepertoires() {
        Set<Repertoire> repertoireSet = repertoireService.getAll();


        Set<RepertoireDto> dto = repertoireMapper.setRepertoireToSetRepertoireDto(repertoireSet);
        ApiResponseDto<Set<RepertoireDto>> responseDto = new ApiResponseDto<>();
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
