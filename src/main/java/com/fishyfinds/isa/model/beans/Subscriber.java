package com.fishyfinds.isa.model.beans;

import com.fishyfinds.isa.model.beans.offers.Offer;
import com.fishyfinds.isa.model.beans.users.customers.Customer;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
@Table(name="subscriber")
public class Subscriber {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name="following", referencedColumnName = "id")
    private Offer following;
    @ManyToOne
    @JoinColumn(name="follower", referencedColumnName = "id")
    private Customer follower;

    @Column(name="isRelevant")
    private boolean isRelevant;

}
