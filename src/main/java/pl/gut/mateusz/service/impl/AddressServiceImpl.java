package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.User;
import pl.gut.mateusz.exception.NotValidUserException;
import pl.gut.mateusz.repository.AddressRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.repository.UserRepository;
import pl.gut.mateusz.service.AddressService;

import javax.persistence.EntityNotFoundException;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository<User> userRepository;
    private final CinemaRepository cinemaRepository;

    @Transactional
    @Override
    public Address saveUserAddress(Address address) {

        User currentUser = getUserFromDb();
        Address addressToReturn = getAddressFromDb(address);
        Set<User> users = new HashSet<>();
        if (addressToReturn.getUsers() != null) {
            users.addAll(addressToReturn.getUsers());
        }

        users.add(currentUser);
        addressToReturn.setUsers(users);
        currentUser.getAddresses().add(addressToReturn);

        return addressRepository.save(addressToReturn);
    }

    @Transactional
    @Override
    public Address saveCinemaAddress(Address address) {
        Cinema thisCinema = getCinemaFromDb(address);
        Address addressToReturn = getAddressFromDb(address);
        thisCinema.setAddress(addressToReturn);
        addressToReturn.setCinema(thisCinema);

        return addressRepository.save(addressToReturn);
    }

    private Address getAddressFromDb(Address address) {
        Optional<Address> optionalAddress = addressRepository
                .findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(address.getStreet(), address.getNumber(),
                        address.getSecondNumber(), address.getCode(), address.getCity(), address.getCountry());

        return optionalAddress
                .orElseGet(() -> address);
    }

    private User getUserFromDb() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(email, false);

        return optionalUser
                .orElseThrow(() -> new NotValidUserException("User does not exist in database"));

    }

    private Cinema getCinemaFromDb(Address address) {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(address.getCinema().getId(), false);

        return optionalCinema
                .orElseThrow(() -> new EntityNotFoundException("Given cinema does not exist in database"));
    }

    @Transactional
    @Override
    public Address updateUserAddress(Address address) {
        Optional<Address> optionalAddress = addressRepository.findByIdAndDeleted(address.getId(), false);

        User currentUser = getUserFromDb();

        if (optionalAddress.isPresent()) {

            Address addressToDelete = optionalAddress.get();
            addressToDelete.getUsers().removeIf(user -> user.getId().equals(currentUser.getId()));
            currentUser.getAddresses().removeIf(addressFromDb -> addressFromDb.getId().equals(address.getId()));

            addressRepository.save(addressToDelete);
        } else {
            throw new EntityNotFoundException("Given address does not exist in database");
        }

        Address newAddressToReturn = getUpdateAddressUser(address);
        Set<User> users = new HashSet<>();
        if (newAddressToReturn.getUsers() != null) {
            users.addAll(newAddressToReturn.getUsers());
        } else {
            users = new HashSet<>();
        }
        users.add(currentUser);
        newAddressToReturn.setUsers(users);
        currentUser.getAddresses().add(newAddressToReturn);
        return addressRepository.save(newAddressToReturn);
    }

    private Address getUpdateAddressUser(Address address) {
        Optional<Address> optionalAddress = addressRepository
                .findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(address.getStreet(), address.getNumber(),
                        address.getSecondNumber(), address.getCode(), address.getCity(), address.getCountry());

        return optionalAddress
                .orElseGet(() -> {
                    Address addressToReturn = Address.builder()
                            .street(address.getStreet())
                            .number(address.getNumber())
                            .secondNumber(address.getSecondNumber())
                            .code(address.getCode())
                            .city(address.getCity())
                            .country(address.getCountry())
                            .cinema(null)
                            .build();

                    return addressToReturn;
                });
    }

    @Override
    public Address updateCinemaAddress(Address address) {
        Optional<Address> optionalAddress = addressRepository.findByIdAndDeleted(address.getId(), false);
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(address.getCinema().getId(), false);

        if (optionalAddress.isPresent() && optionalCinema.isPresent()) {
            Cinema cinema = optionalCinema.get();
            Address addressToReturn = optionalAddress.get();
            addressToReturn.setCinema(cinema);

        } else {
            throw new EntityNotFoundException("Given address does not exist in database");
        }

        Cinema thisCinema = getCinemaFromDb(address);
        Address nextAddressToReturn = getUpdateAddressUser(address);
        thisCinema.setAddress(nextAddressToReturn);
        nextAddressToReturn.setCinema(thisCinema);

        return addressRepository.save(nextAddressToReturn);
    }

    @Override
    public Address getById(Long id) {
        Optional<Address> optionalAddress = addressRepository.findByIdAndDeleted(id, false);

        return optionalAddress
                .orElseThrow(() -> new EntityNotFoundException("Address with id " + id + " does not exist"));
    }

    @Transactional
    @Override
    public void deleteByAddressIdFromUser(Long addressId) {
        Optional<Address> optionalAddress = addressRepository.findByIdAndDeleted(addressId, false);

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(email, false);

        if (optionalAddress.isPresent() && optionalUser.isPresent()) {
            User currentUser = getUserFromDb();
            Address addressToReturn = optionalAddress.get();
            addressToReturn.getUsers().removeIf(user -> user.getId().equals(currentUser.getId()));
            currentUser.getAddresses().removeIf(address -> address.getId().equals(addressId));

            addressRepository.save(addressToReturn);
        } else {
            throw new EntityNotFoundException("Given address does not exist in database");
        }
    }

    @Transactional
    @Override
    public void deleteByAddressIdFromCinema(Long addressId, Long cinemaId) {
        Optional<Address> optionalAddress = addressRepository.findByIdAndDeleted(addressId, false);
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(cinemaId, false);

        if (optionalAddress.isPresent() && optionalCinema.isPresent()) {
            Cinema cinema = optionalCinema.get();
            Address addressToReturn = optionalAddress.get();
            cinema.setAddress(null);
            addressToReturn.setCinema(cinema);

            addressRepository.save(addressToReturn);
        } else {
            throw new EntityNotFoundException("Given address does not exist in database");
        }
    }
}
