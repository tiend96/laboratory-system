package com.laboratory.laboratory_system.controller;

import com.laboratory.laboratory_system.entity.Patient;
import com.laboratory.laboratory_system.service.PatientService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    
	private final PatientService patientService;

	public PatientController(PatientService patientService) {
	    this.patientService = patientService;
	}
	
	@GetMapping
	public List<Patient> getAllPatients(@RequestParam(required = false) String search) {
	    if(search != null && !search.trim().isEmpty()) {
	        return patientService.searchPatients(search);
	    }
	    return patientService.getAllPatients();
	}
	
	@GetMapping("/{id}")
	public Patient getPatientById(@PathVariable Long id) {
		return patientService.getPatientById(id);
	}
	
	@PostMapping
	public Patient createPatient(@RequestBody Patient patient) {
		return patientService.savePatient(patient);
	}
	
	@PutMapping("/{id}")
	public Patient updatePatient(@PathVariable Long id, @RequestBody Patient patient) {
	    patient.setId(id);
	    return patientService.savePatient(patient);
	}
	
	@DeleteMapping("/{id}")
	public String deletePatientById(@PathVariable Long id) {
		patientService.deletePatient(id);
		return "Patient with id " + id + " deleted successfully";
	}
    
}