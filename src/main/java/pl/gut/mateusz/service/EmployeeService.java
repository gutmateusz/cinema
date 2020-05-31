package pl.gut.mateusz.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Employee;

import java.util.List;

public interface EmployeeService {

    Employee save(Employee employee, Long cinemaId);

    Employee update(Employee employee);

    Employee getById(Long id);

    List<Employee> getEmployeeList();

    Page<Employee> getEmployeePage(Pageable pageable);

    void changePassword(String password);

    void deleteById(Long id);

    void activateByManager(Long id);

    void deactivate(Long id);

    void setSeller(Long id);

    void setManager(Long id);
}
