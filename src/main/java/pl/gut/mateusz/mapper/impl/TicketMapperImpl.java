package pl.gut.mateusz.mapper.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.dto.TicketDto;
import pl.gut.mateusz.mapper.TicketMapper;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class TicketMapperImpl implements TicketMapper {

    @Override
    public TicketDto ticketToTicketDto(Ticket ticket) {
        return ticket == null ? null : TicketDto.builder()
                .id(ticket.getId())
                .rowNo(ticket.getRowNo())
                .columnNo(ticket.getColumnNo())
                .priceId(ticket.getPrice().getId())
                .customerId(ticket.getCustomer().getId() == null ? null : ticket.getEmployee().getId())
                .employeeId(ticket.getEmployee() == null ? null : ticket.getEmployee().getId())
                .repertoireId(ticket.getRepertoire().getId())
                .build();
    }

    @Override
    public Ticket ticketDtoToTicket(TicketDto ticketDto) {
        return ticketDto == null ? null : Ticket.builder()
                .id(ticketDto.getId())
                .rowNo(ticketDto.getRowNo())
                .columnNo(ticketDto.getColumnNo())
                .price(Price.builder().id(ticketDto.getPriceId()).build())
                .customer(Customer.builder().id(ticketDto.getCustomerId()).build())
                .employee(ticketDto.getEmployeeId() == null ? null : Employee
                        .builder()
                        .id(ticketDto.getEmployeeId())
                        .build())
                .repertoire(ticketDto.getRepertoireId() == null ? null : Repertoire
                        .builder()
                        .id(ticketDto.getRepertoireId())
                        .build())
                .build();
    }

    @Override
    public Set<TicketDto> listTicketToListTicketDto(Set<Ticket> tickets) {
        return tickets == null ? null : tickets
                .stream()
                .map(this::ticketToTicketDto)
                .collect(Collectors.toSet());
    }

    @Override
    public Page<TicketDto> pageTicketToPageTicketDto(Page<Ticket> tickets) {
        return tickets == null ? null : tickets
                .map(this::ticketToTicketDto);
    }
}
