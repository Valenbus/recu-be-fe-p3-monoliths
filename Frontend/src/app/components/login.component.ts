import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule],
  template: `
    <div class="login">
      <form class="card" [formGroup]="form" (ngSubmit)="entrar()">
        <h1>Monolitos Cromáticos</h1>
        <p class="sub">Iniciá sesión para jugar</p>
        <label>Usuario
          <input formControlName="username" autocomplete="username" />
        </label>
        <label>Contraseña
          <input type="password" formControlName="password" autocomplete="current-password" />
        </label>
        @if (error()) { <p class="err">{{ error() }}</p> }
        <button type="submit" [disabled]="cargando() || form.invalid">
          {{ cargando() ? 'Entrando…' : 'Entrar' }}
        </button>
        <p class="hint">Demo: jugador / jugador123</p>
      </form>
    </div>
  `,
  styles: [`
    .login { min-height: 100vh; display: grid; place-items: center;
      background: radial-gradient(circle at 30% 20%, #1b2450, #070b16); color: #e8ecf8; }
    .card { background: #121a33; padding: 32px; border-radius: 16px; width: 320px;
      box-shadow: 0 12px 40px rgba(0,0,0,.45); display: flex; flex-direction: column; gap: 14px; }
    h1 { margin: 0; font-size: 22px; }
    .sub { margin: 0 0 6px; color: #8ea0c8; font-size: 14px; }
    label { display: flex; flex-direction: column; gap: 6px; font-size: 13px; color: #a9b6d8; }
    input { padding: 10px; border-radius: 8px; border: 1px solid #2a3760; background: #0d1428; color: #fff; }
    button { padding: 11px; border: 0; border-radius: 8px; background: #4c6ef5; color: #fff;
      font-weight: 600; cursor: pointer; }
    button:disabled { opacity: .6; cursor: default; }
    .err { color: #ff8a8a; font-size: 13px; margin: 0; }
    .hint { color: #6b7aa0; font-size: 12px; text-align: center; margin: 0; }
  `],
})
export class LoginComponent {
  private auth = inject(AuthService);
  private fb = inject(FormBuilder);

  form = this.fb.nonNullable.group({
    username: ['jugador', Validators.required],
    password: ['jugador123', Validators.required],
  });

  error = signal<string | null>(null);
  cargando = signal(false);

  entrar(): void {
    if (this.form.invalid) return;
    this.cargando.set(true);
    this.error.set(null);
    const { username, password } = this.form.getRawValue();
    this.auth.login(username, password).subscribe({
      next: () => this.cargando.set(false),
      error: () => {
        this.cargando.set(false);
        this.error.set('Credenciales inválidas');
      },
    });
  }
}
