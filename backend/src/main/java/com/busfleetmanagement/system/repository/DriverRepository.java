package com.busfleetmanagement.system.repository;

import com.busfleetmanagement.system.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, String> {
    Optional<Driver> findTopByOrderByDriverIDDesc();
}
