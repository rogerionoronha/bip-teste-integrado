import { Component, OnInit } from '@angular/core';
import { BeneficioService, Beneficio } from '../../services/beneficio.service';

@Component({
  selector: 'app-beneficio-list',
  templateUrl: './beneficio-list.component.html',
  styleUrls: ['./beneficio-list.component.scss']
})
export class BeneficioListComponent implements OnInit {
  beneficios: Beneficio[] = [];
  loading = false;
  error: string | null = null;
  selectedBeneficio: Beneficio | null = null;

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

  selectBeneficio(beneficio: Beneficio): void {
    this.selectedBeneficio = beneficio;
  }

  deleteBeneficio(id: number): void {
    if (confirm('Tem certeza que deseja deletar este benefício?')) {
      this.beneficioService.deleteBeneficio(id).subscribe({
        next: () => {
          this.loadBeneficios();
          this.selectedBeneficio = null;
        },
        error: (error) => {
          this.error = error.message;
        }
      });
    }
  }

  formatCurrency(value: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(value);
  }

  getStatusClass(ativo: boolean): string {
    return ativo ? 'status-ativo' : 'status-inativo';
  }

  getStatusText(ativo: boolean): string {
    return ativo ? 'Ativo' : 'Inativo';
  }
}
