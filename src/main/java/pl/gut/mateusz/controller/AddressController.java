package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Address;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.exception.NotFoundAddressException;
import pl.gut.mateusz.exception.NotFoundCinemaException;
import pl.gut.mateusz.exception.NotFoundUserException;
import pl.gut.mateusz.exception.NotValidAddressException;
import pl.gut.mateusz.mapper.AddressMapper;
import pl.gut.mateusz.service.AddressService;

import javax.validation.Valid;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;
    private final AddressMapper addressMapper;

    //  @PreAuthorize("isAuthenticated() || hasRole('SELLER')")
    @PostMapping("/users")
    public ResponseEntity<ApiResponseDto<AddressDto>> saveUserAddress(@RequestBody @Valid AddressDto addressDto) {
        Address address = addressMapper.addressDtoToAddress(addressDto);
        Address addressToReturn = null;

        try {
            addressToReturn = addressService.addUserAddress(address);
        } catch (NotFoundUserException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/cinema")
    public ResponseEntity<ApiResponseDto<AddressDto>> saveCinemaAddress(@RequestBody @Valid AddressDto addressDto) {
        Address address = addressMapper.addressDtoToAddress(addressDto);
        Address addressToReturn = null;

        try {
            addressToReturn = addressService.addCinemaAddress(address);
        } catch (NotFoundCinemaException e) {
            log.error(Errors.CINEMA.getDscExists(), e);
            ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotValidAddressException e) {
            log.error(Errors.ADDRESS.getDscNotValid(), e);
            ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.ADDRESS.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#addressDto.id) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/update/users")
    public ResponseEntity<ApiResponseDto<AddressDto>> updateUserAddress(@RequestBody @Valid AddressDto addressDto) {
        Address address = addressMapper.addressDtoToAddress(addressDto);
        Address addressToReturn ;

        try {
            addressToReturn = addressService.updateUserAddress(address);
        } catch (NotFoundUserException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotValidAddressException e) {
            log.error(Errors.ADDRESS.getDscNotValid(), e);
            ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.ADDRESS.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundAddressException e) {
            log.error(Errors.ADDRESS.getDscExists(), e);
            ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.ADDRESS.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //@PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#addressDto.id) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/update/cinemas")
    public ResponseEntity<ApiResponseDto<AddressDto>> updateCinemaAddress(@RequestBody @Valid AddressDto addressDto) {
        Address address = addressMapper.addressDtoToAddress(addressDto);
        Address addressToReturn ;

        try {
            addressToReturn = addressService.updateCinemaAddress(address);
        } catch (NotFoundCinemaException e) {
            log.error(Errors.CINEMA.getDscExists(), e);
            ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundAddressException e) {
            log.error(Errors.ADDRESS.getDscExists(), e);
            ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.ADDRESS.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //@PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<AddressDto>> getAddressById(@PathVariable Long id) {
        Address addressToReturn;

        try {
            addressToReturn = addressService.getById(id);
        } catch (NotFoundAddressException e) {
            log.error(Errors.ADDRESS.getDscExists(), e);
            ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.ADDRESS.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        AddressDto dto = addressMapper.addressToAddressDto(addressToReturn);
        ApiResponseDto<AddressDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //@PreAuthorize("@securityServiceImpl.hasOwnAccessToAddress(#addressId) || hasAnyRole('SELLER','ADMIN')")
    @DeleteMapping("/users/{addressId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteUserAddress(@PathVariable Long addressId) {
        try {
            addressService.deleteAddressFromUser(addressId);
        } catch (NotFoundUserException e) {
            log.error(Errors.CUSTOMER.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundAddressException e) {
            log.error(Errors.ADDRESS.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.ADDRESS.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/cinemas/{addressId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteCinemaAddress(@PathVariable Long addressId) {
        try {
            addressService.deleteAddressFromCinema(addressId);
        } catch (NotValidAddressException e) {
            log.error(Errors.ADDRESS.getDscNotValid(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.ADDRESS.getDscNotValid()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundAddressException e) {
            log.error(Errors.ADDRESS.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.ADDRESS.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundCinemaException e) {
            log.error(Errors.CINEMA.getDscExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CINEMA.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    private ApiErrorDto getErrorDto(ApiErrorCodeEnum apiErrorCode, String msg) {
        return ApiErrorDto.builder()
                .apiErrorCode(apiErrorCode)
                .msg(msg)
                .build();
    }
}
