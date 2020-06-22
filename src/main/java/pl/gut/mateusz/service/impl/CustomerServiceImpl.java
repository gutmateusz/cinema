package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidCustomerException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.RoleRepository;
import pl.gut.mateusz.service.CustomerService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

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
                    Customer customerDbReturn = null;
                    try {
                        customerDbReturn = getExistingCustomer(customerDB);
                    } catch (NotValidCustomerException e) {
                        log.error("Customer already exists in database", e);
                    }
                    return customerDbReturn;
                })
                .orElseGet(() -> setCustomerRole(customer));
        customerToReturn.setPassword(passwordEncoder.encode(customer.getPassword()));
        setActivationCode(customerToReturn);

        return customerRepository.save(customerToReturn);
    }

    @Override
    public Customer update(Customer customer) throws NotFoundCustomerException, NotValidCustomerException {
        Customer currentCustomer = getCurrent();
        ageCounter(customer);
        buildCustomer(customer);

        return customerRepository.save(currentCustomer);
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
    public Set<Customer> getAllCustomers() {
        return customerRepository.findByAndDeleted(false);
    }

    @Override
    public void deleteById(Long id) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(id, false);

        optionalCustomer
                .map(customer -> {
                    customer.setDeleted(true);
                    return customerRepository.save(customer);
                }).orElseThrow(() -> new NotFoundCustomerException("Customer does not exist"));
    }

    @Override
    public void activate(String activationCode) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByActivationCode(activationCode);

        optionalCustomer
                .map(customer -> {
                    customer.setBlocked(false);
                    return customerRepository.save(customer);
                }).orElseThrow(() -> new NotFoundCustomerException("Customer does not exist"));
    }

    @Override
    public void changePassword(String password) throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        optionalCustomer
                .map(customer -> {
                    customer.setPassword(passwordEncoder.encode(password));
                  return   customerRepository.save(customer);
                })
                .orElseThrow(() -> new NotFoundCustomerException("Customer does not exist"));
    }

    @Override
    public void block(Long id) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(id, false);

         optionalCustomer
                .map(customer -> {
                    customer.setBlocked(true);
                    return customerRepository.save(customer);
                }).orElseThrow(() -> new NotFoundCustomerException("Can not block customer"));
    }

    private void ageCounter(Customer customer) throws NotValidCustomerException {
        long age = ChronoUnit.YEARS.between(customer.getBirthDate(), LocalDate.now());

        if (age < 13) {
            throw new NotValidCustomerException("Given user is too young to take part in any actions");
        }
    }

    private Customer getExistingCustomer(Customer customer) throws NotValidCustomerException {
        if (customer.isDeleted()) {
            customer.setDeleted(false);
        } else {
            throw new NotValidCustomerException("Given customer already exists in database");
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

    private void buildCustomer(Customer customer) {
        Customer customerToReturn = new Customer();

        customerToReturn.setName(customer.getName());
        customerToReturn.setSurname(customer.getSurname());
        customerToReturn.setPassword(customer.getPassword());
        customerToReturn.setEmail(customer.getEmail());
        customerToReturn.setBirthDate(customer.getBirthDate());
        customerToReturn.setActivationCode(customer.getActivationCode());
    }
}
