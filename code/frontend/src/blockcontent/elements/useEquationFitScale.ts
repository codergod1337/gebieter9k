import { type RefObject, useLayoutEffect, useRef, useState } from 'react'
import { calculateEquationFitScale, FULL_EQUATION_SCALE, readAppliedEquationScale } from './equationFitScale.ts'

/** Rückmeldung von {@link useEquationFitScale}. */
export type EquationFitScale = {
  /** Für die Zeile der Gleichung. */
  rowRef: RefObject<HTMLDivElement | null>
  /** Der Maßstab ihrer Formeln: 1, wenn alles in die Zeile passt, sonst kleiner. */
  fitScale: number
}

/** Ab diesem Unterschied gilt ein neu gemessener Maßstab als anderer (darunter bliebe das Bild gleich, nur die Rechnung liefe weiter). */
const SCALE_TOLERANCE = 0.004

/**
 * Hält den Maßstab der Zeile einer Gleichung so, dass sie in ihre Breite passt: gemessen nach dem Zeichnen und wieder,
 * sobald sich die Zeile oder einer ihrer Teile in der Größe ändert (Fenster, Schriften der Formeln geladen, die Notiz
 * einer Umformung kommt dazu oder verschwindet). Wird die Zeile breiter, wächst die Schrift wieder bis zur vollen Größe.
 *
 * `rowLayout` nennt den Aufbau der Zeile (mit oder ohne Relationszeichen): Wechselt er, hat die Zeile andere Teile, und
 * sie werden neu beobachtet.
 */
export function useEquationFitScale(rowLayout: string): EquationFitScale {
  const rowRef = useRef<HTMLDivElement>(null)
  const [fitScale, setFitScale] = useState(FULL_EQUATION_SCALE)

  useLayoutEffect(() => {
    const rowElement = rowRef.current
    if (rowElement === null) {
      return
    }
    const observedRowElement: HTMLDivElement = rowElement

    function fitEquation() {
      const calculatedScale = calculateEquationFitScale(observedRowElement)
      if (calculatedScale === null) {
        return
      }
      // verglichen wird mit dem Maßstab, der gerade an der Zeile steht: mit ihm wurde gemessen
      const appliedScale = readAppliedEquationScale(observedRowElement)
      if (Math.abs(calculatedScale - appliedScale) > SCALE_TOLERANCE) {
        setFitScale(calculatedScale)
      }
    }

    fitEquation()
    if (typeof ResizeObserver === 'undefined') {
      return
    }
    const resizeObserver = new ResizeObserver(fitEquation)
    resizeObserver.observe(observedRowElement)
    for (const partElement of observedRowElement.children) {
      resizeObserver.observe(partElement)
    }
    return () => resizeObserver.disconnect()
  }, [rowLayout])

  return { rowRef, fitScale }
}
