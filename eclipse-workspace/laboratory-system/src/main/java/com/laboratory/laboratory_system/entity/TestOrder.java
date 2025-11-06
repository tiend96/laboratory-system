package com.laboratory.laboratory_system.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "test_orders")
public class TestOrder {
	
		@Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @Column(unique = true, length = 30)
	    private String orderNumber;
	    
	    @Column(nullable = false)
	    private LocalDate orderDate;
	    
	    @Column(nullable = false, length = 20)
	    private String status;
	    
	    @Column(nullable = false, length = 20)
	    private String priority ;
	    
	    @Column(nullable = false, length = 50)
	    private String sampleType;
	    
	    @ManyToOne
	    @JoinColumn(name = "patient_id")
	    private Patient patient;
	    
	    @ManyToOne
	    @JoinColumn(name = "doctor_id")
	    private Doctor doctor;
	    
	    @ManyToMany
	    @JoinTable(name = "order_test_types",
	    joinColumns = @JoinColumn(name = "order_id"),
	    inverseJoinColumns = @JoinColumn(name = "test_type_id")
	    )
	    @JsonManagedReference 
	    private List<TestType> testTypes;
	    
	    // Constructors
	    public TestOrder() {
	    }
	    
	    public TestOrder(String orderNumber, LocalDate orderDate, String status, 
	                   String priority, String sampleType) {
	        this.orderNumber = orderNumber;
	        this.orderDate = orderDate;
	        this.status = status;
	        this.priority = priority;
	        this.sampleType = sampleType;
	    }
	    
	    // Getters and Setters
	    public Long getId() {
	        return id;
	    }
	    
	    public void setId(Long id) {
	        this.id = id;
	    }
	    
	    public String getOrderNumber() {
	        return orderNumber;
	    }
	    
	    public void setOrderNumber(String orderNumber) {
	        this.orderNumber = orderNumber;
	    }
	    
	    public LocalDate getOrderDate() {
	        return orderDate;
	    }
	    
	    public void setOrderDate(LocalDate orderDate) {
	        this.orderDate = orderDate;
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
	    
	    public Patient getPatient() {
	    	return patient;
	    }
	    
	    public void setPatient(Patient patient) {
	    	this.patient = patient;
	    }
	    
	    public Doctor getDoctor() {
	    	return doctor;
	    }
	    
	    public void setDoctor(Doctor doctor) {
	    	this.doctor = doctor;
	    }
	    
	    public List<TestType> getTestTypes(){
	    	return testTypes;
	    }
	    
	    public void setTestTypes(List<TestType> testTypes) {
	    	this.testTypes = testTypes;
	    }

}
