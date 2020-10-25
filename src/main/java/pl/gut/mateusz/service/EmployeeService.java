package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.enums.EmployeeRole;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundEmployeeException;
import pl.gut.mateusz.exception.NotValidEmployeeException;

public interface EmployeeService {
    Employee save(Employee employee) throws NotValidEmployeeException, NotFoundCinemaException;

    Employee update(Long employeeId, Employee employee) throws NotFoundEmployeeException, NotValidEmployeeException, NotFoundCinemaException;

    Employee getById(Long id) throws NotFoundEmployeeException;

    Page<Employee> getEmployeesByCinema(Long cinemaId, Pageable pageable);

    Page<Employee> getEmployeePage(Pageable pageable);

    void changePassword(String password) throws NotFoundEmployeeException;

    void changeCinemaForEmployee(Long employeeId, Long cinemaId) throws NotFoundCinemaException, NotFoundEmployeeException;

    void deleteById(Long id) throws NotFoundEmployeeException;

    void activateByManager(Long id) throws NotFoundEmployeeException;

    void deactivate(Long id) throws NotFoundEmployeeException;

    void changeRole(Long id, EmployeeRole role) throws NotFoundEmployeeException;

    void grantSeller(Long id) throws NotFoundEmployeeException;

    void grantManager(Long id) throws NotFoundEmployeeException;
}
