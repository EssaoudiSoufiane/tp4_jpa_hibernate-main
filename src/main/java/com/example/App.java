package com.example;

import com.example.model.joined.Developpeur;
import com.example.model.joined.Employe;
import com.example.model.joined.Manager;
import com.example.model.singletable.Moto;
import com.example.model.singletable.Vehicule;
import com.example.model.singletable.Voiture;
import com.example.model.tableperclass.Electronique;
import com.example.model.tableperclass.Livre;
import com.example.model.tableperclass.Produit;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class App {

    /** Les lignes de resultat sont re-affichees en fin d'execution, apres les logs SQL d'Hibernate. */
    private static final StringBuilder RESUME = new StringBuilder();

    private static void log(Object ligne) {
        System.out.println(ligne);
        RESUME.append(ligne).append(System.lineSeparator());
    }

    private static void logf(String format, Object... args) {
        log(String.format(format, args).stripTrailing());
    }

    private static void afficherResume() {
        System.out.println();
        System.out.println("################ RESUME DE L'EXECUTION ################");
        System.out.print(RESUME);
    }

    public static void main(String[] args) {
        // Permet a Hibernate 5.6 (ByteBuddy) de tourner sur un JDK recent (21/22)
        System.setProperty("net.bytebuddy.experimental", "true");

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hibernate-inheritance");
        EntityManager em = emf.createEntityManager();

        // ---------- CREATE
        em.getTransaction().begin();

        // SINGLE_TABLE
        em.persist(new Voiture("Toyota", 4));
        em.persist(new Moto("Harley", true));

        // JOINED
        em.persist(new Developpeur("Alice", "Java"));
        em.persist(new Manager("Bob", 3));

        // TABLE_PER_CLASS
        em.persist(new Livre("Clean Code", "Robert C. Martin"));
        em.persist(new Electronique("Smartphone", 24));

        em.getTransaction().commit();
        em.clear();

        // ---------- READ (requetes polymorphiques)
        log("\n--- Liste des vehicules (SINGLE_TABLE) ---");
        em.createQuery("SELECT v FROM Vehicule v", Vehicule.class).getResultList()
                .forEach(v -> log(v.getClass().getSimpleName() + ": " + v.getMarque()));

        log("\n--- Liste des employes (JOINED) ---");
        em.createQuery("SELECT e FROM Employe e", Employe.class).getResultList()
                .forEach(e -> log(e.getClass().getSimpleName() + ": " + e.getNom()));

        log("\n--- Liste des produits (TABLE_PER_CLASS) ---");
        em.createQuery("SELECT p FROM Produit p", Produit.class).getResultList()
                .forEach(p -> log(p.getClass().getSimpleName() + ": " + p.getNom()));

        // ---------- UPDATE + DELETE
        em.getTransaction().begin();
        Voiture toyota = em.createQuery("SELECT v FROM Voiture v WHERE v.marque = 'Toyota'", Voiture.class)
                .getSingleResult();
        toyota.setNombrePortes(5);                                   // UPDATE
        Manager bob = em.createQuery("SELECT m FROM Manager m", Manager.class).getSingleResult();
        em.remove(bob);                                              // DELETE (2 tables en JOINED)
        em.getTransaction().commit();

        log("\n--- Apres UPDATE/DELETE ---");
        log("Toyota : " + em.find(Voiture.class, toyota.getId()).getNombrePortes() + " portes");
        log("Employes restants : " + em.createQuery("SELECT COUNT(e) FROM Employe e").getSingleResult());

        // ---------- Schema genere par chaque strategie
        log("\n--- Tables creees par Hibernate ---");
        for (String t : SchemaInspector.tables(em)) {
            log(t + " " + SchemaInspector.colonnes(em, t));
        }

        em.close();
        emf.close();
        afficherResume();
    }
}
