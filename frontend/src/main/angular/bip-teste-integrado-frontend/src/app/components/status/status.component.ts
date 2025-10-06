import { Component, OnInit } from '@angular/core';
import { BeneficioService, StatusResponse } from '../../services/beneficio.service';

@Component({
  selector: 'app-status',
  templateUrl: './status.component.html',
  styleUrls: ['./status.component.scss']
})
export class StatusComponent implements OnInit {
  status: StatusResponse | null = null;
  loading = false;
  error: string | null = null;

  constructor(private beneficioService: BeneficioService) { }

  ngOnInit(): void {
    this.checkStatus();
  }

  checkStatus(): void {
    this.loading = true;
    this.error = null;
    
    this.beneficioService.getStatus().subscribe({
      next: (status) => {
        this.status = status;
        this.loading = false;
      },
      error: (error) => {
        this.error = error.message;
        this.loading = false;
      }
    });
  }

  getStatusClass(): string {
    if (!this.status) return 'status-unknown';
    
    switch (this.status.status) {
      case 'ONLINE':
        return 'status-online';
      case 'OFFLINE':
        return 'status-offline';
      case 'ERROR':
        return 'status-error';
      default:
        return 'status-unknown';
    }
  }

  getStatusIcon(): string {
    if (!this.status) return 'help';
    
    switch (this.status.status) {
      case 'ONLINE':
        return 'check_circle';
      case 'OFFLINE':
        return 'cancel';
      case 'ERROR':
        return 'error';
      default:
        return 'help';
    }
  }
}
