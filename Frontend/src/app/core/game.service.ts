import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE } from './api';
import { CrearColocacion, Partida, PartidaResumen, ResultadoJugada } from './models';

@Injectable({ providedIn: 'root' })
export class GameService {
  private http = inject(HttpClient);

  /** Historial de partidas del usuario autenticado. */
  listarPartidas(): Observable<PartidaResumen[]> {
    return this.http.get<PartidaResumen[]>(`${API_BASE}/games`);
  }

  crearPartida(): Observable<Partida> {
    return this.http.post<Partida>(`${API_BASE}/games`, {});
  }

  obtenerPartida(id: number): Observable<Partida> {
    return this.http.get<Partida>(`${API_BASE}/games/${id}`);
  }

  colocar(id: number, jugada: CrearColocacion): Observable<ResultadoJugada> {
    return this.http.post<ResultadoJugada>(`${API_BASE}/games/${id}/placements`, jugada);
  }
}
