package pl.gut.mateusz.mapper;

import org.springframework.data.domain.Page;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.domain.dto.CinemaHallDto;

import java.util.Set;

public interface CinemaHallMapper {

    CinemaHallDto cinemaHallToCinemaHallDto(CinemaHall cinemaHall);

    CinemaHall cinemaHallDtoToCinemaHall(CinemaHallDto cinemaHallDto);

    Set<CinemaHallDto> setCinemaHallToSetCinemaHallDto(Set<CinemaHall> cinemaHalls);

    Page<CinemaHallDto> pageCinemaHallToPageAuditorium(Page<CinemaHall> cinemaHallPage);
}
