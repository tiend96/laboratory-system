package com.laboratory.laboratory_system.repository;

import com.laboratory.laboratory_system.entity.Doctor;
import com.laboratory.laboratory_system.entity.Patient;
import com.laboratory.laboratory_system.entity.TestOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestOrderRepository extends JpaRepository<TestOrder, Long> {
	
	@Query("SELECT DISTINCT o FROM TestOrder o " +
		       "LEFT JOIN o.patient p " +
		       "LEFT JOIN o.doctor d " +
		       "WHERE LOWER(p.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
		       "LOWER(p.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
		       "LOWER(d.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
		       "LOWER(d.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
		List<TestOrder> searchTestOrders(@Param("searchTerm") String searchTerm);
	
	Optional<TestOrder> findTopByOrderByOrderNumberDesc();

}