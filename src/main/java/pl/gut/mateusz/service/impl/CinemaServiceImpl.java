package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.CinemaService;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CinemaServiceImpl implements CinemaService {

    private final CinemaRepository cinemaRepository;

    @Transactional
    @Override
    public Cinema save(Cinema cinema) {
        Cinema cinemaToReturn;
        //  Optional<Cinema> optionalCinema = cinemaRepository.findByName(cinema.getName());
        Optional<Cinema> optionalCinema = cinemaRepository
                .findByNameAndAddress_CityAndAddress_StreetAndAddress_Number(cinema.getName(), cinema.getAddress().getCity(),
                        cinema.getAddress().getStreet(), cinema.getAddress().getNumber());


        cinemaToReturn = optionalCinema.map(this::useExistCinema).orElseGet(() -> cinema);
        return cinemaRepository.save(cinemaToReturn);
    }

    private Cinema useExistCinema(Cinema cinema) {
        if (cinema.isDeleted()) {
            cinema.setDeleted(false);
        } else {
            throw new EntityExistsException("Given cinema already exists in database");
        }
        return cinema;
    }

    @Override
    public Cinema update(Cinema cinema) {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(cinema.getId(), false);

        return optionalCinema
                .map(cinemaDb -> {
                    cinema.setCreatedDate(cinemaDb.getCreatedDate());
                    cinema.setCreatedBy(cinemaDb.getCreatedBy());
                    return cinemaRepository.save(cinema);
                }).orElseThrow(() -> new EntityNotFoundException("Can not update given cinema"));
    }

    @Override
    public Cinema getById(Long id) {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(id, false);

        return optionalCinema
                .orElseThrow(() -> new EntityNotFoundException("Cinema with id " + id + " does not exist in database"));
    }

    @Override
    public void deleteById(Long id) {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(id, false);

        optionalCinema.ifPresent(cinema -> {
            cinema.setDeleted(true);
            cinemaRepository.save(cinema);
        });
    }

    @Override
    public Page<Cinema> getCinemaPage(Pageable pageable) {
        return cinemaRepository.findByAndDeleted(false, pageable);
    }




}
