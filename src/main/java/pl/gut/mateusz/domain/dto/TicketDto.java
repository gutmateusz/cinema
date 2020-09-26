package pl.gut.mateusz.domain.dto;

import lombok.*;
import pl.gut.mateusz.domain.enums.TicketStatus;

import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketDto  {
    private Long id;

    @Positive(message = "row number must be positive")
    private Integer rowNo;

    @Positive(message = "column number must be positive")
    private Integer columnNo;

    private PriceDto price;

    @Positive(message = "customer id must be positive")
    private Long customerId;

    private Long employeeId;

    @Positive(message = "repertoire id must be positive")
    private Long repertoireId;

    private TicketStatus ticketStatus;
}
