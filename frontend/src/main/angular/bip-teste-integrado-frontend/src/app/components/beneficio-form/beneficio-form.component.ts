import { Component, Input, Output, EventEmitter, OnInit, OnChanges, SimpleChanges } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Beneficio } from '../../services/beneficio.service';

@Component({
  selector: 'app-beneficio-form',
  templateUrl: './beneficio-form.component.html',
  styleUrls: ['./beneficio-form.component.scss']
})
export class BeneficioFormComponent implements OnInit, OnChanges {
  @Input() beneficio: Beneficio | null = null;
  @Input() loading = false;
  @Output() save = new EventEmitter<Beneficio>();
  @Output() cancel = new EventEmitter<void>();

  beneficioForm: FormGroup;
  isEditMode = false;

  constructor(private fb: FormBuilder) {
    this.beneficioForm = this.createForm();
  }

  ngOnInit(): void {
    this.updateForm();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['beneficio']) {
      this.updateForm();
    }
  }

  private createForm(): FormGroup {
    return this.fb.group({
      nome: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      descricao: ['', [Validators.maxLength(255)]],
      valor: [0, [Validators.required, Validators.min(0.01)]],
      ativo: [true]
    });
  }

  private updateForm(): void {
    if (this.beneficio) {
      this.isEditMode = true;
      this.beneficioForm.patchValue({
        nome: this.beneficio.nome,
        descricao: this.beneficio.descricao,
        valor: this.beneficio.valor,
        ativo: this.beneficio.ativo
      });
    } else {
      this.isEditMode = false;
      this.beneficioForm.reset({
        nome: '',
        descricao: '',
        valor: 0,
        ativo: true
      });
    }
  }

  onSubmit(): void {
    if (this.beneficioForm.valid) {
      const formValue = this.beneficioForm.value;
      const beneficio: Beneficio = {
        ...formValue,
        id: this.beneficio?.id,
        version: this.beneficio?.version
      };
      this.save.emit(beneficio);
    } else {
      this.markFormGroupTouched();
    }
  }

  onCancel(): void {
    this.cancel.emit();
  }

  private markFormGroupTouched(): void {
    Object.keys(this.beneficioForm.controls).forEach(key => {
      const control = this.beneficioForm.get(key);
      control?.markAsTouched();
    });
  }

  getFieldError(fieldName: string): string {
    const field = this.beneficioForm.get(fieldName);
    if (field?.errors && field.touched) {
      if (field.errors['required']) {
        return `${this.getFieldLabel(fieldName)} é obrigatório`;
      }
      if (field.errors['minlength']) {
        return `${this.getFieldLabel(fieldName)} deve ter pelo menos ${field.errors['minlength'].requiredLength} caracteres`;
      }
      if (field.errors['maxlength']) {
        return `${this.getFieldLabel(fieldName)} deve ter no máximo ${field.errors['maxlength'].requiredLength} caracteres`;
      }
      if (field.errors['min']) {
        return `${this.getFieldLabel(fieldName)} deve ser maior que zero`;
      }
    }
    return '';
  }

  private getFieldLabel(fieldName: string): string {
    const labels: { [key: string]: string } = {
      nome: 'Nome',
      descricao: 'Descrição',
      valor: 'Valor',
      ativo: 'Status'
    };
    return labels[fieldName] || fieldName;
  }

  formatCurrency(value: number): string {
    return new Intl.NumberFormat('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    }).format(value);
  }
}
