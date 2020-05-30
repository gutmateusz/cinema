package pl.gut.mateusz.service;

import pl.gut.mateusz.domain.dao.Customer;

import java.util.List;

public interface CustomerService {

    Customer save(Customer customer);

    Customer update(Customer customer);

    Customer getById(Long id);

    Customer getCurrent();

    List<Customer> getAllCustomers();

    void deleteById(Long id);

    void activate(String activationCode);

    void changePassword(String password);

    Customer block(Long id);
}
