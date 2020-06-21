package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.exception.NotFoundAddressException;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundUserException;
import pl.gut.mateusz.exception.NotValidAddressException;

public interface AddressService {

    Address addUserAddress(Address address) throws NotFoundUserException;

    Address addCinemaAddress(Address address) throws NotFoundCinemaException, NotValidAddressException;

    Address updateUserAddress(Address address) throws NotFoundUserException, NotValidAddressException, NotFoundAddressException;

    Address updateCinemaAddress(Address address) throws NotFoundCinemaException, NotFoundAddressException;

    Address getById(Long id) throws NotFoundAddressException;

    void deleteAddressFromUser(Long addressId) throws NotFoundUserException, NotFoundAddressException;

    void deleteAddressFromCinema(Long addressId) throws NotValidAddressException, NotFoundAddressException, NotFoundCinemaException;
}
