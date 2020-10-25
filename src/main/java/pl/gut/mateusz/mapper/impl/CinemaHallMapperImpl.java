package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dto.CinemaDto;
import pl.gut.mateusz.domain.dto.CinemaHallDto;
import pl.gut.mateusz.mapper.CinemaHallMapper;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CinemaHallMapperImpl implements CinemaHallMapper {

    @Override
    public CinemaHallDto cinemaHallToCinemaHallDto(CinemaHall cinemaHall) {
        if (cinemaHall == null) {
            return null;
        } else {
            return CinemaHallDto.builder()
                    .id(cinemaHall.getId())
                    .name(cinemaHall.getName())
                    .width(cinemaHall.getWidth())
                    .height(cinemaHall.getHeight())
                    .cinemaId(cinemaToCinemaId(cinemaHall.getCinema()))
                    .build();
        }
    }

    @Override
    public CinemaHall cinemaHallDtoToCinemaHall(CinemaHallDto cinemaHallDto) {
        if (cinemaHallDto == null) {
            return null;
        } else {
            return CinemaHall.builder()
                    .id(cinemaHallDto.getId())
                    .name(cinemaHallDto.getName())
                    .width(cinemaHallDto.getWidth())
                    .height(cinemaHallDto.getHeight())
                    .cinema(cinemaIdToCinema(cinemaHallDto.getCinemaId()))
                    .build();
        }
    }

    @Override
    public Set<CinemaHallDto> setCinemaHallToSetCinemaHallDto(Set<CinemaHall> cinemaHalls) {
        if (cinemaHalls == null) {
            return new HashSet<>();
        } else {
            return cinemaHalls
                    .stream()
                    .map(this::cinemaHallToCinemaHallDto)
                    .collect(Collectors.toSet());
        }
    }

    @Override
    public Page<CinemaHallDto> pageCinemaHallToPageAuditorium(Page<CinemaHall> cinemaHallPage) {
        if (cinemaHallPage == null) {
            return null;
        } else {
            return cinemaHallPage.map(this::cinemaHallToCinemaHallDto);
        }
    }

    private Long cinemaToCinemaId(Cinema cinema) {
        if (cinema == null) {
            return null;
        } else {
            return cinema.getId();
        }
    }

    private Cinema cinemaIdToCinema(Long cinemaDtoId) {
        if (cinemaDtoId == null) {
            return null;
        } else {
            return Cinema.builder().id(cinemaDtoId).build();
        }
    }
}
