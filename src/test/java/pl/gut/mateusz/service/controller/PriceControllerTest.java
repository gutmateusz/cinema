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
import pl.gut.mateusz.domain.dao.Price;
import pl.gut.mateusz.repository.PriceRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class PriceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("should return added Price")
    public void test1A() throws Exception {
        mockMvc.perform(post("/api/prices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Price.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return updated Price")
    public void test2A() throws Exception {
        mockMvc.perform(post("/api/prices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Price.builder()
// zmienic metode
                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return get Price by id")
    public void test3A() throws Exception {
        var priceId = 1L;
        mockMvc.perform(post("/api/prices/" + priceId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Price.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method get Price by id")
    public void test3B() throws Exception {
        var priceId = 1L;

        mockMvc.perform(post("/api/prices/" + priceId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Price.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return prices by Repertoire id")
    public void test4A() throws Exception {

        mockMvc.perform(post("/api/prices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Price.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method get Price by Repertoire id")
    public void test4B() throws Exception {
        mockMvc.perform(post("/api/prices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Price.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should delete Price by id")
    public void test5A() throws Exception {
        var priceId = 1L;

        mockMvc.perform(post("/api/prices/" + priceId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Price.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method delete Price by id")
    public void test5B() throws Exception {
        var priceId = 1L;

        mockMvc.perform(post("/api/prices/" + priceId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Price.builder()

                        .build())))
                .andExpect(status().is(200));
    }
}
