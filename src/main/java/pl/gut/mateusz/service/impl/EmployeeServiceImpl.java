package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundEmployeeException;
import pl.gut.mateusz.exception.NotValidEmployeeException;
import pl.gut.mateusz.repository.CinemaRepository;
import pl.gut.mateusz.repository.EmployeeRepository;
import pl.gut.mateusz.repository.RoleRepository;
import pl.gut.mateusz.service.EmployeeService;

import java.util.*;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final CinemaRepository cinemaRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Transactional
    @Override
    public Employee save(Employee employee) throws NotFoundCinemaException, NotValidEmployeeException {
        Cinema cinema = getCinemaForAdd(employee.getCinema().getId());
        Employee employeeToSave = resolveOrGetEmployee(employee);
        employeeToSave.setCinema(cinema);

        return employeeRepository.save(employeeToSave);
    }

    @Override
    public Employee getById(Long id) throws NotFoundEmployeeException {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        return optionalEmployee
                .orElseThrow(() -> new NotFoundEmployeeException("Employee does not exist in database"));
    }

    @Override
    public Employee update(Employee employee) throws NotFoundEmployeeException {
        Employee employeeToReturn = getById(employee.getId());

        employeeToReturn.setName(employee.getName());
        employee.setSurname(employeeToReturn.getSurname());
        employee.setEmail(employee.getEmail());
        employee.setBirthDate(employee.getBirthDate());

        return employeeRepository.save(employeeToReturn);
    }

    @Override
    public Set<Employee> getEmployeeList() {
        return employeeRepository.findByAndDeleted(false);
    }

    @Override
    public Page<Employee> getEmployeePage(Pageable pageable) {
        Page<Employee> all = employeeRepository.findByAndDeleted(false, pageable);

        return new PageImpl<>(all.getContent(), all.getPageable(), all.getTotalElements());
    }

    @Override
    public void changePassword(String password) throws NotFoundEmployeeException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Employee> optionalEmployee = employeeRepository.findByEmailAndDeleted(email, false);

        optionalEmployee
                .map(employee -> {
                    employee.setPassword(passwordEncoder.encode(password));
                    return employeeRepository.save(employee);
                }).orElseThrow(() -> new NotFoundEmployeeException("Employee does not exist in database"));
    }

    @Override
    public void deleteById(Long id) throws NotFoundEmployeeException {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee
                .map(employee -> {
                    employee.setDeleted(true);
                    return employeeRepository.save(employee);
                }).orElseThrow(() -> new NotFoundEmployeeException("Employee does not exist in database"));
    }

    @Override
    public void activateByManager(Long id) throws NotFoundEmployeeException {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee
                .map(employee -> {
                    employee.setBlocked(false);
                    employee.setActivatedByManager(true);
                    return employeeRepository.save(employee);
                }).orElseThrow(() -> new NotFoundEmployeeException("Employee does not exist in database"));
    }

    @Override
    public void deactivate(Long id) throws NotFoundEmployeeException {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee
                .map(employee -> {
                    employee.setBlocked(true);
                    employee.setActivatedByManager(false);
                    return employeeRepository.save(employee);
                }).orElseThrow(() -> new NotFoundEmployeeException("Employee does not exist in database"));
    }

    @Transactional
    @Override
    public void grantEmployee(Long id) throws NotFoundEmployeeException {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee
                .map(employee -> {
                    roleRepository.findByName("ROLE_SELLER").ifPresent(role -> employee.getRoles().remove(role));
                    roleRepository.findByName("ROLE_MANAGER").ifPresent(role -> employee.getRoles().remove(role));
                    roleRepository.findByName("ROLE_EMPLOYEE").ifPresent(role -> employee.getRoles().add(role));

                    return employeeRepository.save(employee);
                }).orElseThrow(() -> new NotFoundEmployeeException("Employee does not exist in database"));
    }

    @Transactional
    @Override
    public void grantSeller(Long id) throws NotFoundEmployeeException {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee
                .map(employee -> {
                    roleRepository.findByName("ROLE_EMPLOYEE").ifPresent(role -> employee.getRoles().remove(role));
                    roleRepository.findByName("ROLE_SELLER").ifPresent(role -> employee.getRoles().add(role));
                    return employeeRepository.save(employee);
                }).orElseThrow(() -> new NotFoundEmployeeException("Employee does not exist in database"));
    }

    @Transactional
    @Override
    public void grantManager(Long id) throws NotFoundEmployeeException {
        Optional<Employee> optionalEmployee = employeeRepository.findByIdAndDeleted(id, false);

        optionalEmployee
                .map(employee -> {
                    roleRepository.findByName("ROLE_EMPLOYEE").ifPresent(role -> employee.getRoles().remove(role));
                    roleRepository.findByName("ROLE_MANAGER").ifPresent(role -> employee.getRoles().add(role));
                    return employeeRepository.save(employee);
                }).orElseThrow(() -> new NotFoundEmployeeException("Employee does not exist in database"));
    }

    private Cinema getCinemaForAdd(Long cinemaId) throws NotFoundCinemaException {
        Optional<Cinema> optionalCinema = cinemaRepository.findByIdAndDeleted(cinemaId, false);

        return optionalCinema
                .orElseThrow(() -> new NotFoundCinemaException("Cinema does not exists in database"));
    }

    private Employee resolveOrGetEmployee(Employee employee) throws NotValidEmployeeException {
        Employee employeeToReturn;

        Optional<Employee> optionalEmployee = employeeRepository
                .findByNameAndSurnameAndBirthDate(employee.getName(), employee.getSurname(), employee.getBirthDate());

        if (optionalEmployee.isPresent()) {
            employeeToReturn = optionalEmployee.get();
            if (employeeToReturn.isDeleted()) {
                employeeToReturn.setDeleted(false);
            } else {
                throw new NotValidEmployeeException("Employee already exists in database");
            }
        } else {
            employeeToReturn = setEmployeeRole(employee);
        }
        return activateEmployee(employeeToReturn);
    }

    private Employee setEmployeeRole(Employee employee) {
        roleRepository
                .findByName("ROLE_EMPLOYEE")
                .ifPresent(role -> employee.setRoles(Collections.singleton(role)));

        return employee;
    }

    private Employee activateEmployee(Employee employee) {
        employee.setActivatedByManager(false);
        employee.setActivationCode(UUID.randomUUID().toString());
        employee.setPassword(passwordEncoder.encode(employee.getPassword()));

        return employee;
    }
}
