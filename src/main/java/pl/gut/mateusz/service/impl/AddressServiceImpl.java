package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.User;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.repository.AddressRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.repository.UserRepository;
import pl.gut.mateusz.service.AddressService;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    public static final String ADDRESS_DOES_NOT_EXIST_IN_DATABASE = "Address does not exist in database";
    public static final String ADDRESS_ALREADY_EXISTS_IN_DATABASE = "Address already exists in database";
    private final AddressRepository addressRepository;
    private final UserRepository<User> userRepository;
    private final CinemaRepository cinemaRepository;

    @Transactional
    @Override
    public Address addUserAddress(Address address) throws NotFoundUserException {
        User currentUser = getCurrentUser();
        Address addressToReturn = resolveOrGetAddress(address);

        // It gets the same user set as user, but with added current user
        Set<User> users = getUsersForAddAddresses(currentUser, addressToReturn);

        addressToReturn.setUsers(users);
        currentUser.getAddresses().add(addressToReturn);

        return addressRepository.save(addressToReturn);
    }

    @Transactional
    @Override
    public Address addCinemaAddress(Address address) throws NotFoundCinemaException, NotValidAddressException {
        Cinema currentCinema = getCinemaFromDb(address.getCinema().getId());
        Address addressToReturn = resolveOrGetAddress(address);

        if (addressToReturn.getCinema() == null) {
            currentCinema.setAddress(addressToReturn);
            addressToReturn.setCinema(currentCinema);
        } else {
            throw new NotValidAddressException(ADDRESS_ALREADY_EXISTS_IN_DATABASE + " for an other cinema");
        }

        return addressRepository.save(addressToReturn);
    }

    @Transactional
    @Override
    public Address updateUserAddress(Address address) throws NotFoundUserException, NotFoundAddressException {
        User currentUser = getCurrentUser();
        Address addressAfterUpdate = resolveOrGetAddress(address);

        deleteAddressFromUser(address.getId());

        Set<User> users = getUsersForAddAddresses(currentUser, addressAfterUpdate);
        addressAfterUpdate.setUsers(users);
        currentUser.getAddresses().add(addressAfterUpdate);

        return addressRepository.save(addressAfterUpdate);
    }

    @Override
    @Transactional
    public Address updateCinemaAddress(Address address) throws NotFoundCinemaException, NotFoundAddressException {
        Cinema cinema = getCinemaFromDb(address.getCinema().getId());
        Address addressBeforeUpdate = getAddressByCinemaId(address.getId());
        Address addressAfterUpdate = resolveOrGetAddress(address);

        addressBeforeUpdate.setCinema(null);
        addressRepository.save(addressBeforeUpdate);

        cinema.setAddress(addressAfterUpdate);
        addressAfterUpdate.setCinema(cinema);

        return addressRepository.save(addressAfterUpdate);
    }


    @Override
    public Address getAddressByCinemaId(Long cinemaId) throws NotFoundAddressException {
        Optional<Address> optionalAddress = addressRepository.findByCinema_IdAndDeleted(cinemaId, false);

        return optionalAddress
                .orElseThrow(() -> new NotFoundAddressException(ADDRESS_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public Set<Address> getAddressesByUserId(Long userId) {
        return addressRepository.findByUserId(userId, false);
    }

    @Transactional
    @Override
    public void deleteAddressFromUser(Long addressId) throws NotFoundAddressException, NotFoundUserException {
        Address addressToRemove = getAddressByCinemaId(addressId);
        User currentUser = getCurrentUser();

        addressToRemove.getUsers().removeIf(user -> user.getId().equals(currentUser.getId()));
        currentUser.getAddresses().removeIf(address -> address.getId().equals(addressId));
        if (isAvailableForSoftRemove(addressToRemove)) {
            addressToRemove.setDeleted(true);
        } else {
            throw new NotFoundAddressException("Can not remove address from user");
        }

        addressRepository.save(addressToRemove);
    }

    @Transactional
    @Override
    public void deleteAddressFromCinema(Long addressId) throws NotFoundAddressException, NotFoundCinemaException, NotValidAddressException {
        Address addressToUpdate = getAddressByCinemaId(addressId);
        Cinema cinemaToRemove = getCinemaFromDb(addressToUpdate.getCinema().getId());

        if (addressToUpdate.getCinema() == cinemaToRemove) {
            addressToUpdate.setCinema(null);
        } else {
            throw new NotValidAddressException("Can not remove address");
        }

        addressRepository.save(addressToUpdate);
    }

    private User getCurrentUser() throws NotFoundUserException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(email, false);

        return optionalUser
                .orElseThrow(() -> new NotFoundUserException("User does not exist in database"));
    }

    private Address resolveOrGetAddress(Address address) {
        Address addressToReturn;

        Optional<Address> optionalAddress = addressRepository
                .findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(address.getStreet(), address.getNumber(),
                        address.getSecondNumber(), address.getCode(), address.getCity(), address.getCountry());

        if (optionalAddress.isPresent()) {
            addressToReturn = optionalAddress.get();
            if (addressToReturn.isDeleted()) {
                addressToReturn.setDeleted(false);
            }
        } else {
            addressToReturn = buildAddress(address);
        }

        return addressToReturn;
    }

    private Address buildAddress(Address address) {
        return Address
                .builder()
                .street(address.getStreet())
                .number(address.getNumber())
                .secondNumber(address.getSecondNumber())
                .code(address.getCode())
                .city(address.getCity())
                .country(address.getCountry())
                .build();
    }

    private boolean isAvailableForSoftRemove(Address addressToRemove) {
        return addressToRemove.getUsers().isEmpty() && addressToRemove.getCinema() == null;
    }

    private Set<User> getUsersForAddAddresses(User currentUser, Address addressToReturn) {
        Set<User> users = new HashSet<>();
        if (addressToReturn.getUsers() != null) {
            users.addAll(addressToReturn.getUsers());
        }
        users.add(currentUser);
        return users;
    }

    private Cinema getCinemaFromDb(Long cinemaId) throws NotFoundCinemaException {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(cinemaId, false);

        return optionalCinema
                .orElseThrow(() -> new NotFoundCinemaException(ADDRESS_DOES_NOT_EXIST_IN_DATABASE));
    }
}
