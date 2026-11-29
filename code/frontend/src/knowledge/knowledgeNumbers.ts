import type { KnowledgeSection } from './section/KnowledgeSection.ts'
import { getKnowledgeChapters } from './section/knowledgeSectionTree.ts'

/**
 * Die Nummern vor den Überschriften der Wissensdatenbank (Nutzer 2026-11-29: „die nummer nsollen vor den überschriften
 * stehen“), z. B. „4 Lineare Algebra 1“, „4.7 Eigenwerte“, „4.7.6 Jordan-Normalform“. Eine Nummer besteht aus den
 * Plätzen entlang des Wegs, jeder ab 1:
 * - Kapitel: sein Platz unter den Kapiteln seiner Rubrik (Rubriken selbst haben keine Nummer, sie sind die Reiter).
 * - Unterkapitel: dazu sein Platz unter ALLEN Unterkapiteln seines Kapitels, so wie er im Wissensmanager steht; ein
 *   Unterkapitel, das noch keine Seite hat und deshalb beim Lesen fehlt, behält seine Nummer.
 * - Seite: dazu ihr Platz unter den Seiten, die an ihrem Ort zu sehen sind (beim Lesen: die veröffentlichten).
 * - Hat ein Kapitel keine Unterkapitel, folgt die Seite direkt auf das Kapitel („3.2“). Stehen in einem Kapitel MIT
 *   Unterkapiteln Seiten direkt im Kapitel, tragen sie an der Stelle des Unterkapitels die 0 („1.0.1“): So fallen sie
 *   nicht mit „1.1“, dem ersten Unterkapitel, zusammen.
 */

/** Die Stelle des Unterkapitels in der Nummer einer Seite, die in einem Kapitel mit Unterkapiteln direkt im Kapitel steht. */
const DIRECTLY_IN_CHAPTER_NUMBER = 0

/** Der Platz eines Kapitels unter den Kapiteln seiner Rubrik, ab 1; 0, wenn die Gliederung es nicht kennt. */
export function getKnowledgeChapterNumber(knowledgeSections: KnowledgeSection[], knowledgeChapter: KnowledgeSection): number {
  const chaptersOfRubric = getKnowledgeChapters(knowledgeSections, knowledgeChapter.rubricKey)
  const chapterIndex = chaptersOfRubric.findIndex((chapterOfRubric) => chapterOfRubric.id === knowledgeChapter.id)
  return chapterIndex + 1
}

/**
 * Die Teile der Nummer, unter denen die Seiten stehen, die direkt in einem Kapitel stehen: nur das Kapitel (`[3]`), in
 * einem Kapitel mit Unterkapiteln dazu die 0 (`[1, 0]`).
 */
export function getNumberPartsDirectlyInChapter(chapterNumber: number, chapterHasSubChapters: boolean): number[] {
  if (chapterHasSubChapters) {
    return [chapterNumber, DIRECTLY_IN_CHAPTER_NUMBER]
  }
  return [chapterNumber]
}

/** Eine Überschrift mit ihrer Nummer davor, z. B. `[4, 7]` und „Eigenwerte“ → „4.7 Eigenwerte“. */
export function formatNumberedTitle(numberParts: number[], title: string): string {
  const numberText = numberParts.join('.')
  return numberText + ' ' + title
}
