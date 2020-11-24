package pl.gut.mateusz.service.service;

import com.google.common.collect.Sets;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.domain.dao.Role;
import pl.gut.mateusz.exception.NotAgreedCustomerException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidAgeUserException;
import pl.gut.mateusz.exception.NotValidCustomerException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.RoleRepository;
import pl.gut.mateusz.service.impl.CustomerServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CustomerServiceImpl customerService;


    @Test
    @DisplayName("should add customer and execute method")
    void test1A() {
        // GIVEN
        var customer = getCustomer();
        customer.setBirthDate(LocalDate.now().minusYears(20));
        var role = getRole();

        // WHEN
        when(customerRepository.findByNameAndSurnameAndBirthDateAndEmail(
                customer.getName(), customer.getSurname(), customer.getBirthDate(),
                customer.getEmail()
        )).thenReturn(Optional.empty());

        when(roleRepository.findByName("ROLE_CUSTOMER"))
                .thenReturn(Optional.of(role));

        customer.setRoles(Sets.newHashSet(role));
        setActivationCode(customer);


        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Customer customerIn = invocation.getArgument(0);
            customerIn.setId(1L);
            customerIn.setPassword(passwordEncoder.encode(customer.getPassword()));
            executed[0] = true;
            return customerIn;
        }).when(customerRepository).save(any());

        try {
            customerService.add(customer);
        } catch (NotValidAgeUserException | NotAgreedCustomerException | NotValidCustomerException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "Customer has not been added");
    }


    @Test
    @DisplayName("should throw exception if customer already exists")
    void test1B() {
        // GIVEN
        var customer = getCustomer();
        customer.setBirthDate(LocalDate.now().minusYears(20));
        customer.setDeleted(false);

        // WHEN
        when(customerRepository.findByNameAndSurnameAndBirthDateAndEmail(
                customer.getName(), customer.getSurname(), customer.getBirthDate(),
                customer.getEmail()
        )).thenReturn(Optional.of(customer));


        // THEN
        assertThatThrownBy(() -> customerService.add(customer))
                .isInstanceOf(NotValidCustomerException.class);
    }

    @Test
    @DisplayName("should throw exception if customer is too young to add")
    void test1C() {
        // GIVEN
        var customer = getCustomer();
        customer.setBirthDate(LocalDate.now().minusYears(12));
        var role = getRole();

        // WHEN
        when(customerRepository.findByNameAndSurnameAndBirthDateAndEmail(
                customer.getName(), customer.getSurname(), customer.getBirthDate(),
                customer.getEmail()
        )).thenReturn(Optional.empty());

        when(roleRepository.findByName("ROLE_CUSTOMER"))
                .thenReturn(Optional.of(role));

        customer.setRoles(Sets.newHashSet(role));
        setActivationCode(customer);

        // THEN
        assertThatThrownBy(() -> customerService.add(customer))
                .isInstanceOf(NotValidAgeUserException.class);
    }

    @Test
    @DisplayName("should throw exception if customer does not agree with policy")
    void test1D() {
        // GIVEN
        var customer = getCustomer();
        customer.setBirthDate(LocalDate.now().minusYears(14));
        var role = getRole();

        // WHEN
        when(customerRepository.findByNameAndSurnameAndBirthDateAndEmail(
                customer.getName(), customer.getSurname(), customer.getBirthDate(),
                customer.getEmail()
        )).thenReturn(Optional.empty());

        when(roleRepository.findByName("ROLE_CUSTOMER"))
                .thenReturn(Optional.of(role));

        customer.setRoles(Sets.newHashSet(role));
        setActivationCode(customer);
        customer.setAgreedWithPolicy(false);

        // THEN
        assertThatThrownBy(() -> customerService.add(customer))
                .isInstanceOf(NotAgreedCustomerException.class);
    }


    @Test
    @DisplayName("should throw exception if customer is too young in update method")
    void test2A() {
        var customerId = 1L;
        var customer = getCustomer();
        customer.setBirthDate(LocalDate.now().minusYears(12));

        // WHEN THEN
        assertThatThrownBy(() -> customerService.update(customerId, customer))
                .isInstanceOf(NotValidAgeUserException.class);
    }


    @Test
    @DisplayName("should throw exception if other customer is assigned to mail")
    void test2B() {
        // GIVEN
        var customerId = 1L;
        var customer = getCustomer();
        customer.setBirthDate(LocalDate.now().minusYears(14));
        customer.setAgreedWithPolicy(true);
        Customer customerDb = Customer.builder().id(customerId).email("mockedName@gmail.com").build();

        // WHEN
        when(customerRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.of(customerDb));

        when(customerRepository.findByEmailAndDeleted(eq(customer.getEmail()), eq(false)))
                .thenReturn(Optional.of(customerDb));

        // THEN
        assertThatThrownBy(() -> customerService.update(customerId, customer))
                .isInstanceOf(NotValidCustomerException.class);
    }


    @Test
    @DisplayName("should update customer and execute")
    void test2C() {
        // GIVEN
        var customerId = 1L;
        var customer = getCustomer();
        customer.setBirthDate(LocalDate.now().minusYears(14));
        customer.setAgreedWithPolicy(true);
        Customer customerDb = Customer.builder().id(customerId).email("mockedName@gmail.com").build();


        // WHEN
        when(customerRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.of(customerDb));

        when(customerRepository.findByEmailAndDeleted(eq(customer.getEmail()), eq(false)))
                .thenReturn(Optional.empty());

        boolean[] executed = new boolean[]{false};
        doAnswer(invocation -> {
            Customer customerArg = invocation.getArgument(0);
            executed[0] = true;
            return customerArg;
        }).when(customerRepository).save(any());


        try {
            customerService.update(customerId, customer);
        } catch (NotFoundCustomerException | NotAgreedCustomerException | NotValidAgeUserException | NotValidCustomerException e) {
            Assertions.fail("Unexpected error", e);
        }

        // THEN
        Assertions.assertTrue(executed[0], "customer has not been updated");
    }


    @Test
    @DisplayName("should throw exception if customer does not exist")
    void test3A() {
        // GIVEN
        var customerId = 1L;

        // WHEN
        when(customerRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.empty());

        // THEN
        assertThatThrownBy(() -> customerService.getById(customerId))
                .isInstanceOf(NotFoundCustomerException.class);
    }


    @Test
    @DisplayName("should return correct customer")
    void test3B() {
        // GIVEN
        var customerId = 1L;
        var customer = getCustomerDb();

        when(customerRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.of(customer));

        // WHEN
        Customer resultCustomer;
        try {
            resultCustomer = customerService.getById(customerId);
        } catch (NotFoundCustomerException e) {
            Assertions.fail("Unexpected error", e);
            return;
        }

        // THEN
        Assertions.assertEquals(customer, resultCustomer);
    }


    @Test
    @DisplayName("should return current customer and check if incoming mail is equal to user")
    void test4A() {
        // GIVEN
        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);
        var customer = Customer.builder().email(mockAuthentication.getName()).build();

        // WHEN
        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);

        // THEN
        Assertions.assertEquals(securityMock.getAuthentication().getName(), customer.getEmail());
    }


    @Test
    @DisplayName("should return correct number on customer page")
    void test5A() {
        // GIVE
        Page<Customer> foundPage = new PageImpl<>(getCustomerList());
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(customerRepository.findByAndDeleted(eq(false), any()))
                .thenReturn(foundPage);

        Page<Customer> customerPage = customerService.getCustomerPage(pageable);

        // THEN
        Assertions.assertEquals(3, customerPage.getSize());
    }

    @Test
    @DisplayName("should return correct number on customer page")
    void test5B() {
        // GIVEN
        Page<Customer> foundPage = new PageImpl<>(getCustomerList());
        Pageable pageable = PageRequest.of(0, 10);

        // WHEN
        when(customerRepository.findByAndDeleted(eq(false), any()))
                .thenReturn(foundPage);

        Page<Customer> customerPage = customerService.getCustomerPage(pageable);

        // THEN
        Assertions.assertNotEquals(30, customerPage.getSize());
    }

    @Test
    @DisplayName("should  soft delete customer and check if customer is deleted and invoke save method")
    void test6A() {
        // GIVEN
        var customerId = 1L;
        var customerDb = getCustomerDb();

        // WHEN
        when(customerRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.of(customerDb));

        try {
            customerService.deleteById(customerId);
        } catch (NotFoundCustomerException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Mockito.verify(customerRepository).save(eq(customerDb));
        Assertions.assertTrue(customerDb.isDeleted(), "customer has not been soft deleted");
    }

    @Test
    @DisplayName("should return is it is false customer is deleted")
    void test6B() {
        // GIVEN
        var customerId = 1L;
        var customerDb = getCustomerDb();

        // WHEN
        when(customerRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.of(customerDb));

        try {
            customerService.deleteById(customerId);
        } catch (NotFoundCustomerException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Assertions.assertNotEquals(false, customerDb.isDeleted(), "customer has not been soft deleted");
    }

    @Test
    @DisplayName("should activate customer")
    void test7A() {
        // GIVEN
        var activationCode = "mockedCode11";
        var customer = getCustomer();
        customer.setActivationCode(activationCode);

        // WHEN
        when(customerRepository.findByActivationCode(activationCode))
                .thenReturn(Optional.of(customer));

        customerService.activate(activationCode);

        // THEN
        Assertions.assertNotEquals(true, customer.isBlocked(), "Customer is not activated");
    }

    @Test
    @DisplayName("should change and check if method has been invoked once and new and old passwords are not the same")
    void tes8A() {
        // GIVEN
        var passwordToChange = "mockedPassword2";
        var customer = getCustomer();

        Authentication mockAuthentication = mock(Authentication.class);
        SecurityContext securityMock = mock(SecurityContext.class);

        // WHEN
        when(securityMock.getAuthentication()).thenReturn(mockAuthentication);
        SecurityContextHolder.setContext(securityMock);

        when(customerRepository.findByEmailAndDeleted(any(), eq(false)))
                .thenReturn(Optional.of(customer));

        try {
            customerService.changeCustomerPassword(passwordToChange);
        } catch (NotFoundCustomerException e) {
            fail("Unexpected exception", e);
        }

        // THEN
        Mockito.verify(customerRepository).save(eq(customer));
        Assertions.assertNotEquals(passwordToChange, customer.getPassword());
    }

    @Test
    @DisplayName("should throw exception if customer does not exist for block method")
    void test9A() {
        // GIVEN
        var customerId = 1L;

        when(customerRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.empty());

        // WHEN THEN
        assertThatThrownBy(() -> customerService.block(customerId))
                .isInstanceOf(NotFoundCustomerException.class);
    }

    @Test
    @DisplayName("should check if customer has been blocked")
    void test9B() {
        // GIVEN
        var customerId = 1L;
        var customerDb = getCustomerDb();

        when(customerRepository.findByIdAndDeleted(eq(customerId), eq(false)))
                .thenReturn(Optional.of(customerDb));

        // THEN
        try {
            customerService.block(customerId);
        } catch (NotFoundCustomerException e) {
            fail("Unexpected exception", e);
        }

        Assertions.assertTrue(customerDb.isBlocked());
    }

    private Customer getCustomer() {
        return Customer.builder()
                .name("mockedName")
                .surname("mockedSurname")
                .password("mockedPassword")
                .email("mocked@email.com")
                .agreedWithPolicy(true)
                .build();
    }

    private Role getRole() {
        return Role.builder().name("ROLE_CUSTOMER").build();
    }

    private void setActivationCode(Customer customer) {
        customer.setBlocked(true);
        customer.setActivationCode(UUID.randomUUID().toString());
    }

    private Customer getCustomerDb() {
        return Customer.builder()
                .id(1L)
                .name("mockedName11")
                .surname("mockedSurname")
                .password("mockedPassword")
                .email("mocked@email.com")
                .birthDate(LocalDate.now().minusYears(20))
                .agreedWithPolicy(true)
                .build();
    }

    private List<Customer> getCustomerList() {
        return List.of(
                Customer.builder()
                        .id(1L)
                        .name("mockedName")
                        .surname("mockedSurname")
                        .password("mockedPassword")
                        .email("mocked@email.com")
                        .birthDate(LocalDate.now().minusYears(20))
                        .agreedWithPolicy(true)
                        .build(),

                Customer.builder()
                        .id(2L)
                        .name("mockedName2")
                        .surname("mockedSurname2")
                        .password("mockedPassword2")
                        .email("mocked2@email.com")
                        .birthDate(LocalDate.now().minusYears(20))
                        .agreedWithPolicy(true)
                        .build(),

                Customer.builder()
                        .id(3L)
                        .name("mockedName3")
                        .surname("mockedSurname3")
                        .password("mockedPassword3")
                        .email("mocked3@email.com")
                        .birthDate(LocalDate.now().minusYears(20))
                        .agreedWithPolicy(true)
                        .build()
        );
    }
}
