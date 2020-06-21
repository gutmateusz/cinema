package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dto.MovieDto;
import pl.gut.mateusz.domain.enums.Genre;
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
        return movie == null ? null : MovieDto.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .description(movie.getDescription())
                .duration(movie.getDuration())
                .releaseDate(movie.getReleaseDate().toString())
                .price(movie.getPrice().toString())
                .genre(movie.getGenre().toString())
                .build();
    }

    @Override
    public Movie movieDtoToMovie(MovieDto movieDto) {
        return movieDto == null ? null : Movie.builder()
                .id(movieDto.getId())
                .title(movieDto.getTitle())
                .description(movieDto.getDescription())
                .duration(movieDto.getDuration())
                .releaseDate(LocalDate.parse(movieDto.getReleaseDate()))
                .price(new BigDecimal(movieDto.getPrice()))
                .genre(Genre.valueOf(movieDto.getGenre()))
                .build();
    }

    @Override
    public Page<MovieDto> pageMovieToPageMovieDto(Page<Movie> page) {
        return page == null ? null : page.map(this::movieToMovieDto);
    }

    @Override
    public Set<MovieDto> setMovieToSetMovieDto(Set<Movie> movieSet) {
        return movieSet == null ? null : movieSet
                .stream()
                .map(this::movieToMovieDto)
                .collect(Collectors.toSet());
    }

    @Override
    public List<MovieDto> listMovieToListMovieDto(List<Movie> movies) {
        return movies == null ? null : movies
                .stream()
                .map(this::movieToMovieDto)
                .collect(Collectors.toList());
    }
}
