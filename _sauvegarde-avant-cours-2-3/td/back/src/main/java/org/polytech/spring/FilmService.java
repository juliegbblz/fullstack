package org.polytech.spring;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

@Service
public class FilmService {

    private final FilmRepository repository;
    private final ActeurRepository acteurRepository;

    public FilmService(FilmRepository r, ActeurRepository a) {
        this.repository = r;
        this.acteurRepository = a;

    }

    public FilmDto addFilm(FilmCreationDto body){
        Film film = new Film();
        if(body.titre()==null || body.dateSortie()==null || body.realisateur()==null || body.genre()==null)
        {
            throw new FilmCreationException();
        }
        film.setTitre(body.titre());
        film.setDateSortie(body.dateSortie());
        film.setRealisateur(body.realisateur());
        film.setGenre(body.genre());
        repository.save(film);
        return FilmMapper.toDto(film);
    }

    // Éco-conception : transactionnel pour pouvoir renvoyer directement le DTO à jour
    // (le contrôleur ne refait plus un findById derrière -> 1 aller-retour BDD en moins).
    @Transactional
    public FilmDto updateFilm(long id, FilmDto body){
        Film film = repository.findAvecActeursById(id).orElseThrow(FilmNotFoundException::new);
        film.setTitre(body.titre());
        film.setDateSortie(body.dateSortie());
        film.setRealisateur(body.realisateur());
        film.setGenre(body.genre());
        repository.save(film);
        return FilmMapper.toDto(film);
    }

    public void removeFilm(long id){
        Film film = repository.findById(id);
        if (film == null) throw new FilmNotFoundException();
        repository.delete(film);
    }

    // Éco-conception : avant, findAll() chargeait TOUS les films puis, pour chacun,
    // une requête de plus pour ses acteurs (problème N+1). Maintenant : une page
    // de DTO légers (1 requête de données + 1 requête de comptage), sans acteurs.
    // readOnly = true : Hibernate ne garde pas de copie des entités pour le dirty checking.
    @Transactional(readOnly = true)
    public Page<FilmResumeDto> findAll(Pageable pageable){
        return repository.findAllResumes(pageable);
    }

    // Éco-conception : film + acteurs en une seule requête (EntityGraph) au lieu de 2.
    @Transactional(readOnly = true)
    public FilmDto findById(long id){
        Film film = repository.findAvecActeursById(id).orElseThrow(FilmNotFoundException::new);
        return FilmMapper.toDto(film);
    }
    
    @Transactional(readOnly = true)
    public List<ActeurDto> findActeursByFilmId(long id){
        long searchId = ObjectUtils.isEmpty(id) ? 0 : id;
        return repository.findActeursByFilmId(searchId).stream().map(ActeurMapper::toDto).toList();
    }

    @Transactional
    public void addActeurInFilm(long idFilm, long idActeur) {
        Film film = repository.findById(idFilm);
        Acteur acteur = acteurRepository.findById(idActeur);
        if (film == null || acteur == null) throw new FilmNotFoundException();
        film.getActeurs().add(acteur);
        repository.save(film);
    }

    @Transactional
    public void removeActeur(long idFilm, long idActeur) {
        Film film = repository.findById(idFilm);
        Acteur acteur = acteurRepository.findById(idActeur);
        if (film == null || acteur == null) throw new FilmNotFoundException();
        film.getActeurs().remove(acteur);
        repository.save(film);  
    }
}