package pl.gut.mateusz.mapper.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dao.Cinema;
import pl.gut.mateusz.domain.dto.AddressDto;
import pl.gut.mateusz.mapper.AddressMapper;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AddressMapperImpl implements AddressMapper {


    @Override
    public AddressDto addressToAddressDto(Address address) {
        if (address == null) {
            return null;
        } else {
            return AddressDto
                    .builder()
                    .id(address.getId())
                    .street(address.getStreet())
                    .number(address.getNumber())
                    .secondNumber(address.getSecondNumber())
                    .code(address.getCode())
                    .city(address.getCity())
                    .country(address.getCountry())
                    .type(address.getType())
                    .cinemaId(cinema2CinemaId(address.getCinema()))
                    .build();
        }
    }

    @Override
    public Address addressDtoToAddress(AddressDto addressDto) {
        if (addressDto == null) {
            return null;
        } else {
            return Address
                    .builder()
                    .id(addressDto.getId())
                    .street(addressDto.getStreet())
                    .number(addressDto.getNumber())
                    .secondNumber(addressDto.getSecondNumber())
                    .code(addressDto.getCode())
                    .city(addressDto.getCity())
                    .country(addressDto.getCountry())
                    .type(addressDto.getType())
                    .cinema(cinemaId2Cinema(addressDto.getCinemaId()))
                    .build();
        }
    }

    @Override
    public Set<AddressDto> setAddressToSetAddressDto(Set<Address> addresses) {
        if (addresses == null) {
            return new HashSet<>();
        } else {
            return addresses
                    .stream()
                    .map(this::addressToAddressDto)
                    .collect(Collectors.toSet());
        }
    }

    private Cinema cinemaId2Cinema(Long id) {
        if (id == null) {
            return null;
        } else {
            return Cinema.builder().id(id).build();
        }
    }

    private Long cinema2CinemaId(Cinema cinema) {
        if (cinema == null || cinema.getId() == null) {
            return null;
        } else {
            return cinema.getId();
        }
    }
}
