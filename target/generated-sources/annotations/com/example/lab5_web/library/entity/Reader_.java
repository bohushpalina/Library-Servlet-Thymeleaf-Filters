package com.example.lab5_web.library.entity;

import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2026-12-02T14:12:16", comments="EclipseLink-5.0.2.v20260923-r1676bd166f61db85350f8124c9661db6e75f5e1e")
@StaticMetamodel(Reader.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class Reader_ {

    public static volatile EntityType<Reader> class_;

    public static final String ADDRESS = "address";
    public static final String FULL_NAME = "fullName";
    public static final String ID = "id";
    public static final String LOANS = "loans";
    public static final String PHONE = "phone";
    public static volatile ListAttribute<Reader, Loan> loans;
    public static volatile SingularAttribute<Reader, Integer> id;
    public static volatile SingularAttribute<Reader, String> address;
    public static volatile SingularAttribute<Reader, String> fullName;
    public static volatile SingularAttribute<Reader, String> phone;

}