package com.laboratory.laboratory_system.controller;

import com.laboratory.laboratory_system.entity.TestType;
import com.laboratory.laboratory_system.service.TestTypeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/testtypes")
public class TestTypeController {
	
	private final TestTypeService testTypeService;

	public TestTypeController(TestTypeService testTypeService) {
	    this.testTypeService = testTypeService;
	}
	
	@GetMapping
	public List<TestType> getAllTestTypes() {
		return testTypeService.getAllTestTypes();
	}
	
	@GetMapping("/{id}")
	public TestType getTestTypeById(@PathVariable Long id) {
		return testTypeService.getTestTypeById(id);
	}
	
	@PostMapping
	public TestType createTestType(@RequestBody TestType testType) {
		return testTypeService.saveTestType(testType);
	}
	
	@DeleteMapping("/{id}")
	public String deletePatientById(@PathVariable Long id) {
		testTypeService.deleteTestType(id);
		return "Test type with id " + id + " deleted successfully";
	}

}
