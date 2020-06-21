package pl.gut.mateusz.domain.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.Positive;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class TicketDto extends BaseEntityDto {
    @Positive(message = "row number must be positive")
    private Integer rowNo;

    @Positive(message = "column number must be positive")
    private Integer columnNo;

    @Positive(message = "price id must be positive")
    private Long priceId;

    @Positive(message = "customer id must be positive")
    private Long customerId;

    private Long employeeId;

    @Positive(message = "repertoire id must be positive")
    private Long repertoireId;
}
