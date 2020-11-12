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
import pl.gut.mateusz.domain.dto.LoyaltyCardDto;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.LoyaltyCardRepository;
import pl.gut.mateusz.service.TestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class LoyaltyCArdControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LoyaltyCardRepository loyaltyCardRepository;

    @Autowired
    private CustomerRepository customerRepository;


    @Test
    @DisplayName("should add LoyaltyCard for Customer")
    void test1A() throws Exception {
        Customer customer = getCustomer();
        customerRepository.save(customer);

        mockMvc.perform(post("/api/loyalty-cards/customers/" + customer.getId())
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method add LoyaltyCard")
    void test1B() throws Exception {
        mockMvc.perform(post("/api/loyalty-cards/customers/1")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should throw exception by method add LoyaltyCard if Customer already has a Loyalty Card")
    void test1C() throws Exception {
        Customer customer = getCustomer();
        customerRepository.save(customer);
        LoyaltyCard loyaltyCard = getLoyaltyCard();
        loyaltyCardRepository.save(loyaltyCard);
        loyaltyCard.setCustomer(customer);
        loyaltyCardRepository.save(loyaltyCard);


        mockMvc.perform(post("/api/loyalty-cards/customers/" + customer.getId())
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(400));
    }

    @Test
    @DisplayName("should return LoyaltyCard by id")
    void test2A() throws Exception {
        Customer customer = getCustomer();
        customer.setEmail("test@gmail.com");
        customerRepository.save(customer);
        LoyaltyCard loyaltyCard = getLoyaltyCard();
        loyaltyCardRepository.save(loyaltyCard);
        loyaltyCard.setCustomer(customer);
        loyaltyCardRepository.save(loyaltyCard);

        mockMvc.perform(get("/api/loyalty-cards/" + loyaltyCard.getId())
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method get by id LoyaltyCard")
    void test2B() throws Exception {
        mockMvc.perform(get("/api/loyalty-cards/1")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(403));
    }

    @Test
    @DisplayName("should return updated LoyaltyCard by id")
    void test3A() throws Exception {
        Customer customer = getCustomer();
        customer.setEmail("test@gmail.com");
        customerRepository.save(customer);
        LoyaltyCard loyaltyCard = getLoyaltyCard();
        loyaltyCardRepository.save(loyaltyCard);
        loyaltyCard.setCustomer(customer);
        loyaltyCardRepository.save(loyaltyCard);

        mockMvc.perform(put("/api/loyalty-cards/" + loyaltyCard.getId())
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getLoyaltyCardDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method update LoyaltyCard")
    void test3B() throws Exception {
        Customer customer = getCustomer();
        customer.setEmail("test@gmail.com");
        customerRepository.save(customer);
        LoyaltyCard loyaltyCard = getLoyaltyCard();
        loyaltyCardRepository.save(loyaltyCard);
        loyaltyCard.setCustomer(customer);
        loyaltyCardRepository.save(loyaltyCard);

        mockMvc.perform(put("/api/loyalty-cards/2")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getLoyaltyCardDto())))
                .andExpect(status().is(403));
    }

    @Test
    @DisplayName("should delete LoyaltyCard by id")
    void test4A() throws Exception {
        Customer customer = getCustomer();
        customer.setEmail("test@gmail.com");
        customerRepository.save(customer);
        LoyaltyCard loyaltyCard = getLoyaltyCard();
        loyaltyCardRepository.save(loyaltyCard);
        loyaltyCard.setCustomer(customer);
        loyaltyCardRepository.save(loyaltyCard);

        mockMvc.perform(delete("/api/loyalty-cards/" + loyaltyCard.getId())
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method delete LoyaltyCard by id")
    void test4B() throws Exception {
        mockMvc.perform(delete("/api/loyalty-cards/1")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return page of LoyaltyCard")
    void test5A() throws Exception {
        Customer customer = getCustomer();
        customerRepository.save(customer);

        Set<LoyaltyCard> loyaltyCards = getLoyaltyCards();
        loyaltyCardRepository.saveAll(loyaltyCards);
        loyaltyCards.stream().peek(loyaltyCard -> {
            loyaltyCard.setCustomer(customer);
            loyaltyCardRepository.save(loyaltyCard);
        });

        mockMvc.perform(post("/api/loyalty-cards/customers/" + customer.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    private LoyaltyCard getLoyaltyCard() {
        return LoyaltyCard.builder()
                .expirationDate(LocalDate.now().plusYears(1))
                .discount(new BigDecimal("0.02"))
                .build();
    }

    private LoyaltyCardDto getLoyaltyCardDto() {
        return LoyaltyCardDto.builder()
                .id(1L)
                .expirationDate("2022-01-01")
                .discount(new BigDecimal("0.09"))
                .build();
    }

    private Customer getCustomer() {
        return Customer.builder()
                .name("mockedName11")
                .surname("mockedSurname")
                .password("mockedPassword")
                .email("mocked@email.com")
                .birthDate(LocalDate.now().minusYears(20))
                .agreedWithPolicy(true)
                .build();
    }

    private Set<LoyaltyCard> getLoyaltyCards() {
        return Set.of(
                LoyaltyCard.builder()
                        .expirationDate(LocalDate.now().plusYears(1))
                        .discount(new BigDecimal("0.02"))
                        .build(),

                LoyaltyCard.builder()
                        .expirationDate(LocalDate.now().plusYears(2))
                        .discount(new BigDecimal("0.03"))
                        .build());
    }
}
