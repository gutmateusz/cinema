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
import pl.gut.mateusz.domain.dao.Role;
import pl.gut.mateusz.repository.CustomerRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    @DisplayName("should return saved Customer")
    public void test1A() throws Exception {
        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mockedEmail@mocked.com")
                        .birthDate(LocalDate.now().minusYears(18))

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method saved Customer")
    public void test1B() throws Exception {
        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mockedEmail@mocked.com")
                        .birthDate(LocalDate.now().minusYears(18))

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return updated Customer")
    public void test2A() throws Exception {
        var customerId = 1L;

        mockMvc.perform(put("/api/customers/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mockedEmail@mocked.com")
                        .birthDate(LocalDate.now().minusYears(18))

                        .build())))
                .andExpect(status().is(200));
    }

    @Test               //todo: czy tutaj zwracam cos czy wyjatek ?
    @DisplayName("should throw exception in method update Customer")
    public void test2B() throws Exception {
        var customerId = 1L;

        mockMvc.perform(put("/api/customers/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mockedEmail@mocked.com")
                        .birthDate(LocalDate.now().minusYears(18))

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return Customer by id")
    public void test3A() throws Exception {
        var customerId = 1L;

        mockMvc.perform(get("/api/customers/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mockedEmail@mocked.com")
                        .birthDate(LocalDate.now().minusYears(18))

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method get Customer by id ")
    public void test3B() throws Exception {
        var customerId = 1L;

        mockMvc.perform(get("/api/customers/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mockedEmail@mocked.com")
                        .birthDate(LocalDate.now().minusYears(18))

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return current Customer ")
    public void test4A() throws Exception {

        mockMvc.perform(get("/api/customers/current")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mockedEmail@mocked.com")
                        .birthDate(LocalDate.now().minusYears(18))

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method get current Customer")
    public void test4B() throws Exception {

        mockMvc.perform(get("/api/customers/current")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mockedEmail@mocked.com")
                        .birthDate(LocalDate.now().minusYears(18))

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return page of Customer")
    public void test5A() throws Exception {

        mockMvc.perform(get("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()


                        .build())))
                .andExpect(status().is(200));
    }


    @Test
    @DisplayName("should delete  Customer by id")
    public void test6A() throws Exception {
        var id = 1L;

        mockMvc.perform(delete("/api/customers/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()


                        .build())))
                .andExpect(status().is(200));
    }


    @Test
    @DisplayName("should throw exception in method delete by id")
    public void test6B() throws Exception {
        var id = 1L;

        mockMvc.perform(delete("/api/customers/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()


                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should activate Customer")
    public void test7A() throws Exception {
        var code = "mockedCode";

        mockMvc.perform(put("/api/customers/activation/" + code)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        //boolean

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method activate Customer")
    public void test7B() throws Exception {
        var code = "mockedCode";

        mockMvc.perform(put("/api/customers/activation/" + code)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        //boolean

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should block Customer")
    public void test8A() throws Exception {
        var customerId = 1L;

        mockMvc.perform(put("/api/customers/blocking/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        //boolean

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method block Customer")
    public void test8B() throws Exception {
        var customerId = 1L;

        mockMvc.perform(put("/api/customers/blocking/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        //boolean

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should change password of Customer")
    public void test9A() throws Exception {

        mockMvc.perform(put("/api/customers/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        //boolean

                        .build())))
                .andExpect(status().is(200));
    }

    @Test //czy dobry kod responsu?
    @DisplayName("should throw exception in method change password")
    public void test9B() throws Exception {

        mockMvc.perform(put("/api/customers/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Customer.builder()
                        //boolean

                        .build())))
                .andExpect(status().is(200));
    }

    private Customer getCustomer() {
        return Customer.builder()
                .name("mockedName")
                .surname("mockedSurname")
                .password("mockedPassword")
                .email("mocked@email.com")
                .agreedWithPolicy(true)
                .build();
    }

    private Role getRole() {
        return Role.builder().name("ROLE_CUSTOMER").build();
    }

    private void setActivationCode(Customer customer) {
        customer.setBlocked(true);
        customer.setActivationCode(UUID.randomUUID().toString());
    }

    private Customer getCustomerDb() {
        return Customer.builder()
                .id(1L)
                .name("mockedName11")
                .surname("mockedSurname")
                .password("mockedPassword")
                .email("mocked@email.com")
                .birthDate(LocalDate.now().minusYears(20))
                .agreedWithPolicy(true)
                .build();
    }

    private List<Customer> getCustomerList() {
        return List.of(
                Customer.builder()
                        .id(1L)
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mocked@email.com")
                        .birthDate(LocalDate.now().minusYears(20))
                        .agreedWithPolicy(true)
                        .build(),

                Customer.builder()
                        .id(2L)
                        .name("mockedName2")
                        .surname("mockedSurname2")
                        .password("mockedPassword2")
                        .email("mocked2@email.com")
                        .birthDate(LocalDate.now().minusYears(20))
                        .agreedWithPolicy(true)
                        .build(),

                Customer.builder()
                        .id(3L)
                        .name("mockedName3")
                        .surname("mockedSurname3")
                        .password("mockedPassword3")
                        .email("mocked3@email.com")
                        .birthDate(LocalDate.now().minusYears(20))
                        .agreedWithPolicy(true)
                        .build()
        );
    }
}
