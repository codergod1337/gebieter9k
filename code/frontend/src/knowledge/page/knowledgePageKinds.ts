import { getTextInCurrentLanguage } from '../../language/getTextInCurrentLanguage.ts'
import type { MultilingualText } from '../../language/MultilingualText.ts'
import { getKnowledgePageText, type KnowledgePageDocument, type KnowledgeSolrFieldNameSet } from './KnowledgePageDocument.ts'

/**
 * Die Art einer Wissensseite (Feld `pageKind`, Enum `KnowledgePageKind` im Backend): Theorie oder Übung (Nutzer
 * 2026-11-29: „die übungsseiten bitte einheitlich mit einem eigenen symbol kennzeichnen, dass man sofort sieht ob es
 * sich um eine theorie seite oder übungsseite handelt“). Jede Art hat genau EIN Symbol; es steht überall, wo eine Seite
 * genannt wird ({@link KnowledgePageKindMark}). Die Art steht im Dokument der Seite, sie wird nie aus dem Titel
 * erraten. Eine weitere Art ist ein weiterer Eintrag hier und ein weiterer Wert im Enum des Backends.
 */

/** Die Arten in der Reihenfolge der Auswahl. */
export const KNOWLEDGE_PAGE_KINDS: string[] = ['THEORY', 'EXERCISE']

/** Die Art einer Seite, die das Feld nicht trägt, und die Vorgabe beim Anlegen. */
export const KNOWLEDGE_PAGE_KIND_THEORY = 'THEORY'

/** Wie eine Art aussieht: ihr Symbol, ihr Name in Worten (nie der Wert selbst) und die Klasse für ihre Farbe im Theme. */
export type KnowledgePageKindLook = {
  iconClassName: string
  /** Kurz, für eine Auswahl: „Theorie“, „Übung“. */
  label: string
  /** Für den Hinweis am Symbol: „Theorieseite“, „Übungsseite“. */
  hint: string
  markClassName: string
}

const KNOWLEDGE_PAGE_KIND_TEXTS = {
  theoryLabel: { de: 'Theorie' },
  theoryHint: { de: 'Theorieseite: erklärt ein Thema' },
  exerciseLabel: { de: 'Übung' },
  exerciseHint: { de: 'Übungsseite: Aufgaben mit Ansatz und Lösung' },
} satisfies Record<string, MultilingualText>

/** Die Art einer Seite aus ihrem Dokument; ohne Wert oder mit einem unbekannten Wert gilt sie als Theorie. */
export function getKnowledgePageKind(knowledgePage: KnowledgePageDocument, fieldNames: KnowledgeSolrFieldNameSet): string {
  const pageKind = getKnowledgePageText(knowledgePage, fieldNames.pageKind)
  if (pageKind !== null && KNOWLEDGE_PAGE_KINDS.includes(pageKind)) {
    return pageKind
  }
  return KNOWLEDGE_PAGE_KIND_THEORY
}

/** Wie eine Art aussieht. Eine unbekannte Art sieht aus wie Theorie. */
export function getKnowledgePageKindLook(pageKind: string): KnowledgePageKindLook {
  if (pageKind === 'EXERCISE') {
    return {
      iconClassName: 'bi bi-clipboard-check',
      label: getTextInCurrentLanguage(KNOWLEDGE_PAGE_KIND_TEXTS.exerciseLabel),
      hint: getTextInCurrentLanguage(KNOWLEDGE_PAGE_KIND_TEXTS.exerciseHint),
      markClassName: 'knowledge-page-kind-mark knowledge-page-kind-exercise',
    }
  }
  return {
    iconClassName: 'bi bi-book',
    label: getTextInCurrentLanguage(KNOWLEDGE_PAGE_KIND_TEXTS.theoryLabel),
    hint: getTextInCurrentLanguage(KNOWLEDGE_PAGE_KIND_TEXTS.theoryHint),
    markClassName: 'knowledge-page-kind-mark knowledge-page-kind-theory',
  }
}
