package com.example.lab5_web.library.entity;

import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;

@Generated(value="org.eclipse.persistence.internal.jpa.modelgen.CanonicalModelProcessor", date="2026-12-02T13:32:13", comments="EclipseLink-5.0.2.v20260923-r1676bd166f61db85350f8124c9661db6e75f5e1e")
@StaticMetamodel(AppUser.class)
@SuppressWarnings({"rawtypes", "deprecation"})
public class AppUser_ {

    public static volatile EntityType<AppUser> class_;

    public static final String ID = "id";
    public static final String PASSWORD_HASH = "passwordHash";
    public static final String REGISTERED_AT = "registeredAt";
    public static final String ROLE = "role";
    public static final String USERNAME = "username";
    public static volatile SingularAttribute<AppUser, LocalDateTime> registeredAt;
    public static volatile SingularAttribute<AppUser, Long> id;
    public static volatile SingularAttribute<AppUser, String> passwordHash;
    public static volatile SingularAttribute<AppUser, String> username;
    public static volatile SingularAttribute<AppUser, UserRole> role;

}