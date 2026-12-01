import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Acteur } from './acteur.model';
import { Page } from './page.model';

@Injectable({ providedIn: 'root' })
export class ActeurService {
  private http = inject(HttpClient);
  private url = '/api/acteurs';

  // Éco-conception : on ne demande qu'une page d'acteurs à la fois
  getPage(page: number, size: number): Observable<Page<Acteur>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<Acteur>>(this.url, { params });
  }

  // Un seul appel qui renvoie l'acteur et sa filmographie (au lieu de 2 appels)
  getDetails(id: number): Observable<Acteur> {
    return this.http.get<Acteur>(`${this.url}/${id}/details`);
  }
}
