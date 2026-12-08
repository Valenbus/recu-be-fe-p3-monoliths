import { ChangeDetectionStrategy, Component, DestroyRef, ElementRef, afterNextRender, effect, inject, input, viewChild } from '@angular/core';
import * as THREE from 'three';

import { Monolito, Posicion } from '../core/models';
import { construirMonolito, disponerGrupo, quaternionOrientacion } from '../three/monolith-builder';
import { attachOrbit } from '../three/orbit';

@Component({
  selector: 'app-monolito-viewer',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<div #host class="viewer"></div>`,
  styles: [`
    .viewer { width: 100%; height: 320px; border-radius: 12px; overflow: hidden;
      background: radial-gradient(circle at 50% 30%, #1a2340, #0b1020); cursor: grab; }
  `],
})
export class MonolitoViewerComponent {
  monolito = input<Monolito | null>(null);
  caraArriba = input<Posicion>('SUPERIOR');
  caraFrente = input<Posicion>('LATERAL_1');

  private host = viewChild.required<ElementRef<HTMLDivElement>>('host');

  private scene?: THREE.Scene;
  private camera?: THREE.PerspectiveCamera;
  private renderer?: THREE.WebGLRenderer;
  private grupo?: THREE.Group;
  private raf = 0;
  private detach?: () => void;
  private onResize = () => this.resize();

  constructor() {
    afterNextRender(() => {
      this.init();
      this.rebuild();
    });
    effect(() => {
      this.monolito();
      if (this.scene) this.rebuild();
    });
    effect(() => {
      const a = this.caraArriba();
      const f = this.caraFrente();
      if (this.grupo) this.grupo.quaternion.copy(quaternionOrientacion(a, f));
    });
    inject(DestroyRef).onDestroy(() => this.dispose());
  }

  private init(): void {
    const host = this.host().nativeElement;
    const w = host.clientWidth || 400;
    const h = host.clientHeight || 320;

    this.scene = new THREE.Scene();
    this.camera = new THREE.PerspectiveCamera(50, w / h, 0.1, 100);
    this.camera.position.set(2.6, 2, 3.6);

    this.renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
    this.renderer.setSize(w, h);
    this.renderer.setPixelRatio(Math.min(2, window.devicePixelRatio));
    host.appendChild(this.renderer.domElement);

    this.scene.add(new THREE.AmbientLight(0xffffff, 0.8));
    const key = new THREE.DirectionalLight(0xffffff, 1.1);
    key.position.set(5, 8, 6);
    this.scene.add(key);
    const fill = new THREE.DirectionalLight(0x88aaff, 0.4);
    fill.position.set(-5, -3, -4);
    this.scene.add(fill);

    this.detach = attachOrbit(this.camera, host, new THREE.Vector3(0, 0, 0));
    window.addEventListener('resize', this.onResize);

    const loop = () => {
      this.raf = requestAnimationFrame(loop);
      this.renderer!.render(this.scene!, this.camera!);
    };
    loop();
  }

  private rebuild(): void {
    if (!this.scene) return;
    if (this.grupo) {
      this.scene.remove(this.grupo);
      disponerGrupo(this.grupo);
      this.grupo = undefined;
    }
    const m = this.monolito();
    if (!m) return;
    this.grupo = construirMonolito(m);
    this.grupo.quaternion.copy(quaternionOrientacion(this.caraArriba(), this.caraFrente()));
    this.scene.add(this.grupo);
  }

  private resize(): void {
    if (!this.renderer || !this.camera) return;
    const host = this.host().nativeElement;
    const w = host.clientWidth || 400;
    const h = host.clientHeight || 320;
    this.camera.aspect = w / h;
    this.camera.updateProjectionMatrix();
    this.renderer.setSize(w, h);
  }

  private dispose(): void {
    cancelAnimationFrame(this.raf);
    window.removeEventListener('resize', this.onResize);
    this.detach?.();
    this.renderer?.dispose();
    const dom = this.renderer?.domElement;
    dom?.parentElement?.removeChild(dom);
  }
}
