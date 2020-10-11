package pl.gut.mateusz.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.exception.NotAgreedCustomerException;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidAgeUserException;
import pl.gut.mateusz.exception.NotValidCustomerException;

import java.util.Set;

public interface CustomerService {

    @CachePut(cacheNames = "customer", key = "#result.id")
    Customer save(Customer customer) throws NotValidAgeUserException, NotValidCustomerException, NotAgreedCustomerException;

    @CachePut(cacheNames = "customer", key = "#result.id")
    Customer update(Long customerId, Customer customer) throws NotValidCustomerException, NotFoundCustomerException, NotValidAgeUserException, NotAgreedCustomerException;

    @CachePut(cacheNames = "customer", key = "#result.id")
    Customer updateOnSite(Long customerId, Customer customer) throws NotValidCustomerException, NotFoundCustomerException, NotAgreedCustomerException;

    @Cacheable(cacheNames = "customer", key = "#id")
    Customer getById(Long id) throws NotFoundCustomerException;

    @Cacheable(cacheNames = "customer", key = "#id")
    Customer getCurrent() throws NotFoundCustomerException;

    Set<Customer> getAllCustomers();

    @CacheEvict(cacheNames = "customer", key = "#id")
    void deleteById(Long id) throws NotFoundCustomerException;

    void activate(String activationCode) throws NotFoundCustomerException;

    void changeCustomerPassword(String password) throws NotFoundCustomerException;

    void block(Long id) throws NotFoundCustomerException;
}
