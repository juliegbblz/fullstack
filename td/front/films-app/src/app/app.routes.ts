import { Routes } from '@angular/router';

// Éco-conception (cours 2, checklist « réduire le code inutile ») : chaque écran
// est chargé à la demande (lazy loading). Au démarrage, le navigateur ne
// télécharge que le code de l'écran affiché, pas celui de toute l'appli.
export const routes: Routes = [

  { path: 'films', loadComponent: () => import('./film-list/film-list').then(m => m.FilmList) },
  { path: 'films/nouveau', loadComponent: () => import('./film-form/film-form').then(m => m.FilmForm) },
  // Sobriété fonctionnelle : une seule route d'édition (avant, /modifier et /editer faisaient la même chose).
  { path: 'films/:id/modifier', loadComponent: () => import('./film-form/film-form').then(m => m.FilmForm) },
  { path: 'films/:id', loadComponent: () => import('./film-detail/film-detail').then(m => m.FilmDetail) },

  { path: 'acteurs', loadComponent: () => import('./acteur-list/acteur-list').then(m => m.ActeurList) },
  { path: 'acteurs/:id', loadComponent: () => import('./acteur-detail/acteur-detail').then(m => m.ActeurDetail) },

  { path: '', redirectTo: 'films', pathMatch: 'full' },

  // Avant : redirection vers une route "NotFound" qui n'existait pas.
  { path: '**', redirectTo: 'films' }
];
