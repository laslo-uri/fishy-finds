package com.fishyfinds.isa.model.beans.offers.boats;

import com.fishyfinds.isa.model.beans.offers.Offer;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
@Table(name = "Boat")
@PrimaryKeyJoinColumn(name = "id")
public class Boat extends Offer {

	@ManyToOne
	@JoinColumn(name = "engine", referencedColumnName = "id")
	private Engine engine;

	@Column(name = "boatLength", nullable = false)
	private double boatLength;

	@Column(name = "boatType", nullable = false)
	private String boatType;

	public Boat() {}

}
