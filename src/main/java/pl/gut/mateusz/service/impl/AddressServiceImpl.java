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

import static pl.gut.mateusz.auth.UserDetailsServiceImpl.USER_DOES_NOT_EXIST_IN_DATABASE;
import static pl.gut.mateusz.service.impl.CinemaServiceImpl.CINEMA_DOES_NOT_EXIST_IN_DATABASE;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    public static final String ADDRESS_DOES_NOT_EXIST_IN_DATABASE = "Address does not exist in database";
    public static final String ADDRESS_ALREADY_EXISTS_IN_DATABASE = "Address already exists in database";
    private final AddressRepository addressRepository;
    private final UserRepository<User> userRepository;
    private final CinemaRepository cinemaRepository;

    @Transactional(rollbackFor = {NotFoundUserException.class, NotValidAddressException.class})
    @Override
    public Address addUserAddress(Address address) throws NotFoundUserException, NotValidAddressException {
        User currentUser = getCurrentUser();
        Address addressToReturn = resolveOrGetAddress(address);

        assignAddressToCustomer(currentUser, addressToReturn);

        return addressRepository.save(addressToReturn);
    }

    @Transactional(rollbackFor = {
            NotFoundUserException.class, NotFoundAddressException.class, NotValidAddressException.class})
    @Override
    public Address updateUserAddress(Long addressId, Long userId, Address address) throws NotFoundUserException,
            NotFoundAddressException, NotValidAddressException {
        User currentUser = getUserById(userId);
        Address addressAfterUpdate = resolveOrGetAddress(address);

        deleteAddressFromUser(userId, addressId);
        assignAddressToCustomer(currentUser, addressAfterUpdate);

        return addressRepository.save(addressAfterUpdate);
    }

    @Override
    public Set<Address> getAddressesByUserId(Long userId) {
        return addressRepository.findByUserId(userId, false);
    }

    @Transactional(rollbackFor = {NotFoundAddressException.class, NotFoundUserException.class})
    @Override
    public void deleteAddressFromUser(Long userId, Long addressId) throws NotFoundAddressException, NotFoundUserException {
        Address addressToRemove = getById(addressId);
        User currentUser = getUserById(userId);

        addressToRemove.getUsers().removeIf(user -> user.getId().equals(currentUser.getId()));
        currentUser.getAddresses().removeIf(address -> address.getId().equals(addressId));
        if (isAvailableForSoftRemove(addressToRemove)) {
            addressToRemove.setDeleted(true);
        }

        addressRepository.save(addressToRemove);
    }

    @Transactional(rollbackFor = {NotFoundCinemaException.class, NotValidAddressException.class})
    @Override
    public Address addCinemaAddress(Long cinemaId, Address address) throws NotFoundCinemaException, NotValidAddressException {
        Address addressToReturn;
        Cinema currentCinema = getCinemaFromDb(cinemaId);

        if (currentCinema.getAddress() == null) {
            addressToReturn = resolveOrGetAddress(address);
        } else {
            throw new NotValidAddressException("Cinema has already address");
        }

        checkIfTakenByOtherCinema(currentCinema, addressToReturn);

        return addressRepository.save(addressToReturn);
    }

    @Transactional(rollbackFor = {
            NotFoundCinemaException.class, NotFoundAddressException.class, NotValidAddressException.class})
    @Override
    public Address updateCinemaAddress(Long cinemaId, Address address) throws NotFoundCinemaException,
            NotFoundAddressException, NotValidAddressException {

        Cinema cinema = getCinemaFromDb(cinemaId);
        Address addressBeforeUpdate = getAddressByCinemaId(cinema.getId());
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
                .orElseThrow(() -> new NotFoundAddressException("Address for Cinema has not been added"));
    }

    @Transactional(rollbackFor = {NotFoundAddressException.class, NotValidAddressException.class})
    @Override
    public void deleteAddressFromCinema(Long addressId) throws NotFoundAddressException, NotValidAddressException {
        Address addressToRemove = getById(addressId);

        if (addressToRemove.getCinema() != null) {
            addressToRemove.setCinema(null);
        } else {
            throw new NotValidAddressException(ADDRESS_DOES_NOT_EXIST_IN_DATABASE);
        }

        addressRepository.save(addressToRemove);
    }

    @Override
    public Address getById(Long addressId) throws NotFoundAddressException {
        Optional<Address> optionalAddress = addressRepository.findByIdAndDeleted(addressId, false);

        return optionalAddress
                .orElseThrow(() -> new NotFoundAddressException(ADDRESS_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public Set<String> getAllCities() {
        return null;
    }

    private User getCurrentUser() throws NotFoundUserException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(email, false);
        return optionalUser
                .orElseThrow(() -> new NotFoundUserException(USER_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Address resolveOrGetAddress(Address address) throws NotValidAddressException {
        Address addressToReturn;

        Optional<Address> optionalAddress = addressRepository
                .findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(address.getStreet(), address.getNumber(),
                        address.getSecondNumber(), address.getCode(), address.getCity(), address.getCountry());

        if (optionalAddress.isPresent()) {
            addressToReturn = optionalAddress.get();
            restoreOrThrowExceptionCinema(addressToReturn);

        } else {
            addressToReturn = address;
        }

        return addressToReturn;
    }

    private void restoreOrThrowExceptionCinema(Address addressToReturn) throws NotValidAddressException {
        if (addressToReturn.getCinema() == null && addressToReturn.isDeleted()) {
            addressToReturn.setDeleted(false);
        } else {
            throw new NotValidAddressException(ADDRESS_ALREADY_EXISTS_IN_DATABASE + " for an another cinema");
        }
    }

    private User getUserById(Long userId) throws NotFoundUserException {
        Optional<User> optionalUser = userRepository.findByIdAndDeleted(userId, false);

        return optionalUser
                .orElseThrow(() -> new NotFoundUserException(USER_DOES_NOT_EXIST_IN_DATABASE));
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
                .orElseThrow(() -> new NotFoundCinemaException(CINEMA_DOES_NOT_EXIST_IN_DATABASE));
    }

    private void assignAddressToCustomer(User currentUser, Address addressToReturn) {
        Set<User> users = getUsersForAddAddresses(currentUser, addressToReturn);

        addressToReturn.setUsers(users);
        currentUser.getAddresses().add(addressToReturn);
    }

    private void checkIfTakenByOtherCinema(Cinema currentCinema, Address addressToReturn) throws NotValidAddressException {
        if (addressToReturn.getCinema() == null) {
            currentCinema.setAddress(addressToReturn);
            addressToReturn.setCinema(currentCinema);
        } else {
            throw new NotValidAddressException(ADDRESS_ALREADY_EXISTS_IN_DATABASE + " for an other cinema");
        }
    }
}
