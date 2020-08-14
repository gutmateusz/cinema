package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dto.RepertoireDto;
import pl.gut.mateusz.mapper.RepertoireMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RepertoireMapperImpl implements RepertoireMapper {


    @Override
    public RepertoireDto repertoireToRepertoireDto(Repertoire repertoire) {
        if (repertoire == null) {
            return null;
        } else {
            return RepertoireDto.builder()
                    .id(repertoire.getId())
                    .dateTimeStart(repertoire.getDataTimeStart().toString())
                    .cinemaHallId(getCinemaHallId(repertoire.getCinemaHall().getId()))
                    .movieId(getMovieId(repertoire.getMovie().getId()))
                    .build();
        }

    }

    @Override
    public Repertoire repertoireDtoToRepertoire(RepertoireDto repertoireDto) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        if (repertoireDto == null) {
            return null;
        } else {
            return Repertoire.builder()
                    .id(repertoireDto.getId())
                    .dataTimeStart(LocalDateTime.parse(repertoireDto.getDateTimeStart(), formatter))
                    .cinemaHall(getCinemaHall(repertoireDto.getCinemaHallId()))
                    .movie(getMovie(repertoireDto.getCinemaHallId()))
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
            return null;
        } else {
            return repertoires
                    .stream()
                    .map(this::repertoireToRepertoireDto)
                    .collect(Collectors.toSet());

        }
    }

    private Long getCinemaHallId(Long id) {
        if (id == null) {
            return null;
        } else {
            return id;
        }
    }

    private CinemaHall getCinemaHall(Long id) {
        if (id == null) {
            return null;
        } else {
            return CinemaHall.builder().id(id).build();
        }
    }

    private Long getMovieId(Long id) {
        if (id == null) {
            return null;
        } else {
            return id;
        }
    }

    private Movie getMovie(Long id) {
        if (id == null) {
            return null;
        } else {
            return Movie.builder().id(id).build();
        }
    }
}
