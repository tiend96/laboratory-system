package com.laboratory.laboratory_system.repository;

import com.laboratory.laboratory_system.entity.ResultEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ResultEntryRepository extends JpaRepository<ResultEntry, Long> {

}

