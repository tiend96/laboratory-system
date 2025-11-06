package com.laboratory.laboratory_system.service;

import com.laboratory.laboratory_system.entity.Doctor;
import com.laboratory.laboratory_system.repository.DoctorRepository;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
public class DoctorServiceImpl implements DoctorService {
	
	private final DoctorRepository doctorRepository;
	
	public DoctorServiceImpl(DoctorRepository doctorRepository) {
	        this.doctorRepository = doctorRepository;
	    }

	@Override
	public Doctor saveDoctor(Doctor doctor) {
		if(doctor == null) {
			throw new RuntimeException("Doctor field can't be empty");
		}
		return doctorRepository.save(doctor);
	}

	@Override
	public List<Doctor> getAllDoctors() {
		return doctorRepository.findAll();
	}

	@Override
	public Doctor getDoctorById(Long id) {
		return doctorRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Doctor not found with id: " + id));
	}

	@Override
	public void deleteDoctor(Long id) {
		if(!doctorRepository.existsById(id)) {
			throw new RuntimeException("Cannot delete. Doctor not found with id: " + id);
		}
		doctorRepository.deleteById(id);
		
	}

	@Override
	public List<Doctor> searchDoctors(String searchTerm) {
		if(searchTerm == null || searchTerm.trim().isEmpty()) {
			return getAllDoctors();
			
		}
		return doctorRepository.searchDoctors(searchTerm);
	}

}
