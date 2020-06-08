package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.AddressDto;
import pl.gut.mateusz.mapper.AddressMapper;
import pl.gut.mateusz.service.AddressService;

import javax.validation.Valid;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/addresses")
public class AddressController {


    private final AddressService addressService;
    private final AddressMapper addressMapper;

    // @PreAuthorize("isAuthenticated() || hasRole('SELLER')")
    @PostMapping("/user")
    public AddressDto saveUserAddress(@RequestBody @Valid AddressDto addressDto) {
        return addressMapper
                .addressToAddressDto(addressService.saveUserAddress(addressMapper.addressDtoToAddress(addressDto)));
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/cinema")
    public AddressDto saveCinemaAddress(@RequestBody @Valid AddressDto addressDto) {
        return addressMapper
                .addressToAddressDto(addressService.saveCinemaAddress(addressMapper.addressDtoToAddress(addressDto)));
    }

    //@PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#addressDto.id) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/update/users")
    public AddressDto updateUserAddress(@RequestBody @Valid AddressDto addressDto) {
        return addressMapper.addressToAddressDto(addressService.updateUserAddress(addressMapper.addressDtoToAddress(addressDto)));
    }

    //@PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#addressDto.id) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/update/cinemas")
    public AddressDto updateCinemaAddress(@RequestBody @Valid AddressDto addressDto) {
        return addressMapper.addressToAddressDto(addressService
                .updateCinemaAddress(addressMapper.addressDtoToAddress(addressDto)));
    }

    //@PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public AddressDto getAddressById(@PathVariable Long id) {
        return addressMapper.addressToAddressDto(addressService.getById(id));
    }

    //@PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#addressId) || hasAnyRole('SELLER','ADMIN')")
    @DeleteMapping("/user/{addressId}")
    public void deleteUserAddress(@PathVariable Long addressId) {
        addressService.deleteByAddressIdFromUser(addressId);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/cinema")
    public void deleteCinemaAddress(@RequestParam Long addressId, @RequestParam Long cinemaId) {
        addressService.deleteByAddressIdFromCinema(addressId, cinemaId);
    }
}
