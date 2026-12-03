import type { MultilingualText } from '../../language/MultilingualText.ts'

/** Eine Sprache, in der ein Code-Block stehen kann: ihr Key (derselbe Name wie bei highlight.js) und wie sie heißt. */
export type CodeLanguage = {
  key: string
  label: MultilingualText
}

/**
 * Die Sprachen der Code-Blöcke, in der Reihenfolge der Auswahl im Editor. Genau diese registriert
 * `codeHighlighter.ts` bei highlight.js; eine neue Sprache braucht dort ihre Zeile und hier ihren Eintrag.
 */
export const CODE_LANGUAGES: CodeLanguage[] = [
  { key: 'java', label: { de: 'Java' } },
  { key: 'typescript', label: { de: 'TypeScript' } },
  { key: 'javascript', label: { de: 'JavaScript' } },
  { key: 'xml', label: { de: 'HTML / XML' } },
  { key: 'css', label: { de: 'CSS' } },
  { key: 'yaml', label: { de: 'YAML' } },
  { key: 'json', label: { de: 'JSON' } },
  { key: 'sql', label: { de: 'SQL' } },
  { key: 'bash', label: { de: 'Shell' } },
  { key: 'properties', label: { de: 'Properties' } },
  { key: 'dockerfile', label: { de: 'Dockerfile' } },
  { key: 'nginx', label: { de: 'nginx' } },
  { key: 'plaintext', label: { de: 'Text' } },
]

/** Die Sprache zu ihrem Key; `null`, wenn es sie nicht gibt. */
export function findCodeLanguage(languageKey: string): CodeLanguage | null {
  const foundLanguage = CODE_LANGUAGES.find((codeLanguage) => codeLanguage.key === languageKey)
  return foundLanguage ?? null
}
