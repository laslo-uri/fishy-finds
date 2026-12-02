package com.fishyfinds.isa.model.beans.users;

import net.minidev.json.annotate.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;

import jakarta.persistence.*;

import java.io.Serial;

@Entity
@Table(name="AUTHORITY")
public class Authority implements GrantedAuthority {

    @Serial private static final long serialVersionUID = 1L;

    @Id
    @Column(name="id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name="name")
    String name;

    @Override
    public String getAuthority() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @JsonIgnore
    public String getName() {
        return name;
    }

    @JsonIgnore
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
