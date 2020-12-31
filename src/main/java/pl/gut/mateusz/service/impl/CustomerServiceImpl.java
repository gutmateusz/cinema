package pl.gut.mateusz.service.impl;

import com.google.common.collect.Sets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

    @Transactional(rollbackFor = {
            NotValidAgeUserException.class, NotValidCustomerException.class, NotAgreedCustomerException.class})
    @Override
    public Customer add(Customer customer) throws NotValidAgeUserException, NotValidCustomerException, NotAgreedCustomerException {
        Customer customerToReturn = resolveOrGetCustomer(customer);
        customerToReturn.setPassword(passwordEncoder.encode(customer.getPassword()));
        setActivationCode(customerToReturn);
        customerToReturn.setAge(ageCounter(customer));
        customerToReturn.setAgreedWithPolicy(customer.isAgreedWithPolicy());
        isAgreedWithPolicy(customerToReturn);

        return customerRepository.save(customerToReturn);
    }

    @Override
    public Customer update(Long customerId, Customer customer) throws NotFoundCustomerException, NotValidCustomerException,
            NotValidAgeUserException, NotAgreedCustomerException {

        ageCounter(customer);
        isAgreedWithPolicy(customer);
        Customer customerFromDb = getById(customerId);

        if (!customerFromDb.getEmail().equals(customer.getEmail())) {
            checkEmailToUpdate(customer.getEmail());
        }

        buildCustomer(customer, customerFromDb);
        return customerRepository.save(customerFromDb);
    }

    @Override
    public Customer getById(Long customerId) throws NotFoundCustomerException {
        Optional<Customer> optionalCustomer = customerRepository.findByIdAndDeleted(customerId, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public Set<Customer> getByEmail(String email)  {
      return customerRepository.findByEmailAutoComplete(email, false);

    }

    @Override
    public Customer getCurrent() throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        return customerRepository
                .findByEmailAndDeleted(email, false)
                .orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }

    @Override
    public Page<Customer> getCustomerPage(Pageable pageable) {
        return customerRepository.findByAndDeleted(false, pageable);
    }

    @Override
    public void deleteById(Long customerId) throws NotFoundCustomerException {
        Customer customer = getById(customerId);
        customer.setDeleted(true);

        customerRepository.save(customer);
    }

    @Override
    public void activate(String activationCode) {
        Optional<Customer> optionalCustomer = customerRepository.findByActivationCode(activationCode);

        optionalCustomer.map(customer -> {
            customer.setBlocked(false);
            return customerRepository.save(customer);
        });
    }


    @Override
    public void changeCustomerPassword(String password) throws NotFoundCustomerException {
        Customer customer = getCustomerFromContext();

        customer.setPassword(passwordEncoder.encode(password));
        customerRepository.save(customer);
    }

    @Override
    public void block(Long customerId) throws NotFoundCustomerException {
        Customer customer = getById(customerId);
        customer.setBlocked(true);

        customerRepository.save(customer);
    }

    @Override
    public void unBlock(Long customerId) throws NotFoundCustomerException {
        Customer customer = getById(customerId);
        customer.setBlocked(false);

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

    private void buildCustomer(Customer customer, Customer customerDb) throws NotValidCustomerException {
        Customer customerNotExisting = checkIfExistsInDb(customer);

        customerDb.setName(customerNotExisting.getName());
        customerDb.setSurname(customerNotExisting.getSurname());
        customerDb.setEmail(customerNotExisting.getEmail());
        customerDb.setBirthDate(customerNotExisting.getBirthDate());
        customerDb.setEmail(customerNotExisting.getEmail());
    }

    private Customer checkIfExistsInDb(Customer customer) throws NotValidCustomerException {
        Customer customerToReturn;

        Optional<Customer> optionalCustomer = customerRepository.findByNameAndSurnameAndBirthDateAndEmail(customer.getName(),
                customer.getSurname(), customer.getBirthDate(), customer.getEmail());

        if (optionalCustomer.isEmpty()) {
            customerToReturn = customer;
        } else {
            throw new NotValidCustomerException(CUSTOMER_ALREADY_EXISTS_IN_DATABASE);
        }

        return customerToReturn;
    }

    private Long ageCounter(Customer customer) throws NotValidAgeUserException {
        long age = ChronoUnit.YEARS.between(customer.getBirthDate(), LocalDate.now());

        if (age < 13) {
            throw new NotValidAgeUserException("User is too young to take part in any actions");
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
                .ifPresent(role -> customer.setRoles(Sets.newHashSet(role)));

        return customer;
    }

    private void setActivationCode(Customer customer) {
        customer.setBlocked(true);
        customer.setActivationCode(UUID.randomUUID().toString());
    }

    private Customer getCustomerFromContext() throws NotFoundCustomerException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<Customer> optionalCustomer = customerRepository.findByEmailAndDeleted(email, false);

        return optionalCustomer
                .orElseThrow(() -> new NotFoundCustomerException(CUSTOMER_DOES_NOT_EXIST_IN_DATABASE));
    }

    private void isAgreedWithPolicy(Customer customer) throws NotAgreedCustomerException {
        if (!customer.isAgreedWithPolicy()) {
            throw new NotAgreedCustomerException("Customer must agree with policy");
        }
    }
}
