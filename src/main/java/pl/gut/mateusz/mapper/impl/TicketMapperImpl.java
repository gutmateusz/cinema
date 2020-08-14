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
        if (ticket == null) {
            return null;
        } else {
            return TicketDto.builder()
                    .id(ticket.getId())
                    .rowNo(ticket.getRowNo())
                    .columnNo(ticket.getColumnNo())
                    .price(priceMapper.priceToPriceDto(ticket.getPrice()))
                    .customerId(getCustomerId(ticket.getCustomer().getId()))
                    .employeeId(getEmployeeId(ticket.getEmployee().getId()))
                    .repertoireId(getRepertoireId(ticket.getRepertoire().getId()))
                    .build();
        }
    }

    @Override
    public Ticket ticketDtoToTicket(TicketDto ticketDto) {
        if (ticketDto == null) {
            return null;
        } else {
            return Ticket.builder()
                    .id(ticketDto.getId())
                    .rowNo(ticketDto.getRowNo())
                    .columnNo(ticketDto.getColumnNo())
                    .price(priceMapper.priceDtoToPrice(ticketDto.getPrice()))
                    .customer(getCustomer(ticketDto.getCustomerId()))
                    .employee(getEmployee(ticketDto.getEmployeeId()))
                    .repertoire(getRepertoire(ticketDto.getRepertoireId()))
                    .build();
        }
    }

    @Override
    public Set<TicketDto> listTicketToListTicketDto(Set<Ticket> tickets) {
        if (tickets == null) {
            return null;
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

    private Long getCustomerId(Long id) {
        if (id == null) {
            return null;
        } else {
            return id;
        }
    }

    private Customer getCustomer(Long id) {
        if (id == null) {
            return null;
        } else {
            return Customer.builder().id(id).build();
        }
    }

    private Long getEmployeeId(Long id) {
        if (id == null) {
            return null;
        } else {
            return id;
        }
    }

    private Employee getEmployee(Long id) {
        if (id == null) {
            return null;
        } else {
            return Employee.builder().id(id).build();
        }
    }

    private Long getRepertoireId(Long id) {
        if (id == null) {
            return null;
        } else {
            return id;
        }
    }

    private Repertoire getRepertoire(Long id) {
        if (id == null) {
            return null;
        } else {
            return Repertoire.builder().id(id).build();
        }
    }
}
