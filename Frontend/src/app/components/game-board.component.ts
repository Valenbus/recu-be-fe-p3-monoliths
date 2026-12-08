import { ChangeDetectionStrategy, Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

import { GameService } from '../core/game.service';
import { Color, Monolito, Partida, Posicion, POSICIONES, perpendiculares } from '../core/models';
import { COLOR_HEX } from '../three/monolith-builder';
import { MonolitoViewerComponent } from './monolito-viewer.component';
import { TorreViewerComponent } from './torre-viewer.component';

@Component({
  selector: 'app-game-board',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [FormsModule, MonolitoViewerComponent, TorreViewerComponent],
  template: `
    <header>
      <div class="brand">🎯 <b>Monolitos Cromáticos</b></div>
      <div class="acciones">
        @if (partida(); as p) {
          <span class="badge">Altura {{ p.altura }}/36</span>
          <span class="badge" [class.win]="p.estado === 'GANADA'">{{ p.estado }}</span>
        }
        <button class="ghost" (click)="volver()">← Historial</button>
      </div>
    </header>

    @if (mensaje(); as msg) {
      <div class="mensaje" [class]="msg.tipo">{{ msg.texto }}</div>
    }

    @if (partida(); as p) {
      <main>
        <section class="panel">
          <h2>Área de trabajo ({{ p.disponibles.length }})</h2>
          <div class="grid">
            @for (m of p.disponibles; track m.id) {
              <button class="mono" [class.sel]="seleccionado()?.id === m.id" (click)="seleccionar(m)">
                <span class="mid">#{{ m.orden + 1 }}</span>
                <span class="dots">
                  @for (cara of m.caras; track cara.posicion) {
                    <span class="dot" [style.background]="colorCss(cara.color)"></span>
                  }
                </span>
              </button>
            }
          </div>
        </section>

        <section class="panel">
          <h2>Pieza seleccionada</h2>
          @if (seleccionado(); as m) {
            <app-monolito-viewer [monolito]="m" [caraArriba]="caraArriba()" [caraFrente]="caraFrente()" />
            <div class="orient">
              <label>Cara arriba
                <select [ngModel]="caraArriba()" (ngModelChange)="setArriba($event)">
                  @for (pos of posiciones; track pos) { <option [value]="pos">{{ pos }}</option> }
                </select>
              </label>
              <label>Cara frente
                <select [ngModel]="caraFrente()" (ngModelChange)="setFrente($event)">
                  @for (pos of frentesPosibles(); track pos) { <option [value]="pos">{{ pos }}</option> }
                </select>
              </label>
            </div>
            <ul class="caras">
              @for (cara of m.caras; track cara.posicion) {
                <li>
                  <span class="dot" [style.background]="colorCss(cara.color)"></span>
                  <b>{{ cara.posicion }}</b> — {{ cara.figura }} / {{ cara.color }}
                </li>
              }
            </ul>
            <button class="place" (click)="colocar()" [disabled]="cargando()">Colocar en la torre</button>
          } @else {
            <p class="vacio">Elegí un monolito del área de trabajo (numerados 1 a 36).</p>
          }
        </section>

        <section class="panel">
          <h2>Torre ({{ p.torre.length }})</h2>
          <app-torre-viewer [torre]="p.torre" />
          <p class="ayuda">Arrastrá para rotar la vista · rueda para zoom</p>
        </section>
      </main>
    } @else {
      <div class="welcome"><p>Cargando partida…</p></div>
    }
  `,
  styles: [`
    :host { display: block; min-height: 100vh; background: #0a0f1e; color: #e8ecf8;
      font-family: system-ui, sans-serif; }
    header { display: flex; justify-content: space-between; align-items: center;
      padding: 14px 22px; background: #101830; border-bottom: 1px solid #1e2a4a; }
    .brand { font-size: 17px; }
    .acciones { display: flex; gap: 10px; align-items: center; }
    .badge { background: #1c2748; padding: 6px 10px; border-radius: 20px; font-size: 12px; }
    .badge.win { background: #1e7d4f; }
    button { padding: 9px 14px; border: 0; border-radius: 8px; background: #4c6ef5; color: #fff;
      font-weight: 600; cursor: pointer; }
    button:disabled { opacity: .55; cursor: default; }
    button.ghost { background: transparent; border: 1px solid #33406a; }
    .mensaje { margin: 12px 22px; padding: 12px 16px; border-radius: 10px; font-weight: 500; }
    .mensaje.ok { background: #16324a; color: #b6e0ff; }
    .mensaje.error { background: #45202a; color: #ffb3bf; }
    .mensaje.win { background: #1e7d4f; color: #fff; font-size: 17px; }
    main { display: grid; grid-template-columns: 1fr 1.1fr 1.2fr; gap: 16px; padding: 16px 22px; }
    @media (max-width: 1000px) { main { grid-template-columns: 1fr; } }
    .panel { background: #101830; border: 1px solid #1e2a4a; border-radius: 14px; padding: 16px; }
    h2 { margin: 0 0 12px; font-size: 15px; color: #a9b6d8; }
    .grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(84px, 1fr)); gap: 8px;
      max-height: 520px; overflow-y: auto; }
    .mono { display: flex; flex-direction: column; gap: 6px; align-items: center; padding: 8px;
      background: #16213f; border: 2px solid transparent; border-radius: 10px; }
    .mono.sel { border-color: #4c6ef5; }
    .mid { font-size: 12px; color: #cdd7f2; }
    .dots { display: grid; grid-template-columns: repeat(4, 1fr); gap: 3px; }
    .dot { width: 10px; height: 10px; border-radius: 50%; display: inline-block;
      border: 1px solid rgba(0,0,0,.35); }
    .orient { display: flex; gap: 12px; margin: 12px 0; }
    .orient label { display: flex; flex-direction: column; gap: 5px; font-size: 12px; color: #a9b6d8; flex: 1; }
    select { padding: 8px; border-radius: 8px; border: 1px solid #2a3760; background: #0d1428; color: #fff; }
    .caras { list-style: none; padding: 0; margin: 8px 0; display: grid; grid-template-columns: 1fr 1fr;
      gap: 4px; font-size: 12px; color: #c4cdea; }
    .caras li { display: flex; align-items: center; gap: 6px; }
    .place { width: 100%; margin-top: 8px; background: #2f9e58; }
    .vacio, .ayuda { color: #6b7aa0; font-size: 13px; }
    .welcome { display: grid; place-items: center; padding: 80px 20px; color: #a9b6d8; }
  `],
})
export class GameBoardComponent {
  private gameService = inject(GameService);

  partidaId = input.required<number>();
  salir = output<void>();

  readonly posiciones = POSICIONES;

  partida = signal<Partida | null>(null);
  seleccionado = signal<Monolito | null>(null);
  caraArriba = signal<Posicion>('SUPERIOR');
  caraFrente = signal<Posicion>('LATERAL_1');
  mensaje = signal<{ tipo: 'ok' | 'error' | 'win'; texto: string } | null>(null);
  cargando = signal(false);

  frentesPosibles = computed(() => perpendiculares(this.caraArriba()));

  constructor() {
    effect(() => {
      const id = this.partidaId();
      this.cargar(id);
    });
  }

  private cargar(id: number): void {
    this.gameService.obtenerPartida(id).subscribe({
      next: (p) => this.partida.set(p),
      error: () => this.mensaje.set({ tipo: 'error', texto: 'No se pudo cargar la partida' }),
    });
  }

  volver(): void {
    this.salir.emit();
  }

  seleccionar(m: Monolito): void {
    this.seleccionado.set(m);
    this.caraArriba.set('SUPERIOR');
    this.caraFrente.set('LATERAL_1');
    this.mensaje.set(null);
  }

  setArriba(p: Posicion): void {
    this.caraArriba.set(p);
    if (!perpendiculares(p).includes(this.caraFrente())) {
      this.caraFrente.set(perpendiculares(p)[0]);
    }
  }

  setFrente(p: Posicion): void {
    this.caraFrente.set(p);
  }

  colocar(): void {
    const p = this.partida();
    const m = this.seleccionado();
    if (!p || !m) return;
    this.cargando.set(true);
    this.gameService
      .colocar(p.id, { monolitoId: m.id, caraArriba: this.caraArriba(), caraFrente: this.caraFrente() })
      .subscribe({
        next: (res) => {
          this.cargando.set(false);
          this.partida.set(res.partida);
          this.seleccionado.set(null);
          this.mensaje.set(
            res.ganada
              ? { tipo: 'win', texto: '¡Ganaste! Torre completa de 36 monolitos.' }
              : { tipo: 'ok', texto: `Monolito colocado. Altura: ${res.partida.altura}/36.` },
          );
        },
        error: (err: HttpErrorResponse) => {
          this.cargando.set(false);
          const texto = err.error?.message ?? err.error?.error ?? 'Movimiento inválido';
          this.mensaje.set({ tipo: 'error', texto });
        },
      });
  }

  colorCss(c: Color): string {
    return '#' + COLOR_HEX[c].toString(16).padStart(6, '0');
  }
}
