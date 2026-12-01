import { Component, input, computed, inject, signal, effect } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FilmService } from '../film-service';
import { ActeurService } from '../acteur-service';
import { Film } from '../film.model';
import { Acteur } from '../acteur.model';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-film-detail',
  imports: [RouterLink, FormsModule, DatePipe],
  templateUrl: './film-detail.html',
  styleUrl: './film-detail.css'
})
export class FilmDetail {
  id = input.required<string>();
  
  filmId = computed(() => Number(this.id()));

  private service = inject(FilmService);
  private acteurService = inject(ActeurService);
  film = signal<Film | undefined>(undefined);
  erreur = signal<string>('');
  acteurSelectionne = signal<number | null>(null);
  tousLesActeurs = signal<Acteur[]>([]);

  constructor() {
    // Éco-conception : la liste des acteurs (pour le menu déroulant) est chargée
    // une seule fois, en dehors de l'effect, donc pas rechargée à chaque changement de film.
    // Le back est paginé : on demande une page de 100 (maximum autorisé).
    this.acteurService.getPage(0, 100).subscribe({
      next: (p) => this.tousLesActeurs.set(p.content),
      error: (err) => console.error("Erreur chargement acteurs :", err)
    });

    effect(() => {
      this.service.getById(this.filmId()).subscribe({
        next: (f) => {
          this.film.set(f);
          this.erreur.set('');
        },
        error: (e) => {
          this.erreur.set(e.status === 404 ? "Film introuvable" : "Erreur serveur");
        }
      });
    });
  }

  associer() {
    const id = this.acteurSelectionne();
    if (!id) return;
    const acteur = this.tousLesActeurs().find(a => a.id === id);
    
    this.service.associerActeur(this.filmId(), id).subscribe({
      next: () => {
        // Éco-conception : on ajoute l'acteur au casting en mémoire
        // au lieu de recharger tout le film depuis le serveur.
        if (acteur) {
          this.film.update(f => {
            if (!f) return f;
            const casting = f.acteurs ?? [];
            if (casting.some(a => a.id === id)) return f;
            return { ...f, acteurs: [...casting, acteur] };
          });
        }
        this.acteurSelectionne.set(null);
        this.erreur.set('');
      },
      error: () => this.erreur.set("Association impossible")
    });
  }

  dissocier(acteurId: number) {
    this.service.dissocierActeur(this.filmId(), acteurId).subscribe({
      next: () => {
        // Éco-conception : on retire l'acteur du casting en mémoire
        // au lieu de recharger tout le film depuis le serveur.
        this.film.update(f => f ? { ...f, acteurs: (f.acteurs ?? []).filter(a => a.id !== acteurId) } : f);
        this.erreur.set('');
      },
      error: () => this.erreur.set("Dissociation impossible")
    });
  }
}
