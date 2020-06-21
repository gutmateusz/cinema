package pl.gut.mateusz.controller;

import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dao.Ticket;
import pl.gut.mateusz.domain.dto.TicketDto;
import pl.gut.mateusz.exception.*;
import pl.gut.mateusz.mapper.TicketMapper;
import pl.gut.mateusz.service.TicketService;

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
    public ResponseEntity<TicketDto> buyByInternet(@RequestBody TicketDto ticketDto) {
        Ticket ticket = ticketMapper.ticketDtoToTicket(ticketDto);
        Ticket ticketToBuy = null;
        try {
            ticketToBuy = ticketService.buyByInternet(ticket);
        } catch (NotFoundException e) {
            log.error("Can not buy ticket ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (NotFoundRepertoireException e) {
            log.error("Repertoire does not exist", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (NotFoundPriceException e) {
            log.error("Price does not exist", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (NotFoundCustomerException e) {
            log.error("Customer does not exist", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (TakenSeatsException e) {
            log.error("Seat is already taken", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToBuy);
        return ResponseEntity.ok(dto);
    }

    private TicketDto mapAndExecute(@RequestBody TicketDto ticketDto) throws NotFoundException, NotFoundCustomerException, NotFoundRepertoireException, TakenSeatsException, NotFoundPriceException {
        return ticketMapper.ticketToTicketDto(ticketService.buyByInternet(ticketMapper.ticketDtoToTicket(ticketDto)));
    }
    //  @PreAuthorize("hasRole('SELLER')")
    @PostMapping("/site")
    public ResponseEntity<TicketDto>  buyOnSite(@RequestBody TicketDto ticketDto) /*throws NotFoundException, NotFoundCustomerException, NotFoundRepertoireException, TakenSeatsException, NotFoundEmployeeException, NotFoundPriceException*/ {
        Ticket ticket = ticketMapper.ticketDtoToTicket(ticketDto);
        Ticket ticketToBuy = null;

        try {
            ticketToBuy = ticketService.buyOnSite(ticket);
        } catch (NotFoundException e) {
            log.error("Can not buy ticket ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (NotFoundCustomerException e) {
            log.error("Customer does not exist", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (NotFoundEmployeeException e) {
            log.error("Employee does not exist", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (TakenSeatsException e) {
            log.error("Seat is taken", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (NotFoundPriceException e) {
            log.error("Price does not exist", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (NotFoundRepertoireException e) {
            log.error("Repertoire does not exist", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        TicketDto dto = ticketMapper.ticketToTicketDto(ticketToBuy);
        return ResponseEntity.ok(dto);
    }

    //   @PreAuthorize("@securityServiceImpl.hasAccessToUser(#ticketDto.customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping
    public TicketDto updateTicket(@RequestBody TicketDto ticketDto) throws NotFoundException, NotFoundTicketException {
        return ticketMapper.ticketToTicketDto(ticketService.update(ticketMapper.ticketDtoToTicket(ticketDto)));
    }

    //  @PreAuthorize("@securityServiceImpl.hasAccessToTicket(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<TicketDto> getTicketById(@PathVariable Long id) {
        Ticket tocket = null;
        try {
            tocket = ticketService.getById(id);
        } catch (NotFountTicketException e) {
            log.error("", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        TicketDto dto = ticketMapper.ticketToTicketDto(tocket);

        return ResponseEntity.ok(dto);
    }

    //   @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/page")
    public Page<TicketDto> getTicketsPageByCustomerId(@RequestParam Long customerId,
                                                      @RequestParam Integer page, @RequestParam Integer size) {
        return ticketMapper.pageTicketToPageTicketDto(
                ticketService.getPageByCustomerId(customerId,
                        PageRequest.of(page, size)));
    }

    //  @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/list")
    public Set<TicketDto> getTicketListByCustomerId(@RequestParam Long customerId) {
        return ticketMapper.listTicketToListTicketDto(ticketService.getAllByCustomerId(customerId));
    }

    // @PreAuthorize("isAuthenticated() || hasAnyRole('SELLER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteTicket(@PathVariable Long id) {
        ticketService.deleteById(id);
    }

    //  @PreAuthorize("isAuthenticated() || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/cancellation/{id}")
    public void cancelTicket(@PathVariable Long id) {
        ticketService.cancelTicket(id);
    }

    //  @PreAuthorize("isAuthenticated() || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping("/suspend/{id}")
    public void suspendTicket(@PathVariable Long id) {
        ticketService.suspendTicket(id);
    }
}
