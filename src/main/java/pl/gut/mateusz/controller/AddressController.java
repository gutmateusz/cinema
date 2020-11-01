package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.exception.NotFoundAddressException;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundUserException;
import pl.gut.mateusz.exception.NotValidAddressException;
import pl.gut.mateusz.mapper.AddressMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.AddressService;

import javax.validation.Valid;
import java.util.Set;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;
    private final AddressMapper addressMapper;

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/users")
    public ResponseEntity<ApiResponseDto<AddressDto>> addUserAddress(@RequestBody @Valid AddressDto addressDto) {
        Address address = addressMapper.addressDtoToAddress(addressDto);
        Address addressToReturn;

        try {
            addressToReturn = addressService.addUserAddress(address);
        } catch (NotFoundUserException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003, HttpStatus.BAD_REQUEST);
        } catch (NotValidAddressException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);

        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#addressDto.id) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/{addressId}/users/{customerId}")
    public ResponseEntity<ApiResponseDto<AddressDto>> updateUserAddress(@PathVariable Long addressId, @PathVariable Long customerId,
                                                                        @RequestBody @Valid AddressDto addressDto) {
        Address address = addressMapper.addressDtoToAddress(addressDto);
        Address addressToReturn;

        try {
            addressToReturn = addressService.updateUserAddress(addressId, customerId, address);
        } catch (NotFoundUserException | NotValidAddressException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        } catch (NotFoundAddressException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponseDto<Set<AddressDto>>> getUserAddresses(@PathVariable Long userId) {
        Set<Address> addressesToReturn;

        addressesToReturn = addressService.getAddressesByUserId(userId);

        Set<AddressDto> dto = addressMapper.setAddressToSetAddressDto(addressesToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    // @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#addressId) || hasAnyRole('SELLER','ADMIN')")
    @DeleteMapping("/{addressId}/users/{userId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteUserAddress(@PathVariable Long userId, @PathVariable Long addressId) {
        try {
            addressService.deleteAddressFromUser(userId, addressId);
        } catch (NotFoundUserException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        } catch (NotFoundAddressException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    //  @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/cinemas/{cinemaId}")
    public ResponseEntity<ApiResponseDto<AddressDto>> addCinemaAddress(@PathVariable Long cinemaId, @RequestBody @Valid AddressDto addressDto) {
        Address address = addressMapper.addressDtoToAddress(addressDto);
        Address addressToReturn;

        try {
            addressToReturn = addressService.addCinemaAddress(cinemaId, address);
        } catch (NotFoundCinemaException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        } catch (NotValidAddressException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00003, HttpStatus.BAD_REQUEST);
        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }


    // @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/cinemas/{cinemaId}")
    public ResponseEntity<ApiResponseDto<AddressDto>> updateCinemaAddress(@PathVariable Long cinemaId, @RequestBody @Valid AddressDto addressDto) {
        Address address = addressMapper.addressDtoToAddress(addressDto);
        Address addressToReturn;

        try {
            addressToReturn = addressService.updateCinemaAddress(cinemaId, address);
        } catch (NotFoundCinemaException | NotValidAddressException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        } catch (NotFoundAddressException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

   // @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/cinemas/{id}")
    public ResponseEntity<ApiResponseDto<AddressDto>> getCinemaAddress(@PathVariable Long id) {
        Address addressToReturn;

        try {
            addressToReturn = addressService.getAddressByCinemaId(id);
        } catch (NotFoundAddressException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001, HttpStatus.NOT_FOUND);
        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }


    //  @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/cinemas")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteCinemaAddress(@PathVariable Long id) {
        try {
            addressService.deleteAddressFromCinema(id);
        } catch (NotValidAddressException | NotFoundAddressException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002, HttpStatus.BAD_REQUEST);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }
}
