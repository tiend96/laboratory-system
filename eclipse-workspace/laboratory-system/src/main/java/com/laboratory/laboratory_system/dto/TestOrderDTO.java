package com.laboratory.laboratory_system.dto;

import java.util.List;

	public class TestOrderDTO {
	    
	    private String orderNumber;
	    private String status;
	    private String priority;
	    private String sampleType;
	    
	    private Long patientId;
	    private Long doctorId;
	    private List<Long> testTypeIds;
	    
	    public TestOrderDTO() {
	    }
	    
	    public TestOrderDTO(String orderNumber, String status, String priority, 
	                       String sampleType, Long patientId, Long doctorId, 
	                       List<Long> testTypeIds) {
	        this.orderNumber = orderNumber;
	        this.status = status;
	        this.priority = priority;
	        this.sampleType = sampleType;
	        this.patientId = patientId;
	        this.doctorId = doctorId;
	        this.testTypeIds = testTypeIds;
	    }
	    
	    public String getOrderNumber() {
	        return orderNumber;
	    }
	    
	    public void setOrderNumber(String orderNumber) {
	        this.orderNumber = orderNumber;
	    }
	    
	    public String getStatus() {
	        return status;
	    }
	    
	    public void setStatus(String status) {
	        this.status = status;
	    }
	    
	    public String getPriority() {
	        return priority;
	    }
	    
	    public void setPriority(String priority) {
	        this.priority = priority;
	    }
	    
	    public String getSampleType() {
	        return sampleType;
	    }
	    
	    public void setSampleType(String sampleType) {
	        this.sampleType = sampleType;
	    }
	    
	    public Long getPatientId() {
	        return patientId;
	    }
	    
	    public void setPatientId(Long patientId) {
	        this.patientId = patientId;
	    }
	    
	    public Long getDoctorId() {
	        return doctorId;
	    }
	    
	    public void setDoctorId(Long doctorId) {
	        this.doctorId = doctorId;
	    }
	    
	    public List<Long> getTestTypeIds() {
	        return testTypeIds;
	    }
	    
	    public void setTestTypeIds(List<Long> testTypeIds) {
	        this.testTypeIds = testTypeIds;
	    }
	}