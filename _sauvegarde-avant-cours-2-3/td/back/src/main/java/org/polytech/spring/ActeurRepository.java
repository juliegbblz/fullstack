package org.polytech.spring;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ActeurRepository extends JpaRepository<Acteur, Long> {

    Acteur findById(long id);

    @Query ("select a from Acteur a join a.films f where f.id = :filmId")
    java.util.List<Acteur> findActeursByFilmId(long filmId);

    // Éco-conception : acteur + films en une seule requête SQL (LEFT JOIN).
    @EntityGraph(attributePaths = "films")
    @Query("select a from Acteur a where a.id = :id")
    Optional<Acteur> findAvecFilmsById(@Param("id") long id);

}
