import type { AccessRole } from './AccessRole.ts'

/**
 * „Jeder, auch ohne Anmeldung“: der feste Wert `gebiter.solr.reader-any-key` der `application.yaml` im Backend. Er ist
 * KEIN Recht aus den Stammdaten, steht aber an zwei Stellen dort, wo sonst der Key eines Rechts steht:
 * - bei „Wer liest“ eines Solr-Feldes (Nutzer 2026-11-27, z. B. die Felder einer Wissensseite);
 * - an den Rechten einer FileClass, dort nur mit „lesen“ (Nutzer 2026-11-29: „die fileclass sollte auch anonym lesen
 *   dürfen“, z. B. für Skripte an Wissensseiten).
 */
export const READER_ANY_KEY = 'ANY'

/**
 * Derselbe Wert in der Form eines Rechts, damit Auswahl, Matrix und Anzeige ihn wie ein Recht behandeln; er steht dort
 * ganz vorn.
 */
export const READER_ANY: AccessRole = {
  key: READER_ANY_KEY,
  displayName: { de: 'Alle, auch ohne Anmeldung' },
  listingPosition: 0,
}
