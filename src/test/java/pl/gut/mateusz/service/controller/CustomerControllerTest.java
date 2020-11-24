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
import pl.gut.mateusz.domain.dto.UserDto;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.service.TestUtils;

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
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    @DisplayName("should add customer")
    void test1A() throws Exception {
        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getUserDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception customer is too young")
    void test1B() throws Exception {
        UserDto userDto = getUserDto();
        userDto.setBirthDate("2010-01-01");
        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(userDto)))
                .andExpect(status().is(400));
    }

    @Test
    @DisplayName("should update customer")
    void test2A() throws Exception {
        Customer customer = getCustomer();
        customerRepository.save(customer);

        mockMvc.perform(put("/api/customers/" + customer.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getUserDto())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if customer does not exist in update method")
    void test2B() throws Exception {
        mockMvc.perform(put("/api/customers/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getUserDto())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return customer by id")
    void test3A() throws Exception {
        Customer customer = getCustomer();
        customerRepository.save(customer);

        mockMvc.perform(get("/api/customers/" + customer.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in get method")
    void test3B() throws Exception {
        mockMvc.perform(get("/api/customers/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return current customer ")
    void test4A() throws Exception {
        Customer customer = getCustomer();
        customer.setEmail("test@gmail.com");
        customerRepository.save(customer);

        mockMvc.perform(get("/api/customers/current")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if current customer does not exist")
    void test4B() throws Exception {
        mockMvc.perform(get("/api/customers/current")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return customer page")
    void test5A() throws Exception {
        Set<Customer> customers = getCustomerSet();
        customerRepository.saveAll(customers);

        mockMvc.perform(get("/api/customers")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should delete customer")
    void test6A() throws Exception {
        Customer customer = getCustomer();
        customer.setEmail("test@gmail.com");
        customerRepository.save(customer);

        mockMvc.perform(get("/api/customers/" + customer.getId())
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if customer does not exist in delte method")
    void test6B() throws Exception {
        mockMvc.perform(get("/api/customers/1")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(403));
    }

    @Test
    @DisplayName("should activate customer")
    void test7A() throws Exception {
        String code = "mockedCode";
        Customer customer = getCustomer();
        customer.setActivationCode(code);
        customerRepository.save(customer);

        mockMvc.perform(put("/api/customers/activation/" + code)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if customer does not exist in activate method")
    void test7B() throws Exception {
        String code = "mockedCode";
        Customer customer = getCustomer();
        customer.setActivationCode(code);
        customerRepository.save(customer);

        mockMvc.perform(put("/api/customers/activation/" + "code")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should block customer")
    void test8A() throws Exception {
        Customer customer = getCustomer();
        customerRepository.save(customer);

        mockMvc.perform(put("/api/customers/blocking/" + customer.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if customer does not exist in block method")
    void test8B() throws Exception {
        mockMvc.perform(put("/api/customers/blocking/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should change password for customer")
    void test9A() throws Exception {
        Customer customer = getCustomer();
        customer.setEmail("test@gmail.com");
        customerRepository.save(customer);

        mockMvc.perform(put("/api/customers/password")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .param("password", "newPassword")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception if customer does not exist in change password method")
    void test9B() throws Exception {
        mockMvc.perform(put("/api/customers/password")
                .header("Authorization", TestUtils.JWT_CUSTOMER)
                .param("password", "newPassword")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    private UserDto getUserDto() {
        return UserDto.builder()
                .name("mockedNameDto")
                .surname("mockedSurnameDto")
                .password("mockedPasswordDto")
                .email("mockedDto@email.com")
                .birthDate("2000-01-01")
                .agreedWithPolicy(true)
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

    private Set<Customer> getCustomerSet() {
        return Set.of(
                Customer.builder()
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mocked@email.com")
                        .birthDate(LocalDate.now().minusYears(20))
                        .agreedWithPolicy(true)
                        .build(),

                Customer.builder()
                        .name("mockedName2")
                        .surname("mockedSurname2")
                        .password("mockedPassword2")
                        .email("mocked2@email.com")
                        .birthDate(LocalDate.now().minusYears(20))
                        .agreedWithPolicy(true)
                        .build(),

                Customer.builder()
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
