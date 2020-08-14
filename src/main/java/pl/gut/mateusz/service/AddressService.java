package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.exception.NotFoundAddressException;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundUserException;
import pl.gut.mateusz.exception.NotValidAddressException;

import java.util.Set;

public interface AddressService {
    Address addUserAddress(Address address) throws NotFoundUserException;

    Address addCinemaAddress(Address address) throws NotFoundCinemaException, NotValidAddressException;

    Address updateUserAddress(Address address) throws NotFoundUserException, NotFoundAddressException;

    Address updateCinemaAddress(Address address) throws NotFoundCinemaException, NotFoundAddressException;

    Address getAddressByCinemaId(Long cinemaId) throws NotFoundAddressException;

    Set<Address> getAddressesByUserId(Long userId);

    void deleteAddressFromUser(Long addressId) throws NotFoundAddressException, NotFoundUserException;

    void deleteAddressFromCinema(Long addressId) throws NotFoundAddressException, NotFoundCinemaException, NotValidAddressException;
}
