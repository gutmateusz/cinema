package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.MovieDto;
import pl.gut.mateusz.domain.moreign.api.movies.MovieApi;
import pl.gut.mateusz.exception.NotFoundMovieException;
import pl.gut.mateusz.exception.NotValidMovieException;
import pl.gut.mateusz.mapper.MovieMapper;
import pl.gut.mateusz.service.MovieRest;
import pl.gut.mateusz.service.MovieService;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieMapper movieMapper;
    private final MovieService movieService;
    private final MovieRest movieRest;

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public MovieDto saveMovie(@RequestBody  MovieDto movieDto) {
        return movieMapper.movieToMovieDto(movieService.save(movieMapper.movieDtoToMovie(movieDto)));
    }

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping
    public MovieDto updateMovie(@RequestBody  MovieDto movieDto) throws NotValidMovieException {
        return movieMapper.movieToMovieDto(movieService.update(movieMapper.movieDtoToMovie(movieDto)));
    }

     @GetMapping("/{id}")
    public MovieDto getMovieById(@PathVariable Long id) throws NotFoundMovieException {
        return movieMapper.movieToMovieDto(movieService.getById(id));
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteMovieById(@PathVariable Long id) {
        movieService.deleteById(id);
    }

      @GetMapping("/page")
    public Page<MovieDto> getMoviePage(@RequestParam Integer page, @RequestParam Integer size) {
        return movieMapper.pageMovieToPageMovieDto(movieService.getPage(PageRequest.of(page, size)));
    }

     @GetMapping("/all")
    public Set<MovieDto> getAllMovies() {
        return movieMapper.setMovieToSetMovieDto(movieService.getAllMovies());
    }

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/foreign/{title}")
    public MovieApi loadMovieFromForeignApi(@PathVariable String title) {
        return movieRest.loadMovieByTitle(title);
    }
}
