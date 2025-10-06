import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Beneficio } from '../../services/beneficio.service';

@Component({
  selector: 'app-beneficio-transfer',
  templateUrl: './beneficio-transfer.component.html',
  styleUrls: ['./beneficio-transfer.component.scss']
})
export class BeneficioTransferComponent implements OnInit {
  @Input() beneficios: Beneficio[] = [];
  @Input() loading = false;
  @Output() transfer = new EventEmitter<{fromId: number, toId: number, amount: number}>();
  @Output() cancel = new EventEmitter<void>();

  transferForm: FormGroup;

  constructor(private fb: FormBuilder) {
    this.transferForm = this.createForm();
  }

  ngOnInit(): void {
    this.transferForm.get('fromId')?.valueChanges.subscribe(() => {
      this.updateMaxAmount();
    });
  }

  private createForm(): FormGroup {
    return this.fb.group({
      fromId: ['', Validators.required],
      toId: ['', Validators.required],
      amount: [0, [Validators.required, Validators.min(0.01)]]
    }, { validators: this.sameBeneficioValidator });
  }

  private sameBeneficioValidator(form: FormGroup) {
    const fromId = form.get('fromId')?.value;
    const toId = form.get('toId')?.value;
    
    if (fromId && toId && fromId === toId) {
      return { sameBeneficio: true };
    }
    
    return null;
  }

  private updateMaxAmount(): void {
    const fromId = this.transferForm.get('fromId')?.value;
    const beneficio = this.beneficios.find(b => b.id === fromId);
    
    if (beneficio) {
      this.transferForm.get('amount')?.setValidators([
        Validators.required,
        Validators.min(0.01),
        Validators.max(beneficio.valor)
      ]);
      this.transferForm.get('amount')?.updateValueAndValidity();
    }
  }

  onSubmit(): void {
    if (this.transferForm.valid) {
      const formValue = this.transferForm.value;
      this.transfer.emit({
        fromId: formValue.fromId,
        toId: formValue.toId,
        amount: formValue.amount
      });
    } else {
      this.markFormGroupTouched();
    }
  }

  onCancel(): void {
    this.cancel.emit();
  }

  private markFormGroupTouched(): void {
    Object.keys(this.transferForm.controls).forEach(key => {
      const control = this.transferForm.get(key);
      control?.markAsTouched();
    });
  }

  getFieldError(fieldName: string): string {
    const field = this.transferForm.get(fieldName);
    if (field?.errors && field.touched) {
      if (field.errors['required']) {
        return `${this.getFieldLabel(fieldName)} é obrigatório`;
      }
      if (field.errors['min']) {
        return `${this.getFieldLabel(fieldName)} deve ser maior que zero`;
      }
      if (field.errors['max']) {
        return `${this.getFieldLabel(fieldName)} excede o saldo disponível`;
      }
    }
    
    if (this.transferForm.errors?.['sameBeneficio'] && field?.touched) {
      return 'Não é possível transferir para o mesmo benefício';
    }
    
    return '';
  }

  private getFieldLabel(fieldName: string): string {
    const labels: { [key: string]: string } = {
      fromId: 'Benefício origem',
      toId: 'Benefício destino',
      amount: 'Valor'
    };
    return labels[fieldName] || fieldName;
  }

  getBeneficioById(id: number): Beneficio | undefined {
    return this.beneficios.find(b => b.id === id);
  }

  getMaxAmount(): number {
    const fromId = this.transferForm.get('fromId')?.value;
    const beneficio = this.getBeneficioById(fromId);
    return beneficio ? beneficio.valor : 0;
  }

  formatCurrency(value: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(value);
  }

  getActiveBeneficios(): Beneficio[] {
    return this.beneficios.filter(b => b.ativo);
  }
}
