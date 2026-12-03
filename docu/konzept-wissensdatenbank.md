# Konzept: Wissensdatenbank

Stand 2026-11-27: Das Modul steht im Frontend mit seiner Kachel auf Startseite und Login-Seite. Die Gliederung
(Rubrik, Kapitel, Unterkapitel) steht in Postgres, die Seiten stehen im Solr-Kern `KNOWLEDGE`, je Seite ein Dokument
([`solr-cores/KNOWLEDGE.md`](solr-cores/KNOWLEDGE.md), dort auch das Format des Inhalts). Auf dem Pi seit dem 2026-11-27 (Commit `a8f5df2`), mit der ersten Seite: Mathe → Grundlagen →
Koordinatentransformation (`/wissen/mathe/grundlagen/koordinatentransformation`), angelegt von Claude unter dem Konto des
Nutzers. Die alte Adresse `/wissen/grundlagen/koordinatentransformation` gibt es nicht mehr.

## 1. Was es werden soll (Nutzer, 2026-11-24 und 2026-11-26)

- Ein **interaktives Lernskript** zu Mathematik, Physik und Chemie, als eigenes großes Paket in gebiter9k, erreichbar
  **ohne Login**.
- **Umfang als Ziel:** Von der Komplexität her soll sich damit ein Bachelor in Physik und Chemie abbilden lassen.
- **Oberfläche:** eigene Reiter, später eine kleine Suche.
- **Kern-Wunsch:** Rechnungen so nachvollziehbar, dass man jede Äquivalenzumformung einzeln sieht und erkennt, wohin
  welche Variable „geschoben“ wird, farblich und animiert. Beispiel: Aus `cos φ = x / r` wird durch „· r“ die Zeile
  `r · cos φ = x`; das `r` trägt in beiden Zeilen dieselbe Farbe und wandert sichtbar vom Nenner nach links.
- **Qualität:** „bilderbuchmäßig“, eigene Klassen in eigenen Dateien, sauber gegliederte Architektur, SOLID, so weit es
  Sinn ergibt; „kein hingerotzter Pfusch“.
- **Später genannt:** das Stern-Gerlach-Experiment „simulieren“ bzw. darstellen, Statistik.

Nicht verwechseln: Jupyter-Notebooks kommen nicht in die App (Entscheidung vom 2026-11-21).

## 2. Entscheidungen

| Entscheidung | Von wem, wann | Dazu |
|---|---|---|
| Paket in gebiter9k, kein eigenes Projekt | Nutzer, 2026-11-24 | Am selben Tag als Python-Projekt in `~/Dokumente/coding/pythonpower` begonnen und verworfen. |
| Ohne Login | Nutzer, 2026-11-24 | Besucher ohne Konto sollen es benutzen können. |
| Erstes Kapitel „Grundlagen“ | Nutzer, 2026-11-24 | Koordinatensysteme und die Bewegung eines Körpers. |
| Inhalte kommen in einen **eigenen Solr-Kern** | Nutzer, 2026-11-26 | „ein solr wissens kern dokument pro seite“; wie fein eine Seite geschnitten ist (je Unterpunkt, gröber, feiner), ist bewusst offen. Dazu Referenzen (bei uns der Name für die Hooks der Vorlage), Status und Schlagwörter. Löst „Inhalte stehen im Code“ und „kein Backend“ vom 2026-11-24 ab. |
| **Kein Rich-Text** als Format des Inhalts | Nutzer, 2026-11-26 | „maximale freiheit“ für Formeln, „maybe auch mini svg“, damit sich Äquivalenzumformungen eindeutig animieren lassen („wo welcher wert hingeht“). Wie genau abgelegt wird, ist offen. |
| Das Format **nicht aus dem Inhalt einer Seite ableiten** | Nutzer, 2026-11-27 | „du sollst nicht ein modell anhand des inhalts entwerfen“; „wir wollen da später formaln und herleitungen aus der elektrodynamik und quantenmechanik abbilden, da funktioniert das mit deiner […] eingabe so nicht mehr“. Trifft Fassung 1: Der Term-Baum (`blockcontent/math/`) und die getippte Schreibweise (`blockcontent/formulatext/`) kennen nur, was die Koordinatentransformation braucht. Dazu am selben Tag: „normales latex hilf uns nichts, denn wir sollten jedem element eine id mitgeben KÖNNEN, genau dann wenn es in eine animation muss […] ich will das rad auch nciht neu erfinden müssen. ich stelle mir vielleicht einen formeleditor innerhalb vom richtexteditor vor. dann haben wir auch eine übersicht wie viele gleichungen wir auf einer seite haben, latex style“. Gebaut am 2026-11-27 mit dem Formel-Editor MathLive (0.111.4, MIT): abgelegt wird LaTeX, ein Teil bekommt per Markieren seine id (`\htmlData{id=…}{…}`), jede Gleichung hat ihre laufende Nummer; siehe [`blockcontent.md`](blockcontent.md). |
| **Die ganze Seite in EINEM Dokument; Editor nur Elemente und ids; Animationen als eigenes Modul** | Nutzer, 2026-11-27 | „wir definieren immer die ganze seite in einem solr wissens dokument! sprich contentboxen und zwischen abschnitte oder sonstiges muss auch im richtext abbildbar sein“; „wir haben formeln und eine hand voll html elemente die animationen benötigen wir ja in einem separaten modul. sprich wir müssen ja nur die gleichungsnummer angeben und dann welches element mit welcher id sich wie in der nächsten gleichungsnummer verhält, das hat aber nichts im editor zu suchen, dort definiere ich nur die ids der elemente und animationen stelle ich mir in einem popup vor“. Gebaut am 2026-11-27 (Antwort des Nutzers: „ja bau es endlich […] deinen dreck sehe ich erst wenn der editor funktioniert, also ob dein neuer vorschlag brauchbar ist“): Fassung 2, `elements` und getrennt `animations` im selben Dokument, Formeln über MathLive, Ordner `formula/`, `elements/`, `editor/`, `animation/`; siehe [`blockcontent.md`](blockcontent.md). Dazu: „alles was mit animation zu tun hat bitte in eine eigene animation.css, das will ich weder in base noch in default css haben“. Nach dem Testen (2026-11-27): „darstellung viel besser ich will aber im editor kein inbox gescrolle! wir zeigen beim bearbeiten immer contenbox NENNE DEN […] KASTEN AUCH CONTENTBOX!!! und eine kontentbox rechts hat links davon den code/ bzw den inhalt der sie definiert. wir machen nur einen scrollbalken auf der hauptansicht. den editor will ich selbst nicht in einer contenbox angezeigt haben, denn da wollen wir den maximalen platz“; so umgebaut am selben Tag. |
| **Gleichungen haben eine GUID, sind im Text verweisbar, verlinkbar und serverweit auffindbar** | Nutzer, 2026-11-27 | „gleichungen referenzieren BENÖTIGEN WIR! ich möchte die auch verlinken. sprich eine gleichung bewkommt eine guid intern und im frontened zählen wir einfach laufend je seite durch“; „stelle dann auch sicher dass eine seite also das solr doc ein eigenes multivalued feld hat mit den gleichungs-guids dann können wir eine gleichung serverweit referenzieren […] das bietet sich dann auch für code snippet sehr gut an“. Gebaut am selben Tag: `guid` an Gleichung und Aufklapper, Verweis `[[equation:<guid>]]`, Anker `#eq-<guid>`, Feld `equationGuids` im Kern, `/wissen/gleichung/<guid>`; siehe [`blockcontent.md`](blockcontent.md) und [`solr-cores/KNOWLEDGE.md`](solr-cores/KNOWLEDGE.md). Code-Schnipsel sollen später denselben Weg gehen. |
| **Ansehen auch ohne Anmeldung, Schreiben nur über Admin-Endpunkte** | Nutzer, 2026-11-27 | „wissensdatenbank soll auch für anonym verfügbar sein zum ANSEHEN schreiben erst mal nur über admin endpunkte. schreiben machen wir aber erst wenn wir alle feinheiten am dummy test modul dafür geklärt haben!“ Also: Lesen über `/api/share/…`, Schreiben über `/api/admin/…` (nur ADMIN), und das Schreiben wird erst gebaut, wenn am Demo-Modul alles geklärt ist. |
| Erst ein **Demo ohne Solr-Kern** | Nutzer, 2026-11-26 | „ein wissensdatenbank modul […] noch ohne solr kern einfach mit einem demokapitel und zwar grundlagen/ koordinaten transformation“. Gebaut, siehe Abschnitt 3. |

## 3. Was gebaut ist

Adresse, ohne Anmeldung (seit 2026-11-27 aus der Gliederung): `/wissen` → `/wissen/mathe` (Übersicht der Rubrik: je
Kapitel eine ContentBox mit seinen Seiten) → `/wissen/mathe/grundlagen` (ein Kapitel) →
`/wissen/mathe/grundlagen/koordinatentransformation` (die Seite). Je Rubrik ein Reiter. Bis zum 2026-11-27 stand die
Demoseite fest im Code unter `/wissen/grundlagen/koordinatentransformation`; diese Fassung ist gelöscht, ihr Inhalt ist
jetzt ein Dokument im Kern.

**Einstieg (2026-11-27):** die Kachel „Wissensdatenbank“. Angemeldet steht sie auf der Startseite (jeder Angemeldete,
kein Recht nötig), für Besucher ohne Konto dieselbe Kachel auf der Login-Seite unter „Ohne Anmeldung ansehen“
(`home/VisitorTiles`). Beide kommen aus einer Liste: `home/homeTiles.ts`, dort trägt die Kachel
`visibleWithoutLogin: true`.

**Die Seite „Koordinatentransformation“ (seit 2026-11-27 in Fassung 2 des Inhalts):** eine ContentBox Einleitung mit Figur,
Zwischenüberschrift „Von polar nach kartesisch“, zwei ContentBoxen (x und y aus r und φ), Zwischenüberschrift „Von kartesisch
nach polar“, zwei ContentBoxen (r und φ aus x und y), eine ContentBox Zusammenfassung mit dem Hinweis zu `atan2`. 18 nummerierte
Gleichungen, 4 Aufklapper „Rechenweg“, 10 Animationen. Alles steht in EINEM Dokument.

**Eine Rechnung** ist kein eigener Baustein mehr, sondern Gleichungen untereinander: der Ausgang, ein Aufklapper
„Rechenweg“ mit den Zeilen dazwischen, das Ergebnis. Was der Nutzer dazu festgelegt hat, gilt weiter:

- Immer zu sehen sind Ausgang und Ergebnis, der Rechenweg ist einblendbar; der Zustand steht in der Adresse (`?open=c1`).
- Am Ende einer Zeile steht die Notiz der Umformung („| · r“) mit einem Abspiel-Knopf: Er zeigt, wie aus dieser Gleichung
  die nächste wird, beliebig oft.
- Die Bewegung zeigt die Rechenregel: Was auf beiden Seiten dazukommt, wandert aus der Notiz; Kürzen ist ein EIGENER
  Schritt („erst wurzelziehen über beide seiten, und erst danach kürzen“), der Strich bleibt danach stehen; ein Teil, der
  die Seite der Gleichung wechselt, wandert auf einem Bogen.
- Nicht ausformulieren („ich will kein kürzen und seite tauschen lesen“, „wortbeschreibungen lassen wir optional aber
  nicht für solche PILLEPALLE OPERATIONEN“): Worte nur für schwierige Schritte, als Absatz zwischen den Gleichungen oder
  in der Notiz; Kürzen und Seiten tauschen haben keine Notiz, nur den Abspiel-Knopf.

**Figuren (seit 2026-11-27):** Skizzen und Plots zeichnet die Bibliothek JSXGraph aus einem Text (Element „Figur“,
[`blockcontent.md`](blockcontent.md)); die frühere Skizze aus festen Elementarten ist gelöscht. Von den Vorgaben des
Nutzers für Skizzen (Abschnitt 3a) gelten weiter: Nullpunkt und 1 an den Achsen (so angelegt), Koordinaten beim Zeigen
auf einen Punkt (macht die Bibliothek). Die Schenkel eines Winkels beim Zeigen hervorheben kann die Figur nicht.

**Weitere Seiten (2026-11-27, von Claude geschrieben):** „Figuren (Testseite)“ (Mathe → Grundlagen: Spektrallinien,
Maxwell-Boltzmann, E-Feld, Pendel, Doppelspalt) und „Vierervektoren: Index oben, Index unten und die Metrik“ (Physik →
Spezielle Relativitätstheorie: ko- und kontravariant an einer Figur mit schiefer Basis, Metrik, Minkowski, Viererimpuls,
kinetische Energie mit partieller Integration und Substitution). Die zweite ist der Prüfstein für die Sorge des Nutzers
(„ich befürchte dass dein modell noch nciht ausreichend ist um komplizierte mathematische herleitungen darzustellen“);
was dabei gefehlt hat, steht in `blockcontent.md`.

**Aufbau im Frontend:**

| Ordner | Inhalt |
|---|---|
| `knowledge/` | Das Modul: `Knowledge.tsx` (Subheader, je Rubrik ein Reiter; lädt Gliederung, Feldnamen und die Liste der Seiten), `KnowledgeBase.ts`, `KnowledgeStartPage`, `KnowledgeRubricPage`, `KnowledgeChapterPage`, `KnowledgeChapterBox`, `KnowledgePageView` (holt die Seite zur Adresse und zeichnet ihren Inhalt), `knowledgePaths.ts`, `knowledgeTexts.ts`. |
| `knowledge/page/` | Die Seiten vom Backend: `KnowledgePageDocument.ts` (die Feld-Map eines Dokuments, die Feldnamen), `useKnowledgePage.ts`. |
| `knowledge/section/` | Die Gliederung: Typ, Hook, `knowledgeSectionTree.ts`. |
| `blockcontent/` (global) | Der Inhalt einer Seite: Elemente, Formeln (MathLive), Figuren (JSXGraph), Animationen, Editor. Alles dazu, auch das Format, in [`blockcontent.md`](blockcontent.md). |

Global dazugekommen: `components/PlayButton` (der Abspiel-Knopf).

**Grundlagen (2026-11-29, von Claude geschrieben, vom Nutzer als Auswahl bestätigt: „ja das finde ich gut“):** drei
Kapitel „Grundlagen“ (Mathe, Physik, später vielleicht Chemie; Nutzer: „ich will ein mathe - grundlagen, physik
grundlagen, evtl noch chemie“). Auf dem Pi angelegt: in Mathe → Grundlagen die Unterkapitel „Vektoren“ (`VEKTOREN`) und
„Koordinaten“ (`KOORDINATEN`, darin jetzt „Koordinatentransformation“), in Physik das Kapitel „Grundlagen“
(`GRUNDLAGEN`). Seiten: „Vektoren und Komponenten“ (`VEKTOREN_UND_KOMPONENTEN`), „Skalarprodukt“ (`SKALARPRODUKT`),
„Kreuzprodukt“ (`KREUZPRODUKT`), in Physik „Bewegung: Ort, Geschwindigkeit, Beschleunigung“ (`BEWEGUNG`). Vorlagen von
Universitäten nur als Anregung für die Auswahl der Themen, nichts übernommen (Nutzer: „bitte nie einfach dinge
kopieren“). Die weitere Liste der Themen steht im Arbeitsprotokoll vom 2026-11-29 08:13; je Runde zwei bis drei Seiten,
dazwischen sieht der Nutzer sie an. Was dabei am Format auffiel, steht in [`blockcontent.md`](blockcontent.md).

**Analysis 1 (Nutzer, 2026-11-29):** „ich denke wir können mit mathe analisis 1 beginnen. und je unterüberüberschrift
eine seite“; dazu: „generell will ich auch übungsaufgaben zu den themen die ich wichtig finde, bei denen sämtliche
mögliche fragestellungen, ansätze und gängige vereinfachung bei uni prüfungen dran kommen könnten“. Die Themenliste
(10 Unterkapitel, mit ★ für Übungen) steht im Arbeitsprotokoll vom 2026-11-29 09:47 und gilt (Nutzer: „ja das passt
soweit“), mit seinen Ergänzungen: injektiv, surjektiv, bijektiv „ÜBERSICHTLICH mit skizzen“ (eigene Seite);
„taylorreihe ist wichtig und taylor polynomentwicklung“ (zwei Seiten, mit Übungen); eine Seite zum Newton-Fraktal
„in kombination mit informatik“ („wann was konvergiert und wann nicht. startwerte bei gewollter konvergenz weit weg
von fraktalgrenzen“).

