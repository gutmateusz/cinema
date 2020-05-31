package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Cinema;

public interface CinemaService {

    Cinema save(Cinema cinema);

    Cinema update(Cinema cinema);

    Cinema getById(Long id);

    void deleteById(Long id);

    Page<Cinema> getCinemaPage(Pageable pageable);
}
