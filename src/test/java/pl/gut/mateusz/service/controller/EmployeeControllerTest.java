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
import pl.gut.mateusz.domain.dto.CinemaDto;
import pl.gut.mateusz.domain.dto.EmployeeDto;
import pl.gut.mateusz.domain.enums.EmployeeRole;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.repository.EmployeeRepository;
import pl.gut.mateusz.repository.RoleRepository;
import pl.gut.mateusz.service.TestUtils;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private CinemaRepository cinemaRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    @DisplayName("should add Employee")
    void test1A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);
        CinemaDto cinemaDto = CinemaDto.builder().id(cinema.getId()).name(cinema.getName()).build();
        EmployeeDto employeeDto = getEmployeeDto();
        employeeDto.setCinemaDto(cinemaDto);

        mockMvc.perform(post("/api/employees")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(employeeDto)))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method add Employee")
    void test1B() throws Exception {
        CinemaDto cinemaDto = CinemaDto.builder().id(1L).name("mockedName").build();
        EmployeeDto employeeDto = getEmployeeDto();
        employeeDto.setCinemaDto(cinemaDto);

        mockMvc.perform(post("/api/employees")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(employeeDto)))
                .andExpect(status().is(404));
    }


    @Test
    @DisplayName("should update Employee")
    void test2A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);
        Employee employee = getEmployee();
        employeeRepository.save(employee);

        CinemaDto cinemaDto = CinemaDto.builder().id(cinema.getId()).name(cinema.getName()).build();
        EmployeeDto employeeDto = getEmployeeDto();
        employeeDto.setCinemaDto(cinemaDto);
        employeeDto.setName("newMockedName");

        mockMvc.perform(put("/api/employees/" + employee.getId())
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(employeeDto)))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method update Employee")
    void test2B() throws Exception {
        mockMvc.perform(put("/api/employees/1")
                .header("Authorization", TestUtils.JWT_SELLER)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(getEmployeeDto())))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should update Cinema for Employee")
    void test3A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);
        Cinema cinemaToUpdate = Cinema.builder().name("mockedCinemaUpdate").build();
        cinemaRepository.save(cinemaToUpdate);
        Employee employee = getEmployee();
        employeeRepository.save(employee);
        employee.setCinema(cinema);
        employeeRepository.save(employee);

        mockMvc.perform(put("/api/employees/" + employee.getId() + "/cinemas/" + cinemaToUpdate.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method change Cinema For Employee if Cinema to update does not exist")
    void test3B() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        Employee employee = getEmployee();
        employeeRepository.save(employee);
        employee.setCinema(cinema);
        employeeRepository.save(employee);

        mockMvc.perform(put("/api/employees/" + employee.getId() + "/cinemas/2")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should return Employee by id")
    void test4A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        Employee employee = getEmployee();
        employeeRepository.save(employee);
        employee.setCinema(cinema);
        employeeRepository.save(employee);

        mockMvc.perform(put("/api/employees/" + employee.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method get Employee by id")
    void test4B() throws Exception {
        mockMvc.perform(get("/api/employees/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }


    @Test
    @DisplayName("should return page of Employee by Cinema")
    void test5A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);
        Set<Employee> employees = getEmployeeSet();
        employeeRepository.saveAll(employees);

        employees.stream().peek(employee -> {
            employee.setCinema(cinema);
            employeeRepository.save(employee);
        });

        mockMvc.perform(get("/api/employees/cinemas/" + cinema.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should return page of Employee")
    void test6A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);
        Set<Employee> employees = getEmployeeSet();
        employeeRepository.saveAll(employees);

        employees.stream().peek(employee -> {
            employee.setCinema(cinema);
            employeeRepository.save(employee);
        });

        mockMvc.perform(get("/api/employees")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should change Employee password")
    void test7A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        Employee employee = getEmployee();
        employee.setEmail("employee@gmail.com");
        employeeRepository.save(employee);
        employee.setCinema(cinema);
        employeeRepository.save(employee);

        mockMvc.perform(put("/api/employees/password")
                .header("Authorization", TestUtils.JWT_EMPLOYEE)
                .param("password", "newMockedPassword")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by change Employee password")
    void test7B() throws Exception {
        mockMvc.perform(put("/api/employees/password")
                .param("password", "newMockedPassword")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should delete Employee by id")
    void test8A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        Employee employee = getEmployee();
        employee.setEmail("employee@gmail.com");
        employeeRepository.save(employee);
        employee.setCinema(cinema);
        employeeRepository.save(employee);

        mockMvc.perform(delete("/api/employees/" + employee.getId())
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method delete Employee by id")
    void test8B() throws Exception {
        mockMvc.perform(delete("/api/employees/1")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should activate Employee by id")
    void test9A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        Employee employee = getEmployee();
        employee.setEmail("employee@gmail.com");
        employeeRepository.save(employee);
        employee.setCinema(cinema);
        employeeRepository.save(employee);

        mockMvc.perform(put("/api/employees/" + employee.getId() + "/activation")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method activate Employee by id")
    void test9B() throws Exception {
        mockMvc.perform(put("/api/employees/1/activation")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should deactivate Employee by id")
    void test10A() throws Exception {
        Cinema cinema = getCinema();
        cinemaRepository.save(cinema);

        Employee employee = getEmployee();
        employee.setEmail("employee@gmail.com");
        employeeRepository.save(employee);
        employee.setCinema(cinema);
        employeeRepository.save(employee);

        mockMvc.perform(put("/api/employees/" + employee.getId() + "/deactivation")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method deactivate Employee by id")
    void test10B() throws Exception {
        mockMvc.perform(put("/api/employees/1/deactivation")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(404));
    }

    @Test
    @DisplayName("should change Role of Employee")
    void test11A() throws Exception {
        Employee employee = getEmployee();
        employee.setDeleted(false);
        employeeRepository.save(employee);

        Role employeeRole = Role.builder().name(EmployeeRole.EMPLOYEE.getStrName()).build();
        roleRepository.save(employeeRole);
        Role managerRole = Role.builder().name(EmployeeRole.MANAGER.getStrName()).build();
        roleRepository.save(managerRole);

        Set<Role> roles = new HashSet<>();
        roles.add(employeeRole);
        employee.setRoles(roles);
        employeeRepository.save(employee);


        mockMvc.perform(put("/api/employees/" + employee.getId() + "/role")
                .contentType(MediaType.APPLICATION_JSON)
                .param("role", String.valueOf(EmployeeRole.MANAGER))
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(200));
    }

    @Test
    @DisplayName("should throw exception by method changeRole Employee")
    void test11B() throws Exception {
        mockMvc.perform(put("/api/employees/1/role")
                .contentType(MediaType.APPLICATION_JSON)
                .param("role", "ROLE_MANAGER")
                .header("Authorization", TestUtils.JWT_ADMIN)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(400));
    }

    private Employee getEmployee() {
        return Employee.builder()
                .name("mockedName")
                .surname("mockedSurname")
                .password("mockedPassword1")
                .email("mockedEmail@gmail.com")
                .birthDate(LocalDate.now().minusYears(20))
                .build();
    }

    private EmployeeDto getEmployeeDto() {
        return EmployeeDto.builder()
                .name("mockedNameDto")
                .surname("mockedSurnameDto")
                .email("mockedEmailDto@gmail.com")
                .password("mockedPassword")
                .birthDate("2000-01-01")
                .build();
    }


    private Set<Employee> getEmployeeSet() {
        return Set.of(
                Employee.builder()
                        .name("mockedName1")
                        .surname("mockedSurname1")
                        .email("mockedEmail1@gmail.com")
                        .password("mockedPassword")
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
