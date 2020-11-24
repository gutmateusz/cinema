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
import pl.gut.mateusz.domain.dto.AddressDto;
import pl.gut.mateusz.repository.AddressRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.TestUtils;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@Transactional
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class AddressCinemaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private CinemaRepository cinemaRepository;

    @Test
    @DisplayName("should add address for cinema")
    void test1A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        mockMvc.perform(post("/api/addresses/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getAddressDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if cinema has already address")
    void test5B() throws Exception {
        mockMvc.perform(post("/api/addresses/cinemas/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getAddressDto())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should update address for cinema")
    void test6A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);
        Address address = getAddress();
        addressRepository.save(address);

        cinema.setAddress(address);
        cinemaRepository.save(cinema);
        address.setCinema(cinema);
        addressRepository.save(address);

        mockMvc.perform(put("/api/addresses/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getAddressDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception another cinema has given address")
    void test6B() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);
        Address address = getAddress();
        addressRepository.save(address);

        cinema.setAddress(address);
        cinemaRepository.save(cinema);

        mockMvc.perform(put("/api/addresses/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getAddressDto())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return address for cinema")
    void test7A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);
        Address address = getAddress();
        addressRepository.save(address);

        cinema.setAddress(address);
        cinemaRepository.save(cinema);
        address.setCinema(cinema);
        addressRepository.save(address);

        mockMvc.perform(get("/api/addresses/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if address for cinema does not exist")
    void test7B() throws Exception {
        mockMvc.perform(get("/api/addresses/cinemas/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should delete address from cinema")
    void test8A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);
        Address address = getAddress();
        addressRepository.save(address);

        cinema.setAddress(address);
        cinemaRepository.save(cinema);
        address.setCinema(cinema);
        addressRepository.save(address);

        mockMvc.perform(delete("/api/addresses/" + address.getId() + "/cinemas")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if can not delete address from cinema")
    void test8B() throws Exception {
        mockMvc.perform(delete("/api/addresses/1/cinemas")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    private Cinema getCinema() {
        return Cinema.builder()
                .name("CinemaMock")
                .build();
    }

    private Address getAddress() {
        return Address.builder()
                .street("Street2")
                .number(2)
                .secondNumber(2)
                .code(22222)
                .city("City2")
                .country("Country2")
                .build();
    }

    private AddressDto getAddressDto() {
        return AddressDto.builder()
                .street("mockedStreet")
                .number(1)
                .secondNumber(1)
                .code(11111)
                .city("mockedCity")
                .country("mockedCountry")
                .build();
    }
}
