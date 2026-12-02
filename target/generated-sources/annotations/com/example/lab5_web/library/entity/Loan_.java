package com.example.lab5_web.library.entity;

import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import java.time.LocalDate;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2026-12-02T14:12:16", comments="EclipseLink-5.0.2.v20260923-r1676bd166f61db85350f8124c9661db6e75f5e1e")
@StaticMetamodel(Loan.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class Loan_ {

    public static volatile EntityType<Loan> class_;

    public static final String BOOK_COPY = "bookCopy";
    public static final String ID = "id";
    public static final String ISSUE_DATE = "issueDate";
    public static final String LIBRARIAN = "librarian";
    public static final String READER = "reader";
    public static final String RETURN_DATE = "returnDate";
    public static volatile SingularAttribute<Loan, BookCopy> bookCopy;
    public static volatile SingularAttribute<Loan, Integer> id;
    public static volatile SingularAttribute<Loan, Librarian> librarian;
    public static volatile SingularAttribute<Loan, LocalDate> issueDate;
    public static volatile SingularAttribute<Loan, LocalDate> returnDate;
    public static volatile SingularAttribute<Loan, Reader> reader;

}