import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  template: `
    <div class="app-container">
      <header class="app-header">
        <h1><i class="pi pi-book"></i> E-Knjižnica</h1>
      </header>
      <main>
        <router-outlet />
      </main>
    </div>
  `,
  styles: [`
    .app-header {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      padding: 1rem 2rem;
      h1 {
        margin: 0;
        font-size: 1.5rem;
        i { margin-right: 0.5rem; }
      }
    }
    main { padding: 2rem; }
  `]
})
export class AppComponent {}
