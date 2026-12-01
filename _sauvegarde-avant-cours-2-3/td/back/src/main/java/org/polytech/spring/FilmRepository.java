package org.polytech.spring;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository 
public interface FilmRepository extends JpaRepository<Film,Long>{

    Film findById(long id);

    List<Film> findAll();

    List<Film> findByActeursId(Long acteurId);

    @Query("select f from Film f join f.acteurs a where a.id = :acteurId")
    List<Film> findFilmsByActeurId(@Param("acteurId") Long acteurId);

    @Query("select a from Acteur a join a.films f where f.id = :filmId")
    List<Acteur> findActeursByFilmId(@Param("filmId") Long filmId);

    // Éco-conception : liste paginée + projection directe vers le DTO léger.
    // Hibernate ne SELECTionne que les 5 colonnes utiles, ne crée pas d'entités
    // et ne touche jamais à la table film_acteur : plus de N+1.
    @Query(value = "select new org.polytech.spring.FilmResumeDto(f.id, f.titre, f.realisateur, f.dateSortie, f.genre) from Film f",
           countQuery = "select count(f) from Film f")
    Page<FilmResumeDto> findAllResumes(Pageable pageable);

    // Éco-conception : le détail d'un film charge ses acteurs dans la MÊME requête
    // (LEFT JOIN généré par l'EntityGraph) au lieu d'une 2e requête paresseuse.
    @EntityGraph(attributePaths = "acteurs")
    @Query("select f from Film f where f.id = :id")
    Optional<Film> findAvecActeursById(@Param("id") long id);

    // Éco-conception : films d'un acteur sous forme de DTO léger, en une requête.
    @Query("select new org.polytech.spring.FilmResumeDto(f.id, f.titre, f.realisateur, f.dateSortie, f.genre) "
         + "from Film f join f.acteurs a where a.id = :acteurId")
    List<FilmResumeDto> findResumesByActeurId(@Param("acteurId") long acteurId);

}
