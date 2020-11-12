package pl.gut.mateusz.service.service;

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
import pl.gut.mateusz.domain.enums.EmployeeRole;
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
public class EmployeeTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private CinemaRepository cinemaRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl employeeService;


    @Test
    @DisplayName("should throw exception if can not find Cinema")
    public void test1A() {

        // WHEN
        var employee = getEmployee();
        var cinema = getCinema();
        employee.setCinema(cinema);

        when(cinemaRepository.findByIdAndDeleted(eq(employee.getCinema().getId()), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> employeeService.save(employee))
                .isInstanceOf(NotFoundCinemaException.class);
    }

    @Test
    @DisplayName("should throw exception if Employee already exists in the database")
    public void test1B() {

        // WHEN
        var employee = getEmployee();
        employee.setBirthDate(LocalDate.now().minusYears(20));
        employee.setDeleted(false);
        var cinema = getCinema();
        employee.setCinema(cinema);

        when(cinemaRepository.findByIdAndDeleted(eq(employee.getCinema().getId()), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(employeeRepository.findByNameAndSurnameAndBirthDateAndEmail(
                eq(employee.getName()), eq(employee.getSurname()), eq(employee.getBirthDate()), eq(employee.getEmail())
        )).thenReturn(Optional.of(employee));

        // THEN
        assertThatThrownBy(() -> employeeService.save(employee))
                .isInstanceOf(NotValidEmployeeException.class);
    }

    @Test
    @DisplayName("should has been invoked only once")
    public void test1C() {

        // WHEN
        var employee = getEmployee();
        employee.setBirthDate(LocalDate.now().minusYears(20));
        employee.setDeleted(true);
        var cinema = getCinema();
        employee.setCinema(cinema);
        employee.setPassword(passwordEncoder.encode("mockedPassword"));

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
            employeeService.save(employee);
        } catch (NotValidEmployeeException | NotFoundCinemaException e) {
            Assertions.fail("Unexpected error", e);
        }

        Assertions.assertTrue(executed[0], "Employee has not been added");
    }

    @Test
    @DisplayName("should throw exception if Employee does not exist")
    public void test2A() {
        var employeeId = 1L;

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> employeeService.getById(employeeId))
                .isInstanceOf(NotFoundEmployeeException.class);

    }

    @Test
    @DisplayName("should return correct Employee")
    public void test2B() {
        var employeeId = 1L;
        var employee = getEmployee();

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        Employee expectedEmployee;
        try {
            expectedEmployee = employeeService.getById(employeeId);
        } catch (NotFoundEmployeeException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        Assertions.assertEquals(expectedEmployee, employee);
    }

    @Test
    @DisplayName("should throw exception if an email already exist in the database")
    public void test3A() {
        var employeeId = 1L;
        var employee = getEmployee();
        var employeeDb = getEmployeeDb();

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employeeDb));

        when(employeeRepository.findByEmailAndDeleted(eq(employee.getEmail()), eq(false)))
                .thenReturn(Optional.of(new Employee()));


        // WHEN THEN
        assertThatThrownBy(() -> employeeService.update(employeeId, employee))
                .isInstanceOf(NotValidEmployeeException.class);
    }

    @Test
    @DisplayName("should throw exception if Employee already exists")
    public void test3B() {
        var employeeId = 1L;
        var employee = getEmployee();
        var employeeDb = getEmployeeDb();

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employeeDb));

        when(employeeRepository.findByEmailAndDeleted(eq(employee.getEmail()), eq(false)))
                .thenReturn(Optional.empty());

        when(employeeRepository
                .findByNameAndSurnameAndBirthDateAndEmail(eq(employee.getName()), eq(employee.getSurname())
                        , eq(employee.getBirthDate()), eq(employee.getEmail())))
                .thenReturn(Optional.of(new Employee()));

        // WHEN THEN
        assertThatThrownBy(() -> employeeService.update(employeeId, employee))
                .isInstanceOf(NotValidEmployeeException.class);
    }

    @Test
    @DisplayName("should update Employee")
    public void test3C() {
        var employeeId = 1L;
        var employee = getEmployee();
        var employeeDb = getEmployeeDb();

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employeeDb));

        when(employeeRepository.findByEmailAndDeleted(eq(employee.getEmail()), eq(false)))
                .thenReturn(Optional.empty());

        when(employeeRepository
                .findByNameAndSurnameAndBirthDateAndEmail(eq(employee.getName()), eq(employee.getSurname())
                        , eq(employee.getBirthDate()), eq(employee.getEmail())))
                .thenReturn(Optional.empty());

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Employee employeeArg = invocation.getArgument(0);
            executed[0] = true;
            return employeeArg;
        }).when(employeeRepository).save(any());

        try {
            employeeService.update(employeeId, employee);
        } catch (NotFoundEmployeeException | NotFoundCinemaException | NotValidEmployeeException e) {
            Assertions.fail("Unexpected error", e);
        }

        Assertions.assertTrue(executed[0], "Employee has not been updated");
    }

    @Test
    @DisplayName("should return correct amount of elements in Page")
    public void test4A() {
        var cinemaId = 1L;
        List<Employee> employeeList = Lists.newArrayList(getEmployeeSet());
        Page<Employee> foundPage = new PageImpl<>(employeeList);
        Pageable pageable = PageRequest.of(0, 10);

        when(employeeRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false), any()))
                .thenReturn(foundPage);

        //WHEN
        Page<Employee> foundResult = employeeService.getEmployeesByCinema(cinemaId, pageable);

        Assertions.assertEquals(3, foundResult.getSize());
    }


    @Test
    @DisplayName("should return incorrect amount of the elements")
    public void test4B() {
        var cinemaId = 1L;
        List<Employee> employeeList = Lists.newArrayList(getEmployeeSet());
        Page<Employee> foundPage = new PageImpl<>(employeeList);
        Pageable pageable = PageRequest.of(0, 10);

        when(employeeRepository.findByCinema_IdAndDeleted(eq(cinemaId), eq(false), any()))
                .thenReturn(foundPage);

        //WHEN
        Page<Employee> foundResult = employeeService.getEmployeesByCinema(cinemaId, pageable);

        Assertions.assertNotEquals(30, foundResult.getSize());
    }

    @Test
    @DisplayName("should return correct amount of elements")
    public void test5A() {
        List<Employee> employeeList = Lists.newArrayList(getEmployeeSet());
        Page<Employee> foundPage = new PageImpl<>(employeeList);
        Pageable pageable = PageRequest.of(0, 10);

        when(employeeRepository.findByAndDeleted(eq(false), any()))
                .thenReturn(foundPage);

        //WHEN
        Page<Employee> foundResult = employeeService.getEmployeePage(pageable);

        Assertions.assertEquals(3, foundResult.getSize());
    }

    @Test
    @DisplayName("should return correct amount of elements")
    public void test5() {
        List<Employee> employeeList = Lists.newArrayList(getEmployeeSet());
        Page<Employee> foundPage = new PageImpl<>(employeeList);
        Pageable pageable = PageRequest.of(0, 10);

        when(employeeRepository.findByAndDeleted(eq(false), any()))
                .thenReturn(foundPage);

        //WHEN
        Page<Employee> foundResult = employeeService.getEmployeePage(pageable);

        Assertions.assertEquals(3, foundResult.getSize());
    }

    @Test
    @DisplayName("should return incorrect amount of elements")
    public void test5B() {
        List<Employee> employeeList = Lists.newArrayList(getEmployeeSet());
        Page<Employee> foundPage = new PageImpl<>(employeeList);
        Pageable pageable = PageRequest.of(0, 10);

        when(employeeRepository.findByAndDeleted(eq(false), any()))
                .thenReturn(foundPage);

        //WHEN
        Page<Employee> foundResult = employeeService.getEmployeePage(pageable);

        Assertions.assertNotEquals(30, foundResult.getSize());
    }

    @Test
    @DisplayName("should change password and invoked only once")
    public void test6A() {
        var passwordToChange = "mockedPassword2";
        var employee = getEmployee();

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(employeeRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.changePassword(passwordToChange);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        Mockito.verify(employeeRepository).save(eq(employee));
        Assertions.assertNotEquals(passwordToChange, employee.getPassword());
    }

    @Test
    @DisplayName("should return correct Cinema after change")
    public void tes7A() {
        var employeeId = 1L;
        var employee = getEmployee();
        var cinemaId = 1L;
        var cinema = getCinema();

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.changeCinemaForEmployee(employeeId, cinemaId);
        } catch (NotFoundCinemaException | NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        Assertions.assertEquals(cinema, employee.getCinema());
    }

    @Test
    @DisplayName("should return null after Cinema change")
    public void tes7B() {
        var employeeId = 1L;
        var employee = getEmployee();
        var cinemaId = 1L;
        var cinema = getCinema();

        when(cinemaRepository.findByIdAndDeleted(eq(cinemaId), eq(false)))
                .thenReturn(Optional.of(cinema));

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.changeCinemaForEmployee(employeeId, cinemaId);
        } catch (NotFoundCinemaException | NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        Assertions.assertNotEquals(null, employee.getCinema());
    }

    @Test
    @DisplayName("should return correct state of Employee after delete")
    public void tes8A() {
        var employeeId = 1L;
        var employee = getEmployee();


        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.deleteById(employeeId);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        Assertions.assertNull(employee.getCinema());
        Assertions.assertTrue(employee.isDeleted());
        Assertions.assertFalse(employee.isActivatedByManager());
    }

    @Test
    @DisplayName("should invoke the method only once")
    public void tes8B() {
        var employeeId = 1L;
        var employee = getEmployee();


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

        Assertions.assertTrue(executed[0], "Employee has not been deleted");
    }

    @Test
    @DisplayName("should return correct state after activation by manager")
    public void test9A() {
        var employeeId = 1L;
        var employee = getEmployee();

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.activateByManager(employeeId);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        Assertions.assertFalse(employee.isBlocked());
        Assertions.assertTrue(employee.isActivatedByManager());
    }

    @Test
    @DisplayName("should return correct state after deactivation by manager")
    public void test10() {
        var employeeId = 1L;
        var employee = getEmployee();

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        try {
            employeeService.deactivate(employeeId);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }

        Assertions.assertTrue(employee.isBlocked());
        Assertions.assertFalse(employee.isActivatedByManager());
    }

    @Test
    @DisplayName("should check if method change role")
    public void test11() {
        var employeeId = 1L;
        var roleName = EmployeeRole.EMPLOYEE;
        var employee = getEmployee();
        var role = getRole();

        when(employeeRepository.findByIdAndDeleted(eq(employeeId), eq(false)))
                .thenReturn(Optional.of(employee));

        when(roleRepository.findByName(roleName.getStrName()))
                .thenReturn(Optional.of(role));

        try {
            employeeService.changeRole(employeeId, roleName);
        } catch (NotFoundEmployeeException e) {
            fail("Unexpected exception", e);
        }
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
