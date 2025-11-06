package com.laboratory.laboratory_system.service;

import com.laboratory.laboratory_system.entity.Patient;
import java.util.List;

public interface PatientService {
    
	Patient savePatient(Patient patient);
	
	List<Patient> getAllPatients();
	
	Patient getPatientById(Long id);
	
	void deletePatient(Long id);
	
	List<Patient> searchPatients(String searchTerm);
	
}