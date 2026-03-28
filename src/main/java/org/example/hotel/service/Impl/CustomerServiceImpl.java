package org.example.hotel.service.Impl;

import org.example.hotel.model.dao.CustomerDAO;
import org.example.hotel.model.entity.Customer;
import org.example.hotel.service.CustomerService;
import java.util.List;

public class CustomerServiceImpl implements CustomerService {
    private final CustomerDAO dao = new CustomerDAO();

    @Override public void addCustomer(Customer c) {
        if (c.getFullName() == null || c.getFullName().isBlank())
            throw new IllegalArgumentException("Họ tên không được để trống!");
        if (dao.findByPhone(c.getPhone()) != null)
            throw new IllegalArgumentException("Số điện thoại đã tồn tại!");
        if (dao.findByIdentity(c.getIdentityNumber()) != null)
            throw new IllegalArgumentException("CCCD/Passport đã tồn tại!");
        dao.save(c);
    }
    @Override public void updateCustomer(Customer c)              { dao.update(c); }
    @Override public void deleteCustomer(Customer c)              { dao.delete(c); }
    @Override public List<Customer> getAllCustomers()              { return dao.findAll(); }
    @Override public List<Customer> getActiveCustomers()          { return dao.findAllActive(); }       // mới
    @Override public boolean hasActiveBookings(int customerId)    { return dao.hasActiveBookings(customerId); } // mới
    @Override public Customer findById(int id)                    { return dao.findById(id); }

    @Override public List<Customer> searchByName(String name)     { return dao.searchByName(name); }
    @Override public List<Customer> searchById(int id)            { return dao.searchById(id); }
    @Override public List<Customer> searchByPhone(String phone)   { return dao.searchByPhone(phone); }
    @Override public List<Customer> searchByEmail(String email)   { return dao.searchByEmail(email); }
    @Override public List<Customer> searchByIdentity(String id)   { return dao.searchByIdentity(id); }
}