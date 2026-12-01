import { Component, inject, input, signal, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { FilmService } from '../film-service';
import { Film } from '../film.model';

@Component({
  selector: 'app-film-form',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './film-form.html',
  styleUrl: './film-form.css'
})
export class FilmForm {
  private filmService = inject(FilmService);
  private router = inject(Router);

  id = input<string>();

  titre = signal<string>('');
  realisateur = signal<string>('');
  genre = signal<string>('');
  dateSortie = signal<string>('');

  isEditMode = signal<boolean>(false);
  erreur = signal<string>('');

  // Éco-conception : on ne charge plus la liste de tous les acteurs,
  // elle n'était jamais affichée dans ce formulaire (requête inutile).
  constructor() {
    effect(() => {
      const filmId = this.id();
      if (filmId) {
        this.isEditMode.set(true);
        this.filmService.getById(Number(filmId)).subscribe({
          next: (film) => {
            this.titre.set(film.titre || '');
            this.realisateur.set(film.realisateur || '');
            this.genre.set(film.genre || '');
            this.dateSortie.set(film.dateSortie);
          },
          error: () => this.erreur.set("Impossible de charger les informations du film.")
        });
      }
    });
  }

  onSubmit() {
    const filmData: Partial<Film> = {
      titre: this.titre(),
      realisateur: this.realisateur(),
      genre: this.genre(),
      dateSortie: this.dateSortie()
    };

    if (this.isEditMode() && this.id()) {
      this.filmService.modifier(Number(this.id()), filmData as Film).subscribe({
        next: () => this.router.navigate(['/films', this.id()]),
        error: (err) => this.erreur.set(err.message)
      });
    } else {
      this.filmService.creer(filmData).subscribe({
        next: () => this.router.navigate(['/films']),
        error: (err) => this.erreur.set(err.message)
      });
    }
  }
}
