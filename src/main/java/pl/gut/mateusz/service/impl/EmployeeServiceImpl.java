package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundEmployeeException;
import pl.gut.mateusz.exception.NotValidEmployeeException;
import pl.gut.mateusz.exception.NotValidUserException;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.repository.EmployeeRepository;
import pl.gut.mateusz.repository.RoleRepository;
import pl.gut.mateusz.service.EmployeeService;

import javax.persistence.EntityNotFoundException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final CinemaRepository cinemaRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    public Employee save(Employee employee, Long cinemaId) throws NotFoundCinemaException {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(cinemaId, false);

        return optionalCinema
                .map(cinema -> {
                    Employee employeeToReturn;
                    Optional<Employee> optionalEmployee = employeeRepository
                            .findByNameAndSurnameAndBirthDate(employee.getName(), employee.getSurname(), employee.getBirthDate());

                    employeeToReturn = optionalEmployee.map(employeeDb -> {
                        Employee employeeDbReturn = new Employee();

                        try {
                            employeeDbReturn = getExistingEmployee(employeeDb);
                        } catch (NotFoundEmployeeException e) {
                            log.error("", e);
                        }
                        return employeeDbReturn;
                    }).orElseGet(() -> setEmployeeRole(employee));
                    employeeToReturn.setPassword(passwordEncoder.encode(employee.getPassword()));
                    setActivationCode(employeeToReturn);

                    return employeeRepository.save(employeeToReturn);

                }).orElseThrow(() -> new NotFoundCinemaException("Given cinema does not exist in database"));
    }

    private Employee getExistingEmployee(Employee employee) throws NotFoundEmployeeException {
        if (employee.isDeleted()) {
            employee.setDeleted(false);
        } else {
            throw new NotFoundEmployeeException("Given employee already exists in database");
        }
        return employee;
    }

    private Employee setEmployeeRole(Employee employee) {
        roleRepository
                .findByName("ROLE_EMPLOYEE")
                .ifPresent(role -> employee.setRoles(Collections.singleton(role)));
        return employee;
    }

    private void setActivationCode(Employee employee) {
        employee.setBlocked(true);
        employee.setActivationCode(UUID.randomUUID().toString());
    }

    @Override
    public Employee update(Employee employee) throws NotValidEmployeeException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Employee> optionalEmployee = employeeRepository.findByEmailAndDeleted(email, false);

        return optionalEmployee
                .map(employeeDb -> {
                    employee.setId(employeeDb.getId());
                    employee.setPassword(employeeDb.getPassword());
                    employee.setCreatedDate(employeeDb.getCreatedDate());
                    employee.setRoles(employeeDb.getRoles());
                    employee.setActivationCode(employeeDb.getActivationCode());

                    return employeeRepository.save(employee);
                })
                .orElseThrow(() -> new NotValidEmployeeException("Given employee does not exist in database"));
    }

    @Override
    public Employee getById(Long id) throws NotFoundEmployeeException {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        return optionalEmployee
                .orElseThrow(() -> new NotFoundEmployeeException("Employee does not exist in database"));
    }

    @Override
    public List<Employee> getEmployeeList() {
        return employeeRepository
                .findByAndDeleted(false);
    }

    @Override
    public Page<Employee> getEmployeePage(Pageable pageable) {
        Page<Employee> all = employeeRepository.findByAndDeleted(false, pageable);

        return new PageImpl<>(all.getContent(), all.getPageable(), all.getTotalElements());
    }

    @Override
    public void changePassword(String password) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Employee> optionalEmployee = employeeRepository.findByEmailAndDeleted(email, false);

        optionalEmployee.ifPresent(employee -> {
            employee.setPassword(passwordEncoder.encode(password));
            employeeRepository.save(employee);
        });
    }

    @Override
    public void deleteById(Long id) {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee.ifPresent(employee -> {
            employee.setDeleted(true);
            employeeRepository.save(employee);
        });
    }

    @Override
    public void activateByManager(Long id) {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee.ifPresent(employee -> {
            employee.setBlocked(false);
            employee.setActivatedByManager(true);

            employeeRepository.save(employee);
        });
    }

    @Override
    public void deactivate(Long id) {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee.ifPresent(employee -> {
            employee.setBlocked(true);
            employee.setActivatedByManager(false);

            employeeRepository.save(employee);
        });
    }

    @Override
    public void setSeller(Long id) {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee.ifPresent(employee -> {
            roleRepository.findByName("ROLE_SELLER").ifPresent(role -> employee.getRoles().add(role));
            employeeRepository.save(employee);
        });
    }

    @Override
    public void setManager(Long id) {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee.ifPresent(employee -> {
            roleRepository.findByName("ROLE_MANAGER").ifPresent(role -> employee.getRoles().add(role));
            employeeRepository.save(employee);
        });
    }
}
