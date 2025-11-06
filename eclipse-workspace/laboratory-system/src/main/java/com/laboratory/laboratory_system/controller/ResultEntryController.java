package com.laboratory.laboratory_system.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.laboratory.laboratory_system.entity.ResultEntry;
import com.laboratory.laboratory_system.entity.TestResult;
import com.laboratory.laboratory_system.service.ResultEntryService;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/result-entries")
public class ResultEntryController {
	
private final ResultEntryService resultEntryService;
	

	public ResultEntryController(ResultEntryService resultEntryService) {
	    this.resultEntryService = resultEntryService;
	}
	
	@GetMapping
	public List<ResultEntry> getAllResultEntry() {
		return resultEntryService.getAllResultEntry();
	}
	
	@GetMapping("/{id}")
	public ResultEntry getResultEntryById(@PathVariable Long id) {
		return resultEntryService.getResultEntryById(id);
	}
	
	@DeleteMapping("/{id}")
	public String deleteResultEntryById(@PathVariable Long id) {
		resultEntryService.deleteResultEntry(id);
		
		return "Result Entry deleted successfully with id: " + id;
	}
	
	@PostMapping
	public ResultEntry createResultEntry(
			@RequestParam String parameterName,
			@RequestParam String value,
			@RequestParam String unit,
			@RequestParam String referenceRange,
			@RequestParam Boolean abnormal,
			@RequestParam Long testResultId
			) {
		ResultEntry resultEntry = new ResultEntry();
		resultEntry.setParameterName(parameterName);
		resultEntry.setValue(value);
		resultEntry.setUnit(unit);
		resultEntry.setReferenceRange(referenceRange);
		resultEntry.setAbnormal(abnormal);
		
		TestResult testResult = new TestResult();
		testResult.setId(testResultId);
		resultEntry.setTestResult(testResult);
		
		return resultEntryService.saveResultEntry(resultEntry);
	}

}
