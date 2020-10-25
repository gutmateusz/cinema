package pl.gut.mateusz.service.service;

import com.google.common.collect.Sets;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.User;
import pl.gut.mateusz.exception.NotFoundAddressException;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundUserException;
import pl.gut.mateusz.exception.NotValidAddressException;
import pl.gut.mateusz.repository.AddressRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.repository.UserRepository;
import pl.gut.mateusz.service.impl.AddressServiceImpl;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AddressTest {

    @Spy
    private AddressRepository addressRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CinemaRepository cinemaRepository;

    @InjectMocks
    private AddressServiceImpl addressService;

    @Spy
    private Set<Address> addressSet;



    @Test
    @DisplayName("should add Address for User")
    public void tes1() {
        // GIVEN
        String mockedEmail = "mocked@email.com";
        Address addressDb = getAddress();
        addressDb.setNumber(1);
        Set<User> users = new HashSet<>();
        users.add(getUser());
        addressDb.setUsers(users);
        Address addressToSave = getAddress();
        addressToSave.setNumber(2);

        User user = getUser();
        Set<Address> addresses = new HashSet<>();
        addresses.add(getAddress());
        user.setAddresses(addresses);
        when(userRepository.findByEmailAndDeleted(eq(mockedEmail), eq(false)))
                .thenReturn(Optional.of(user));
        when(addressRepository.findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(
                eq(addressToSave.getStreet()),
                eq(addressToSave.getNumber()),
                eq(addressToSave.getSecondNumber()),
                eq(addressToSave.getCode()),
                eq(addressToSave.getCity()),
                eq(addressToSave.getCountry())

        )).thenReturn(Optional.empty());

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(mockAuthentication.getName()).thenReturn(mockedEmail);
        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        try {
            addressService.addUserAddress(addressToSave);
        } catch (NotFoundUserException | NotValidAddressException e) {
            Assertions.fail("Unexpected exception", e);
        }

        Mockito.verify(addressRepository).save(any());
    }

    @Test
    @DisplayName("should update Address for User")
    public void tes2A() {
        // GIVEN
        Address addressDb = getAddress();
        addressDb.setNumber(1);
        Set<User> users = new HashSet<>();
        users.add(getUser());
        addressDb.setUsers(users);
        Address addressToSave = getAddress();
        addressToSave.setNumber(2);

        User user = getUser();
        Set<Address> addresses = new HashSet<>();
        addresses.add(getAddress());
        user.setAddresses(addresses);
        when(userRepository.findByIdAndDeleted(eq(1L), eq(false)))
                .thenReturn(Optional.of(user));
        when(addressRepository.findByIdAndDeleted(eq(1L), eq(false)))
                .thenReturn(Optional.of(addressDb));
        when(addressRepository.findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(
                eq(addressToSave.getStreet()),
                eq(addressToSave.getNumber()),
                eq(addressToSave.getSecondNumber()),
                eq(addressToSave.getCode()),
                eq(addressToSave.getCity()),
                eq(addressToSave.getCountry())

        )).thenReturn(Optional.empty());

        // WHEN
        try { //wpisalem na sztywno
            addressService.updateUserAddress(1L, 1L, addressToSave);
        } catch (NotFoundUserException | NotFoundAddressException | NotValidAddressException e) {
            Assertions.fail("Unexpected exception", e);
        }

        // THEN
        Mockito.verify(addressRepository, times(2)).save(any());
    }


    @Test
    @DisplayName("should returns all Addresses of User")
    public void tes3A() {
        var userId = 1L;

       var addresses = Sets.<Address>newHashSet(getAddress());
        when(addressRepository.findByUserId(eq(userId), eq(false)))
                .thenReturn(addresses);

        Set<Address> returnedAdrresses = addressService.getAddressesByUserId(userId);

        Assertions.assertNotNull(returnedAdrresses, "Addresses should not be null");
        Assertions.assertEquals(1, returnedAdrresses.size(), "It should be on address");
    }

    @Test
    @DisplayName("should returns all Addresses of User")
    public void tes3B() {
        var userId = 1L;

        when(addressRepository.findByUserId(userId, eq(false)))
                .thenReturn(addressSet);
    }


    @Test
    @DisplayName("should returns all Addresses of User")
    public void tes4A() {
        var userId = 1L;
        var addressId = 1L;

        when(addressRepository.findByUserId(userId, eq(false)))
                .thenReturn(addressSet);
    }

    @Test
    @DisplayName("should returns all Addresses of User")
    public void tes4B() {
        var userId = 1L;
        var addressId = 1L;

        when(addressRepository.findByUserId(userId, eq(false)))
                .thenReturn(addressSet);
    }


    @Test
    @DisplayName("should update Address for Cinema")
    public void tes5A() {
        // GIVEN
        var cinemaId = 1L;
        Address address = getAddress();
        Address addressDb = getAddress();
        Cinema cinema = getCinema();
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false))).thenReturn(Optional.of(cinema));
        when(addressRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false))).thenReturn(Optional.of(addressDb));

        // WHEN
        try {
            addressService.updateCinemaAddress(cinemaId, address);
        } catch (NotFoundCinemaException | NotValidAddressException | NotFoundAddressException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(addressRepository, times(2)).save(any());
    }

    @Test
    @DisplayName("should add Address for Cinema")
    public void tes6A() {
        // GIVEN
        var cinemaId = 1L;
        Address address = getAddress();
        Cinema cinema = getCinema();
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false))).thenReturn(Optional.of(cinema));

        // WHEN
        try {
            addressService.addCinemaAddress(cinemaId, address);
        } catch (NotFoundCinemaException | NotValidAddressException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(addressRepository).save(any());
    }

    @Test
    @DisplayName("should get Address by cinemaId")
    public void tes7A() {
        var cinemaId = 1L;


    }

    @Test
    @DisplayName("should delete Address by cinemaId")
    public void tes8A() {
        var cinemaId = 1L;


    }

    @Test
    @DisplayName("should get Address by addressId")
    public void tes9A() {
        var cinemaId = 1L;


    }

    private User getUser() {
        return User.builder()
                .id(1L)
                .name("User")
                .surname("User")
                .email("user@gmail.com")
                .birthDate(LocalDate.of(2000, 1, 1))
                .blocked(false)
                .build();
    }

    public Address getAddress() {
        return Address.builder()
                .id(1L)
                .street("Street")
                .number(1)
                .secondNumber(1)
                .code(10000)
                .city("City")
                .country("Country")
                .build();
    }

    public Cinema getCinema() {
        return Cinema.builder()
                .id(1L)
                .name("mockedCinema")
                .build();
    }
}
