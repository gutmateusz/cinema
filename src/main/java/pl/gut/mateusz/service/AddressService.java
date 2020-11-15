package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.exception.NotFoundAddressException;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundUserException;
import pl.gut.mateusz.exception.NotValidAddressException;

import java.util.Set;

public interface AddressService {
    Address addUserAddress(Address address) throws NotFoundUserException, NotValidAddressException;

    Address updateUserAddress(Long addressId, Long userId, Address address) throws NotFoundUserException, NotFoundAddressException, NotValidAddressException;

    Set<Address> getAddressesByUserId(Long userId);

    void deleteAddressFromUser(Long userId, Long addressId) throws NotFoundAddressException, NotFoundUserException;

    Address addCinemaAddress(Long cinemaId, Address address) throws NotFoundCinemaException, NotValidAddressException;

    Address updateCinemaAddress(Long cinemaId, Address address) throws NotFoundCinemaException, NotFoundAddressException, NotValidAddressException;

    Address getAddressByCinemaId(Long cinemaId) throws NotFoundAddressException;

    void deleteAddressFromCinema(Long addressId) throws NotFoundAddressException, NotValidAddressException;

    Address getById(Long addressId) throws NotFoundAddressException;

    Set<String> getAllCities();
}
