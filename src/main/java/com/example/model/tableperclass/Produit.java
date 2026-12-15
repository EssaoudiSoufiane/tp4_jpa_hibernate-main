package com.example.model.tableperclass;

import javax.persistence.*;

/**
 * TABLE_PER_CLASS : une table par classe CONCRETE (Livre, Electronique), pas de table Produit.
 * IDENTITY est interdit ici (les ids doivent etre uniques entre les tables) : on utilise AUTO (sequence).
 */
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String nom;

    public Produit() {}

    public Produit(String nom) {
        this.nom = nom;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
}
