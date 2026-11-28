package com.example.lab5_web.library.entity;

import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2026-11-28T14:16:33", comments="EclipseLink-5.0.2.v20260923-r1676bd166f61db85350f8124c9661db6e75f5e1e")
@StaticMetamodel(Author.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class Author_ {

    public static volatile EntityType<Author> class_;

    public static final String BOOKS = "books";
    public static final String FULL_NAME = "fullName";
    public static final String ID = "id";
    public static volatile ListAttribute<Author, Book> books;
    public static volatile SingularAttribute<Author, Integer> id;
    public static volatile SingularAttribute<Author, String> fullName;

}