package com.laboratory.laboratory_system.controller;

import org.springframework.web.bind.annotation.*;

import com.laboratory.laboratory_system.entity.Doctor;
import com.laboratory.laboratory_system.entity.TestOrder;
import com.laboratory.laboratory_system.entity.TestResult;
import com.laboratory.laboratory_system.service.TestResultService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/results")
public class TestResultController {
	
	private final TestResultService testResultService;
		
	
		public TestResultController(TestResultService testResultService) {
		    this.testResultService =testResultService;
		}
		
		@GetMapping
		public List<TestResult> getAllTestResults() {
			return testResultService.getAllTestResults();
		}
		
		@GetMapping("/{id}")
		public TestResult getTestResultById(@PathVariable Long id) {
			return testResultService.getTestResultById(id);
		}

		@DeleteMapping("/{id}")
		public void deleteTestResultById(@PathVariable Long id) {
			testResultService.deleteTestResult(id);
		}
	
		@PostMapping()
		public TestResult createTestResult(
				@RequestParam String comments,
				@RequestParam Long testOrderId
				) {
			
			TestResult testResult = new TestResult();
			testResult.setComments(comments);
			testResult.setCompletionDate(LocalDate.now());
			
			TestOrder testOrder = new TestOrder();
			testOrder.setId(testOrderId);
			testResult.setTestOrder(testOrder);
			
			return testResultService.saveTestResult(testResult);
		}
}
