package com.example.model.singletable;

import javax.persistence.*;

/** SINGLE_TABLE : toute la hierarchie dans UNE table, distinguee par la colonne vehicule_type. */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "vehicule_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String marque;

    public Vehicule() {}

    public Vehicule(String marque) {
        this.marque = marque;
    }

    public Long getId() { return id; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
}