- **Angelegt am 2026-11-29:** Kapitel `ANALYSIS_EINS` „Analysis 1“ (der Key `ANALYSIS_1` ist nach der Key-Regel
  ungültig, er muss mit einem Großbuchstaben enden; Adresse `/wissen/mathe/analysis-eins`) mit den Unterkapiteln
  `GRUNDBEGRIFFE`, `REELLE_ZAHLEN`, `KOMPLEXE_ZAHLEN`, `FOLGEN`, `REIHEN`, `STETIGKEIT`, `ELEMENTARE_FUNKTIONEN`,
  `DIFFERENTIALRECHNUNG`, `INTEGRALRECHNUNG`, `FUNKTIONENFOLGEN`.
- **Seiten bisher** (alle in `GRUNDBEGRIFFE`): „Injektiv, surjektiv, bijektiv“, „Vollständige Induktion“, „Übungen:
  Vollständige Induktion“.
- **Übungsseiten, so gebaut** (Muster: „Übungen: Vollständige Induktion“; ob das Format gilt, entscheidet der Nutzer
  nach dem Ansehen): eigene Seite je Thema, oben das Vorgehen als nummerierte Liste, je Aufgabentyp eine ContentBox,
  je Aufgabe die Stellung, ein Aufklapper „Ansatz“ (Idee und die Vereinfachung, die Zeit spart) und ein Aufklapper
  „Lösung“ (Kette in EINER Gleichung, Begründung rechts daneben), am Ende „Was sonst noch vorkommt“. Kein neues
  Element nötig. Aufgaben schreibe ich selbst im Stil von Klausuren.
- **Taylor (Nutzer, 2026-11-29: „taylorreihe ist wichtig und taylor polynomentwicklung“):** geschrieben am selben Tag
  auf seine Ansage „ja leg los“, in Analysis 1 → `DIFFERENTIALRECHNUNG`: „Taylor-Polynom“ (Idee, Formel, Restglied
  nach Lagrange mit Fehlerschranke, Näherungen für kleine x), „Taylorreihe“ (sechs Reihen, Konvergenzradius mit Rand,
  Gegenbeispiel e^(−1/x²), Rechnen mit Reihen, Euler-Formel) und „Übungen: Taylor“ (elf Aufgaben, Format wie
  „Übungen: Vollständige Induktion“). Die Seiten davor in der Gliederung (Ableitung, Ableitungsregeln, Mittelwertsatz)
  fehlen noch; die Taylor-Seiten nennen sie nur beim Namen.
- **Lineare Algebra 1 (Nutzer, 2026-11-29):** auf seine Frage „ok nun linalg 1 oder analysis 2?“ von mir empfohlen, von
  ihm bestätigt. Kapitel `LINEARE_ALGEBRA_EINS` mit acht Unterkapiteln (`ALGEBRAISCHE_GRUNDBEGRIFFE`,
  `LINEARE_GLEICHUNGSSYSTEME`, `MATRIZEN`, `VEKTORRAEUME`, `LINEARE_ABBILDUNGEN`, `DETERMINANTEN`, `EIGENWERTE`,
  `SKALARPRODUKT_UND_ORTHOGONALITAET`); die Seitenliste steht im Arbeitsprotokoll vom 2026-11-29 10:49 und 10:54.
  Besonders gründlich will er (wörtlich im Protokoll): Eigenwertgleichung, Eigenwerte, Eigenvektoren, Unterräume,
  Jordan-Normalform („warum die so wertvoll ist“); Basis und Basistransformation „ganz ausführlich“; „das
  determinanten entwickeln“. Geschrieben: „Eigenwerte und Eigenvektoren“, „Charakteristisches Polynom“, „Eigenräume
  und Vielfachheiten“, „Diagonalisierbarkeit“; am 2026-11-29 nachmittags auf seine Ansage („mach punkte 1-3 gründlich
  sauber und mit schönen erklärungen skizzen und rechenbeispielen“) dazu: „Basis“, „Koordinaten und Basiswechsel“
  (beide `VEKTORRAEUME`), „Basiswechsel bei linearen Abbildungen“ (`LINEARE_ABBILDUNGEN`), „Determinanten entwickeln“
  (`DETERMINANTEN`), „Invariante Unterräume und Haupträume“, „Jordan-Normalform“, „Wofür die Jordan-Normalform gut
  ist“ (alle `EIGENWERTE`). Damit sind seine drei Schwerpunkte geschrieben; offen sind die Übungsseiten dazu und die
  übrigen Seiten der Gliederung. Am selben Tag auf „weiter“ dazu vier Übungsseiten, je Unterkapitel eine und dort an
  letzter Stelle: „Übungen: Basis und Koordinaten“ (12 Aufgaben), „Übungen: Basiswechsel bei Abbildungen“ (9),
  „Übungen: Determinanten“ (10), „Übungen: Jordan-Normalform“ (11). Offen: eine Übungsseite zu Eigenwerten,
  Eigenvektoren und Diagonalisieren.
- **Analysis 2 angefangen (2026-11-29, auf „weiter“):** Kapitel `ANALYSIS_ZWEI` mit bisher EINEM Unterkapitel
  `MEHRDIMENSIONALE_DIFFERENTIALRECHNUNG` und zwei Seiten: „Partielle Ableitungen“ (Fläche mit Schnittkurven als
  räumliche Figur, Gradient mit Höhenlinien, Satz von Schwarz, Warnung) und „Jacobi-Matrix“ (sein Wunsch „war glaube
  ich auch ganz wichtig“: Definition, beste lineare Näherung, Polarkoordinaten mit der Determinante r, Kettenregel,
  Umkehrung). Dazu am selben Tag auf „mach weiter“ die Übungsseite „Übungen: Partielle Ableitungen und Jacobi-Matrix“
  (16 Aufgaben in sieben Typen, an dritter Stelle). Die übrige Gliederung von Analysis 2 ist nicht angelegt.
  **Analysis 2 ist damit NICHT fertig** (Nutzer am 2026-11-29: „warst du eigentlich ernsthaft schon fertig mit
  analysis 2“): Es gibt nur dieses eine Unterkapitel, während Analysis 1 zehn hat. Vorschlag für die übrige
  Gliederung dem Nutzer am 2026-11-29 vorgelegt (Topologie des ℝⁿ und Stetigkeit; Differentialrechnung weiter mit
  totaler Ableitung, Taylor, Extrema, Lagrange, impliziten Funktionen; Kurven und Kurvenintegrale; Mehrfachintegrale;
  Vektoranalysis; gewöhnliche Differentialgleichungen). Antwort am selben Tag: „mach erstmal so“. Angelegt 19:51
  mit den Unterkapiteln in dieser Reihenfolge: 1 Topologie und Stetigkeit, 2 Mehrdimensionale
  Differentialrechnung, 3 Kurven und Kurvenintegrale, 4 Mehrfachintegrale, 5 Vektoranalysis, 6 Gewöhnliche
  Differentialgleichungen. Gefüllt wird von vorn; „erstmal“ heißt: Die Gliederung darf sich noch ändern.
  Erste Seite im Unterkapitel 1 am selben Tag: „Norm und Metrik“ (Regeln einer Norm, Summen-, euklidische und
  Maximumsnorm mit Einheitskreisen, Gleichwertigkeit, Regeln einer Metrik, diskrete Metrik und Abstand von
  Funktionen, ε-Kugel). Dazu auf „weiter“ am selben Tag „Offene und abgeschlossene Mengen“ (innere Punkte und
  Randpunkte über die ε-Kugel, Beweis „die offene Kugel ist offen“, Komplement, Folgenkriterium, fünf
  Rechenbeispiele) und „Folgen und Kompaktheit“ (Konvergenz je Komponente, Cauchy-Folgen, Bolzano und Weierstraß,
  Heine und Borel mit Begründung), „Stetigkeit in mehreren Veränderlichen“ (ε und δ, Folgen, zwei Gegenbeispiele,
  Abschätzen, Urbilder offener Mengen, Satz vom Maximum und Minimum mit Beweis) und „Übungen: Topologie und
  Stetigkeit“ (20 Aufgaben). **Unterkapitel 1 ist damit vollständig** (2026-11-29, 20:18). Als Nächstes
  Unterkapitel 2 weiter. Dort stehen seit 2026-11-29, 20:29 in dieser Reihenfolge: „Partielle Ableitungen“, „Totale
  Ableitung und Tangentialebene“ (neu: Definition mit dem Rest, Kette der Begriffe, Tangentialebene, totales
  Differential, Gegenbeispiel √|xy|), „Jacobi-Matrix“, „Taylor in mehreren Veränderlichen“ (neu: quadratische
  Näherung über Taylor entlang einer Geraden, Hesse-Matrix, zwei Rechenbeispiele, Fehler dritter Ordnung), Übungen.
  Dazu am selben Tag, 20:39: „Hesse-Matrix und Extrema“ (kritische Punkte, Definitheit, Kriterium mit der
  Determinante samt Herleitung, Eigenwerte, drei Rechenbeispiele, Rand) und „Extrema mit Nebenbedingungen“
  (Höhenlinie berührt die Kurve, Bedingungen von Lagrange, vier Rechenbeispiele, Bedeutung von λ) auf den Plätzen 5
  und 6; 20:47 „Implizite Funktionen und Umkehrsatz“ (Kreis, Satz mit Herleitung der Formel, drei Rechenbeispiele
  samt kartesischem Blatt, Flächen, Umkehrsatz) auf Platz 7; 20:50 „Übungen: Näherung, Extrema und implizite
  Funktionen“ (15 Aufgaben) auf Platz 9. **Unterkapitel 2 ist damit vollständig** (sieben Theorie-Seiten, zwei
  Übungsseiten). Unterkapitel 3 „Kurven und Kurvenintegrale“ seit 20:58 mit zwei Seiten: „Kurven und Bogenlänge“
  (Parametrisierung, Tangentenvektor und Tempo, Bogenlänge über Streckenzüge und als Integral, vier Rechenbeispiele)
  und „Kurvenintegrale“ (Integral einer Funktion und eines Vektorfelds längs einer Kurve, Arbeit, Beispiele mit und
  ohne Abhängigkeit vom Weg), dazu seit 21:10 „Gradientenfelder und Potential“ (Hauptsatz für Kurvenintegrale mit
  Beweis, Integrabilitätsbedingung und das Gegenbeispiel mit Loch, Potential ausrechnen, konservative Kräfte) und
  „Übungen: Kurven und Kurvenintegrale“ (14 Aufgaben). **Unterkapitel 3 ist damit vollständig.** Unterkapitel 4
  „Mehrfachintegrale“ seit 21:21 mit zwei Seiten: „Doppelintegrale und der Satz von Fubini“ (Säulensummen,
  nacheinander integrieren, Bereiche zwischen zwei Graphen, Reihenfolge vertauschen, Schwerpunkt) und
  „Transformationsformel und Polarkoordinaten“ (Funktionaldeterminante als Faktor, r dr dφ, Rechenbeispiele bis zum
  Gauß-Integral, Ellipse), dazu seit 21:34 „Dreifachintegrale“ (Fubini im Raum, Zylinder- und Kugelkoordinaten,
  acht Rechenbeispiele zu Volumen, Masse, Schwerpunkt, Trägheitsmoment, Normierung des Grundzustands von
  Wasserstoff) und „Übungen: Mehrfachintegrale“ (14 Aufgaben). **Unterkapitel 4 ist damit vollständig**; Analysis 2
  hat 22 Seiten in vier vollständigen Unterkapiteln. Als Nächstes Unterkapitel 5 „Vektoranalysis“
  (Oberflächenintegrale, Divergenz und Rotation, Sätze von Gauß und Stokes), danach 6 „Gewöhnliche
  Differentialgleichungen“. Unterkapitel 5 seit 21:47 mit zwei Seiten: „Oberflächenintegrale und Fluss“
  (parametrisierte Flächen, Normalenvektor als Kreuzprodukt, Flächeninhalt, Fluss mit vier Rechenbeispielen bis
  zur Punktquelle) und „Divergenz und Rotation“ (Quellstärke und Wirbelstärke, vier Felder zum Ausprobieren, die
  Regeln rot grad = 0, div rot = 0, div grad = Δ, Maxwell-Gleichungen für ruhende Ladungen und stationäre Ströme).
  Seit 22:12 ist Unterkapitel 5 mit fünf Seiten vollständig: dazu „Satz von Gauß“ (Quader nachgerechnet, Zellen
  zum Auseinanderziehen, Volumen aus der Oberfläche, Punktquelle als Grenzfall, Gaußsches Gesetz mit geladener
  Kugel), „Satz von Stokes“ (Green in der Ebene, Flächeninhalt aus dem Rand, Kappe über festem Rand, wann
  Rotation null für ein Potential reicht, Durchflutungs- und Induktionsgesetz, die drei Integralsätze
  nebeneinander) und „Übungen: Vektoranalysis“ (19 Aufgaben).
  Seit 22:41 ist auch Unterkapitel 6 „Gewöhnliche Differentialgleichungen“ mit sechs Seiten vollständig:
  „Differentialgleichung und Richtungsfeld“ (Begriffe, Richtungsfeld zum Verschieben, Euler-Verfahren, Existenz
  und Eindeutigkeit), „Trennung der Variablen“ (Wachstum, Zerfall, Lösung mit endlicher Reichweite, logistisches
  Wachstum), „Lineare Differentialgleichungen erster Ordnung“ (Variation der Konstanten, Fall mit Reibung),
  „Lineare Differentialgleichungen zweiter Ordnung“ (charakteristische Gleichung, gedämpfte Schwingung,
  Resonanzkurve), „Systeme linearer Differentialgleichungen“ (Eigenvektoren, Entkoppeln, Bahnen in der Ebene,
  Stabilität; schließt an die Seiten zu Diagonalisierbarkeit und Jordan-Normalform an) und „Übungen:
  Differentialgleichungen“ (20 Aufgaben). **Analysis 2 ist damit vollständig: sechs Unterkapitel, 33 Seiten.**
- **Vorgemerkt (Nutzer, 2026-11-29), nicht geschrieben:** Kugelflächenfunktionen und Orbitale („für einen dgl ansatz
  nehmen wir doch die kugelflächenfunktion und lösen damit die schrödinger gleichung und bekommen so die coolen
  orbitale“): Physik → Kapitel „Quantenmechanik“ mit „Schrödinger-Gleichung als Eigenwertgleichung“, „Trennung in
  Kugelkoordinaten“, „Kugelflächenfunktionen“, „Wasserstoffatom: Radialteil und Orbitale“; Orbitale als räumliche
  Figur. Der erste Schritt dahin ist geschrieben (2026-11-29, auf „weiter“): „Zylinder- und Kugelkoordinaten“ in
  Mathe → Grundlagen → Koordinaten (Umrechnen, Volumenelemente, Einheitsvektoren mit den Längen 1, r, r sin θ;
  Schreibweise der Physik: θ von der z-Achse, φ in der x-y-Ebene, Abstand von der Achse ρ). Diese Schreibweise gilt
  für alle folgenden Seiten. Der zweite Schritt (2026-11-29, auf „ja mach“): Kapitel `QUANTENMECHANIK` in Physik
  (ohne Unterkapitel, wie die anderen Kapitel der Rubrik) mit „Schrödinger-Gleichung als Eigenwertgleichung“
  (Wellenfunktion, Operatoren, Hamilton-Operator, stationäre Gleichung, unendlich hoher Potentialtopf, Verbindung
  zu Eigenwerten). Der dritte Schritt (2026-11-29, auf „mach“): „Schrödinger-Gleichung in Kugelkoordinaten“
  (Laplace-Operator aus den Längen 1, r, r sin θ; Produktansatz R(r)·Y(θ, φ); Winkelgleichung als
  Eigenwertgleichung mit ℓ(ℓ+1); Radialgleichung mit Zentrifugalterm; Φ = e^{imφ} mit ganzzahligem m; Masse dort μ).
  Der vierte Schritt (2026-11-29, auf „ja mach diese punkte!“): „Kugelflächenfunktionen“ (θ-Gleichung → Legendre-
  Gleichung, Rekursion und Abbruch nur für ganzes ℓ, |m| ≤ ℓ, die Funktionen bis ℓ = 2 mit Normierung, Bedeutung als
  Eigenfunktionen des Drehimpulses, Formen als drehbare Figuren: |Y|² und die reellen Kombinationen p und d in zwei
  Farben). Der fünfte Schritt (2026-11-29, auf „mach erstmal so“): „Wasserstoffatom: Radialgleichung und Orbitale“
  (u = r·R und effektives Potential, Bohr-Radius und Rydberg-Energie, Ansatz und Koeffizientenvergleich,
  Energien −E_R/n², Radialfunktionen, Aufenthaltswahrscheinlichkeit, Orbitale; drei Figuren). **Damit ist die
  Reihe bis zu den Orbitalen geschrieben.** Offen als Richtung: Übungsseiten zur Quantenmechanik, Spin, Atome mit
  mehreren Elektronen.
