import type { MultilingualText } from '../language/MultilingualText.ts'

/** Die Texte des Moduls „Wissensdatenbank“ selbst, mehrsprachig angelegt. Die Texte einer Seite stehen in ihrem Dokument. */
export const KNOWLEDGE_TEXTS = {
  /** Name des Moduls im Subheader. */
  moduleTitle: { de: 'Wissensdatenbank' },
  /** Die Hauptseite `/wissen`: das Suchfeld (Platzhalter und Name für Screenreader). */
  searchPlaceholder: { de: 'In allen Seiten suchen, z. B. Brewster-Winkel' },
  searchLabel: { de: 'Wissensdatenbank durchsuchen' },
  /** Über den Treffern: wie viele Seiten treffen. */
  searchHitCountOne: { de: '1 Seite gefunden' },
  searchHitCountMany: { de: '{hitCount} Seiten gefunden' },
  /** Mehr Treffer, als die Liste zeigt. */
  searchHitCountShown: { de: 'die besten {shownCount} stehen hier' },
  /** Kein Treffer. */
  noSearchHit: { de: 'Keine Seite enthält alle Suchwörter.' },
  /** Name des Origins, wenn man aus den Treffern eine Seite öffnet („Zurück zu Suche“). */
  searchOriginLabel: { de: 'Suche' },
  /** Solange es keine Rubrik gibt. */
  noRubric: { de: 'Die Wissensdatenbank hat noch keine Inhalte.' },
  /** Adresse einer Rubrik, die es nicht gibt. */
  unknownRubric: { de: 'Diese Rubrik gibt es nicht.' },
  /** Adresse eines Kapitels, das es nicht gibt. */
  unknownChapter: { de: 'Dieses Kapitel gibt es nicht.' },
  /** Adresse einer Seite, die es im Kapitel nicht gibt (oder die nicht veröffentlicht ist). */
  unknownPage: { de: 'Diese Seite gibt es in diesem Kapitel nicht.' },
  /** Eine Rubrik ohne Kapitel. */
  noChapter: { de: 'In dieser Rubrik gibt es noch keine Kapitel.' },
  /** Ein Kapitel ohne veröffentlichte Seite. */
  noPage: { de: 'Noch keine Seiten.' },
  /** Fuß eines Kapitels: wie viele Seiten es hat. */
  pageCountOne: { de: '1 Seite' },
  pageCountMany: { de: '{pageCount} Seiten' },
  /** Nur für den Admin, nach dem Verschieben am Griff: was geordnet wurde, für den Toast „Reihenfolge gespeichert“. */
  orderLabelChapters: { de: 'Kapitel' },
  orderLabelSubChapters: { de: 'Unterkapitel' },
  orderLabelPages: { de: 'Seiten' },
  /** Nur für den Admin, oben auf jeder Seite: führt in den Editor der Seite im Wissensmanager. */
  editPage: { de: 'Seite bearbeiten' },
  /** Der Inhalt einer Seite ließ sich nicht lesen; dahinter steht die Stelle im Inhalt. */
  unreadableContent: { de: 'Der Inhalt dieser Seite lässt sich nicht anzeigen: {reason}' },
  /** Eine Seite in einer Fassung des Formats, die dieses Frontend noch nicht kennt. */
  unknownContentFormat: { de: 'Diese Seite ist in einem neueren Format geschrieben (Fassung {version}). Bitte die Anwendung neu laden.' },
  unknownEquation: { de: 'Zu dieser Gleichung gibt es keine veröffentlichte Seite.' },
  outdatedContentFormat: {
    de: 'Diese Seite ist noch in einem älteren Format gespeichert (Fassung {version}) und muss neu geschrieben werden.',
  },
} satisfies Record<string, MultilingualText>
