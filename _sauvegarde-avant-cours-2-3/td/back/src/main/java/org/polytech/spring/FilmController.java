package org.polytech.spring;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;


@RestController
public class FilmController {

    private final FilmService service;

    public FilmController(FilmService s) {
        service = s;
    }

    // Éco-conception : liste paginée (?page=0&size=10&sort=titre,asc) de DTO légers.
    // Réponse : { "content": [...], "page": { size, number, totalElements, totalPages } }
    @GetMapping ("/films")
    public PagedModel<FilmResumeDto> findAll(
            @PageableDefault(size = 20, sort = "titre", direction = Sort.Direction.ASC) Pageable pageable) {
        return new PagedModel<>(service.findAll(pageable));
    }
    
    @PostMapping("/films")
    public ResponseEntity<FilmDto> addFilm(@RequestBody FilmCreationDto body) {
        FilmDto film = service.addFilm(body);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(film.id()).toUri();
        return ResponseEntity.created(uri).body(film);
    }

    @PutMapping("/films/{id}")
    public FilmDto updateFilm(@PathVariable ("id") long id, @RequestBody FilmDto body) {
        // Éco-conception : on renvoie directement le résultat de la mise à jour
        // (avant : updateFilm puis un 2e findById = requêtes en double).
        return service.updateFilm(id, body);
    }

    @DeleteMapping("/films/{id}")
    public ResponseEntity<Void> removeFilm(@PathVariable("id") long id) {
        service.removeFilm(id);
        return ResponseEntity.noContent().build();
    }

    //TD2

    @GetMapping("/films/{id}")
    public FilmDto findById(@PathVariable("id") long id) {
        return service.findById(id);
    }

    @GetMapping("/films/{id}/acteurs")
    public List<ActeurDto> findActeursByFilmId(@PathVariable("id") long id) {
        return service.findActeursByFilmId(id);
    }

    @PostMapping("/films/{id}/acteurs/{acteurId}")
    public ResponseEntity<Void> addActeurInFilm(
            @PathVariable("id") long id,
            @PathVariable("acteurId") long acteurId) {
        service.addActeurInFilm(id, acteurId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/films/{id}/acteurs/{acteurId}")
    public ResponseEntity<Void> removeActeur(
            @PathVariable("id") long id,
            @PathVariable("acteurId") long acteurId) {
        service.removeActeur(id, acteurId);
        return ResponseEntity.noContent().build();
    }
}