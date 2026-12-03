import hljs from 'highlight.js/lib/core'
import bash from 'highlight.js/lib/languages/bash'
import css from 'highlight.js/lib/languages/css'
import dockerfile from 'highlight.js/lib/languages/dockerfile'
import java from 'highlight.js/lib/languages/java'
import javascript from 'highlight.js/lib/languages/javascript'
import json from 'highlight.js/lib/languages/json'
import nginx from 'highlight.js/lib/languages/nginx'
import plaintext from 'highlight.js/lib/languages/plaintext'
import properties from 'highlight.js/lib/languages/properties'
import sql from 'highlight.js/lib/languages/sql'
import typescript from 'highlight.js/lib/languages/typescript'
import xml from 'highlight.js/lib/languages/xml'
import yaml from 'highlight.js/lib/languages/yaml'

// Nur die Sprachen aus codeLanguages.ts, damit das Bundle nicht alle Sprachen von highlight.js mitbringt
hljs.registerLanguage('bash', bash)
hljs.registerLanguage('css', css)
hljs.registerLanguage('dockerfile', dockerfile)
hljs.registerLanguage('java', java)
hljs.registerLanguage('javascript', javascript)
hljs.registerLanguage('json', json)
hljs.registerLanguage('nginx', nginx)
hljs.registerLanguage('plaintext', plaintext)
hljs.registerLanguage('properties', properties)
hljs.registerLanguage('sql', sql)
hljs.registerLanguage('typescript', typescript)
hljs.registerLanguage('xml', xml)
hljs.registerLanguage('yaml', yaml)

/**
 * Der Code als HTML mit Farbklassen (`hljs-keyword`, `hljs-string`, …), gefärbt nach seiner Sprache. highlight.js setzt
 * jedes Zeichen des Codes maskiert ein (`<` wird `&lt;`); heraus kommen nur `span`-Elemente mit Klassen. Die Farben
 * stehen im Theme.
 */
export function highlightCode(code: string, languageKey: string): string {
  const highlightResult = hljs.highlight(code, { language: languageKey, ignoreIllegals: true })
  return highlightResult.value
}
