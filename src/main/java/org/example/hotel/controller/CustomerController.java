package org.example.hotel.controller;

import org.example.hotel.model.entity.Customer;
import org.example.hotel.service.CustomerService;
import org.example.hotel.service.Impl.CustomerServiceImpl;

import java.util.List;

public class CustomerController {
    private final CustomerService service;

    public CustomerController()                         { this.service = new CustomerServiceImpl(); }
    public CustomerController(CustomerService svc)  { this.service = svc; }

    public List<Customer> getAllCustomers()              { return service.getAllCustomers(); }
    public List<Customer> getActiveCustomers()          { return service.getActiveCustomers(); }
    public Customer findById(int id)                    { return service.findById(id); }
    public void addCustomer(Customer c)                 { service.addCustomer(c); }
    public void updateCustomer(Customer c)              { service.updateCustomer(c); }

    /** Xóa mềm — đánh dấu isActive = false */
    public void softDeleteCustomer(Customer c) {
        c.setIsActive(false);
        service.updateCustomer(c);
    }

    /** Khôi phục sau xóa mềm */
    public void restoreCustomer(Customer c) {
        c.setIsActive(true);
        service.updateCustomer(c);
    }

    /** Xóa hoàn toàn khỏi DB */
    public void hardDeleteCustomer(Customer c)          { service.deleteCustomer(c); }

    /** Kiểm tra khách còn booking đang mở không */
    public boolean hasActiveBookings(int customerId)    { return service.hasActiveBookings(customerId); }

    // Search
    public List<Customer> searchById(int id)            { return service.searchById(id); }
    public List<Customer> searchByName(String kw)       { return service.searchByName(kw); }
    public List<Customer> searchByPhone(String kw)      { return service.searchByPhone(kw); }
    public List<Customer> searchByEmail(String kw)      { return service.searchByEmail(kw); }
    public List<Customer> searchByIdentity(String kw)   { return service.searchByIdentity(kw); }
}