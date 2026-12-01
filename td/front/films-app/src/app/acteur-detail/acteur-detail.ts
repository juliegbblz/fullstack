import { Component, input, computed, inject, signal, effect } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ActeurService } from '../acteur-service';
import { FilmCard } from '../film-card/film-card';
import { Film } from '../film.model';

@Component({
  selector: 'app-acteur-detail',
  imports: [RouterLink, FilmCard],
  styleUrl: './acteur-detail.css',
  templateUrl: './acteur-detail.html',
})
export class ActeurDetail {
  id = input.required<string>();
  acteurId = computed(() => Number(this.id()));

  private service = inject(ActeurService);
  
  films = signal<Film[]>([]);
  acteurNom = signal<string>('Acteur');
  erreur = signal<string>('');

  constructor() {
    // Éco-conception : un seul appel HTTP (/acteurs/{id}/details)
    // au lieu de deux (getById + getFilmsByActeurId).
    effect(() => {
      this.service.getDetails(this.acteurId()).subscribe({
        next: (a) => {
          this.acteurNom.set(a.nom);
          this.films.set(a.films ?? []);
          this.erreur.set('');
        },
        error: (e) => {
          this.erreur.set(e.status === 404 ? "Acteur introuvable" : "Erreur serveur");
        }
      });
    });
  }
}
