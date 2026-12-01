package org.polytech.spring;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActeurService {

    private final ActeurRepository repository;

    public ActeurService(ActeurRepository r) {
        this.repository = r;
    }

    // Éco-conception : pagination, on ne renvoie plus toute la table d'un coup.
    @Transactional(readOnly = true)
    public Page<ActeurDto> findAll(Pageable pageable){
        return repository.findAll(pageable).map(ActeurMapper::toDto);
    }

    @Transactional(readOnly = true)
    public ActeurDto findById(long id){
        Acteur acteur = repository.findById(id);
        if (acteur == null) throw new ActeurNotFoundException();
        return ActeurMapper.toDto(acteur);
    }

    public ActeurDto addActeur(ActeurCreationDto body) {
        Acteur acteur = new Acteur();
        if (body.nom() == null || body.nom().isBlank()) {
            throw new ActeurCreationException();
        }
        acteur.setNom(body.nom());
        repository.save(acteur);
        return ActeurMapper.toDto(acteur);
    }

    public ActeurDto updateActeur(long id, ActeurDto body) {
        Acteur acteur = repository.findById(id);
        if (acteur == null) throw new ActeurNotFoundException();
        acteur.setNom(body.nom());
        repository.save(acteur);
        return ActeurMapper.toDto(acteur);
    }

    @Transactional 
    public void removeActeur(long id) {
        Acteur acteur = repository.findById(id);
        if (acteur == null) throw new ActeurNotFoundException();
        for (Film film : acteur.getFilms()) {
            film.getActeurs().remove(acteur);
        }
        repository.delete(acteur);
    }

    // Éco-conception : acteur + filmographie en une seule requête SQL et une seule
    // réponse HTTP (remplace les 2 appels du front sur la page détail acteur).
    @Transactional(readOnly = true)
    public ActeurAvecFilmsDto findAvecFilms(long acteurId) {
        Acteur acteur = repository.findAvecFilmsById(acteurId).orElseThrow(ActeurNotFoundException::new);
        return new ActeurAvecFilmsDto(
            acteur.getId(),
            acteur.getNom(),
            acteur.getFilms().stream().map(FilmMapper::toResume).toList()
        );
    }
}
