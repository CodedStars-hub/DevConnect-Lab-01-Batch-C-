package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer,Long> {


    // ─── Methods Inherited from JpaRepository ────────────────────
    // These are automatically available — no implementation needed:
    //
    // Developer save(Developer developer)        → INSERT or UPDATE
    // Optional<Developer> findById(Long id)      → SELECT WHERE id = ?
    // List<Developer> findAll()                  → SELECT * FROM developers
    // Page<Developer> findAll(Pageable pageable) → paginated SELECT
    // void deleteById(Long id)                   → DELETE WHERE id = ?
    // boolean existsById(Long id)                → SELECT COUNT WHERE id = ?
    // long count()                               → SELECT COUNT(*)
    // void deleteAll()                           → DELETE all rows

    // ─── Derived Query Methods ────────────────────────────────────
    // Spring reads the method NAME and generates SQL automatically.
    // This is called "Query Method Derivation".

    /**
     * Derived query : SELECT * FROM developers WHERE email = ?
     * Spring parses: findBy → WHERE, Email → email column
     * @param email -> Email used to search for a developer
     * @return
     */
    Optional<Developer> findByEmail(String email);


    /**
     * Derived query : SELECT * FROM developers WHERE phone_number = ?
     * Spring parses: findBy → WHERE, Email → phone_number column
     * @param phoneNumber -> Email used to search for a developer
     * @return
     */
    Optional<Developer> findByPhoneNumber(String phoneNumber);


    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Developer> getDeveloperBySkill(@Param("skill") String skill);


}
