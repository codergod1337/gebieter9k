import { FORMULA_SELECTOR } from '../formula/FormulaView.tsx'

/**
 * Der Maßstab, mit dem eine Gleichung in ihre Zeile passt (Nutzer 2026-11-29: „können wir in sochen fällen wenn eine
 * gleichung nicht in eine zeile passt die schrift runterskalieren bis es dann reinpasst? etwas nicht lesen zu können
 * ist bei einer rechnung oder allgemein einer gleichung NICHT akzeptabel“). Anlass: In einer Zeile mit vier Produkten
 * schoben sich die Notiz der Umformung und der Abspiel-Knopf über die Gleichungsnummer.
 *
 * Gemessen wird an der gezeichneten Zeile. Verkleinert wird nur die Schrift der Formeln (beide Seiten, das
 * Relationszeichen, die Notiz); Knopf, Abstände und Nummer bleiben, wie sie sind. Deshalb zählt je Teil der Zeile, was
 * mit der Schrift schrumpft und was fest bleibt.
 */

/** So findet man in der Zeile einer Gleichung ihre Teile: `left`, `relation`, `right`, `whole` (ohne Relationszeichen), `number`. */
export const EQUATION_PART_ATTRIBUTE = 'data-equation-part'

/** Der Maßstab steht als CSS-Variable an der Zeile; base.css und animation.css rechnen die Schriftgrößen damit. */
export const EQUATION_SCALE_CSS_VARIABLE = '--blockcontent-equation-scale'

/** Volle Größe: Die Gleichung passt. */
export const FULL_EQUATION_SCALE = 1

/** Rechnerische Untergrenze, damit der Maßstab nie null oder negativ wird (z. B. solange die Zeile noch keine Breite hat). */
const LOWEST_EQUATION_SCALE = 0.05

/** Ein Pixel Luft, damit ein gerundeter Wert die Zeile nicht doch um Haaresbreite sprengt. */
const SPARE_PIXELS = 1

/** Die Breite eines Teils der Zeile: was mit der Schrift schrumpft (bei voller Größe) und was fest bleibt. */
type PartWidth = {
  scaledWidthAtFullSize: number
  fixedWidth: number
}

const NO_PART_WIDTH: PartWidth = { scaledWidthAtFullSize: 0, fixedWidth: 0 }

function findPart(rowElement: HTMLElement, partName: string): HTMLElement | null {
  return rowElement.querySelector<HTMLElement>('[' + EQUATION_PART_ATTRIBUTE + '="' + partName + '"]')
}

/** Eine Länge aus dem berechneten Stil in Pixeln; 0, wenn sie keine Zahl ist (`normal`, `auto`). */
function readPixels(lengthText: string): number {
  const pixels = Number.parseFloat(lengthText)
  if (!Number.isFinite(pixels)) {
    return 0
  }
  return pixels
}

/** Der Maßstab, der gerade an der Zeile steht; volle Größe, wenn keiner gesetzt ist. */
export function readAppliedEquationScale(rowElement: HTMLElement): number {
  const scaleText = rowElement.style.getPropertyValue(EQUATION_SCALE_CSS_VARIABLE)
  const appliedScale = Number.parseFloat(scaleText)
  if (!Number.isFinite(appliedScale) || appliedScale <= 0) {
    return FULL_EQUATION_SCALE
  }
  return appliedScale
}

/**
 * Misst einen Teil der Zeile aus. Seine Breite ist die seiner Kinder samt den Abständen dazwischen (der Teil selbst kann
 * schmaler sein als sein Inhalt, wenn der Inhalt übersteht). Mit der Schrift schrumpfen die Formeln darin.
 */
