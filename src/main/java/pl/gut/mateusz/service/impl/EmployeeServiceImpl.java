package pl.gut.mateusz.service.impl;

import com.google.common.collect.Sets;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.enums.EmployeeRole;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundEmployeeException;
import pl.gut.mateusz.exception.NotValidEmployeeException;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.repository.EmployeeRepository;
import pl.gut.mateusz.repository.RoleRepository;
import pl.gut.mateusz.service.EmployeeService;

import java.util.*;

import static pl.gut.mateusz.service.impl.CinemaServiceImpl.CINEMA_DOES_NOT_EXIST_IN_DATABASE;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    public static final String EMPLOYEE_DOES_NOT_EXIST_IN_DATABASE = "Employee does not exist in database";
    public static final String EMPLOYEE_ALREADY_EXISTS_IN_DATABASE = "Employee already exists in database";
    private final EmployeeRepository employeeRepository;
    private final CinemaRepository cinemaRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Transactional
    @Override
    public Employee save(Employee employee) throws NotValidEmployeeException, NotFoundCinemaException {
        Cinema cinema = getCinemaForAdd(employee.getCinema().getId());
        Employee employeeToSave = resolveOrGetEmployee(employee);
        employeeToSave.setCinema(cinema);
        getActivationForEmployee(employeeToSave);

        return employeeRepository.save(employeeToSave);
    }

    @Override
    public Employee getById(Long id) throws NotFoundEmployeeException {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        return optionalEmployee
                .orElseThrow(() -> new NotFoundEmployeeException(EMPLOYEE_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Transactional
    @Override
    public Employee update(Long employeeId, Employee employee) throws NotFoundEmployeeException, NotValidEmployeeException, NotFoundCinemaException {
        Employee employeeFromDb = getById(employeeId);

        if (!employeeFromDb.getEmail().equals(employee.getEmail())) {
            checkEmailToUpdate(employee.getEmail());
        }

        buildEmployee(employee, employeeFromDb);
        return employeeRepository.save(employeeFromDb);
    }

    @Override
    public Page<Employee> getEmployeesByCinema(Long cinemaId, Pageable pageable) {
        return employeeRepository.findByCinema_IdAndDeleted(cinemaId, false, pageable);
    }

    @Override
    public Page<Employee> getEmployeePage(Pageable pageable) {
        return employeeRepository.findByAndDeleted(false, pageable);
    }

    @Override
    public void changePassword(String password) throws NotFoundEmployeeException {
        Employee employee = getEmployeeFromContext();

        employee.setPassword(passwordEncoder.encode(password));
        employeeRepository.save(employee);
    }

    @Override
    public void changeCinemaForEmployee(Long employeeId, Long cinemaId) throws NotFoundCinemaException, NotFoundEmployeeException {
        Cinema cinema = getCinemaForAdd(cinemaId);
        Employee employee = getById(employeeId);
        employee.setCinema(cinema);

        employeeRepository.save(employee);
    }

    @Override
    public void deleteById(Long id) throws NotFoundEmployeeException {
        Employee employee = getById(id);
        employee.setCinema(null);
        employee.setDeleted(true);
        employee.setActivatedByManager(false);
        employeeRepository.save(employee);
    }

    @Override
    public void activateByManager(Long id) throws NotFoundEmployeeException {
        Employee employee = getById(id);
        employee.setBlocked(false);
        employee.setActivatedByManager(true);

        employeeRepository.save(employee);
    }

    @Override
    public void deactivate(Long id) throws NotFoundEmployeeException {
        Employee employee = getById(id);
        employee.setBlocked(true);
        employee.setActivatedByManager(false);

        employeeRepository.save(employee);
    }

    @Override
    public void changeRole(Long id, EmployeeRole role) throws NotFoundEmployeeException {
        Employee employee = getById(id);
        employee.getRoles().clear();
        roleRepository.findByName(role.getStrName()).ifPresent(addRole -> employee.getRoles().add(addRole));

        employeeRepository.save(employee);
    }

    @Transactional
    @Override
    public void grantSeller(Long id) throws NotFoundEmployeeException {
        Employee employee = getById(id);
        employee.getRoles().clear();
        roleRepository.findByName("ROLE_SELLER").ifPresent(role -> employee.getRoles().add(role));

        employeeRepository.save(employee);
    }

    @Transactional
    @Override
    public void grantManager(Long id) throws NotFoundEmployeeException {
        Employee employee = getById(id);
        employee.getRoles().clear();
        roleRepository.findByName("ROLE_MANAGER").ifPresent(role -> employee.getRoles().add(role));

        employeeRepository.save(employee);
    }

    private Cinema getCinemaForAdd(Long cinemaId) throws NotFoundCinemaException {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(cinemaId, false);

        return optionalCinema
                .orElseThrow(() -> new NotFoundCinemaException(CINEMA_DOES_NOT_EXIST_IN_DATABASE));
    }

    private Employee resolveOrGetEmployee(Employee employee) throws NotValidEmployeeException {
        Employee employeeToReturn;

        Optional<Employee> optionalEmployee = employeeRepository
                .findByNameAndSurnameAndBirthDateAndEmail(employee.getName(), employee.getSurname(),
                        employee.getBirthDate(), employee.getEmail());

        if (optionalEmployee.isPresent()) {
            employeeToReturn = optionalEmployee.get();
            if (employeeToReturn.isDeleted()) {
                employeeToReturn.setDeleted(false);
            } else {
                throw new NotValidEmployeeException(EMPLOYEE_ALREADY_EXISTS_IN_DATABASE);
            }
        } else {
            employeeToReturn = employee;
        }
        return employeeToReturn;
    }

    private Employee checkIfExistsInDb(Employee employee) throws NotValidEmployeeException {
        Employee employeeToReturn;

        Optional<Employee> optionalEmployee = employeeRepository
                .findByNameAndSurnameAndBirthDateAndEmail(employee.getName(), employee.getSurname(),
                        employee.getBirthDate(), employee.getEmail());

        if (optionalEmployee.isEmpty()) {
            employeeToReturn = employee;

        } else {
            throw new NotValidEmployeeException(EMPLOYEE_ALREADY_EXISTS_IN_DATABASE);
        }
        return employeeToReturn;
    }

    private void buildEmployee(Employee employee, Employee employeeDb) throws NotValidEmployeeException {
        Employee employeeToUpdate = checkIfExistsInDb(employee);

        employeeDb.setName(employeeToUpdate.getName());
        employeeDb.setSurname(employeeToUpdate.getSurname());
        employeeDb.setEmail(employeeToUpdate.getEmail());
        employeeDb.setBirthDate(employeeToUpdate.getBirthDate());
    }

    private void checkEmailToUpdate(String email) throws NotValidEmployeeException {
        Optional<Employee> optionalCustomer = employeeRepository.findByEmailAndDeleted(email, false);

        if (optionalCustomer.isPresent()) {
            throw new NotValidEmployeeException(EMPLOYEE_ALREADY_EXISTS_IN_DATABASE);
        }
    }


    private Employee grantEmployeeRole(Employee employee) {
        if (employee.getRoles() != null) {
            employee.getRoles().clear();
        }
        roleRepository
                .findByName("ROLE_EMPLOYEE")
                .ifPresent(role -> employee.setRoles(Sets.newHashSet(role)));

        return employee;
    }

    private Employee getActivationForEmployee(Employee employee) {
        employee.setActivatedByManager(false);
        employee.setActivationCode(UUID.randomUUID().toString());
        employee.setPassword(passwordEncoder.encode(employee.getPassword()));
        grantEmployeeRole(employee);

        return employee;
    }

    private Employee getEmployeeFromContext() throws NotFoundEmployeeException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Employee> optionalEmployee = employeeRepository.findByEmailAndDeleted(email, false);

        return optionalEmployee
                .orElseThrow(() -> new NotFoundEmployeeException(EMPLOYEE_DOES_NOT_EXIST_IN_DATABASE));
    }
}
