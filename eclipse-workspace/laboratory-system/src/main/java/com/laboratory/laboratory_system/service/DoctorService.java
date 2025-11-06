package com.laboratory.laboratory_system.service;

import com.laboratory.laboratory_system.entity.Doctor;
import com.laboratory.laboratory_system.entity.Patient;

import java.util.List;

public interface DoctorService {

	Doctor saveDoctor(Doctor doctor);
		
	List<Doctor> getAllDoctors();
	
	Doctor getDoctorById(Long id);
	
	void deleteDoctor(Long id);
	
	List<Doctor> searchDoctors(String searchTerm);
		
}
