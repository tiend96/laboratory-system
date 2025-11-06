package com.laboratory.laboratory_system.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;


@Entity
@Table(name = "result_entries")
public class ResultEntry {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, length = 100)
	private String parameterName;
	
	@Column(nullable = false, length = 50)
	private String value;
	
	@Column(length=20)
	private String unit;
	
	@Column(length = 50)
	private String referenceRange;
	
	@Column(nullable = false)
	private Boolean abnormal;
	
	@ManyToOne
	@JoinColumn(name = "test_result_id")
	@JsonBackReference
	private TestResult testResult;
	
	public ResultEntry() {
		
	}
	
	public ResultEntry(String parameterName, String value, String unit, 
			String referenceRange, Boolean abnormal) {
		this.parameterName = parameterName;
		this.value = value;
		this.unit = unit;
		this.referenceRange = referenceRange;
		this.abnormal = abnormal;
	}
	
	 public Long getId() {
	    	return id;
	    }
		
    public void setId(Long id) {
    	this.id = id;
    }
    
    public String getParameterName() {
    	return parameterName;
    }
    
    public void setParameterName(String parameterName) {
    	this.parameterName = parameterName;
    }
    
    public String getValue() {
    	return value;
    }
    
    public void setValue(String value) {
    	this.value = value;
    }
    
    public String getUnit() {
    	return unit;
    }
    
    public void setUnit(String unit) {
    	this.unit = unit;
    }
    
    public String getReferenceRange() {
    	return referenceRange;
    }
    
    public void setReferenceRange(String referenceRange) {
    	this.referenceRange = referenceRange;
    }
    
    public Boolean getAbnormal() {
    	return abnormal;
    }
    
    public void setAbnormal(Boolean abnormal) {
    	this.abnormal = abnormal;
    }
    
    public TestResult getTestResult() {
    	return testResult;
    }
	
    public void setTestResult(TestResult testResult) {
    	this.testResult = testResult;
    }
	
	
}
