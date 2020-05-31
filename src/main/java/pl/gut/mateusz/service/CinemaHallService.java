package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.CinemaHall;

import java.util.Set;

public interface CinemaHallService {

    CinemaHall save(CinemaHall cinemaHall);

    CinemaHall update(CinemaHall cinemaHall);

    CinemaHall getById(Long id);

    void deleteById(Long id);

    Set<CinemaHall> getByCinemaId(Long cinemaId);
}
