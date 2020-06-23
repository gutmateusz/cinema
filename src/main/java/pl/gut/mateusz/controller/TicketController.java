package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.domain.enums.Errors;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.mapper.TicketMapper;
import pl.gut.mateusz.service.TicketService;

import javax.validation.Valid;
import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final TicketMapper ticketMapper;

    //  @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ApiResponseDto<TicketDto>> buyByInternet(@RequestBody @Valid TicketDto ticketDto) {
        Ticket ticket = ticketMapper.ticketDtoToTicket(ticketDto);
        Ticket ticketToBuy;

        try {
            ticketToBuy = ticketService.buyByInternet(ticket);
        } catch (NotFoundTicketException e) {
            log.error(Errors.TICKET.getDscExists(), e);
            ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.TICKET.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundCustomerException e) {
            log.error(Errors.CUSTOMER.getDscNotExists(), e);
            ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundRepertoireException e) {
            log.error(Errors.REPERTOIRE.getDscNotExists(), e);
            ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.REPERTOIRE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToBuy);
        ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("hasRole('SELLER')")
    @PostMapping("/site")
    public ResponseEntity<ApiResponseDto<TicketDto>> buyOnSite(@RequestBody @Valid TicketDto ticketDto) {
        Ticket ticket = ticketMapper.ticketDtoToTicket(ticketDto);
        Ticket ticketToBuy;

        try {
            ticketToBuy = ticketService.buyOnSite(ticket);
        } catch (NotFoundTicketException e) {
            log.error(Errors.TICKET.getDscExists(), e);
            ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00002, Errors.TICKET.getDscExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundCustomerException e) {
            log.error(Errors.CUSTOMER.getDscNotExists(), e);
            ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.CUSTOMER.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundRepertoireException e) {
            log.error(Errors.REPERTOIRE.getDscNotExists(), e);
            ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.REPERTOIRE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        } catch (NotFoundEmployeeException e) {
            log.error(Errors.EMPLOYEE.getDscNotExists(), e);
            ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.EMPLOYEE.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseDto);
        }

        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToBuy);
        ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //   @PreAuthorize("@securityServiceImpl.hasAccessToUser(#ticketDto.customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping
    public ResponseEntity<ApiResponseDto<TicketDto>> updateTicket(@RequestBody @Valid TicketDto ticketDto) {
        Ticket ticket = ticketMapper.ticketDtoToTicket(ticketDto);
        Ticket ticketToUpdate;

        try {
            ticketToUpdate = ticketService.update(ticket);
        } catch (NotFoundTicketException e) {
            log.error(Errors.TICKET.getDscNotExists(), e);
            ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.TICKET.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToUpdate);
        ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("@securityServiceImpl.hasAccessToTicket(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<TicketDto>> getTicketById(@PathVariable Long id) {
        Ticket ticketToReturn;
        try {
            ticketToReturn = ticketService.getById(id);
        } catch (NotFountTicketException e) {
            log.error(Errors.TICKET.getDscNotExists(), e);
            ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.TICKET.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToReturn);
        ApiResponseDto<TicketDto> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //   @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/page")
    public ResponseEntity<ApiResponseDto<Page<TicketDto>>> getTicketsPageByCustomerId(@RequestParam Long customerId,
                                                                                      @RequestParam Integer page, @RequestParam Integer size) {
        Page<Ticket> ticketsToReturn = ticketService.getPageByCustomerId(customerId, PageRequest.of(page, size));

        Page<TicketDto> dto = ticketMapper.pageTicketToPageTicketDto(ticketsToReturn);
        ApiResponseDto<Page<TicketDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/list")
    public ResponseEntity<ApiResponseDto<Set<TicketDto>>> getTicketListByCustomerId(@RequestParam Long customerId) {
        Set<Ticket> ticketsToReturn = ticketService.getAllByCustomerId(customerId);

        Set<TicketDto> dto = ticketMapper.listTicketToListTicketDto(ticketsToReturn);
        ApiResponseDto<Set<TicketDto>> responseDto = new ApiResponseDto<>();
        responseDto.setContent(dto);
        return ResponseEntity.ok(responseDto);
    }

    // @PreAuthorize("isAuthenticated() || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteTicket(@PathVariable Long id) {
        try {
            ticketService.deleteById(id);
        } catch (NotFountTicketException e) {
            log.error(Errors.TICKET.getDscNotExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.TICKET.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("isAuthenticated() || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/cancellation/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>> cancelTicket(@PathVariable Long id) {
        try {
            ticketService.cancelTicket(id);
        } catch (NotFountTicketException e) {
            log.error(Errors.TICKET.getDscNotExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.TICKET.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
        }

        ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();
        responseDto.setContent(Boolean.TRUE);
        return ResponseEntity.ok(responseDto);
    }

    //  @PreAuthorize("isAuthenticated() || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/suspend/{id}")
    public ResponseEntity<ApiResponseDto<Boolean>>  suspendTicket(@PathVariable Long id) {
        try {
            ticketService.suspendTicket(id);
        } catch (NotFountTicketException e) {
            log.error(Errors.TICKET.getDscNotExists(), e);
            ApiResponseDto<Boolean> responseDto = new ApiResponseDto<>();

            responseDto.setError(getErrorDto(ApiErrorCodeEnum.API_ERROR_CODE_00001, Errors.TICKET.getDscNotExists()));
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseDto);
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
