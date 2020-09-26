package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dto.EmployeeDto;
import pl.gut.mateusz.mapper.EmployeeMapper;

import java.time.LocalDate;
import java.util.HashSet;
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
                    .cinemaId(cinema2CinemaId(employee.getCinema()))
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
                    .cinema(cinemaId2Cinema(employeeDto.getCinemaId()))
                    .build();
        }
    }

    @Override
    public Set<EmployeeDto> setEmployeeToSetEmployeeDto(Set<Employee> employees) {
        if (employees == null) {
            return new HashSet<>();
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

    private Long cinema2CinemaId(Cinema cinema) {
        if (cinema == null) {
            return null;
        } else {
            return cinema.getId();
        }
    }

    private Cinema cinemaId2Cinema(Long id) {
        if (id == null) {
            return null;
        } else {
            return Cinema.builder().id(id).build();
        }
    }
}
