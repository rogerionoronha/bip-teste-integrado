import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { of, throwError } from 'rxjs';

import { BeneficioListComponent } from './beneficio-list.component';
import { BeneficioService, Beneficio } from '../../services/beneficio.service';

describe('BeneficioListComponent', () => {
  let component: BeneficioListComponent;
  let fixture: ComponentFixture<BeneficioListComponent>;
  let beneficioService: jasmine.SpyObj<BeneficioService>;

  const mockBeneficios: Beneficio[] = [
    {
      id: 1,
      nome: 'Salário',
      descricao: 'Salário mensal',
      valor: 5000.00,
      ativo: true,
      version: 0
    },
    {
      id: 2,
      nome: 'Aluguel',
      descricao: 'Despesa de moradia',
      valor: 1500.00,
      ativo: true,
      version: 0
    }
  ];

  beforeEach(async () => {
    const beneficioServiceSpy = jasmine.createSpyObj('BeneficioService', [
      'getAllBeneficios',
      'deleteBeneficio'
    ]);

    await TestBed.configureTestingModule({
      declarations: [BeneficioListComponent],
      imports: [HttpClientTestingModule, MatSnackBarModule],
      providers: [
        { provide: BeneficioService, useValue: beneficioServiceSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(BeneficioListComponent);
    component = fixture.componentInstance;
    beneficioService = TestBed.inject(BeneficioService) as jasmine.SpyObj<BeneficioService>;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load beneficios on init', () => {
    beneficioService.getAllBeneficios.and.returnValue(of(mockBeneficios));

    component.ngOnInit();

    expect(beneficioService.getAllBeneficios).toHaveBeenCalled();
    expect(component.beneficios).toEqual(mockBeneficios);
    expect(component.loading).toBeFalse();
  });

  it('should handle error when loading beneficios', () => {
    const errorMessage = 'Erro ao carregar benefícios';
    beneficioService.getAllBeneficios.and.returnValue(throwError(() => new Error(errorMessage)));

    component.ngOnInit();

    expect(component.error).toBe(errorMessage);
    expect(component.loading).toBeFalse();
  });

  it('should select beneficio when clicked', () => {
    const beneficio = mockBeneficios[0];
    component.beneficios = mockBeneficios;

    component.selectBeneficio(beneficio);

    expect(component.selectedBeneficio).toBe(beneficio);
  });

  it('should delete beneficio when confirmed', () => {
    const beneficioId = 1;
    beneficioService.deleteBeneficio.and.returnValue(of(void 0));
    beneficioService.getAllBeneficios.and.returnValue(of(mockBeneficios));
    spyOn(window, 'confirm').and.returnValue(true);

    component.deleteBeneficio(beneficioId);

    expect(beneficioService.deleteBeneficio).toHaveBeenCalledWith(beneficioId);
    expect(beneficioService.getAllBeneficios).toHaveBeenCalled();
    expect(component.selectedBeneficio).toBeNull();
  });

  it('should not delete beneficio when not confirmed', () => {
    const beneficioId = 1;
    spyOn(window, 'confirm').and.returnValue(false);

    component.deleteBeneficio(beneficioId);

    expect(beneficioService.deleteBeneficio).not.toHaveBeenCalled();
  });

  it('should format currency correctly', () => {
    const value = 1234.56;
    const formatted = component.formatCurrency(value);

    expect(formatted).toBe('R$ 1.234,56');
  });

  it('should return correct status class for active beneficio', () => {
    const activeClass = component.getStatusClass(true);
    expect(activeClass).toBe('status-ativo');
  });

  it('should return correct status class for inactive beneficio', () => {
    const inactiveClass = component.getStatusClass(false);
    expect(inactiveClass).toBe('status-inativo');
  });

  it('should return correct status text for active beneficio', () => {
    const activeText = component.getStatusText(true);
    expect(activeText).toBe('Ativo');
  });

  it('should return correct status text for inactive beneficio', () => {
    const inactiveText = component.getStatusText(false);
    expect(inactiveText).toBe('Inativo');
  });
});