function measurePart(partElement: HTMLElement | null, appliedScale: number): PartWidth {
  if (partElement === null) {
    return NO_PART_WIDTH
  }
  const childElements = [...partElement.children]
  let contentWidth = 0
  for (const childElement of childElements) {
    contentWidth = contentWidth + childElement.getBoundingClientRect().width
  }
  if (childElements.length > 1) {
    const partStyle = window.getComputedStyle(partElement)
    const gapWidth = readPixels(partStyle.columnGap)
    contentWidth = contentWidth + gapWidth * (childElements.length - 1)
  }
  let formulaWidth = 0
  for (const formulaElement of partElement.querySelectorAll<HTMLElement>(FORMULA_SELECTOR)) {
    formulaWidth = formulaWidth + formulaElement.getBoundingClientRect().width
  }
  const scaledWidthAtFullSize = formulaWidth / appliedScale
  const fixedWidth = Math.max(0, contentWidth - formulaWidth)
  return { scaledWidthAtFullSize, fixedWidth }
}

/**
 * Der größte Maßstab, mit dem ein Teil in den Platz passt, der ihm zusteht. `shrinkingShare` ist, was vom Platz selbst
 * mit der Schrift schrumpft (die halbe Breite des Relationszeichens, das zwischen den Seiten steht).
 */
function calculatePartScale(partWidth: PartWidth, availableWidth: number, shrinkingShare: number): number {
  if (partWidth.scaledWidthAtFullSize <= 0) {
    return FULL_EQUATION_SCALE
  }
  const widthForFormulas = availableWidth - partWidth.fixedWidth
  return widthForFormulas / (partWidth.scaledWidthAtFullSize + shrinkingShare)
}

/**
 * Der Maßstab für die Zeile einer Gleichung, so wie sie gerade gezeichnet ist: 1, wenn alles passt, sonst so viel
 * kleiner, dass linke Seite, Zeichen, rechte Seite samt Zusatz und die Nummer nebeneinander Platz haben. `null`, solange
 * die Zeile keine Breite hat (nicht zu sehen).
 */
export function calculateEquationFitScale(rowElement: HTMLElement): number | null {
  const rowStyle = window.getComputedStyle(rowElement)
  const rowPadding = readPixels(rowStyle.paddingLeft) + readPixels(rowStyle.paddingRight)
  const rowWidth = rowElement.clientWidth - rowPadding
  if (rowWidth <= 0) {
    return null
  }
  const appliedScale = readAppliedEquationScale(rowElement)

  let numberWidth = 0
  const numberElement = findPart(rowElement, 'number')
  if (numberElement !== null) {
    const numberStyle = window.getComputedStyle(numberElement)
    const numberMargin = readPixels(numberStyle.marginLeft) + readPixels(numberStyle.marginRight)
    numberWidth = numberElement.getBoundingClientRect().width + numberMargin
  }
  const freeWidth = rowWidth - numberWidth - SPARE_PIXELS

  let fitScale = FULL_EQUATION_SCALE
  const wholeElement = findPart(rowElement, 'whole')
  if (wholeElement !== null) {
    const wholeWidth = measurePart(wholeElement, appliedScale)
    fitScale = calculatePartScale(wholeWidth, freeWidth, 0)
  } else {
    // beide Seiten bekommen gleich viel Platz: die Hälfte dessen, was das Zeichen in der Mitte übrig lässt
    let relationWidthAtFullSize = 0
    const relationElement = findPart(rowElement, 'relation')
    if (relationElement !== null) {
      relationWidthAtFullSize = relationElement.getBoundingClientRect().width / appliedScale
    }
    const halfRelationWidth = relationWidthAtFullSize / 2
    const halfFreeWidth = freeWidth / 2
    const leftWidth = measurePart(findPart(rowElement, 'left'), appliedScale)
    const rightWidth = measurePart(findPart(rowElement, 'right'), appliedScale)
    const leftScale = calculatePartScale(leftWidth, halfFreeWidth, halfRelationWidth)
    const rightScale = calculatePartScale(rightWidth, halfFreeWidth, halfRelationWidth)
    fitScale = Math.min(leftScale, rightScale)
  }

  if (fitScale >= FULL_EQUATION_SCALE) {
    return FULL_EQUATION_SCALE
  }
  return Math.max(LOWEST_EQUATION_SCALE, fitScale)
}
