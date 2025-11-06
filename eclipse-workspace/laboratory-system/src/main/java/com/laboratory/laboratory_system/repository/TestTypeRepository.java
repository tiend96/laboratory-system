package com.laboratory.laboratory_system.repository;


import com.laboratory.laboratory_system.entity.TestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TestTypeRepository extends JpaRepository<TestType, Long> {

}