- **Fraktale (Nutzer, 2026-11-29):** „https://github.com/codergod1337/JupyterNotebooks/tree/main/Fraktale da haben wir
  mal was zu fraktale gemacht, die theorie dazu will ich auch drin haben! und die code teile, also die plots machen wir
  dann in einem weiteren schritt in einer überarbeiteten version als jupyter oder pythonprojekt download“. Geschrieben
  am selben Tag aus seinem Vortrag (`vortrag.ipynb`): eigenes Kapitel `FRAKTALE` „Fraktale“ in Mathe mit
  „Selbstähnlichkeit“, „Koch-Kurve und fraktale Dimension“, „Newton-Fraktal“; dazu „Newton-Verfahren“ in Analysis 1 →
  Differentialrechnung. Seine Quellen stehen je Seite in einer ContentBox „Quellen“. OFFEN: Code und Plots als
  Jupyter- oder Python-Projekt zum Herunterladen (braucht das Stück zu den Dateien), die feinen Bilder (Barnsley-Farn,
  Mandelbrot-Menge, Burning Ship, Newton-Fraktal zum Hineinzoomen).
- **Newton-Fraktal, überholte Richtung vom Vormittag:** am Ende von „Differentialrechnung“ zwei Seiten, „Newton-Verfahren“
  (reell: Tangente, Iteration, wann es konvergiert, Wahl des Startwerts) und „Newton-Fraktal“ (dasselbe für z³ = 1 in
  der komplexen Ebene: drei Nullstellen, Einzugsgebiete, fraktale Grenze). Heute geht in der Figur: Startwert ziehen
  und den Weg der Iteration sehen, dazu ein grobes Raster der Einzugsgebiete. Das feine Bild zum Hineinzoomen braucht
  ein Bild-Element oder das Python-Programm zum Herunterladen (nächstes Stück zu den Dateien); beides ist nicht gebaut.
- Die weiteren Grundlagen-Seiten und das nächste Stück zu den Dateien warten dahinter. Sechs Themen der
  Grundlagen-Liste (komplexe Zahlen, Exponentialfunktion und Logarithmus, Sinus und Kosinus, Ableitung, Integral,
  Taylor) schreibe ich nur einmal, in Analysis 1 (dem Nutzer am 2026-11-29 gesagt, kein Einwand).

**Ein neues Kapitel oder eine neue Seite:** Rubrik, Kapitel und Unterkapitel legt der Admin im Wissensmanager an (Reiter
„Gliederung“), eine Seite im Reiter „Seiten“ („neue Seite“), ihren Inhalt im Editor der Seite. Reiter, Übersichten und
Adressen entstehen daraus von selbst.

**Von Claude festgelegt, weil der Nutzer bauen statt antworten wollte (alles leicht zu ändern):**

- Ordner `knowledge`, Bezeichner englisch wie im übrigen Code, Adresse deutsch (`/wissen/…`).
- Formeln als eigene Term-Klassen, gezeichnet mit HTML und CSS, **kein npm-Paket**. Haken: Jede neue Schreibweise
  (Integral, Vektor, Matrix) ist eine neue Klasse und eine Methode im Zeichner.
- Jede Größe trägt dauerhaft ihre Farbe; beim Abspielen wandern alle markierten Terme.
- Das Paket ist fest in der App (kein Nachladen): Mit den Inhalten in Solr bleibt es klein.
- Ein- und Ausblenden des Rechenwegs ersetzt den Eintrag im Verlauf (REPLACE), damit „Zurück“ im Browser die Seite
  verlässt und nicht ContentBox für ContentBox zuklappt.
- P liegt in der Skizze bei (4 | 3): damit ist r genau 5.

Geprüft am 2026-11-27: Typprüfung und Bau ohne Fehler; im Firefox ohne Fenster mit echter Maus durchgeklickt und
fotografiert (ausgeblendet, eingeblendet, jede Art von Umformung beim Abspielen, Hoverlays der Punkte, Winkel).

## 3a. Rückmeldung zum Demo (Nutzer, 2026-11-27) – umgesetzt am selben Tag, siehe Abschnitt 3

„wissensdatenbank naja da müssen wir noch feilen“. Seine Punkte, wörtlich:

1. **Umformungen:** „es geht primär nicht nur darum, dass sich einfach was nutzlos bewegt, aber es soll eben es besser
   einprägbar machen, wenn etwas die gleichungsseite wechselt, gekürzt wird oder vom zähler in den nenner wandert. das
   prägt sich für ein menschenhirn besser durch eine bewegung ein und auch wenn man sieht wo etwas gekürzt wird!“
2. **Rechenweg:** „wir haben immer den formelausgang und den formel endzustand angezeigt, und bei bedarf will ich dann
   den genauen rechenweg mit allen äquivalenzumformungen eiblenden können.“ Grund: Bei einem schwierigeren Thema muss man
   „noch mal 2 schritte zurück um was kurz nachzuschauen und dann wieder vorhüpfen“.
3. **Skizzen:** „eine nummer zu lieblos“, „zu wenige details“; „jede skizze hat einen nullpunkt und eine 1
   reinskaliert. jeder punkt soll als hoverlay mindestens seine koordinaten angezeigt haben. für einen winkel wäre es
   schön wenn man die beiden achsen des winkels als "hoverlay" dann highlighten würde, so dass ich weiss was das
   überhaupt für ein winkel ist.“

Noch nicht gezeigt, weil die Seite keinen Fall dafür hat: ein Term, der vom Zähler in den Nenner wandert.

**Zweite Rückmeldung (Nutzer, 2026-11-27), umgesetzt am selben Tag:** „was mir noch eingefallen ist bei den
animationen, füge da schritte ein! nicht alle in einer animation machen, zum beispiel erst wurzelziehen über beide
seiten, und erst danach kürzen. und nicht ausformulieren. also wenn die äquivalenzumformung ist mit 1/r
durchmultiplizieren ist das als anzeige genug. beim integrieren mit grenzen oder sonstigen komplizierteren dingen
bedarf es dann wohl eher einer extra beschreibung“. Lesart von Claude (in Abschnitt 3 beschrieben): Die Zeile nach
einer Umformung zeigte schon den Strich der nächsten; jetzt ist das Kürzen ein eigener Schritt, und die Erklärsätze der
einfachen Umformungen sind weg.
Der umgesetzte Stand ist seit dem 2026-11-27 auf dem Pi (Commit `7453d7d`); eine Rückmeldung des Nutzers dazu steht aus.


## 3b. Hierarchie und Solr-Kern (Nutzer, 2026-11-27) – zu klären, BEVOR echter Inhalt entsteht

„und bedenke, ich will später die wissensdatenbank in einem solr kern ablegen. sprich wir müssen uns noch überlegen
wie wir da die hirarchieen abbilden ich will ja später rubrik = mathe, physik, ML, Code etc haben, je rubrik dann
unterrubriken mit grundlagen sowas wir was ist metrik, was ist ein kreuzprodukt, koordinatentrafos, in mathe dann
analysis 1 und 2 lin alg was es halt alles so gibt, ich hatte das alles mal an der uni und will es nicht komplett
vergessen, das ist so mein antrieb, eben alles was man in einem psysik machelor studium so lernt und in einem
softwaretechnikstudium, das würde ich step by step dann mit dir erarbeiten und digital verewigen, und in solr dass wir
danach super suchen können. ich tendiere dazu dann kapitel und unterkapitel als solr doc felder zu nutzen und so eine
verlinkung zu erzeugen. die struktur habe ich dir ja schon genannt, anfangen würde ich mit mathe grundlagen, und
physik grundlagen,aber wir gesagt bevor es richtigen inhalt gibt, sollten wir die architektur des wissens datenbank
kernes klären. denn ich will ja auch die seiten wieder finden können“

Was daraus feststeht:

- **Antrieb:** alles festhalten, was man in einem Physik-Bachelor und in einem Softwaretechnik-Studium lernt, Schritt
  für Schritt gemeinsam erarbeitet, und in Solr gut durchsuchbar („die seiten wieder finden“).
- **Hierarchie:** oben die **Rubrik** (Mathe, Physik, ML, Code, …), darunter **Unterrubriken** (in Mathe z. B.
  Grundlagen, Analysis 1, Analysis 2, Lineare Algebra), darunter die Seiten (z. B. „Was ist eine Metrik“, „Was ist ein
  Kreuzprodukt“, Koordinatentransformationen).
- **Tendenz des Nutzers:** Kapitel und Unterkapitel als Felder des Solr-Dokuments, darüber die Verlinkung.
- **Reihenfolge:** zuerst die Architektur des Kerns klären; die ersten Inhalte danach: Mathe Grundlagen und Physik
  Grundlagen.

Umgesetzt am 2026-11-27: Rubrik „Mathe“ → Kapitel „Grundlagen“ (beide auf dem Pi angelegt) → Seite
„Koordinatentransformation“.

## 3c. Der Kern `KNOWLEDGE`: Vorschlag von Claude, vom Nutzer am 2026-11-27 bestätigt („ja das sieht gut aus“)

**Gebaut am 2026-11-27: der Kern** (auf dem Pi angelegt, 18 Felder, leer) und im Backend das Schreiben und Lesen
einer Seite, lokal gegen das echte Solr geprüft; alles dazu in [`solr-cores/KNOWLEDGE.md`](solr-cores/KNOWLEDGE.md).
Vorgabe des Nutzers dabei (2026-11-27): „auch dieser solr kern sollte im solr manager die felder des dokuments
verwalten! also benötigen wir da noch eine zusätzliche auswahl always oder any, sprich felder die keinen login
erforderlich machen und dennoch mit werden zurückkommen. ich will keine extralösung wir arbeiten solid uns sauber!“
Also: Seiten gehen als Feld-Maps über die Felddefinitionen wie beim Kern FILE, und „Wer liest“ kennt den Wert `ANY`
(jeder, auch ohne Anmeldung). **Ebenfalls gebaut: die Gliederung in Postgres** (Rückfrage 1,
Nutzer: „dann machen wir das mapping der ganzen keys zum anzeigetext in postgres“): Entity `KnowledgeSection`
([`entities/KnowledgeSection.md`](entities/KnowledgeSection.md)), Endpunkte unter `/api/admin/knowledge-section` (nur
ADMIN) und `/api/share/knowledge-section` (Lesen ohne Anmeldung), im Frontend als Stammdaten (`knowledgeSections`) und
das neue Admin-Modul **„Wissensmanager“** (`/knowledge-manager`, Kachel nur ADMIN) mit dem Reiter „Gliederung“:
Rubriken, Kapitel der gewählten Rubrik, Unterkapitel des gewählten Kapitels; anlegen, umbenennen, Reihenfolge am Griff.
Kein Löschen. Der Wissensmanager bekommt später auch die Seiten und ihren Editor.

**Keys sind änderbar (Nutzer 2026-11-27):** „wir können doch keys ändern, wenn wir direkt nach einer änderung, also in
der selben transaktion durch alle wissensdokumente cursoriterieren und den jeweiligen key ändern“. Gebaut für die
Gliederung (`changeKnowledgeSectionKey`: der Punkt und alles darunter, eine Postgres-Transaktion). **Pflicht für den
Kern:** Dieselbe Methode zieht dann zuerst alle Dokumente mit dem alten Key per Cursor nach und ändert Postgres zuletzt
(Solr und Postgres teilen keine Transaktion; neu startbar wie beim Löschen). Dasselbe gilt für `pageKey`.

Vorgaben des Nutzers dazu (2026-11-27): ein Feld `language` (vorerst nur `de`, weitere Sprachen später ergänzbar); die
ganze Seite in einem langen String, der NICHT durchsucht wird; für die Suche später aufbereitete Schlagwörter daraus;
die Architektur soll solide sein und die Seiten gut zu bearbeiten; meist schreibt Claude die Seiten nach seiner
Beschreibung; dazu ein Editor, in dem er selbst Seiten anlegt und ändert („mini wikipedia aber nur der admin schreibt
und alle dürfen lesen“).

**Grundsätze des Vorschlags:**

- **Ein Dokument = eine Seite in einer Sprache.** Die englische Fassung einer Seite wäre später ein zweites Dokument
  mit derselben `pageGuid` und `language` = `en`. An den Feldern ändert eine neue Sprache nichts. Haken: Der
  Volltext-Typ `TEXT_SUCHE` ist auf Deutsch eingestellt; eine zweite Sprache braucht dann einen eigenen Texttyp im
  Configset.
- **Hierarchie als Keys im Dokument** (Tendenz des Nutzers): `rubricKey` → `chapterKey` → `subChapterKey` → Seite. Die
  Tiefe ist damit fest (Rubrik, Kapitel, Unterkapitel); eine vierte Ebene hieße ein neues Feld.
- **Namen und Reihenfolge der Rubriken und Kapitel als Stammdaten in Postgres** (vom Nutzer bestätigt), so wie die
  FileClass zur Datei und die Rubrik zum Markt: Im Dokument steht nur der Key. Eine Rubrik umbenennen oder umsortieren
  fasst dann kein einziges Dokument an, und die Namen sind wie überall mehrsprachig (`{"de": "Mathe"}`).
- **Der Inhalt als ein String** (`content`), gespeichert, nicht indexiert: die Seite als JSON aus den Bausteinen des
  Demos (Textabsätze, Rechnungen mit ihren Schritten, Skizzen). Dazu `contentFormatVersion`, damit sich das Format
  ändern darf und alte Seiten lesbar bleiben.
- **Suche** vorerst über `title`, `summary` und `tags`; die aus dem Inhalt aufbereiteten Schlagwörter kommen später
  als eigenes Feld, das nur das Backend setzt.
- **Lesen** ohne Anmeldung über `/api/share/…`, nur `PUBLISHED`. **Schreiben** nur ADMIN über `/api/admin/…`.

**Die Felder:**

