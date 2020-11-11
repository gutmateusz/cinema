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
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dao.Role;
import pl.gut.mateusz.domain.enums.EmployeeRole;
import pl.gut.mateusz.repository.EmployeeRepository;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    @DisplayName("should return saved Employee")
    public void test1A() throws Exception {
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method add Employee")
    public void test1B() throws Exception {
        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        // zwrot status
                        .build())))
                .andExpect(status().is(200));
    }


    @Test
    @DisplayName("should return updated Employee")
    public void test2A() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method update Employee")
    public void test2B() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return boolean ?? with updated Cinema")
    public void test3A() throws Exception {
        var employeeId = 1L;
        var cinemaId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId + "/cinemas/" + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method changeCinemaForEmployee Employee")
    public void test3B() throws Exception {
        var employeeId = 1L;
        var cinemaId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId + "/cinemas/" + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return  Employee by id")
    public void test4A() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method get Employee by id")
    public void test4B() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }


    @Test
    @DisplayName("should return page of Employee by cinemaId")
    public void test5A() throws Exception {
        var cinemaId = 1L;

        mockMvc.perform(post("/api/employees/cinemas/" + cinemaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return page of Employee")
    public void test6A() throws Exception {

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should change Employee password")
    public void test7A() throws Exception {

        mockMvc.perform(post("/api/employees/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should delete Employee by id")
    public void test8A() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method delete Employee by id")
    public void test8B() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees" + employeeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should activate Employee by id")
    public void test9A() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId + "/activation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method activateByManager  Employee by id")
    public void test9B() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId + "/activation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should deactivate Employee by id")
    public void test10A() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId + "/deactivation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method deactivateByManager  Employee by id")
    public void test10B() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/eemployees/" + employeeId + "/deactivation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should change Role of Employee")
    public void test11A() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId + "/role")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception in method changeRole  Employee")
    public void test11B() throws Exception {
        var employeeId = 1L;

        mockMvc.perform(post("/api/employees/" + employeeId + "/role")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(Employee.builder()

                        .build())))
                .andExpect(status().is(200));
    }

    private Employee getEmployee() {
        return Employee.builder()
                .name("mockedName")
                .surname("mockedSurname")
                .password("mockedPassword1")
                .email("mockedEmail@gmail.com")
                .build();
    }

    private Employee getEmployeeDb() {
        return Employee.builder()
                .id(1L)
                .name("mockedNameDb")
                .surname("mockedSurnameDb")
                .email("mockedEmailDb@gmail.com")
                .build();
    }

    private Role getRole() {
        return Role.builder().id(1L).name(EmployeeRole.EMPLOYEE.getStrName()).build();
    }

    private Set<Employee> getEmployeeSet() {
        return Set.of(
                Employee.builder()
                        .name("mockedName1")
                        .surname("mockedSurname1")
                        .email("mockedEmail1@gmail.com")
                        .build(),

                Employee.builder()
                        .name("mockedName2")
                        .surname("mockedSurname2")
                        .email("mockedEmail2@gmail.com")
                        .build(),

                Employee.builder()
                        .name("mockedName3")
                        .surname("mockedSurname4")
                        .email("mockedEmail3@gmail.com")
                        .build()
        );
    }

    private Cinema getCinema() {
        return Cinema.builder()
                .id(1L)
                .name("mockedCinema")
                .build();
    }
}
