package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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


    //@PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<MovieDto>> saveMovie(@RequestBody @Valid MovieDto movieDto) {
        Movie movie = movieMapper.movieDtoToMovie(movieDto);
        Movie movieToReturn;

        try {
            movieToReturn = movieService.save(movie);
        } catch (NotValidMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        }
        MovieDto dto = movieMapper.movieToMovieDto(movieToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<MovieDto>> getMovieById(@PathVariable Long id) {
        Movie movieToReturn;

        try {
            movieToReturn = movieService.getById(id);
        } catch (NotFoundMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        MovieDto dto = movieMapper.movieToMovieDto(movieToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<MovieDto>> updateMovie(@RequestBody @Valid MovieDto movieDto) {
        Movie movie = movieMapper.movieDtoToMovie(movieDto);
        Movie movieToReturn;

        try {
            movieToReturn = movieService.update(movie);
        } catch (NotValidMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.BAD_REQUEST);
        }

        MovieDto dto = movieMapper.movieToMovieDto(movieToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteMovieById(@PathVariable Long id) {
        try {
            movieService.deleteById(id);
        } catch (NotFoundMovieException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<MovieDto>>> getMoviePage(@RequestParam Integer page,
                                                                       @RequestParam Integer size) {
        Page<Movie> movieDtoPage = movieService.getPage(PageRequest.of(page, size));

        Page<MovieDto> dto = movieMapper.pageMovieToPageMovieDto(movieDtoPage);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponseDto<Set<MovieDto>>> getAllMovies() {
        Set<Movie> movieDtos = movieService.getAllMovies();

        Set<MovieDto> dto = movieMapper.setMovieToSetMovieDto(movieDtos);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/foreign")
    public ResponseEntity<ApiResponseDto<MovieDto>> loadMovieFromForeignApi(@RequestParam String title) {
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
