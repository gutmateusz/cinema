package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.domain.moreign.api.movies.MovieApi;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.mapper.MovieMapper;
import pl.gut.mateusz.service.MovieRest;
import pl.gut.mateusz.service.MovieService;

import javax.validation.Valid;
import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieMapper movieMapper;
    private final MovieService movieService;
    private final MovieRest movieRest;

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<MovieDto>> saveMovie(@RequestBody @Valid MovieDto movieDto) {
        Movie movie = movieMapper.movieDtoToMovie(movieDto);
        Movie movieToReturn;

        try {
            movieToReturn = movieService.save(movie);
        } catch (NotFoundMovieException e) {
            log.error(Errors.MOVIE.getDscExists(), e);
            ApiResponseDto<MovieDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.MOVIE.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        MovieDto dto = movieMapper.movieToMovieDto(movieToReturn);
        ApiResponseDto<MovieDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<MovieDto>> getMovieById(@PathVariable Long id) {
        Movie movieToReturn = null;

        try {
            movieToReturn = movieService.getById(id);
        } catch (NotFoundMovieException e) {
            log.error(Errors.MOVIE.getDscExists(), e);
            ApiResponseDto<MovieDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.MOVIE.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        MovieDto dto = movieMapper.movieToMovieDto(movieToReturn);
        ApiResponseDto<MovieDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<MovieDto>> updateMovie(@RequestBody @Valid MovieDto movieDto) {
        Movie movie = movieMapper.movieDtoToMovie(movieDto);
        Movie movieToReturn;

        try {
            movieToReturn = movieService.update(movie);
        } catch (NotFoundMovieException e) {
            log.error(Errors.MOVIE.getDscNotExists(), e);
            ApiResponseDto<MovieDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.MOVIE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        MovieDto dto = movieMapper.movieToMovieDto(movieToReturn);
        ApiResponseDto<MovieDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteMovieById(@PathVariable Long id) {
        try {
            movieService.deleteById(id);
        } catch (NotFoundMovieException e) {
            log.error(Errors.MOVIE.getDscNotExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.MOVIE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/page")
    public ResponseEntity<ApiResponseDto<Page<MovieDto>>> getMoviePage(@RequestParam Integer page, @RequestParam Integer size) {
        Page<Movie> movieDtoPage = movieService.getPage(PageRequest.of(page, size));

        Page<MovieDto> dto = movieMapper.pageMovieToPageMovieDto(movieDtoPage);
        ApiResponseDto<Page<MovieDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponseDto<Set<MovieDto>>> getAllMovies() {
        Set<Movie> movieDtos = movieService.getAllMovies();

        Set<MovieDto> dto = movieMapper.setMovieToSetMovieDto(movieDtos);
        ApiResponseDto<Set<MovieDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/foreign/{title}")
    public ResponseEntity<ApiResponseDto<MovieApi>> loadMovieFromForeignApi(@PathVariable String title) {
        MovieApi movieApiToResponse;
        MovieApi movieApi = movieRest.loadMovieByTitle(title);

        if (movieApi == null) {
            ApiResponseDto<MovieApi> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.MOVIE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        } else {
            movieApiToResponse = movieApi;
        }
        ApiResponseDto<MovieApi> responseDto = new ApiResponseDto<>();
        responseDto.setContent(movieApiToResponse);
        return ResponseEntity.ok(responseDto);
    }

    private ApiErrorDto getErrorDto(ApiErrorCodeEnum apiErrorCode, String msg) {
        return ApiErrorDto.builder()
                .apiErrorCode(apiErrorCode)
                .msg(msg)
                .build();
    }
}
