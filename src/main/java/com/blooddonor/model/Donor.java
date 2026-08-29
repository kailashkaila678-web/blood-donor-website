package com.blooddonor.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Table(name = "donors")
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String phone;

    @Column(name = "blood_group", nullable = false)
    private String bloodGroup;

    private String city;

    private Integer age;

    /** Total number of times this donor has donated. */
    @Column(name = "total_donations")
    private Integer totalDonations = 0;

    /** Date of the most recent donation. */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "last_donation_date")
    private LocalDate lastDonationDate;

    /** How often the donor accepted past requests (0-100). Behaviour analytics input. */
    @Column(name = "response_rate")
    private Integer responseRate = 50;

    /** Donor's own toggle: available / not available right now. */
    private Boolean available = true;

    // ---- transient (not stored) prediction outputs ----
    @Transient
    private int availabilityScore;
    @Transient
    private String availabilityLabel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public Integer getTotalDonations() { return totalDonations; }
    public void setTotalDonations(Integer totalDonations) { this.totalDonations = totalDonations; }

    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }

    public Integer getResponseRate() { return responseRate; }
    public void setResponseRate(Integer responseRate) { this.responseRate = responseRate; }

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }

    public int getAvailabilityScore() { return availabilityScore; }
    public void setAvailabilityScore(int availabilityScore) { this.availabilityScore = availabilityScore; }

    public String getAvailabilityLabel() { return availabilityLabel; }
    public void setAvailabilityLabel(String availabilityLabel) { this.availabilityLabel = availabilityLabel; }
}
