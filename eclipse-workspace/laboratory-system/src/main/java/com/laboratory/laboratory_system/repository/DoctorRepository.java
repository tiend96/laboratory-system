package com.laboratory.laboratory_system.repository;

import com.laboratory.laboratory_system.entity.Doctor;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
	
	@Query("SELECT d FROM Doctor d WHERE " +
	           "LOWER(d.firstName) LIKE LOWER(CONCAT(:searchTerm, '%')) OR " +
	           "LOWER(d.lastName) LIKE LOWER(CONCAT(:searchTerm, '%')) OR " +
	           "LOWER(d.practiceName) LIKE LOWER(CONCAT(:searchTerm, '%'))")
		List<Doctor> searchDoctors(@Param("searchTerm") String searchTerm);

}

