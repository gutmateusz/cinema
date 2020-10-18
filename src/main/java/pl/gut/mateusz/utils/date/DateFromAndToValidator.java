package pl.gut.mateusz.utils.date;

import pl.gut.mateusz.exception.NotFoundStatisticsException;

import java.time.LocalDate;

public class DateFromAndToValidator {

    public static void validDate(LocalDate dateFrom, LocalDate dateTo) throws NotFoundStatisticsException {
        if (dateTo.isBefore(dateFrom)) {
            throw new NotFoundStatisticsException("Date from is after date to");
        }
    }
}
