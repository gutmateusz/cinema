package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidCustomerException;

import java.util.Set;

public interface CustomerService {

    Customer save(Customer customer) throws NotValidCustomerException;

    Customer update(Customer customer) throws NotFoundCustomerException, NotValidCustomerException;

    Customer getById(Long id) throws NotFoundCustomerException;

    Customer getCurrent() throws NotFoundCustomerException;

    Set<Customer> getAllCustomers();

    void deleteById(Long id) throws NotFoundCustomerException;

    void activate(String activationCode) throws NotFoundCustomerException;

    void changePassword(String password) throws NotFoundCustomerException;

    void block(Long id) throws NotFoundCustomerException;
}
