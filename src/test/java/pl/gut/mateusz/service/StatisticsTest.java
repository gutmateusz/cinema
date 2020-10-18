package pl.gut.mateusz.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.MovieRepository;
import pl.gut.mateusz.repository.TicketRepository;
import pl.gut.mateusz.service.impl.StatisticsServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StatisticsTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private StatisticsServiceImpl statisticsService;

    @Spy
    Page<Customer> customerPage;


    @Test
    @DisplayName("should throw exception if dateTo is before dateFrom")
    public void test1A() {
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();

        //  when() // jak obsluzyc wyjatek

    }

    @Test
    @DisplayName("when method returns the most often Customers")
    public void test1B() {
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");

    }

    @Test
    @DisplayName("should throw exception if dateTo is before dateFrom")
    public void test2A() {
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");


    }
    @Test
    @DisplayName("when method returns sorted Premier date")
    public void test2B() {
        var dateFrom = LocalDate.now().minusDays(10);
        var dateTo = LocalDate.now();
        var minPrice = new BigDecimal("1");


    }
}
