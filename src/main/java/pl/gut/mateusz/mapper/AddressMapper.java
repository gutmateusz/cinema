package pl.gut.mateusz.mapper;

import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dto.AddressDto;

import java.util.Set;

public interface AddressMapper {

    AddressDto addressToAddressDto(Address address);

    Address addressDtoToAddress(AddressDto addressDto);

    Set<AddressDto> setAddressToSetAddressDto(Set<Address> addresses);
}