| Feld | Typ | setzt | Beispiel | Wozu |
|---|---|---|---|---|
| `id` | STRING, Pflicht | Backend | `3f2a…-…_de` | Schlüssel des Dokuments: `pageGuid` + `_` + `language`. |
| `pageGuid` | STRING | Backend | `3f2a…-…` | Die Seite über alle Sprachen hinweg; ändert sich nie, auch nicht beim Verschieben. |
| `language` | STRING | Admin | `de` | Sprache dieser Fassung; erlaubt sind die aktiven Sprachen der Plattform. |
| `rubricKey` | STRING | Admin | `MATHE` | Rubrik. |
| `chapterKey` | STRING | Admin | `GRUNDLAGEN` | Kapitel in der Rubrik. |
| `subChapterKey` | STRING, darf fehlen | Admin | `KOORDINATEN` | Unterkapitel im Kapitel. |
| `pageKey` | STRING | Admin | `KOORDINATENTRANSFORMATION` | Die Seite in ihrer Adresse: `/wissen/mathe/grundlagen/koordinatentransformation`. Eindeutig je Kapitel und Sprache. |
| `pageKind` | STRING | Admin | `EXERCISE` | Art der Seite: `THEORY` (Vorgabe) oder `EXERCISE`; jede Art hat überall dasselbe Symbol vor dem Titel (seit 2026-11-29). |
| `listingPosition` | LONG | Admin | `3` | Platz der Seite unter den Seiten desselben Kapitels und Unterkapitels, ab 1; ändert sich per Ziehen (Reiter „Gliederung“). |
| `title` | TEXT_EDGE, Ngram-Zwilling, hohes Suchgewicht | Admin | `Koordinatentransformation` | Überschrift, wird beim Tippen gefunden. |
| `summary` | TEXT_SUCHE, mittleres Suchgewicht | Admin | `Kartesische Koordinaten und Polarkoordinaten ineinander umrechnen.` | Ein Satz für die Übersicht des Kapitels und für Treffer der Suche. |
| `content` | STRING, gespeichert, NICHT indexiert | Admin | `{"blocks":[…]}` | Die ganze Seite als ein langer String. Wird nie durchsucht. |
| `contentFormatVersion` | LONG | Backend | `1` | In welcher Fassung des Formats `content` geschrieben ist. |
| `tags` | STRING, mehrwertig, Suggest-Zwilling, Suchgewicht | Admin | `polarkoordinaten`, `pythagoras` | Schlagwörter von Hand, ohne Raute, wie im Kern FILE. |
| `status` | STRING, Pflicht | Admin | `PUBLISHED` | `DRAFT` (nur der Admin sieht die Seite), `PUBLISHED` (alle), `DELETED` (weich gelöscht). |
| `relatedPageGuids` | STRING, mehrwertig | Admin | `8c11…-…` | „Siehe auch“ und „baut auf“: Verweise auf andere Seiten über ihre `pageGuid`. |
| `authorUsersGuid` | STRING | Backend | `7777…` | Wer die Seite angelegt hat. |
| `createdAt` | DATE | Backend | `2026-11-27T10:00:00Z` | Angelegt am. |
| `lastChangedAt` | DATE | Backend | `2026-11-27T10:30:00Z` | Zuletzt geändert am. |
| `wtf` | Referenz | Admin | `DEMO` | Kommt in jedem Kern von selbst: beliebige Markierungen. |

Später, eigener Gang (Nutzer): die aus `content` aufbereiteten Schlagwörter für die Suche als eigenes Feld.

**Die zwei Rückfragen vom 2026-11-27:**

1. Namen und Reihenfolge der Rubriken und Kapitel als Stammdaten in Postgres? **Beantwortet: ja, in Postgres** (gebaut,
   siehe oben).
2. Wie schreibt Claude Seiten? **Beantwortet (Nutzer 2026-11-27): unter dem Konto des Nutzers** („ich lege sonst einen
   neuen 2fa key für meinen user in der .env an. dann postest du unter meinem user, das ist mir sowieso am liebsten“).
   Claude meldet sich also wie der Admin an (Passwort und 2FA-Schlüssel aus `code/.env`) und nutzt die normalen
   Admin-Endpunkte. Das Einspielen aus Dateien im Repo entfällt. Je User gibt es genau einen 2FA-Schlüssel: Ein neuer
   ersetzt den in seiner Authenticator-App. Alter Stand der Frage, überholt: Anmelden kann er sich wegen der Authenticator-App nicht. Vorschlag: Seiten als Dateien im
   Repo, die das Backend in den Kern einspielt; so kommen sie wie Code über Git auf den Pi und haben einen Verlauf.

## 4. Wie es weitergeht (nur Richtung)

1. Erledigt am 2026-11-27: der Kern, die Seiten aus dem Kern statt aus dem Code.
2. Der Nutzer sieht sich die Seite aus dem Kern an; daran wird besprochen, was noch anders soll.
3. Gebaut am 2026-11-27: der allgemeine Editor für Inhalte (Elemente, Formelfeld, Popup „Animationen“, JSON als
   zweite Ansicht; Wunsch des Nutzers: „als allgemeinen richtext editor nutzen“), siehe [`blockcontent.md`](blockcontent.md).
   Davor am selben Tag: Wissensmanager, Reiter „Seiten“ mit der Liste und dem
   Editor einer Seite (Felder per Klick, der Inhalt als JSON-Text mit Vorschau daneben). Anlass (Nutzer): „ausserdem
   hast du noch keinen editor für die einzelne wissensdatenbank seite, ich muss ja sehen was du da … gebaut hast“.
   Am selben Tag dazu: Text mit fett, kursiv, Links, Listen und Formeln im Satz, Minus in Formeln, die Skizze als
   Elementliste, „neue Seite“ geführt im Reiter „Seiten“. Noch offen: eine Seite verschieben. Die Reihenfolge der
   Seiten ist am 2026-11-29 gebaut (Nutzer: „wir sollten die kapitel wie auch die untrekapitel nummerieren! sprich
   per drag and drop das ordnen können und dann in den jeweiligen solr dokumenten speichern“): im Reiter „Gliederung“
   eine vierte Box „Seiten“ mit Griff zum Ziehen, in allen vier Tabellen die Spalte „Nr.“; der Platz einer Seite steht
   in ihrem Solr-Dokument und wird über das normale Ändern der Seite gesetzt (Nutzer: „über den selben endpunkt wie den
   edit, denn das ist ja nichts anderes“), der von Kapiteln und Unterkapiteln steht weiter in Postgres. Am selben Tag dazu (Nutzer:
   „ja die nummer nsollen vor den überschriften stehen“): Beim Lesen steht vor jeder Überschrift ihre Nummer, z. B.
   „4 Lineare Algebra 1“, „4.7 Eigenwerte“, „4.7.6 Jordan-Normalform“; der Reiter „Seiten“ ist nach der Gliederung
   geordnet. Und (Nutzer: „ich kann aber immer noch keine seiten bzw kapitel in der wissensdantenbank erschieben“):
   Der Admin ordnet Kapitel, Unterkapitel und Seiten auch direkt in der Wissensdatenbank unter `/wissen`, am Griff.
4. Die Suche über die Seiten (Titel, Zusammenfassung, Schlagwörter; später aufbereitete Schlagwörter aus dem Inhalt).
5. Danach: die Bewegung (ein Punkt im Achsenkreuz, Slider, Umschalter kartesisch/polar), weitere Kapitel,
   Stern-Gerlach, Statistik.
6. Dateien aus dem Kern `FILE` an einer Seite verlinken (Nutzer, 2026-11-29: „zu einigen dingen später würde ich auch
   gerne python jupyter notebooks oder ganze programme anbieten, die dann eine simulation zu der geschichte machen.
   sprich wir müssen bei unseren wissensseiten das verlinken von unseren files im file solr kern ermöglichen“). Nicht
   gebaut. Richtung von Claude: ein Element „Datei“ im Inhalt, das auf die Datei zeigt; ein mehrwertiges Feld mit den
   Dateien im Dokument der Seite, vom Backend gefüllt wie `equationGuids`; ausgeführt wird in der App nichts
   (Entscheidung vom 2026-11-21 zu Notebooks bleibt). Erstes Stück gebaut am 2026-11-29 (Lesen ohne Anmeldung), siehe Punkt 7 unter „Offene Fragen“.
7. Räumliche Skizzen für Molekülstrukturen und Orbitale (Nutzer, 2026-11-29: „zwingend nötig“): Stand und Grenze in
   [`blockcontent.md`](blockcontent.md), „Figuren“ und „Offen“ Punkt 5.

## 4a. Themenliste des Nutzers (2026-11-29, 22:32): „Dinge, die wir nicht vergessen dürfen“

Wörtlich: „statistik erwartungswert normalverteilung andere verteilungen, residuensatz, taylorentwicklungen,
zeemaneffekt, beugung, mechanik allgemein kirchhoff maschengleichung, schwingkreise spulen,kondensator wellen
emfelder herz dipol, gesamte festkörperphysik, emodul biegung, das modul werkstoffkunde, torsion biegesteifigkeit,
lienienintegral, feldtheorie lorenztrafo sämtliche dilatationen mit vielen üaufgaben. es kann sein dass wir schon
was davon haben“. Kein Auftrag, alles sofort zu schreiben; die Reihenfolge legt der Nutzer fest. Die Liste bleibt
stehen, bis jedes Thema Seiten hat. Abgleich mit dem Bestand vom 2026-11-29, 22:41 (71 Seiten):

| Thema | Stand | Wohin (Vorschlag) |
|---|---|---|
| Taylorentwicklungen | **vorhanden**: „Taylor-Polynom“, „Taylorreihe“, „Übungen: Taylor“ (Analysis 1), „Taylor in mehreren Veränderlichen“ (Analysis 2) | – |
| Linienintegral | **vorhanden**: „Kurvenintegrale“, „Gradientenfelder und Potential“, Übungsseite (Analysis 2), dazu „Satz von Stokes“ | – |
| Lorentz-Transformation, sämtliche Dilatationen, viele Übungsaufgaben, Feldtheorie | **vorhanden**: Kapitel „Spezielle Relativitätstheorie“ (zehn Seiten, drei Übungsseiten, seit 2026-11-29) und „Feldtheorie: der Feldstärketensor“ (Physik → Elektrodynamik, seit 2026-11-30) | – |
| Mechanik allgemein | **vorhanden** seit 2026-11-30: Kapitel „Mechanik“ in Physik mit acht Seiten (siehe Stand unten); „Bewegung: Ort, Geschwindigkeit, Beschleunigung“ bleibt in Physik → Grundlagen und ist verlinkt | – |
| Schwingkreise, Spulen, Kondensator | **vorhanden** seit 2026-11-30: „Kondensator“, „Induktion und Spule“, „Ein- und Ausschaltvorgänge“, „Schwingkreis“, „Wechselstrom“ (Physik → Elektrizitätslehre); die Mathematik dazu bleibt in Analysis 2 und ist verlinkt | – |
| Kirchhoff, Maschengleichung | **vorhanden** seit 2026-11-30: „Kirchhoffsche Regeln und Netzwerke“ (Knoten- und Maschenregel, durchgerechnetes Netzwerk mit zwei Maschen) | – |
| Wellen, elektromagnetische Felder, Hertzscher Dipol | **vorhanden** seit 2026-11-30: Kapitel „Elektrodynamik“ mit „Die Maxwell-Gleichungen“, „Elektromagnetische Wellen“, „Energie und Impuls des Feldes“, „Potentiale und Eichung“, „Der Hertzsche Dipol“; Wellen allgemein (Überlagerung, stehende Wellen, Beugung) kommen in „Wellen und Optik“ | – |
| Beugung | **vorhanden** seit 2026-11-30: „Beugung“ (Einzelspalt, Gitter, Auflösungsvermögen, Bragg) im Kapitel „Wellen und Optik“, dazu „Interferenz“ und vier weitere Seiten | – |
| Zeeman-Effekt | **vorhanden** seit 2026-11-30: „Zeeman-Effekt“ im Kapitel „Quantenmechanik“, davor „Drehimpuls und magnetisches Moment“, „Spin und Stern-Gerlach-Versuch“, „Feinstruktur“ | – |
| Gesamte Festkörperphysik | **vorhanden** seit 2026-11-30: Kapitel „Festkörperphysik“ in Physik mit elf Seiten (siehe Stand unten) | – |
| Werkstoffkunde (das Modul), E-Modul, Biegung, Torsion, Biegesteifigkeit | **vorhanden** seit 2026-11-30: Kapitel „Werkstoffkunde“ in Physik mit dreizehn Seiten (siehe Stand unten); ob es eine eigene Rubrik werden soll, ist als Frage an den Nutzer offen | – |
| Statistik: Erwartungswert, Normalverteilung, andere Verteilungen | **vorhanden** seit 2026-11-30: Kapitel „Statistik“ in Mathe (sieben Seiten) | – |
| Residuensatz | **vorhanden** seit 2026-11-30: „Residuensatz“ und „Reelle Integrale mit dem Residuensatz“ im Kapitel „Funktionentheorie“; komplexe Zahlen in Analysis 1 | – |

**Auftrag vom 2026-11-29, 22:45 (wörtlich): „mach direkt alle und ergänze die themen noch mit related themen wenn es
welche gibt“.** Reihenfolge (von Claude gewählt, Voraussetzungen zuerst; „Ergänzt“ = verwandte Themen, die nicht in
der Liste standen). Nur das Kapitel, das gerade dran ist, wird genau geplant; der Stand je Kapitel wird hier
nachgetragen:

1. **Spezielle Relativitätstheorie** (Kapitel gibt es, eine Seite): Postulate und Gleichzeitigkeit, Zeitdilatation
   und Längenkontraktion, Lorentz-Transformation, Addition von Geschwindigkeiten, viele Übungsaufgaben. Ergänzt:
   Doppler-Effekt, Energie und Impuls (E = mc²), Minkowski-Diagramm.
2. **Komplexe Zahlen und Funktionentheorie** (Mathe, neu): Residuensatz. Ergänzt: komplexe Zahlen und Euler-Formel
   (fehlen als Grundlage, auch für Schwingkreise und Quantenmechanik), holomorphe Funktionen, Cauchy-Integralsatz
   und Integralformel, Laurentreihen, reelle Integrale mit dem Residuensatz.
3. **Statistik** (Mathe, neu): Erwartungswert, Normalverteilung, andere Verteilungen. Ergänzt: Zufallsgrößen und
   Varianz, Binomial- und Poisson-Verteilung, zentraler Grenzwertsatz, Fehlerfortpflanzung bei Messungen.
4. **Mechanik** (Physik, neu; die Seite „Bewegung“ zieht dorthin oder bleibt in Grundlagen): Newtonsche Gesetze,
   Arbeit und Energie, Impuls und Stöße, Drehbewegung mit Trägheitsmoment, Schwingungen. Ergänzt: Gravitation und
   Kepler-Gesetze.
5. **Elektrizitätslehre** (Physik, neu): Kondensator, Spule, Kirchhoff mit Maschengleichung, Schwingkreise.
   Ergänzt: Feld, Potential und Spannung, Ohmsches Gesetz, Ein- und Ausschalten (RC, RL), Wechselstrom mit
   komplexen Widerständen.
6. **Elektrodynamik** (Physik, neu): elektromagnetische Felder, Wellen, Hertzscher Dipol, Feldtheorie. Ergänzt:
   vollständige Maxwell-Gleichungen mit Verschiebungsstrom, Wellengleichung, Energie und Poynting-Vektor,
   Potentiale, Feldstärketensor (schließt an die Relativitätstheorie an).
7. **Wellen und Optik** (Physik, neu): Beugung. Ergänzt: Überlagerung und stehende Wellen, Interferenz am
   Doppelspalt, Gitter, Auflösungsvermögen.
8. **Quantenmechanik** (Kapitel gibt es): Zeeman-Effekt. Ergänzt: Drehimpuls und magnetisches Moment, Spin und
   Stern-Gerlach-Versuch, Feinstruktur.
9. **Festkörperphysik** (Physik, neu, „gesamte“): Kristallgitter, reziprokes Gitter und Bragg-Bedingung,
   Gitterschwingungen, spezifische Wärme, freies Elektronengas, Bändermodell, Halbleiter. Ergänzt: Supraleitung,
   Magnetismus im Festkörper.
10. **Werkstoffkunde** (neu; als Kapitel in Physik, solange der Nutzer keine eigene Rubrik will): E-Modul und
    Hookesches Gesetz, Zugversuch, Biegung mit Biegesteifigkeit, Torsion. Ergänzt: Querkontraktion und Schubmodul,
    Flächenträgheitsmoment, Knickung, Aufbau der Metalle, Zustandsdiagramme.

