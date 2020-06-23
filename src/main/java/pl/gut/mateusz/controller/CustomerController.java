package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidCustomerException;
import pl.gut.mateusz.mapper.CustomerMapper;
import pl.gut.mateusz.service.CustomerService;

import javax.validation.Valid;
import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;

    @PostMapping
    public ResponseEntity<ApiResponseDto<UserDto>> saveCustomer(@RequestBody @Valid UserDto userDto) {
        Customer customer = customerMapper.userDtoToCustomer(userDto);
        Customer customerToReturn = null;

        try {
            customerToReturn = customerService.save(customer);
        } catch (NotValidCustomerException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<UserDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        UserDto dto = customerMapper.customerToUserDto(customerToReturn);
        ApiResponseDto<UserDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#userDto.id) || hasAnyRole('SELLER','ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<UserDto>> updateCustomer(@RequestBody @Valid UserDto userDto) {
        Customer customer = customerMapper.userDtoToCustomer(userDto);
        Customer customerToReturn = null;


        try {
            customerToReturn = customerService.update(customer);
        } catch (NotFoundCustomerException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<UserDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        } catch (NotValidCustomerException e) {
            log.error(Errors.CUSTOMER.getDscNotValid(), e);
            ApiResponseDto<UserDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.CUSTOMER.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        UserDto dto = customerMapper.customerToUserDto(customerToReturn);
        ApiResponseDto<UserDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<UserDto>> getCustomerById(@PathVariable Long id) {
        Customer customerToReturn = null;

        try {
            customerToReturn = customerService.getById(id);
        } catch (NotFoundCustomerException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<UserDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        UserDto dto = customerMapper.customerToUserDto(customerToReturn);
        ApiResponseDto<UserDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("isAuthenticated()")
    @GetMapping("/current")
    public ResponseEntity<ApiResponseDto<UserDto>> getCurrentCustomer()  {
        Customer customerToReturn = null;

        try {
            customerToReturn = customerService.getCurrent();
        } catch (NotFoundCustomerException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<UserDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        UserDto dto = customerMapper.customerToUserDto(customerToReturn);
        ApiResponseDto<UserDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<ApiResponseDto<Set<UserDto>>> getAllCustomers() {
        Set<UserDto> customerToReturn = null;
        Set<Customer> customers = customerService.getAllCustomers();

        if (customers != null) {
            customerToReturn = customerMapper.setCustomerToSetUserDto(customers);
        } else {
            ApiResponseDto<Set<UserDto>> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Set<UserDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(customerToReturn);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("@securityServiceImpl.hasAccessToUser(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteCustomer(@PathVariable Long id) {
        try {
            customerService.deleteById(id);
        } catch (NotFoundCustomerException e) {
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }
        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/activation/{code}")
    public ResponseEntity<ApiResponseDto<Boolean>> activateCustomer(@PathVariable String code) {
        try {
            customerService.activate(code);
        } catch (NotFoundCustomerException e) {
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/blocking/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> blockCustomer(@PathVariable Long id)  {
        try {
            customerService.block(id);
        } catch (NotFoundCustomerException e) {
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponseDto<Boolean>> resetPassword(@RequestParam String password) {
        try {
            customerService.changePassword(password);
        } catch (NotFoundCustomerException e) {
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
