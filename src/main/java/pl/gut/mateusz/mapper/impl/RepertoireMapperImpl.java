package pl.gut.mateusz.mapper.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dto.RepertoireDto;
import pl.gut.mateusz.mapper.CinemaHallMapper;
import pl.gut.mateusz.mapper.RepertoireMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RepertoireMapperImpl implements RepertoireMapper {

    private final CinemaHallMapper cinemaHallMapper;


    @Override
    public RepertoireDto repertoireToRepertoireDto(Repertoire repertoire) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (repertoire == null) {
            return null;
        } else {
            return RepertoireDto.builder()
                    .id(repertoire.getId())
                    .dateTimeStart(repertoire.getDataTimeStart().format(formatter))
                    .cinemaHallDto(cinemaHallMapper.cinemaHallToCinemaHallDto(repertoire.getCinemaHall()))
                    .movieId(movie2MovieId(repertoire.getMovie()))
                    .build();
        }
    }

    @Override
    public Repertoire repertoireDtoToRepertoire(RepertoireDto repertoireDto) {
        if (repertoireDto == null) {
            return null;
        } else {
            return Repertoire.builder()
                    .id(repertoireDto.getId())
                    .dataTimeStart(LocalDateTime.parse(repertoireDto.getDateTimeStart()))
                    .cinemaHall(cinemaHallMapper.cinemaHallDtoToCinemaHall(repertoireDto.getCinemaHallDto()))
                    .movie(movieIdToMovie(repertoireDto.getMovieId()))
                    .build();
        }
    }

    @Override
    public Page<RepertoireDto> pageRepertoireToPageRepertoireDto(Page<Repertoire> page) {
        if (page == null) {
            return null;
        } else {
            return page.map(this::repertoireToRepertoireDto);
        }
    }

    @Override
    public Set<RepertoireDto> setRepertoireToSetRepertoireDto(Set<Repertoire> repertoires) {
        if (repertoires == null) {
            return new HashSet<>();
        } else {
            return repertoires
                    .stream()
                    .map(this::repertoireToRepertoireDto)
                    .collect(Collectors.toSet());
        }
    }

    private Long movie2MovieId(Movie movie) {
        if (movie == null) {
            return null;
        } else {
            return movie.getId();
        }
    }

    private Movie movieIdToMovie(Long id) {
        if (id == null) {
            return null;
        } else {
            return Movie.builder().id(id).build();
        }
    }
}
