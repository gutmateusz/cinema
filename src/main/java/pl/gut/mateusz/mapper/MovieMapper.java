package pl.gut.mateusz.mapper;

import org.springframework.data.domain.Page;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dto.MovieDto;
import pl.gut.mateusz.domain.moreign.api.movies.MovieApi;

import java.util.List;
import java.util.Set;

public interface MovieMapper {

    MovieDto movieToMovieDto(Movie movie);

    Movie movieDtoToMovie(MovieDto movieDto);

    Page<MovieDto> pageMovieToPageMovieDto(Page<Movie> page);

    Set<MovieDto> setMovieToSetMovieDto(Set<Movie> movies);

    MovieDto movieApiToMovieDto(MovieApi movieApi);
}
