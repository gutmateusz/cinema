package pl.gut.mateusz.mapper;

import org.springframework.data.domain.Page;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dto.CinemaDto;

import java.util.Set;

public interface CinemaMapper {

    CinemaDto cinemaToCinemaDto(Cinema cinema);

    Cinema cinemaDtoToCinema(CinemaDto cinemaDto);

    Page<CinemaDto> pageCinemaToPageCinemaDto(Page<Cinema> page);

    Set<CinemaDto> setCinemaToSetCinemaDto(Set<Cinema> cinemas);
}
