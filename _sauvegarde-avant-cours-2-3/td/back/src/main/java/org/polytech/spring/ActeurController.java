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
public class ActeurController {

    private final ActeurService service;

    public ActeurController(ActeurService s) {
        service = s;
    }

    // Éco-conception : liste paginée (?page=0&size=10&sort=nom,asc).
    @GetMapping("/acteurs")
    public PagedModel<ActeurDto> findAll(
            @PageableDefault(size = 20, sort = "nom", direction = Sort.Direction.ASC) Pageable pageable) {
        return new PagedModel<>(service.findAll(pageable));
    }

    @GetMapping("/acteurs/{id}")
    public ActeurDto findActeursById(@PathVariable("id") long id) {
        return service.findById(id);
    }

    @GetMapping ("/acteurs/{id}/films")
    public List<FilmResumeDto> findFilmsByActeurId(@PathVariable("id") long id) {
        return service.findFilmsByActeurId(id);
    }

    // Éco-conception : acteur + films en un seul appel HTTP et une seule requête SQL.
    @GetMapping("/acteurs/{id}/details")
    public ActeurAvecFilmsDto findActeurAvecFilms(@PathVariable("id") long id) {
        return service.findAvecFilms(id);
    }

    @PostMapping("/acteurs") //creation
    public ResponseEntity<ActeurDto> addActeur(@RequestBody ActeurCreationDto body) {
        ActeurDto acteurDto = service.addActeur(body);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(acteurDto.id()).toUri();
        return ResponseEntity.created(uri).body(acteurDto);
    }

    @PutMapping("/acteurs/{id}") //modif
    public ActeurDto updateActeur(@PathVariable("id") long id, @RequestBody ActeurDto body) {
        // Éco-conception : pas de 2e lecture en base après la mise à jour.
        return service.updateActeur(id, body);
    }

    @DeleteMapping("/acteurs/{id}")
    public ResponseEntity<Void> removeActeur(
            @PathVariable("id") long id) {
        service.removeActeur(id);
        return ResponseEntity.noContent().build();
    }
}