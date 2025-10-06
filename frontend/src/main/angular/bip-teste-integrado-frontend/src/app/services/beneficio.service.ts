import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

export interface Beneficio {
  id?: number;
  nome: string;
  descricao: string;
  valor: number;
  ativo: boolean;
  version?: number;
}

export interface StatusResponse {
  component: string;
  status: string;
  message: string;
}

@Injectable({
  providedIn: 'root'
})
export class BeneficioService {
  private baseUrl = '/api/v1/beneficios';

  constructor(private http: HttpClient) { }

  // Verificar status do sistema
  getStatus(): Observable<StatusResponse> {
    return this.http.get<StatusResponse>(`${this.baseUrl}/status`)
      .pipe(catchError(this.handleError));
  }

  // Listar todos os benefícios
  getAllBeneficios(): Observable<Beneficio[]> {
    return this.http.get<Beneficio[]>(this.baseUrl)
      .pipe(catchError(this.handleError));
  }

  // Buscar benefício por ID
  getBeneficioById(id: number): Observable<Beneficio> {
    return this.http.get<Beneficio>(`${this.baseUrl}/${id}`)
      .pipe(catchError(this.handleError));
  }

  // Criar novo benefício
  createBeneficio(beneficio: Beneficio): Observable<Beneficio> {
    return this.http.post<Beneficio>(this.baseUrl, beneficio)
      .pipe(catchError(this.handleError));
  }

  // Atualizar benefício
  updateBeneficio(id: number, beneficio: Beneficio): Observable<Beneficio> {
    return this.http.put<Beneficio>(`${this.baseUrl}/${id}`, beneficio)
      .pipe(catchError(this.handleError));
  }

  // Deletar benefício
  deleteBeneficio(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`)
      .pipe(catchError(this.handleError));
  }

  // Transferir valor entre benefícios
  transferValue(fromId: number, toId: number, amount: number): Observable<string> {
    const params = {
      fromId: fromId.toString(),
      toId: toId.toString(),
      amount: amount.toString()
    };
    
    return this.http.post<string>(`${this.baseUrl}/transfer`, null, { params })
      .pipe(catchError(this.handleError));
  }

  // Tratamento de erros
  private handleError(error: HttpErrorResponse): Observable<never> {
    let errorMessage = 'Erro desconhecido';
    
    if (error.error instanceof ErrorEvent) {
      // Erro do cliente
      errorMessage = `Erro: ${error.error.message}`;
    } else {
      // Erro do servidor
      if (error.error && typeof error.error === 'string') {
        errorMessage = error.error;
      } else {
        errorMessage = `Código do erro: ${error.status}\nMensagem: ${error.message}`;
      }
    }
    
    console.error('Erro na requisição:', errorMessage);
    return throwError(() => new Error(errorMessage));
  }
}
