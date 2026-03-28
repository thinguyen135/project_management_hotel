package org.example.hotel.service.Impl;

import org.example.hotel.model.dao.EmployeeDAO;
import org.example.hotel.model.entity.Employee;
import org.example.hotel.service.EmployeeService;
import java.util.List;

public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeDAO dao = new EmployeeDAO();

    @Override public void addEmployee(Employee e) {
        if (e.getFullName() == null || e.getFullName().isBlank())
            throw new IllegalArgumentException("Họ tên không được để trống!");
        if (dao.findByPhone(e.getPhone()) != null)
            throw new IllegalArgumentException("Số điện thoại đã tồn tại!");
        dao.save(e);
    }
    @Override public boolean hasActiveBookings(int employeeId) { return dao.hasActiveBookings(employeeId); }
    @Override public void updateEmployee(Employee e)    { dao.update(e); }
    @Override public void deactivateEmployee(Employee e){ e.setIsActive(false); dao.update(e); }
    @Override public void deleteEmployee(Employee e)    { dao.delete(e); }
    @Override public List<Employee> getAllEmployees()    { return dao.findAll(); }
    @Override public List<Employee> getActiveEmployees(){ return dao.findAllActive(); }
    @Override public Employee findById(int id)           { return dao.findById(id); }
    @Override public EmployeeDAO getDao()                { return dao; }

    @Override public List<Employee> searchByName(String name)      { return dao.searchByName(name); }
    @Override public List<Employee> searchById(int id)             { return dao.searchById(id); }
    @Override public List<Employee> searchByPhone(String phone)    { return dao.searchByPhone(phone); }
    @Override public List<Employee> searchByPosition(String pos)   { return dao.findByPosition(pos); }
}