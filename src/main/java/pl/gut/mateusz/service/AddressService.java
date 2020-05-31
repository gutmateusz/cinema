package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.Address;

public interface AddressService {

    Address saveUserAddress(Address address);

    Address saveCinemaAddress(Address address);

    Address updateUserAddress(Address address);

    Address updateCinemaAddress(Address address);

    Address getById(Long id);

    void deleteByAddressIdFromUser(Long addressId);

    void deleteByAddressIdFromCinema(Long addressId, Long cinemaId);
}
