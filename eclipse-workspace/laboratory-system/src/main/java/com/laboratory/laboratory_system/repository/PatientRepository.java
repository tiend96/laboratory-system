package com.laboratory.laboratory_system.repository;

import com.laboratory.laboratory_system.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    
    @Query("SELECT p FROM Patient p WHERE " +
           "LOWER(p.firstName) LIKE LOWER(CONCAT(:searchTerm, '%')) OR " +
           "LOWER(p.lastName) LIKE LOWER(CONCAT(:searchTerm, '%')) OR " +
           "LOWER(p.patientNumber) LIKE LOWER(CONCAT(:searchTerm, '%')) OR " +
           "CAST(p.dateOfBirth AS string) LIKE CONCAT(:searchTerm, '%') OR " +
           "CAST(p.dateOfBirth AS string) LIKE CONCAT('%', :isoPattern, '%')")
    List<Patient> searchPatientsFlexible(
        @Param("searchTerm") String searchTerm,
        @Param("isoPattern") String isoPattern
    );
    
    Optional<Patient> findTopByOrderByPatientNumberDesc();
}