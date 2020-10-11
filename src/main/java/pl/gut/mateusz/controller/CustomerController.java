package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.exception.NotAgreedCustomerException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidAgeUserException;
import pl.gut.mateusz.exception.NotValidCustomerException;
import pl.gut.mateusz.mapper.CustomerMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.CustomerService;

import javax.validation.Valid;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;

    @PostMapping
    public ResponseEntity<ApiResponseDto<UserDto>> saveCustomer(@RequestBody @Valid UserDto userDto) {
        Customer customer = customerMapper.userDtoToCustomer(userDto);
        Customer customerToReturn;

        try {
            customerToReturn = customerService.save(customer);
        } catch (NotValidAgeUserException | NotValidCustomerException | NotAgreedCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        }

        UserDto dto = customerMapper.customerToUserDto(customerToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId)")
    @PutMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponseDto<UserDto>> updateCustomer(@PathVariable Long customerId, @RequestBody @Valid UserDto userDto) {
        Customer customer = customerMapper.userDtoToCustomer(userDto);
        Customer customerToReturn;

        try {
            customerToReturn = customerService.update(customerId, customer);
        } catch (NotValidCustomerException | NotValidAgeUserException | NotAgreedCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        UserDto dto = customerMapper.customerToUserDto(customerToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasAnyRole('SELLER','ADMIN')")
    @PutMapping("/site/{customerId}")
    public ResponseEntity<ApiResponseDto<UserDto>> updateCustomerOnSIte(@PathVariable Long customerId, @RequestBody @Valid UserDto userDto) {
        Customer customer = customerMapper.userDtoToCustomer(userDto);
        Customer customerToReturn;

        try {
            customerToReturn = customerService.updateOnSite(customerId, customer);
        } catch (NotValidCustomerException | NotAgreedCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        UserDto dto = customerMapper.customerToUserDto(customerToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{customerId}")
    public ResponseEntity<ApiResponseDto<UserDto>> getCustomerById(@PathVariable Long customerId) {
        Customer customerToReturn;

        try {
            customerToReturn = customerService.getById(customerId);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        UserDto dto = customerMapper.customerToUserDto(customerToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/current")
    public ResponseEntity<ApiResponseDto<UserDto>> getCurrentCustomer() {
        Customer customerToReturn;

        try {
            customerToReturn = customerService.getCurrent();
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        UserDto dto = customerMapper.customerToUserDto(customerToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<ApiResponseDto<Set<UserDto>>> getAllCustomers() {
        Set<Customer> customers = customerService.getAllCustomers();
        Set<UserDto> customerToReturn;

        customerToReturn = customerMapper.setCustomerToSetUserDto(customers);

        return ApiResponseMapperNotificator.responseEntity(customerToReturn);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{customerId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteCustomer(@PathVariable Long customerId) {
        try {
            customerService.deleteById(customerId);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PutMapping("/activation/{code}")
    public ResponseEntity<ApiResponseDto<Boolean>> activateCustomer(@PathVariable String code) {
        try {
            customerService.activate(code);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/blocking/{customerId}")
    public ResponseEntity<ApiResponseDto<Boolean>> blockCustomer(@PathVariable Long customerId) {
        try {
            customerService.block(customerId);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PutMapping("/password")
    public ResponseEntity<ApiResponseDto<Boolean>> resetPassword(@RequestParam String password) {
        try {
            customerService.changeCustomerPassword(password);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }
}
