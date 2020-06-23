package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Employee;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundEmployeeException;
import pl.gut.mateusz.exception.NotValidEmployeeException;
import pl.gut.mateusz.mapper.EmployeeMapper;
import pl.gut.mateusz.service.EmployeeService;

import javax.validation.Valid;
import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeMapper employeeMapper;

    //  @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponseDto<EmployeeDto>> saveEmployee(@RequestBody @Valid EmployeeDto employeeDto) {
        Employee employee = employeeMapper.employeeDtoToEmployee(employeeDto);
        Employee employeeToReturn = null;

        try {
            employeeToReturn = employeeService.save(employee);
        } catch (NotFoundCinemaException e) {
            log.error(Errors.CINEMA.getDscExists(), e);
            ApiResponseDto<EmployeeDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        } catch (NotValidEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscNotValid(), e);
            ApiResponseDto<EmployeeDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.CUSTOMER.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        EmployeeDto dto = employeeMapper.employeeToEmployeeDto(employeeToReturn);
        ApiResponseDto<EmployeeDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#employeeDto.id) || hasAnyRole('MANAGER', 'ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<EmployeeDto>> updateEmployee(@RequestBody EmployeeDto employeeDto) {
        Employee employee = employeeMapper.employeeDtoToEmployee(employeeDto);
        Employee employeeToReturn = null;

        try {
            employeeToReturn = employeeService.update(employee);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<EmployeeDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        EmployeeDto dto = employeeMapper.employeeToEmployeeDto(employeeToReturn);
        ApiResponseDto<EmployeeDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#id) || hasAnyRole('MANAGER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<EmployeeDto>> getEmployeeById(@PathVariable Long id) {
        Employee employeeToReturn = null;

        try {
            employeeToReturn = employeeService.getById(id);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<EmployeeDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }


        EmployeeDto dto = employeeMapper.employeeToEmployeeDto(employeeToReturn);
        ApiResponseDto<EmployeeDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/list")
    public ResponseEntity<ApiResponseDto<Set<EmployeeDto>>> getEmployeeList() {
        Set<Employee> employeesToReturn = employeeService.getEmployeeList();

        Set<EmployeeDto> dto = employeeMapper.setEmployeeToSetEmployeeDto(employeesToReturn);
        ApiResponseDto<Set<EmployeeDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @GetMapping("/page")
    public ResponseEntity<ApiResponseDto<Page<EmployeeDto>>> getEmployeePage(@RequestParam Integer page, @RequestParam Integer size) {
        Page<Employee> employeesPage = employeeService.getEmployeePage(PageRequest.of(page, size));

        Page<EmployeeDto> dto = employeeMapper.pageEmployeeToPageEmployeeDto(employeesPage);
        ApiResponseDto<Page<EmployeeDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponseDto<Boolean>> resetPassword(@RequestParam String password) {

        try {
            employeeService.changePassword(password);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteEmployee(@PathVariable Long id) {
        try {
            employeeService.deleteById(id);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }


    // @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @PutMapping("/activation/")
    public ResponseEntity<ApiResponseDto<Boolean>> activateEmployeeByAdmin(@RequestParam Long id) {
        try {
            employeeService.activateByManager(id);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/deactivation/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deactivateEmployee(@PathVariable Long id) {
        try {
            employeeService.deactivate(id);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/employee-role/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> setEmployee(@PathVariable Long id) {
        try {
            employeeService.grantEmployee(id);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/manager-role/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> setManager(@PathVariable Long id) {
        try {
            employeeService.grantManager(id);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/seller-role/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> setSeller(@PathVariable Long id) {
        try {
            employeeService.grantSeller(id);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    private ApiErrorDto getErrorDto(ApiErrorCodeEnum apiErrorCode, String msg) {
        return ApiErrorDto.builder()
                .apiErrorCode(apiErrorCode)
                .msg(msg)
                .build();
    }
}
