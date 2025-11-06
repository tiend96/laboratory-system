package com.laboratory.laboratory_system.service;

import com.laboratory.laboratory_system.entity.Doctor;
import com.laboratory.laboratory_system.entity.Patient;
import com.laboratory.laboratory_system.entity.TestOrder;
import com.laboratory.laboratory_system.entity.TestType;
import com.laboratory.laboratory_system.repository.TestOrderRepository;
import com.laboratory.laboratory_system.repository.TestTypeRepository;
import com.laboratory.laboratory_system.repository.PatientRepository;
import com.laboratory.laboratory_system.repository.DoctorRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TestOrderServiceImpl implements TestOrderService {
	
	private final TestOrderRepository testOrderRepository;
	private final PatientRepository patientRepository;  
	private final DoctorRepository doctorRepository;    
	private final TestTypeRepository testTypeRepository;
	
	public TestOrderServiceImpl(
	        TestOrderRepository testOrderRepository,
	        PatientRepository patientRepository,
	        DoctorRepository doctorRepository,
	        TestTypeRepository testTypeRepository
	){
	    this.testOrderRepository = testOrderRepository;
	    this.patientRepository = patientRepository;
	    this.doctorRepository = doctorRepository;
	    this.testTypeRepository = testTypeRepository;
	}

	@Override
	public TestOrder saveTestOrder(TestOrder testOrder) {
		// TODO Auto-generated method stub
		if(testOrder == null) {
			throw new RuntimeException("TestOrder can not be empty.");
		}
		
		if (testOrder.getOrderNumber() == null || testOrder.getOrderNumber().isEmpty()) {
            testOrder.setOrderNumber(generateOrderNumber());
        }
		
		if(testOrder.getPatient() != null && testOrder.getPatient().getId() != null) {
			Patient patient = patientRepository.findById(testOrder.getPatient().getId())
					.orElseThrow( () -> new RuntimeException("Patient not found"));
			testOrder.setPatient(patient);
		}
		
		if(testOrder.getDoctor() != null && testOrder.getDoctor().getId() != null) {
			Doctor doctor = doctorRepository.findById(testOrder.getDoctor().getId())
					.orElseThrow( () -> new RuntimeException("Doctor not found"));
			testOrder.setDoctor(doctor);
		}
		
		if(testOrder.getTestTypes() != null && !testOrder.getTestTypes().isEmpty()) {
			List<TestType> testTypes = new ArrayList<>();
			for(TestType testType : testOrder.getTestTypes()) {
				if(testType.getId() != null) {
					TestType loadedTestType = testTypeRepository.findById(testType.getId())
							.orElseThrow(() -> new RuntimeException("TestType not found with Id: " + testType.getId()));
					testTypes.add(loadedTestType);
				}
			}
			testOrder.setTestTypes(testTypes);
		}
		return testOrderRepository.save(testOrder);
	}

	@Override
	public List<TestOrder> getAllTestOrder() {
		return testOrderRepository.findAll();
	}

	@Override
	public TestOrder getTestOrderById(Long id) {
		return testOrderRepository.findById(id)
				.orElseThrow( () -> new RuntimeException("TestOrder not found with id: " + id));
	}

	@Override
	public void deleteTestOrder(Long id) {
		if(!testOrderRepository.existsById(id)) {
			throw new RuntimeException("Can not delete. No TestOrder exists with the id: " + id);
		}
		testOrderRepository.deleteById(id);
		
	}

	@Override
	public TestOrder updateOrderStatus(Long id, String newStatus) {
		
		 TestOrder testOrder = testOrderRepository.findById(id)
				 				.orElseThrow( () -> new RuntimeException("TestOrder not found with id: " + id));
		
		testOrder.setStatus(newStatus);
		
		return testOrderRepository.save(testOrder);
	}

	@Override
	public List<TestOrder> searchTestOrders(String searchTerm) {
		if(searchTerm == null || searchTerm.trim().isEmpty()) {
			return getAllTestOrder();
		}
		return testOrderRepository.searchTestOrders(searchTerm);
	}

	@Override
	public TestOrder updateTestOrder(Long id, TestOrder testOrder) {
	    TestOrder existingOrder = testOrderRepository.findById(id)
	            .orElseThrow(() -> new RuntimeException("TestOrder not found with id: " + id));
	    
	    existingOrder.setOrderNumber(testOrder.getOrderNumber());
	    existingOrder.setStatus(testOrder.getStatus());
	    existingOrder.setPriority(testOrder.getPriority());
	    existingOrder.setSampleType(testOrder.getSampleType());
	    
	    if(testOrder.getPatient() != null && testOrder.getPatient().getId() != null) {
	        Patient patient = patientRepository.findById(testOrder.getPatient().getId())
	                .orElseThrow(() -> new RuntimeException("Patient not found"));
	        existingOrder.setPatient(patient);
	    }
	    
	    if(testOrder.getDoctor() != null && testOrder.getDoctor().getId() != null) {
	        Doctor doctor = doctorRepository.findById(testOrder.getDoctor().getId())
	                .orElseThrow(() -> new RuntimeException("Doctor not found"));
	        existingOrder.setDoctor(doctor);
	    }
	    
	    if(testOrder.getTestTypes() != null && !testOrder.getTestTypes().isEmpty()) {
	        List<TestType> testTypes = new ArrayList<>();
	        for(TestType testType : testOrder.getTestTypes()) {
	            if(testType.getId() != null) {
	                TestType loadedTestType = testTypeRepository.findById(testType.getId())
	                        .orElseThrow(() -> new RuntimeException("TestType not found with Id: " + testType.getId()));
	                testTypes.add(loadedTestType);
	            }
	        }
	        existingOrder.setTestTypes(testTypes);
	    }
	    
	    return testOrderRepository.save(existingOrder);
	}
	
	private String generateOrderNumber() {
        // Finde höchste existierende Nummer
        String lastNumber = testOrderRepository.findTopByOrderByOrderNumberDesc()
                              .map(TestOrder::getOrderNumber)
                              .orElse("ORD000");
        
        // Extrahiere Nummer und erhöhe
        int number = Integer.parseInt(lastNumber.replace("ORD", "")) + 1;
        
        // Format: PAT-000001
        return String.format("ORD%03d", number);
    }

}
