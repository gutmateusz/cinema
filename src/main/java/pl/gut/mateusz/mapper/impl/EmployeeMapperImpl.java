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
        if (employee == null) {
            return null;
        } else {
            return EmployeeDto.builder()
                    .id(employee.getId())
                    .name(employee.getName())
                    .surname(employee.getSurname())
                    .password(employee.getPassword())
                    .email(employee.getEmail())
                    .birthDate(employee.getBirthDate().toString())
                    .cinemaId(getMappedCinemaId(employee.getCinema().getId()))
                    .build();
        }
    }

    @Override
    public Employee employeeDtoToEmployee(EmployeeDto employeeDto) {
        if (employeeDto == null) {
            return null;
        } else {
            return Employee.builder()
                    .id(employeeDto.getId())
                    .name(employeeDto.getName())
                    .surname(employeeDto.getSurname())
                    .password(employeeDto.getPassword())
                    .email(employeeDto.getEmail())
                    .birthDate(LocalDate.parse(employeeDto.getBirthDate()))
                    .cinema(getMappedCinema(employeeDto.getCinemaId()))
                    .build();
        }
    }

    @Override
    public Set<EmployeeDto> setEmployeeToSetEmployeeDto(Set<Employee> employees) {
        if (employees == null) {
            return null;
        } else {
            return employees
                    .stream()
                    .map(this::employeeToEmployeeDto)
                    .collect(Collectors.toSet());
        }
    }

    @Override
    public Page<EmployeeDto> pageEmployeeToPageEmployeeDto(Page<Employee> employees) {
        if (employees == null) {
            return null;
        } else {
            return employees
                    .map(this::employeeToEmployeeDto);
        }
    }

    private Long getMappedCinemaId(Long id) {
        if (id == null) {
            return null;
        } else {
            return id;
        }
    }

    private Cinema getMappedCinema(Long id) {
        if (id == null) {
            return null;
        } else {
            return Cinema.builder().id(id).build();
        }
    }
}
