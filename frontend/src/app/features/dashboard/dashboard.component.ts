import { Component, OnInit, AfterViewInit } from '@angular/core';
import { CommonModule }                           from '@angular/common';
import { Router }                                 from '@angular/router';
import { MatIconModule }                          from '@angular/material/icon';
import { PermissionService }                      from '../../core/services/permission.service';
import { Chart, registerables }                   from 'chart.js';
import { FormateurService } from '../formateur/formateur.service';
import { FormateurInterneService } from '../formateurinterne/formateurinterne.service';
import { FormateurExterneService } from '../formateurexterne/formateurexterne.service';
import { EtudiantService } from '../etudiant/etudiant.service';
import { FormationService } from '../formation/formation.service';
import { SessionService } from '../session/session.service';
import { SalleService } from '../salle/salle.service';
import { BatimentService } from '../batiment/batiment.service';
import { DepartementService } from '../departement/departement.service';
import { CategorieService } from '../categorie/categorie.service';
import { InscriptionService } from '../inscription/inscription.service';
import { EvaluationService } from '../evaluation/evaluation.service';
import { CertificatService } from '../certificat/certificat.service';
import { PaiementService } from '../paiement/paiement.service';
import { FactureService } from '../facture/facture.service';

Chart.register(...registerables);

interface SubStat     { label: string; value: number; color: string; }
interface StatCard    { entity: string; label: string; icon: string; count: number; route: string; color: string; subStats: SubStat[]; }
interface EnumValStat { label: string; count: number; color: string; bg: string; percent: number; }
interface EnumSection { title: string; chartId: string; stats: EnumValStat[]; total: number; }

@Component({
  selector:    'app-dashboard',
  standalone:  true,
  imports:     [CommonModule, MatIconModule],
  templateUrl: './dashboard.component.html',
  styleUrl:    './dashboard.component.css'
})
export class DashboardComponent implements OnInit, AfterViewInit {

  username = localStorage.getItem('username') ?? '';
  role     = localStorage.getItem('role')     ?? '';

  formateurCount = 0;
  formateurActiveCount   = 0;
  formateurInactiveCount = 0;
  formateurinterneCount = 0;
  formateurinterneActiveCount   = 0;
  formateurinterneInactiveCount = 0;
  formateurexterneCount = 0;
  formateurexterneActiveCount   = 0;
  formateurexterneInactiveCount = 0;
  etudiantCount = 0;
  etudiantActiveCount   = 0;
  etudiantInactiveCount = 0;
  formationCount = 0;
  sessionCount = 0;
  salleCount = 0;
  batimentCount = 0;
  departementCount = 0;
  categorieCount = 0;
  inscriptionCount = 0;
  evaluationCount = 0;
  certificatCount = 0;
  paiementCount = 0;
  factureCount = 0;

  allCards:     StatCard[]    = [];
  visibleCards: StatCard[]    = [];
  enumSections: EnumSection[] = [];

  private readonly enumPalette = [
    { color: '#3B82F6', bg: '#EFF6FF' },
    { color: '#10B981', bg: '#ECFDF5' },
    { color: '#F59E0B', bg: '#FFFBEB' },
    { color: '#EF4444', bg: '#FEF2F2' },
    { color: '#8B5CF6', bg: '#F5F3FF' },
    { color: '#EC4899', bg: '#FDF2F8' },
    { color: '#14B8A6', bg: '#F0FDFA' },
    { color: '#F97316', bg: '#FFF7ED' },
    { color: '#6366F1', bg: '#EEF2FF' },
    { color: '#84CC16', bg: '#F7FEE7' },
  ];

  private chartInstances = new Map<string, Chart>();

  constructor(
    private readonly router:            Router,
    readonly         permissionService: PermissionService,
    private readonly formateurService: FormateurService,
    private readonly formateurinterneService: FormateurInterneService,
    private readonly formateurexterneService: FormateurExterneService,
    private readonly etudiantService: EtudiantService,
    private readonly formationService: FormationService,
    private readonly sessionService: SessionService,
    private readonly salleService: SalleService,
    private readonly batimentService: BatimentService,
    private readonly departementService: DepartementService,
    private readonly categorieService: CategorieService,
    private readonly inscriptionService: InscriptionService,
    private readonly evaluationService: EvaluationService,
    private readonly certificatService: CertificatService,
    private readonly paiementService: PaiementService,
    private readonly factureService: FactureService
  ) {}

