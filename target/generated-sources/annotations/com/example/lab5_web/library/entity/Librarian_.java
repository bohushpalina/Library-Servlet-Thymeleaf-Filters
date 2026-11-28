package com.example.lab5_web.library.entity;

import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2026-11-28T14:16:33", comments="EclipseLink-5.0.2.v20260923-r1676bd166f61db85350f8124c9661db6e75f5e1e")
@StaticMetamodel(Librarian.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class Librarian_ {

    public static volatile EntityType<Librarian> class_;

    public static final String FULL_NAME = "fullName";
    public static final String ID = "id";
    public static final String LOANS = "loans";
    public static volatile ListAttribute<Librarian, Loan> loans;
    public static volatile SingularAttribute<Librarian, Integer> id;
    public static volatile SingularAttribute<Librarian, String> fullName;

}