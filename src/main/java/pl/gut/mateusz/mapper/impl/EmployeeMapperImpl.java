package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dto.EmployeeDto;
import pl.gut.mateusz.mapper.EmployeeMapper;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class EmployeeMapperImpl implements EmployeeMapper {

    @Override
    public EmployeeDto employeeToEmployeeDto(Employee employee) {
        return employee == null ? null : EmployeeDto.builder()
                .id(employee.getId())
                .name(employee.getName())
                .surname(employee.getSurname())
                .password(employee.getPassword())
                .email(employee.getEmail())
                .birthDate(employee.getBirthDate().toString())
                .cinemaId(employee.getCinema().getId() == null ? null : employee.getCinema().getId())
                .build();
    }

    @Override
    public Employee employeeDtoToEmployee(EmployeeDto employeeDto) {
        return employeeDto == null ? null : Employee.builder()
                .id(employeeDto.getId())
                .name(employeeDto.getName())
                .surname(employeeDto.getSurname())
                .password(employeeDto.getPassword())
                .email(employeeDto.getEmail())
                .birthDate(LocalDate.parse(employeeDto.getBirthDate()))
                .cinema(employeeDto.getCinemaId() == null ? null : Cinema.builder().id(employeeDto.getCinemaId()).build())
                .build();
    }

    @Override
    public Set<EmployeeDto> setEmployeeToSetEmployeeDto(Set<Employee> employees) {
        return employees == null ? null : employees
                .stream()
                .map(this::employeeToEmployeeDto)
                .collect(Collectors.toSet());
    }

    @Override
    public Page<EmployeeDto> pageEmployeeToPageEmployeeDto(Page<Employee> employees) {
        return employees == null ? null : employees
                .map(this::employeeToEmployeeDto);
    }
}