  ngOnInit(): void {
    let loaded = 0;
    const total: number = 15;
    const done = () => { if (++loaded >= total) this.buildCards(); };

    this.buildCards();

    // ─── Formateur ───
    if (this.permissionService.can('Formateur', 'GET')) {
      this.formateurService.count().subscribe({
        next: n => {
          this.formateurCount = n;
          if (this.permissionService.isAdmin()) {
            this.formateurService.findAll().subscribe({
              next: (list: any[]) => {
                this.formateurActiveCount   = list.filter((u: any) => u.enabled !== false).length;
                this.formateurInactiveCount = list.filter((u: any) => u.enabled === false).length;
                done();
              },
              error: () => done()
            });
          } else {
            done();
          }
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── FormateurInterne ───
    if (this.permissionService.can('FormateurInterne', 'GET')) {
      this.formateurinterneService.count().subscribe({
        next: n => {
          this.formateurinterneCount = n;
          if (this.permissionService.isAdmin()) {
            this.formateurinterneService.findAll().subscribe({
              next: (list: any[]) => {
                this.formateurinterneActiveCount   = list.filter((u: any) => u.enabled !== false).length;
                this.formateurinterneInactiveCount = list.filter((u: any) => u.enabled === false).length;
                done();
              },
              error: () => done()
            });
          } else {
            done();
          }
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── FormateurExterne ───
    if (this.permissionService.can('FormateurExterne', 'GET')) {
      this.formateurexterneService.count().subscribe({
        next: n => {
          this.formateurexterneCount = n;
          if (this.permissionService.isAdmin()) {
            this.formateurexterneService.findAll().subscribe({
              next: (list: any[]) => {
                this.formateurexterneActiveCount   = list.filter((u: any) => u.enabled !== false).length;
                this.formateurexterneInactiveCount = list.filter((u: any) => u.enabled === false).length;
                done();
              },
              error: () => done()
            });
          } else {
            done();
          }
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── Etudiant ───
    if (this.permissionService.can('Etudiant', 'GET')) {
      this.etudiantService.count().subscribe({
        next: n => {
          this.etudiantCount = n;
          if (this.permissionService.isAdmin()) {
            this.etudiantService.findAll().subscribe({
              next: (list: any[]) => {
                this.etudiantActiveCount   = list.filter((u: any) => u.enabled !== false).length;
                this.etudiantInactiveCount = list.filter((u: any) => u.enabled === false).length;
                done();
              },
              error: () => done()
            });
          } else {
            done();
          }
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── Formation ───
    if (this.permissionService.can('Formation', 'GET')) {
      this.formationService.count().subscribe({
        next: n => {
          this.formationCount = n;
          done();
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── Session ───
    if (this.permissionService.can('Session', 'GET')) {
      this.sessionService.count().subscribe({
        next: n => {
          this.sessionCount = n;
          done();
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── Salle ───
    if (this.permissionService.can('Salle', 'GET')) {
      this.salleService.count().subscribe({
        next: n => {
          this.salleCount = n;
          done();
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── Batiment ───
    if (this.permissionService.can('Batiment', 'GET')) {
      this.batimentService.count().subscribe({
        next: n => {
          this.batimentCount = n;
          done();
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── Departement ───
    if (this.permissionService.can('Departement', 'GET')) {
      this.departementService.count().subscribe({
        next: n => {
          this.departementCount = n;
          done();
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── Categorie ───
    if (this.permissionService.can('Categorie', 'GET')) {
      this.categorieService.count().subscribe({
        next: n => {
          this.categorieCount = n;
          done();
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── Inscription ───
    if (this.permissionService.can('Inscription', 'GET')) {
      this.inscriptionService.count().subscribe({
        next: n => {
          this.inscriptionCount = n;
          done();
        },
        error: () => done()
      });
      this.inscriptionService.statsByStatut().subscribe({
        next: data => {
          this.addEnumSection('Inscriptions par statut', data, 'inscription-statut');
          this.initChart('inscription-statut', 'Inscriptions par statut', data);
        },
        error: () => {}
      });
    } else {
      done();
    }

    // ─── Evaluation ───
    if (this.permissionService.can('Evaluation', 'GET')) {
      this.evaluationService.count().subscribe({
        next: n => {
          this.evaluationCount = n;
          done();
        },
        error: () => done()
      });
    } else {
      done();
    }

    // ─── Certificat ───
    if (this.permissionService.can('Certificat', 'GET')) {
      this.certificatService.count().subscribe({
        next: n => {
          this.certificatCount = n;
          done();
        },
        error: () => done()
      });
      this.certificatService.statsByMention().subscribe({
        next: data => {
          this.addEnumSection('Certificats par mention', data, 'certificat-mention');
          this.initChart('certificat-mention', 'Certificats par mention', data);
        },
        error: () => {}
      });
    } else {
      done();
    }

    // ─── Paiement ───
    if (this.permissionService.can('Paiement', 'GET')) {
      this.paiementService.count().subscribe({
        next: n => {
          this.paiementCount = n;
          done();
        },
        error: () => done()
      });
      this.paiementService.statsByModePaiement().subscribe({
        next: data => {
          this.addEnumSection('Paiements par modePaiement', data, 'paiement-modePaiement');
          this.initChart('paiement-modePaiement', 'Paiements par modePaiement', data);
        },
        error: () => {}
      });
    } else {
      done();
    }

    // ─── Facture ───
    if (this.permissionService.can('Facture', 'GET')) {
      this.factureService.count().subscribe({
        next: n => {
          this.factureCount = n;
          done();
        },
        error: () => done()
      });
      this.factureService.statsByStatut().subscribe({
        next: data => {
          this.addEnumSection('Factures par statut', data, 'facture-statut');
          this.initChart('facture-statut', 'Factures par statut', data);
        },
        error: () => {}
      });
    } else {
      done();
    }

  }

  ngAfterViewInit(): void {}

  buildCards(): void {
    this.allCards = [
    {
      entity:   'Formateur',
      label:    'Formateurs',
      icon:     'person',
      count:    this.formateurCount,
      route:    '/formateur',
      color:    '#023773',
      subStats: [
        { label: 'Actifs',   value: this.formateurActiveCount,   color: '#22C55E' },
        { label: 'Inactifs', value: this.formateurInactiveCount, color: '#EF4444' }
      ]
    },
    {
      entity:   'FormateurInterne',
      label:    'FormateurInternes',
      icon:     'person',
      count:    this.formateurinterneCount,
      route:    '/formateurinterne',
      color:    '#023773',
      subStats: [
        { label: 'Actifs',   value: this.formateurinterneActiveCount,   color: '#22C55E' },
        { label: 'Inactifs', value: this.formateurinterneInactiveCount, color: '#EF4444' }
      ]
    },
    {
      entity:   'FormateurExterne',
      label:    'FormateurExternes',
      icon:     'person',
      count:    this.formateurexterneCount,
      route:    '/formateurexterne',
      color:    '#023773',
      subStats: [
        { label: 'Actifs',   value: this.formateurexterneActiveCount,   color: '#22C55E' },
        { label: 'Inactifs', value: this.formateurexterneInactiveCount, color: '#EF4444' }
      ]
    },
    {
      entity:   'Etudiant',
      label:    'Etudiants',
      icon:     'person',
      count:    this.etudiantCount,
      route:    '/etudiant',
      color:    '#023773',
      subStats: [
        { label: 'Actifs',   value: this.etudiantActiveCount,   color: '#22C55E' },
        { label: 'Inactifs', value: this.etudiantInactiveCount, color: '#EF4444' }
      ]
    },
    {
      entity:   'Formation',
      label:    'Formations',
      icon:     'article',
      count:    this.formationCount,
      route:    '/formation',
      color:    '#64748B',
      subStats: []
    },
    {
      entity:   'Session',
      label:    'Sessions',
      icon:     'event',
      count:    this.sessionCount,
      route:    '/session',
      color:    '#7C3AED',
      subStats: []
    },
    {
      entity:   'Salle',
      label:    'Salles',
      icon:     'layers',
      count:    this.salleCount,
      route:    '/salle',
      color:    '#64748B',
      subStats: []
    },
    {
      entity:   'Batiment',
      label:    'Batiments',
      icon:     'location_on',
      count:    this.batimentCount,
      route:    '/batiment',
      color:    '#F59E0B',
      subStats: []
    },
    {
      entity:   'Departement',
      label:    'Departements',
      icon:     'payments',
      count:    this.departementCount,
      route:    '/departement',
      color:    '#0284C7',
      subStats: []
    },
    {
      entity:   'Categorie',
      label:    'Categories',
      icon:     'article',
      count:    this.categorieCount,
      route:    '/categorie',
      color:    '#0284C7',
      subStats: []
    },
    {
      entity:   'Inscription',
      label:    'Inscriptions',
      icon:     'assignment_turned_in',
      count:    this.inscriptionCount,
      route:    '/inscription',
      color:    '#7C3AED',
      subStats: []
    },
    {
      entity:   'Evaluation',
      label:    'Evaluations',
      icon:     'grade',
      count:    this.evaluationCount,
      route:    '/evaluation',
      color:    '#DB2777',
      subStats: []
    },
    {
      entity:   'Certificat',
      label:    'Certificats',
      icon:     'event_note',
      count:    this.certificatCount,
      route:    '/certificat',
      color:    '#7C3AED',
      subStats: []
    },
    {
      entity:   'Paiement',
      label:    'Paiements',
      icon:     'payments',
      count:    this.paiementCount,
      route:    '/paiement',
      color:    '#059669',
      subStats: []
    },
    {
      entity:   'Facture',
      label:    'Factures',
      icon:     'payments',
      count:    this.factureCount,
      route:    '/facture',
      color:    '#059669',
      subStats: []
    },
    ];
    this.visibleCards = this.allCards.filter(c =>
      this.permissionService.can(c.entity, 'GET')
    );
  }

  addEnumSection(title: string, data: {[key: string]: number}, chartId: string): void {
    const total = Object.values(data).reduce((a, b) => a + b, 0);
    const stats: EnumValStat[] = Object.entries(data).map(([key, val], i) => ({
      label:   key,
      count:   val as number,
      color:   this.enumPalette[i % this.enumPalette.length].color,
      bg:      this.enumPalette[i % this.enumPalette.length].bg,
      percent: total > 0 ? Math.round(((val as number) / total) * 100) : 0,
    }));
    const idx     = this.enumSections.findIndex(s => s.chartId === chartId);
    const section: EnumSection = { title, chartId, stats, total };
    if (idx >= 0) { this.enumSections[idx] = section; }
    else          { this.enumSections.push(section); }
  }

  initChart(id: string, label: string, data: {[key: string]: number}): void {
    setTimeout(() => {
      const canvas = document.getElementById('chart-' + id) as HTMLCanvasElement;
      if (!canvas) return;
      const existing = this.chartInstances.get(id);
      if (existing) existing.destroy();
      const labels = Object.keys(data);
      const values = Object.values(data);
      const bgCols = this.enumPalette.map(p => p.color);
      const chart  = new Chart(canvas, {
        type: 'bar',
        data: {
          labels,
          datasets: [{
            label,
            data:            values,
            backgroundColor: labels.map((_, i) => bgCols[i % bgCols.length]),
            borderColor:     labels.map((_, i) => bgCols[i % bgCols.length]),
            borderWidth:     0,
            borderRadius:    10,
            borderSkipped:   false,
          }]
        },
        options: {
          responsive: true, maintainAspectRatio: false,
          plugins: {
            legend: { display: false },
            tooltip: {
              backgroundColor: 'rgba(15,23,42,0.92)',
              titleColor: '#fff', bodyColor: '#CBD5E1',
              padding: 12, cornerRadius: 8,
              callbacks: { label: ctx => ` ${ctx.parsed.y} enregistrement(s)` }
            }
          },
          scales: {
            x: { grid: { display: false },
                 ticks: { color: '#64748B', font: { size: 12 } } },
            y: { beginAtZero: true, grid: { color: '#F1F5F9' },
                 ticks: { precision: 0, color: '#94A3B8', font: { size: 11 } } }
          }
        }
      });
      this.chartInstances.set(id, chart);
    }, 200);
  }

  navigate(route: string): void { this.router.navigate([route]); }

  getGreeting(): string {
    const h = new Date().getHours();
    if (h < 12) return 'Bonjour';
    if (h < 18) return 'Bon après-midi';
    return 'Bonsoir';
  }
}
