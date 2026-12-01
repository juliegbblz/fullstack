import { Service, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { catchError, Observable, throwError } from 'rxjs';
import { Film } from './film.model';
import { Page } from './page.model';

@Service()
export class FilmService {
  private http = inject(HttpClient);
  
  private url = '/api/films';

  // Éco-conception : on ne demande qu'une page de films à la fois
  getPage(page: number, size: number): Observable<Page<Film>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<Page<Film>>(this.url, { params });
  }

  getById(id: number): Observable<Film> {
    return this.http.get<Film>(`${this.url}/${id}`);
  }

  creer(f: Partial<Film>): Observable<Film> {
    return this.http.post<Film>(this.url, f).pipe(
      catchError(this.handleError)
    );
  }

  modifier(id: number, f: Film): Observable<Film> {
    return this.http.put<Film>(`${this.url}/${id}`, f).pipe(
      catchError(this.handleError)
    );
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  associerActeur(filmId: number, acteurId: number): Observable<any> {
    return this.http.post(`${this.url}/${filmId}/acteurs/${acteurId}`, {}).pipe(
      catchError(this.handleError)
    );
  }

  dissocierActeur(filmId: number, acteurId: number): Observable<any> {
    return this.http.delete(`${this.url}/${filmId}/acteurs/${acteurId}`).pipe(
      catchError(this.handleError)
    );
  }

  private handleError(error: any) {
    console.error('Une erreur est survenue sur le serveur :', error);
    return throwError(() => new Error('Erreur lors de la requête au serveur. Veuillez réessayer plus tard.'));
  }

}
