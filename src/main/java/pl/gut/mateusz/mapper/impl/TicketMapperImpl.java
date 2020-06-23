package pl.gut.mateusz.mapper.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.dto.TicketDto;
import pl.gut.mateusz.mapper.PriceMapper;
import pl.gut.mateusz.mapper.TicketMapper;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TicketMapperImpl implements TicketMapper {

    private final PriceMapper priceMapper;

    @Override
    public TicketDto ticketToTicketDto(Ticket ticket) {
        return ticket == null ? null : TicketDto.builder()
                .id(ticket.getId())
                .rowNo(ticket.getRowNo())
                .columnNo(ticket.getColumnNo())
                .price(ticket.getPrice() == null ? null : priceMapper.priceToPriceDto(ticket.getPrice()) )
                .customerId(ticket.getCustomer() == null ? null : ticket.getCustomer().getId())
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
               .price(ticketDto.getPrice() == null ? null : priceMapper.priceDtoToPrice(ticketDto.getPrice()))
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
