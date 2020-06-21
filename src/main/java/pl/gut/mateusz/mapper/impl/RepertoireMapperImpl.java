package pl.gut.mateusz.mapper.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dao.Movie;
import pl.gut.mateusz.domain.dao.Repertoire;
import pl.gut.mateusz.domain.dto.RepertoireDto;
import pl.gut.mateusz.mapper.PriceMapper;
import pl.gut.mateusz.mapper.RepertoireMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RepertoireMapperImpl implements RepertoireMapper {

    @Override
    public RepertoireDto repertoireToRepertoireDto(Repertoire repertoire) {
        return repertoire == null ? null : RepertoireDto.builder()
                .id(repertoire.getId())
                .dateTimeStart(repertoire.getDataTimeStart().toString())
                .cinemaHallId(repertoire.getCinemaHall() == null ? null : repertoire.getCinemaHall().getId())
                .movieId(repertoire.getMovie() == null ? null : repertoire.getMovie().getId())
                .build();
    }

    @Override
    public Repertoire repertoireDtoToRepertoire(RepertoireDto repertoireDto) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        return repertoireDto == null ? null : Repertoire.builder()
                .id(repertoireDto.getId())
                .dataTimeStart(LocalDateTime.parse(repertoireDto.getDateTimeStart(), formatter))
                .cinemaHall(repertoireDto.getCinemaHallId() == null ? null : CinemaHall
                        .builder()
                        .id(repertoireDto.getCinemaHallId())
                        .build())
                .movie(Movie.builder()
                        .id(repertoireDto.getMovieId())
                        .build())
                .build();
    }

    @Override
    public Page<RepertoireDto> pageRepertoireToPageRepertoireDto(Page<Repertoire> page) {
        return page == null ? null : page
                .map(this::repertoireToRepertoireDto);
    }

    @Override
    public Set<RepertoireDto> setRepertoireToSetRepertoireDto(Set<Repertoire> repertoires) {
        return repertoires == null ? null : repertoires
                .stream()
                .map(this::repertoireToRepertoireDto)
                .collect(Collectors.toSet());
    }
}
