package com.blooddonor.repository;

import com.blooddonor.model.Donor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DonorRepository extends JpaRepository<Donor, Long> {

    Optional<Donor> findByEmail(String email);

    Optional<Donor> findByEmailAndPassword(String email, String password);

    List<Donor> findByBloodGroup(String bloodGroup);

    List<Donor> findByBloodGroupAndCityContainingIgnoreCase(String bloodGroup, String city);
}
