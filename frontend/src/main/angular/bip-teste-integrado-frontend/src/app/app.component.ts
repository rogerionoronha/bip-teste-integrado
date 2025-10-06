import { Component, OnInit } from '@angular/core';
import { BeneficioService, Beneficio } from './services/beneficio.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit {
  title = 'BIP Teste Integrado - Frontend';
  currentView = 'list';
  selectedBeneficio: Beneficio | null = null;
  beneficios: Beneficio[] = [];
  loading = false;
  error: string | null = null;

  constructor(private beneficioService: BeneficioService) { }

  ngOnInit(): void {
    this.loadBeneficios();
  }

  loadBeneficios(): void {
    this.loading = true;
    this.error = null;
    
    this.beneficioService.getAllBeneficios().subscribe({
      next: (beneficios) => {
        this.beneficios = beneficios;
        this.loading = false;
      },
      error: (error) => {
        this.error = error.message;
        this.loading = false;
      }
    });
  }

  showView(view: string): void {
    this.currentView = view;
    this.selectedBeneficio = null;
    this.error = null;
  }

  editBeneficio(beneficio: Beneficio): void {
    this.selectedBeneficio = beneficio;
    this.currentView = 'form';
  }

  saveBeneficio(beneficio: Beneficio): void {
    this.loading = true;
    
    const operation = beneficio.id 
      ? this.beneficioService.updateBeneficio(beneficio.id, beneficio)
      : this.beneficioService.createBeneficio(beneficio);
    
    operation.subscribe({
      next: () => {
        this.loadBeneficios();
        this.currentView = 'list';
        this.selectedBeneficio = null;
        this.loading = false;
      },
      error: (error) => {
        this.error = error.message;
        this.loading = false;
      }
    });
  }

  transferValue(transferData: {fromId: number, toId: number, amount: number}): void {
    this.loading = true;
    
    this.beneficioService.transferValue(transferData.fromId, transferData.toId, transferData.amount).subscribe({
      next: () => {
        this.loadBeneficios();
        this.currentView = 'list';
        this.loading = false;
      },
      error: (error) => {
        this.error = error.message;
        this.loading = false;
      }
    });
  }

  cancelOperation(): void {
    this.currentView = 'list';
    this.selectedBeneficio = null;
    this.error = null;
  }
}
