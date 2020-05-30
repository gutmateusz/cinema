package pl.gut.mateusz.mapper.impl;

import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dto.UserDto;
import pl.gut.mateusz.mapper.CustomerMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CustomerMapperImpl implements CustomerMapper {

    @Override
    public UserDto customerToUserDto(Customer customer) {
        return customer ==  null ? null :UserDto.builder()
                .id(customer.getId())
                .name(customer.getName())
                .surname(customer.getSurname())
                .password(customer.getPassword())
                .email(customer.getEmail())
                .birthDate(customer.getBirthDate().toString())
                .build();
    }

    @Override
    public Customer userDtoToCustomer(UserDto userDto) {
        return userDto ==  null ? null : Customer.builder()
                .id(userDto.getId())
                .name(userDto.getName())
                .surname(userDto.getSurname())
                .password(userDto.getPassword())
                .email(userDto.getEmail())
                .birthDate(LocalDate.parse(userDto.getBirthDate()))
                .build();
    }

    @Override
    public List<UserDto> listCustomerToListUserDto(List<Customer> customers) {
        return customers ==  null ? null: customers
                .stream()
                .map(this::customerToUserDto)
                .collect(Collectors.toList());
    }
}
