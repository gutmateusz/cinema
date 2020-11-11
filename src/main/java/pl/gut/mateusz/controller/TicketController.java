package pl.gut.mateusz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.dto.*;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.mapper.TicketMapper;
import pl.gut.mateusz.mapper.apiresponse.ApiResponseMapperNotificator;
import pl.gut.mateusz.service.TicketService;

import javax.validation.Valid;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final TicketMapper ticketMapper;


    @PreAuthorize("isAuthenticated()")
    @PostMapping
    public ResponseEntity<ApiResponseDto<TicketDto>> buyByInternet(@RequestBody @Valid TicketDto ticketDto) {
        Ticket ticket = ticketMapper.ticketDtoToTicket(ticketDto);
        Ticket ticketToBuy;

        try {
            ticketToBuy = ticketService.buyByInternet(ticket);
        } catch (NotValidTicketException | NotValidCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFoundCustomerException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        } catch (NotFoundRepertoireException | NotFoundPriceException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00003,
                    HttpStatus.NOT_FOUND);
        }

        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToBuy);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("hasRole('SELLER')")
    @PostMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponseDto<TicketDto>> buyOnSite(@PathVariable Long customerId,
                                                               @RequestBody @Valid TicketDto ticketDto) {
        Ticket ticket = ticketMapper.ticketDtoToTicket(ticketDto);
        Ticket ticketToBuy;

        try {
            ticketToBuy = ticketService.buyOnSite(customerId, ticket);
        } catch (NotValidCinemaHallException | NotValidTicketException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.NOT_FOUND);
        } catch (NotFoundRepertoireException | NotFoundEmployeeException | NotFoundCustomerException | NotFoundPriceException e) {
            return ApiResponseMapperNotificator.responseEntityException(e,
                    ApiErrorCodeEnum.API_ERROR_CODE_00003,
                    HttpStatus.NOT_FOUND);
        }

        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToBuy);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToTicket(#ticketId) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/{ticketId}")
    public ResponseEntity<ApiResponseDto<TicketDto>> updateTicket(@RequestBody @Valid TicketDto ticketDto,
                                                                  @PathVariable Long ticketId) {
        Ticket ticketToUpdate;
        Ticket ticket = ticketMapper.ticketDtoToTicket(ticketDto);

        try {
            ticketToUpdate = ticketService.changeSeats(ticketId, ticket);
        } catch (NotValidTicketException | NotValidCinemaHallException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.NOT_FOUND);
        } catch (NotFountTicketException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToUpdate);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToTicket(#ticketId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{ticketId}")
    public ResponseEntity<ApiResponseDto<TicketDto>> getTicketById(@PathVariable Long ticketId) {
        Ticket ticketToReturn;
        try {
            ticketToReturn = ticketService.getById(ticketId);
        } catch (NotFountTicketException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<ApiResponseDto<Page<TicketDto>>> getTicketsPageByCustomerId(@PathVariable Long customerId,
                                                                                      @RequestParam Integer page,
                                                                                      @RequestParam Integer size) {
        Page<Ticket> ticketsToReturn = ticketService.getPageByCustomerId(customerId, PageRequest.of(page, size));

        Page<TicketDto> dto = ticketMapper.pageTicketToPageTicketDto(ticketsToReturn);
        return ApiResponseMapperNotificator.responseEntity(dto);
    }

    @PreAuthorize("isAuthenticated() || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{ticketId}")
    public ResponseEntity<ApiResponseDto<Boolean>> deleteTicket(@PathVariable Long ticketId) {
        try {
            ticketService.deleteById(ticketId);
        } catch (NotFountTicketException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("@securityServiceImpl.hasAccessToTicket(#ticketId) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/{ticketId}/cancellation")
    public ResponseEntity<ApiResponseDto<Boolean>> cancelTicket(@PathVariable Long ticketId) {
        try {
            ticketService.cancelTicket(ticketId);
        } catch (NotValidTicketException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00002,
                    HttpStatus.BAD_REQUEST);
        } catch (NotFountTicketException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }

        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }

    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/{ticketId}/suspension")
    public ResponseEntity<ApiResponseDto<Boolean>> suspendTicket(@PathVariable Long ticketId) {
        try {
            ticketService.suspendTicket(ticketId);
        } catch (NotFountTicketException e) {
            return ApiResponseMapperNotificator.responseEntityException(e, ApiErrorCodeEnum.API_ERROR_CODE_00001,
                    HttpStatus.NOT_FOUND);
        }
        return ApiResponseMapperNotificator.responseEntity(Boolean.TRUE);
    }
}
