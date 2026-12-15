package com.example;

import javax.persistence.EntityManager;
import java.util.List;

/** Lit INFORMATION_SCHEMA (H2) pour montrer les tables et colonnes creees par chaque strategie. */
public final class SchemaInspector {

    private SchemaInspector() {}

    @SuppressWarnings("unchecked")
    public static List<String> tables(EntityManager em) {
        return em.createNativeQuery(
                "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC' ORDER BY TABLE_NAME")
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public static List<String> colonnes(EntityManager em, String table) {
        return em.createNativeQuery(
                "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = :t ORDER BY ORDINAL_POSITION")
                .setParameter("t", table.toUpperCase())
                .getResultList();
    }
}
