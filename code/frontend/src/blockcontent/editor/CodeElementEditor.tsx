import Form from 'react-bootstrap/Form'
import { AutoSizeTextArea } from '../../components/AutoSizeTextArea.tsx'
import { getTextInCurrentLanguage } from '../../language/getTextInCurrentLanguage.ts'
import { CODE_LANGUAGES } from '../code/codeLanguages.ts'
import { BLOCK_CONTENT_EDITOR_TEXTS } from './blockContentEditorTexts.ts'
import type { ElementEditorProps } from './ElementEditorProps.ts'

/**
 * Ein Code-Block im Editor: Sprache und Titel in einer Zeile, darunter der Quelltext. Wie er gefärbt aussieht, steht in
 * derselben Zeile rechts, in der fertigen Anzeige.
 */
export function CodeElementEditor({ element, onChange }: ElementEditorProps<'CODE'>) {
  const languageLabel = getTextInCurrentLanguage(BLOCK_CONTENT_EDITOR_TEXTS.codeLanguage)
  const titleLabel = getTextInCurrentLanguage(BLOCK_CONTENT_EDITOR_TEXTS.codeTitle)
  return (
    <>
      <div className="blockcontent-editor-row blockcontent-editor-row-wrap">
        <Form.Select
          size="sm"
          className="blockcontent-editor-code-language"
          aria-label={languageLabel}
          value={element.language}
          onChange={(changeEvent) => onChange({ ...element, language: changeEvent.target.value })}
        >
          {CODE_LANGUAGES.map((codeLanguage) => (
            <option key={codeLanguage.key} value={codeLanguage.key}>
              {getTextInCurrentLanguage(codeLanguage.label)}
            </option>
          ))}
        </Form.Select>
        <Form.Control
          size="sm"
          className="blockcontent-editor-code-title"
          aria-label={titleLabel}
          placeholder={titleLabel}
          value={element.title}
          onChange={(changeEvent) => onChange({ ...element, title: changeEvent.target.value })}
        />
      </div>
      <AutoSizeTextArea
        label={getTextInCurrentLanguage(BLOCK_CONTENT_EDITOR_TEXTS.codeText)}
        className="blockcontent-editor-code"
        value={element.code}
        onChange={(changedCode) => onChange({ ...element, code: changedCode })}
      />
    </>
  )
}
