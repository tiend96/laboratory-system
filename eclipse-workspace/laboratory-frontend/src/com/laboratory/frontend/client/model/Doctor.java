package com.laboratory.frontend.client.model;

public class Doctor {
	
	private Long id;
	private String firstName;
	private String lastName;
	private String practiceName;
	private String email;
	private String phone;
	
	public Doctor(Long id, String firstName, String lastName,
			String practiceName, String email, String phone) {
		this.id = id;
		this.firstName = firstName;
		this.lastName = lastName;
		this.practiceName = practiceName;
		this.email = email;
		this.phone = phone;
	}
	
	public Long getId() {
		return id;
	}
	
	public String getFirstName() {
		return firstName;
	}
	
	public String getLastName() {
		return lastName;
	}
	
	public String getPracticeName() {
		return practiceName;
	}
	
	public String getEmail() {
		return email;
	}
	
	public String getPhone() {
		return phone;
	}

}
