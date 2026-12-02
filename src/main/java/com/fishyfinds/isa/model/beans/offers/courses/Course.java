package com.fishyfinds.isa.model.beans.offers.courses;

import com.fishyfinds.isa.model.beans.offers.Offer;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Getter
@Setter
@Table(name = "Course")
@PrimaryKeyJoinColumn(name = "id")
public class Course extends Offer {

	
}
