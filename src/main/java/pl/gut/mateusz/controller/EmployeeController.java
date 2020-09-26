package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dto.*;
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

   // @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<EmployeeDto>> saveEmployee(@RequestBody @Valid EmployeeDto employeeDto) {
        Employee employee = employeeMapper.employeeDtoToEmployee(employeeDto);
        Employee employeeToReturn;

        try {
            employeeToReturn = employeeService.save(employee);
        } catch (NotValidEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00003,
                    HttpStatus.BAD_REQUEST);
        }

        EmployeeDto dto = employeeMapper.employeeToEmployeeDto(employeeToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

   // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#employeeDto.id) || hasAnyRole('MANAGER', 'ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<EmployeeDto>> updateEmployee(@RequestBody EmployeeDto employeeDto) {
        Employee employee = employeeMapper.employeeDtoToEmployee(employeeDto);
        Employee employeeToReturn;

        try {
            employeeToReturn = employeeService.update(employee);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        } catch (NotValidEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00003,
                    HttpStatus.NOT_FOUND);
        }

        EmployeeDto dto = employeeMapper.employeeToEmployeeDto(employeeToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

   // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#id) || hasAnyRole('MANAGER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<EmployeeDto>> getEmployeeById(@PathVariable Long id) {
        Employee employeeToReturn;

        try {
            employeeToReturn = employeeService.getById(id);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        EmployeeDto dto = employeeMapper.employeeToEmployeeDto(employeeToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

  //  @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/cinemas/{id}")
    public ResponseEntity<ApiResponseDto<Page<EmployeeDto>>> getEmployeeByCinemaId(@PathVariable Long id,
                                                                                   @RequestParam Integer page,
                                                                                   @RequestParam Integer size) {
        Page<Employee> employeesToReturn = employeeService.getEmployeesByCinema(id, PageRequest.of(page, size));

        Page<EmployeeDto> dto = employeeMapper.pageEmployeeToPageEmployeeDto(employeesToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

   // @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<EmployeeDto>>> getEmployeePage(@RequestParam Integer page,
                                                                             @RequestParam Integer size) {
        Page<Employee> employeesPage = employeeService.getEmployeePage(PageRequest.of(page, size));

        Page<EmployeeDto> dto = employeeMapper.pageEmployeeToPageEmployeeDto(employeesPage);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponseDto<Boolean>> resetPassword(@RequestParam String password) {
        try {
            employeeService.changePassword(password);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }
        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

   // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteEmployee(@PathVariable Long id) {
        try {
            employeeService.deleteById(id);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }


   // @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/{id}/activation")
    public ResponseEntity<ApiResponseDto<Boolean>> activateEmployeeByAdmin(@PathVariable Long id) {
        try {
            employeeService.activateByManager(id);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}/deactivation")
    public ResponseEntity<ApiResponseDto<Boolean>> deactivateEmployee(@PathVariable Long id) {
        try {
            employeeService.deactivate(id);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}/employee-role")
    public ResponseEntity<ApiResponseDto<Boolean>> setEmployee(@PathVariable Long id) {
        try {
            employeeService.grantEmployee(id);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}/manager-role")
    public ResponseEntity<ApiResponseDto<Boolean>> setManager(@PathVariable Long id) {
        try {
            employeeService.grantManager(id);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}/seller-role")
    public ResponseEntity<ApiResponseDto<Boolean>> setSeller(@PathVariable Long id) {
        try {
            employeeService.grantSeller(id);
        } catch (NotFoundEmployeeException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }
}
