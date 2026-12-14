import type { AgeGroup, FieldSize, MaterialType, Topic } from '../api/library'

/** Deutsche Anzeigenamen für die Werte aus dem Backend. */
export const TOPIC_LABELS: Record<Topic, string> = {
  AUFWAERMEN: 'Aufwärmen',
  PASSSPIEL: 'Passspiel',
  BALLKONTROLLE: 'Ballkontrolle',
  DRIBBLING: 'Dribbling',
  TORABSCHLUSS: 'Torabschluss',
  ZWEIKAMPF: 'Zweikampf',
  UMSCHALTSPIEL: 'Umschaltspiel',
  PRESSING: 'Pressing',
  SPIELAUFBAU: 'Spielaufbau',
  SPIELFORM: 'Spielform',
  KOORDINATION: 'Koordination',
  KONDITION: 'Kondition',
  TORWART: 'Torwart',
}

export const AGE_GROUP_LABELS: Record<AgeGroup, string> = {
  U7: 'U7 (Bambini)',
  U9: 'U9 (F-Jugend)',
  U11: 'U11 (E-Jugend)',
  U13: 'U13 (D-Jugend)',
  U15: 'U15 (C-Jugend)',
  U17: 'U17 (B-Jugend)',
  U19: 'U19 (A-Jugend)',
  SENIOREN: 'Erwachsene',
  ALLE: 'Alle Altersklassen',
}

export const FIELD_SIZE_LABELS: Record<FieldSize, string> = {
  VIERTEL: 'Viertelplatz',
  HALB: 'Halber Platz',
  GANZ: 'Ganzer Platz',
}

export const MATERIAL_LABELS: Record<MaterialType, string> = {
  HUETCHEN: 'Hütchen',
  BALL: 'Bälle',
  MINITOR: 'Minitore',
  TOR: 'Große Tore',
  LEIBCHEN: 'Leibchen',
  STANGE: 'Stangen',
  KOORDINATIONSLEITER: 'Koordinationsleitern',
  RINGE: 'Ringe',
}

export interface Option<T> {
  label: string
  value: T
}

/** Macht aus einer Label-Tabelle eine Liste für Auswahlfelder (Select). */
export function toOptions<T extends string>(labels: Record<T, string>): Option<T>[] {
  return (Object.keys(labels) as T[]).map((value) => ({ value, label: labels[value] }))
}

/** „8–12 Spieler“ bzw. „10 Spieler“ */
export function playersLabel(min: number, max: number): string {
  return min === max ? `${min} Spieler` : `${min}–${max} Spieler`
}
