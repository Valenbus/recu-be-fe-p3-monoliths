export type Figura = 'CIRCULO' | 'TRIANGULO' | 'CUADRADO' | 'ROMBO' | 'ESTRELLA' | 'HEXAGONO';

export type Color = 'ROJO' | 'AZUL' | 'VERDE' | 'AMARILLO' | 'VIOLETA' | 'NARANJA';

export type Posicion =
  | 'SUPERIOR' | 'INFERIOR'
  | 'LATERAL_1' | 'LATERAL_2' | 'LATERAL_3'
  | 'LATERAL_4' | 'LATERAL_5' | 'LATERAL_6';

export type EstadoPartida = 'EN_CURSO' | 'GANADA';

export interface Cara {
  posicion: Posicion;
  figura: Figura;
  color: Color;
}

export interface Monolito {
  id: number;
  orden: number;
  caras: Cara[];
}

export interface Colocacion {
  nivel: number;
  monolito: Monolito;
  caraArriba: Posicion;
  caraFrente: Posicion;
}

export interface Partida {
  id: number;
  estado: EstadoPartida;
  altura: number;
  disponibles: Monolito[];
  torre: Colocacion[];
}

export interface ResultadoJugada {
  valida: boolean;
  ganada: boolean;
  partida: Partida;
}

export interface PartidaResumen {
  id: number;
  estado: EstadoPartida;
  altura: number;
}

export interface CrearColocacion {
  monolitoId: number;
  caraArriba: Posicion;
  caraFrente: Posicion;
}

export interface TokenResponse {
  token: string;
  tipo: string;
}

export const FIGURAS: Figura[] = ['CIRCULO', 'TRIANGULO', 'CUADRADO', 'ROMBO', 'ESTRELLA', 'HEXAGONO'];
export const POSICIONES: Posicion[] = [
  'SUPERIOR', 'INFERIOR', 'LATERAL_1', 'LATERAL_2', 'LATERAL_3', 'LATERAL_4', 'LATERAL_5', 'LATERAL_6',
];

/** Cara físicamente opuesta (SUPERIOR<->INFERIOR, LATERAL_i<->LATERAL_i+3). */
export function opuesta(p: Posicion): Posicion {
  const map: Record<Posicion, Posicion> = {
    SUPERIOR: 'INFERIOR', INFERIOR: 'SUPERIOR',
    LATERAL_1: 'LATERAL_4', LATERAL_2: 'LATERAL_5', LATERAL_3: 'LATERAL_6',
    LATERAL_4: 'LATERAL_1', LATERAL_5: 'LATERAL_2', LATERAL_6: 'LATERAL_3',
  };
  return map[p];
}

/** Posiciones perpendiculares a la dada (candidatas a "frente"). */
export function perpendiculares(arriba: Posicion): Posicion[] {
  const op = opuesta(arriba);
  return POSICIONES.filter((p) => p !== arriba && p !== op);
}
