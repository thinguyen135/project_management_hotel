package org.example.hotel.controller;

import org.example.hotel.model.entity.*;
import org.example.hotel.service.Impl.ServiceServiceImpl;
import java.util.List;

public class ServiceController {
    private final ServiceServiceImpl service;

    public ServiceController()                          { this.service = new ServiceServiceImpl(); }
    public ServiceController(ServiceServiceImpl svc)    { this.service = svc; }

    // ── Service CRUD ─────────────────────────────────────────────────
    public List<Service> getAllServices()               { return service.getAllServices(); }
    public List<Service> getActiveServices()            { return service.getActiveServices(); }
    public List<Service> getAll()                       { return service.getAllServices(); }
    public Service findById(int id)                     { return service.findById(id); }
    public void addService(Service s)                   { service.addService(s); }
    public void updateService(Service s)                { service.updateService(s); }

    // ── Search ───────────────────────────────────────────────────────
    public List<Service> searchByName(String name)      { return service.searchByName(name); }
    public List<Service> searchById(int id)             { return service.searchById(id); }

    // ── Soft / Hard delete ───────────────────────────────────────────
    public void softDeleteService(Service s) {
        s.setIsActive(false);
        service.updateService(s);
    }
    public void restoreService(Service s) {
        s.setIsActive(true);
        service.updateService(s);
    }
    public void hardDeleteService(Service s)            { service.deleteService(s); }
    public boolean isInUse(int serviceId)               { return service.isInUse(serviceId); }

    // ── Usage ────────────────────────────────────────────────────────
    public List<ServiceUsage> getUsageByBooking(int bid){ return service.getUsageByBooking(bid); } // ✅ thêm lại
    public List<ServiceUsage> getAllUsages()             { return service.getAllUsages(); }
    public ServiceUsage addUsage(Booking b, Service s, int qty, Employee e) {
        return service.addUsage(b, s, qty, e);
    }
    public void deleteUsage(ServiceUsage u)             { service.deleteUsage(u); }
}