package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dto.MovieDto;
import pl.gut.mateusz.domain.moreign.api.movies.MovieApi;
import pl.gut.mateusz.mapper.MovieMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class MovieMapperImpl implements MovieMapper {

    @Override
    public MovieDto movieToMovieDto(Movie movie) {
        if (movie == null) {
            return null;
        } else {
            return MovieDto.builder()
                    .id(movie.getId())
                    .title(movie.getTitle())
                    .description(movie.getDescription())
                    .duration(movie.getDuration())
                    .releaseDate(movie.getReleaseDate().toString())
                    .price(movie.getPrice().toString())
                    .genre(movie.getGenre())
                    .build();
        }
    }

    @Override
    public Movie movieDtoToMovie(MovieDto movieDto) {
        if (movieDto == null) {
            return null;
        } else {
            return Movie.builder()
                    .id(movieDto.getId())
                    .title(movieDto.getTitle())
                    .description(movieDto.getDescription())
                    .duration(movieDto.getDuration())
                    .releaseDate(LocalDate.parse(movieDto.getReleaseDate()))
                    .price(new BigDecimal(movieDto.getPrice()))
                    .genre(movieDto.getGenre())
                    .build();
        }
    }

    @Override
    public Page<MovieDto> pageMovieToPageMovieDto(Page<Movie> page) {
        if (page == null) {
            return null;
        } else {
            return page.map(this::movieToMovieDto);
        }
    }

    @Override
    public Set<MovieDto> setMovieToSetMovieDto(Set<Movie> movies) {
        if (movies == null) {
            return null;
        } else {
            return movies
                    .stream()
                    .map(this::movieToMovieDto)
                    .collect(Collectors.toSet());
        }
    }

    @Override
    public MovieDto movieApiToMovieDto(MovieApi movieApi) {
        if (movieApi == null) {
            return null;
        } else {
            return MovieDto
                    .builder()
                    .title(movieApi.getTitle())
                    .description(movieApi.getPlot())
                    .duration(Integer.valueOf(movieApi.getRuntime()))
                    .releaseDate(movieApi.getReleased())
                    .build();
        }
    }
}
