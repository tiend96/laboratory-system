package com.laboratory.laboratory_system.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "test_types")
public class TestType {
	
		@Id
		@GeneratedValue(strategy = GenerationType.IDENTITY)
		private Long id;
		
		@Column(nullable = false, length = 100)
		private String name;
		
		@Column(nullable = false, unique = true, length = 20)
		private String code;
		
		@Column(length = 500)
		private String description;
		
		@Column(nullable = false)
		private Integer turnaroundTime;
		
		
		// Constructors
		public TestType() {
			
		}
		
		public TestType(String name, String code, String description, Integer turnaroundTime) {
			this.name = name;
			this.code = code;
			this.description = description;
			this.turnaroundTime = turnaroundTime;
		}
		
		public Long getId() {
			return id;
		}
		
		public void setId(Long id) {
			this.id = id;
		}
		
		public String getName() {
			return name;
		}
		
		public void setName(String name) {
			this.name = name; 
		}
		
		public String getCode() {
			return code;
		}
		
		public void setCode(String code) {
			this.code = code; 
		}
		
		public String getDescription() {
			return description;
		}
		
		public void setDescription(String description) {
			this.description = description; 
		}
		
		public Integer getTurnaroundTime() {
			return turnaroundTime;
		}
		
		public void setTurnaroundTime(Integer turnaroundTime) {
			this.turnaroundTime = turnaroundTime; 
		}	


}

