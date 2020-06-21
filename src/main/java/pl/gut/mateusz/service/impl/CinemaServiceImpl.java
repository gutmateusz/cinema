package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.CinemaHall;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotValidCinemaException;
import pl.gut.mateusz.repository.AddressRepository;
import pl.gut.mateusz.repository.CinemaHallRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.CinemaService;

import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j  //todo: czy cinema powinna byc bierna ??
public class CinemaServiceImpl implements CinemaService {

    private final CinemaRepository cinemaRepository;
    private final AddressRepository addressRepository;
    private final CinemaHallRepository cinemaHallRepository;


    @Transactional
    @Override
    public Cinema save(Cinema cinema) throws NotFoundCinemaException {
        Address address = getAddressFromDb(cinema.getAddress());
        Cinema cinemaToReturn = getCinema(cinema);

        addressRepository.save(address);
        address.setCinema(cinemaToReturn);
        cinemaToReturn.setAddress(address);

        return cinemaRepository.save(cinemaToReturn);
    }

    @Override
    public Cinema getById(Long id) throws NotFoundCinemaException {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(id, false);

        return optionalCinema
                .orElseThrow(() -> new NotFoundCinemaException("Cinema does not exist in database"));
    }

    @Override
    public Cinema update(Cinema cinema) throws NotFoundCinemaException {
        Cinema cinemaFromDb = getById(cinema.getId());
        cinemaFromDb.setName(cinema.getName());

        return cinemaRepository.save(cinemaFromDb);
    }


    @Override
    @Transactional
    public void deleteById(Long id) throws NotFoundCinemaException {
        Cinema cinema = getById(id);

        Set<CinemaHall> cinemaHalls = cinema.getCinemaHalls();
        cinemaHalls
                .forEach(cinemaHall -> {
                    cinemaHall.setDeleted(true);
                    cinemaHall.setCinema(null);
                    cinemaHallRepository.save(cinemaHall);
                });
        cinema.setCinemaHalls(null);
        cinema.setDeleted(true);
        cinemaRepository.save(cinema);
/*
        optionalCinema.ifPresent(cinema -> {
            Set<CinemaHall> cinemaHalls = cinema.getCinemaHalls();

            cinemaHalls.stream()
                    //ignore ??
                    .map
                            (cinemaHall -> {
                                cinemaHall.setDeleted(true);
                                *//* czy tutaj musze zapisywac czy Hibernate wciaga do sesji ?*//*
                                return cinemaHallRepository.save(cinemaHall);
                            });


            cinema.setDeleted(true);
            cinemaRepository.save(cinema);*/
       // });
    }

    @Override
    public Page<Cinema> getCinemaPage(Pageable pageable) {
        return cinemaRepository.findByAndDeleted(false, pageable);
    }

    private Address getAddressFromDb(final Address address) {
        if (address.getId() == null) {
            return address;
        } else {
            return addressRepository.findById(address.getId())
                    .map(addressDB -> {
                        if (addressDB.isDeleted()) {
                            addressDB.setDeleted(false);
                        }
                        return addressDB;
                    }).orElseGet(() -> address);
        }
    }

    private Cinema getCinema(Cinema cinema) throws NotFoundCinemaException {
        Cinema cinemaToReturn = null;
        Optional<Cinema> optionalCinema = cinemaRepository
                .findByNameAndAddress_CityAndAddress_StreetAndAddress_Number(cinema.getName(), cinema.getAddress().getCity(),
                        cinema.getAddress().getStreet(), cinema.getAddress().getNumber());

        if (optionalCinema.isEmpty()) {
            cinemaToReturn = cinema;
        } else {
            throw new NotFoundCinemaException("Cinema already exists not exist");
        }
        return cinemaToReturn;
    }
}
