package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.Customer;
import pl.gut.mateusz.exception.NotFoundCustomerException;
import pl.gut.mateusz.exception.NotValidCustomerException;
import pl.gut.mateusz.exception.NotValidUserException;

import java.util.List;

public interface CustomerService {

    Customer save(Customer customer) throws NotValidCustomerException;

    Customer update(Customer customer) throws NotValidCustomerException, NotValidUserException;

    Customer getById(Long id) throws NotFoundCustomerException;

    Customer getCurrent() throws NotFoundCustomerException;

    List<Customer> getAllCustomers();

    void deleteById(Long id);

    void activate(String activationCode);

    void changePassword(String password);

    Customer block(Long id) throws NotFoundCustomerException;
}
