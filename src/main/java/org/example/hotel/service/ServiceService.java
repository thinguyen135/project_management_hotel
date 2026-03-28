package org.example.hotel.service;

import org.example.hotel.model.entity.*;
import java.util.List;

public interface ServiceService {
    void addService(Service service);
    void updateService(Service service);
    void deleteService(Service service);
    List<Service> getAllServices();
    List<Service> getActiveServices();                                          // ✅ thêm
    Service findById(int id);
    boolean isInUse(int serviceId);                                             // ✅ thêm
    ServiceUsage addUsage(Booking booking, Service service, int quantity, Employee employee);
    List<ServiceUsage> getAllUsages();                                           // ✅ thêm
    List<ServiceUsage> getUsageByBooking(int bookingId);
    void deleteUsage(ServiceUsage usage);

    List<Service> searchByName(String name);
    List<Service> searchById(int id);
}