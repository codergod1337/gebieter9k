import type { InlineNode } from '../inline/InlineNode.ts'
import type { FigureBoundingBox } from '../figure/FigureBoundingBox.ts'

/** Eine ContentBox mit Titel: ihre Elemente untereinander. */
export type ContentBoxElement = {
  type: 'CONTENT_BOX'
  title: string
  elements: ContentElement[]
}

/** Ein Aufklapper: sein Titel als Knopf, sein Inhalt erst nach einem Klick. */
export type CollapsibleElement = {
  type: 'COLLAPSIBLE'
  /** Die feste Kennung (UUID): Unter ihr steht in der Adresse, ob er offen ist. */
  guid: string
  title: string
  elements: ContentElement[]
}

/** Eine Zwischenüberschrift. */
export type HeadingElement = {
  type: 'HEADING'
  text: string
}

/** Ein Absatz Text mit Auszeichnung (fett, kursiv, Links, Formeln mitten im Satz). */
export type ParagraphElement = {
  type: 'PARAGRAPH'
  /** Der Text, wie er getippt ist. */
  text: string
  /** Derselbe Text, gelesen: seine Stücke zum Zeichnen. */
  inlines: InlineNode[]
}

/** Ein hervorgehobener Hinweis, z. B. „Vorsicht beim Winkel“. */
export type HintElement = {
  type: 'HINT'
  text: string
  inlines: InlineNode[]
}

/** Eine Liste: Punkte untereinander, mit Punkt davor oder nummeriert; jeder Punkt ein Text mit Auszeichnung. */
export type ListElement = {
  type: 'LIST'
  ordered: boolean
  items: InlineNode[][]
}

/** Eine Gleichung in ihrer eigenen Zeile. */
export type EquationElement = {
  type: 'EQUATION'
  /** Die feste Kennung (UUID); sie bleibt, auch wenn sich die Nummer verschiebt. */
  guid: string
  /** Die laufende Nummer im Inhalt, ab 1. */
  number: number
  latex: string
}

/** Eine Figur: eine Skizze oder ein Plot, gezeichnet aus ihrem Text. */
export type FigureElement = {
  type: 'FIGURE'
  /** Die Figur als Text in der Sprache der Zeichenbibliothek. */
  code: string
  boundingBox: FigureBoundingBox
  /** Breite geteilt durch Höhe des Felds. */
  aspectRatio: number
}

/** Ein Code-Block: Quelltext in einer Sprache, gefärbt angezeigt, z. B. ein Ausschnitt aus einer Datei des Projekts. */
export type CodeElement = {
  type: 'CODE'
  /** Der Key der Sprache (`code/codeLanguages.ts`), z. B. `java`. */
  language: string
  /** Was über dem Block steht, z. B. der Pfad der Datei; leer: nur die Sprache. */
  title: string
  code: string
}

/** Ein Element eines Inhalts, fertig zum Zeichnen. Es entsteht aus seinem JSON ({@link ElementReader}). */
export type ContentElement =
  | ContentBoxElement
  | CollapsibleElement
  | HeadingElement
  | ParagraphElement
  | HintElement
  | ListElement
  | EquationElement
  | FigureElement
  | CodeElement

/** Ein Element dieser Art, z. B. `ContentElementOfType<'EQUATION'>`. */
export type ContentElementOfType<Type extends ContentElement['type']> = Extract<ContentElement, { type: Type }>
