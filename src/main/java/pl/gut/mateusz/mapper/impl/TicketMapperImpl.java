package pl.gut.mateusz.mapper.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import pl.gut.mateusz.domain.dao.*;
import pl.gut.mateusz.domain.dto.TicketDto;
import pl.gut.mateusz.mapper.PriceMapper;
import pl.gut.mateusz.mapper.TicketMapper;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TicketMapperImpl implements TicketMapper {

    private final PriceMapper priceMapper;

    @Override
    public TicketDto ticketToTicketDto(Ticket ticket) {
        if (ticket == null) {
            return null;
        } else {
            return TicketDto.builder()
                    .id(ticket.getId())
                    .rowNo(ticket.getRowNo())
                    .columnNo(ticket.getColumnNo())
                    .price(priceMapper.priceToPriceDto(ticket.getPrice()))
                    .customerId(customer2CustomerId(ticket.getCustomer()))
                    .employeeId(employee2EmployeeId(ticket.getEmployee()))
                    .repertoireId(repertoire2RepertoireId(ticket.getRepertoire()))
                    .ticketStatus(ticket.getTicketStatus())
                    .build();
        }
    }

    @Override
    public Ticket ticketDtoToTicket(TicketDto ticketDto) {
        Ticket db = new Ticket();
        ticketDtoToTicket(db, ticketDto);
        return db;
    }

    @Override
    public Set<TicketDto> setTicketToSetTicketDto(Set<Ticket> tickets) {
        if (tickets == null) {
            return new HashSet<>();
        } else {
            return tickets
                    .stream()
                    .map(this::ticketToTicketDto)
                    .collect(Collectors.toSet());
        }
    }

    @Override
    public Page<TicketDto> pageTicketToPageTicketDto(Page<Ticket> tickets) {
        if (tickets == null) {
            return null;
        } else {
            return tickets.map(this::ticketToTicketDto);
        }
    }

    @Override
    public void ticketDtoToTicket(Ticket dbTicket, TicketDto ticketDto) {
        dbTicket.setId(ticketDto.getId());
        dbTicket.setRowNo(ticketDto.getRowNo());
        dbTicket.setColumnNo(ticketDto.getColumnNo());
        dbTicket.setPrice(priceMapper.priceDtoToPrice(ticketDto.getPrice()));
        dbTicket.setCustomer(customerId2Customer(ticketDto.getCustomerId()));
        dbTicket.setEmployee(employee2EmployeeId(ticketDto.getEmployeeId()));
        dbTicket.setRepertoire(repertoireId2Repertoire(ticketDto.getRepertoireId()));
        dbTicket.setTicketStatus(ticketDto.getTicketStatus());
    }

    private Long customer2CustomerId(Customer customer) {
        if (customer == null) {
            return null;
        } else {
            return customer.getId();
        }
    }

    private Customer customerId2Customer(Long id) {
        if (id == null) {
            return null;
        } else {
            return Customer.builder().id(id).build();
        }
    }

    private Long employee2EmployeeId(Employee employee) {
        if (employee == null) {
            return null;
        } else {
            return employee.getId();
        }
    }

    private Employee employee2EmployeeId(Long id) {
        if (id == null) {
            return null;
        } else {
            return Employee.builder().id(id).build();
        }
    }

    private Long repertoire2RepertoireId(Repertoire repertoire) {
        if (repertoire == null) {
            return null;
        } else {
            return repertoire.getId();
        }
    }

    private Repertoire repertoireId2Repertoire(Long id) {
        if (id == null) {
            return null;
        } else {
            return Repertoire.builder().id(id).build();
        }
    }
}
