import * as THREE from 'three';

import { Cara, Color, Figura, Monolito, Posicion } from '../core/models';

/** Prisma hexagonal 3D: 8 caras (6 laterales + 2 tapas), cada una con su color y figura. */

export const COLOR_HEX: Record<Color, number> = {
  ROJO: 0xe53935,
  AZUL: 0x1e88e5,
  VERDE: 0x43a047,
  AMARILLO: 0xfdd835,
  VIOLETA: 0x8e24aa,
  NARANJA: 0xfb8c00,
};

const RADIO = 1;
const ALTURA = 1.3;
const APOTEMA = RADIO * Math.cos(Math.PI / 6);
const LADO = RADIO;

function anguloLateral(i: number): number {
  return (i + 0.5) * (Math.PI / 3);
}

/** Normal (en la malla identidad) de la cara dada. */
export function normalDe(pos: Posicion): THREE.Vector3 {
  if (pos === 'SUPERIOR') return new THREE.Vector3(0, 1, 0);
  if (pos === 'INFERIOR') return new THREE.Vector3(0, -1, 0);
  const i = Number(pos.split('_')[1]) - 1;
  const a = anguloLateral(i);
  return new THREE.Vector3(Math.sin(a), 0, Math.cos(a));
}

function hex(colorHex: number): string {
  return '#' + colorHex.toString(16).padStart(6, '0');
}

function poligono(ctx: CanvasRenderingContext2D, cx: number, cy: number, r: number, lados: number, giro: number) {
  for (let i = 0; i < lados; i++) {
    const a = giro + (i * 2 * Math.PI) / lados;
    const x = cx + r * Math.cos(a);
    const y = cy + r * Math.sin(a);
    if (i === 0) ctx.moveTo(x, y);
    else ctx.lineTo(x, y);
  }
}

function estrella(ctx: CanvasRenderingContext2D, cx: number, cy: number, re: number, ri: number, puntas: number) {
  for (let i = 0; i < puntas * 2; i++) {
    const r = i % 2 === 0 ? re : ri;
    const a = -Math.PI / 2 + (i * Math.PI) / puntas;
    const x = cx + r * Math.cos(a);
    const y = cy + r * Math.sin(a);
    if (i === 0) ctx.moveTo(x, y);
    else ctx.lineTo(x, y);
  }
}

function texturaFigura(figura: Figura, colorHex: number): THREE.CanvasTexture {
  const s = 160;
  const canvas = document.createElement('canvas');
  canvas.width = canvas.height = s;
  const ctx = canvas.getContext('2d')!;
  ctx.fillStyle = hex(colorHex);
  ctx.fillRect(0, 0, s, s);

  const c = s / 2;
  const r = s * 0.3;
  ctx.beginPath();
  switch (figura) {
    case 'CIRCULO':
      ctx.arc(c, c, r, 0, Math.PI * 2);
      break;
    case 'CUADRADO':
      ctx.rect(c - r, c - r, r * 2, r * 2);
      break;
    case 'TRIANGULO':
      poligono(ctx, c, c, r, 3, -Math.PI / 2);
      break;
    case 'ROMBO':
      poligono(ctx, c, c, r, 4, 0);
      break;
    case 'HEXAGONO':
      poligono(ctx, c, c, r, 6, 0);
      break;
    case 'ESTRELLA':
      estrella(ctx, c, c, r, r * 0.45, 5);
      break;
  }
  ctx.closePath();
  ctx.fillStyle = 'rgba(255,255,255,0.92)';
  ctx.fill();
  ctx.lineWidth = 7;
  ctx.strokeStyle = 'rgba(0,0,0,0.5)';
  ctx.stroke();

  const tex = new THREE.CanvasTexture(canvas);
  tex.anisotropy = 4;
  tex.needsUpdate = true;
  return tex;
}

function materialDe(cara: Cara): THREE.MeshStandardMaterial {
  const colorHex = COLOR_HEX[cara.color];
  return new THREE.MeshStandardMaterial({
    color: colorHex,
    map: texturaFigura(cara.figura, colorHex),
    side: THREE.DoubleSide,
    metalness: 0.15,
    roughness: 0.65,
  });
}

function tapa(cara: Cara, y: number, arriba: boolean): THREE.Mesh {
  const geo = new THREE.CircleGeometry(RADIO, 6);
  const mesh = new THREE.Mesh(geo, materialDe(cara));
  mesh.rotation.x = arriba ? -Math.PI / 2 : Math.PI / 2;
  mesh.position.y = y;
  mesh.userData['posicion'] = cara.posicion;
  return mesh;
}

/** Construye el grupo 3D del monolito con sus 8 caras. */
export function construirMonolito(m: Monolito): THREE.Group {
  const group = new THREE.Group();
  const porPos = new Map<Posicion, Cara>();
  m.caras.forEach((c) => porPos.set(c.posicion, c));

  for (let i = 0; i < 6; i++) {
    const pos = ('LATERAL_' + (i + 1)) as Posicion;
    const cara = porPos.get(pos);
    if (!cara) continue;
    const geo = new THREE.PlaneGeometry(LADO, ALTURA);
    const mesh = new THREE.Mesh(geo, materialDe(cara));
    const a = anguloLateral(i);
    mesh.position.set(Math.sin(a) * APOTEMA, 0, Math.cos(a) * APOTEMA);
    mesh.rotation.y = a;
    mesh.userData['posicion'] = pos;
    group.add(mesh);
  }

  const sup = porPos.get('SUPERIOR');
  const inf = porPos.get('INFERIOR');
  if (sup) group.add(tapa(sup, ALTURA / 2, true));
  if (inf) group.add(tapa(inf, -ALTURA / 2, false));

  return group;
}

/**
 * Cuaternión que orienta el monolito para que {@code caraArriba} apunte hacia
 * arriba (+Y) y {@code caraFrente} hacia el frente (+Z). Ortogonaliza el frente
 * respecto de arriba para soportar cualquier combinación válida.
 */
export function quaternionOrientacion(caraArriba: Posicion, caraFrente: Posicion): THREE.Quaternion {
  const sUp = normalDe(caraArriba).normalize();
  const sFront = normalDe(caraFrente).normalize();
  const sRight = new THREE.Vector3().crossVectors(sUp, sFront).normalize();
  const sFrontOrto = new THREE.Vector3().crossVectors(sRight, sUp).normalize();
  const base = new THREE.Matrix4().makeBasis(sRight, sUp, sFrontOrto);
  const rot = base.clone().transpose();
  return new THREE.Quaternion().setFromRotationMatrix(rot);
}

export const DIMENSIONES = { RADIO, ALTURA };

/** Libera geometrías, materiales y texturas de un grupo para evitar leaks de GPU. */
export function disponerGrupo(root: THREE.Object3D): void {
  root.traverse((obj) => {
    const mesh = obj as THREE.Mesh;
    (mesh.geometry as THREE.BufferGeometry | undefined)?.dispose?.();
    const mat = mesh.material as THREE.Material | THREE.Material[] | undefined;
    const materiales = Array.isArray(mat) ? mat : mat ? [mat] : [];
    for (const m of materiales) {
      (m as THREE.MeshStandardMaterial).map?.dispose?.();
      m.dispose?.();
    }
  });
}
