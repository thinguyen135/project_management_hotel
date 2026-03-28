package org.example.hotel.model.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Integer customerId;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private Gender gender;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "phone", nullable = false, unique = true, length = 15)
    private String phone;

    @Column(name = "email", unique = true, length = 100)
    private String email;

    @Column(name = "identity_number", nullable = false, unique = true, length = 20)
    private String identityNumber;

    @Column(name = "nationality", length = 50)
    private String nationality = "Vietnam";

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // ── Soft delete ──
    @Column(name = "is_active")
    private Boolean isActive = true;

    public enum Gender { Male, Female, Other }

    public Customer() {}

    public Customer(String fullName, Gender gender, String phone, String identityNumber) {
        this.fullName        = fullName;
        this.gender          = gender;
        this.phone           = phone;
        this.identityNumber  = identityNumber;
        this.createdAt       = LocalDateTime.now();
        this.isActive        = true;
    }

    public Integer getCustomerId()                        { return customerId; }
    public void setCustomerId(Integer customerId)         { this.customerId = customerId; }
    public String getFullName()                           { return fullName; }
    public void setFullName(String fullName)              { this.fullName = fullName; }
    public Gender getGender()                             { return gender; }
    public void setGender(Gender gender)                  { this.gender = gender; }
    public LocalDate getDob()                             { return dob; }
    public void setDob(LocalDate dob)                     { this.dob = dob; }
    public String getPhone()                              { return phone; }
    public void setPhone(String phone)                    { this.phone = phone; }
    public String getEmail()                              { return email; }
    public void setEmail(String email)                    { this.email = email; }
    public String getIdentityNumber()                     { return identityNumber; }
    public void setIdentityNumber(String v)               { this.identityNumber = v; }
    public String getNationality()                        { return nationality; }
    public void setNationality(String nationality)        { this.nationality = nationality; }
    public String getAddress()                            { return address; }
    public void setAddress(String address)                { this.address = address; }
    public LocalDateTime getCreatedAt()                   { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)     { this.createdAt = createdAt; }
    public Boolean getIsActive()                          { return isActive; }
    public void setIsActive(Boolean isActive)             { this.isActive = isActive; }

    @Override
    public String toString() { return fullName + " (" + phone + ")"; }
}