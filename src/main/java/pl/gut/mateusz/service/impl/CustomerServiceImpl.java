package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidCustomerException;
import pl.gut.mateusz.exception.NotValidUserException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.RoleRepository;
import pl.gut.mateusz.service.CustomerService;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    public Customer save(Customer customer) throws NotValidCustomerException {
        Customer customerToReturn;

        ageCounter(customer);
        Optional<Customer> optionalCustomer = customerRepository.findByNameAndSurnameAndBirthDateAndEmail(customer.getName(),
                customer.getSurname(), customer.getBirthDate(), customer.getEmail());

        customerToReturn = optionalCustomer
                .map(customerDB -> {
                    Customer customerDbReturn = new Customer();
                    try {
                        customerDbReturn = getExistingCustomer(customerDB);
                    } catch (NotFoundCustomerException e) {
                        log.error("Customer does not exist in database", e);
                    }
                    return customerDbReturn;
                })
                .orElseGet(() -> setCustomerRole(customer));
        customerToReturn.setPassword(passwordEncoder.encode(customer.getPassword()));
        setActivationCode(customerToReturn);

        return customerRepository.save(customerToReturn);
    }

    private void ageCounter(Customer customer) throws NotValidCustomerException {
        long age = ChronoUnit.YEARS.between(customer.getBirthDate(), LocalDate.now());

        if (age < 13) {
            throw new NotValidCustomerException("Given user is too young to take part in any actions");
        }
    }

    private Customer getExistingCustomer(Customer customer) throws NotFoundCustomerException {
        if (customer.isDeleted()) {
            customer.setDeleted(false);
        } else {
            throw new NotFoundCustomerException("Given customer already exists in database");
        }
        return customer;
    }

    private Customer setCustomerRole(Customer customer) {
        roleRepository
                .findByName("ROLE_CUSTOMER")
                .ifPresent(role -> customer.setRoles(Collections.singleton(role)));

        return customer;
    }

    private void setActivationCode(Customer customer) {
        customer.setBlocked(true);
        customer.setActivationCode(UUID.randomUUID().toString());
    }

    @Override
    public Customer update(Customer customer) throws NotValidCustomerException, NotValidUserException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        ageCounter(customer);
        return optionalCustomer
                .map(customerDb -> {
                    customer.setPassword(customerDb.getPassword());
                    customer.setCreatedDate(customerDb.getCreatedDate());
                    customer.setCreatedBy(customerDb.getCreatedBy());
                    customer.setRoles(customerDb.getRoles());
                    customer.setActivationCode(customerDb.getActivationCode());
                    return customerRepository.save(customer);

                }).orElseThrow(() -> new NotValidCustomerException("Can not update given customer"));
    }

    @Override
    public Customer getById(Long id) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(id, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException("customer does not exist in database"));
    }

    @Override
    public Customer getCurrent() throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        return customerRepository
                .findByEmailAndDeleted(email, false)
                .orElseThrow(() -> new NotFoundCustomerException("Customer does not exist in database"));
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findByAndDeleted(false);
    }

    @Override
    public void deleteById(Long id) {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(id, false);

        optionalCustomer.ifPresent(customer -> {
            customer.setDeleted(true);
            customerRepository.save(customer);
        });
    }

    @Override
    public void activate(String activationCode) {
        Optional<Customer> optionalCustomer = customerRepository.findByActivationCode(activationCode);

        optionalCustomer.ifPresent(customer -> {
            customer.setBlocked(false);
            customerRepository.save(customer);
        });
    }

    @Override
    public void changePassword(String password) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        optionalCustomer.ifPresent(customer -> {
            customer.setPassword(passwordEncoder.encode(password));
            customerRepository.save(customer);
        });
    }

    @Override
    public Customer block(Long id) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(id, false);

        return optionalCustomer
                .map(customer -> {
                    customer.setBlocked(true);
                    return customerRepository.save(customer);
                }).orElseThrow(() -> new NotFoundCustomerException("Can not block customer"));
    }
}
