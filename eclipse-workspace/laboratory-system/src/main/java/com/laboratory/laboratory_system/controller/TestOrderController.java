package com.laboratory.laboratory_system.controller;

import com.laboratory.laboratory_system.dto.TestOrderDTO;
import com.laboratory.laboratory_system.entity.Doctor;
import com.laboratory.laboratory_system.entity.Patient;
import com.laboratory.laboratory_system.entity.TestOrder;
import com.laboratory.laboratory_system.entity.TestType;
import com.laboratory.laboratory_system.service.TestOrderService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class TestOrderController {
	
	private final TestOrderService testOrderService;
	

	public TestOrderController(TestOrderService testOrderService) {
	    this.testOrderService =testOrderService;
	}
	
	@GetMapping
	public List<TestOrder> getAllTestOrders(@RequestParam(required = false) String search) {
		if(search != null && !search.trim().isEmpty()) {
			return testOrderService.searchTestOrders(search);
		}
		return testOrderService.getAllTestOrder();
	}
	
	@GetMapping("/{id}")
	public TestOrder getTestOrderById(@PathVariable Long id) {
		return testOrderService.getTestOrderById(id);
	}
	
	@PostMapping
	public TestOrder createTestOrder(@RequestBody TestOrderDTO dto) {
		
		TestOrder testOrder = new TestOrder();
		testOrder.setOrderNumber(dto.getOrderNumber());
		testOrder.setStatus(dto.getStatus());
		testOrder.setPriority(dto.getPriority());
		testOrder.setSampleType(dto.getSampleType());
		testOrder.setOrderDate(LocalDate.now());
		
		Patient patient = new Patient();
		patient.setId(dto.getPatientId());
		testOrder.setPatient(patient);
		
		Doctor doctor = new Doctor();
		doctor.setId(dto.getDoctorId());
		testOrder.setDoctor(doctor);
		
		List<TestType> testTypes = new ArrayList<>();
		for (Long testTypeId : dto.getTestTypeIds()) {
			TestType testType = new TestType();
			testType.setId(testTypeId);
			testTypes.add(testType);
		}
		testOrder.setTestTypes(testTypes);
		
		return testOrderService.saveTestOrder(testOrder);
	}
	
	@PutMapping("/{id}")
	public TestOrder updateTestOrder(
	        @PathVariable Long id,
	        @RequestBody TestOrderDTO dto) {
	    
	    TestOrder testOrder = new TestOrder();
	    testOrder.setOrderNumber(dto.getOrderNumber());
	    testOrder.setStatus(dto.getStatus());
	    testOrder.setPriority(dto.getPriority());
	    testOrder.setSampleType(dto.getSampleType());
	    
	    Patient patient = new Patient();
	    patient.setId(dto.getPatientId());
	    testOrder.setPatient(patient);
	    
	    Doctor doctor = new Doctor();
	    doctor.setId(dto.getDoctorId());
	    testOrder.setDoctor(doctor);
	    
	    List<TestType> testTypes = new ArrayList<>();
	    for (Long testTypeId : dto.getTestTypeIds()) {
	        TestType testType = new TestType();
	        testType.setId(testTypeId);
	        testTypes.add(testType);
	    }
	    testOrder.setTestTypes(testTypes);
	    
	    return testOrderService.updateTestOrder(id, testOrder);
	}
	
	@PutMapping("/{id}/status")
    public TestOrder updateTestOrderStatus(
            @PathVariable Long id,
            @RequestParam String newStatus) {
        
        return testOrderService.updateOrderStatus(id, newStatus);
    }
	
	
	@DeleteMapping("/{id}")
	public String deleteTestOrderById(@PathVariable Long id) {
		testOrderService.deleteTestOrder(id);
		return "TestOrder with id " + id + " deleted successfully";
	}

}