Stand:
- **Kapitel 1 (Spezielle Relativitätstheorie) steht seit 2026-11-29, 23:26:** zehn Seiten (Postulate und
  Gleichzeitigkeit; Zeitdilatation und Längenkontraktion; Übungen dazu, 19 Aufgaben; Lorentz-Transformation mit
  Minkowski-Diagramm; Addition von Geschwindigkeiten mit Rapidität; Übungen dazu, 17 Aufgaben; Doppler-Effekt;
  Vierervektoren (vorhanden); Energie und Masse; Übungen dazu, 16 Aufgaben). Die Feldtheorie
  (Feldstärketensor) steht seit 2026-11-30 im Kapitel Elektrodynamik.
- **Kapitel 2 (Komplexe Zahlen und Funktionentheorie) steht seit 2026-11-30:** Analysis 1 → Komplexe Zahlen mit
  „Komplexe Zahlen“, „Polarform und Euler-Formel“, „Übungen: Komplexe Zahlen“ (21 Aufgaben); neues Kapitel
  „Funktionentheorie“ mit „Holomorphe Funktionen“, „Komplexe Kurvenintegrale und der Satz von Cauchy“,
  „Laurentreihen und Singularitäten“, „Residuensatz“, „Reelle Integrale mit dem Residuensatz“, „Übungen:
  Funktionentheorie“ (20 Aufgaben).
- **Kapitel 3 (Statistik) steht seit 2026-11-30, 10:05:** neues Kapitel „Statistik“ in Mathe mit
  „Wahrscheinlichkeit und Zufallsgrößen“, „Erwartungswert und Varianz“, „Binomial- und Poisson-Verteilung“,
  „Normalverteilung“ (mit zentralem Grenzwertsatz), „Weitere Verteilungen“ (Gleich-, Exponential-, Chi-Quadrat-,
  Student-, Lorentz-Verteilung), „Messunsicherheit und Fehlerfortpflanzung“, „Übungen: Statistik“ (22 Aufgaben).
- **Kapitel 4 (Mechanik) steht seit 2026-11-30, 10:57:** neues Kapitel „Mechanik“ in Physik (Platz 4, ohne
  Unterkapitel) mit „Wurf und Kreisbewegung“, „Die Newtonschen Gesetze“, „Arbeit, Energie und Leistung“, „Impuls
  und Stöße“ (mit Raketengleichung), „Drehbewegung“ (mit Kreisel), „Schwingungen“ (mit Schwebung und gekoppelten
  Pendeln), „Gravitation und Kepler-Gesetze“ (mit Gezeiten), „Übungen: Mechanik“ (28 Aufgaben). Die Seite „Bewegung“
  ist in Physik → Grundlagen geblieben und wird verlinkt. Nichts doppelt: Die Lösung der Schwingungsgleichung, die
  drei Fälle der Dämpfung und die Resonanzkurve stehen weiter nur auf „Lineare Differentialgleichungen zweiter
  Ordnung“; die Mechanik-Seite „Schwingungen“ bringt die Physik dazu und verlinkt.
- **Kapitel 5 (Elektrizitätslehre) steht seit 2026-11-30, 11:50:** neues Kapitel „Elektrizitätslehre“ in Physik (Platz 5,
  ohne Unterkapitel) mit „Ladung, elektrisches Feld und Potential“, „Kondensator“, „Strom, Widerstand und Leistung“,
  „Kirchhoffsche Regeln und Netzwerke“, „Magnetfeld und Lorentzkraft“, „Induktion und Spule“, „Ein- und
  Ausschaltvorgänge“, „Schwingkreis“, „Wechselstrom“ (mit Filtern, Transformator, Drehstrom), „Übungen:
  Elektrizitätslehre“ (32 Aufgaben). Nichts doppelt: Gaußsches Gesetz, Durchflutungs- und Induktionsgesetz als
  Feldgleichungen, die Lösungen der Differentialgleichungen erster und zweiter Ordnung, Güte und komplexe Zeiger stehen
  weiter nur auf ihren Seiten und sind verlinkt (70 Links im Kapitel).
- **Kapitel 6 (Elektrodynamik) steht seit 2026-11-30, 12:39:** neues Kapitel „Elektrodynamik“ in Physik (Platz 6, ohne
  Unterkapitel) mit „Die Maxwell-Gleichungen“ (mit Verschiebungsstrom und Kontinuitätsgleichung), „Elektromagnetische
  Wellen“, „Energie und Impuls des Feldes“ (Poynting-Vektor, Strahlungsdruck), „Potentiale und Eichung“, „Der
  Hertzsche Dipol“, „Feldtheorie: der Feldstärketensor“ (damit ist auch der offene Punkt „Feldtheorie“ aus Kapitel 1
  erledigt), „Übungen: Elektrodynamik“ (20 Aufgaben). Nichts doppelt: Integralsätze, die Gleichungen für ruhende
  Ladungen, Vierervektoren und Lorentz-Transformation stehen weiter nur auf ihren Seiten und sind verlinkt (55 Links
  im Kapitel).
- **Kapitel 7 (Wellen und Optik) steht seit 2026-11-30, 13:13:** neues Kapitel „Wellen und Optik“ in Physik (Platz 7, ohne
  Unterkapitel) mit „Wellen: Grundbegriffe“ (Seil, Schall, Dezibel, Huygens), „Überlagerung und stehende Wellen“ (mit
  Gruppengeschwindigkeit), „Reflexion und Brechung“ (mit Totalreflexion, Brewster-Winkel, Regenbogen), „Linsen und
  optische Abbildung“ (mit Auge, Lupe, Mikroskop, Fernrohr), „Interferenz“ (Doppelspalt, dünne Schichten,
  Interferometer), „Beugung“, „Übungen: Wellen und Optik“ (24 Aufgaben). Nichts doppelt: ebene Welle, Polarisation,
  Schwebung, Abstandsgesetz, Zeiger und die Doppler-Formeln stehen weiter nur auf ihren Seiten und sind verlinkt
  (42 Links im Kapitel).
- **Kapitel 8 (Quantenmechanik, Ergänzungen) steht seit 2026-11-30, 13:45:** im vorhandenen Kapitel „Quantenmechanik“ auf
  den Plätzen 5 bis 9: „Drehimpuls und magnetisches Moment“ (Vektormodell, Bohrsches Magneton, Larmor-Präzession),
  „Spin und Stern-Gerlach-Versuch“ (mit Pauli-Matrizen und Pauli-Prinzip), „Feinstruktur“ (vor den Zeeman-Effekt
  gezogen, weil dort der Gesamtdrehimpuls eingeführt wird), „Zeeman-Effekt“ (normal, anomal mit Landé-Faktor,
  Paschen-Back), „Übungen: Drehimpuls, Spin und Zeeman-Effekt“ (17 Aufgaben). Die Eigenwerte von L² und L_z und die
  Energien des Wasserstoffs stehen weiter nur auf den vorhandenen Seiten und sind verlinkt.
- **Kapitel 9 (Festkörperphysik) steht seit 2026-11-30, 15:02:** neues Kapitel „Festkörperphysik“ in Physik (Platz 8)
  mit elf Seiten: „Kristallstruktur“, „Reziprokes Gitter und Beugung an Kristallen“, „Bindung in Festkörpern“,
  „Gitterschwingungen und Phononen“, „Wärmekapazität fester Körper“, „Freies Elektronengas“, „Bändermodell“,
  „Halbleiter“, „Magnetismus der Festkörper“, „Supraleitung“, „Übungen: Festkörperphysik“ (37 Aufgaben). Jede
  Theorieseite hat mindestens eine Figur mit Regler (dreizehn Figuren im Kapitel). Bragg-Bedingung, Pauli-Prinzip,
  Bohrsches Magneton, Landé-Faktor, Hall-Effekt, Driftgeschwindigkeit, Induktionsgesetz, gekoppelte Schwingungen
  und Gruppengeschwindigkeit stehen weiter nur auf ihren Seiten und sind verlinkt (126 Links auf den dreizehn
  berührten Seiten). Auf „Strom, Widerstand und Leistung“ und „Magnetfeld und Lorentzkraft“ zeigen die Sätze über
  Halbleiter, Supraleitung und Dauermagnete jetzt auf die neuen Seiten.
- **Kapitel 10 (Werkstoffkunde) steht seit 2026-11-30, 16:11:** neues Kapitel „Werkstoffkunde“ in Physik (Platz 9)
  mit dreizehn Seiten: „Spannung, Dehnung und Hookesches Gesetz“ (E-Modul, Querkontraktion, Wärmespannung),
  „Zugversuch und Werkstoffkennwerte“, „Schub und Torsion“ (Schubmodul, Torsionssteifigkeit, Hohlwelle),
  „Biegung: Spannungen im Balken“ (Flächenträgheitsmoment, Widerstandsmoment), „Biegelinie und Biegesteifigkeit“,
  „Knickung“, „Aufbau und Gefüge der Metalle“, „Legierungen und Zustandsdiagramme“, „Eisen und Stahl“,
  „Werkstoffprüfung: Härte, Zähigkeit, Ermüdung“, „Kunststoffe, Keramik und Verbundwerkstoffe“, „Korrosion“,
  „Übungen: Werkstoffkunde“ (46 Aufgaben). Jede Theorieseite hat mindestens eine Figur mit Regler (fünfzehn
  Figuren im Kapitel). Federkraft, Drehmoment und Trägheitsmoment, Drehpendel, Polarkoordinaten, die
  Schwingungsgleichung, Gitter und Leerstellen, die Feder zwischen Atomen und die Curie-Temperatur stehen weiter
  nur auf ihren Seiten und sind verlinkt (133 Links auf den sechzehn berührten Seiten).
- **Damit hat jedes Thema der Liste des Nutzers vom 2026-11-29 Seiten.** Seine Antworten auf die beiden letzten
  Fragen (2026-11-30, 16:35): Kapitel in Physik so ordnen, wie es in der Literatur üblich ist (umgeordnet 16:39:
  Grundlagen, Mechanik, Elektrizitätslehre, Elektrodynamik, Wellen und Optik, SRT, Quantenmechanik,
  Festkörperphysik, Werkstoffkunde; neue Kapitel kommen an ihren Platz: Thermodynamik nach Mechanik, ART nach SRT,
  Molekülphysik nach Quantenmechanik); Werkstoffkunde bleibt ein Kapitel in Physik („nur ein, wenn auch ein sehr
  umfangreiches Modul“).

## 4b. Themen des Nutzers vom 2026-11-30, 16:35

Wörtlich: „in mathe will ich noch super ausführlich die fourier zerlegung und entwicklung haben, als theorie und mit
einigen aufgaben die das jeweils nochmal konkret verdeutlichen. […] in der festkörper und oder molekülphysik sollten
wir auch auf jeden fall die plasmonenkopplung behandeln und ich meine die valenzbänder […] und thermodynamik nicht
vergessen das kreisprozess gerechne. bei werkstoffkunde auch das eisen kohlenstoff zeug behandeln. […] mach auch noch
ein kapitel allgemeine relativitätstheorie, wenn wir schon ein SRT haben“. Dazu die Regel: bei genannten Themen
prüfen, ob es sie schon gibt, und verwandte Themen mit aufgreifen.

| Thema | Stand | Wohin |
|---|---|---|
| Fourier-Zerlegung und -Entwicklung, ausführlich, mit Aufgaben | **vorhanden** seit 2026-11-30, 17:46: Kapitel „Fourier-Analysis“ in Mathe (elf Seiten, siehe unten) | – |
| Plasmonenkopplung, Valenzbänder | **vorhanden** seit 2026-11-30, 19:15: „Plasmonen“, „Plasmonenkopplung“, „Bänder aus Atomorbitalen“ in Festkörperphysik; verwandt das neue Kapitel „Molekülphysik“ (siehe unten) | – |
| Thermodynamik, Kreisprozesse rechnen | **vorhanden** seit 2026-11-30, 20:13: Kapitel „Thermodynamik“ in Physik (zwölf Seiten, siehe unten) | – |
| Eisen-Kohlenstoff | **vorhanden** seit 2026-11-30, 20:43: „Das Eisen-Kohlenstoff-Diagramm“ und „Wärmebehandlung des Stahls“ in Werkstoffkunde, „Eisen und Stahl“ als Übersicht (siehe unten) | – |
| Allgemeine Relativitätstheorie | **vorhanden** seit 2026-11-30, 21:45: Kapitel „Allgemeine Relativitätstheorie“ in Physik (zehn Seiten, siehe unten) | – |

- **Kapitel „Fourier-Analysis“ steht seit 2026-11-30, 17:46** (Mathe, Platz 7, vor Statistik): „Periodische
  Funktionen und Orthogonalität“, „Fourier-Reihen“, „Komplexe Fourier-Reihe“, „Konvergenz von Fourier-Reihen“,
  „Übungen: Fourier-Reihen“ (19 Aufgaben), „Fourier-Transformation“, „Faltung und Delta-Distribution“,
  „Fourier-Methoden für Differentialgleichungen“, „Diskrete Fourier-Transformation und Abtasttheorem“,
  „Laplace-Transformation“ (verwandt), „Übungen: Fourier-Transformation“ (18 Aufgaben). Jede Theorieseite hat
  am Ende „Aufgaben zu dieser Seite“ (drei bis sechs, zusammen 52) und mindestens eine Figur mit Regler. Verlinkt
  statt neu geschrieben: Skalarprodukt, Basis, Euler-Formel und Einheitswurzeln, Taylorreihe, Fourier-Integrale
  mit dem Residuensatz, Normalverteilung, Schwingungsgleichung und Resonanz, Wellengleichung, Saite, Einzelspalt,
  Wechselstrom, Ein- und Ausschaltvorgänge.
- **Kapitel „Molekülphysik“ steht seit 2026-11-30, 18:40** (Physik, Platz 8, nach Quantenmechanik): „Born-Oppenheimer-
  Näherung und das Wasserstoff-Molekülion“ (mit dem Variationsprinzip, das fehlte), „Molekülorbitale und chemische
  Bindung“ (mit Heitler-London und Austausch), „Hybridisierung und konjugierte Moleküle“ (Hückel-Methode, Kette und
  Ring), „Rotation und Schwingung von Molekülen“ (mit dem quantenmechanischen Oszillator, der fehlte, und
  Franck-Condon), „Übungen: Molekülphysik“ (20 Aufgaben). Die Theorieseiten haben zusammen 26 eigene Aufgaben.
- **Festkörperphysik ergänzt bis 19:10:** „Plasmonen“ (Platz 7, mit der dielektrischen Funktion, die fehlte),
  „Plasmonenkopplung“ (Platz 8), „Bänder aus Atomorbitalen“ (Platz 10: Valenz- und Leitungsband aus sp³-Bindungen,
  schwere und leichte Löcher, direkte und indirekte Lücke); „Übungen: Festkörperphysik“ um Typ 7 (sieben Aufgaben)
  erweitert. Die Molekülorbitale, der Hückel-Ring und die Plasmonenkopplung sind dieselbe Rechnung (zwei gekoppelte
  Zustände) und verweisen aufeinander. 19:15 achtzehn Links auf elf Seiten, davon sieben Sätze von Hand auf älteren
  Seiten (Phononen → Oszillator, Bindung → Molekülorbitale und Hybride, Bändermodell und Halbleiter → Bänder aus
  Atomorbitalen, Magnetismus → Austausch beim H₂, Elektronengas → Plasmonen).
- **Kapitel „Thermodynamik“ steht seit 2026-11-30, 20:09** (Physik, Platz 3, nach Mechanik): „Temperatur, Wärme und
  ideales Gas“, „Kinetische Gastheorie“ (mit Maxwell-Verteilung, Boltzmann-Faktor, Gleichverteilungssatz),
  „Erster Hauptsatz und Zustandsänderungen“, „Kreisprozesse und Carnot-Prozess“ (mit Kältemaschine und
  Wärmepumpe), „Zweiter Hauptsatz und Entropie“, „Technische Kreisprozesse“ (Otto, Diesel, Joule, Stirling, Dampf),
  „Übungen: Kreisprozesse“ (20 Rechenaufgaben), „Reale Gase und Phasenübergänge“, „Thermodynamische Potentiale“,
  „Wärmetransport“, „Wärmestrahlung“ (verwandt, fehlte ganz), „Übungen: Thermodynamik“ (20 Aufgaben). Dazu je
  Theorieseite sechs „Aufgaben zu dieser Seite“; zu Kreisprozessen und Zustandsänderungen sind es zusammen 38.
  Verlinkt statt neu: Wärmedehnung (Werkstoffkunde), Wärmeleitungsgleichung (Fourier-Analysis), Wärmekapazität
  fester Körper, Rotation und Schwingung von Molekülen, Satz von Schwarz, Zustandsdiagramme. 20:13 vierzehn Links
  auf elf Seiten, davon vier Sätze von Hand auf älteren Seiten.
