package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dto.MovieDto;
import pl.gut.mateusz.domain.foreign_api_movies.MovieApi;
import pl.gut.mateusz.mapper.MovieMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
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
                    .price(movie.getPrice() == null ? null : movie.getPrice().toString())
                    .releaseDate(movie.getReleaseDate() == null ? null : movie.getReleaseDate().toString())
                    .movieUrl(movie.getMovieUrl())
                    .posterUrl(movie.getPosterUrl())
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
                    .price(new BigDecimal(movieDto.getPrice()))
                    .releaseDate(LocalDate.parse(movieDto.getReleaseDate()))
                    .movieUrl(movieDto.getMovieUrl())
                    .posterUrl(movieDto.getPosterUrl())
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
            return new HashSet<>();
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
