package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.UserDto;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidCustomerException;
import pl.gut.mateusz.exception.NotValidUserException;
import pl.gut.mateusz.mapper.CustomerMapper;
import pl.gut.mateusz.service.CustomerService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;

    @PostMapping
    public UserDto saveCustomer(@RequestBody  UserDto userDto) throws NotValidCustomerException {
        return customerMapper.customerToUserDto(customerService.save(customerMapper.userDtoToCustomer(userDto)));
    }

    // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#userDto.id) || hasAnyRole('SELLER','ADMIN')")
    @PutMapping
    public UserDto updateCustomer(@RequestBody  UserDto userDto) throws NotValidCustomerException, NotValidUserException {
        return customerMapper.customerToUserDto(customerService.update(customerMapper.userDtoToCustomer(userDto)));
    }

    // @PreAuthorize("@securityServiceImpl.hasAccessToUser(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public UserDto getCustomerById(@PathVariable Long id) throws NotFoundCustomerException {
        return customerMapper.customerToUserDto(customerService.getById(id));
    }

    // @PreAuthorize("isAuthenticated()")
    @GetMapping("/current")
    public UserDto getCurrentCustomer() throws NotFoundCustomerException {
        return customerMapper.customerToUserDto(customerService.getCurrent());
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public List<UserDto> getAllCustomers() {
        return customerMapper.listCustomerToListUserDto(customerService.getAllCustomers());
    }

    //  @PreAuthorize("@securityServiceImpl.hasAccessToUser(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable Long id) {
        customerService.deleteById(id);
    }

    @PutMapping("/activation/{code}")
    public void activateCustomer(@PathVariable String code) {
        customerService.activate(code);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/blocking/{id}")
    public UserDto blockCustomer(@PathVariable Long id) throws NotFoundCustomerException {
        return customerMapper.customerToUserDto(customerService.block(id));
    }

    @PutMapping("/password")
    public void resetPassword(@RequestParam String password) {
        customerService.changePassword(password);
    }
}
