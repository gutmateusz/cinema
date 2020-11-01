package pl.gut.mateusz.mapper.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dto.EmployeeDto;
import pl.gut.mateusz.mapper.CinemaMapper;
import pl.gut.mateusz.mapper.EmployeeMapper;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class EmployeeMapperImpl implements EmployeeMapper {

    private final CinemaMapper cinemaMapper;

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
                    .activatedByManager(employee.isActivatedByManager())
                    .cinemaDto(cinemaMapper.cinemaToCinemaDto(employee.getCinema()))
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
                    .cinema(cinemaMapper.cinemaDtoToCinema(employeeDto.getCinemaDto()))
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

}
