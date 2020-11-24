package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dto.ApiResponseDto;
import pl.gut.mateusz.domain.dto.EmployeeDto;
import pl.gut.mateusz.domain.dto.PasswordDto;
import pl.gut.mateusz.domain.dto.RoleDto;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundEmployeeException;
import pl.gut.mateusz.exception.NotValidEmployeeException;
import pl.gut.mateusz.mapper.EmployeeMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.EmployeeService;

import javax.validation.Valid;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeMapper employeeMapper;

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<EmployeeDto>> addEmployee(@RequestBody @Valid EmployeeDto employeeDto) {
        Employee employee = employeeMapper.employeeDtoToEmployee(employeeDto);
        Employee employeeToReturn;

        try {
            employeeToReturn = employeeService.add(employee);
        } catch (NotValidEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.BAD_REQUEST);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        EmployeeDto dto = employeeMapper.employeeToEmployeeDto(employeeToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToUser(#employeeId) || hasAnyRole('MANAGER', 'ADMIN')")
    @PutMapping("/{employeeId}")
    public ResponseEntity<ApiResponseDto<EmployeeDto>> updateEmployee(@PathVariable Long employeeId,
                                                                      @RequestBody EmployeeDto employeeDto) {
        Employee employee = employeeMapper.employeeDtoToEmployee(employeeDto);
        Employee employeeToReturn;

        try {
            employeeToReturn = employeeService.update(employeeId, employee);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        } catch (NotValidEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.BAD_REQUEST);
        }

        EmployeeDto dto = employeeMapper.employeeToEmployeeDto(employeeToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/{employeeId}/cinemas/{cinemaId}")
    public ResponseEntity<ApiResponseDto<Boolean>> changeCinemaForEmployee(@PathVariable Long employeeId,
                                                                           @PathVariable Long cinemaId) {

        try {
            employeeService.changeCinemaForEmployee(employeeId, cinemaId);
        } catch (NotFoundCinemaException | NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }
        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToUser(#employeeId) || hasAnyRole('MANAGER', 'ADMIN')")
    @GetMapping("/{employeeId}")
    public ResponseEntity<ApiResponseDto<EmployeeDto>> getEmployeeById(@PathVariable Long employeeId) {
        Employee employeeToReturn;

        try {
            employeeToReturn = employeeService.getById(employeeId);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        EmployeeDto dto = employeeMapper.employeeToEmployeeDto(employeeToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/cinemas/{cinemaId}")
    public ResponseEntity<ApiResponseDto<Page<EmployeeDto>>> getEmployeePageByCinemaId(@PathVariable Long cinemaId,
                                                                                       @RequestParam Integer page,
                                                                                       @RequestParam Integer size) {
        Page<Employee> employeesToReturn = employeeService.getEmployeesByCinema(cinemaId, PageRequest.of(page, size));

        Page<EmployeeDto> dto = employeeMapper.pageEmployeeToPageEmployeeDto(employeesToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<EmployeeDto>>> getEmployeePage(@RequestParam Integer page,
                                                                             @RequestParam Integer size) {
        Page<Employee> employeesPage = employeeService.getEmployeePage(PageRequest.of(page, size));

        Page<EmployeeDto> dto = employeeMapper.pageEmployeeToPageEmployeeDto(employeesPage);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponseDto<Boolean>> changePassword(@RequestBody PasswordDto password) {
        String passwordStr = password.getPassword();
        try {
            employeeService.changePassword(passwordStr);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }
        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{employeeId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteEmployee(@PathVariable Long employeeId) {
        try {
            employeeService.deleteById(employeeId);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }


    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/{employeeId}/activation")
    public ResponseEntity<ApiResponseDto<Boolean>> activateEmployeeByManager(@PathVariable Long employeeId) {
        try {
            employeeService.activateByManager(employeeId);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/{employeeId}/deactivation")
    public ResponseEntity<ApiResponseDto<Boolean>> deactivateEmployee(@PathVariable Long employeeId) {
        try {
            employeeService.deactivate(employeeId);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{employeeId}/role")
    public ResponseEntity<ApiResponseDto<Boolean>> changeRole(@PathVariable Long employeeId,
                                                              @RequestBody RoleDto role) {
        String name = role.getRoleName();
        try {
            employeeService.changeRole(employeeId, name);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }
}
