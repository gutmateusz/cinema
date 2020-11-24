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
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.repository.AddressRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.repository.UserRepository;
import pl.gut.mateusz.service.impl.AddressServiceImpl;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressTest {

    @Spy
    private AddressRepository addressRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CinemaRepository cinemaRepository;

    @InjectMocks
    private AddressServiceImpl addressService;


    @Test
    @DisplayName("should throw exception if user does not exist")
    void test1A() {
        // GIVEN
        Address address = getAddress();
        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        // WHEN
        when(userRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> addressService.addUserAddress(address))
                .isInstanceOf(NotFoundUserException.class);
    }

    @Test
    @DisplayName("should throw exception if cinema has already address")
    void test1B() {
        // GIVEN
        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(userRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(getUser()));

        Address address = getAddress();
        Address addressDb = getAddress();
        addressDb.setCinema(getCinema());

        // WHEN
        when(addressRepository.findByStreetAndNumberAndSecondNumberAndCodeAndCityAndCountry(
                address.getStreet(), address.getNumber(), address.getSecondNumber(), address.getCode(), address.getCity(),
                address.getCountry()
        )).thenReturn(Optional.of(addressDb));

        // THEN
        assertThatThrownBy(() -> addressService.addUserAddress(address))
                .isInstanceOf(NotValidAddressException.class);
    }

    @Test
    @DisplayName("should add address for user and invoke method only once")
    void tes1C() {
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

        // WHEN
        when(mockAuthentication.getName()).thenReturn(mockedEmail);
        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        try {
            addressService.addUserAddress(addressToSave);
        } catch (NotFoundUserException | NotValidAddressException e) {
            Assertions.fail("Unexpected exception", e);
        }

        //THEN
        Mockito.verify(addressRepository).save(any());
    }

    @Test
    @DisplayName("should throw exception if user does not exist for update")
    void test2A() {
        // GIVEN
        Address address = getAddress();
        var userId = 1L;

        // WHEN
        when(userRepository.findByIdAndDeleted(anyLong(), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> addressService.updateUserAddress(eq(userId), eq(1L), address))
                .isInstanceOf(NotFoundUserException.class);
    }

    @Test
    @DisplayName("should update the address for user and invoke save method twice")
    void tes2B() {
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
        try {
            addressService.updateUserAddress(1L, 1L, addressToSave);
        } catch (NotFoundUserException | NotFoundAddressException | NotValidAddressException e) {
            Assertions.fail("Unexpected exception", e);
        }

        // THEN
        Mockito.verify(addressRepository, times(2)).save(any());
    }


    @Test
    @DisplayName("should returns all addresses from user")
    void tes3A() {
        // GIVEN
        var userId = 1L;
        var addresses = Sets.<Address>newHashSet(getAddress());

        //WHEN
        when(addressRepository.findByUserId(eq(userId), eq(false)))
                .thenReturn(addresses);

        Set<Address> returnedAddresses = addressService.getAddressesByUserId(userId);

        //THEN
        Assertions.assertNotNull(returnedAddresses, "Addresses should not be null");
        Assertions.assertEquals(1, returnedAddresses.size(), "should not one address");
    }

    @Test
    @DisplayName("should not return any addresses from user")
    void tes3B() {
        var userId = 1L;

        when(addressRepository.findByUserId(eq(userId), eq(false)))
                .thenReturn(Collections.emptySet());

        Set<Address> returnedAddresses = addressService.getAddressesByUserId(userId);

        Assertions.assertEquals(0, returnedAddresses.size(), "should not be any addresses");
    }

    @Test
    @DisplayName("should save address and invoke save method only once")
    void tes4A() {
        var userId = 1L;
        var addressId = 1L;

        // GIVEN
        Address addressToRemove = getAddress();
        addressToRemove.setId(addressId);
        Set<User> users = new HashSet<>();
        User userDb = getUser();
        userDb.setId(userId);
        users.add(userDb);
        addressToRemove.setUsers(users);
        Set<Address> addresses = new HashSet<>();
        addresses.add(addressToRemove);
        userDb.setAddresses(addresses);

        when(addressRepository.findByIdAndDeleted(eq(1L), eq(false)))
                .thenReturn(Optional.of(addressToRemove));
        when(userRepository.findByIdAndDeleted(eq(1L), eq(false)))
                .thenReturn(Optional.of(userDb));

        addressToRemove.getUsers().removeIf(user -> user.getId().equals(userDb.getId()));
        userDb.getAddresses().removeIf(address -> address.getId().equals(addressId));

        // WHEN
        try {
            addressService.deleteAddressFromUser(userId, addressId);
        } catch (NotFoundUserException | NotFoundAddressException e) {
            Assertions.fail("Unexpected exception", e);
        }

        // THEN
        Mockito.verify(addressRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("should throw exception if cinema does not exist")
    void test5A() {
        // GIVEN
        var cinemaId = 1L;
        var address = getAddress();

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(anyLong(), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> addressService.addCinemaAddress(eq(cinemaId), eq(address)))
                .isInstanceOf(NotFoundCinemaException.class);

    }

    @Test
    @DisplayName("should throw exception if cinema is already assigned to another address")
    void test6A() {
        // GIVEN
        var cinema = getCinema();
        var address = getAddress();
        cinema.setAddress(address);

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(anyLong(), eq(false)))
                .thenReturn(Optional.of(cinema));

        // THEN
        assertThatThrownBy(() -> addressService.addCinemaAddress(anyLong(), eq(address)))
                .isInstanceOf(NotValidAddressException.class);
    }


    @Test
    @DisplayName("should add address for cinema and invoke save ethod")
    void tes7A() {
        // GIVEN
        var cinemaId = 1L;
        Address address = getAddress();
        Cinema cinema = getCinema();
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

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
    @DisplayName("should update address for cinema and invoke save method twice")
    void tes8A() {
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
    @DisplayName("should throw exception if address for cinema does not exist")
    void tes9A() {
        // GIVEN
        var cinemaId = 1L;

        // WHEN
        when(addressRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> addressService.getAddressByCinemaId(cinemaId))
                .isInstanceOf(NotFoundAddressException.class);
    }

    @Test
    @DisplayName("should return address for cinema")
    void tes9B() {
        // GIVEN
        var cinemaId = 1L;
        var address = getAddress();

        when(addressRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(address));

        // WHEN
        Address returnedAddress;

        try {
            returnedAddress = addressService.getAddressByCinemaId(cinemaId);
        } catch (NotFoundAddressException e) {
            fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(address, returnedAddress, "No address for cinema");
    }

    @Test
    @DisplayName("should throw exception if address for delete does not exist")
    void tes10A() {
        // GIVEN
        var addressId = 1L;

        // WHEN
        when(addressRepository.findByIdAndDeleted(eq(addressId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> addressService.deleteAddressFromCinema(addressId))
                .isInstanceOf(NotFoundAddressException.class);
    }

    @Test
    @DisplayName("should throw exception address is not assigned to cinema")
    void tes11A() {
        // GIVEN
        var addressId = 1L;
        var address = getAddress();
        address.setCinema(null);

        // WHEN
        when(addressRepository.findByIdAndDeleted(eq(addressId), eq(false)))
                .thenReturn(Optional.of(address));

        // THEN
        assertThatThrownBy(() -> addressService.deleteAddressFromCinema(addressId))
                .isInstanceOf(NotValidAddressException.class);
    }

    @Test
    @DisplayName("should delete address from cinema and invoke save method only once")
    void tes11B() {
        // GIVEN
        var addressId = 1L;
        var address = getAddress();
        var cinema = getCinema();
        address.setCinema(cinema);

        // WHEN
        when(addressRepository.findByIdAndDeleted(eq(addressId), eq(false)))
                .thenReturn(Optional.of(address));

        try {
            addressService.deleteAddressFromCinema(addressId);
        } catch (NotFoundAddressException | NotValidAddressException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Mockito.verify(addressRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("should delete address from cinema")
    void tes11C() {
        // GIVEN
        var addressId = 1L;
        var address = getAddress();
        var cinema = getCinema();
        address.setCinema(cinema);

        // WHEN
        when(addressRepository.findByIdAndDeleted(eq(addressId), eq(false)))
                .thenReturn(Optional.of(address));

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Address addressArg = invocation.getArgument(0);
            addressArg.setCinema(null);
            executed[0] = true;
            return addressArg;
        }).when(addressRepository).save(any());

        try {
            addressService.deleteAddressFromCinema(addressId);
        } catch (NotFoundAddressException | NotValidAddressException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "Address has not been saved");
    }

    @Test
    @DisplayName("should throw exception address does not exist for cinema")
    void tes11D() {
        // GIVEN
        var addressId = 1L;

        // WHEN
        when(addressRepository.findByIdAndDeleted(eq(addressId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> addressService.deleteAddressFromCinema(addressId))
                .isInstanceOf(NotFoundAddressException.class);
    }

    @Test
    @DisplayName("should return address by id")
    void tes11E() {
        // WHEN
        var addressId = 1L;
        var address = getAddress();

        when(addressRepository.findByIdAndDeleted(eq(addressId), eq(false)))
                .thenReturn(Optional.of(address));

        // WHEN
        Address returnedAddress;

        try {
            returnedAddress = addressService.getById(addressId);
        } catch (NotFoundAddressException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(address, returnedAddress, "address should be equal");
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
