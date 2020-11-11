package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.foreign_api_movies.MovieApi;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotValidMovieException;
import pl.gut.mateusz.mapper.MovieMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.MovieRest;
import pl.gut.mateusz.service.MovieService;

import javax.validation.Valid;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieMapper movieMapper;
    private final MovieService movieService;
    private final MovieRest movieRest;


    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<MovieDto>> addMovie(@RequestBody @Valid MovieDto movieDto) {
        Movie movie = movieMapper.movieDtoToMovie(movieDto);
        Movie movieToReturn;

        try {
            movieToReturn = movieService.add(movie);
        } catch (NotValidMovieException e) {
            return ApiResponseMapperNotificator
                    .responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                            HttpStatus.BAD_REQUEST);
        }
        MovieDto dto = movieMapper.movieToMovieDto(movieToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @GetMapping("/{movieId}")
    public ResponseEntity<ApiResponseDto<MovieDto>> getMovieById(@PathVariable Long movieId) {
        Movie movieToReturn;

        try {
            movieToReturn = movieService.getById(movieId);
        } catch (NotFoundMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        MovieDto dto = movieMapper.movieToMovieDto(movieToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{movieId}")
    public ResponseEntity<ApiResponseDto<MovieDto>> updateMovie(@PathVariable Long movieId, @RequestBody @Valid MovieDto movieDto) {
        Movie movie = movieMapper.movieDtoToMovie(movieDto);
        Movie movieToReturn;

        try {
            movieToReturn = movieService.update(movieId, movie);
        } catch (NotValidMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        MovieDto dto = movieMapper.movieToMovieDto(movieToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{movieId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteMovieById(@PathVariable Long movieId) {
        try {
            movieService.deleteById(movieId);
        } catch (NotFoundMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<MovieDto>>> getMoviePage(@RequestParam Integer page,
                                                                       @RequestParam Integer size) {
        Page<Movie> movieDtoPage = movieService.getPage(PageRequest.of(page, size));

        Page<MovieDto> dto = movieMapper.pageMovieToPageMovieDto(movieDtoPage);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/all")
    public ResponseEntity<ApiResponseDto<Set<MovieDto>>> getAllMovies() {
        Set<Movie> movieDtos = movieService.getAllMovies();

        Set<MovieDto> dto = movieMapper.setMovieToSetMovieDto(movieDtos);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/foreign/{title}")
    public ResponseEntity<ApiResponseDto<MovieDto>> loadMovieFromForeignApi(@PathVariable String title) {
        MovieDto movieResponse;
        MovieApi movieApi = movieRest.loadMovieByTitle(title);

        movieResponse = movieMapper.movieApiToMovieDto(movieApi);

        return ApiResponseMapperNotificator.responseEntity(movieResponse);
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<ApiResponseDto<Set<MovieDto>>> getMoviesForAutocomplete(@RequestParam String title) {
        Set<Movie> movies = movieService.getMoviesByTitle(title);

        Set<MovieDto> dto = movieMapper.setMovieToSetMovieDto(movies);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PostMapping("/batch")
    public void batchUserCsvProcessor(@RequestParam MultipartFile file) {
        movieService.addMovieBatchProcessor(file);
    }
}
