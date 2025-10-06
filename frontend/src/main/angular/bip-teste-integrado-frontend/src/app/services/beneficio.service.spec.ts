import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { HttpErrorResponse } from '@angular/common/http';

import { BeneficioService, Beneficio, StatusResponse } from './beneficio.service';

describe('BeneficioService', () => {
  let service: BeneficioService;
  let httpMock: HttpTestingController;

  const baseUrl = '/api/v1/beneficios';
  const mockBeneficio: Beneficio = {
    id: 1,
    nome: 'Salário',
    descricao: 'Salário mensal',
    valor: 5000.00,
    ativo: true,
    version: 0
  };

  const mockStatusResponse: StatusResponse = {
    component: 'bip-teste-integrado-backend-module',
    status: 'ONLINE',
    message: 'Módulo EJB disponível'
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [BeneficioService]
    });
    service = TestBed.inject(BeneficioService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getStatus', () => {
    it('should return status response', () => {
      service.getStatus().subscribe(response => {
        expect(response).toEqual(mockStatusResponse);
      });

      const req = httpMock.expectOne(`${baseUrl}/status`);
      expect(req.request.method).toBe('GET');
      req.flush(mockStatusResponse);
    });

    it('should handle error', () => {
      const errorMessage = 'Erro de conexão';
      service.getStatus().subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.message).toContain(errorMessage);
        }
      });

      const req = httpMock.expectOne(`${baseUrl}/status`);
      req.flush(errorMessage, { status: 500, statusText: 'Internal Server Error' });
    });
  });

  describe('getAllBeneficios', () => {
    it('should return list of beneficios', () => {
      const mockBeneficios = [mockBeneficio];
      
      service.getAllBeneficios().subscribe(beneficios => {
        expect(beneficios).toEqual(mockBeneficios);
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('GET');
      req.flush(mockBeneficios);
    });

    it('should handle empty list', () => {
      service.getAllBeneficios().subscribe(beneficios => {
        expect(beneficios).toEqual([]);
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush([]);
    });
  });

  describe('getBeneficioById', () => {
    it('should return beneficio by id', () => {
      const id = 1;
      
      service.getBeneficioById(id).subscribe(beneficio => {
        expect(beneficio).toEqual(mockBeneficio);
      });

      const req = httpMock.expectOne(`${baseUrl}/${id}`);
      expect(req.request.method).toBe('GET');
      req.flush(mockBeneficio);
    });
  });

  describe('createBeneficio', () => {
    it('should create new beneficio', () => {
      const newBeneficio = { ...mockBeneficio, id: undefined };
      
      service.createBeneficio(newBeneficio).subscribe(beneficio => {
        expect(beneficio).toEqual(mockBeneficio);
      });

      const req = httpMock.expectOne(baseUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(newBeneficio);
      req.flush(mockBeneficio);
    });
  });

  describe('updateBeneficio', () => {
    it('should update existing beneficio', () => {
      const id = 1;
      const updatedBeneficio = { ...mockBeneficio, nome: 'Salário Atualizado' };
      
      service.updateBeneficio(id, updatedBeneficio).subscribe(beneficio => {
        expect(beneficio).toEqual(updatedBeneficio);
      });

      const req = httpMock.expectOne(`${baseUrl}/${id}`);
      expect(req.request.method).toBe('PUT');
      expect(req.request.body).toEqual(updatedBeneficio);
      req.flush(updatedBeneficio);
    });
  });

  describe('deleteBeneficio', () => {
    it('should delete beneficio', () => {
      const id = 1;
      
      service.deleteBeneficio(id).subscribe(response => {
        expect(response).toBeUndefined();
      });

      const req = httpMock.expectOne(`${baseUrl}/${id}`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);
    });
  });

  describe('transferValue', () => {
    it('should transfer value between beneficios', () => {
      const fromId = 1;
      const toId = 2;
      const amount = 100.00;
      const successMessage = 'Transferência realizada com sucesso';
      
      service.transferValue(fromId, toId, amount).subscribe(response => {
        expect(response).toBe(successMessage);
      });

      const req = httpMock.expectOne(`${baseUrl}/transfer?fromId=1&toId=2&amount=100`);
      expect(req.request.method).toBe('POST');
      req.flush(successMessage);
    });

    it('should handle transfer error', () => {
      const fromId = 1;
      const toId = 2;
      const amount = 100.00;
      const errorMessage = 'Saldo insuficiente';
      
      service.transferValue(fromId, toId, amount).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.message).toContain(errorMessage);
        }
      });

      const req = httpMock.expectOne(`${baseUrl}/transfer?fromId=1&toId=2&amount=100`);
      req.flush(errorMessage, { status: 400, statusText: 'Bad Request' });
    });
  });

  describe('error handling', () => {
    it('should handle client-side error', () => {
      service.getAllBeneficios().subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.message).toContain('Erro');
        }
      });

      const req = httpMock.expectOne(baseUrl);
      req.error(new ErrorEvent('Network error'));
    });

    it('should handle server error with string message', () => {
      const errorMessage = 'Erro interno do servidor';
      
      service.getAllBeneficios().subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.message).toContain(errorMessage);
        }
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush(errorMessage, { status: 500, statusText: 'Internal Server Error' });
    });

    it('should handle server error with object message', () => {
      service.getAllBeneficios().subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.message).toContain('Código do erro: 500');
        }
      });

      const req = httpMock.expectOne(baseUrl);
      req.flush({ error: 'Not Found' }, { status: 500, statusText: 'Internal Server Error' });
    });
  });
});
