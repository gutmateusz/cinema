package pl.gut.mateusz.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.exception.NotAgreedCustomerException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidAgeUserException;
import pl.gut.mateusz.exception.NotValidCustomerException;
import pl.gut.mateusz.repository.CustomerRepository;
import pl.gut.mateusz.repository.RoleRepository;
import pl.gut.mateusz.service.CustomerService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    public static final String CUSTOMER_DOES_NOT_EXIST_IN_DATABASE = "Customer does not exist in database";
    public static final String CUSTOMER_ALREADY_EXISTS_IN_DATABASE = "Customer already exists in database";
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    public Customer save(Customer customer) throws NotValidAgeUserException, NotValidCustomerException, NotAgreedCustomerException {
        Customer customerToReturn = resolveOrGetCustomer(customer);
        customerToReturn.setPassword(passwordEncoder.encode(customer.getPassword()));
        setActivationCode(customerToReturn);
        customerToReturn.setAge(ageCounter(customer));
        customerToReturn.setAgreedWithPolicy(customer.isAgreedWithPolicy());
        isAgreedWithPolicy(customerToReturn);
        return customerRepository.save(customerToReturn);
    }

    @Override
    public Customer update(Customer customer) throws NotFoundCustomerException, NotValidCustomerException, NotValidAgeUserException, NotAgreedCustomerException {
        Customer currentCustomer = getCurrent();
        ageCounter(customer);

        if (!currentCustomer.getEmail().equals(customer.getEmail())) {
            checkEmailToUpdate(customer.getEmail());
        }

        buildCustomer(customer, currentCustomer.getId());
        currentCustomer.setAgreedWithPolicy(customer.isAgreedWithPolicy());
        isAgreedWithPolicy(currentCustomer);
        return customerRepository.save(currentCustomer);
    }

    @Override
    public Customer updateOnSite(Customer customer) throws NotValidCustomerException, NotFoundCustomerException, NotAgreedCustomerException {
        Customer customerToUpdate = getById(customer.getId());

        if (!customerToUpdate.getEmail().equals(customer.getEmail())) {
            checkEmailToUpdate(customer.getEmail());
        }

        buildCustomer(customer, customerToUpdate.getId());
        customerToUpdate.setAgreedWithPolicy(customer.isAgreedWithPolicy());
        isAgreedWithPolicy(customerToUpdate);
        return customerRepository.save(customerToUpdate);
    }

    @Override
    public Customer getById(Long id) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(id, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public Customer getCurrent() throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        return customerRepository
                .findByEmailAndDeleted(email, false)
                .orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public Set<Customer> getAllCustomers() {
        return customerRepository.findByAndDeleted(false);
    }

    @Override
    public void deleteById(Long id) throws NotFoundCustomerException {
        Customer customer = getById(id);
        customer.setDeleted(true);

        customerRepository.save(customer);
    }

    @Override
    public void activate(String activationCode) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByActivationCode(activationCode);

        optionalCustomer
                .map(customer -> {
                    customer.setBlocked(false);
                    return customerRepository.save(customer);
                }).orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }


    @Override
    public void changeCustomerPassword(String password) throws NotFoundCustomerException {
        Customer customer = getCustomerFromContext();

        customer.setPassword(passwordEncoder.encode(password));
        customerRepository.save(customer);
    }

    @Override
    public void block(Long id) throws NotFoundCustomerException {
        Customer customer = getById(id);
        customer.setBlocked(true);

        customerRepository.save(customer);
    }


    private Customer resolveOrGetCustomer(Customer customer) throws NotValidCustomerException {
        Customer customerToReturn;

        Optional<Customer> optionalCustomer = customerRepository.findByNameAndSurnameAndBirthDateAndEmail(customer.getName(),
                customer.getSurname(), customer.getBirthDate(), customer.getEmail());

        if (optionalCustomer.isPresent()) {
            customerToReturn = getExistingCustomer(optionalCustomer.get());
        } else {
            customerToReturn = setCustomerRole(customer);
        }


        return customerToReturn;
    }

    private Long ageCounter(Customer customer) throws NotValidAgeUserException {
        long age = ChronoUnit.YEARS.between(customer.getBirthDate(), LocalDate.now());

        if (age < 13) {
            throw new NotValidAgeUserException("Given user is too young to take part in any actions");
        }
        return age;
    }

    private void checkEmailToUpdate(String email) throws NotValidCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        if (optionalCustomer.isPresent()) {
            throw new NotValidCustomerException(CUSTOMER_ALREADY_EXISTS_IN_DATABASE);
        }
    }

    private Customer getExistingCustomer(Customer customer) throws NotValidCustomerException {
        if (customer.isDeleted()) {
            customer.setDeleted(false);
        } else if (!customer.isDeleted()) {
            throw new NotValidCustomerException(CUSTOMER_ALREADY_EXISTS_IN_DATABASE);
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

    private void buildCustomer(Customer customer, Long id) throws NotFoundCustomerException {
        Customer customerToReturn = getById(id);

        customerToReturn.setName(customer.getName());
        customerToReturn.setSurname(customer.getSurname());
        customerToReturn.setPassword(customer.getPassword());
        customerToReturn.setEmail(customer.getEmail());
        customerToReturn.setBirthDate(customer.getBirthDate());
        customerToReturn.setActivationCode(customer.getActivationCode());
    }

    private Customer getCustomerFromContext() throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }

    private void isAgreedWithPolicy(Customer customer) throws NotAgreedCustomerException {
        if (!customer.isAgreedWithPolicy()) {
            throw new NotAgreedCustomerException("Customer to add must agree with policy");
        }
    }
}