- **Eisen-Kohlenstoff vollständig seit 2026-11-30, 20:43** (Werkstoffkunde): neu „Das Eisen-Kohlenstoff-Diagramm“
  (Platz 10: ganzes Diagramm mit δ-Gebiet, Peritektikum, Eutektikum und Ledeburit, Eutektoid und Perlit, Linien
  A1, A3, Acm; Figur mit Phasen und Hebelgesetz für jeden Punkt; Gefügeschaubild; Abkühlen von Stählen und
  Gusseisen; stabiles System und Gusseisensorten) und „Wärmebehandlung des Stahls“ (Platz 11: ZTU-Schaubild mit
  Abkühlkurven, Bainit, Martensit-Start, Restaustenit, Härtbarkeit und Stirnabschreckversuch, Anlassstufen,
  Vergüten, alle Glühverfahren mit Temperaturbereichen, Randschichthärten). „Eisen und Stahl“ ist jetzt die
  Übersicht (reines Eisen und Kohlenstoff, neu: vom Erz zum Stahl, Legierungselemente; Stahlsorten); was doppelt
  wäre, steht nur noch auf den neuen Seiten. „Übungen: Werkstoffkunde“ um Typ 8 (fünf Aufgaben) erweitert.
- **Kapitel „Allgemeine Relativitätstheorie“ steht seit 2026-11-30, 21:40** (Physik, Platz 8, nach der SRT):
  „Äquivalenzprinzip und gekrümmte Raumzeit“ (Uhren im Schwerefeld, GPS), „Metrik und Abstand in der Raumzeit“,
  „Geodäten und Christoffel-Symbole“ (größte Eigenzeit am Hochwurf, Newton als Grenzfall), „Krümmung: Riemann- und
  Ricci-Tensor“ (Parallelverschiebung, Gezeiten), „Die Einstein-Gleichungen“ (mit dem Energie-Impuls-Tensor, der
  fehlte), „Die Schwarzschild-Lösung und Schwarze Löcher“, „Tests der Allgemeinen Relativitätstheorie“,
  „Gravitationswellen“, „Kosmologie: die Friedmann-Gleichungen“ (verwandt), „Übungen: Allgemeine
  Relativitätstheorie“ (21 Aufgaben). Jede Theorieseite hat sechs „Aufgaben zu dieser Seite“ und mindestens eine
  Figur, fast alle mit Regler (dreizehn Figuren). Verabredungen wie auf „Vierervektoren“: Signatur (+,−,−,−),
  x⁰ = ct; Riemann- und Ricci-Tensor wie bei Landau-Lifschitz, damit G = +8πG/c⁴ T. Verlinkt statt neu:
  Vierervektoren und Metrik der SRT, Zeitdilatation, Doppler-Effekt, Gravitation und Kepler-Gesetze,
  Bogenlänge, Kugelkoordinaten, Norm und Metrik, Wellengleichung, Michelson-Interferometer, Hertzscher Dipol,
  Potentiale und Eichung, Wärmestrahlung. 21:45 siebenundzwanzig Links auf zwölf Seiten, davon sechs Sätze von
  Hand auf älteren Seiten. Die Lagrange-Mechanik kam danach als eigener Block dazu (Abschnitt 4c).
- **Damit hat jedes Thema der Liste vom 2026-11-30, 16:35 Seiten.**

**Regel des Nutzers vom 2026-11-30 (wörtlich): „ein kapitel bitte nur einmal, wir referenzieren uns sonst auf die seite
wenn wir das benötigen. also immer al klickbarer link auf die jeweilige seite“.** Jedes Thema steht einmal; andere Seiten
verweisen mit einem Link. Umgesetzt am 2026-11-30, 09:28: 276 Nennungen auf 78 Seiten sind jetzt Links
(`[„Titel“](/wissen/…)`), neue Seiten bekommen sie beim Erzeugen von selbst. Für die kommenden Kapitel heißt das zum
Beispiel: Die Schwingungsgleichung wird in Mechanik und Elektrizitätslehre nicht noch einmal gelöst, sondern die Seite
„Lineare Differentialgleichungen zweiter Ordnung“ verlinkt; komplexe Zeiger im Wechselstromkreis verweisen auf
„Polarform und Euler-Formel“.

## 4c. Lagrange-Mechanik (Auftrag des Nutzers vom 2026-11-30, 21:53)

Wörtlich, als Antwort auf meine Frage nach der fehlenden Lagrange-Mechanik: „ja bitte extra ausführlich lagrange
mechanik mit genügend beispielaufgaben“.

- **Steht seit 2026-11-30, 22:40** in Physik → Mechanik nach „Übungen: Mechanik“ (Plätze 9 bis 18):
  „Zwangsbedingungen und generalisierte Koordinaten“, „Das Prinzip von d’Alembert und die Lagrange-Gleichungen“,
  „Lagrange-Gleichungen: Beispiele Schritt für Schritt“ (neun durchgerechnete Systeme), „Variationsrechnung und
  Hamiltonsches Prinzip“ (mit Brachistochrone und Kettenlinie), „Zwangskräfte und Lagrange-Multiplikatoren“,
  „Erhaltungsgrößen und das Noether-Theorem“, „Zentralkräfte und Zweikörperproblem“, „Kleine Schwingungen und
  Normalmoden“, „Hamilton-Mechanik“ (verwandt: Phasenraum, Poisson-Klammern, Liouville), „Übungen: Lagrange- und
  Hamilton-Mechanik“ (27 Aufgaben). Jede Theorieseite hat sechs „Aufgaben zu dieser Seite“ und mindestens eine
  Figur mit Regler (zehn Figuren); zusammen 81 Aufgaben.
- Verlinkt statt neu: Newtons Gesetze und Fallmaschine, Energie, Schwingungen (gekoppelte Pendel, ω₀ aus V″),
  Kepler-Gesetze, Drehbewegung (Rollen), Lagrange-Multiplikatoren in Mathe, Hesse-Matrix, Eigenwerte, Systeme
  linearer Differentialgleichungen, Bogenlänge, Satz von Schwarz, Potentiale und Eichung, Lorentzkraft,
  Thermodynamische Potentiale (Legendre), Schrödinger-Gleichung, Phononen, Molekülschwingungen, ART (Geodäten,
  Schwarzschild). 22:45 zwanzig Links auf zwölf Seiten, davon sieben Sätze von Hand auf älteren Seiten.
- **Lücke, aufgefallen 22:16:** In Analysis 1 fehlte die Integralrechnung ganz; seit 23:20 gebaut (Abschnitt 4d).

## 4d. Integralrechnung (Auftrag des Nutzers vom 2026-11-30, 22:47)

Wörtlich, als Antwort auf meine Frage, ob ich die fehlende Integralrechnung ergänzen soll: „ja mach“.

- **Steht seit 2026-11-30, 23:20** im Unterkapitel `MATHE/ANALYSIS_EINS/INTEGRALRECHNUNG` (id 37, war leer):
  „Das bestimmte Integral und Riemann-Summen“, „Stammfunktion und Hauptsatz“, „Partielle Integration“, „Integration
  durch Substitution“, „Partialbruchzerlegung“, „Uneigentliche Integrale“, „Anwendungen der Integralrechnung“,
  „Numerische Integration“ (verwandt), „Übungen: Integralrechnung“ (25 Aufgaben). Jede Theorieseite hat sechs
  „Aufgaben zu dieser Seite“ und eine Figur mit Regler; zusammen 73 Aufgaben.
- Verlinkt statt neu: Gaußsches Integral (Transformationsformel), Bogenlänge, Trägheitsmoment, Arbeit,
  Gammafunktion und Wallis stehen nur einmal. 18 Links auf 15 Seiten, davon elf Sätze von Hand auf älteren Seiten,
  die Integrale schon benutzten (Laplace, Trennung der Variablen, Transformationsformel, Bogenlänge,
  Gradientenfelder, Wahrscheinlichkeit, Normalverteilung, Residuen-Integrale, Fourier-Reihen, lineare DGL).
- **Weiter leer in Analysis 1** (nur genannt, nicht gebaut): Reelle Zahlen, Folgen, Reihen, Stetigkeit, Elementare
  Funktionen, Funktionenfolgen; Differentialrechnung hat nur Newton-Verfahren und Taylor (es fehlen Ableitung,
  Ableitungsregeln, Mittelwertsatz, Extrema, l’Hospital). Die neuen Seiten benutzen Zwischenwertsatz und
  Mittelwertsatz ohne Link.

## 4e. Mathe und Physik komplett (Auftrag des Nutzers vom 2026-12-01, 14:03)

Wörtlich: „schliessen wir erst die wissensdatenbank für physik und mathe komplett ab, dann würde ich spring boot und
type script machen […] aber das nur als ausblick, erst mathe und physik“ (Ausblick: Regel `code-chapter-outlook`).

| Nr. | Stück | Stand |
|---|---|---|
| 1 | Analysis 1: Differentialrechnung (Grundlagen vor Newton und Taylor), dann Reelle Zahlen, Folgen, Reihen, Stetigkeit, Elementare Funktionen, Funktionenfolgen | fertig 2026-12-01, 16:43 |
| 2 | Lineare Algebra 1: Algebraische Grundbegriffe, Lineare Gleichungssysteme, Matrizen, Skalarprodukt und Orthogonalität; Vektorräume und Lineare Abbildungen ergänzen | fertig 2026-12-01, 20:40 |
| 3 | Quantenmechanik: Anfänge (Welle und Teilchen, Wellenfunktion, Unschärfe, Potentialtopf, Tunneleffekt, Oszillator, Postulate) | fertig 2026-12-01, 21:46 |
| 4 | Atomphysik (neues Kapitel) | fertig 2026-12-01, 22:27 |
| 5 | Kern-, Teilchen- und Astrophysik (Kapitel angelegt 2026-12-01, id 70, Unterkapitel Kernphysik, Teilchenphysik, Astrophysik; Astrophysik auf Wunsch des Nutzers dazu) | fertig 2026-12-02, 13:35 (39 Seiten nach dem Plan im Arbeitsprotokoll 2026-12-02 08:08 plus „Interstellares Medium und Sternentstehung“: zwei Werkzeugseiten der Quantenmechanik, Werkzeuge und Messmethoden 6, Teilchenphysik 12, Kernphysik 11, Astrophysik 11) |
| 6 | Statistische Physik (neues Kapitel) | fertig 2026-12-02, 17:55 (Kapitel id 77, Platz 12 nach Molekülphysik; 13 Theorieseiten, zwei Übungsseiten) |
| 7 | Mechanik: starrer Körper und Kreisel, beschleunigte Bezugssysteme, Fluide | fertig 2026-12-02, 18:31 (acht Seiten; dazu vorher die beiden Feder-Seiten) |
| 8 | Wellen und Optik: Polarisation, Laser, optische Instrumente, Schall | fertig 2026-12-02, 19:10 (Polarisation schon um 15:16 vorgezogen; drei Theorieseiten und eine Übungsseite) |
| 9 | Physik/Grundlagen: Größen, Einheiten, Messen | fertig 2026-12-02, 19:48 (vier Theorieseiten und eine Übungsseite in `PHYSIK/GRUNDLAGEN`) |

Nur das jeweils nächste Stück wird genau geplant; die Seitentitel stehen im Arbeitsprotokoll.

**Stück 1 fertig (2026-12-01, 14:07 bis 16:43):** 34 neue Seiten, jede Theorieseite mit Figur und Regler und sechs
„Aufgaben zu dieser Seite“, je Unterkapitel eine Übungsseite (16 bis 24 Aufgaben).

- Differentialrechnung: „Die Ableitung“, „Ableitungsregeln“, „Mittelwertsatz der Differentialrechnung“,
  „Kurvendiskussion: Monotonie, Extrema, Krümmung“, „Die Regel von l’Hospital“, „Übungen: Differentialrechnung“
  (Newton-Verfahren und Taylor rücken auf 7 bis 10).
- Reelle Zahlen: „Körper- und Anordnungsaxiome“, „Betrag und Ungleichungen“, „Supremum und Vollständigkeit“,
  „Intervallschachtelung und Abzählbarkeit“, „Übungen: Reelle Zahlen“.
- Folgen: „Folgen und Grenzwerte“, „Rechnen mit Grenzwerten“, „Monotone Folgen und die Zahl e“, „Teilfolgen,
  Häufungspunkte und Cauchy-Folgen“, „Übungen: Folgen“.
- Reihen: „Reihen und Partialsummen“, „Konvergenzkriterien für Reihen“, „Absolute Konvergenz und Umordnung“,
  „Übungen: Reihen“ (keine eigene Seite zu Potenzreihen: Konvergenzradius steht auf „Taylorreihe“).
- Stetigkeit: „Grenzwerte von Funktionen“, „Stetige Funktionen“, „Zwischenwertsatz und Satz vom Maximum“,
  „Gleichmäßige Stetigkeit“, „Übungen: Stetigkeit“.
- Elementare Funktionen: „Exponentialfunktion und Logarithmus“, „Sinus, Kosinus und die Zahl π“, „Arkusfunktionen“,
  „Hyperbelfunktionen“, „Übungen: Elementare Funktionen“.
- Funktionenfolgen: „Punktweise und gleichmäßige Konvergenz“, „Vertauschen von Grenzwerten“, „Funktionenreihen und
  Potenzreihen“, „Übungen: Funktionenfolgen“.
- Nur einmal, sonst verlinkt: Bernoulli (Beweis bleibt auf „Vollständige Induktion“), Additionstheoreme und
  Euler-Formel („Polarform und Euler-Formel“), Konvergenzradius („Taylorreihe“), Folgen im Raum und der allgemeine
  Satz vom Maximum (Analysis 2). Nach jedem Unterkapitel ein Link-Durchlauf: 58 neue Links, davon 43 Sätze von Hand
  auf älteren Seiten, die diese Grundlagen schon benutzten (z. B. „Folgen und Kompaktheit“ verweist jetzt für
  Bolzano-Weierstraß auf Analysis 1, „Taylorreihe“ auf Quotienten- und Leibniz-Kriterium).

**Stück 2 fertig (2026-12-01, 17:35 bis 20:40):** 18 neue Seiten in Lineare Algebra 1, jede der 14 Theorieseiten mit Figur
und Regler und sechs „Aufgaben zu dieser Seite“, je neuem Unterkapitel eine Übungsseite (16 Aufgaben).

- Algebraische Grundbegriffe: „Gruppen“, „Ringe, Körper und Restklassen“, „Übungen: Algebraische Grundbegriffe“.
- Lineare Gleichungssysteme: „Lineare Gleichungssysteme und Gauß-Verfahren“, „Lösungsmengen und Rang“, „Übungen:
  Lineare Gleichungssysteme“.
- Matrizen: „Matrizen und Matrizenprodukt“, „Inverse Matrix“, „Übungen: Matrizen“.
- Ergänzt vor den vorhandenen Seiten: „Vektorräume und Unterräume“ (vor „Basis“), „Lineare Abbildungen und ihre
  Matrix“ und „Kern, Bild und Rang“ (vor „Basiswechsel bei linearen Abbildungen“), „Die Determinante“ (vor
  „Determinanten entwickeln“).
- Skalarprodukt und Orthogonalität: „Skalarprodukte und Normen“, „Orthonormalbasen und Gram-Schmidt“, „Orthogonale
  Projektion und Ausgleichsrechnung“, „Orthogonale Matrizen und Spektralsatz“, „Übungen: Skalarprodukt und
  Orthogonalität“.
