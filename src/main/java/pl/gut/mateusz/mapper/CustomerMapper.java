package pl.gut.mateusz.mapper;

import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dto.UserDto;

import java.util.List;

public interface CustomerMapper {
    UserDto customerToUserDto(Customer customer);

    Customer userDtoToCustomer(UserDto userDto);

    List<UserDto> listCustomerToListUserDto(List<Customer> customers);
}
