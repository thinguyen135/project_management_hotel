package org.example.hotel.service;

import org.example.hotel.model.entity.Customer;
import java.util.List;

public interface CustomerService {
    void addCustomer(Customer customer);
    void updateCustomer(Customer customer);
    void deleteCustomer(Customer customer);
    List<Customer> getAllCustomers();
    List<Customer> getActiveCustomers();       // thêm mới
    boolean hasActiveBookings(int customerId); // thêm mới
    Customer findById(int id);

    List<Customer> searchByName(String name);
    List<Customer> searchById(int id);
    List<Customer> searchByPhone(String phone);
    List<Customer> searchByEmail(String email);
    List<Customer> searchByIdentity(String identity);
}