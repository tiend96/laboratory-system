package com.laboratory.laboratory_system.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "doctors")
public class Doctor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, length = 50)
	private String firstName;
	
	@Column(nullable = false, length = 50)
	private String lastName;
	
	@Column(nullable = false, length = 100)
	private String practiceName;
	
	@Column(nullable = false, unique = true, length = 100)
	private String email;
	
	@Column(nullable = false, length = 20)
	private String phone;
	
	// Constructors
	public Doctor() {
		
	}
	
	public Doctor(String firstName, String lastName, String practiceName, String email, String phone) {
		this.firstName = firstName;
		this.lastName = lastName;
		this.practiceName = practiceName;
		this.email = email;
		this.phone = phone;
	}
	
	public Long getId() {
		return id;
	}
	
	public void setId(Long id) {
		this.id = id;
	}
	
	public String getFirstName() {
		return firstName;
	}
	
	public void setFirstName(String firstName) {
		this.firstName = firstName; 
	}
	
	public String getLastName() {
		return lastName;
	}
	
	public void setLastName(String lastName) {
		this.lastName = lastName; 
	}
	
	public String getPracticeName() {
		return practiceName;
	}
	
	public void setPracticeName(String practiceName) {
		this.practiceName = practiceName; 
	}
	
	public String getEmail() {
		return email;
	}
	
	public void setEmail(String email) {
		this.email = email; 
	}
	
	public String getPhone() {
		return phone;
	}
	
	public void setPhone(String phone) {
		this.phone = phone; 
	}
	
	
	
}
