import * as THREE from 'three';

/**
 * Control de órbita mínimo (arrastrar para rotar la cámara, rueda para zoom),
 * sin depender de addons externos de three.js. Devuelve una función de limpieza.
 */
export function attachOrbit(
  camera: THREE.PerspectiveCamera,
  dom: HTMLElement,
  target: THREE.Vector3 = new THREE.Vector3(),
): () => void {
  let radius = camera.position.distanceTo(target);
  let theta = Math.atan2(camera.position.x - target.x, camera.position.z - target.z);
  let phi = Math.acos(Math.min(1, Math.max(-1, (camera.position.y - target.y) / radius)));
  let dragging = false;
  let lastX = 0;
  let lastY = 0;

  const update = () => {
    camera.position.set(
      target.x + radius * Math.sin(phi) * Math.sin(theta),
      target.y + radius * Math.cos(phi),
      target.z + radius * Math.sin(phi) * Math.cos(theta),
    );
    camera.lookAt(target);
  };

  const down = (e: PointerEvent) => {
    dragging = true;
    lastX = e.clientX;
    lastY = e.clientY;
    dom.style.cursor = 'grabbing';
  };
  const up = () => {
    dragging = false;
    dom.style.cursor = 'grab';
  };
  const move = (e: PointerEvent) => {
    if (!dragging) return;
    const dx = e.clientX - lastX;
    const dy = e.clientY - lastY;
    lastX = e.clientX;
    lastY = e.clientY;
    theta -= dx * 0.01;
    phi = Math.min(Math.PI - 0.05, Math.max(0.05, phi - dy * 0.01));
    update();
  };
  const wheel = (e: WheelEvent) => {
    e.preventDefault();
    radius = Math.min(40, Math.max(2, radius + e.deltaY * 0.01));
    update();
  };

  dom.addEventListener('pointerdown', down);
  window.addEventListener('pointerup', up);
  window.addEventListener('pointermove', move);
  dom.addEventListener('wheel', wheel, { passive: false });
  update();

  return () => {
    dom.removeEventListener('pointerdown', down);
    window.removeEventListener('pointerup', up);
    window.removeEventListener('pointermove', move);
    dom.removeEventListener('wheel', wheel);
  };
}
