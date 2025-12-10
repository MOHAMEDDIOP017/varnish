import { Component, OnInit } from '@angular/core';
import { StudentService, Etudiant } from './services/student.service';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule } from '@angular/forms';   // 👈 AJOUT IMPORTANT

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, HttpClientModule, FormsModule],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  title = 'Gestion du Cache Varnish';
  etudiants: Etudiant[] = [];
  page = 0;
  size = 100;
  cacheStatus: string = 'En attente...';
  requestTime: number = 0;
  searchQuery: string = '';

  constructor(private studentService: StudentService) { }

  ngOnInit(): void {
    this.loadStudents();
  }

  loadStudents(resetPage: boolean = false): void {
    if (resetPage) {
      this.page = 0;
    }
    const startTime = performance.now();
    this.cacheStatus = 'Chargement...';

    this.studentService.getStudentsWithHeaders(this.page, this.size, this.searchQuery).subscribe({
      next: (response) => {
        this.etudiants = response.body || [];
        const endTime = performance.now();
        this.requestTime = Math.round(endTime - startTime);

        const xCache = response.headers.get('X-Cache');

        if (xCache) {
          this.cacheStatus = xCache;
        } else {
          if (this.requestTime < 100) {
            this.cacheStatus = 'HIT (Réponse rapide)';
          } else {
            this.cacheStatus = 'MISS (Appel au Backend)';
          }
        }
      },
      error: (err) => {
        this.cacheStatus = `Erreur: ${err.status} - ${err.message}`;
        this.etudiants = [];
      }
    });
  }

  nextPage(): void {
    this.page++;
    this.loadStudents();
  }

  prevPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadStudents();
    }
  }

  simulateModification(): void {
    const newStudent: Etudiant = {
      id: 0,
      nom: 'Nouveau',
      prenom: 'Étudiant',
      email: `new${Date.now()}@univ.fr`,
      motDePasseHache: 'NEW_HASH_' + Date.now()
    };

    this.studentService.saveStudent(newStudent).subscribe({
      next: () => {
        alert("Modification effectuée...");
        this.loadStudents();
      },
      error: (err) => {
        alert(`Erreur lors de l'ajout: ${err.message}`);
      }
    });
  }
}
