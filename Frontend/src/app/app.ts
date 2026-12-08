import { ChangeDetectionStrategy, Component, inject } from '@angular/core';

import { LoginComponent } from './components/login.component';
import { ShellComponent } from './components/shell.component';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [LoginComponent, ShellComponent],
  template: `
    @if (auth.autenticado()) {
      <app-shell />
    } @else {
      <app-login />
    }
  `,
})
export class App {
  protected readonly auth = inject(AuthService);
}
