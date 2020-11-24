package pl.gut.mateusz.service.service;

import com.google.common.collect.Sets;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dao.Role;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundEmployeeException;
import pl.gut.mateusz.exception.NotValidEmployeeException;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.repository.EmployeeRepository;
import pl.gut.mateusz.repository.RoleRepository;
import pl.gut.mateusz.service.impl.EmployeeServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private CinemaRepository cinemaRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;


    @Test
    @DisplayName("should throw exception if cinema for add method does not exist")
    void test1A() {
        // GIVEN
        var employee = getEmployee();
        var cinema = getCinema();
        employee.setCinema(cinema);

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(employee.getCinema().getId()), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> employeeService.add(employee)).isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should throw exception if employee already exists")
    void test1B() {
        // GIVEN
        var employee = getEmployee();
        employee.setBirthDate(LocalDate.now().minusYears(20));
        employee.setDeleted(false);
        var cinema = getCinema();
        employee.setCinema(cinema);

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(employee.getCinema().getId()), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(employeeRepository.findByNameAndSurnameAndBirthDateAndEmail(
                eq(employee.getName()), eq(employee.getSurname()), eq(employee.getBirthDate()), eq(employee.getEmail())
        )).thenReturn(Optional.of(employee));

        // THEN
        assertThatThrownBy(() -> employeeService.add(employee)).isInstanceOf(NotValidEmployeeException.class);
    }

    @Test
    @DisplayName("should add employee and execute method")
    void test1C() {
        // GIVEN
        var employee = getEmployee();
        employee.setBirthDate(LocalDate.now().minusYears(20));
        employee.setDeleted(true);
        var cinema = getCinema();
        employee.setCinema(cinema);
        employee.setPassword(passwordEncoder.encode("mockedPassword"));

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(employee.getCinema().getId()), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(employeeRepository.findByNameAndSurnameAndBirthDateAndEmail(
                eq(employee.getName()), eq(employee.getSurname()), eq(employee.getBirthDate()), eq(employee.getEmail())
        )).thenReturn(Optional.of(employee));

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Employee employeeArg = invocation.getArgument(0);
            executed[0] = true;
            return employeeArg;
        }).when(employeeRepository).save(any());

        try {
            employeeService.add(employee);
        } catch (NotValidEmployeeException | NotFoundCinemaException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "employee has not been added");
    }

    @Test
    @DisplayName("should throw exception if employee does not exist")
    void test2A() {
        // GIVEN
        var employeeId = 1L;

        // WHEN
        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> employeeService.getById(employeeId))
                .isInstanceOf(NotFoundEmployeeException.class);
    }

    @Test
    @DisplayName("should return correct employee")
    void test2B() {
        // GIVEN
        var employeeId = 1L;
        var employee = getEmployee();

        // WHEN
        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        Employee expectedEmployee;
        try {
            expectedEmployee = employeeService.getById(employeeId);
        } catch (NotFoundEmployeeException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(expectedEmployee, employee);
    }

    @Test
    @DisplayName("should throw exception if another employee is assignedto this e-mail")
    void test3A() {
        // GIVEN
        var employeeId = 1L;
        var employee = getEmployee();
        var employeeDb = getEmployeeDb();

        // WHEN
        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employeeDb));

        when(employeeRepository.findByEmailAndDeleted(eq(employee.getEmail()), eq(false)))
                .thenReturn(Optional.of(new Employee()));

        // THEN
        assertThatThrownBy(() -> employeeService.update(employeeId, employee))
                .isInstanceOf(NotValidEmployeeException.class);
    }

    @Test
    @DisplayName("should update employee and execute method")
    void test3B() {
        // GIVEN
        var employeeId = 1L;
        var employee = getEmployee();
        var employeeDb = getEmployeeDb();

        // WHEN
        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employeeDb));

        when(employeeRepository.findByEmailAndDeleted(eq(employee.getEmail()), eq(false)))
                .thenReturn(Optional.empty());

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Employee employeeArg = invocation.getArgument(0);
            executed[0] = true;
            return employeeArg;
        }).when(employeeRepository).save(any());

        try {
            employeeService.update(employeeId, employee);
        } catch (NotFoundEmployeeException | NotValidEmployeeException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "employee has not been updated");
    }

    @Test
    @DisplayName("should return correct elements number on employee page in cinema")
    void test4A() {
        // GIVEN
        var cinemaId = 1L;
        List<Employee> employeeList = Lists.newArrayList(getEmployeeSet());
        Page<Employee> foundPage = new PageImpl<>(employeeList);
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(employeeRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false), any()))
                .thenReturn(foundPage);

        Page<Employee> foundResult = employeeService.getEmployeesByCinema(cinemaId, pageable);

        // THEN
        Assertions.assertEquals(3, foundResult.getSize());
    }


    @Test
    @DisplayName("should return wrong number of employees on page in cinema")
    void test4B() {
        // GIVEN
        var cinemaId = 1L;
        List<Employee> employeeList = Lists.newArrayList(getEmployeeSet());
        Page<Employee> foundPage = new PageImpl<>(employeeList);
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(employeeRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false), any()))
                .thenReturn(foundPage);

        Page<Employee> foundResult = employeeService.getEmployeesByCinema(cinemaId, pageable);

        // THEN
        Assertions.assertNotEquals(30, foundResult.getSize());
    }

    @Test
    @DisplayName("should return correct number of employees on page")
    void test5A() {
        // GIVEN
        List<Employee> employeeList = Lists.newArrayList(getEmployeeSet());
        Page<Employee> foundPage = new PageImpl<>(employeeList);
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(employeeRepository.findByAndDeleted(eq(false), any()))
                .thenReturn(foundPage);

        Page<Employee> foundResult = employeeService.getEmployeePage(pageable);

        // THEN
        Assertions.assertEquals(3, foundResult.getSize());
    }

    @Test
    @DisplayName("should return wrong number of employees in collection")
    void test5B() {
        // GIVEN
        List<Employee> employeeList = Lists.newArrayList(getEmployeeSet());
        Page<Employee> foundPage = new PageImpl<>(employeeList);
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(employeeRepository.findByAndDeleted(eq(false), any()))
                .thenReturn(foundPage);

        Page<Employee> foundResult = employeeService.getEmployeePage(pageable);

        // THEN
        Assertions.assertNotEquals(30, foundResult.getSize());
    }

    @Test
    @DisplayName("should change password and check if save method has been invoked only once and if " +
            "new password is different form old password")
    void test6A() {
        // GIVEN
        var passwordToChange = "mockedPassword2";
        var employee = getEmployee();

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        // WHEN
        when(employeeRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.changePassword(passwordToChange);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Mockito.verify(employeeRepository).save(eq(employee));
        Assertions.assertNotEquals(passwordToChange, employee.getPassword());
    }

    @Test
    @DisplayName("should return correct cinema after change")
    void tes7A() {
        // GIVEN
        var employeeId = 1L;
        var employee = getEmployee();
        var cinemaId = 1L;
        var cinema = getCinema();

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.changeCinemaForEmployee(employeeId, cinemaId);
        } catch (NotFoundCinemaException | NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Assertions.assertEquals(cinema, employee.getCinema());
    }

    @Test
    @DisplayName("should not return cinema as null")
    void tes7B() {
        // GIVEN
        var employeeId = 1L;
        var employee = getEmployee();
        var cinemaId = 1L;
        var cinema = getCinema();

        // WHEN
        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.changeCinemaForEmployee(employeeId, cinemaId);
        } catch (NotFoundCinemaException | NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Assertions.assertNotEquals(null, employee.getCinema());
    }

    @Test
    @DisplayName("should delete employee and check if cinema is null, isDeleted is true and " +
            "is not activated by manager")
    void tes8A() {
        // GIVEN
        var employeeId = 1L;
        var employee = getEmployee();

        // WHEN
        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.deleteById(employeeId);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Assertions.assertNull(employee.getCinema());
        Assertions.assertTrue(employee.isDeleted());
        Assertions.assertFalse(employee.isActivatedByManager());
    }

    @Test
    @DisplayName("should delete employee and check if method has been executed")
    void tes8B() {
        // GIVEN
        var employeeId = 1L;
        var employee = getEmployee();

        // WHEN
        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Employee employeeArg = invocation.getArgument(0);
            executed[0] = true;
            return employeeArg;
        }).when(employeeRepository).save(any());

        try {
            employeeService.deleteById(employeeId);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "employee has not been deleted");
    }

    @Test
    @DisplayName("should check if employee is not blocked and if it is activated by manager")
    void test9A() {
        // GIVEN
        var employeeId = 1L;
        var employee = getEmployee();

        // WHEN
        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.activateByManager(employeeId);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Assertions.assertFalse(employee.isBlocked());
        Assertions.assertTrue(employee.isActivatedByManager());
    }

    @Test
    @DisplayName("should check if employee is blocked and if is not activated by manager")
    void test10A() {
        // GIVEN
        var employeeId = 1L;
        var employee = getEmployee();

        // WHEN
        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.deactivate(employeeId);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Assertions.assertTrue(employee.isBlocked());
        Assertions.assertFalse(employee.isActivatedByManager());
    }

    @Test
    @DisplayName("should check if employee roles are not null")
    void test11A() {
        // GIVEN
        var employeeId = 1L;
        var roleName = "ROLE_SELLER";
        var employee = getEmployee();
        var seller = getSellerRole();
        var role = getEmployeeRole();
        employee.setRoles(Sets.newHashSet(role));

        // WHEN
        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        when(roleRepository.findByName(eq(roleName)))
                .thenReturn(Optional.of(seller));

        try {
            employeeService.changeRole(employeeId, roleName);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Assertions.assertNotNull(employee.getRoles());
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

    private Role getEmployeeRole() {
        return Role.builder().id(1L).name("ROLE_EMPLOYEE").build();
    }

    private Role getSellerRole() {
        return Role.builder().id(2L).name("ROLE_SELLER").build();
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
