package com.laboratory.laboratory_system.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;



@Entity
@Table(name = "test_results")
public class TestResult {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDate completionDate;
    
    @Column(length = 1000)
    private String comments;
    
    @OneToOne
    @JoinColumn(name = "test_order_id")
    @JsonBackReference
    private TestOrder testOrder;
    
    @OneToMany(mappedBy = "testResult", fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<ResultEntry> resultEntries;
    
    @JsonProperty("testOrderNumber")
    public String getTestOrderNumber() {
        return testOrder != null ? testOrder.getOrderNumber() : null;
    }
    
    public TestResult() {
    }
    
    public TestResult(LocalDate completionDate, String comments) {
        this.completionDate = completionDate;
        this.comments = comments;
    }
    
    public Long getId() {
    	return id;
    }
	
    public void setId(Long id) {
    	this.id = id;
    }
    
    public LocalDate getCompletionDate() {
    	return completionDate;
    }
    
    public void setCompletionDate(LocalDate completionDate) {
    	this.completionDate = completionDate;
    }
    
    public String getComments() {
    	return comments;
    }
    
    public void setComments(String comments) {
    	this.comments = comments;
    }
    
    public TestOrder getTestOrder() {
    	return testOrder;
    }
	
    public void setTestOrder(TestOrder testOrder) {
    	this.testOrder = testOrder;
    }
    
    public List<ResultEntry> getResultEntries() {
    	return resultEntries;
    }
    
    public void setResultEntries(List<ResultEntry> resultEntries) {
    	this.resultEntries = resultEntries;
    }
    
}
