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
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dto.CinemaDto;
import pl.gut.mateusz.repository.AddressRepository;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.service.TestUtils;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class CinemaControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CinemaRepository cinemaRepository;

    @Autowired
    private AddressRepository addressRepository;


    @Test
    @DisplayName("should save Cinema")
    void test1A() throws Exception {
        mockMvc.perform(post("/api/cinemas")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getCinemaDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if Cinema already exists in database with save method")
    public void test1B() throws Exception {
        Cinema cinema = Cinema.builder().name(getCinemaDto().getName()).build();
        cinemaRepository.save(cinema);

        mockMvc.perform(post("/api/cinemas")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getCinemaDto())))
                .andExpect(status().is(400));
    }

    @Test
    @DisplayName("should update Cinema")
    void test2A() throws Exception {
        Cinema cinema = cinemaRepository.save(getCinema());

        mockMvc.perform(put("/api/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getCinemaDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if Cinema does not exists with update method")
    void test2B() throws Exception {
        mockMvc.perform(put("/api/cinemas/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getCinemaDto())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return Cinema by id")
    void test3A() throws Exception {
        Cinema cinema = cinemaRepository.save(getCinema());

        mockMvc.perform(get("/api/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if Cinema does not exist by get method")
    void test3B() throws Exception {
        mockMvc.perform(get("/api/cinemas/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should delete Cinema by id")
    void test4A() throws Exception {
        Cinema cinema = cinemaRepository.save(getCinema());

        mockMvc.perform(delete("/api/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if Cinema does not exist with delete method")
    void test4B() throws Exception {

        mockMvc.perform(delete("/api/cinemas/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return Cinema page by city")
    void test5A() throws Exception {
        String city = "mockedCity";

        Cinema cinema1 = Cinema.builder().name("cinema1").build();
        cinemaRepository.save(cinema1);
        Address address1 = Address.builder().street("street1").city(city).build();
        addressRepository.save(address1);
        cinema1.setAddress(address1);
        address1.setCinema(cinema1);
        cinemaRepository.save(cinema1);
        addressRepository.save(address1);
        address1.setCinema(cinema1);
        addressRepository.save(address1);


        Cinema cinema2 = Cinema.builder().name("cinema2").build();
        cinemaRepository.save(cinema2);
        Address address2 = Address.builder().street("street2").city(city).build();
        addressRepository.save(address2);
        cinemaRepository.save(cinema2);
        cinema2.setAddress(address2);
        address2.setCinema(cinema2);
        addressRepository.save(address2);


        Cinema cinema3 = Cinema.builder().name("cinema3").build();
        cinemaRepository.save(cinema3);
        Address address3 = Address.builder().street("street3").city(city).build();
        addressRepository.save(address3);
        cinemaRepository.save(cinema3);
        cinema3.setAddress(address3);
        address3.setCinema(cinema3);
        addressRepository.save(address3);


        Cinema cinema4 = Cinema.builder().name("cinema4").build();
        cinemaRepository.save(cinema4);
        Address address4 = Address.builder().street("street4").city(city).build();
        addressRepository.save(address4);
        cinemaRepository.save(cinema4);
        cinema4.setAddress(address4);
        address4.setCinema(cinema4);
        addressRepository.save(address4);


        mockMvc.perform(get("/api/cinemas")
                .contentType(MediaType.APPLICATION_JSON)
                .param("city", city)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return Cinema set by city")
    void test6A() throws Exception {
        String city = "mockedCity";

        Cinema cinema1 = Cinema.builder().name("cinema1").build();
        cinemaRepository.save(cinema1);
        Address address1 = Address.builder().street("street1").city(city).build();
        addressRepository.save(address1);
        cinema1.setAddress(address1);
        address1.setCinema(cinema1);
        cinemaRepository.save(cinema1);
        addressRepository.save(address1);
        address1.setCinema(cinema1);
        addressRepository.save(address1);


        Cinema cinema2 = Cinema.builder().name("cinema2").build();
        cinemaRepository.save(cinema2);
        Address address2 = Address.builder().street("street2").city(city).build();
        addressRepository.save(address2);
        cinemaRepository.save(cinema2);
        cinema2.setAddress(address2);
        address2.setCinema(cinema2);
        addressRepository.save(address2);


        Cinema cinema3 = Cinema.builder().name("cinema3").build();
        cinemaRepository.save(cinema3);
        Address address3 = Address.builder().street("street3").city(city).build();
        addressRepository.save(address3);
        cinemaRepository.save(cinema3);
        cinema3.setAddress(address3);
        address3.setCinema(cinema3);
        addressRepository.save(address3);


        Cinema cinema4 = Cinema.builder().name("cinema4").build();
        cinemaRepository.save(cinema4);
        Address address4 = Address.builder().street("street4").city(city).build();
        addressRepository.save(address4);
        cinemaRepository.save(cinema4);
        cinema4.setAddress(address4);
        address4.setCinema(cinema4);
        addressRepository.save(address4);


        mockMvc.perform(get("/api/cinemas/cities")
                .contentType(MediaType.APPLICATION_JSON)
                .param("city", city))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return all Cinemas")
    void test7A() throws Exception {
        String city = "mockedCity";

        Cinema cinema1 = Cinema.builder().name("cinema1").build();
        cinemaRepository.save(cinema1);
        Address address1 = Address.builder().street("street1").city(city).build();
        addressRepository.save(address1);
        cinema1.setAddress(address1);
        address1.setCinema(cinema1);
        cinemaRepository.save(cinema1);
        addressRepository.save(address1);
        address1.setCinema(cinema1);
        addressRepository.save(address1);


        Cinema cinema2 = Cinema.builder().name("cinema2").build();
        cinemaRepository.save(cinema2);
        Address address2 = Address.builder().street("street2").city(city).build();
        addressRepository.save(address2);
        cinemaRepository.save(cinema2);
        cinema2.setAddress(address2);
        address2.setCinema(cinema2);
        addressRepository.save(address2);


        Cinema cinema3 = Cinema.builder().name("cinema3").build();
        cinemaRepository.save(cinema3);
        Address address3 = Address.builder().street("street3").city(city).build();
        addressRepository.save(address3);
        cinemaRepository.save(cinema3);
        cinema3.setAddress(address3);
        address3.setCinema(cinema3);
        addressRepository.save(address3);


        Cinema cinema4 = Cinema.builder().name("cinema4").build();
        cinemaRepository.save(cinema4);
        Address address4 = Address.builder().street("street4").city(city).build();
        addressRepository.save(address4);
        cinemaRepository.save(cinema4);
        cinema4.setAddress(address4);
        address4.setCinema(cinema4);
        addressRepository.save(address4);


        mockMvc.perform(get("/api/cinemas/all")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    private Cinema getCinema() {
        return Cinema.builder()
                .name("CinemaMock")
                .build();
    }

    private CinemaDto getCinemaDto() {
        return CinemaDto.builder()
                .name("CinemaMockDto")
                .build();
    }
}
