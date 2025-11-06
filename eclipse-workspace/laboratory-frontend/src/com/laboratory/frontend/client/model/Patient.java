package com.laboratory.frontend.client.model;

public class Patient {
	
	private Long id;
    private String firstName;
    private String lastName;
    private String patientNumber;
    private String dateOfBirth;
    private String gender;
    
    public Patient(Long id, String firstName, String lastName, 
            String dateOfBirth, String gender) {
		 this.id = id;
		 this.firstName = firstName;
		 this.lastName = lastName;
		 this.dateOfBirth = dateOfBirth;
		 this.gender = gender;
		}
    
    public Patient(Long id, String firstName, String lastName, String patientNumber, 
            String dateOfBirth, String gender) {
		 this.id = id;
		 this.firstName = firstName;
		 this.lastName = lastName;
		 this.patientNumber = patientNumber;
		 this.dateOfBirth = dateOfBirth;
		 this.gender = gender;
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
    
    public String getPatientNumber() {
    	return patientNumber;
    }
    
    public String getDateOfBirth() {
    	return dateOfBirth;
    }
    
    public String getGender() {
    	return gender;
    }

}
