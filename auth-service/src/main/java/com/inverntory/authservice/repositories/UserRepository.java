package com.inverntory.authservice.repositories;

import com.inverntory.authservice.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

    @Query("""
    select distinct u
    from User u
    left join fetch u.roles r
    left join fetch r.permissions
    where u.username = :username
    """)
    Optional<User> findByUsernameWithRolesAndPermissions(@Param("username") String username);

    Optional<User> findByUsername(String username);
}