package pl.gut.mateusz.mapper;

import org.springframework.data.domain.Page;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dto.EmployeeDto;

import java.util.List;
import java.util.Set;

public interface EmployeeMapper {

    EmployeeDto employeeToEmployeeDto(Employee employee);

    Employee employeeDtoToEmployee(EmployeeDto employeeDto);

    Set<EmployeeDto> setEmployeeToSetEmployeeDto(Set<Employee> employees);

    Page<EmployeeDto> pageEmployeeToPageEmployeeDto(Page<Employee> employees);
}
