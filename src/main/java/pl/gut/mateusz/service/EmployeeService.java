package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotFoundEmployeeException;
import pl.gut.mateusz.exception.NotValidEmployeeException;

import java.util.List;
import java.util.Set;

public interface EmployeeService {

    Employee save(Employee employee) throws NotFoundCinemaException, NotValidEmployeeException;

    Employee update(Employee employee) throws NotFoundEmployeeException;

    Employee getById(Long id) throws NotFoundEmployeeException;

    Set<Employee> getEmployeeList();

    Page<Employee> getEmployeePage(Pageable pageable);

    void changePassword(String password) throws NotFoundEmployeeException;

    void deleteById(Long id) throws NotFoundEmployeeException;

    void activateByManager(Long id) throws NotFoundEmployeeException;

    void deactivate(Long id) throws NotFoundEmployeeException;

    void grantEmployee(Long id) throws NotFoundEmployeeException;

    void grantSeller(Long id) throws NotFoundEmployeeException;

    void grantManager(Long id) throws NotFoundEmployeeException;
}
