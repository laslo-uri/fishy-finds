package com.fishyfinds.isa.model.beans.users.instructors;

import com.fishyfinds.isa.model.beans.LoyaltyProgram;
import com.fishyfinds.isa.model.beans.offers.courses.Course;
import com.fishyfinds.isa.model.beans.users.User;
import com.fishyfinds.isa.model.enums.RegistrationStatus;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "Instructor")
@PrimaryKeyJoinColumn(name = "id")
public class Instructor extends User {

	/*@OneToMany(mappedBy="id", fetch = FetchType.EAGER)
	//@JoinColumn(name="courses", referencedColumnName = "id", nullable = true)
	private Set<Course> courses;*/

	@ManyToOne
	@JoinColumn(name="loyaltyProgram", referencedColumnName = "id")
	private LoyaltyProgram loyaltyProgram;

	@Column(name = "biography", nullable = true)
	private String biography;

	@Column(name = "reasoning", nullable = false)
	private String reasoning;

	@Column(name = "registrationStatus", nullable = false)
	private RegistrationStatus registrationStatus = RegistrationStatus.WAITING_FOR_RESPONSE;

	public Instructor() {}

	public Instructor(String firstName, String lastName, String address, String city, String country,
				 String phoneNumber, String email, String password, String reasoning){
		this.firstName = firstName;
		this.lastName = lastName;
		this.address = address;
		this.city = city;
		this.country = country;
		this.phoneNumber = phoneNumber;
		this.email = email;
		this.password = password;
		this.reasoning = reasoning;
	}



}
