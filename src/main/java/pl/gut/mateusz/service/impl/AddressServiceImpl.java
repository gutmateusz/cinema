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

import static pl.gut.mateusz.service.impl.CinemaServiceImpl.CINEMA_DOES_NOT_EXIST_IN_DATABASE;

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
    public Address addUserAddress(Address address) throws NotFoundUserException, NotValidAddressException {
        User currentUser = getCurrentUser();
        Address addressToReturn = resolveOrGetAddress(address);

        // It gets the same user set as user, but with added current user
        assignAddressToCustomer(currentUser, addressToReturn);

        return addressRepository.save(addressToReturn);
    }

    @Transactional
    @Override
    public Address updateUserAddress(Address address) throws NotFoundUserException, NotFoundAddressException, NotValidAddressException {
        User currentUser = getCurrentUser();
        Address addressAfterUpdate = resolveOrGetAddress(address);

        deleteAddressFromUser(address.getId());
        assignAddressToCustomer(currentUser, addressAfterUpdate);

        return addressRepository.save(addressAfterUpdate);
    }

    @Override
    public Set<Address> getAddressesByUserId(Long userId) {
        return addressRepository.findByUserId(userId, false);
    }

    @Transactional
    @Override
    public void deleteAddressFromUser(Long addressId) throws NotFoundAddressException, NotFoundUserException {
        Address addressToRemove = getById(addressId);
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
    public Address addCinemaAddress(Address address) throws NotFoundCinemaException, NotValidAddressException {
        Cinema currentCinema = getCinemaFromDb(address.getCinema().getId());
        Address addressToReturn = resolveOrGetAddress(address);

        checkIfTakenByOtherCinema(currentCinema, addressToReturn);

        return addressRepository.save(addressToReturn);
    }

    @Transactional
    @Override
    public Address updateCinemaAddress(Address address) throws NotFoundCinemaException, NotFoundAddressException, NotValidAddressException {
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

    @Override
    public Address getById(Long addressId) throws NotFoundAddressException {
        Optional<Address> optionalAddress = addressRepository.findByIdAndDeleted(addressId, false);

        return optionalAddress
                .orElseThrow(() -> new NotFoundAddressException(ADDRESS_DOES_NOT_EXIST_IN_DATABASE));
    }

    private User getCurrentUser() throws NotFoundUserException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> optionalUser = userRepository.findByEmailAndDeleted(email, false);

        return optionalUser
                .orElseThrow(() -> new NotFoundUserException("User does not exist in database"));
    }

    private Address resolveOrGetAddress(Address address) throws NotValidAddressException {
        Address addressToReturn;

        Optional<Address> optionalAddress = addressRepository
                .findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(address.getStreet(), address.getNumber(),
                        address.getSecondNumber(), address.getCode(), address.getCity(), address.getCountry());

        if (optionalAddress.isPresent()) {
            addressToReturn = optionalAddress.get();
            if (addressToReturn.getCinema() != null){
                if (addressToReturn.isDeleted()) {
                    addressToReturn.setDeleted(false);
                }
            }else {
                throw new NotValidAddressException(ADDRESS_ALREADY_EXISTS_IN_DATABASE + " for an another cinema");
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
