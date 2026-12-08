import { ChangeDetectionStrategy, Component, DestroyRef, ElementRef, afterNextRender, effect, inject, input, viewChild } from '@angular/core';
import * as THREE from 'three';

import { Colocacion } from '../core/models';
import { DIMENSIONES, construirMonolito, disponerGrupo, quaternionOrientacion } from '../three/monolith-builder';
import { attachOrbit } from '../three/orbit';

@Component({
  selector: 'app-torre-viewer',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `<div #host class="viewer"></div>`,
  styles: [`
    .viewer { width: 100%; height: 460px; border-radius: 12px; overflow: hidden;
      background: radial-gradient(circle at 50% 20%, #17203c, #090d18); cursor: grab; }
  `],
})
export class TorreViewerComponent {
  torre = input<Colocacion[]>([]);

  private host = viewChild.required<ElementRef<HTMLDivElement>>('host');

  private scene?: THREE.Scene;
  private camera?: THREE.PerspectiveCamera;
  private renderer?: THREE.WebGLRenderer;
  private grupoTorre?: THREE.Group;
  private raf = 0;
  private detach?: () => void;
  private onResize = () => this.resize();

  constructor() {
    afterNextRender(() => {
      this.init();
      this.rebuild();
    });
    effect(() => {
      this.torre();
      if (this.scene) this.rebuild();
    });
    inject(DestroyRef).onDestroy(() => this.dispose());
  }

  private init(): void {
    const host = this.host().nativeElement;
    const w = host.clientWidth || 400;
    const h = host.clientHeight || 460;

    this.scene = new THREE.Scene();
    this.camera = new THREE.PerspectiveCamera(50, w / h, 0.1, 500);
    this.camera.position.set(6, 6, 9);

    this.renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
    this.renderer.setSize(w, h);
    this.renderer.setPixelRatio(Math.min(2, window.devicePixelRatio));
    host.appendChild(this.renderer.domElement);

    this.scene.add(new THREE.AmbientLight(0xffffff, 0.85));
    const key = new THREE.DirectionalLight(0xffffff, 1.0);
    key.position.set(6, 12, 8);
    this.scene.add(key);
    const fill = new THREE.DirectionalLight(0x88aaff, 0.35);
    fill.position.set(-6, -4, -6);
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
    if (this.grupoTorre) {
      this.scene.remove(this.grupoTorre);
      disponerGrupo(this.grupoTorre);
      this.grupoTorre = undefined;
    }
    const colocaciones = this.torre();
    const grupo = new THREE.Group();
    const paso = DIMENSIONES.ALTURA * 1.02;
    colocaciones.forEach((c) => {
      const pieza = construirMonolito(c.monolito);
      pieza.quaternion.copy(quaternionOrientacion(c.caraArriba, c.caraFrente));
      pieza.position.y = c.nivel * paso;
      grupo.add(pieza);
    });
    // Centrar verticalmente la torre.
    const altura = colocaciones.length;
    grupo.position.y = -((altura - 1) * paso) / 2;
    this.grupoTorre = grupo;
    this.scene.add(grupo);

    // Alejar la cámara según la altura para que entre toda la torre.
    if (this.camera) {
      const dist = Math.max(9, altura * 0.9 + 6);
      this.camera.position.set(dist * 0.6, dist * 0.5, dist);
      this.camera.lookAt(0, 0, 0);
    }
  }

  private resize(): void {
    if (!this.renderer || !this.camera) return;
    const host = this.host().nativeElement;
    const w = host.clientWidth || 400;
    const h = host.clientHeight || 460;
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
