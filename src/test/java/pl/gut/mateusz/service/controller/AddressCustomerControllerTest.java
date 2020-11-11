package pl.gut.mateusz.service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.User;
import pl.gut.mateusz.domain.dto.AddressDto;
import pl.gut.mateusz.repository.AddressRepository;
import pl.gut.mateusz.repository.UserRepository;
import pl.gut.mateusz.service.TestUtils;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ActiveProfiles("test")
@Transactional
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class AddressCustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository<User> userRepository;


    @Test
    @DisplayName("should save an address for User")
    void test1A() throws Exception {
        // GIVEN
        User user = userRepository.save(getUser());
        Address addressToSave = getAddress();
        Address addressDb = getAddress();
        addressRepository.save(addressToSave);

        Set<User> users = new HashSet<>();
        users.add(user);
        addressDb.setUsers(users);

        Set<Address> addresses = new HashSet<>();
        addresses.add(getAddress());
        user.setAddresses(addresses);


        mockMvc.perform(post("/api/addresses/users")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getAddressDto())))
                .andExpect(status().is(200));

    }

    @Test
    @DisplayName("should throw exception during saving address for User")
    void test1B() throws Exception {
        mockMvc.perform(post("/api/addresses/users")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getAddressDto())))
                .andExpect(status().is(404));
    }


    @Test
    @DisplayName("should update address for User")
    void test2A() throws Exception {
        // GIVEN
        User user = userRepository.save(getUser());
        Address savedAddress = addressRepository.save(getAddress());

        Set<User> users = new HashSet<>();
        users.add(user);

        savedAddress.setUsers(users);
        addressRepository.save(savedAddress);

        Set<Address> addresses = new HashSet<>();
        addresses.add(getAddress());
        user.setAddresses(addresses);

        AddressDto addressDtoToUpdate = getAddressDto();
        addressDtoToUpdate.setId(savedAddress.getId());

        mockMvc.perform(post("/api/addresses/users")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(addressDtoToUpdate)))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by update address method for User")
    void test2B() throws Exception {

        mockMvc.perform(post("/api/addresses/users")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getAddressDto())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return Addresses for User")
    void test3A() throws Exception {
        // GIVEN
        User user = userRepository.save(getUser());
        Address savedAddress = addressRepository.save(getAddress());
        Set<User> users = new HashSet<>();
        users.add(user);
        savedAddress.setUsers(users);
        addressRepository.save(savedAddress);
        Set<Address> addresses = new HashSet<>();
        addresses.add(getAddress());
        user.setAddresses(addresses);
        AddressDto addressDtoToUpdate = getAddressDto();
        addressDtoToUpdate.setId(savedAddress.getId());

        mockMvc.perform(get("/api/addresses/users/" + user.getId())
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by get method Addresses for User")
    void test3B() throws Exception {
        // GIVEN
        User user = userRepository.save(getUser());

        mockMvc.perform(get("/api/addresses/users/1" + user.getId())
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(403));
    }

    @Test
    @DisplayName("should delete user address")
    void test4A() throws Exception {
        // GIVEN
        User user = userRepository.save(getUser());
        Address savedAddress = addressRepository.save(getAddress());
        Set<User> users = new HashSet<>();
        users.add(user);
        savedAddress.setUsers(users);
        addressRepository.save(savedAddress);
        Set<Address> addresses = new HashSet<>();
        addresses.add(getAddress());
        user.setAddresses(addresses);
        AddressDto addressDtoToUpdate = getAddressDto();
        addressDtoToUpdate.setId(savedAddress.getId());

        mockMvc.perform(delete("/api/addresses/" + savedAddress.getId() + "/users/" + user.getId())
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method delete user address")
    void test4B() throws Exception {
        // GIVEN
        User user = userRepository.save(getUser());

        mockMvc.perform(delete("/api/addresses/1/users/" + user.getId())
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(403));
    }

    private User getUser() {
        return User.builder()
                .name("User")
                .surname("User")
                .email("test@gmail.com")
                .birthDate(LocalDate.of(2000, 1, 1))
                .blocked(false)
                .build();
    }

    private Address getAddress() {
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

    private AddressDto getAddressDto() {
        return AddressDto.builder()
                .street("mocked2Street")
                .number(2)
                .secondNumber(2)
                .code(22222)
                .city("mockedCity2")
                .country("mockedCountry2")
                .build();
    }
}
