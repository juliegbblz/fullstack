package org.polytech.spring;

import java.time.LocalDate;

/**
 * Éco-conception : DTO léger pour les listes de films.
 * Il ne contient pas la liste des acteurs : la liste des films n'en a pas besoin,
 * on évite donc de les charger en base et de les envoyer sur le réseau.
 */
public record FilmResumeDto(
    Long id,
    String titre,
    String realisateur,
    LocalDate dateSortie,
    Genre genre
) {}
