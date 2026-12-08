import { ChangeDetectionStrategy, Component, signal } from '@angular/core';

import { GameBoardComponent } from './game-board.component';
import { HistorialComponent } from './historial.component';

const CLAVE = 'partidaId';

function leerId(): number | null {
  const v = localStorage.getItem(CLAVE);
  return v ? Number(v) : null;
}

/**
 * Orquesta la navegación tras el login: historial <-> tablero de una partida.
 * Recuerda la partida abierta en localStorage, así un refresh no pierde el progreso.
 */
@Component({
  selector: 'app-shell',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [GameBoardComponent, HistorialComponent],
  template: `
    @if (partidaId(); as id) {
      <app-game-board [partidaId]="id" (salir)="cerrar()" />
    } @else {
      <app-historial (abrir)="abrir($event)" />
    }
  `,
})
export class ShellComponent {
  partidaId = signal<number | null>(leerId());

  abrir(id: number): void {
    localStorage.setItem(CLAVE, String(id));
    this.partidaId.set(id);
  }

  cerrar(): void {
    localStorage.removeItem(CLAVE);
    this.partidaId.set(null);
  }
}
