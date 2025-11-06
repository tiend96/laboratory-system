package com.laboratory.laboratory_system.controller;

import com.laboratory.laboratory_system.entity.Doctor;
import com.laboratory.laboratory_system.service.DoctorService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
	
	private final DoctorService doctorService;

	public DoctorController(DoctorService doctorService) {
	    this.doctorService = doctorService;
	}
	
	@GetMapping
	public List<Doctor> getAllDoctors(@RequestParam(required = false) String search){
		if(search != null && !search.trim().isEmpty()) {
			return doctorService.searchDoctors(search);
		}
		return doctorService.getAllDoctors();
	}
	
	@GetMapping("/{id}")
	public Doctor getDoctorbyId(@PathVariable Long id) {
		return doctorService.getDoctorById(id);
	}
	
	@PostMapping
	public Doctor createDoctor(@RequestBody Doctor doctor) {
		return doctorService.saveDoctor(doctor);
	}
	
	@PutMapping("/{id}")
	public Doctor updateDoctor(@PathVariable Long id, @RequestBody Doctor doctor) {
	    doctor.setId(id);
	    return doctorService.saveDoctor(doctor);
	}
	
	@DeleteMapping("/{id}")
	public String deleteDoctor(@PathVariable Long id) {
		doctorService.deleteDoctor(id);
		return "Doctor with id: " + id + " deleted successfully";
	}
	
}
