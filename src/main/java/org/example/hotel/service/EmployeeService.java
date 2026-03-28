package org.example.hotel.service;

import org.example.hotel.model.dao.EmployeeDAO;
import org.example.hotel.model.entity.Employee;
import java.util.List;

public interface EmployeeService {
    void addEmployee(Employee e);
    void updateEmployee(Employee e);
    void deactivateEmployee(Employee e);
    void deleteEmployee(Employee e);
    List<Employee> getAllEmployees();
    List<Employee> getActiveEmployees();
    Employee findById(int id);
    EmployeeDAO getDao();

    List<Employee> searchByName(String name);
    List<Employee> searchById(int id);
    List<Employee> searchByPhone(String phone);
    List<Employee> searchByPosition(String position);
    boolean hasActiveBookings(int employeeId); // thêm mới
}