package com.laboratory.frontend.client.model;

import java.util.List;

public class TestOrder {
	
	private Long id;
	private String orderNumber;
	private String orderDate;
	private String status;
	private String priority;
	private String sampleType;
	
	private Long patientId;
	private Long doctorId;
	private List<Long> testTypeIds;
	
	private String patientName;
	private String doctorName;
	private String testTypeNames;
	
	public TestOrder(String status, String priority, String sampleType, 
            Long patientId, Long doctorId, List<Long> testTypeIds) {

		this.status = status;
		this.priority = priority;
		this.sampleType = sampleType;
		this.patientId = patientId;
		this.doctorId = doctorId;
		this.testTypeIds = testTypeIds;
	}
	
	public TestOrder(Long id, String orderNumber, String orderDate,
			String status, String priority, String sampleType, String patientName,
			String doctorName, String testTypeNames) {
		
		this.id = id;
		this.orderNumber = orderNumber;
		this.orderDate = orderDate;
		this.status = status;
		this.priority = priority;
		this.sampleType = sampleType;
		this.patientName = patientName;
		this.doctorName = doctorName;
		this.testTypeNames = testTypeNames;
	}
	
	public TestOrder(String orderNumber, String status, String priority,
			String sampleType, Long patientId, Long doctorId, List<Long> testTypeIds) {
		
		this.orderNumber = orderNumber;
		this.status = status;
		this.priority = priority;
		this.sampleType = sampleType;
		this.patientId = patientId;
		this.doctorId = doctorId;
		this.testTypeIds = testTypeIds;
	}
	
	public Long getId() {
		return id;
	}

	public String getOrderNumber() {
		return orderNumber;
	}
	
	public String getOrderDate() {
		return orderDate;
	}
	
	public String getStatus() {
		return status;
	}
	
	public String getPriority() {
		return priority;
	}
	
	public String getSampleType() {
		return sampleType;
	}
	
	public String getPatientName() {
		return patientName;
	}
	
	public String getDoctorName() {
		return doctorName;
	}
	
	public String getTestTypeNames() {
		return testTypeNames;
	}
	
	public Long getPatientId() {
		return patientId;
	}

	public Long getDoctorId() {
		return doctorId;
	}

	public List<Long> getTestTypeIds() {
		return testTypeIds;
	}
	
}
