package org.example.hotel.service.Impl;

import org.example.hotel.model.dao.ServiceDAO;
import org.example.hotel.model.dao.ServiceUsageDAO;
import org.example.hotel.model.entity.*;
import org.example.hotel.service.ServiceService;
import java.util.List;

public class ServiceServiceImpl implements ServiceService {
    private final ServiceDAO      serviceDAO = new ServiceDAO();
    private final ServiceUsageDAO usageDAO   = new ServiceUsageDAO();

    @Override public void addService(Service s) {
        if (s.getServiceName() == null || s.getServiceName().isBlank())
            throw new IllegalArgumentException("Tên dịch vụ không được trống!");
        serviceDAO.save(s);
    }
    @Override public List<Service> getActiveServices() { return serviceDAO.findAllActive(); }
    @Override public boolean isInUse(int serviceId)    { return serviceDAO.isInUse(serviceId); }
    @Override public void updateService(Service s) { serviceDAO.update(s); }
    @Override public void deleteService(Service s) { serviceDAO.delete(s); }
    @Override public List<Service> getAllServices() { return serviceDAO.findAll(); }
    @Override public Service findById(int id)       { return serviceDAO.findById(id); }
    @Override public ServiceUsage addUsage(Booking b, Service s, int qty, Employee e) {
        ServiceUsage u = new ServiceUsage(b, s, qty);
        u.setEmployee(e);
        usageDAO.save(u);
        return u;
    }

    @Override
    public List<ServiceUsage> getAllUsages() {
        return usageDAO.findAll();
    }

    @Override public List<ServiceUsage> getUsageByBooking(int bid) { return usageDAO.findByBooking(bid); }
    @Override public void deleteUsage(ServiceUsage u)               { usageDAO.delete(u); }

    @Override public List<Service> searchByName(String name) { return serviceDAO.searchByName(name); }
    @Override public List<Service> searchById(int id)        { return serviceDAO.searchById(id); }
}