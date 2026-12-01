package org.polytech.spring;

import java.util.List;

/**
 * Éco-conception : un acteur avec sa filmographie en une seule réponse
 * (au lieu de deux appels HTTP GET /acteurs/{id} + GET /acteurs/{id}/films).
 */
public record ActeurAvecFilmsDto(
    Long id,
    String nom,
    List<FilmResumeDto> films
) {}
