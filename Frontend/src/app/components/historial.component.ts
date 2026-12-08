import { ChangeDetectionStrategy, Component, inject, output, signal } from '@angular/core';

import { AuthService } from '../core/auth.service';
import { GameService } from '../core/game.service';
import { PartidaResumen } from '../core/models';

/**
 * Historial de partidas del usuario: permite crear una nueva o continuar una
 * partida EN_CURSO que se dejó sin terminar.
 */
@Component({
  selector: 'app-historial',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <header>
      <div class="brand">🎯 <b>Monolitos Cromáticos</b></div>
      <button class="ghost" (click)="logout()">Salir</button>
    </header>

    <main>
      <div class="top">
        <h2>Tus partidas</h2>
        <button (click)="nueva()" [disabled]="cargando()">
          {{ cargando() ? 'Generando…' : '+ Nueva partida' }}
        </button>
      </div>

      @if (error(); as e) { <p class="err">{{ e }}</p> }

      @if (partidas().length === 0) {
        <p class="vacio">No tenés partidas todavía. Creá una nueva para empezar.</p>
      } @else {
        <ul class="lista">
          @for (p of partidas(); track p.id) {
            <li class="card" [class.ganada]="p.estado === 'GANADA'">
              <div class="info">
                <span class="pid">Partida #{{ p.id }}</span>
                <span class="estado">{{ p.estado }}</span>
                <span class="altura">{{ p.altura }}/36 niveles</span>
              </div>
              @if (p.estado === 'EN_CURSO') {
                <button class="continuar" (click)="continuar(p.id)">Continuar</button>
              } @else {
                <button class="ghost" (click)="continuar(p.id)">Ver</button>
              }
            </li>
          }
        </ul>
      }
    </main>
  `,
  styles: [`
    :host { display: block; min-height: 100vh; background: #0a0f1e; color: #e8ecf8;
      font-family: system-ui, sans-serif; }
    header { display: flex; justify-content: space-between; align-items: center;
      padding: 14px 22px; background: #101830; border-bottom: 1px solid #1e2a4a; }
    main { max-width: 760px; margin: 0 auto; padding: 24px 22px; }
    .top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
    h2 { margin: 0; font-size: 18px; }
    button { padding: 9px 14px; border: 0; border-radius: 8px; background: #4c6ef5; color: #fff;
      font-weight: 600; cursor: pointer; }
    button:disabled { opacity: .55; cursor: default; }
    button.ghost { background: transparent; border: 1px solid #33406a; }
    .lista { list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 10px; }
    .card { display: flex; justify-content: space-between; align-items: center; padding: 14px 18px;
      background: #101830; border: 1px solid #1e2a4a; border-radius: 12px; }
    .card.ganada { border-color: #1e7d4f; }
    .info { display: flex; flex-direction: column; gap: 3px; }
    .pid { font-weight: 600; }
    .estado { font-size: 12px; color: #8ea0c8; }
    .altura { font-size: 12px; color: #8ea0c8; }
    .continuar { background: #2f9e58; }
    .err { color: #ff8a8a; }
    .vacio { color: #6b7aa0; }
  `],
})
export class HistorialComponent {
  private gameService = inject(GameService);
  private auth = inject(AuthService);

  abrir = output<number>();

  partidas = signal<PartidaResumen[]>([]);
  cargando = signal(false);
  error = signal<string | null>(null);

  constructor() {
    this.recargar();
  }

  recargar(): void {
    this.gameService.listarPartidas().subscribe({
      next: (p) => this.partidas.set(p),
      error: () => this.error.set('No se pudo cargar el historial'),
    });
  }

  nueva(): void {
    this.cargando.set(true);
    this.error.set(null);
    this.gameService.crearPartida().subscribe({
      next: (p) => {
        this.cargando.set(false);
        this.abrir.emit(p.id);
      },
      error: () => {
        this.cargando.set(false);
        this.error.set('No se pudo crear la partida');
      },
    });
  }

  continuar(id: number): void {
    this.abrir.emit(id);
  }

  logout(): void {
    this.auth.logout();
  }
}
