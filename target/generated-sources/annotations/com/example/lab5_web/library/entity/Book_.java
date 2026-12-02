package com.example.lab5_web.library.entity;

import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2026-12-02T14:12:16", comments="EclipseLink-5.0.2.v20260923-r1676bd166f61db85350f8124c9661db6e75f5e1e")
@StaticMetamodel(Book.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class Book_ {

    public static volatile EntityType<Book> class_;

    public static final String AUTHORS = "authors";
    public static final String COPIES = "copies";
    public static final String ID = "id";
    public static final String PUBLISHER = "publisher";
    public static final String PUBLISH_YEAR = "publishYear";
    public static final String TITLE = "title";
    public static volatile ListAttribute<Book, Author> authors;
    public static volatile ListAttribute<Book, BookCopy> copies;
    public static volatile SingularAttribute<Book, Integer> id;
    public static volatile SingularAttribute<Book, String> publishYear;
    public static volatile SingularAttribute<Book, String> publisher;
    public static volatile SingularAttribute<Book, String> title;

}