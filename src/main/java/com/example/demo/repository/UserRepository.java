package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    // ======== 10 TRUY VẤN TĨNH ========

    Optional<User> findByUsername(String username);

    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)")
    Optional<User> findByEmailIgnoreCase(@Param("email") String email);

    List<User> findByRole(String role);

    List<User> findByAgeGreaterThan(int age);

    List<User> findByActiveTrue();

    List<User> findByCreatedAtAfter(LocalDate date);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") String role);

    @Modifying
    @Query("DELETE FROM User u WHERE u.active = false")
    int deleteInactiveUsers();

    List<User> findByEmailContaining(String domain);

    List<User> findAllByOrderByAgeDesc();


    // ======== 10 TRUY VẤN ĐỘNG ========

    @Query("""
        SELECT u FROM User u
        WHERE (:username IS NULL OR u.username LIKE %:username%)
          AND (:role IS NULL OR u.role = :role)
    """)
    List<User> searchByUsernameAndRole(@Param("username") String username,
                                       @Param("role") String role);

    @Query("""
        SELECT u FROM User u
        WHERE (:email IS NULL OR u.email LIKE %:email%)
          AND (:minAge IS NULL OR u.age >= :minAge)
          AND (:active IS NULL OR u.active = :active)
    """)
    List<User> filterUsers(@Param("email") String email,
                           @Param("minAge") Integer minAge,
                           @Param("active") Boolean active);

    @Query(value = """
        SELECT * FROM users
        WHERE (:keyword IS NULL 
               OR username LIKE %:keyword% 
               OR email LIKE %:keyword%)
    """, nativeQuery = true)
    List<User> searchNative(@Param("keyword") String keyword);

    @Query("""
        SELECT u FROM User u
        WHERE (:start IS NULL OR u.createdAt >= :start)
          AND (:end IS NULL OR u.createdAt <= :end)
    """)
    List<User> findByCreatedAtBetweenDynamic(@Param("start") LocalDate start,
                                             @Param("end") LocalDate end);

    @Query("SELECT u FROM User u WHERE u.role IN :roles")
    List<User> findByRoles(@Param("roles") List<String> roles);

    @Query("""
        SELECT u FROM User u
        WHERE (:role IS NULL OR u.role = :role)
    """)
    Page<User> findByRoleDynamic(@Param("role") String role, Pageable pageable);

    @Modifying
    @Query("""
        UPDATE User u SET u.active = :active
        WHERE (:role IS NULL OR u.role = :role)
    """)
    int updateActiveByRole(@Param("role") String role, @Param("active") boolean active);

    @Query("""
        SELECT COUNT(u) FROM User u
        WHERE (:minAge IS NULL OR u.age >= :minAge)
          AND (:active IS NULL OR u.active = :active)
    """)
    long countDynamic(@Param("minAge") Integer minAge, @Param("active") Boolean active);
}