- Nur einmal, sonst verlinkt: Skalarprodukt im Raum und Normen („Skalarprodukt“, „Norm und Metrik“ in den Grundlagen
  bzw. Analysis 2), Legendre-Polynome als Rechnung („Kugelflächenfunktionen“), Kriterium für Definitheit („Hesse-Matrix
  und Extrema“). Eine Seite zur Regression gab es nicht; die Ausgleichsgerade steht jetzt auf „Orthogonale Projektion
  und Ausgleichsrechnung“. Link-Durchläufe nach jedem Unterkapitel, zuletzt 14 Sätze von Hand auf älteren Seiten
  (Fourier, Hesse-Matrix, Normalmoden, Schrödinger-Gleichung, Messunsicherheit u. a.).
- Dazwischen auf Wunsch des Nutzers (17:18): Kapitel „Kern-, Teilchen- und Astrophysik“ mit „Radioaktivität“ und
  „Zerfallsketten und Altersbestimmung“ (Stück 5 vorgezogen).

**Stück 3 fertig (2026-12-01, 20:47 bis 21:46):** acht neue Seiten in Quantenmechanik vor und hinter der vorhandenen
„Schrödinger-Gleichung als Eigenwertgleichung“ (jetzt Platz 4; die übrigen alten Seiten auf 10 bis 17), jede
Theorieseite mit Figur und Regler und sechs Aufgaben.

- 1 „Photoeffekt und Compton-Effekt“, 2 „Materiewellen und Doppelspalt“, 3 „Wellenpakete und Unschärferelation“,
  5 „Der endliche Potentialtopf“, 6 „Potentialstufe und Tunneleffekt“, 7 „Der harmonische Oszillator“, 8 „Die
  Postulate der Quantenmechanik“, 9 „Übungen: Anfänge der Quantenmechanik“ (16 Aufgaben).
- Nur einmal, sonst verlinkt: Hohlraumstrahlung und Planck („Wärmestrahlung“, deshalb keine eigene Seite), Breiten
  von Signalen („Faltung und Delta-Distribution“), Doppelspalt-Formeln („Interferenz“), p = h/λ für Licht („Energie
  und Masse“), Normierung und unendlich hoher Topf („Schrödinger-Gleichung als Eigenwertgleichung“). Link-Durchlauf
  mit 17 Sätzen von Hand auf älteren Seiten (u. a. Wärmestrahlung, Interferenz, Radioaktivität mit dem Tunneleffekt
  des Alphateilchens, Phononen und Molekülschwingung mit dem Oszillator, Spin mit der Bornschen Regel).

**Stück 4 fertig (2026-12-01, 21:48 bis 22:27):** neues Kapitel `PHYSIK/ATOMPHYSIK` (id 74, Platz 10 zwischen
Quantenmechanik und Molekülphysik) mit sieben Seiten, jede Theorieseite mit Figur und Regler und sechs Aufgaben:
1 „Rutherford-Streuung und der Atomkern“, 2 „Spektrallinien und das Bohrsche Atommodell“, 3 „Der Franck-Hertz-Versuch“,
4 „Mehrelektronenatome und Periodensystem“, 5 „Röntgenstrahlung und das Moseley-Gesetz“, 6 „Übergänge, Lebensdauer
und Einstein-Koeffizienten“, 7 „Übungen: Atomphysik“ (16 Aufgaben). Nur verlinkt: Ablenkwinkel der Rutherford-Streuung
(„Zentralkräfte und Zweikörperproblem“), Pauli-Prinzip („Spin und Stern-Gerlach-Versuch“), exakte Energien des
Wasserstoffs, Feinstruktur, Zeeman. Link-Durchlauf mit 14 Sätzen von Hand; dabei auf „Wasserstoffatom“ die ungenaue
Aussage „2, 8 und 18 sind die Längen der Perioden“ berichtigt (Perioden 2, 8, 8, 18, … erst mit der Abschirmung).
Der Laser bleibt für Stück 8.

**Nachtrag Lineare Algebra 1 (Nachricht des Nutzers 2026-12-02, 06:36; fertig 07:57):** geprüft, was zu hermiteschen
Matrizen, Inverse, Matrizenrechnung allgemein, Bezug zur Physik und ko-/kontravariant schon da war. Die Inverse
(„Inverse Matrix“) und das Produkt waren da; es fehlten Adjungierte/selbstadjungiert, die gesammelten Rechenregeln,
die Physik-Brücke und Indexschreibweise samt Tensoren. Sieben neue Seiten, jede Theorieseite mit Figur und Regler und
sechs Aufgaben:

- Matrizen: 3 „Rechenregeln und Kniffe der Matrizenrechnung“ (Transponieren, Spur, Blockmatrizen, Woodbury,
  Neumann-Reihe, Kommutatoren, Matrixexponential), 4 „Wo Matrizen in der Physik vorkommen“ (Kopplungen, Normalmoden,
  Optik-Matrizen, Lorentz-Transformation, Zwei-Niveau-System); „Übungen: Matrizen“ rückt auf 5.
- Skalarprodukt und Orthogonalität: 5 „Adjungierte, hermitesche und unitäre Matrizen“ (selbstadjungiert, was das für
  Umformungen heißt, reelle Eigenwerte, Erhaltung der Norm); „Übungen“ rückt auf 6.
- Neues Unterkapitel „Indexschreibweise und Tensoren“ (id 75, letztes in Lineare Algebra 1): 1 „Summenkonvention,
  Kronecker-Delta und Levi-Civita-Symbol“, 2 „Dualbasis: ko- und kontravariante Komponenten“, 3 „Tensoren und ihr
  Verhalten beim Basiswechsel“, 4 „Übungen: Indexschreibweise und Tensoren“ (16 Aufgaben).
- Nur einmal, sonst verlinkt: Determinante und Inverse (vorhandene Seiten), Spektralsatz, Metrik der Relativität
  („Vierervektoren: Index oben, Index unten und die Metrik“, „Metrik und Abstand in der Raumzeit“), Trägheitstensor
  als Physik („Drehbewegung“), Spannungstensor („Spannung, Dehnung und Hookesches Gesetz“), Feldstärketensor und
  Krümmung (Relativität). Link-Durchlauf mit Sätzen von Hand auf 15 älteren Seiten; 296 Seiten, 49 Übungsseiten.

**Stück 5, erster Teil (2026-12-02, 08:08 bis 10:06):** Themenlisten von Heidelberg, Ulm, Marburg, BTU Cottbus und
Göttingen nur als Anregung gelesen; Teilchenphysik fehlte ganz. 16 neue Seiten, jede Theorieseite mit Figur und Regler
und sechs Aufgaben:

- Quantenmechanik (Werkzeuge): 15 „Addition von Drehimpulsen“ (Clebsch-Gordan, Triplett/Singulett, Erhaltung in
  Zerfällen), 18 „Zeitabhängige Störung und Fermis Goldene Regel“.
- Neues Unterkapitel „Werkzeuge und Messmethoden“ (id 76, erstes im Kapitel): 1 „Natürliche Einheiten und
  relativistische Kinematik“, 2 „Wirkungsquerschnitt, Zerfallsbreite und Resonanzen“ (Z-Resonanz zählt Neutrinos).
- Teilchenphysik: 1 „Der Teilchenzoo“, 2 „Erhaltungssätze: Ladung, Baryonen- und Leptonenzahl, Drehimpuls und Spin“
  (Spinerhaltung, Helizität, π → eν), 3 „Feynman-Diagramme“, 4 „Isospin“, 5 „Das Quarkmodell“, 6 „Parität,
  Ladungskonjugation und CP-Verletzung“, 7 „Übungen: Erhaltungssätze und Quarkmodell“, 8 „Starke Wechselwirkung“,
  9 „Schwache Wechselwirkung“, 10 „Neutrinos und Neutrinooszillation“, 11 „Elektroschwache Vereinigung und das
  Higgs-Boson“, 12 „Übungen: Wechselwirkungen und Standardmodell“.
- Nur verlinkt: Stöße und Paarbildung („Energie und Masse“), Linienbreite („Übergänge, Lebensdauer und
  Einstein-Koeffizienten“), Gesamtdrehimpuls j = ℓ ± ½ („Feinstruktur“), Pauli-Matrizen („Spin und
  Stern-Gerlach-Versuch“), Drehmatrizen und Unitarität (Lineare Algebra 1). Link-Durchlauf mit 18 Sätzen von Hand auf
  15 Seiten; 312 Seiten, 51 Übungsseiten. Offen in Stück 5: Werkzeuge 3–6, Kernphysik 4–11, Astrophysik 1–10.

**Stück 5, zweiter Teil (2026-12-02, 10:08 bis 11:29):** 12 neue Seiten, jede Theorieseite mit Figur und Regler und
sechs Aufgaben.

- Werkzeuge und Messmethoden: 3 „Wechselwirkung von Strahlung mit Materie“ (Bethe-Kurve), 4 „Teilchendetektoren“
  (Spuren im Magnetfeld), 5 „Teilchenbeschleuniger“ (Zyklotron-Spirale), 6 „Übungen: Werkzeuge und Messmethoden“.
- Kernphysik: 4 „Größe der Kerne, Formfaktoren und Kernmomente“, 5 „Kernmodelle: Fermigas und Schalenmodell“
  (Niveauschema mit zuschaltbarer Spin-Bahn-Kopplung), 6 „Alpha-, Beta- und Gammazerfall“ (Betaspektrum mit
  Fermi-Funktion), 7 „Kernreaktionen“ (Coulombwall), 8 „Kernspaltung und Reaktor“ (prompte und verzögerte Neutronen),
  9 „Kernfusion“ (Gamow-Fenster), 10 „Kernphysik in der Medizin: Strahlentherapie, PET und MRT“ (T1-Kontrast),
  11 „Übungen: Kernphysik“.
- „Kernaufbau“ nannte eine Seite „Kernspaltung und Kernfusion“; der Satz verweist jetzt auf die beiden getrennten
  Seiten. Link-Durchlauf mit 10 Sätzen von Hand; 324 Seiten, 53 Übungsseiten. Offen in Stück 5: Astrophysik 1–10.

**Stück 5, dritter Teil (2026-12-02, 11:31 bis 13:35):** Unterkapitel Astrophysik mit 11 Seiten, jede Theorieseite mit
Figur und Regler und sechs (Kosmische Strahlung: sieben) Aufgaben:

- 1 „Sterne beobachten: Helligkeit, Entfernung, Spektralklassen“, 2 „Sternaufbau: Gleichgewicht und Energietransport“,
  3 „Energiequellen der Sterne: pp-Kette und CNO-Zyklus“, 4 „Interstellares Medium und Sternentstehung“ (Jeans-Masse
  über der Dichte, Temperatur und Dichte per Regler), 5 „Sternentwicklung und Hertzsprung-Russell-Diagramm“,
  6 „Kompakte Objekte: Weiße Zwerge und Neutronensterne“, 7 „Supernovae und die Entstehung der Elemente“, 8 „Galaxien und
  Dunkle Materie“, 9 „Das frühe Universum: Nukleosynthese und Hintergrundstrahlung“ (Helium zählt Neutrinoarten),
  10 „Kosmische Strahlung und Astroteilchenphysik“ (Spektrum mit Zählraten, Schauerprofil nach Greisen; GZK, Fermi,
  Hillas, Gamma- und Neutrinoastronomie), 11 „Übungen: Astrophysik“ (16 Aufgaben).
- „Interstellares Medium und Sternentstehung“ stand nicht im Plan: Beim Prüfen für die Übungen fehlten Jeans-Masse,
  Freifallzeit, Protosterne, Braune Zwerge, Anfangsmassenfunktion und Staub überall. Als Rang 4 eingefügt; die
  folgenden Seiten sind nachgerückt.
- Nur verlinkt: Friedmann-Gleichungen, Schwarzschild, Gravitationswellen und Tests der ART (Relativität), Wärmestrahlung,
  Virialsatz und Zeitskalen („Sternaufbau …“), 21-cm-Linie („Addition von Drehimpulsen“), Kohlenmonoxid („Rotation und
  Schwingung von Molekülen“), Schauer und Tscherenkow-Licht („Wechselwirkung von Strahlung mit Materie“), Myonen und
  Zeitdilatation. Link-Durchlauf mit 22 Sätzen von Hand auf 21 älteren Seiten (u. a. Kosmologie → frühes Universum,
  Gravitationswellen → Kilonova und Gammablitz, Radiokarbon → kosmische Strahlung, Neutronensterne → Kompakte Objekte);
  335 Seiten, 54 Übungsseiten.

**Nachträge auf Wunsch des Nutzers (2026-12-02, 15:03 bis 16:07):** „brewster winkel hätte ich auch gerne erklärt
[…] auch feder aufgaben also die energie in einer gespannten feder oder wie man die eigenfrequenz berechnet bei einem
feder schwingpendel“ und auf meine Frage nach Exoplaneten „ja mach dazu auch eine seite“. Vorher geprüft: Der
Brewster-Winkel stand nur als Merksatz auf „Reflexion und Brechung“, Federenergie und Federpendel auf „Arbeit, Energie
und Leistung“ und „Schwingungen“ mit je einer Aufgabe. Neu, alle mit Figur und Regler:

- „Polarisation, Fresnel-Formeln und Brewster-Winkel“ (Wellen und Optik, Platz 4; aus Stück 8 vorgezogen): s und p,
  Fresnel-Formeln aus den Randbedingungen, Reflexionsgrade über dem Winkel, Herleitung des Brewster-Winkels mit dem
  Dipolbild, Brewster-Fenster, Doppelbrechung und λ/4-Platte. Malus bleibt auf „Elektromagnetische Wellen“.
- „Federn: Energie, Schaltungen und Federpendel“ (Mechanik, Platz 7; aus Stück 7 vorgezogen): Schraubenfeder, Arbeit
  zwischen zwei Dehnungen, Reihe und parallel, senkrechte Feder, v(x), Federmasse, zwei Körper; dazu „Übungen: Federn
  und Federpendel“ (Platz 10, 19 Aufgaben).
- „Exoplaneten: Nachweis und Eigenschaften“ (Astrophysik, Platz 5): Radialgeschwindigkeit, Transit mit Lichtkurve,
  weitere Methoden, Funde, Gleichgewichtstemperatur und habitable Zone.
- Link-Durchlauf mit neun Sätzen von Hand; 339 Seiten, 55 Übungsseiten.
- Reihenfolge danach (Nutzer: „baue erst die seiten fertig und dann die suche“): Stücke 6 bis 9, dann das Suchmodul.

**Stück 6 fertig (2026-12-02, 16:11 bis 17:55):** neues Kapitel `PHYSIK/STATISTISCHE_PHYSIK` (id 77, Platz 12 zwischen
Molekülphysik und Festkörperphysik), Themen nach der Gliederung „Statistische Physik“ (Theorie F) des KIT als Anregung.
Jede Theorieseite mit Figur und Regler und sechs Aufgaben:

- 1 „Mikrozustände, Makrozustände und Entropie“, 2 „Phasenraum und mikrokanonisches Ensemble“, 3 „Kanonisches
  Ensemble und Zustandssumme“, 4 „Zwei-Niveau-System, Paramagnet und Oszillator“, 5 „Großkanonisches Ensemble und
  chemisches Potential“, 6 „Quantenstatistik: Fermionen und Bosonen“, 7 „Das ideale Fermi-Gas“, 8 „Das ideale Bose-Gas
  und Bose-Einstein-Kondensation“, 9 „Photonen und Phononen“, 10 „Ising-Modell und Molekularfeld“, 11 „Phasenübergänge:
  Landau-Theorie und kritische Exponenten“, 12 „Fluktuationen, Brownsche Bewegung und Diffusion“, 13 „Entropie,
  Information und Irreversibilität“, 14 und 15 „Übungen: Statistische Physik 1“ und „… 2“ (je 16 Aufgaben).
