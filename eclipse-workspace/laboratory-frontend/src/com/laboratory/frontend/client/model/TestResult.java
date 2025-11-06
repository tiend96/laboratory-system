package com.laboratory.frontend.client.model;

public class TestResult {
	
	private Long id;
	private String completionDate;
	private String comments;
	private String testOrder;
	private String resultEntries;
	
	public TestResult(Long id, String completionDate, String comments,
			String testOrder, String resultEntries) {
		this.id = id;
		this.completionDate = completionDate;
		this.comments = comments;
		this.testOrder = testOrder;
		this.resultEntries = resultEntries;
	}
	
	public Long getId() {
		return id;
	}
	
	public String getCompletionDate() {
		return completionDate;
	}
	
	public String getComments() {
		return comments;
	}
	
	public String getTestOrder() {
		return testOrder;
	}
	
	public String getResultEntries() {
		return resultEntries;
	}
	

}
