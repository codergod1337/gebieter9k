# Inhalte aus Elementen (`blockcontent`)

> Von Hand geschrieben am 2026-11-27, zusammen mit dem Code. Fassung 2 des Formats (am selben Tag hat sie Fassung 1 abgelöst).

Das allgemeine Format der Plattform für Inhalte, die mehr sind als Text: ContentBoxen, Abschnitte dazwischen, Absätze, Listen, Hinweise, nummerierte Gleichungen, Aufklapper, Figuren (Skizzen und Plots), dazu Animationen zwischen den Gleichungen. Mit Leser, Anzeige und Editor. Entstanden für die Wissensdatenbank, aber bewusst unabhängig von ihr.

- **Paket:** [`code/frontend/src/blockcontent/`](../code/frontend/src/blockcontent/) (global)
- **Gespeichert** wird ein Inhalt als EIN JSON-Text. Das Backend prüft nur, dass er ein JSON-Objekt ist; gelesen und gezeichnet wird er im Frontend.
- **Genutzt von:** den Seiten der Wissensdatenbank (Feld `content` im Kern [`KNOWLEDGE`](solr-cores/KNOWLEDGE.md), `contentFormatVersion` 2), Editor im Wissensmanager.
- **Formeln** setzt und bearbeitet die Bibliothek [MathLive](https://mathlive.io) (`mathlive` 0.111.4, MIT, exakt gepinnt in `package.json`). Sie steckt nur im Ordner `formula/`.
- **Figuren** zeichnet die Bibliothek [JSXGraph](https://jsxgraph.org) (`jsxgraph` 1.14.3, MIT oder LGPL, exakt gepinnt). Sie steckt nur im Ordner `figure/`.

## Vorgaben des Nutzers (2026-11-27, wörtlich)

| Vorgabe | Was daraus folgt |
|---|---|
| „ich würde das gerne als allgemeinen richtext editor nutzen wollen, wenn wir uns schon die mühe machen so ein ding anzulegen dann gleich richtig“ | Paket global, nichts darin kennt die Wissensdatenbank. |
| „du sollst nicht ein modell anhand des inhalts entwerfen“, „wir wollen da später formaln und herleitungen aus der elektrodynamik und quantenmechanik abbilden“ | Kein eigenes Formel-Modell: Eine Formel ist LaTeX. Fassung 1 (Term-Baum, eigene Tipp-Schreibweise, „Größen“, Baustein „Rechnung“) ist gelöscht. |
| „normales latex hilf uns nichts, denn wir sollten jedem element eine id mitgeben KÖNNEN, genau dann wenn es in eine animation muss“, „ich will das rad auch nciht neu erfinden müssen“, „einen formeleditor innerhalb vom richtexteditor“ | MathLive als Formelfeld; ein Teil bekommt seine id über den Befehl `\htmlData{id=…}{…}`, den MathLive mitbringt. |
| „eine übersicht wie viele gleichungen wir auf einer seite haben, latex style“ | Jede Gleichung hat ihre laufende Nummer (1), (2), …; der Editor zeigt die Zahl, das Popup „Animationen“ die Liste. |
| „wir definieren immer die ganze seite in einem solr wissens dokument! sprich contentboxen und zwischen abschnitte oder sonstiges muss auch im richtext abbildbar sein“ | Die ContentBox ist ein Element; was auf oberster Ebene nicht in einer ContentBox steht, ist ein Abschnitt dazwischen. Elemente UND Animationen stehen im selben JSON. |
| „wir haben formeln und eine hand voll html elemente die animationen benötigen wir ja in einem separaten modul. sprich wir müssen ja nur die gleichungsnummer angeben und dann welches element mit welcher id sich wie in der nächsten gleichungsnummer verhält, das hat aber nichts im editor zu suchen, dort definiere ich nur die ids der elemente und animationen stelle ich mir in einem popup vor“ | Ordner `animation/` für sich; die Elemente und ihr Editor wissen nichts von Animationen; festgelegt wird im Popup „Animationen“. |
| „darstellung viel besser ich will aber im editor kein inbox gescrolle! wir zeigen beim bearbeiten immer contenbox NENNE DEN […] KASTEN AUCH CONTENTBOX!!! und eine kontentbox rechts hat links davon den code/ bzw den inhalt der sie definiert. wir machen nur einen scrollbalken auf der hauptansicht. den editor will ich selbst nicht in einer contenbox angezeigt haben, denn da wollen wir den maximalen platz“ | Das Element heißt überall ContentBox (im Format `CONTENT_BOX`). Der Editor ist eine Folge von Zeilen (links Definition, rechts das Element), ohne eigene Scrollbereiche, nicht in einer ContentBox, über die ganze Breite. |
| „wie wir komplexere skizzen anlegen. vielleicht benötigen wir da auch noch die einere oder andere biliothek. zum beispiel spektrallinien einzeichnen können oder die bolzmannverteilung plotten oder der efeld in einem leiter oder die ortskurve eines pendels plotten […] oder doppelspaltexperiment“, auf den Vorschlag JSXGraph: „ja bau das mal ein“ | Element `FIGURE`: eine Figur ist ein Text in der Sprache von JSXGraph. Die Skizze aus Fassung 1 (fünf feste Elementarten) ist dafür gelöscht. |
| „gleichungen referenzieren BENÖTIGEN WIR! ich möchte die auch verlinken. sprich eine gleichung bewkommt eine guid intern und im frontened zählen wir einfach laufend je seite durch“; „stelle dann auch sicher dass eine seite also das solr doc ein eigenes multivalued feld hat mit den gleichungs-guids dann können wir eine gleichung serverweit referenzieren […] das bietet sich dann auch für code snippet sehr gut an“ | Gleichung und Aufklapper tragen `guid` (UUID) statt `id`; Verweis im Text, Anker, Sprung über die GUID; Feld `equationGuids` im Solr-Dokument. |
| „nur als info für dich, wir müssen auch 3d skizzen darstellen können. das ist für molekülphysik strukturen und orbitale zwingend nötig“ (2026-11-29) | Räumliche Figuren gehen mit der vorhandenen Bibliothek (siehe „Figuren“, „Räumlich“); ob das für Moleküle und Orbitale reicht, ist offen (Punkt 5 unter „Offen“). |
| „alles was mit animation zu tun hat bitte in eine eigene animation.css, das will ich weder in base noch in default css haben“ | [`src/styles/animation.css`](../code/frontend/src/styles/animation.css): Maße UND Farben des Animations-Moduls. |

## Aufbau des Pakets

Jeder Ordner hat eine Aufgabe; die Pfeile zeigen, wer wen kennt.

| Ordner | Aufgabe | kennt |
|---|---|---|
| `formula/` | Formel setzen (`FormulaView`), Formel tippen und einem Teil eine id geben (`FormulaField`, `FormulaPopup`), ids im LaTeX lesen und entfernen (`formulaIds.ts`), eine Gleichung an ihrem Relationszeichen teilen (`splitLatexAtRelation.ts`). MathLive steckt hinter `FormulaRenderer` (`MathLiveFormulaRenderer.ts`) und `MathLiveFormulaFieldModule.ts`; beides wird erst geladen, wenn die erste Formel bzw. das erste Formelfeld erscheint. | nichts aus dem Paket |
| `inline/` | Text mit Auszeichnung lesen (`InlineMarkupParser`) und zeichnen (`InlineTextView`), Verweis auf eine Gleichung (`EquationReferenceLink.tsx`; woher er Nummer und Sprung kennt: `InlineReferenceContext.ts`). | `formula/`, `equationAnchor.ts` |
| `figure/` | Figur zeichnen (`FigureView.tsx`: DIE Anzeige jeder Skizze und jedes Plots), ihr Ausschnitt (`FigureBoundingBox.ts`). JSXGraph steckt hinter `JsxGraphFigureModule.ts` und wird erst geladen, wenn die erste Figur erscheint (259 kB gepackt). | nichts aus dem Paket |
| `elements/` | Die Elemente: JSON (`ElementJson.ts`), Modell (`ContentElement.ts`), Leser (`ElementReader.ts`), je Element genau eine Anzeige (`…ElementView.tsx`), die Liste der Anzeigen (`elementViews.ts`), die Liste zeichnen (`ElementListView.tsx`), Zustand der Aufklapper (`collapsibleState.ts`), Anhängepunkt an der Gleichung (`EquationAddition.ts`), Ziel der Adresse (`useEquationTarget.ts`, `EquationTargetContext.ts`), die Gleichungen zur Wahl (`EquationChoiceList.tsx`). | `formula/`, `inline/`, `figure/` |
| `animation/` | Animationen: JSON und Modell (`EquationAnimationJson.ts`, `EquationAnimation.ts`), Leser (`EquationAnimationReader.ts`), Abspieler (`useEquationAnimationPlayer.ts`, `FlightAnimator.ts`), Notiz mit Abspiel-Knopf (`EquationAnimationNote.tsx`), Anhängen an die Gleichungen (`EquationAnimationProvider.tsx`), Popup zum Festlegen (`EquationAnimationPopup.tsx`, `EquationAnimationEditor.tsx`, `equationAnimationChanges.ts`). | `elements/` (nur Gleichung und Anhängepunkt), `formula/` |
| `editor/` | Je Element genau ein Bearbeiten-Teil (`…ElementEditor.tsx`), die Liste der Arten (`elementKinds.ts`), die Karte eines Elements (`ElementCardEditor.tsx`), die Elemente in einem Element (`ElementListEditor.tsx`), „+ Element“ (`AddElementDropdown.tsx`), der Code eines Elements (`JsonValueEditor.tsx`), Zahlenfeld (`NumberField.tsx`), Gleichungen und Nummern für alle (`ElementEditorScope.tsx`), Verweis auf eine Gleichung wählen (`EquationReferencePopup.tsx`), der Editor selbst mit Leiste und Zeilen (`BlockContentEditor.tsx`). Nur er kennt das Popup der Animationen. | `elements/`, `formula/`, `components/AutoSizeTextArea` (global: Textfeld, so hoch wie sein Text) |
| Wurzel | `equationAnchor.ts` (der Anker `#eq-<guid>`). Setzt zusammen: `BlockContentJson.ts`, `BlockContent.ts`, `BlockContentReader.ts`, `BlockContentFrame.tsx` (wartet auf den Setzer der Formeln, hängt die Animationen an), `BlockContentView.tsx`, `BlockContentError.ts`, `blockContentFormat.ts` (`BLOCK_CONTENT_FORMAT_VERSION = 2`). | alle |

**Ein neues Element** (z. B. Tabelle, Bild) heißt: ein Fall in `ElementJson.ts` und `ContentElement.ts`, ein Fall im `ElementReader`, eine Anzeige mit ihrer Zeile in `elementViews.ts`, ein Bearbeiten-Teil mit seinem Eintrag in `editor/elementKinds.ts`. An den vorhandenen Anzeigen und Bearbeiten-Teilen ändert sich nichts.

**Die Bibliothek tauschen** heißt: `formula/MathLiveFormulaRenderer.ts`, `MathLiveFormulaFieldModule.ts` und `FormulaField.tsx` neu; der Rest kennt nur `FormulaView`, `FormulaField` und `\htmlData{id=…}{…}` im gespeicherten LaTeX.

## Format (Fassung 2)

```json
{
  "elements": [
    { "type": "CONTENT_BOX", "title": "x aus r und φ", "elements": [
      { "type": "PARAGRAPH", "text": "Die Ankathete von $\\varphi$ ist $x$, die Hypotenuse ist $r$." },
      { "type": "EQUATION", "guid": "3f2b8c1e-5d4a-4b6f-9a7e-1c2d3e4f5a6b", "latex": "\\cos\\varphi = \\htmlData{id=bruch}{\\frac{x}{r}}" },
      { "type": "COLLAPSIBLE", "guid": "9c1d2e3f-4a5b-4c6d-8e7f-0a1b2c3d4e5f", "title": "Rechenweg", "elements": [
        { "type": "EQUATION", "guid": "7a6b5c4d-3e2f-4a1b-9c8d-7e6f5a4b3c2d", "latex": "\\htmlData{id=rLinks}{r}\\,\\cos\\varphi = \\htmlData{id=rRechts}{r}\\cdot\\htmlData{id=bruch}{\\frac{x}{\\htmlData{id=rNenner}{r}}}" }
      ] }
    ] },
    { "type": "HEADING", "text": "Von kartesisch nach polar" }
  ],
  "animations": [
    { "from": "3f2b8c1e-5d4a-4b6f-9a7e-1c2d3e4f5a6b", "note": "\\cdot \\htmlData{id=r}{r}",
      "actions": [ { "id": "rLinks", "does": "APPEARS" }, { "id": "rRechts", "does": "APPEARS" }, { "id": "bruch", "does": "MOVES_TO", "target": "bruch" } ] }
  ]
}
```

### `elements`

| `type` | Felder | Bedeutung |
|---|---|---|
| `CONTENT_BOX` | `title`, `elements` | Eine ContentBox (die der Plattform) mit Titel. Nur auf oberster Ebene. Alles, was dort nicht in einer ContentBox steht, ist ein Abschnitt zwischen den ContentBoxen. |
| `COLLAPSIBLE` | `guid`, `title`, `elements` | Ein Aufklapper: sein Titel als Knopf, sein Inhalt erst nach einem Klick. Offene Aufklapper stehen in der Adresse (`?open=<guid>,<guid>`, REPLACE). |
| `HEADING` | `text` | Zwischenüberschrift. |
| `PARAGRAPH`, `HINT` | `text` | Text mit Auszeichnung (unten); der Hinweis ist hervorgehoben. |
| `LIST` | `ordered` (freiwillig), `items` | Punkte untereinander, jeder ein Text mit Auszeichnung. |
| `EQUATION` | `guid`, `latex` | Eine Gleichung in ihrer eigenen Zeile. Ihre Nummer zählt das Frontend je Inhalt durch (auch in ContentBoxen und Aufklappern); `guid` ist ihre feste Kennung, die bleibt, wenn sich die Nummer verschiebt: An ihr hängen Verweise, ihr Anker in der Adresse und ihre Animation. Hat sie auf oberster Ebene ein Relationszeichen (`=`, `<`, `\approx`, `\Rightarrow` …), steht es in der Mitte der Zeile, also in allen Zeilen untereinander. |
| `FIGURE` | `code`, `boundingBox`, `aspectRatio` | Eine Figur (Skizze oder Plot): `code` ist ihr Text in der Sprache von JSXGraph (unten), `boundingBox` ihr Ausschnitt `[left, top, right, bottom]` in ihren eigenen Koordinaten, `aspectRatio` Breite durch Höhe des Felds. |
| `CODE` | `language`, `title`, `code` | Ein Code-Block (seit 2026-12-02, für die Rubrik Informatik): `language` ist ein Key aus [`code/codeLanguages.ts`](../code/frontend/src/blockcontent/code/codeLanguages.ts) (java, typescript, javascript, xml, css, yaml, json, sql, bash, properties, dockerfile, nginx, plaintext), `title` steht darüber (z. B. der Pfad der Datei, darf leer sein), `code` ist der Quelltext. Gefärbt über highlight.js 11.12.0 (nur diese Sprachen registriert, [`code/codeHighlighter.ts`](../code/frontend/src/blockcontent/code/codeHighlighter.ts)); lange Zeilen brechen um, kein eigenes Rollfeld. Für die Suche zählt nur der Titel (`searchText` liest `title`), nicht der Code. |

Die Kennungen (`guid`) von Gleichungen und Aufklappern sind UUIDs; der Editor vergibt sie (`crypto.randomUUID()`), der Leser lehnt Doppelte und alles ab, was keine UUID ist. Ein leerer Titel oder Text ist erlaubt (im Editor entsteht das Element, bevor man es füllt) und wird nicht gezeichnet.

### Formeln und ids

Eine Formel ist LaTeX, so wie MathLive es versteht. Ein Teil bekommt seine id als Hülle `\htmlData{id=r1}{…}`; im gesetzten Bild trägt sein Element dann `data-id="r1"`. Eine id gilt innerhalb EINER Formel und besteht aus Buchstaben und Ziffern (vorn ein Buchstabe). Vergeben wird sie nur, wo eine Animation den Teil braucht. Zu wissen: Eine Hülle ist für LaTeX eine Gruppe, der Abstand um sie kann sich ändern (`r\htmlData{…}{\cos\varphi}` steht enger als `r\cos\varphi`; dann `\,` davorsetzen).

### Gleichungen verweisen und verlinken

- **Verweis im Text:** `[[equation:<guid>]]` in einem Absatz, Hinweis oder Listenpunkt. Gezeigt wird die Nummer der Gleichung, so wie sie gerade ist, als Link: „(3)“. Steht die Gleichung nicht in diesem Inhalt, wird daraus „(↗)“ mit einem Sprung über ihre GUID (unten), sofern der Ort des Inhalts so einen Sprung kennt (`getForeignEquationPath` an `BlockContentView` / `BlockContentEditor`); sonst „(?)“.
- **Anker:** Jede Gleichung ist ein Ziel in der Adresse, `#eq-<guid>`. Ihre Nummer am rechten Rand ist der Link dorthin: Ein Klick setzt den Anker in die Adresse (REPLACE), die sich dann weitergeben lässt.
- **Ankommen:** Meint die Adresse eine Gleichung des Inhalts, werden die Aufklapper um sie geöffnet (die Adresse behält ihren Anker), die Seite rollt zu ihr, und die Zeile hebt sich hervor (`elements/useEquationTarget.ts`). Ein Klick auf einen Verweis ist ein eigener Eintrag im Verlauf: „Zurück“ bringt einen an die Stelle, an der man gelesen hat.
- **Serverweit über die GUID** (Wissensdatenbank): Das Solr-Dokument der Seite trägt die GUIDs ihrer Gleichungen im Feld `equationGuids` ([`KNOWLEDGE.md`](solr-cores/KNOWLEDGE.md)); `/wissen/gleichung/<guid>` löst darüber die Seite auf und springt zur Gleichung.

### Gleichung, die nicht in ihre Zeile passt

Nutzer, 2026-11-29: „können wir in sochen fällen wenn eine gleichung nicht in eine zeile passt die schrift runterskalieren bis es dann reinpasst? etwas nicht lesen zu können ist bei einer rechnung oder allgemein einer gleichung NICHT akzeptabel“.

Die Zeile einer Gleichung ([`EquationElementView`](../code/frontend/src/blockcontent/elements/EquationElementView.tsx)) misst sich nach dem Zeichnen aus ([`useEquationFitScale`](../code/frontend/src/blockcontent/elements/useEquationFitScale.ts), Rechnung in [`equationFitScale.ts`](../code/frontend/src/blockcontent/elements/equationFitScale.ts)): linke Seite, Relationszeichen, rechte Seite samt Zusatz (Notiz der Umformung, Abspiel-Knopf) und die Nummer müssen nebeneinander Platz haben; die beiden Seiten bekommen weiter gleich viel Platz, das Zeichen bleibt also in der Mitte. Passt es nicht, setzt die Zeile an sich selbst die CSS-Variable `--blockcontent-equation-scale` (kleiner als 1), und `base.css` und `animation.css` rechnen die Schriftgröße der Formeln damit. Verkleinert wird nur die Schrift der Formeln (beide Seiten, Zeichen, Notiz); Knopf, Abstände und Nummer bleiben. Gemessen wird wieder, sobald sich die Zeile oder einer ihrer Teile in der Größe ändert (Fenster, Schriften geladen, Notiz kommt dazu); wird die Zeile breiter, wächst die Schrift bis zur vollen Größe zurück. Eine Untergrenze gibt es nicht (nur eine rechnerische von 0,05).

Beispiel („Skalarprodukt“, Zeile (7) in ihrer ersten Form: vier Produkte in EINER Zeile, Notiz und Knopf): Maßstab 0,91 bei 1600 Pixeln Fensterbreite, 0,87 bei 1300, 0,62 bei 1000, 0,41 bei 760, 0,19 bei 500. Auf einem schmalen Schirm wird eine lange Gleichung also sehr klein; sie steht aber vollständig da.

**Das Verkleinern ist nur das Netz. Die Regel beim Schreiben** (Nutzer, 2026-11-29, auf die Frage nach einer Untergrenze: „nein aber du versuchst nach möglichkeit gleichungen so zu strukturieren, dass wir niemals die schrift runterskalieren müssen!!! also nach möglichkeit mit teilen und zeilenumbrüchen arbeiten, wenn es die übersicht irgendwie zulässt“): Eine Gleichung wird so gebaut, dass sie ohne Verkleinern in ihre Zeile passt.

- Eine lange Summe steht über mehrere Zeilen in EINER Gleichung, das Zeichen in eigener Spalte: `\vec{a} \cdot \vec{b} = \begin{aligned} & a_x b_x\,\vec{e}_x \cdot \vec{e}_x \\ {}+{} & a_x b_y\,\vec{e}_x \cdot \vec{e}_y \end{aligned}`. Beim Ausmultiplizieren ein Produkt je Zeile.
- Ein Produkt zweier Klammern steht in zwei Zeilen, der Malpunkt bzw. das Kreuz vor der zweiten (`{}\cdot{} & \left(…\right)`).
- Eine Kette `A = B = C` bricht vor dem zweiten `=` um (`{}={} & C`); am ersten `=` wird weiter ausgerichtet.
- Statt eines Doppelbruchs mit langem Zähler erst den Zähler für sich ausrechnen, dann teilen („Bewegung“: erst Δx, dann Δx/Δt).
- Die Notiz einer Animation und der Abspiel-Knopf zählen zur Breite der Zeile. Passt die Notiz auch nach dem Umbruch nicht, steht die Begründung als Satz im Rechenweg.
- Teile mit id dürfen in den Zeilen stehen; Streichen und Wandern gehen wie in einer einzeiligen Gleichung (abgespielt an „Skalarprodukt“ (6) und (7), „Bewegung“ (7)).
- Gemessen wird vor dem Anlegen: Im Firefox ohne Fenster bei 1300, 1000 und 760 Pixeln Fensterbreite darf an keiner Zeile `--blockcontent-equation-scale` stehen.

### Text mit Auszeichnung

`` `Code` `` (seit 2026-12-02: Code mitten im Satz, z. B. ein Klassenname; darin gilt keine andere Auszeichnung), `**fett**`, `*kursiv*` (auch ineinander), `[Text](Adresse)` (nur `https://`, `http://`, `mailto:` und Adressen der App, die mit `/` beginnen), `$LaTeX$` für eine Formel im Satz, `[[equation:<guid>]]` für einen Verweis auf eine Gleichung, `\` vor einem dieser Zeichen nimmt ihm die Bedeutung. Was nicht geschlossen ist, bleibt Text. Ein Satzzeichen direkt hinter einer Formel bleibt an ihr hängen.

### Figuren

Eine Figur ist ein Text in JessieCode, der Sprache von JSXGraph zum Beschreiben von Zeichnungen. Jede Zeile legt etwas an; Eigenschaften stehen in `<< … >>`:

```
axis([0, 0], [1, 0]) << name: 'v', withLabel: true, ticks: << drawZero: true >> >>;
T = slider([4.2, 0.62], [7.2, 0.62], [0.5, 1, 4]) << name: 'T' >>;
f = function (v) { return sqrt(2 / PI) * v^2 / T.Value()^1.5 * exp(-v^2 / (2 * T.Value())); };
functiongraph(f, 0, 8) << strokeColor: '#8c1b3d', strokeWidth: 3 >>;
```

- **Was sie kann** (2026-11-27 ausprobiert): Punkte (fest, ziehbar oder berechnet: `point(function () { return P.X(); }, 0)`), Strecken, Geraden, Pfeile, Vielecke, Winkel, Kurven (`curve(fx, fy, a, b)`), Funktionsgraphen, Vektorfelder (`vectorfield([fx, fy], [xmin, n, xmax], [ymin, n, ymax])`), Regler (auch von selbst laufend: `t.startAnimation(1, 120, 40)`), Text mit berechnetem Inhalt, Flächen unter Kurven (`integral`), Zahlenwerte von Integralen (`NIntegral`), Schleifen und Bedingungen. Der Ausschnitt lässt sich auch im Text setzen (`$board.setView([left, top, right, bottom])`).
- **Vorgaben des Nutzers für Skizzen** (2026-11-27, damals zur alten Skizze): „jede skizze hat einen nullpunkt und eine 1 reinskaliert“ → Achsen mit `ticks: << drawZero: true >>` anlegen; „jeder punkt soll als hoverlay mindestens seine koordinaten angezeigt haben“ → das tut die Bibliothek von selbst (ihre eigene Anzeige, im Theme wie das Hoverlay gestaltet, nicht die Komponente `Hoverlay`); „für einen winkel […] die beiden achsen des winkels […] highlighten“ → das kann die Figur NICHT (sie hebt beim Zeigen nur den Winkel selbst hervor).
- **Sicherheit:** In der Sprache gibt es weder `document` noch `window` (beides ausprobiert: Fehler statt Zugriff). Trotzdem gilt Punkt 8 unter „Offen“, bevor normale User Figuren schreiben.
- **Räumlich** (2026-11-29 ausprobiert, ohne Änderung am Code): erst die Ansicht, dann alles mit der Ansicht als erstem Wert:

  ```
  view = view3d([-5, -4.6], [10, 9], [[-3, 3], [-3, 3], [-3, 3]]);
  O = point3d(view, 0, 0, 0) << name: '', fixed: true >>;
  A = point3d(view, 2, 0, 0) << name: 'a' >>;
  line3d(view, O, A) << strokeWidth: 3, lastArrow: true >>;
  polygon3d(view, [O, A, S, B]) << fillColor: '#8c1b3d', fillOpacity: 0.2 >>;
  sphere3d(view, M, 0.6) << fillColor: '#c1121f', fillOpacity: 0.6 >>;
  parametricsurface3d(view, fx, fy, fz, [0, 2 * PI], [0, PI / 2]) << stepsU: 24, stepsV: 12 >>;
  ```

  Gezeichnet: Vektoren mit Regler und Parallelogramm (Seite „Kreuzprodukt“), ein Wasser-Molekül aus Kugeln und Bindungen, ein p-Orbital als zwei Gitterflächen. Das Bild lässt sich mit der Maus drehen. NICHT geht in der Sprache der Figur: `view.create(…)`, `.Z()` an einem Punkt (Koordinaten deshalb aus Reglern oder eigenen Funktionen rechnen). Grenze: Flächen sind Gitter aus Linien, keine gefüllte, schattierte Oberfläche; verdeckte Teile werden nicht ausgeblendet; Molekül-Dateien liest die Bibliothek nicht.
- **Text in Figuren:** einfacher Text, HTML wird nicht ausgewertet (`<sub>` steht wörtlich da). Zahlen mit Dezimalkomma über eine eigene Funktion: `zahl = function (wert) { return ('' + round(wert * 100) / 100).replace('.', ','); };`. Die eigene Beschriftung eines Reglers hat einen Dezimalpunkt; deshalb `withLabel: false` und daneben ein Text mit `zahl(…)`. Namen, die sich nur in Groß- und Kleinschreibung unterscheiden (`T` und `t`), meide ich.
- **Bedienung:** Mausrad und Ziehen verschieben den Ausschnitt nicht, über einer Figur rollt die Seite. Lässt sich der Text nicht lesen, steht unter dem Feld die Meldung der Bibliothek mit Zeile.

### `animations`

Eine Animation gehört zum Übergang von der Gleichung `from` (ihre `guid`) zur NÄCHSTEN Gleichung im Inhalt.

| Feld | Bedeutung |
|---|---|
| `from` | Die `guid` der Gleichung, von der der Übergang ausgeht. |
| `note` | Freiwillig: die Notiz der Umformung als LaTeX, wie man sie hinter den Strich am Zeilenende schreibt (`\cdot r`, `\arctan`). Worte nur für schwierige Schritte, nie für Kleinkram wie Kürzen. |
| `actions` | Je Teil, was geschieht: `{"id", "does": "MOVES_TO", "target"}` wandert an die Stelle des Teils `target` der nächsten Gleichung (wechselt er die Seite der Gleichung, auf einem Bogen); `{"id", "does": "CANCELLED"}` wird durchgestrichen, bevor die nächste Gleichung erscheint; `{"id", "does": "APPEARS"}` meint einen Teil der NÄCHSTEN Gleichung, der aus der Notiz kommt (aus ihrem ersten Teil mit id, sonst aus der ganzen Notiz). |

Angezeigt wird eine Animation am Ende der Zeile ihrer Gleichung: die Notiz hinter einem Strich und der Abspiel-Knopf, nur wenn die Gleichung und die nächste zu sehen sind (also nicht, solange die nächste in einem geschlossenen Aufklapper steckt). Jeder Übergang ist ein eigener Schritt: Durchgestrichen wird erst beim Abspielen, der Strich bleibt danach stehen. Der Leser prüft die Form, nicht, ob es Gleichung und ids noch gibt: Was fehlt, wird beim Abspielen übersprungen. Wer im System weniger Bewegung wünscht, bekommt kein Wandern.

## Editor

[`BlockContentEditor`](../code/frontend/src/blockcontent/editor/BlockContentEditor.tsx) bekommt den JSON-Text (`contentText`) und meldet jede Änderung (`onContentTextChange`); er speichert nichts selbst. Was der Aufrufer dazutut (Stand, „Speichern“), steht rechts in seiner Leiste (`actions`).

- **Zeilen:** je Element der obersten Ebene eine Zeile: links seine Definition, rechts das Element selbst, gezeichnet vom selben Leser wie die fertige Seite (eine ContentBox also als ContentBox). Auf schmalen Schirmen steht die Definition über dem Element.
- **Ein Scrollbalken:** Nichts im Editor rollt für sich, nur die Seite. Die Leiste bleibt dabei oben stehen; ist die Definition länger als ihr Element, bleibt auch das Element rechts im Blick.
- **Keine ContentBox um den Editor, volle Breite:** Der Aufrufer setzt ihn direkt auf die Seite; die Klasse `main-wide` irgendwo im Inhalt sagt der Seite, dass sie ihren breiten Rand hergibt (`.main-content:has(.main-wide)` in `base.css`).
- **Leiste:** „Elemente | JSON“ (was die linke Seite zeigt, in der Adresse als `?editorView=json`, REPLACE), die Zahl der Gleichungen, „Animationen (n von m)“, rechts die Knöpfe des Aufrufers.
- **Links, Ansicht „Elemente“:** die Karte des Elements mit seiner Art, Verschieben, Entfernen und seinem Bearbeiten-Teil; ContentBox und Aufklapper enthalten wieder Karten und ein „+ Element“. Eine Gleichung zeigt ihre Nummer. Unter den Zeilen hängt „+ Element“ ein neues Element der obersten Ebene an.
- **Links, Ansicht „JSON“:** der Code des Elements in einem Textfeld, das so hoch ist wie sein Text. Solange das Getippte kein gültiges JSON ist, steht „Noch kein gültiges JSON.“ darunter und der Inhalt bleibt, wie er war; sobald es passt, folgt das Element rechts. Macht der Code den Inhalt unlesbar (z. B. eine unbekannte Art), steht die Stelle über den Zeilen und Speichern ist gesperrt. Unter den Elementen stehen die Animationen als Code.
- **Formelfeld:** tippen und dabei gesetzt sehen; Teil markieren, „id vergeben“, id eintippen; darunter die ids der Formel, jede zum Entfernen; Schalter „LaTeX“ zeigt den Text. Im Absatz öffnet der Knopf mit dem x² das Formelfeld als Popup und setzt `$…$` ein; der Knopf mit dem # stellt die Gleichungen des Inhalts zur Wahl (Nummer und Formel) und setzt einen Verweis auf die gewählte ein.
- **Popup „Animationen“:** links alle Gleichungen mit Nummer (die mit Animation sind markiert), rechts der Übergang der gewählten zur nächsten: beide gesetzt, die Notiz als Formelfeld, je id der Gleichung „bleibt stehen / wird gestrichen / wandert zu …“, je id der nächsten „steht einfach da / kommt aus der Notiz“. Jede Änderung gilt sofort; gespeichert wird mit dem Inhalt. Entfernt man im Editor eine Gleichung, verschwindet die Animation, die von ihr ausging.

## CSS

- `src/styles/base.css`: Formel (`.formula…`), Formelfeld (`.formula-field…`), Elemente (`.blockcontent-…`), Editor (`.blockcontent-editor…`), Figur (`.figure…`), `AutoSizeTextArea` (`.auto-size-textarea`). Die Schriftgröße einer Formel in eigener Zeile ist `--formula-font-size` mal `--blockcontent-equation-scale` (nur an einer Gleichungszeile gesetzt, die sonst nicht passte; sonst 1).
- `public/themes/default.css`: ihre Farben.
- `src/styles/animation.css`: ALLES zur Animation, Maße und Farben (`.equation-animation…`, `.animation-flight-…`, der Strich `[data-cancelled]`, die Variablen `--animation-…`). Eingebunden von `EquationAnimationProvider.tsx` und `EquationAnimationPopup.tsx`.
- Das CSS und die Schriften von MathLive kommen aus dem Paket (`mathlive/static.css`, `mathlive/fonts.css`), geladen mit dem Setzer.

## Offen (noch nicht gebaut)

1. Farbe in Formeln: Fassung 1 färbte „Größen“ (x, y, r, φ) überall gleich; das ist mit den Größen entfallen. In LaTeX ginge `\textcolor{…}{…}` (auch über das Menü des Formelfelds), eine Lösung über das Theme gibt es nicht.
2. Elemente nebeneinander (Text neben Figur, zwei Spalten Gleichungen): in Fassung 1 fest eingebaut, jetzt steht alles untereinander.
3. Ein Element an einer bestimmten Stelle einfügen oder in eine andere ContentBox ziehen: heute anhängen und mit den Pfeilen verschieben.
4. Einen Verweis auf eine Gleichung einer ANDEREN Seite kann man noch nicht auswählen, nur tippen (`[[equation:<guid>]]`, die GUID steht im Anker der Gleichung); gezeigt wird dann „(↗)“ statt einer Nummer.
5. Figuren: kein Zeichnen mit der Maus (man tippt den Text); Beschriftungen in Figuren sind einfacher Text, kein gesetztes LaTeX; die Schenkel eines Winkels beim Zeigen hervorheben geht nicht; Differentialgleichungen (ein Löser ist eingebaut) und bewegte Wellenbilder sind nicht ausprobiert. Räumlich geht seit dem 2026-11-29 ausprobiert (siehe „Figuren“), aber nur als Gitter: Für Molekülstrukturen und Orbitale (Vorgabe des Nutzers vom 2026-11-29) fehlen gefüllte Oberflächen, das Ausblenden verdeckter Teile und das Lesen von Molekül-Dateien. Ob dafür eine zweite Art Figur mit einer eigenen Bibliothek dazukommt, ist nicht entschieden und nicht gebaut; wenn, dann wie die Figur als eigenes Element mit genau einer Anzeige und einem Bearbeiten-Teil.
6. Bilder, Tabellen.
7. Den vorhandenen HTML-Editor (`components/RichTextEditor`, z. B. Profiltext) ablösen: eigener Schritt, dort sind Texte gespeichert.
8. Bevor normale User Inhalte schreiben dürfen: eine Prüfung im Backend und je Einsatzort die erlaubten Elemente. MathLive schreibt Text und Attribute sicher ins HTML und weist `javascript:`-Adressen ab (2026-11-27 an fünf Schadeingaben geprüft); eine eigene Prüfung ersetzt das nicht.

## Was an der ersten schwierigen Seite gefehlt hat (Vierervektoren, 2026-11-27)

Der Nutzer befürchtet, dass das Modell für schwierige Herleitungen nicht reicht („da müssen wir ja noch integrieren und substituieren und was weiss ich noch nicht alles“). Die Seite „Vierervektoren“ (27 Gleichungen: Indizes oben und unten, Matrix, Integrale mit Grenzen, partielle Integration, Substitution) ließ sich vollständig schreiben und im Editor ändern. Dabei hat gefehlt:

1. **Verweis auf eine Gleichung im Text** („(23) in (21) einsetzen“): fehlte am Nachmittag, ist seit dem 2026-11-27 gebaut (Nutzer: „gleichungen referenzieren BENÖTIGEN WIR! ich möchte die auch verlinken“), siehe „Gleichungen verweisen und verlinken“.
2. **Nebenrechnung:** Eine Animation führt immer zur NÄCHSTEN Gleichung. Die Substitution ist aber eine Rechnung neben der Hauptrechnung; von (21) nach (22) gibt es deshalb keine Animation, nur Text.
3. **Gleichung ohne Nummer:** gibt es nicht; jede Gleichung trägt eine Nummer, eine Kette `a = b = c` steht in einer Zeile und wird am ersten `=` ausgerichtet. Eine **mehrzeilige Gleichung** unter einer Nummer geht über eine Umgebung in EINER Gleichung (am 2026-11-29 ausprobiert, siehe nächster Abschnitt, Punkt 1).
4. **Verbindung von Formel und Figur** (ein Index in der Formel hebt den passenden Teil der Figur hervor): gibt es nicht.
5. Kleinigkeit: MathLive kennt `\dots` nicht (`\ldots` geht); unbekannte Befehle stehen rot in der Formel.

## Was an den vier Grundlagen-Seiten aufgefallen ist (2026-11-29)

Geschrieben von Claude, auf dem Pi unter dem Konto des Nutzers angelegt: „Vektoren und Komponenten“, „Skalarprodukt“, „Kreuzprodukt“ (Mathe → Grundlagen → Vektoren) und „Bewegung: Ort, Geschwindigkeit, Beschleunigung“ (Physik → Grundlagen). Zusammen 63 Gleichungen, 13 Animationen, 10 Figuren. Kein Code geändert.

1. **Mehrzeilige Gleichung** (seit dem 2026-11-29 die Regel für alles, was sonst nicht in die Zeile passt, siehe „Gleichung, die nicht in ihre Zeile passt“): EINE Gleichung, deren rechte Seite eine Umgebung mit mehreren Zeilen ist, `\vec{a} \times \vec{b} = \begin{aligned} & … \\ {}+{} & … \end{aligned}`. Das Vorzeichen steht vor dem `&` (eigene Spalte), die Summanden dahinter stehen dann untereinander. Die linke Seite und das `=` stehen neben der mittleren Zeile. Beispiel: „Kreuzprodukt“, Gleichungen (15) bis (17). Eine Gleichung OHNE Nummer gibt es weiter nicht.
2. **Ein Teil, der an zwei Stellen landet** (ausmultiplizieren: jeder Summand der ersten Klammer mit jedem der zweiten): Der Editor kennt je id EIN Verhalten. Lösung im Inhalt: zwei ids übereinander um denselben Teil, `\htmlData{id=axA}{\htmlData{id=axB}{a_x\,\vec{e}_x}}`, jede wandert an ihr Ziel. Abgespielt und gesehen auf „Skalarprodukt“, Gleichung (6): neun fliegende Teile. Zwei Teile dürfen dasselbe Ziel haben.
3. **Lange Zeile (behoben am 2026-11-29, siehe „Gleichung, die nicht in ihre Zeile passt“):** Reichte die rechte Seite einer Gleichung weit nach rechts (vier Produkte von Basisvektoren), schoben sich die Notiz der Animation und der Abspiel-Knopf über die Gleichungsnummer; der Knopf ragte über den Rand der ContentBox. Gesehen bei 1300 und bei 1500 Pixeln Fensterbreite.
4. **Jede Umformung ein eigener Schritt** gilt auch für mich: Auf „Vektoren und Komponenten“ hatte ich Wurzelziehen und Kürzen zuerst in EINE Animation gelegt und es selbst wieder getrennt (Ausgang, Rechenweg, Ergebnis).

## Was an den ersten Analysis-Seiten aufgefallen ist (2026-11-29)

Drei Seiten in Mathe → Analysis 1 → Grundbegriffe („Injektiv, surjektiv, bijektiv“, „Vollständige Induktion“, „Übungen: Vollständige Induktion“), ohne Änderung am Code.

1. **Übungsaufgaben gehen mit den vorhandenen Elementen:** je Aufgabe ein Absatz, die Gleichung der Stellung und zwei Aufklapper mit eigenem Titel („Ansatz“, „Lösung“). Was fehlt: Die Aufgaben zählt niemand (die Nummer steht im Text), und eine Aufgabe ist kein eigenes Ding, das man suchen oder von einer anderen Seite aus verlinken könnte (nur ihre Gleichungen).
2. **Kette wie in einer Klausur:** EINE Gleichung mit `\begin{aligned} A &= B \\ &\geq C && {\small \text{(Voraussetzung)}} \end{aligned}`: links der Ausdruck, darunter je Zeile Zeichen und nächster Ausdruck, rechts daneben die Begründung. Die Gleichung hat dann kein Relationszeichen auf oberster Ebene und steht als Ganzes in der Mitte. Innerhalb EINER Gleichung gibt es keine Animation (die führt immer zur nächsten Gleichung); für Lösungen von Aufgaben ist das in Ordnung, für erklärende Rechnungen bleiben einzelne Gleichungen.
3. **Aussage statt Gleichung:** Eine Definition wie `{f(x_1) = f(x_2)} \Rightarrow {x_1 = x_2}` in Gruppen setzen, sonst teilt die Zeile am ersten `=`; ein ganzer Satz als Formel (`{\text{Zu jedem } y \in B \ldots}`) in einer Gruppe steht als Ganzes in der Mitte.
4. **Figur:** Das Zeichen `!=` kennt die Sprache der Figur nicht (Fehler beim Lesen); stattdessen mit `==` und `if` arbeiten. Ein ziehbarer Punkt rastet an festen Punkten ein mit `attractors: [B1, B2, B3], attractorDistance: 0.7, snatchDistance: 0.9`. Ein Punkt gleitet auf einer Achse mit `ya = axis(…); G = glider(0, 2.25, ya)`. Ein Punkt mit einer Koordinate, die keine Zahl ist (Wurzel aus einer negativen Zahl), wird nicht gezeichnet; so verschwinden Schnittpunkte von selbst. Mehrere kleine Bilder nebeneinander gehen nur in EINER Figur (vier Pfeilbilder in einem Raster); Elemente nebeneinander gibt es weiter nicht.
5. **Key eines Kapitels:** `ANALYSIS_1` ist kein gültiger Key (er muss mit einem Großbuchstaben enden); das Kapitel heißt `ANALYSIS_EINS`.

## Was an den Fraktal-Seiten aufgefallen ist (2026-11-29)

Vier Seiten aus dem Vortrag des Nutzers („Selbstähnlichkeit“, „Koch-Kurve und fraktale Dimension“, „Newton-Verfahren“, „Newton-Fraktal“), ohne Änderung am Code.

1. **Viele Teile als EINE Kurve:** `curve([x…], [y…])` mit festen Zahlen; ein `NaN` in beiden Listen trennt die Teilstücke, mit `fillColor` wird jedes für sich gefüllt. So sind 243 Dreiecke (Sierpinski) oder 706 Rechtecke (Einzugsgebiete) ein einziges Element statt Hunderter.
2. **Sichtbar je nach Regler:** `visible: function () { return tiefe.Value() == 3; }` an einer Kurve; je Schritt eine Kurve, der Regler zeigt die passende.
3. **Rasterbild in der Figur:** Das Newton-Fraktal steht als grobes Raster drin (100 mal 100 Felder, je Zeile zusammenhängende Felder einer Farbe als ein Rechteck). Das kostet 53 000 Zeichen Figurentext; die Seite hat damit 64 000 Zeichen. Feiner geht es so nicht sinnvoll: Für echte Bilder (und zum Hineinzoomen) fehlt ein Bild-Element.
4. **Folge von Punkten:** Jeder Punkt berechnet sich aus dem vorigen (`P1 = point(function () { return nx(P0.X(), P0.Y()); }, …)`), zwölf bis vierzehn Glieder gehen flüssig; komplexe Rechnung als Funktionen von Real- und Imaginärteil.
5. **Texte:** Mehrere Leerzeichen hintereinander fallen in einem Text der Figur zu einem zusammen (Werte mit ` | ` trennen). Achsen mit ganzen Zahlen beschriften (`ticks: << insertTicks: false, ticksDistance: 1, minorTicks: 1 >>`), sonst stehen Dezimalpunkte an den Strichen.
6. **Tabellen fehlen weiter** (die Zähltabelle der Kästchen aus dem Vortrag steht als Liste bzw. gar nicht da).

## Was an den Seiten zur Linearen Algebra aufgefallen ist (2026-11-29)

Sieben Seiten in Mathe → Lineare Algebra 1 („Basis“, „Koordinaten und Basiswechsel“, „Basiswechsel bei linearen Abbildungen“, „Determinanten entwickeln“, „Invariante Unterräume und Haupträume“, „Jordan-Normalform“, „Wofür die Jordan-Normalform gut ist“), ohne Änderung am Code.

1. **Matrixprodukte sind breit:** `A S = (Matrix)(Matrix) = (Matrix)` mit drei Zeilen passt bei 760 Pixeln nicht in eine Zeile (Maßstab 0,69). Als Kette über zwei Zeilen setzen: oben das Produkt, darunter das Ergebnis. Zehn Zeilen auf den sieben Seiten sind so gesetzt.
2. **Verweis nie selbst einklammern:** Der Verweis zeigt schon „(3)“ bzw. „(↗)“; „(“ + Verweis + „)“ ergibt „((3))“. Im Satz also „… auf der Seite „Diagonalisierbarkeit“ [[equation:…]]: …“.
3. **Hochgestelltes in einem Text der Figur:** `e^{−t}` wird hochgestellt, bei `e^(−t)` nur die Klammer. Griechische Buchstaben und tiefgestellte Ziffern als Unicode (`λ`, `v₁`).
4. **Skizzen ohne Achsen:** Kästchen als gefüllte Vielecke, Pfeile und Texte mit festen Zahlen (Matrix mit farbigen Blöcken, Kette v₃ → v₂ → v₁ → 0, „welche Matrix in welche Richtung“). Das Raster einer Matrix sind einzelne Texte je Eintrag (36 Texte bei sechs Zeilen), Nullen in Grau.
5. **Folge über einen Regler:** je Glied ein Punkt mit einer Funktion als y-Wert (`point(7, function () { return lam.Value()^7; })`), dazu der Graph gestrichelt; 42 Punkte laufen flüssig. Achsen dürfen verschieden gestreckt sein (die Figur hält kein Seitenverhältnis der Einheiten).
6. **Tabellen fehlen weiter** (die Fälle „welche Blöcke bei welchem a und g“ stehen als Liste da).

## Was an den Taylor-Seiten aufgefallen ist (2026-11-29)

Drei Seiten in Mathe → Analysis 1 → Differentialrechnung („Taylor-Polynom“, „Taylorreihe“, „Übungen: Taylor“), ohne Änderung am Code.

1. **Ableitungsstrich im Text:** `\'` ist in einer Formel ein Akzent, kein Strich (aus `f\'\'\'` wurde ein `f` mit Akzent, ohne Fehlermeldung). Richtig ist `f'''` oder `f^{\prime\prime\prime}`. Vor dem Anlegen den Inhalt nach `\'` durchsuchen.
2. **Lange Summe umbrechen:** Bei „links = rechts“ bekommt die rechte Seite nur die halbe Zeile; eine lange Summe wird dort schnell verkleinert. Besser als Kette ohne Relationszeichen auf oberster Ebene: `\begin{aligned} T_n(x) &= … \\ &\quad {}+{} … \end{aligned}`. Dann steht die linke Seite in der ersten Zeile und das Ganze hat die volle Breite.
3. **Schleife in der Figur:** `for (k = 0; k <= n; k = k + 1) { … }` geht in einer eigenen Funktion; so rechnet ein Regler für den Grad das Taylor-Polynom aus (je Glied `glied = glied * (x - x0) / k`).
4. **Kurve abschneiden:** Gibt die Funktion `0 / 0` zurück, zeichnet der Graph dort nicht. Damit bleibt ein Streifen oben für Texte frei, auch wenn ein Polynom steil davonläuft (`if (abs(summe) > 3.05) { return 0 / 0; }`).
5. **Punkt auf einem Stück der Achse:** unsichtbare Strecke anlegen (`bahn = segment([0.3, 0], [4.2, 0]) << visible: false >>`) und den Punkt darauf gleiten lassen; so verlässt er den Bereich nicht, in dem die Funktion erklärt ist.
6. **Fallunterscheidung:** `\begin{cases} … & \text{für } x \neq 0 \\ … \end{cases}` wird gezeichnet.
7. **Übungsseite:** elf Aufgaben mit 22 Aufklappern; jede Gleichung zählt mit (29 Nummern), auch die in den Lösungen. Eine Aufgabe ohne eigene Gleichung (Stellung nur als Satz) geht auch.

## Was an den Seiten zu Analysis 2 aufgefallen ist (2026-11-29)

Zwei Seiten in Mathe → Analysis 2 → Mehrdimensionale Differentialrechnung („Partielle Ableitungen“, „Jacobi-Matrix“), ohne Änderung am Code.

1. **Kurve im Raum:** `curve3d(view, fx, fy, fz, [a, b])` zeichnet eine Kurve aus drei Funktionen eines Parameters. Zusammen mit Punkten, deren Koordinaten Funktionen sind (`point3d(view, function () { … }, …)`), und `line3d` entsteht eine Fläche mit den beiden Schnittkurven durch einen Punkt und deren Tangenten; den Punkt bewegen zwei Regler.
2. **Große Klammern:** Nach `\bigl(` und vor `\bigr)` fehlt der Abstand zum Gleichheitszeichen („=(“ klebt zusammen). Mit `\left(` und `\right)` stimmt er.
3. **Brüche in einer Matrix:** Mit `\frac` werden sie klein und die Zeilen berühren sich. Lesbar mit `\dfrac` und `\\[1.2ex]` zwischen den Zeilen.
4. **Zeilenvektor mit langen Einträgen:** Ein Produkt „Zeile mal Matrix“ mit ausgeschriebenen Einträgen wird bei 760 Pixeln verkleinert. Besser je Eintrag eine eigene Gleichung und am Ende das Ergebnis.
5. **Verweis im Satz:** Der Verweis zeichnet seine Klammern selbst; steht er am Ende einer eigenen Klammer, entsteht „(… (↗))“. Den Satz so bauen, dass keine eigene Klammer nötig ist.

## Was an „Zylinder- und Kugelkoordinaten“ aufgefallen ist (2026-11-29)

Eine Seite in Mathe → Grundlagen → Koordinaten mit drei räumlichen Figuren, ohne Änderung am Code.

1. **Bogen bis zu einem Regler:** Die Grenzen von `curve3d` bleiben fest (`[0, 1]`), der Regler steht in den Funktionen: `function (t) { return 0.9 * cos(t * phi()); }`. So wächst der Winkelbogen mit dem Regler.
2. **Pfeil im Raum:** `line3d(view, P, Q) << lastArrow: true >>` mit einem unsichtbaren Punkt `Q`, dessen Koordinaten Funktionen sind.
3. **Platz der räumlichen Ansicht:** Der gezeichnete Würfel ist größer als das Rechteck aus `view3d([x, y], [b, h], …)`: Bei `view3d([-4.6, -5.2], [9.2, 8.4], …)` reicht er von etwa −6,4 bis 6,4 in der Breite und von −6,3 bis 4,8 in der Höhe (bei gleich langen Achsen). Regler und Texte deshalb darüber (ab 6,2) und darunter (ab −6,9) setzen.
4. **Engerer Raum, größeres Bild:** Die Bereiche der drei Achsen nur so groß wählen, wie der Inhalt braucht (±2,5 statt ±3); der Würfel füllt immer denselben Platz.
5. **Mehrere Leerzeichen in einem Text fallen zusammen.** Werte, die nebeneinander stehen sollen, als einzelne Texte an eigenen Stellen setzen.
6. **Verweis auf eine Seite ohne Skript:** `[[equation:<guid>]]` mit der GUID aus dem Inhalt der Seite (`GET /api/share/knowledge-page/<id>`).

## Was an der Seite zur Schrödinger-Gleichung aufgefallen ist (2026-11-29)

Eine Seite in Physik → Quantenmechanik mit einer Figur (Potentialtopf), ohne Änderung am Code.

1. **Tiefgestelltes in einem Text der Figur:** `'E_{1}'` wird als E mit tiefgestellter 1 gezeichnet, auch in einem Text aus einer Funktion (`return 'E = ' + wert + ' · E_{1}';`). HTML wie `<sub>` bleibt dagegen wörtlich stehen.
2. **Regler für ganze Zahlen:** `slider(…, [1, 1, 6]) << snapWidth: 1 >>` und beim Lesen `round(regler.Value())`.
3. **Hervorgehobene Linie, die wandert:** zwei unsichtbare Punkte mit Funktionen als Koordinaten, dazwischen eine Strecke; die festen Linien dahinter als einfache Strecken aus Zahlen.

## Was an „Schrödinger-Gleichung in Kugelkoordinaten“ aufgefallen ist (2026-11-29)

1. **Kurve in der Ebene aus zwei Funktionen:** `curve(function (t) { … }, function (t) { … }, 0, 2 * PI)` zeichnet eine Kurve mit Parameter; hängt sie von einem Regler ab, läuft sie mit.
2. **Text mit Fallunterscheidung:** in der Funktion eines Texts `if (abs(m() - round(m())) < 0.01) { return '…'; } return '…';`.
3. **Zustände, die das Prüfbild nicht zeigt:** Das Prüfbild zeigt nur die Startstellung der Regler. Für den zweiten Fall eine Kopie der Seite mit anderem Startwert des Reglers erzeugen, mitprüfen und wieder löschen.
4. **Breite linke Seite plus Begründung:** Eine Kette „langer Ausdruck = Ergebnis (Begründung)“ wird bei 760 Pixeln verkleinert. Den Ausdruck in die erste Zeile, „= Ergebnis“ in die zweite (`chain('', ('', ausdruck), ('=', ergebnis))`), die Begründung in den Satz davor.

## Was an „Kugelflächenfunktionen“ aufgefallen ist (2026-11-29)

1. **Räumliche Gitterfläche mit Regler:** `parametricsurface3d` läuft mit, wenn seine drei Funktionen einen Regler lesen (ausprobiert: Kugel → Hantel → Ring). Die Auswahl der Form steht in einer eigenen Funktion mit mehreren `if (…) { return …; }` hintereinander, auch ineinander geschachtelt.
2. **Vorzeichen in zwei Farben:** zwei Flächen über denselben Winkeln, die eine mit dem Radius „Wert, wenn positiv, sonst 0“, die andere mit „−Wert, wenn negativ, sonst 0“.
3. **Text mit tiefgestelltem Namen aus einer Funktion:** `return 'p_{x}: sin θ cos φ';` wird mit tiefgestelltem x gezeichnet.
4. **Andere Reglerstellungen prüfen:** `REGLER="1:0=2,1:1=1" pruefe_figuren.sh …` stellt vor dem Bild den Regler 0 der Figur 1 auf 2 und ihren Regler 1 auf 1 (beides ab 0 gezählt, in der Reihenfolge des Codes).

## Was an der Seite zum Wasserstoffatom aufgefallen ist (2026-11-29)

1. **Keine Zuweisung an Hilfsgrößen in einer Funktion:** `amp = function (u, v) { x = u * 2; … }` scheitert mit „Invalid left-hand side of assignment“. Stattdessen Funktionen ineinander stecken: `ort = function (quer, hoehe) { return form(hoehe, sqrt(quer * quer + hoehe * hoehe)); };`.
2. **Achsen der räumlichen Ansicht benennen:** `view3d(…) << xAxis: << name: 'x' >>, yAxis: << name: 'z' >>, zAxis: << name: '|ψ|' >> >>`.
3. **Fläche über einer Ebene:** `parametricsurface3d(view, function (u, v) { return u; }, function (u, v) { return v; }, function (u, v) { return hoehe(u, v); }, …)`, bei 34 mal 34 Schritten noch flüssig im Prüfer.
4. **Text, der verschwinden soll:** die Funktion des Texts gibt `''` zurück.

## Was an den Seiten zur Topologie aufgefallen ist (2026-11-29)

1. **Kreis mit Regler als Radius:** `circle(A, function () { return regler.Value(); })` um einen ziehbaren Punkt `A` oder um feste Koordinaten `[0, 0]`.
2. **Viele feste Punkte** (60 Glieder einer Folge) schreibt das Seiten-Skript als einzelne `point(x, y) << fixed: true >>`; die Figur bleibt flüssig.
3. **Hohler Punkt** für „gehört nicht dazu“: `point(x, y) << fillColor: '#ffffff', strokeColor: '…' >>`; gestrichelte Linie für einen Rand, der nicht zur Menge gehört.
4. **Gefüllte Fläche unter oder über einer Kurve:** Vieleck aus Punkten der Kurve ohne sichtbaren Rand, die Kurve selbst als `functiongraph` darüber.
5. **Texte ohne Achsen:** Wo die Zahlen an den Achsen nichts beitragen (abstrakte Menge), die Achsen weglassen; dann stören sie auch keine Texte.
6. **Ein Punkt lässt sich im Prüfer nicht ziehen:** Stellungen, die nur vom gezogenen Punkt abhängen, sind dort nicht zu sehen.

## Was an „Stetigkeit in mehreren Veränderlichen“ aufgefallen ist (2026-11-29)

1. **Gleitpunkt auf einem Funktionsgraphen:** `par = functiongraph(…); Q = glider(0.9, 0.81, par)`. Den Bereich des Graphen so wählen, dass der Gleitpunkt bei jeder Reglerstellung im Bild bleibt.
2. **Flacher Würfel:** Die Kanten des räumlichen Würfels stehen im Verhältnis der Bereiche der drei Achsen. Ist die Höhe viel kleiner als die Breite, wird das Bild flach; dann die Breite kleiner wählen (hier ±1 statt ±2,5 bei Höhe ±0,6).
3. **Fläche in Polargitter:** `parametricsurface3d` mit `u` als Abstand und `v` als Winkel zeigt, was vom Winkel abhängt, deutlicher als ein Gitter in x und y.

## Was an den Seiten zur totalen Ableitung und zu Taylor aufgefallen ist (2026-11-29)

1. **Zwei Flächen in einer räumlichen Figur:** die Fläche der Funktion und darüber ein kleines Stück Ebene, dessen Lage von zwei Reglern abhängt (`parametricsurface3d` mit `x0() + u`, `y0() + v` und der linearen Näherung als Höhe).
2. **Kurven auf das Bildfeld begrenzen:** eine Hilfsfunktion `feld = function (w) { if (w > oben) { return 0 / 0; } if (w < unten) { return 0 / 0; } return w; };` um jeden Funktionswert legen; sonst laufen steile Kurven durch die Beschriftung.
3. **Gradzeichen im Text einer Seite:** in einer Formel `90^\circ` schreiben, nicht das Zeichen ° (in Texten der Figur geht das Zeichen).

## Was an den Seiten zu Extrema aufgefallen ist (2026-11-29)

1. **Drei Regler in einer Reihe** über einer räumlichen Figur gehen, wenn jeder nur drei Einheiten breit ist.
2. **Zwei Pfeile, die zusammenfallen können:** verschieden lang und verschieden dick zeichnen, den kürzeren zuletzt; sonst verdeckt einer den anderen genau in der Stellung, um die es geht.
3. **Linie, die durch das Bild wandert:** nur so lang zeichnen, dass sie den Textbereich in keiner Stellung erreicht; Texte am besten in einen Streifen unter dem Bild, mit eigenen kurzen Achsen statt der Achsen über die ganze Fläche.
4. **Eine Probe, die zu Unrecht anschlug:** Beim Abtasten einer quadratischen Form mit Determinante null liegt die Nullrichtung meist nicht auf dem Gitter; solche Fälle mit einer Toleranz prüfen, bevor man der Regel misstraut.

## Was an „Implizite Funktionen und Umkehrsatz“ aufgefallen ist (2026-11-29)

1. **Kurve in Polarform:** `rr = function (w) { … }; curve(function (w) { return rr(w) * cos(w); }, function (w) { return rr(w) * sin(w); }, a, b)`; eine Stelle, an der der Abstand unendlich wird, aus dem Bereich herausnehmen und die Kurve in mehreren Stücken zeichnen.
2. **Fenster um einen wandernden Punkt:** vier unsichtbare Punkte mit Funktionen als Koordinaten, darüber ein Vieleck mit gestricheltem Rand.
3. **Potenz in der Figur:** `sin(w)^3` geht.

## Was an den Seiten zu Kurven aufgefallen ist (2026-11-29)

1. **Streckenzug mit wählbarer Zahl von Strecken:** als eine Kurve mit Parameter gezeichnet, die zwischen den Ecken linear läuft: `ex = function (u) { return (1 - (u - floor(u))) * ecke(floor(u)) + (u - floor(u)) * ecke(floor(u) + 1); };` und `curve(function (q) { return ex(q * n() * 0.99999); }, …, 0, 1) << numberPointsHigh: 1600, numberPointsLow: 1600, doAdvancedPlot: false >>`. Die Ecken bleiben scharf.
2. **Zurückgelegter Teil eines Wegs:** dieselbe Kurve noch einmal, dick, mit dem Parameter `q * t()` für `q` von 0 bis 1.
3. **Vektorfeld als Pfeile:** das Seiten-Skript schreibt je Gitterpunkt einen festen `arrow([x, y], [x + 0.2 * fx, y + 0.2 * fy])`; 35 Pfeile sind kein Problem.

## Was an den Seiten zu Mehrfachintegralen aufgefallen ist (2026-11-29)

1. **Säulen als Treppenfläche:** eine Gitterfläche, deren Höhe die Funktion in der Mitte der jeweiligen Säule ist: `mitte = function (w) { return (floor(w * n() / breite * 0.99999) + 0.5) * breite / n(); };` und als Höhe `f(mitte(u), mitte(v))`. Mit 48 Schritten je Richtung sind die Stufen bis acht Säulen je Richtung zu erkennen.
2. **Hoher Würfel:** Ist der Bereich der dritten Achse größer als der der beiden anderen, ragt die Figur in die Texte. Höhe gestaucht zeichnen (Faktor in die Funktion) und den Bereich gleich wählen; das im Text der Figur sagen.
3. **Rand einer wandernden Zelle:** zwei Bögen als `curve` mit einem Parameter von 0 bis 1, zwei Strecken zwischen unsichtbaren Punkten.
4. **Verweise in Aufklapper:** Eine Gleichung in einer zugeklappten Lösung nicht als Ziel nehmen; stattdessen die Seite und die Nummer der Aufgabe nennen.

## Was an „Dreifachintegrale“ aufgefallen ist (2026-11-29)

1. **Volumenstück aus zwölf Kanten:** jede Kante eine `curve3d` über einen Parameter von 0 bis 1; das Seiten-Skript erzeugt die zwölf Zeilen aus drei Schleifen (je vier Kanten entlang r, θ und φ) in drei Farben.
2. **Näherung in der Mitte nehmen:** Eine Näherung „Faktor mal Schritte“ für ein nicht mehr kleines Stück stimmt nur, wenn der Faktor in der Mitte des Stücks genommen wird; am Eckpunkt lag sie hier bei 0,13 statt 0,21.
3. **Geschachtelte große Klammern** um drei Integrale machen eine Zeile zu breit; die drei Integralzeichen ohne Klammern hintereinander setzen und die Lesereihenfolge im Satz davor sagen.

## Was an den Seiten zur Vektoranalysis aufgefallen ist (2026-11-29)

1. **Ebenes Flächenstück im Raum, das sich kippen lässt:** vier unsichtbare `point3d` mit Funktionen als Koordinaten, darüber `polygon3d(view, [Q1, Q2, Q3, Q4]) << fillColor: …, fillOpacity: 0.3 >>`; es läuft mit dem Regler mit.
2. **Feste Pfeile im Raum:** je zwei unsichtbare feste `point3d` und `line3d(…) << lastArrow: true >>`; die Namen der Punkte schreibt das Seiten-Skript aus den Koordinaten.
3. **Ein Feld, das mit dem Regler wechselt:** je Gitterpunkt ein unsichtbarer Punkt, dessen Koordinaten zwei Funktionen `fxk(x, y)` und `fyk(x, y)` mit Fallunterscheidung lesen, und ein `arrow([x, y], E)`. Ein Pfeil der Länge null wird nicht gezeichnet.
4. **`\operatorname{div}` und `\operatorname{rot}`** werden gezeichnet.
5. **`\oiint` wird gezeichnet, aber klein:** Das Zeichen fehlt in den großen Schriften von MathLive, es steht dann in Textgröße neben einem großen `\iiint`. Für geschlossene Flächen deshalb `\oint` schreiben (wie viele Physikbücher) und im Text sagen, dass der Kreis nur „geschlossen“ bedeutet.
6. **Zellen, die sich auseinanderziehen lassen:** je Zelle vier unsichtbare Punkte mit Funktionen als Koordinaten (Mitte hängt am Regler), darüber `polygon(C1, C2, C3, C4)`, und je Wand zwei unsichtbare Punkte mit `arrow(A, B)`. Pfeile, die sich zusammengeschoben gegenüberstehen, um einen kleinen Versatz längs der Wand verschieben, sonst liegen sie aufeinander.
7. **Eine Fläche über festem Rand, die der Regler wölbt:** `parametricsurface3d(view, fx, fy, fz, [0, 1], [0, 2 * PI])` mit der Höhe aus dem Regler, der Rand als `curve3d`, der Umlaufsinn als zwei kurze `line3d` mit `lastArrow`.
8. **Text unter einer räumlichen Figur:** Der Boden des Würfels reicht bis etwa −6,5. Zwei Zeilen Beschriftung gehören auf −7,0 und −7,55, das Bild dafür bis −8,1.
9. **Messung trifft keine Seite:** Die Adresse einer Seite schreibt die Keys klein und mit Bindestrichen (`/wissen/mathe/analysis-zwei/satz-von-gauss`). Mit Unterstrichen meldet die Messung „0 Zeilen, 0 Figuren, keine Probleme“; das ist kein gutes Ergebnis, sondern eine leere Seite.
10. **Eigene kurze Achsen statt der fertigen:** Die fertigen Achsen laufen über das ganze Bild, also auch durch Regler und Beschriftung darunter. Der Seiten-Helfer hat dafür `own_axes(…)`: zwei Strecken mit Pfeil, Striche und Zahlen als Text; mit `y_labels_left` stehen die Zahlen links der Achse (nötig, wenn rechts Linien auf dieser Höhe laufen). Regler, Wert und Erklärung stehen in einem Streifen unter dem Bild.
11. **Richtungsfeld:** die Striche als feste Strecken aus dem Skript, das Raster um einen halben Schritt versetzt, damit kein Strich auf einer Achse oder unter einer Zahl liegt.
12. **Streckenzug mit einstellbarer Schrittweite:** die Ecken über eine geschlossene Formel, dazwischen linear mit `floor`; als `curve` über einen Parameter von 0 bis 1 mit `numberPointsHigh` und `doAdvancedPlot: false`, sonst werden Ecken rund.
13. **Bahnen in der Ebene, die an der Kante enden:** je Bahn ein `curve`, dessen beide Funktionen `0 / 0` liefern, sobald der Punkt außerhalb liegt (eine gemeinsame Funktion `drin`); Pfeile für die Richtung als `arrow` vom Startpunkt zu einem unsichtbaren Punkt kurz danach.
14. **Negative Zahlen in der Anzeige:** `zahl` schreibt einen Bindestrich; mit dem Baustein `MINUS` des Seiten-Helfers (`mz`) steht ein echtes Minuszeichen.

## Was an den Seiten zur Relativitätstheorie aufgefallen ist (2026-11-29)

1. **Unterstrich in einer Beschriftung:** JSXGraph liest `E_kin` als „E mit Index k“ und schreibt „in“ normal dahinter. Beschriftungen ohne Unterstrich schreiben (ausschreiben) oder den Index bewusst als `E_{kin}` setzen.
2. **Beschriftung einer waagerechten Linie:** nicht als Zahl an die Achse setzen, wenn die Linie auf dieser Höhe bis zur Achse läuft (sie wird durchgestrichen), sondern ans freie Ende der Linie.
3. **Gekippte Achsen (Minkowski-Diagramm):** Strecken vom Ursprung zu einem Punkt mit Funktion als Koordinate; die Einheiten als kleine Punkte bei γ·k·(β, 1) und γ·k·(1, β); ein Punkt, dessen Funktion `0 / 0` liefert, wird nicht gezeichnet (so verschwinden Einheiten außerhalb des Bilds).
4. **Zwei Regler in einer Figur:** gehen; im Figuren-Prüfer heißen sie `Figur:0` und `Figur:1` in der Reihenfolge des Codes.
5. **Zwei Formeln mit Text in einer Zeile** (`… \quad \text{(…)}, \qquad … \quad \text{(…)}`) werden bei 760 Pixeln verkleinert: jede in eine eigene Gleichung.

## Was an den Seiten zu Funktionentheorie und Statistik aufgefallen ist (2026-11-30)

1. **Keine Funktion, die sich selbst aufruft:** In JessieCode rechnet eine rekursive Funktion falsch (der Parameter wird vom inneren Aufruf überschrieben; `log(5!)` kam als 5,61 statt 4,79 heraus). Stattdessen die eingebauten Funktionen nehmen: `binomial(n, k)`, `factorial(k)`, `pow(a, b)`, `erf(x)`, `ln(x)`, `cosh(x)`, `atan(x)`. `gamma(x)` ist NICHT die Gammafunktion.
2. **Balken, die sich mit Reglern ändern:** Baustein `dynamic_bars` im Seiten-Helfer (je Balken vier Punkte, zwei davon mit einer Funktion als Höhe, und ein `polygon`).
3. **Messreihen und fertige Datenreihen:** `curve([x1, x2, …], [y1, y2, …])` zeichnet einen Streckenzug aus zwei Listen; die Zahlen schreibt das Seiten-Skript (mit festem Startwert für Zufallszahlen, damit die Figur bei jedem Lauf dieselbe ist).
4. **Gefüllte Fläche unter einer Kurve:** als EIN geschlossener Zug ohne Sprung (`curve(xq, yq, 0, 1)` mit `fillColor`, vier Abschnitte: Kurve, senkrecht hinunter, auf der Achse zurück, senkrecht hinauf; `doAdvancedPlot: false`). Hat der Zug einen Sprung, trennt JSXGraph ihn dort und füllt nur das Stück über der Sehne.
5. **Kurven, die am Rand des Zeichenbereichs enden sollen:** beide Koordinatenfunktionen liefern `0 / 0`, sobald der Punkt außerhalb liegt (gemeinsame Funktion `drin`); sonst laufen sie durch Regler und Text darunter.
6. **Kreis mit beweglichem Mittelpunkt oder Radius:** `circle(M, 1.2)` mit einem unsichtbaren Punkt `M`, oder `circle([0, 0], function () { … })`; mit `fillColor` und `fillOpacity` wird das Innere getönt.

## Was an den Seiten zur Mechanik aufgefallen ist (2026-11-30)

1. **Mehrere Gleichungen untereinander, am Gleichheitszeichen ausgerichtet:** `aligned` mit `linke Seite & = rechte Seite` je Zeile. Stehen in den Zeilen Brüche, zwischen die Zeilen `\\[0.6em]` setzen (MathLive nimmt den Abstand an); sonst kleben die Brüche aneinander.
2. **Nie zwei Formeln mit Wörtern in einer Zeile** („Schwerkraft: … Feder: …“): Die Wörter gehören in den Satz davor, in der Zeile stehen nur die beiden Formeln.
3. **Viele Schwingungen in einer Kurve** (Schwebung, 20 Perioden): `functiongraph` mit `doAdvancedPlot: false, numberPointsHigh: 2000, numberPointsLow: 2000`; mit der Voreinstellung tastet JSXGraph zu grob ab und die Kurve wird eckig.
4. **Marken an der Zeitachse, wenn Kurven durch die Achse laufen:** die Beschriftung nicht an die Achse, sondern unter die Zeichnung setzen (dort läuft keine Kurve); `own_axes` dafür ohne `x_ticks` aufrufen und die Marken selbst zeichnen.
5. **Ein Pfeil, der bei einer Reglerstellung die Länge null hat:** Der Endpunkt liefert dann `0 / 0`; JSXGraph zeichnet den Pfeil in dieser Stellung nicht (sonst bleibt eine Pfeilspitze ohne Schaft stehen).
6. **Kreis, dessen Radius vom Regler abhängt:** `circle(M, function () { return …; })` mit einem unsichtbaren festen Punkt `M`.
7. **Eine Gleichung in der Figur lösen (Kepler-Gleichung), ohne dass eine Funktion sich selbst aufruft:** die Newton-Schritte als eigene Funktionen `k0`, `k1`, `k2`, `k3` schreiben, jede ruft nur die vorige auf, jede mit einem eigenen Namen für ihren Parameter. Drei Schritte reichen bis Exzentrizität 0,6 (Fehler unter 10⁻⁸; im Prüfskript mit denselben Formeln nachgerechnet).
8. **Zahlen, die im Text gerundet weiterverwendet werden:** im Prüfskript auch mit dem gerundeten Zwischenwert nachrechnen (Satellit: Umlaufzeit aus der gerundeten Geschwindigkeit ergab 6043 statt 6044 s).

## Was an den Seiten zur Elektrizitätslehre aufgefallen ist (2026-11-30)

1. **Feld aus vielen Pfeilen, das sich mit einem Regler ändert:** je Pfeil zwei unsichtbare Punkte mit Funktionen als Koordinaten und ein `arrow`; die Feldkomponenten als Funktionen mit zwei Parametern, jede mit eigenen Parameternamen (`fx(xa, ya)`, `fy(xb, yb)`, `fb(xc, yc)`). 96 Pfeile laufen flüssig, machen die Seite aber groß (56 000 Zeichen); das Gitter so legen, dass kein Pfeil auf einer Ladung sitzt.
2. **Schaltbilder:** Drähte als `segment`, Widerstände und Spulen als `sketch_box`, Quelle als langer dünner und kurzer dicker Strich, Knoten als kleine Punkte; Beschriftung mit tiefgestellten Ziffern als Unicode-Zeichen (`U₁`, `R₃`), weil ein Unterstrich im Text einer Figur tiefstellt.
3. **Etwas, das nur bei einem Vorzeichen zu sehen sein soll** (blaue statt rote Ladung, Plus- oder Minuszeichen an einer Platte): zwei Elemente anlegen, jedes liefert `0 / 0` als Koordinate oder den leeren Text, wenn es nicht dran ist.
4. **Balken, deren Höhe vom Regler abhängt:** `polygon` aus zwei festen und zwei Punkten mit einer Funktion als Höhe, dahinter ein `sketch_box` als Rahmen für die volle Höhe.
5. **Vorzeichen in Figur und Text müssen dieselbe Zählrichtung haben:** Beim Schwingkreis zeigte die Figur den Strom mit umgekehrtem Vorzeichen zur Formel; jetzt zeigt die Figur die Stärke, der Pfeil die Richtung, und der Text erklärt das Minuszeichen.
6. **Derselbe Buchstabe für zwei Größen auf einer Seite** (Ladung und Güte): eine umbenennen und es im Kopf des Skripts festhalten (auf „Schwingkreis“ heißt die Ladung $q$).
7. **Seiten-Skripte mit `python3 -W error::SyntaxWarning` laufen lassen:** Ein Stück LaTeX ohne `r` vor dem Anführungszeichen (`' = q\,'`) fällt dann sofort auf, statt als Warnung unterzugehen.

## Was an den Seiten zur Elektrodynamik aufgefallen ist (2026-11-30)

1. **Schrägansicht in einer ebenen Figur** (Magnetfeld quer zur Bildebene): Die Kurve wird als $(x - a\,b(x),\ -d\,b(x))$ gezeichnet. Ist $a$ zu groß, läuft sie rückwärts und faltet sich über sich selbst (Bedingung: $a$ mal größte Steigung von $b$ kleiner als 1). Bei Wellenlänge 6 und Amplitude 1,8 geht $a = 0{,}35$, nicht $0{,}6$.
2. **Matrix mit Brüchen in den Einträgen:** In einer `pmatrix` werden Brüche klein und die Zeilen kleben; Einträge mit Schrägstrich schreiben (`E_x/c`). Wird die Matrix bei 760 Pixeln zu breit, das Formelzeichen davor in den Satz nehmen.
3. **Hilfslinien, die über den Rand der Figur hinauslaufen**, enden besser an einem Punkt der Kurve.
4. **Formeln einer Seite gegeneinander nachrechnen** (Intensität aus dem Feld, Leistung als Integral der Intensität, Sonderfall aus der allgemeinen Formel): Das findet Faktoren 2 und π, die ein Vergleich einzelner Zahlen nicht findet. Für Tensoren: mit beliebigen glatten Potentialen und zufälligen Feldern rechnen, nicht mit einem Sonderfall.
5. **Probe mit absoluter Schranke bei sehr kleinen Zahlen:** Das Prüfskript meldete einen Fehler bei 10⁻³⁹ gegen 10⁻³⁹ (Rundung der Maschine); bei solchen Größen das Verhältnis prüfen.
6. **Langsame Leitung:** `pi_seitenlinks.py` liest jede Seite einzeln; bei schlechter Verbindung dauert ein Lauf Minuten und rutscht in den Hintergrund. Die Änderung selbst war dann schon geschrieben und zurückgelesen; den Probelauf danach einfach wiederholen.

## Was an den Seiten zu Wellen und Optik aufgefallen ist (2026-11-30)

1. **Text in einer Figur, der umbricht:** Bei Schriftgröße 13 passen in eine Figur mit Seitenverhältnis um 1,9 etwa 85 Zeichen; ein längerer Satz bricht um und rutscht in die Zeile darunter. Kürzen, nicht verkleinern.
2. **Achsenname am rechten Rand:** `own_axes` setzt ihn ans Ende der Achse; ist der Name lang („Ort in mm“), braucht die Figur rechts etwa zwei Einheiten mehr Platz, sonst bricht er um.
3. **Strahlen, die aus dem Bild laufen würden** (Strahlengang an der Linse): den Endpunkt so rechnen, dass der Strahl an einer festen Höhe über der Beschriftung endet (zwei Fälle mit `if`).
4. **Schalter mit zwei Stellungen:** ein kurzer Regler von 0 bis 1 mit `snapWidth: 1` und daneben ein Text, der die Stellung in Worten nennt („Das Licht kommt aus der Luft.“).
5. **Kurven mit Nullstellen im Nenner** (sin β/β, Gitterformel): den Grenzwert mit `if (abs(…) < 0.000001)` eigens zurückgeben.
6. **Zählbare Aussagen einer Figur nachzählen:** Für die Gitterkurve habe ich Höchstwert, Nullstellen und die Zahl der Nebenmaxima (N − 2) im Prüfskript aus der Formel gezählt, nicht nur das Bild angesehen.

## Was an den Seiten zu Spin und Zeeman-Effekt aufgefallen ist (2026-11-30)

1. **Messen und Anlegen nie in einem Befehl:** Am 2026-11-30 um 13:28 ging „Zeeman-Effekt“ mit einer auf 0,91 verkleinerten Zeile auf den Pi, weil beide Schritte mit `&&` verkettet waren (das Messen endet immer mit Erfolg). Seitdem sperrt `anlegen.sh`: Es legt nur an, wenn `pi/messung.json` für genau diese Adresse eine Messung enthält, die jünger ist als die Seiten-Datei, bei 760 Pixeln gemacht wurde, Zeilen gefunden hat und keine verkleinerte Zeile meldet.
2. **Lange Formeln kürzer schreiben, bevor man sie teilt:** Der Landé-Faktor passt als $g_J = \tfrac{3}{2} + \ldots$ in die schmale Ansicht, als $1 + \ldots$ nicht; beides ist dieselbe Formel. Runde Klammern ohne `\left` und `\right` sind schmaler.
3. **Mehrere Werte mit derselben Einheit:** die Einheit einmal ans Ende; drei Ergebnisse untereinander statt nebeneinander.
4. **Schema ohne Regler** (Niveauschema): Beschriftungen neben die Pfeile und unter gestrichelte Linien setzen, nie auf sie; im Bild prüfen.
5. **`pi_seitenlinks.py` liest jetzt mit sechs Verbindungen gleichzeitig** (38 statt über 200 Sekunden bei 133 Seiten); **`pi_vergleich.py`** vergleicht Seiten auf dem Pi mit den lokalen Dateien und wiederholt einen Abruf bis zu viermal, wenn die Leitung hängt.

## Was an den Seiten zur Festkörperphysik aufgefallen ist (2026-11-30)

1. **Kurven, die sich nicht als Formel schreiben lassen** (Debye-Funktion mit Integral, spontane Magnetisierung aus einer Gleichung, die sich nur durch Probieren lösen lässt): im Skript der Seite in Python ausrechnen und als Linienzug aus 40 bis 80 `segment`-Stücken in die Figur schreiben. Soll ein Regler den Wert dazu zeigen, bekommt er feste Schritte (`snapWidth`), und das Skript schreibt eine Tabelle als Funktion aus `if`-Zeilen dazu. Geprüft: die Figur zeichnet, der Punkt sitzt auf der Kurve.
2. **Funktionen, die es in der Figur nicht sicher gibt** (`tanh`): mit `exp` selbst schreiben, als $\frac{1 - e^{-2x}}{1 + e^{-2x}}$; eine weiche Stufe als $\frac{1}{1 + e^{2x}}$.
3. **Zwei Bilder in einer Figur** (links Bandkanten, rechts Kennlinie; links zeichnerische Lösung, rechts das Ergebnis): Achsen von Hand aus `segment` und `text` setzen, weil `own_axes` nur ein Achsenkreuz im Ursprung zeichnet; ein Regler bewegt in beiden Bildern einen Punkt.
4. **Dynamisch gefüllte Fläche** (Bandlücke, supraleitender Bereich): `polygon` aus unsichtbaren Punkten, deren Koordinaten Funktionen sind; für eine krumme Grenze rund 30 feste Punkte aus dem Skript.
5. **Zahlen in der Figur kurz halten:** Der Baustein `zahl` rundet auf zwei Stellen; bei Werten über 10 ganze Zahlen ausgeben („251 µA“, nicht „251,35 µA“), bei sehr kleinen Werten die Einheit wechseln (nA, µA, mA) oder auf drei Stellen runden.
6. **Tiefgestellte Buchstaben in Figuren:** Unicode kennt ₀ bis ₉ und einige kleine Buchstaben (ₛ, ₐ), aber kein tiefgestelltes F oder C. Dann das Wort ausschreiben („Fermi-Energien“, „Curie-Temperaturen“) oder die Achse in Einheiten der Größe beschriften.
7. **Eine einzeln nummerierte Zeile, die nur eine Zahl ist** („2 N“), gehört in den Satz, nicht in eine Gleichung.
8. **Formeln bei 760 Pixeln:** Fünfmal im Kapitel war eine Zeile verkleinert (0,81 bis 0,95), jedes Mal vor dem Anlegen bemerkt, weil `anlegen.sh` sperrt. Abhilfe je nach Fall: eine Kette auf zwei Zeilen, ein Produkt mit `\cdot` in die zweite Zeile, eine Abkürzung im Satz davor ($\frac{1}{N} = \frac{1}{N_A} + \frac{1}{N_D}$) statt der Summe unter der Wurzel.
9. **Fällt die Namensauflösung mitten in einer Anmeldung aus** (2026-11-30, 14:54), ist nichts abgeschickt worden. `pi_session.py` versucht den Aufruf deshalb bis zu fünfmal neu; `anlegen.sh` hebt die ganze Ausgabe auf und liest die Bestätigungen (201, 204) aus allen Zeilen, nicht nur aus den letzten vier. Ob wirklich abgemeldet wurde, lässt sich auf dem Pi lesend prüfen: In `users_refresh_token` darf keine lebende Zeile mit dem Beginn der Anmeldung stehen.
10. **Rundungen und Vergleiche stimmten im Entwurf mehrfach nicht** („hundertmal weniger“ war ein Faktor 61, „zehntausendmal“ ein Faktor 32 600, 25,3° war 25,2°): Jede Zahl im Text steht in der Rechenprobe der Seite, auch die beiläufigen Vergleiche.

## Was an den Seiten zur Werkstoffkunde aufgefallen ist (2026-11-30)

1. **Ausblenden über 0/0 taugt nicht für Flächen:** Ein `polygon`, dessen Ecken auf 0/0 gesetzt werden, wird nicht neu gezeichnet und bleibt als Fläche stehen (bemerkt an der Wand des Kragarms beim Umschalten auf „zwei Stützen“). Für Punkte, Strecken und Pfeile geht 0/0 weiter. Flächen, die gerade nicht gebraucht werden, schiebt man aus dem Bild (Koordinate −50).
2. **Umschalten zwischen Fällen** (Kragarm oder zwei Stützen; vier Lagerungsfälle; neun Metalle): ein Regler mit `snapWidth: 1` und je eine Funktion aus `if`-Zeilen für Form, Text und Zahlenwert. Listen (Name, Zeichen, Wert) schreibt das Skript der Seite aus einer Python-Liste in solche Funktionen.
3. **Diagramm zum Ablesen** (Zustandsdiagramm, Stahlecke): Linien als gerade Stücke zwischen den Festpunkten; zwei Regler setzen den Zustandspunkt; eine Funktion `zustand()` liefert das Gebiet als Zahl, daraus folgen die Enden des Strichs von Phase zu Phase und der Text mit Zusammensetzungen und Anteilen. In der Rechenprobe prüfen, dass sich die Linien in den Festpunkten treffen.
4. **Prozentzeichen im Figurentext** vertragen sich nicht mit dem Einsetzen über `%` in Python: entweder `%%` schreiben oder mit `replace` einsetzen.
5. **Logarithmische Achsen** (Lastwechsel, E-Modul über der Temperatur, Korngröße): die Funktion in den Zehnerlogarithmus umrechnen und die Striche der Achse von Hand beschriften („10⁴“, „100 MPa“); dazusagen, dass die Achse logarithmisch ist.
6. **Große Zahlen im Figurentext** lesbar machen: ab 10 000 auf Tausender runden und mit Lücke schreiben („251 000“), ab einer Million als „1,2 Millionen“.
7. **Beschriftungen in schmalen Gebieten** eines Diagramms liegen leicht auf einer Linie oder dem beweglichen Strich; in jeder Stellung der Regler ansehen, die das Gebiet trifft.
8. **Das Messwerkzeug öffnete höchstens 80 Aufklapper.** Die Übungsseite mit 46 Aufgaben hat 92; zwei Gleichungen waren beim ersten Lauf nicht gemessen (bemerkt an „offene Aufklapper: 80“ und 13 statt 15 Zeilen). `fit_alle.py` öffnet jetzt bis zu 600, zeigt „x von y“ und meldet es als Problem, wenn einer zu bleibt; dann sperrt `anlegen.sh`.
9. **Uhrzeiten im Protokoll** nur aus der Ausgabe von `date` nach dem Schritt übernehmen, nie schätzen (dreimal stand eine Messzeit im Protokoll, die nach dem Anlegen lag; jedes Mal berichtigt).

## Was an den Seiten zur Fourier-Analysis aufgefallen ist (2026-11-30)

1. **Schleifen in Figuren gehen:** `for (k = 1; k <= n; k = k + 2) { … }` in einer Funktion, für Teilsummen, DFTs und Maxima über Stichproben. Vorher an einer Probe gegen die Rechnung geprüft. Die Laufvariablen sind global; jede Funktion bekommt eigene Namen (`kw`, `nb`, `ka`).
2. **Fläche unter einer Kurve:** das Element `integral([a, b], kurve)`; seine vier Hilfspunkte ausblenden (`curveLeft`, `curveRight`, `baseLeft`, `baseRight`, `label`). Es füllt immer bis zur Achse $y = 0$; die Grundlinie der Kurve muss also bei $0$ liegen. Positive und negative Teile färbt man getrennt, mit zwei Kurven $\max(f, 0)$ und $\min(f, 0)$.
3. **Hilfsfunktionen vor ihrer Verwendung definieren:** Stand `zahl3` hinter dem Text, der es benutzt, wurde ungerundet angezeigt.
4. **Ausgeschriebene Reihen** („$\frac{4}{\pi}\left(\sin t + \frac{\sin 3t}{3} + \ldots\right)$“ mit Vorfaktor und linker Seite) sind bei 760 Pixeln fast immer zu breit: gleich als Kette mit Vorfaktor oben und Klammer in der zweiten Zeile schreiben.
5. **Wörter und Wertebereiche gehören in den Satz**, auch „mit“, „statt“, „für alle $m$“; als Ersatz für „statt“ dient ein Pfeil.
6. **Verweise auf eine Gleichung einer anderen Seite immer mit dem Seitennamen** („Seite „…“ (↗)“); ein nacktes „(↗)“ sagt dem Leser nicht, wohin es geht. Vor dem Messen danach suchen: `grep "s.ref(…, KEY)"` ohne „Seite „“ in derselben Zeile.
7. **Hand-Verknüpfungen nur einmal anwenden:** Hängt ein Eintrag in `BY_HAND` Text an, bleibt der alte Text im neuen enthalten. `pi_seitenlinks.py` überspringt einen Eintrag jetzt, wenn der Teil des neuen Textes vor dem ersten Seitentitel schon da ist (der Titel selbst ist nach dem Anwenden ein Link).
8. **Theorieseiten mit eigenen Aufgaben:** Der Baustein `task_builder` funktioniert auch auf Theorieseiten (ContentBox „Aufgaben zu dieser Seite“); die Übungsseiten des Kapitels wiederholen keine dieser Aufgaben.

## Was an den Seiten zur Molekülphysik, zu Plasmonen und Bändern aufgefallen ist (2026-11-30)

1. **Der Platz einer Seite ist ein Rang.** `PUT /api/admin/knowledge-page` mit `listingPosition` zählt alle Geschwister ab 1 neu durch (`KnowledgePageService.createListingPositionsWithPageAt`); ein Platz hinter dem letzten heißt „ans Ende“. Lücken vorab freihalten geht nicht. Eine neue Seite bekommt beim Anlegen gleich ihren Rang, die anderen rücken nach. Mehrere Seiten nacheinander umsetzen: von vorne nach hinten, jedes Ergebnis hängt von den Schritten davor ab.
2. **JessieCode kann mehr als gedacht:** `acos`, `log`, `floor` und `curve(fx, fy, 0, 2 * PI)` für Polardiagramme funktionieren; Funktionen dürfen `true` und `false` liefern. Elemente blendet man wie bisher aus, indem eine Koordinate auf $-50$ geht; das gilt auch für Strecken, deren Endpunkte Hilfspunkte mit Funktionen sind.
3. **Diskrete Zustände auf einer Kurve:** Für eine wählbare Zahl $N$ legt man feste Plätze an (zum Beispiel 30 Punkte) und schiebt die unbenutzten weg. Halb besetzte Niveaus brauchen eine eigene Markierung, sonst stimmt die Zahl der gezeichneten Elektronen nicht.
4. **Beschriftungen an Linien:** Liegt eine Beschriftung neben einer gestrichelten Verbindungslinie, auf die Seite setzen, zu der die Linie nicht läuft (über oder unter dem Niveau).
5. **Eine Übungsseite braucht mindestens eine abgesetzte Gleichung**, sonst meldet die Messung „ohne Zeilen“, und `anlegen.sh` sperrt. Zentrale Rechenschritte als Gleichung setzen hilft ohnehin beim Lesen.
6. **Aufgaben werden auf der Seite fortlaufend nummeriert** („Aufgabe 39“); die internen Namen („g2“) sieht der Leser nicht. Verweise auf andere Aufgaben derselben Seite deshalb als „die vorige Aufgabe“ oder mit der angezeigten Nummer.
7. **Vor einer neuen Aufgabe auf der Übungsseite des Kapitels nachsehen**, ob dieselbe Rechnung schon dort steht (bei „Bänder aus Atomorbitalen“ war es so); dann eine andere Rechnung nehmen und auf die vorhandene verweisen.
8. **Zahlen aus Modellen als solche kennzeichnen:** etwa „im Ansatz von Heitler und London rund 10 eV“, wenn der gemessene Wert anders ist oder nicht nachgeprüft wurde.
9. **„Kasten“ auch in Physiktexten vermeiden** (Teilchen im Kasten): Die Wörtersuche vor dem Messen schlägt an; der Begriff der Plattform ist „Potentialtopf“, wie auf der Schrödinger-Seite.

## Was an den Seiten zur Thermodynamik aufgefallen ist (2026-11-30)

1. **Unterstrich im Text einer Figur wird tiefgestellt:** `'v_rms'` erschien als „v“ mit tiefgestelltem „r“ und dahinter „ms“. In Texten von Figuren keine Unterstriche; Klartext oder fertige Zeichen (`√⟨v²⟩`, `Tc`). Unicode-Hochzeichen nicht als Ersatz für Tiefstellung missbrauchen.
2. **Kreisprozesse als geschlossene Kurve:** `curve(fx, fy, 0, 4)` mit stückweisen Funktionen (je Abschnitt ein Bereich von `t`, Volumen geometrisch zwischen den Ecken verteilt) zeichnet und füllt den Kreis in einem Stück; die Fläche ist sichtbar die Arbeit.
3. **Aufwendige Rechnungen vorab:** Die Maxwell-Konstruktion der Van-der-Waals-Isothermen habe ich in Python genau gerechnet (Bisektion auf gleiche Flächen) und als Tabelle mit linearer Zwischenrechnung in die Figur gelegt; geprüft an einem bekannten Wert. Kleine Integrale (Anteil des Lichts im Sichtbaren) gehen dagegen direkt in der Figur mit einer Schleife.
4. **Maßstab der Figur vor dem Zeichnen für die Ränder der Regler ausrechnen:** Mehrmals lagen Kurven bei den äußersten Reglerwerten außerhalb des Bildes (Otto bei hoher Verdichtung, Entropiezunahme bei sehr kleiner Temperatur, freie Enthalpie bei 450 K).
5. **Wörter in Formeln:** auch „konst.“ und „beim Schmelzen“ gehören nicht in eine Formel; die Poisson-Gleichungen stehen mit dem Anfangszustand ($p V^\kappa = p_1 V_1^\kappa$).
6. **Seitentitel vor dem Verweis nachsehen:** „Reflexion und Brechung“, „Kondensator“, „Binomial- und Poisson-Verteilung“, „Kirchhoffsche Regeln und Netzwerke“ hießen anders, als ich sie im Kopf hatte; die Prüfung „unverlinkt“ zeigt es vor dem Messen.

## Was beim Umbau von „Eisen und Stahl“ aufgefallen ist (2026-11-30)

1. **Reihenfolge beim Umziehen einer Gleichung:** Erst die Seiten ändern, die auf die Gleichung verweisen (hier Aufgabe f6 auf „Übungen: Werkstoffkunde“ auf das neue `h1`), dann die Seite hochladen, die die Gleichung verliert. Sonst zeigt ein Verweis eine Weile ins Leere.
2. **Verweisziel einer schon verlinkten Nennung ändern** geht nicht über `BY_HAND`: Die Sperre gegen doppeltes Anhängen prüft den Text vor dem ersten Seitentitel, und „(Seite “ steht auf jeder Seite. Solche Änderungen über das Skript der Seite, messen und normal speichern.
3. **Vor dem Umbau mit dem alten Stand vergleichen:** Das alte Skript in einen eigenen Ordner erzeugen und die Abschnitte vergleichen; so ist belegt, dass sich nur das Gewollte ändert.
4. **Übersichtsseiten brauchen eine abgesetzte Gleichung**, sonst sperrt `anlegen.sh` (hier die beiden Reduktionsgleichungen des Eisenerzes).
5. **Schematische Schaubilder vorher durchrechnen:** Für das ZTU-Schaubild habe ich die Abkühlkurven gegen die Umwandlungslinien gerechnet, damit Wasser, Öl, Luft und Ofen wirklich die Gefüge treffen, die der Text nennt.

## Was an den Seiten zur Allgemeinen Relativitätstheorie aufgefallen ist (2026-11-30)

1. **HTML in Texten einer Figur wird nicht ausgewertet:** `'10<sup>3</sup>'` erschien wörtlich mit den spitzen Klammern. Hochzahlen in Figuren deshalb als fertige Zeichen (`10¹⁸`); für Werte, die ein Regler ändert, eine kleine Funktion, die Ziffern in ⁰–⁹ umsetzt.
2. **Bogensekunden in Python-Strings:** `$43''$` in einem String mit einfachen Anführungszeichen beendet den String; Python setzt den Rest dann als zweiten, nicht rohen String daneben, und `\c` wird zum Fehler. In Formeln `^{\prime\prime}` schreiben.
3. **Kurven abschneiden statt verzerren:** Werte, die oben oder unten aus dem Bild laufen (effektives Potential am Horizont), gibt die Funktion als `sqrt(-1)` zurück; JSXGraph lässt diese Punkte aus, und die Kurve zeichnet nicht durch Regler und Beschriftungen.
4. **Schnell schwingende Kurven** (Chirp mit bis zu 30 Schwingungen) brauchen `numberPointsHigh` und `numberPointsLow`, sonst werden die letzten Schwingungen eckig.
5. **Räumliche Skizzen in Python projizieren:** Für die Parallelverschiebung auf der Kugel habe ich Blickrichtung, Großkreise und Pfeile in Python gerechnet; in die Figur gehen nur die fertigen Zahlen. Großkreise als `cos t · u + sin t · v` mit zwei Einheitsvektoren, vorn durchgezogen, hinten gestrichelt.
6. **Verabredungen einmal festlegen:** Signatur (+,−,−,−) wie auf „Vierervektoren“, Riemann- und Ricci-Tensor wie bei Landau-Lifschitz; dann gilt `G = +κT`, und die Zeichen in Gezeitenformel und Newtonschem Grenzfall passen ohne Umwege. Wo es darauf ankommt (Metrik, Geodäten, Krümmung, Einstein-Gleichungen), sagt ein Hinweis, dass Bücher andere Verabredungen haben.

## Was an den Seiten zur Lagrange-Mechanik aufgefallen ist (2026-11-30)

1. **`\dots` kennt der Prüfer nicht,** `\ldots` schon. `\mathbb{1}` für die Einheitsmatrix habe ich vorsorglich durch `\mathbf{1}` ersetzt.
2. **Analytische Lösungen statt numerischer Integration:** Für die Figuren zu Noether (Oszillator mit gebrochener Drehsymmetrie) und zu den Normalmoden (Doppelpendel) gibt es geschlossene Formeln; die Figur rechnet sie für jeden Reglerwert neu, ohne Schrittverfahren.
3. **Schleifen in Figuren sind schnell genug:** die Bisektion für den Endwinkel der Zykloide (50 Schritte) und das numerische Integral der Weglänge (60 Stützstellen) laufen bei jedem Punkt der Kurve neu, ohne dass der Regler hakt.
4. **Unmögliche Reglerstellungen abfangen:** Liegt die gewählte Energie unter dem Minimum des effektiven Potentials, setzt die Figur sie auf die Kreisbahn, statt nichts zu zeigen. Ebenso beim Seil, das schlaff würde: der Teil der Kurve mit negativer Kraft grau gestrichelt.
5. **Breite Lagrange-Funktionen** passen bei 760 px fast nie in eine Zeile; `chain()` mit zwei Zeilen (kinetischer und potentieller Teil) gleich beim Schreiben verwenden.
6. **Vor dem Verweis prüfen, ob die Seite existiert:** Eine Seite „Partielle Integration“ gibt es nicht; die Integralrechnung fehlt in Analysis 1 ganz. Dort steht jetzt die Formel im Text statt eines Verweises.

## Was an den Seiten zur Integralrechnung aufgefallen ist (2026-11-30)

1. **JSXGraph hat ein Element `riemannsum`** (`riemannsum(f, n, Art, a, b)` mit den Arten `left`, `right`, `middle`, `lower`, `upper`, `trapezoidal`, `simpson`; `n`, Art und Grenzen dürfen Funktionen sein). Mit einem Paar `[g, f]` als erstem Argument füllt es die Fläche zwischen zwei Kurven, auch auf einer verschobenen Achse. Feine Summen ohne Rand (`strokeWidth: 0`) eignen sich als Schattierung.
2. **`.Value()` an `riemannsum` erlaubt JessieCode nicht** („unknown property“). Die Summe rechnet die Figur deshalb in einer eigenen Schleife, für Unter- und Obersumme mit Stichproben im Streifen.
3. **Eine geschlossene Kurve mit Sprung füllt falsch:** Eine Fläche als `curve` (erst die Kurve, dann zurück auf der Achse) riss am senkrechten Sprung ab, die Füllung lief schräg. Abhilfe: `riemannsum` zwischen zwei Funktionen oder ein `polygon` aus Punkten mit Funktions-Koordinaten (24 Ecken gingen flüssig).
4. **`\hline` kennt der Prüfer nicht;** Tabellen in Formeln mit `{l|l}` und Abstand `\\[4pt]`. Kopfzeilen mit Wörtern gehören nicht in die Formel, sondern in den Satz davor.
5. **Zahlen in Figuren mit Komma:** `round(...)/1000000` gibt einen Punkt aus. Eine kleine Funktion mit `replace('.', ',')` und echtem Minuszeichen für sechs Stellen.
6. **Keine Platzhalter-Zeilen und kein nachträgliches `replace` im Skript:** Zweimal sind mir unsichtbare Hilfstexte oder Ersetzungen auf dem Figurencode stehen geblieben; sie gehören direkt richtig geschrieben.

## Was an den Seiten zu Analysis 1 aufgefallen ist (2026-12-01)

1. **`polygon` braucht die Ecken einzeln:** `polygon([p1, p2, p3])` mit einer Liste bricht mit „Can't create point
   with parent types 'object' and 'object'“ ab; `polygon(p1, p2, p3)` geht, auch mit 32 Ecken aus Punkten mit
   Funktions-Koordinaten (Kreis- und Hyperbelsektor).
2. **`functiongraph` nimmt Funktionen als Grenzen:** `functiongraph(f, function () { … }, function () { … })` zeichnet
   nur das Stück, das ein Regler festlegt (dickes Graphstück im ε-δ-Streifen, Logarithmus nur, wo er im Bild bleibt).
3. **Ein Regler, mehrere Bilder:** Graphen und Punkte, die gerade nicht gewählt sind, geben `sqrt(-1)` zurück und
   verschwinden. So zeigt eine Figur per Regler vier Arten von Unstetigkeit oder drei Arkusfunktionen.
4. **Rundung des Reglers abfangen:** `1/ε` ist bei ε = 0,1 aus dem Regler manchmal 9,999…; `floor(1/ε + 1e-9) + 1`
   gibt das richtige N. Regler-Raster neben heikle Werte legen (−1,95 … 3,95 statt durch −1 und 3), wenn dort eine
   doppelte Nullstelle läge, die das Vorzeichen-Suchen nicht findet.
5. **Kurven, die über den Rand laufen, abschneiden:** Partialsummen und Logarithmen laufen sonst in die Textzeilen
   unter der Achse; `if (abs(v) > Grenze) { return sqrt(-1); }` oder dynamische Grenzen. `own_axes` braucht die
   Pixelmaße der Figur (ux, uy etwa 8 Pixel); falsche Werte setzen die Beschriftung auf die Achse.
6. **Jede Zahl in einer Figur vorher in Python nachrechnen** (N zu ε, Nullstellen, Partialsummen, Umordnung) und mit
   dem Bild an beiden Reglerenden vergleichen. Breite Formeln (zwei Aussagen mit `\qquad`) gleich auf zwei Gleichungen
   oder eine `chain` verteilen; bei 760 Pixeln wurde das sonst sechsmal nötig.

## Was an den Seiten zu Lineare Algebra 1 aufgefallen ist (2026-12-01)

1. **JessieCode: Zuweisungen an Parameter einer Funktion wirken nicht.** Die Symmetrien des Quadrats bewegten sich
   nicht, solange die Funktion ihren Parameter umrechnete; für jeden Fall eine eigene, ausgeschriebene Formel geht.
2. **Ein Vieleck mit `NaN`-Ecken bleibt stehen** (anders als Punkte und Graphen, die mit `sqrt(-1)` verschwinden).
   Das gerade nicht gebrauchte Vieleck legt man auf den Ursprung zusammen (alle Ecken `0`).
3. **In Gleichungen kein `\text{…}`, `\dots` oder `\hline`:** Die Prüfung meldete Formelfehler; Worte gehören in
   den Absatz davor oder danach. Eine nummerierte Liste mit nur einem Punkt zeigt jedes Mal „1.“: dann ein Absatz.
4. **Breite Gleichungen untereinander setzen:** Schon vier Legendre-Polynome in einer Zeile wurden bei 1300 Pixeln
   verkleinert (0,99), bei 760 auf 0,53. Gleichungssysteme, Rechenketten und Listen von Formeln als `aligned` mit
   einer Zeile je Teil; zwei Matrizen nebeneinander auf zwei Gleichungen.
5. **Im Fließtext:** `\sum` mit Grenzen darunter macht die Zeile hoch, `\sum\nolimits_{i<k}` nicht. Brüche in einer
   `pmatrix` werden klein; `\dfrac` und `\\[8pt]` zwischen den Zeilen machen sie lesbar.
6. **Langsame Leitung:** Beim Anlegen meldete die Außenansicht zweimal „0 von 1 Figuren gezeichnet“ und einmal gar
   nichts, weil die Zeichenbibliothek erst nach 50 Sekunden ankam; nach längerem Warten waren alle gezeichnet. Einmal
   kam die Seitenliste nur halb an. `anlegen.sh` wartet seither länger und übernimmt die Liste erst nach einer Prüfung.

## Was an den Seiten zu den Anfängen der Quantenmechanik aufgefallen ist (2026-12-01)

1. **Viele Zufallspunkte machen den Figurtext groß:** 600 Elektronentreffer am Doppelspalt mit je einer eigenen
   Bedingung und Balken mit langen Ketten `if (…) { nn = nn + 1; }` ergaben 175 KB Inhalt. Mit zwei Hilfsfunktionen
   (`hy(k, y)` zeigt Treffer k erst ab N > k, `c(k)` zählt ihn) und 500 Treffern sind es 108 KB, so viel wie
   „Radioaktivität“. Mehr sollte eine Seite nicht haben.
2. **Gleichungen ohne geschlossene Lösung** (Energien im endlichen Topf): in Python mit Bisektion lösen und als Tabelle
   je Reglerstellung einsetzen; den Index liefert `round((Wert − Start) / Schritt)`.
3. **Komplexe Rechnungen reell ausschreiben:** JessieCode kennt keine komplexen Zahlen. Für |ψ|² an der Tunnelbarriere
   die Formeln erst in Python gegen die komplexe Rechnung prüfen (Abweichung 10⁻¹⁶), dann mit `cosh`, `sinh`, `cos`
   ausgeschrieben einsetzen.
4. **„−0“ vermeiden:** `mz(cos(θ))` gab bei 270° „−0“, weil der Wert −1,8 · 10⁻¹⁶ ist. Vor dem Vorzeichen runden:
   `mz(round(100 * v) / 100)`.
5. **Zwei Regler prüfen:** `REGLER="0:0=…,0:1=…"` setzt beide; Bilder an den Ecken beider Bereiche ansehen.

## Was an den Seiten zur Atomphysik aufgefallen ist (2026-12-01)

1. **Seitentitel nachsehen, nicht aus dem Gedächtnis schreiben:** „Hertzscher Dipol“ heißt „Der Hertzsche Dipol“. Der
   Probelauf des Link-Werkzeugs meldete die Nennung als „Titel ohne Seite“; erst dann wurde sie berichtigt. Bei
   Handverweisen muss der Text vor dem ersten „ neu sein, sonst hält das Werkzeug die Stelle für schon erledigt.
2. **Übungsseiten brauchen eine Gleichung:** Ohne abgesetzte Gleichung findet die Messung keine Zeilen, und
   `anlegen.sh` sperrt. Eine oder zwei Aufgaben bekommen ihre Formel als Gleichung.
3. **In JessieCode keine `max`-Aufrufe und kein `? :`** verwenden, solange nicht geprüft: eine kleine Hilfsfunktion mit
   `if` ist sicher.
4. **Achsennamen kurz halten:** „U/V“ oder „W/A“ am Ende der Achse brechen um; die Einheit gehört in die Textzeile.
5. **Modelle als Modelle kennzeichnen:** Stromkurve beim Franck-Hertz-Versuch und Röntgenspektrum sind vereinfachte
   Formeln; Text und Figur sagen das. Zahlen, die die Figur nennt (Zonen, Einbrüche), müssen zueinander passen.

## Was an den Seiten zu Matrizen und Tensoren aufgefallen ist (2026-12-02)

1. **JSXGraph setzt Texte selbst:** `^` wird zur Hochstellung (deshalb `exp(…)` statt `e^(…)`), `_` stellt nur das
   nächste Zeichen tief (`ε_ij3` wird falsch). Indizes in Figurtexten als Unicode schreiben: `εᵢⱼ₃`, `A₁₂`.
2. **`zahl()` rundet auf zwei Stellen:** Bei kleinen Abständen (Neumann-Reihe) zeigt die Figur „0“. Für solche Werte
   eigene Helfer mit drei oder vier Stellen.
3. **Seitenverhältnis = Verhältnis der `bbox`:** Weicht `aspectRatio` ab, verzerrt die Figur Steigungen (die
   Diagonale beim Zwei-Niveau-System sah flacher aus). Vor dem Anlegen Breite/Höhe der `bbox` nachrechnen.
4. **Erst den Bestand durchsuchen:** Inverse und Produkt waren schon da; neu wurde nur, was fehlte. Die Grundregeln auf
   „Rechenregeln und Kniffe“ stehen als Liste mit Links, nicht noch einmal ausgeschrieben.
5. **Netzausfall mitten im Link-Durchlauf:** Der Durchlauf war schon geschrieben und zurückgelesen; nach dem Ausfall
   nur Probelauf und Vergleich wiederholen, nichts neu schreiben.

## Was an den Seiten zur Teilchenphysik aufgefallen ist (2026-12-02)

1. **JessieCode, drei Fallen:** Regler müssen vor den Funktionen stehen, die sie lesen (sonst „undefined“ beim
   Zeichnen); `!=` gibt einen Parse error (nur `==` benutzen und den anderen Fall ins `return` danach legen); Listen
   wie `nm = ['a', 'b']; nm[i]` funktionieren und ersparen viele `if`.
2. **Ein- und Ausblenden per NaN:** Punkte, Strecken zwischen solchen Punkten, Kurven und Texte verschwinden, wenn
   eine Koordinate `sqrt(-1)` ist. So zeigt ein Regler eines von mehreren Diagrammen (Feynman, Multipletts).
3. **`\hline` kennt der Formelsatz nicht:** Tabellen als `array` ohne waagrechte Linien, mit Kopfzeile.
4. **Physik der Figur prüfen, nicht nur die Zahlen:** Beim Wu-Experiment war zuerst ein senkrechter Spiegel
   gezeichnet; an ihm kehrt sich aber der Spin um, nicht die Verteilung. Gezeichnet ist jetzt die Paritätsoperation.
5. **Gemessene Werte in Figuren nur als solche:** Beim R-Verhältnis sind die Plateaus als „gemessen, ungefähr“
   beschriftet, nicht als erfundene Messpunkte.
6. **Plan vor dem Schreiben:** Erst Themenlisten mehrerer Universitäten, dann Abgleich mit allen Seiten per
   Stichwortsuche; so fielen auch fehlende Werkzeuge der Quantenmechanik auf (Drehimpulsaddition, Goldene Regel).

## Was an den Seiten zur Astrophysik aufgefallen ist (2026-12-02)

1. **Achsen über viele Zehnerpotenzen umrechnen:** `aspectRatio` ist Breite durch Höhe der `boundingBox` in
   Zeichenkoordinaten. Bei Größen wie Fluss über Energie (20 Zehnerpotenzen gegen 10) oder Heliumanteil über
   Neutrinoarten (0,05 gegen 5) wäre das Verhältnis 0,4 oder 60. Darum in Zeichenkoordinaten umrechnen, z. B.
   `x = lg E − 10`, `y = lg J / 3`, und die Beschriftung der Achsen in den echten Werten schreiben.
2. **Hochzahlen in Figurtexten als Unicode:** `^` hebt in JSXGraph-Texten nur ein Zeichen. Feste Texte in Python
   mit `str.maketrans` (jede Ziffer und das Minus auf ihr hochgestelltes Zeichen ⁰ … ⁹, ⁻ abbilden), veränderliche
   über eine Liste `hoch = ['⁰', …, '⁹']` und `round(n / 10 - 0.5)` für die Zehnerstelle (`floor` nicht benutzen).
3. **Fallunterscheidung in JessieCode:** `if (…) { … } else { … }` geht, auch geschachtelt; kein `? :`. Ein
   Hilfsergebnis in einer Variablen sammeln und am Ende einmal `return`.
4. **Bogensekunden:** `''` in einem Python-Rohstring beendet den String; `^{\prime\prime}` schreiben.
5. **Aufgabe mit abgesetzter Gleichung:** Der Baustein setzt nach der Gleichung sofort „Ansatz“ und „Lösung“. Die
   ganze Fragestellung muss deshalb vor der Gleichung stehen; ein Absatz danach landet hinter den Lösungen.
6. **Netzaussetzer beim Link-Werkzeug:** Bricht `pi_seitenlinks.py --anwenden` in der Lesephase ab (Namensauflösung),
   ist noch nichts geschrieben; einfach neu starten. Erst nach „angemeldet“ wird geändert.

## Was an den Seiten zur statistischen Physik aufgefallen ist (2026-12-02)

1. **Formeln in einer Textklammer:** `\text{(…)}` setzt Formeln nur richtig, wenn sie in `$…$` stehen, etwa
   `\text{(alle $x$)}`. Ohne Dollarzeichen erscheint der LaTeX-Code roh, z. B. „(\beta= 90^\circ- \alpha_B)“ (so auf
   „Polarisation, Fresnel-Formeln und Brewster-Winkel“ und „Federn: Energie, Schaltungen und Federpendel“ gefunden und
   berichtigt). Für eine Begründung, die selbst eine Formel ist, im Mathemodus klammern:
   `{\small \left(k\,x_0 = m\,g\right)}`.
2. **Tabellen in Figuren:** Werte, die sich in JessieCode nicht ausrechnen lassen (das chemische Potential des
   Fermi-Gases, die Wärmekapazität des Bose-Gases, die Lösung der Molekularfeld-Gleichung), vorab in Python berechnen
   und als Liste in den Code schreiben; dazwischen linear interpolieren:
   `ii = round(t / 0.05 - 0.5); rr = t / 0.05 - ii; return mt[ii] * (1 - rr) + mt[ii + 1] * rr;`.
3. **Gleichungen lösen in einer Figur:** Statt einer Schleife das Newton-Verfahren in Python zwanzigmal als Zeile
   hinschreiben lassen (Landau-Funktion mit Feld). Vom richtigen Startwert aus landet es im tiefsten Minimum.
4. **Namen von Hilfsvariablen:** Eine Zuweisung an `x` in einer Funktion für einen Text gab „Invalid left-hand side
   of assignment“. Kurze eigene Namen wie `bx`, `ii`, `rr`, `mm` nehmen.
5. **Sehr schmale Spitzen:** `functiongraph` tastet die Kurve ab und verfehlt eine Spitze, die schmaler ist als der
   Abstand der Stützstellen (Ω bei einer Million Teilchen, Onsager-Kurve direkt vor T_c). Dann die Spitze oder den
   senkrechten Abfall zusätzlich als Strecke zeichnen.
6. **Untere Indizes in Figurtexten:** `_` macht in JSXGraph nur das nächste Zeichen tief. „k_B“ ist richtig, „Ω_max“
   nicht; dafür Unicode nehmen (Ωₘₐₓ).

## Was an den Seiten zur Mechanik (Stück 7) aufgefallen ist (2026-12-02)

1. **`atan2` gibt es in JessieCode nicht** (eingebaut sind `acos`, `asin`, `atan` und Verwandte). Für einen Winkel
   im ersten Quadranten `atan(y / x)`; `x = 0` gibt `Infinity` und damit richtig `π/2`.
2. **Parameterkurven:** `curve(function (q) {…}, function (q) {…}, a, b)` zeichnet Bahnen wie die eines Pucks auf
   einer drehenden Scheibe oder die Nutationsbögen eines Kreisels; die Funktionen dürfen Regler lesen.
3. **Viele gleichartige Pfeile** (Geschwindigkeitsprofil im Rohr) lässt man von Python als Zeilen erzeugen; jeder
   Pfeil braucht zwei unsichtbare Punkte mit Funktionen als Koordinaten.
4. **Beschriftung neben einer Kurve:** Endet eine Kurve dort, wo die Achsenbeschriftung steht, die Kurve kürzer
   zeichnen statt die Beschriftung zu verschieben (Nutationsbögen).

## Was an den Seiten zu Wellen und Optik (Stück 8) aufgefallen ist (2026-12-02)

1. **Negative Zahlen aus Python in JessieCode:** Steht im Code `-%.2f` und der Wert ist selbst negativ, entsteht
   `--0.50`. Deshalb `-(%.2f)` schreiben; das gibt `-(-0.50)`.
2. **„Die nächste Seite“ gibt es nicht:** Die Reihenfolge der Seiten ändert sich (Ränge werden eingefügt), und so ein
   Satz wird kein Link. Beim Schreiben immer den Titel nennen. Der Probelauf von `pi_seitenlinks.py` listet solche
   Stellen unter „Nennungen ohne Titel“; die Liste jedes Mal ganz lesen (seit Stück 6 standen dort vier eigene Sätze).

## Was an den Seiten zu den Grundlagen (Stück 9) aufgefallen ist (2026-12-02)

1. **Auch `h` geht nicht als Name einer Hilfsvariable** (wie `x`, „Invalid left-hand side of assignment“); `hq`
   genommen.
2. **Eine Figur, mehrere Darstellungen:** Ein Regler mit `snapWidth: 1` wählt die Darstellung; Lage und Text der
   Achsenstriche stehen als Listen je Darstellung (`xt[mdv()][i]`, `xl[mdv()][i]`). Einen Strich, den eine Darstellung
   nicht braucht, legt man auf −50, weit außerhalb des Bildes.
3. **Breite Figuren:** Ist das Verhältnis von Breite zu Höhe größer als etwa 2,5 (Messschieber über 40 mm,
   Zehnerpotenzen über 42 Stufen), stehen die Textzeilen übereinander. Die Einheiten in y dürfen größer sein als in
   x: Höhen und Abstände verdoppeln und den Rahmen anpassen.
4. **Vor jeder Gleichung im Bestand suchen,** ob es sie schon gibt (in den gespeicherten Inhalten nach dem Kern der
   Formel). Die Umrechnung Celsius in Kelvin stand schon auf „Temperatur, Wärme und ideales Gas“ und musste wieder
   heraus.

## Links auf andere Seiten (Regel des Nutzers vom 2026-11-30)

Jede Nennung einer anderen Seite im Text ist ein klickbarer Link. Dafür braucht es nichts Neues: `[Text](Adresse)` gibt es im Format, und eine Adresse, die mit `/` beginnt, bleibt in der App (`InlineTextView` zeichnet dann einen `Link` des Routers). Eine Seite der Wissensdatenbank hat die Adresse `/wissen/<rubrik>/<kapitel>/<seite>` (Keys klein, Unterstrich wird Bindestrich; das Unterkapitel steht nicht in der Adresse). Im Text steht also zum Beispiel `(Seite [„Satz von Gauß“](/wissen/mathe/analysis-zwei/satz-von-gauss) [[equation:…]])`: Der Titel führt zur Seite, das Zeichen „(↗)“ dahinter zur Gleichung. Die Adresse enthält die Keys; wird ein Key geändert, müssen die Links auf diese Seite nachgezogen werden.

## Getestet

2026-11-29, 09:45, auf dem Pi (Stand `fd80fac`, von außen im Firefox ohne Fenster): „Skalarprodukt“ und „Bewegung“ bei 1300, 1000 und 760 Pixeln Fensterbreite ohne Maßstab an einer Zeile; bei 500 Pixeln je sieben Zeilen mit Maßstab (0,47 bis 0,97), nichts steht über.

2026-11-29, 09:36, Gleichungen umgebaut statt verkleinert: Vorher wurden mit dem Inhalt vom Pi bei 1300 Pixeln Fensterbreite 1 Zeile, bei 1000 vier und bei 760 zwölf Zeilen verkleinert (auf „Skalarprodukt“, „Kreuzprodukt“, „Bewegung“, „Vierervektoren“). Nach dem Umbau (mehrzeilig, geteilt, zweimal Satz statt Notiz) steht bei 1300, 1000 und 760 Pixeln auf keiner der sieben Seiten ein Maßstab an einer Zeile. Auf dem Pi geändert und angesehen: „Skalarprodukt“ (Animationen an (6) und (7) abgespielt), „Kreuzprodukt“, „Bewegung“ (Animation an (7) abgespielt) von außen; „Vierervektoren“ mit dem lokal ausgelieferten Frontend und dem gespeicherten Inhalt vom Pi (die Leitung stockte). Nicht gemessen: schmaler als 760 Pixel, die rechte Spalte im Editor.

2026-11-29, 09:02, Schrift verkleinern (Typprüfung und Bau ohne Fehler; Firefox ohne Fenster, das neue Frontend lokal ausgeliefert, die Daten nur lesend vom Pi, „Skalarprodukt“ mit der Notiz wieder in Zeile (7)): bei 1600, 1300, 1000, 760 und 500 Pixeln Fensterbreite steht in keiner der 18 Zeilen etwas über die Zeile oder über die Nummer hinaus; nach dem Verbreitern auf 1300 wieder derselbe Maßstab wie zuvor; das Gleichheitszeichen der verkleinerten Zeile steht unter den anderen; die Animation aus der verkleinerten Zeile spielt (zwei Teile gestrichen, drei fliegen, in der Größe der Zeile). Nicht gesehen: im Editor (rechte Spalte, halbe Breite), Handy, Chrome.

2026-11-27, MathLive in einer Wegwerf-Kopie (Node und Firefox ohne Fenster): `\htmlData{id=r1}{r}` wird `data-id="r1"`; im Eingabefeld bleibt die id beim Laden und beim Weitertippen erhalten; eine Auswahl bekommt per `insert('\htmlData{id=…}{#@}')` ihre id; ohne Fehler gesetzt: `\nabla \times \vec{E} = -\frac{\partial \vec{B}}{\partial t}`, ein Ringintegral mit Grenzen, Schrödinger mit `\ket`, `\braket`, eine Pauli-Matrix, Indizes oben und unten, `\cancel`; ein unbekannter Befehl wird als Fehler gesetzt; `\href{javascript:…}` wirft (wird als „ließ sich nicht setzen“ gezeigt), HTML in `\text`, `\htmlData`, `\class`, `\cssId` wird maskiert.

2026-11-27, 15:00, Fassung 2 (Typprüfung und Bau ohne Fehler; Firefox ohne Fenster gegen ein nachgestelltes Backend; Seite „Koordinatentransformation“ mit 6 ContentBoxen, 2 Zwischenüberschriften, 18 Gleichungen, 4 Aufklappern, 10 Animationen):

- Seite: 6 ContentBoxen, Nummern (1) … (18) (bei geschlossenen Aufklappern sichtbar (1), (4), (5), (8) …), 56 gesetzte Formeln ohne Fehler, Relationszeichen untereinander, auch über einen offenen Aufklapper hinweg; Aufklapper öffnen → `?open=c1`, zwei Gleichungen und drei Abspiel-Knöpfe mehr, Notiz „| · r“.
- Abspielen: „mal r“ (zwei `r` kommen aus der Notiz, `cos φ` und der Bruch wandern), „kürzen“ (zwei `r` durchgestrichen, bleibt stehen), „Seiten tauschen“ (beide Seiten auf einem Bogen); der wandernde Bruch bleibt ein Bruch.
- Editor: 42 Karten, 18 Formelfelder, „18 Gleichungen“, „Animationen (10 von 17)“; in `x = r\cos\varphi` das `x` markiert, id `links` vergeben → `\htmlData{id=links}{x}=r\cos\varphi`, Marke unter dem Feld, Element in der Vorschau; „+ Element“ → Gleichung (19), mit echten Tasten `E=mc^2` getippt → Vorschau folgt.
- Popup „Animationen“: 19 Gleichungen, 10 markiert; Übergang (1) → (2) zeigt Notiz und je id das Verhalten; bei (15) „links: wird gestrichen“ gewählt und die Notiz `-x` mit echten Tasten getippt → Animation 11, in der Vorschau ein Abspiel-Knopf mehr.
- JSON-Ansicht 14 811 Zeichen mit `elements` und `animations`; Speichern schickt den Inhalt (PUT), danach „Gespeichert“. Keine Fehler in der Konsole.

2026-11-27, 15:15, auf dem Pi (Stand `04098bd`, Seite um 15:09 in Fassung 2 geschrieben), Firefox ohne Fenster von außen: ohne Anmeldung 6 ContentBoxen, Nummern (1) … (18), 56 Formeln ohne Fehler, Aufklapper geöffnet, „mal r“ und „kürzen“ abgespielt; angemeldet unter dem Konto des Nutzers, nur angesehen: Editor mit 42 Karten und 18 Formelfeldern (MathLive geladen), „Animationen (10 von 17)“, Popup mit 18 Gleichungen. Ändern und Speichern im Browser auf dem Pi nicht ausprobiert.

2026-11-27, 15:29, Editor in Zeilen (Firefox ohne Fenster, nachgestelltes Backend, Fenster 1700 breit): Der Editor steht in keiner ContentBox und ist 1640 Pixel breit; kein Element darin rollt für sich, die Seite rollt; Leiste „Elemente | JSON“, „18 Gleichungen“, „Animationen (10 von 17)“, „Änderungen verwerfen“, „Inhalt speichern“ und bleibt beim Rollen oben; 8 Zeilen, links ContentBox / Überschrift / ContentBox …, rechts jeweils dieselbe ContentBox bzw. Überschrift; id vergeben und neue ContentBox mit Gleichung (getippt `E=mc^2`, rechts (19)) wie zuvor. Ansicht „JSON“: 10 Code-Felder ohne eigenen Scrollbalken, das erste beginnt mit `"type": "CONTENT_BOX"`, das letzte sind die Animationen; halb getippter Code → „Noch kein gültiges JSON.“, rechts bleibt der alte Stand; gültiger Code → rechts folgt; unbekannte Art → Stelle über den Zeilen, Speichern gesperrt, das Feld behält den getippten Text. Speichern schickt den Inhalt (PUT). Keine Fehler in der Konsole.

2026-11-27, 15:35, auf dem Pi (Stand `cd569a8`, Seite um 15:33 mit `CONTENT_BOX` neu geschrieben), Firefox ohne Fenster von außen: Seite ohne Anmeldung wie zuvor (6 ContentBoxen, Abspielen); angemeldet unter dem Konto des Nutzers, nur angesehen: Editor nicht in einer ContentBox, 1640 von 1700 Pixeln breit, kein eigener Scrollbereich, 8 Zeilen (links Karte, rechts ContentBox), 18 Formelfelder, Ansicht „JSON“ mit 9 Code-Feldern, Popup mit 18 Gleichungen. Ändern und Speichern im Browser auf dem Pi nicht ausprobiert.

2026-11-27, 16:02, Figuren und drei Seiten (Typprüfung und Bau ohne Fehler; Firefox ohne Fenster, nachgestelltes Backend): „Koordinatentransformation“ (Figur statt Skizze, P ziehbar, r und φ als Text), „Figuren (Testseite)“ (Spektrallinien, Maxwell-Boltzmann mit Regler, E-Feld als Vektorfeld, Pendel mit laufendem Zeit-Regler, Doppelspalt mit zwei Reglern), „Vierervektoren“ (5 ContentBoxen, 27 Gleichungen, 2 Figuren, 7 Animationen): alle 8 Figuren gezeichnet, kein Formelfehler, keine Fehler in der Konsole; Animation „die beiden mc²/γ streichen“ abgespielt. Im Editor der Seite „Vierervektoren“: 27 Formelfelder, 2 Karten „Figur“ mit Text links und Figur rechts, kein eigener Scrollbereich; im Text der Figur einen Punkt verschoben → Figur und ihre Zahlen folgen; kaputter Text → Meldung mit Zeile unter der Figur; Ausschnitt per Zahlenfeld geändert; in der Formel mit dem Integral getippt; gespeichert (PUT).

2026-11-27, 16:17, Verweise und Anker (Typprüfung und Bau ohne Fehler; Firefox ohne Fenster, nachgestelltes Backend, das auch über `equationGuid` auflöst): Seite „Vierervektoren“: Verweise im Text als „(7)“, „(15)“ und „(↗)“; Klick auf „(15)“ → Anker in der Adresse, Zeile hervorgehoben und im Bild; Adresse mit Anker auf (23) bei geschlossenem Aufklapper → `?open=<guid>` kommt dazu, 23 statt 18 Gleichungen sichtbar, (23) im Bild; darin Klick auf „(21)“, „Zurück“ im Browser → wieder (23); Klick auf die Nummer (3) → Anker; Klick auf „(↗)“ → Seite „Koordinatentransformation“, Gleichung (9) hervorgehoben; `/wissen/gleichung/<guid>` einer Gleichung im geschlossenen Aufklapper → Seite, Aufklapper offen, (2) hervorgehoben; unbekannte GUID → „Zu dieser Gleichung gibt es keine veröffentlichte Seite.“; Animation an (25) weiter in Ordnung. Editor: Knopf „Verweis auf eine Gleichung“ an 21 Textfeldern, Popup mit 27 Gleichungen, Wahl setzt `[[equation:<guid>]]` ein, rechts steht „(3)“; Popup „Animationen“ mit derselben Liste (27, davon 7 markiert). Backend: kompiliert; das Füllen von `equationGuids` und das Auflösen im echten Solr sind erst auf dem Pi geprüft (siehe `KNOWLEDGE.md`).

2026-11-27, 16:28, auf dem Pi (Stand `4eab8e0`), ohne Anmeldung, über HTTP und im Firefox ohne Fenster von außen: drei Seiten in Fassung 2 mit GUIDs; Verweise „(7)“, „(↗)“, „(15)“ auf „Vierervektoren“; Adresse mit Anker auf (23) öffnet den Aufklapper; „(↗)“ landet auf der anderen Seite bei (9); `/wissen/gleichung/<guid>` landet bei (2); alle 7 Figuren der beiden neuen Seiten gezeichnet (kalt nach etwa 4 s). Der Editor mit Figur und Verweis-Knopf ist auf dem Pi nicht angesehen.

NICHT geprüft: Figuren mit der Maus bedienen (Punkt ziehen, Regler schieben), die Bildschirmtastatur und das Menü des Formelfelds mit der Maus (auch im Popup), ein Handy, Chrome.
