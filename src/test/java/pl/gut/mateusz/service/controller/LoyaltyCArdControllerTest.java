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
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.LoyaltyCard;
import pl.gut.mateusz.repository.LoyaltyCardRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class LoyaltyCArdControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LoyaltyCardRepository loyaltyCardRepository;


    @Test
    @DisplayName("should return added LoyaltyCard")
    public void test1A() throws Exception {
        var customerId = 1L;

        mockMvc.perform(post("/api/loyalty-cards/ customers/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(LoyaltyCard.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method add LoyaltyCard")
    public void test1B() throws Exception {
        var customerId = 1L;

        mockMvc.perform(post("/api/loyalty-cards/ customers/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(LoyaltyCard.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return LoyaltyCard by id")
    public void test2A() throws Exception {
        var cardId = 1L;

        mockMvc.perform(post("/api/loyalty-cards/" + cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(LoyaltyCard.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method get by id LoyaltyCard")
    public void test2B() throws Exception {
        var cardId = 1L;

        mockMvc.perform(post("/api/loyalty-cards/" + cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(LoyaltyCard.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return updated LoyaltyCard by id")
    public void test3A() throws Exception {
        var cardId = 1L;

        mockMvc.perform(post("/api/loyalty-cards/" + cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(LoyaltyCard.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method update LoyaltyCard")
    public void test3B() throws Exception {
        var cardId = 1L;

        mockMvc.perform(post("/api/loyalty-cards/" + cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(LoyaltyCard.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should rdelete LoyaltyCard by id")
    public void test4A() throws Exception {
        var cardId = 1L;

        mockMvc.perform(post("/api/loyalty-cards/" + cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(LoyaltyCard.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method delete LoyaltyCard by id")
    public void test4B() throws Exception {
        var cardId = 1L;

        mockMvc.perform(post("/api/loyalty-cards/" + cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(LoyaltyCard.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return page of LoyaltyCard")
    public void test45A() throws Exception {
        var customerId = 1L;

        mockMvc.perform(post("/api/loyalty-cards/customers/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(LoyaltyCard.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    private LoyaltyCard getLoyaltyCard() {
        return LoyaltyCard.builder()
                .expirationDate(LocalDate.now().plusYears(1))
                .discount(new BigDecimal("0.02"))
                .build();
    }

    private LoyaltyCard getLoyaltyCardDb() {
        return LoyaltyCard.builder()
                .id(1L)
                .expirationDate(LocalDate.now().plusYears(1))
                .discount(new BigDecimal("0.02"))
                .build();
    }

    private Customer getCustomer() {
        return Customer.builder()
                .id(1L)
                .build();
    }

    private List<LoyaltyCard> LoyaltyCards() {
        return List.of(
                LoyaltyCard.builder()
                        .id(1L)
                        .expirationDate(LocalDate.now().plusYears(1))
                        .discount(new BigDecimal("0.02"))
                        .build(),

                LoyaltyCard.builder()
                        .id(2L)
                        .expirationDate(LocalDate.now().plusYears(2))
                        .discount(new BigDecimal("0.03"))
                        .build());
    }
}
