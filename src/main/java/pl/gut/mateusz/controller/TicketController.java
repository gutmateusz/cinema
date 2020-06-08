package pl.gut.mateusz.controller;

import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import pl.gut.mateusz.domain.dto.TicketDto;
import pl.gut.mateusz.mapper.TicketMapper;
import pl.gut.mateusz.service.TicketService;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final TicketMapper ticketMapper;

    //  @PreAuthorize("isAuthenticated()")
    @PostMapping
    public TicketDto buyByInternet(@RequestBody TicketDto ticketDto) throws NotFoundException {
        return ticketMapper.ticketToTicketDto(ticketService.buyByInternet(ticketMapper.ticketDtoToTicket(ticketDto)));
    }

    //  @PreAuthorize("hasRole('SELLER')")
    @PostMapping("/site")
    public TicketDto buyOnSite(@RequestBody TicketDto ticketDto) throws NotFoundException {
        return ticketMapper.ticketToTicketDto(ticketService.buyOnSite(ticketMapper.ticketDtoToTicket(ticketDto)));
    }

    //   @PreAuthorize("@securityServiceImpl.hasAccessToUser(#ticketDto.customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @PutMapping
    public TicketDto updateTicket(@RequestBody TicketDto ticketDto) throws NotFoundException {
        return ticketMapper.ticketToTicketDto(ticketService.update(ticketMapper.ticketDtoToTicket(ticketDto)));
    }

    //  @PreAuthorize("@securityServiceImpl.hasAccessToTicket(#id) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/{id}")
    public TicketDto getTicketById(@PathVariable Long id) {
        return ticketMapper.ticketToTicketDto(ticketService.getById(id));
    }

    //   @PreAuthorize("@securityServiceImpl.hasAccessToUser(#customerId) || hasAnyRole('SELLER', 'ADMIN')")
    @GetMapping("/page")
    public Page<TicketDto> getTicketsPageByCustomerId(@RequestParam Long customerId,
                                                      @RequestParam Integer page, @RequestParam Integer size) {
        return ticketMapper.pageTicketToPageTicketDto(ticketService.getPageByCustomerId(customerId, PageRequest.of(page, size)));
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
