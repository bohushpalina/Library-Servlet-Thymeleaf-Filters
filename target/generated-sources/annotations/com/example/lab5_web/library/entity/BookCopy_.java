package com.example.lab5_web.library.entity;

import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2026-11-28T14:16:33", comments="EclipseLink-5.0.2.v20260923-r1676bd166f61db85350f8124c9661db6e75f5e1e")
@StaticMetamodel(BookCopy.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class BookCopy_ {

    public static volatile EntityType<BookCopy> class_;

    public static final String BOOK = "book";
    public static final String ID = "id";
    public static final String INVENTORY_NUMBER = "inventoryNumber";
    public static final String WRITTEN_OFF = "writtenOff";
    public static volatile SingularAttribute<BookCopy, Book> book;
    public static volatile SingularAttribute<BookCopy, Boolean> writtenOff;
    public static volatile SingularAttribute<BookCopy, Integer> id;
    public static volatile SingularAttribute<BookCopy, String> inventoryNumber;

}