package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TicketDto extends BaseEntityDto{
    private Integer rowNo;

    private Integer columnNo;

    private Long priceId;

    private Long customerId;

    private Long employeeId;

    private Long repertoireId;
}
