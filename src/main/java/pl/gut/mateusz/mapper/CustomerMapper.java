package pl.gut.mateusz.mapper;

import org.springframework.data.domain.Page;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dto.UserDto;

import java.util.List;
import java.util.Set;

public interface CustomerMapper {
    UserDto customerToUserDto(Customer customer);

    Customer userDtoToCustomer(UserDto userDto);

    Set<UserDto> setCustomerToSetUserDto(Set<Customer> customers);

    Page<UserDto> pageCustomerToPageUserDto(Page<Customer> customers);
}
