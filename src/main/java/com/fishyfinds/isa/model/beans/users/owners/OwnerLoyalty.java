package com.fishyfinds.isa.model.beans.users.owners;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
@Table(name = "Owner_Loyalty")
public class OwnerLoyalty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name="ownerId", nullable = false, insertable = false, updatable = false)
    private int ownerId;

    @Column(name="loyaltyId", nullable = false, insertable = false, updatable = false)
    private int loyaltyId;

}
