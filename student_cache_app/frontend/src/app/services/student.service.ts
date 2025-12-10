import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Etudiant {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  motDePasseHache: string;
}

@Injectable({
  providedIn: 'root'
})
export class StudentService {
  // Utilise la configuration d'environnement
  private apiUrl = `${environment.apiUrl}/api/etudiants`;

  constructor(private http: HttpClient) { }

  getStudents(page: number, size: number, search: string = ''): Observable<Etudiant[]> {
    const params = {
      page: page.toString(),
      size: size.toString(),
      ...(search && { search: search }) // Ajoute le paramètre 'search' si non vide
    };
    
    return this.http.get<Etudiant[]>(this.apiUrl, { params });
  }
  
  // Récupère les étudiants avec les headers pour voir le statut du cache
  getStudentsWithHeaders(page: number, size: number, search: string = ''): Observable<HttpResponse<Etudiant[]>> {
    const params = {
      page: page.toString(),
      size: size.toString(),
      ...(search && { search: search }) // Ajoute le paramètre 'search' si non vide
    };
    
    return this.http.get<Etudiant[]>(this.apiUrl, { 
      params,
      observe: 'response' // Pour accéder aux headers
    });
  }
  
  // Simule une modification qui devrait nécessiter une purge du cache
  saveStudent(etudiant: Etudiant): Observable<any> {
    return this.http.post(this.apiUrl, etudiant);
  }
  
  // Méthode pour purger le cache Varnish
  purgeCache(): Observable<any> {
    const headers = new HttpHeaders({ 'X-Cache-Purge': 'true' });
    console.warn("La purge du cache Varnish doit être effectuée par le backend ou un outil d'administration.");
    return new Observable(observer => observer.complete());
  }
}
