import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ActeurService } from '../acteur-service';
import { Acteur } from '../acteur.model';

@Component({
  selector: 'app-acteur-list',
  imports: [RouterLink],
  templateUrl: './acteur-list.html',
  styleUrl: './acteur-list.css'
})
export class ActeurList {
  private service = inject(ActeurService);

  // Éco-conception : pagination, on ne charge que TAILLE_PAGE acteurs à la fois
  readonly taillePage = 10;
  page = signal(0);
  totalPages = signal(0);
  acteurs = signal<Acteur[]>([]);
  erreur = signal('');

  constructor() {
    this.chargerPage(0);
  }

  chargerPage(page: number) {
    this.service.getPage(page, this.taillePage).subscribe({
      next: (p) => {
        this.acteurs.set(p.content);
        this.page.set(p.page.number);
        this.totalPages.set(p.page.totalPages);
        this.erreur.set('');
      },
      error: () => this.erreur.set('Impossible de charger les acteurs.')
    });
  }
}