- Nur einmal, sonst verlinkt: S = k ln Ω und Gleichverteilung (Thermodynamik), Fermi-Kugel, Fermi-Verteilung und
  Elektronen-Wärmekapazität („Freies Elektronengas“), Entartungsdruck und Chandrasekhar („Kompakte Objekte“), Weiss und
  Curie-Weiss („Magnetismus der Festkörper“), Planck und Stefan-Boltzmann („Wärmestrahlung“), Debye („Wärmekapazität
  fester Körper“), Wärmeleitungsgleichung („Fourier-Methoden für Differentialgleichungen“).
- Werte, die sich in der Figur nicht rechnen lassen, als Tabellen aus Python (μ des Fermi-Gases, C des Bose-Gases,
  Molekularfeld). Link-Durchlauf mit 13 Sätzen von Hand auf älteren Seiten. 354 Seiten, 57 Übungsseiten.

**Stück 7 fertig (2026-12-02, 17:57 bis 18:31):** acht neue Seiten im Kapitel `MECHANIK` (ohne Unterkapitel; Skripte
`seite_mk_*`, `seite_ueb_starr`, `seite_ueb_fluide`), jede Theorieseite mit Figur und Regler und sechs Aufgaben:
6 „Trägheitstensor und Hauptachsen“, 7 „Kreisel: Euler-Gleichungen, Präzession und Nutation“, 8 „Rotierende
Bezugssysteme: Zentrifugal- und Corioliskraft“, 12 „Ruhende Fluide: Druck, Auftrieb und Oberflächenspannung“,
13 „Strömungen: Kontinuität und Bernoulli“, 14 „Zähe Strömungen: Viskosität, Hagen-Poiseuille und Reynolds-Zahl“,
17 „Übungen: Starrer Körper und rotierende Bezugssysteme“, 18 „Übungen: Fluide“ (je 14 Aufgaben). Nur verlinkt:
Präzession als Merksatz („Drehbewegung“), Scheinkräfte als Formel („Die Newtonschen Gesetze“), Tensorformel („Tensoren
und ihr Verhalten beim Basiswechsel“), Stokes und Einstein („Fluktuationen, Brownsche Bewegung und Diffusion“).
Link-Durchlauf mit sechs Sätzen von Hand. 362 Seiten, 59 Übungsseiten.

**Stück 8 fertig (2026-12-02, 18:36 bis 19:10):** drei Theorieseiten und eine Übungsseite im Kapitel
`WELLEN_UND_OPTIK` (Skripte `seite_wo_akustik`, `seite_wo_instrumente`, `seite_wo_laser`, `seite_ueb_optik2`), jede
Theorieseite mit Figur und Regler: 3 „Akustik: Hören, Musik und Ultraschall“ (Zweiklang mit Cent), 7 „Optische
Instrumente: Linsensysteme, Kamera und Auflösung“ (zwei Linsen mit Strahlmatrizen), 10 „Der Laser“ (Verstärkungsprofil
mit Resonatormoden), 12 „Übungen: Polarisation, Laser, Instrumente und Akustik“ (16 Aufgaben). Die Polarisation stand
schon (vorgezogen um 15:16). Nur verlinkt: Schallgeschwindigkeit, Pegel, Doppler („Wellen: Grundbegriffe“), Saiten
und Pfeifen („Überlagerung und stehende Wellen“), Lupe, Mikroskop, Fernrohr („Linsen und optische Abbildung“),
Auflösungsgrenze („Beugung“), Einstein-Koeffizienten und Inversion („Übergänge, Lebensdauer und
Einstein-Koeffizienten“). Link-Durchlauf mit 22 Sätzen von Hand; zehn davon benennen lose Nennungen wie „die nächste
Seite“ auf älteren Seiten, die der Probelauf seit Stück 6 meldete. 366 Seiten, 60 Übungsseiten.

**Stück 9 fertig (2026-12-02, 19:15 bis 19:48):** fünf Seiten im Kapitel `PHYSIK/GRUNDLAGEN` (Skripte `seite_gl_si`,
`seite_gl_dimension`, `seite_gl_messgeraete`, `seite_gl_auswerten`, `seite_ueb_grundlagen`), jede Theorieseite mit Figur
und Regler und sechs Aufgaben: 1 „Physikalische Größen und das SI-Einheitensystem“ (Zehnerpotenzen von 10⁻¹⁵ bis
10²⁶ m mit Vorsatz und Beispielen), 2 „Dimensionsanalyse und Abschätzen“ (Quadrat-Würfel-Gesetz), 3 „Messgeräte:
Nonius, Messschraube und Auflösung“ (Messschieber zum Ablesen), 4 „Messdaten auswerten: Diagramme und Linearisieren“
(Planeten linear, doppelt-logarithmisch und als T² über a³), 5 „Übungen: Größen, Einheiten und Messen“ (16 Aufgaben);
„Bewegung“ steht jetzt auf Platz 6. Nur verlinkt: Messunsicherheit, Fehlerfortpflanzung und Ergebnis angeben
(„Messunsicherheit und Fehlerfortpflanzung“), Herleitung der Ausgleichsgeraden („Orthogonale Projektion und
Ausgleichsrechnung“), Gleichverteilung („Weitere Verteilungen“), Celsius und Kelvin („Temperatur, Wärme und ideales
Gas“), natürliche Einheiten. Link-Durchlauf mit zwölf Sätzen von Hand. 371 Seiten, 61 Übungsseiten. **Damit sind
alle neun Stücke fertig;** als Nächstes kommt das Suchmodul (Plan im Arbeitsprotokoll vom 2026-12-02 15:03).

**Nachtrag Gase (2026-12-02, 20:10 bis 20:27, Nutzer: „haben wir rumgerechne mit idealem gas? auch das mit f/2 nkt?
… je molekülform … vibration und rotation … dass es temperaturunabhängig war, wie viel energie in einem raum war …
auch van der waals zeug prüfen“):** Bestand war gut (ideales Gas, Gleichverteilung mit f = 3, 5, 6, κ, van der Waals
mit kritischem Punkt und Joule-Thomson; die Raumluft nur als Aufgabe). Neu: „Freiheitsgrade, Molekülform und Energie
eines Gases“ (`THERMODYNAMIK` Platz 3: 3N−5/3N−6, Messwerte CO₂, H₂O, CH₄, Cl₂, Figur C_V/R über lg T, U = f/2 pV im
Zimmer), in „Reale Gase und Phasenübergänge“ der Abschnitt „Die Anziehung kostet Energie“ (U = f/2 nRT − an²/V,
Überströmen ins Vakuum), „Übungen: Ideales Gas, Freiheitsgrade und reale Gase“ (Platz 10, 16 Aufgaben, mit Dalton).
373 Seiten, 62 Übungsseiten.

**Nachtrag Formelnamen und quadratische Gleichungen (2026-12-02, 21:12 bis 21:24):** Namen von Formeln als Schlagwort
auf der einführenden Seite (27 Seiten, 39 Namen). Neu „Binomische Formeln und quadratische Gleichungen“ (`MATHE/GRUNDLAGEN`
direkt, Platz 1: binomische Formeln, Mitternachtsformel mit Herleitung, pq-Formel, Diskriminante, Vieta, Auslöschung,
Figur Parabel mit Reglern a, b, c); vorher gab es die Mitternachtsformel nirgends. 374 Seiten.

## 4f. Informatik: Spring Boot (Plan, Nutzer 2026-12-02)

Ansage (2026-12-02, wörtlich): „wir machen eine wissensdatenbank informatik und starten mit spring“, danach: „speicher
den spring plan mal ab das machen wir morgen“. Grundlage ist die Ansage vom 2026-12-01 (Regel `code-chapter-outlook`):
an unserem eigenen Code erklären, wie wir mit Hooks arbeiten, wie ein Request bearbeitet wird, Controller, Service und
Repository, den SFTP-Verbindungsbroker, Tokens und Zugriffssteuerung, Tabellen aus Postgres im Speicher; dazu
Flussdiagramme. Beispiele immer aus dem echten Code, nie Zugangsdaten.

**Stand 2026-12-02, 21:36:**

- Editor: Element `CODE` (Sprache, Titel, Quelltext, gefärbt mit highlight.js 11.12.0) und Code im Satz mit Backticks
  gebaut (`docu/blockcontent.md`); Typprüfung und `npm run build` ohne Fehler, im Browser noch NICHT angesehen, nicht
  gepusht, nicht auf dem Pi. Keine vorhandene Seite enthält Backticks, am Bestand ändert sich nichts.
- Flussdiagramme vorerst als `FIGURE` (Kästen und Pfeile in JSXGraph, ein Regler läuft die Schritte ab); ein eigenes
  Element erst, wenn das nicht reicht.

**Nächstes Stück (Reihenfolge):**

1. `CODE` im Browser ansehen (lokale Vorschau, eine Probeseite mit Java, YAML und TypeScript), dann vormerken; Push
   macht der Nutzer; Bau auf dem Pi. Erst danach Seiten mit Code anlegen, sonst kann das alte Frontend sie nicht lesen.
2. Rubrik `INFORMATIK` („Informatik“, hinter Physik) und Kapitel `SPRING_BOOT` („Spring Boot“) mit `pi_gliederung.py`.
3. Erste Seite **„Der Weg eines Requests“**, am Beispiel der Suche `/wissen?q=…`: `useUrlTextParam` und
   `useCachedLoadedData` → `useKnowledgePage.searchPublishedKnowledgePages` → nginx → Spring Security (Filterkette,
   `/api/share/**` ohne Token) → `KnowledgePageShareController.searchPublishedKnowledgePages` →
   `KnowledgePageService` → `SolrSearchService` → Solr → JSON zurück → `KnowledgeSearchHitList`. Figur: Flussdiagramm
   mit Regler, je Schritt der Code-Ausschnitt aus der echten Datei.
4. Danach je eine Seite: „Controller, Service und Repository“ (unsere Schichtenregeln, `XController`,
   `XAdminController`, `XShareController`, `@PreAuthorize` an Services), „Konfiguration und Dependency Injection“
   (Konstruktor, `@Value`, `application.yaml`, keine Konstanten in Klassen).

**Danach als Richtung (wird erst geplant, wenn es dran ist):** Spring Security mit Login, TOTP und Rollen; JPA und
Hibernate mit loser Kopplung und Dirty Checking; Tabellen im Speicher (z. B. die Felddefinitionen im
`SolrFieldService`); der SFTP-Verbindungsbroker; Solr über die Felddefinitionen; Übungsseiten. Später ein Kapitel
TypeScript und React (Hooks, Komponenten, Navigation mit Zustand in der Adresse).

**Zweck der Informatik-Seiten (Nutzer 2026-12-03, 20:47; wörtlich im Arbeitsprotokoll und in der Regel
`code-chapter-outlook`):** in erster Linie sein Nachschlagewerk, das er an seinen Beispielen durchgehen kann; bei
Spring alles, was unser Backend braucht, und weitgehend, was die Arbeit braucht; Abläufe („Workflows“) sauber
erklärt; etwas allgemeiner als nur unser Backend, das Backend als Vorlage; Regeln und Richtlinien sollen dort stehen,
damit Claude sie liest (bei Unklarheit nachfragen, prüfen, ob die Regelseite reicht); zugleich Kontrolle, ob die
Umsetzung im Detail seinen Vorstellungen entspricht. Danach kommen Docker und TypeScript.

**Stand 2026-12-03, 20:54:** Statt mit „Der Weg eines Requests“ beginnt das Kapitel auf Wunsch des Nutzers mit den
Grundlagen (20:10): Unterkapitel `PROJEKT_UND_KONFIGURATION` („Projekt und Konfiguration“) mit drei Seiten, lokal
fertig und gemessen; seit 21:25 auf dem Pi (Rubrik id 78, Kapitel id 79, Unterkapitel id 80; ids der Seiten in
`setup.md`):

1. `MAVEN_UND_ABHAENGIGKEITEN` „Maven und die Abhängigkeiten unseres Backends“ (Figur: Starter und was sie
   nachziehen; dazu Gradle und `start.spring.io`).
2. `KONFIGURATION_MIT_APPLICATION_YAML` „Konfiguration mit der application.yaml“ (`@Value`, Platzhalter,
   `@ConfigurationProperties`, Profile mit „bei uns nicht“).
3. `UMGEBUNGSVARIABLEN_UND_ENV_DATEI` „Umgebungsvariablen und die .env-Datei“ (Figur: Rangfolge der Quellen).

Aussagen, die die Doku nicht eindeutig hergibt, sind mit den Jars von Spring Boot 4.1.2 geprüft (Arbeitsprotokoll
20:43). Funde für den Nutzer, einzeln zu melden: (1) Starter `spring-boot-starter-oauth2-resource-server` veraltet
(gemeldet 20:43; am 2026-12-03 umgestellt auf `spring-boot-starter-security-oauth2-resource-server` samt Test-Starter,
Abhängigkeitsliste verglichen, Seite 1 nachgezogen), (2) Spring Boot 4.1.2, neuere stabile Versionen genannt, (3) `.env` ohne
`[encoding=utf-8]` (zurzeit ohne Folgen, keine Umlaute darin), (4) kein `@ConfigurationProperties`.

Antworten des Nutzers (21:10): Themen aus der Arbeit nennt er später; „Workflows“ heißt Abläufe im Code UND
Arbeitsabläufe; die Wissensdatenbank wird das Regel- und Vorlagenwerk für alle künftigen gemeinsamen Projekte (Seite
ausführlich, im Speicher von Claude je Regel ein Satz mit Link). Die Kontrolle der Umsetzung (Funde melden) kommt
ERST nach dem ganzen Spring-Kapitel; Fund (1) hat er schon entschieden: auf den neuen Starter umstellen, sauber
benannt UND implementiert. Funde (2) bis (4) bleiben bis dahin liegen.

## 5. Offene Fragen

1. **Wie liegt der Inhalt im Solr-Dokument?** Gebaut am 2026-11-27 (Fassung 1): ein JSON-Objekt aus den Bausteinen
   des Demos, Terme als Baum (`solr-cores/KNOWLEDGE.md`, „Format des Inhalts“). Der Nutzer hat es noch nicht gesehen;
   nicht als Auswahl vorlegen, an der Seite besprechen.
2. **Namen im Kern:** erledigt (`KNOWLEDGE`, Feldnamen englisch, vom Nutzer bestätigt).
3. **Referenzen:** Welche? Eine Referenz ist bei uns automatisch ein Feld in JEDEM Kern (wie `wtf`); was nur im
   Wissenskern gilt (z. B. „gehört zu Kapitel“), wäre ein normales Feld dieses Kerns.
4. **Status:** erledigt (`DRAFT`, `PUBLISHED`, `DELETED`).
5. **Wie geschrieben wird:** über Admin-Endpunkte; Claude unter dem Konto des Nutzers. Offen: wie der Editor im Browser
   aussieht (noch nicht gebaut).
6. **Sicherung:** offen. Der Inhalt einer Seite liegt NUR in Solr. Den Export eines Kerns gibt es per Knopf
   (Solr-Manager), das Einspielen ist nicht gebaut. Bis dahin ist der Export das einzige Backup der Seiten.
7. **Dateien an Seiten:** entschieden am 2026-11-29 (Nutzer: „ich würde unsere python scripte die wir erstellen und
   hochladen nicht an eine anmeldung knüpfen. sprich die fileclass sollte auch anonym lesen dürfen“). Gebaut am selben
   Tag: An den Rechten einer FileClass kann „Alle, auch ohne Anmeldung“ lesen; eine Datei so einer FileClass, die für
   alle sichtbar ist, bekommt jeder Besucher über `/api/share/file-document/…` (`entities/FileClassAccessRole.md`,
   `konzept-lesezugriff.md` Abschnitt 4). Noch NICHT gebaut: die FileClass für Programme anlegen, der Upload-Weg aus
   dem Editor einer Seite (setzt die Sichtbarkeit „alle“), das Element „Datei“ im Inhalt, das Feld mit den Dateien im
   Dokument der Seite.
7. **Einstieg:** erledigt am 2026-11-27 (Kachel auf Startseite und Login-Seite, Abschnitt 3).
8. **Was steuert der Slider** in der späteren Bewegungsansicht: die Zeit entlang einer Bahn oder direkt die Koordinaten?
