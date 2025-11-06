package com.laboratory.laboratory_system.service;

import com.laboratory.laboratory_system.entity.Patient;
import com.laboratory.laboratory_system.repository.PatientRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PatientServiceImpl implements PatientService {
	
	private final PatientRepository patientRepository;
	
	 public PatientServiceImpl(PatientRepository patientRepository) {
	        this.patientRepository = patientRepository;
	    }
    
	@Override
	public Patient savePatient(Patient patient) {
		if(patient == null) {
			throw new RuntimeException("Patient field is empty");
		}		
		
		if (patient.getPatientNumber() == null || patient.getPatientNumber().isEmpty()) {
            patient.setPatientNumber(generatePatientNumber());
        }
		
		return patientRepository.save(patient);
	}

	@Override
	public List<Patient> getAllPatients() {
		return patientRepository.findAll();
	}

	@Override
	public Patient getPatientById(Long id) {
		return patientRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));
	}

	@Override
	public void deletePatient(Long id) {
		if(!(patientRepository.existsById(id))) {
			throw new RuntimeException("Cannot delete. Patient not found with id: " + id);
		}
		patientRepository.deleteById(id);
	}
	
	@Override
	public List<Patient> searchPatients(String searchTerm) {
	    if(searchTerm == null || searchTerm.trim().isEmpty()) {
	        return getAllPatients(); 
	    }
	    searchTerm = searchTerm.trim();
	    
	    return patientRepository.searchPatientsFlexible(
	        searchTerm,                    
	        convertToISOPattern(searchTerm) 
	    );
	}
	
	private String convertToISOPattern(String searchTerm) {
        searchTerm = searchTerm.trim();
        
        if (searchTerm.contains(".")) {
            return convertGermanToISO(searchTerm);
        }
        
        return searchTerm;
    }
	
	private String generatePatientNumber() {
        // Finde höchste existierende Nummer
        String lastNumber = patientRepository.findTopByOrderByPatientNumberDesc()
                              .map(Patient::getPatientNumber)
                              .orElse("P000");
        
        // Extrahiere Nummer und erhöhe
        int number = Integer.parseInt(lastNumber.replace("P", "")) + 1;
        
        // Format: PAT-000001
        return String.format("P%03d", number);
    }
	
	private String convertGermanToISO(String germanDate) {
        try {
            String[] parts = germanDate.split("\\.");
            
            if (parts.length == 3) {
                String day = padZero(parts[0]);
                String month = padZero(parts[1]);
                String year = parts[2];
                
                return year + "-" + month + "-" + day;
            }
            
            if (parts.length == 2) {
                String day = padZero(parts[0]);
                String month = padZero(parts[1]);
                
                return "-" + month + "-" + day;
            }
            
        } catch (Exception e) {
        }
        
        return germanDate;
    }
	
	private String padZero(String number) {
        if (number.length() == 1) {
            return "0" + number;
        }
        return number;
    }
    
}