package org.example.hotel.controller;

import org.example.hotel.model.entity.Employee;
import org.example.hotel.service.Impl.EmployeeServiceImpl;
import java.util.List;

public class EmployeeController {
    private final EmployeeServiceImpl service;

    public EmployeeController()                         { this.service = new EmployeeServiceImpl(); }
    public EmployeeController(EmployeeServiceImpl svc)  { this.service = svc; }

    public List<Employee> getAll()                      { return service.getAllEmployees(); }
    public List<Employee> getActive()                   { return service.getActiveEmployees(); }
    public Employee findById(int id)                    { return service.findById(id); }
    public void addEmployee(Employee e)                 { service.addEmployee(e); }
    public void updateEmployee(Employee e)              { service.updateEmployee(e); }

    // ── Search ──────────────────────────────────────────────
    public List<Employee> searchById(int id)            { return service.searchById(id); }       // ✅ thêm
    public List<Employee> searchByName(String kw)       { return service.searchByName(kw); }     // ✅ thêm
    public List<Employee> searchByPhone(String kw)      { return service.searchByPhone(kw); }    // ✅ thêm
    public List<Employee> searchByPosition(String kw)   { return service.searchByPosition(kw); } // ✅ thêm

    // ── Delete ──────────────────────────────────────────────
    public void softDeleteEmployee(Employee e)          { service.deactivateEmployee(e); }
    public void restoreEmployee(Employee e) {
        e.setIsActive(true);
        service.updateEmployee(e);
    }
    public void hardDeleteEmployee(Employee e)          { service.deleteEmployee(e); }
    public boolean hasActiveBookings(int employeeId)    { return service.hasActiveBookings(employeeId); }
}