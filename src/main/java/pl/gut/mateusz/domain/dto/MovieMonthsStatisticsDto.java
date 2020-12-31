package pl.gut.mateusz.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Month;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieMonthsStatisticsDto {
    private Month month;
    private Long amount;
}
