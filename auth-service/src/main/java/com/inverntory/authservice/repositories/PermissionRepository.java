package com.inverntory.authservice.repositories;

import com.inverntory.authservice.entities.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

    Optional<Permission> findByName(String name);

    boolean existsByName(String name);

    List<Permission> findByNameIn(Collection<String> names);

    // permissions of one role, by role id
    @Query("""
           SELECT p
           FROM Role r
           JOIN r.permissions p
           WHERE r.id = :roleId
           """)
    List<Permission> findByRoleId(@Param("roleId") UUID roleId);

    // permissions of one role, by role name (e.g. ROLE_ADMIN)
    @Query("""
           SELECT p
           FROM Role r
           JOIN r.permissions p
           WHERE r.name = :roleName
           """)
    List<Permission> findByRoleName(@Param("roleName") String roleName);

    // distinct permission names across several roles, handy for building authorities
    @Query("""
           SELECT DISTINCT p.name
           FROM Role r
           JOIN r.permissions p
           WHERE r.name IN :roleNames
           """)
    Set<String> findPermissionNamesByRoleNames(@Param("roleNames") Collection<String> roleNames);
}
