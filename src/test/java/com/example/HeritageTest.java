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
import org.junit.jupiter.api.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Verifie le schema genere et le comportement polymorphe de chaque strategie. */
class HeritageTest {

    static EntityManagerFactory emf;
    EntityManager em;

    @BeforeAll
    static void init() {
        System.setProperty("net.bytebuddy.experimental", "true");
        emf = Persistence.createEntityManagerFactory("hibernate-inheritance");
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.persist(new Voiture("Toyota", 4));
        em.persist(new Moto("Harley", true));
        em.persist(new Developpeur("Alice", "Java"));
        em.persist(new Manager("Bob", 3));
        em.persist(new Livre("Clean Code", "Robert C. Martin"));
        em.persist(new Electronique("Smartphone", 24));
        em.getTransaction().commit();
        em.close();
    }

    @AfterAll
    static void close() {
        emf.close();
    }

    @BeforeEach
    void open() { em = emf.createEntityManager(); }

    @AfterEach
    void end() { em.close(); }

    private int compterLignes(String table) {
        return ((Number) em.createNativeQuery("SELECT COUNT(*) FROM " + table).getSingleResult()).intValue();
    }

    @Test
    void singleTable_uneSeuleTableAvecColonneDiscriminante() {
        List<String> tables = SchemaInspector.tables(em);
        assertTrue(tables.contains("VEHICULE"));
        assertFalse(tables.contains("VOITURE"));
        assertFalse(tables.contains("MOTO"));
        List<String> cols = SchemaInspector.colonnes(em, "VEHICULE");
        assertTrue(cols.containsAll(List.of("VEHICULE_TYPE", "MARQUE", "NOMBREPORTES", "SIDECAR")));
        assertEquals(2, compterLignes("VEHICULE"));
        Object type = em.createNativeQuery("SELECT vehicule_type FROM Vehicule WHERE marque = 'Harley'").getSingleResult();
        assertEquals("MOTO", type);
    }

    @Test
    void joined_uneTableParClasseLieeParCleEtrangere() {
        List<String> tables = SchemaInspector.tables(em);
        assertTrue(tables.containsAll(List.of("EMPLOYE", "DEVELOPPEUR", "MANAGER")));
        assertTrue(SchemaInspector.colonnes(em, "DEVELOPPEUR").containsAll(List.of("ID", "LANGAGE")),
                "la sous-table ne contient que l'id (PK + FK) et ses attributs propres");
        assertFalse(SchemaInspector.colonnes(em, "DEVELOPPEUR").contains("NOM"), "nom reste dans EMPLOYE");
        assertEquals(2, compterLignes("EMPLOYE"));
        assertEquals(1, compterLignes("DEVELOPPEUR"));
        assertEquals(1, compterLignes("MANAGER"));
    }

    @Test
    void tablePerClass_pasDeTablePourLaClasseAbstraite() {
        List<String> tables = SchemaInspector.tables(em);
        assertTrue(tables.containsAll(List.of("LIVRE", "ELECTRONIQUE")));
        assertFalse(tables.contains("PRODUIT"));
        assertTrue(SchemaInspector.colonnes(em, "LIVRE").contains("NOM"), "colonne heritee dupliquee");
        assertTrue(SchemaInspector.colonnes(em, "ELECTRONIQUE").contains("NOM"), "colonne heritee dupliquee");
    }

    @Test
    void requetesPolymorphiquesRetournentLesTypesConcrets() {
        assertEquals(List.of("Moto", "Voiture"), noms(em.createQuery("SELECT v FROM Vehicule v", Vehicule.class).getResultList()));
        assertEquals(List.of("Developpeur", "Manager"), noms(em.createQuery("SELECT e FROM Employe e", Employe.class).getResultList()));
        assertEquals(List.of("Electronique", "Livre"), noms(em.createQuery("SELECT p FROM Produit p", Produit.class).getResultList()));
    }

    @Test
    void tablePerClass_idsUniquesEntreLesTables() {
        List<Produit> produits = em.createQuery("SELECT p FROM Produit p", Produit.class).getResultList();
        assertEquals(2, produits.stream().map(Produit::getId).distinct().count());
    }

    private static List<String> noms(List<?> objets) {
        return objets.stream().map(o -> o.getClass().getSimpleName()).sorted().toList();
    }
}
