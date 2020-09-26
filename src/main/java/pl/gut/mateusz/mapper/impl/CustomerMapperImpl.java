package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dto.UserDto;
import pl.gut.mateusz.mapper.CustomerMapper;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CustomerMapperImpl implements CustomerMapper {

    @Override
    public UserDto customerToUserDto(Customer customer) {
        if (customer == null) {
            return null;
        } else {
            return UserDto.builder()
                    .id(customer.getId())
                    .name(customer.getName())
                    .surname(customer.getSurname())
                    .password(customer.getPassword())
                    .email(customer.getEmail())
                    .birthDate(customer.getBirthDate().toString())
                    .agreedWithPolicy(customer.isAgreedWithPolicy())
                    .build();
        }
    }

    @Override
    public Customer userDtoToCustomer(UserDto userDto) {
        if (userDto == null) {
            return null;
        } else {
            return Customer.builder()
                    .id(userDto.getId())
                    .name(userDto.getName())
                    .surname(userDto.getSurname())
                    .password(userDto.getPassword())
                    .email(userDto.getEmail())
                    .birthDate(LocalDate.parse(userDto.getBirthDate()))
                    .agreedWithPolicy(userDto.isAgreedWithPolicy())
                    .build();
        }
    }

    @Override
    public Set<UserDto> setCustomerToSetUserDto(Set<Customer> customers) {
        if (customers == null) {
            return new HashSet<>();
        } else {
            return customers
                    .stream()
                    .map(this::customerToUserDto)
                    .collect(Collectors.toSet());
        }
    }

    @Override
    public Page<UserDto> pageCustomerToPageUserDto(Page<Customer> customers) {
        if (customers == null) {
            return null;
        } else {
            return customers.map(this::customerToUserDto);
        }
    }
}
