package org.example.hotel.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Services")
public class Service {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_id")
    private Integer serviceId;

    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "unit", length = 50)
    private String unit;

    // ── Soft delete ──
    @Column(name = "is_active")
    private Boolean isActive = true;

    public Service() {}

    public Service(String serviceName, BigDecimal price, String unit) {
        this.serviceName = serviceName;
        this.price = price;
        this.unit = unit;
        this.isActive    = true;
    }


    public Integer getServiceId()                 { return serviceId; }
    public void setServiceId(Integer serviceId)   { this.serviceId = serviceId; }
    public String getServiceName()                { return serviceName; }
    public void setServiceName(String serviceName){ this.serviceName = serviceName; }
    public String getDescription()                { return description; }
    public void setDescription(String description){ this.description = description; }
    public BigDecimal getPrice()                  { return price; }
    public void setPrice(BigDecimal price)         { this.price = price; }
    public String getUnit()                       { return unit; }
    public void setUnit(String unit)              { this.unit = unit; }
    public Boolean getIsActive()                  { return isActive; }
    public void setIsActive(Boolean isActive)     { this.isActive = isActive; }

    @Override
    public String toString() { return serviceName; }
}