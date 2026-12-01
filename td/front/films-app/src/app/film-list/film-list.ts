import { Component, inject, signal } from '@angular/core';
import { FilmService } from '../film-service';
import { FilmCard } from '../film-card/film-card';
import { Film } from '../film.model';

@Component({
  selector: 'app-film-list',
  imports: [FilmCard],
  templateUrl: './film-list.html',
  styleUrl: './film-list.css'
})
export class FilmList {
  private service = inject(FilmService);

  // Éco-conception : pagination, on ne charge que TAILLE_PAGE films à la fois
  readonly taillePage = 10;
  page = signal(0);
  totalPages = signal(0);
  films = signal<Film[]>([]);
  erreur = signal('');

  constructor() {
    this.chargerPage(0);
  }

  chargerPage(page: number) {
    this.service.getPage(page, this.taillePage).subscribe({
      next: (p) => {
        this.films.set(p.content);
        this.page.set(p.page.number);
        this.totalPages.set(p.page.totalPages);
        this.erreur.set('');
      },
      error: () => this.erreur.set('Impossible de charger les films.')
    });
  }

  onSupprimer(film: Film) {
    if (confirm(`Voulez-vous vraiment supprimer le film "${film.titre}" ?`)) {
      this.service.supprimer(film.id).subscribe({
        next: () => {
          // Éco-conception : on retire le film de la liste en mémoire
          // au lieu de recharger toute la liste depuis le serveur.
          this.films.update(liste => liste.filter(f => f.id !== film.id));
          // Si la page devient vide, on recule d'une page (seul cas où on rappelle le serveur)
          if (this.films().length === 0 && this.page() > 0) {
            this.chargerPage(this.page() - 1);
          }
        },
        error: (err) => {
          console.error("Erreur lors de la suppression", err);
          alert("Impossible de supprimer ce film.");
        }
      });
    }
  }
}
