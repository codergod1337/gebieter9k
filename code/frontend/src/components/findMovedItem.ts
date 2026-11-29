/** Das Element, das in einer Liste an einen anderen Platz gezogen wurde: sein Key und sein neuer Platz, ab 1. */
export type MovedItem = {
  key: string
  listingPosition: number
}

/**
 * Findet in zwei Reihenfolgen derselben Keys das EINE Element, das verschoben wurde. Drag and Drop bewegt immer genau
 * eines, die anderen rücken nur auf. Damit lässt sich eine neue Reihenfolge als Änderung an einem einzigen Element
 * speichern (sein neuer Platz), statt die ganze Liste zu schicken.
 *
 * @returns `null`, wenn sich nichts geändert hat oder sich die Reihenfolgen nicht durch EIN verschobenes Element erklären
 */
export function findMovedItem(keysBefore: string[], keysAfter: string[]): MovedItem | null {
  if (keysBefore.length !== keysAfter.length) {
    return null
  }
  let firstDifferentIndex = -1
  for (let index = 0; index < keysBefore.length; index = index + 1) {
    if (keysBefore[index] !== keysAfter[index]) {
      firstDifferentIndex = index
      break
    }
  }
  if (firstDifferentIndex < 0) {
    return null
  }
  // An der ersten Stelle, die sich unterscheidet: Entweder ist das Element, das vorher dort stand, nach hinten
  // gewandert, oder das, das jetzt dort steht, kam von hinten. Ohne das verschobene Element sind beide Listen gleich.
  const candidateKeys = [keysBefore[firstDifferentIndex], keysAfter[firstDifferentIndex]]
  for (const candidateKey of candidateKeys) {
    const otherKeysBefore = keysBefore.filter((key) => key !== candidateKey)
    const otherKeysAfter = keysAfter.filter((key) => key !== candidateKey)
    const othersUnchanged = otherKeysBefore.every((key, index) => key === otherKeysAfter[index])
    if (othersUnchanged) {
      const listingPosition = keysAfter.indexOf(candidateKey) + 1
      return { key: candidateKey, listingPosition }
    }
  }
  return null
}
