package pl.gut.mateusz.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.exception.NotAgreedCustomerException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidAgeUserException;
import pl.gut.mateusz.exception.NotValidCustomerException;

import java.util.Set;

public interface CustomerService {

    @CachePut(cacheNames = "customer", key = "#result.id")
    Customer add(Customer customer) throws NotValidAgeUserException, NotValidCustomerException, NotAgreedCustomerException;

    @CachePut(cacheNames = "customer", key = "#customerId")
    Customer update(Long customerId, Customer customer) throws NotValidCustomerException, NotFoundCustomerException, NotValidAgeUserException, NotAgreedCustomerException;

    @Cacheable(cacheNames = "customer", key = "#customerId")
    Customer getById(Long customerId) throws NotFoundCustomerException;

    Set<Customer> getByEmail(String email);

    Customer getCurrent() throws NotFoundCustomerException;

    Page<Customer> getCustomerPage(Pageable pageable);

    @CacheEvict(cacheNames = "customer", key = "#customerId")
    void deleteById(Long customerId) throws NotFoundCustomerException;

    void activate(String activationCode);

    void changeCustomerPassword(String password) throws NotFoundCustomerException;

    void block(Long customerId) throws NotFoundCustomerException;

    void unBlock(Long customerId) throws NotFoundCustomerException;
}
