package pl.gut.mateusz.mapper.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dto.AddressDto;
import pl.gut.mateusz.domain.enums.AddressType;
import pl.gut.mateusz.mapper.AddressMapper;

@Component
@RequiredArgsConstructor
public class AddressMapperImpl implements AddressMapper {
    @Override
    public AddressDto addressToAddressDto(Address address) {
        return address == null ? null : AddressDto
                .builder()
                .id(address.getId())
                .street(address.getStreet())
                .number(address.getNumber())
                .secondNumber(address.getSecondNumber())
                .code(address.getCode())
                .city(address.getCity())
                .country(address.getCountry())
                .type(address.getType())
                .cinemaId(address.getCinema() == null ? null : address.getCinema().getId())
                .build();
    }

    @Override
    public Address addressDtoToAddress(AddressDto addressDto) {
        return addressDto == null ? null : Address
                .builder()
                .id(addressDto.getId())
                .street(addressDto.getStreet())
                .number(addressDto.getNumber())
                .secondNumber(addressDto.getSecondNumber())
                .code(addressDto.getCode())
                .city(addressDto.getCity())
                .country(addressDto.getCountry())
                .type(addressDto.getType())
                .cinema(addressDto.getCinemaId() == null ? null : Cinema.builder().id(addressDto.getCinemaId()).build())
                .build();
    }
}
