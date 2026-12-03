# Arbeitsprotokoll

Woran Claude gerade arbeitet. Nach einem Absturz steht hier, wo es weitergeht. Der neueste Eintrag steht oben.

- Vor jedem Auftrag: Eintrag mit Uhrzeit, der Ansage des Nutzers und dem Plan.
- Nach jedem Schritt: Stand nachziehen (geänderte Dateien, was als Nächstes kommt).
- Fertiges bleibt als eine Zeile stehen. Einzelheiten stehen in `setup.md` (Bau auf dem Pi) und in den Konzepten.

## Bis einschließlich 2026-12-03: Unterbrechungen einplanen (Nutzer, 2026-11-27 09:12)

Der Nutzer ist auf einer Insel, auf der Strom und Internet öfter ausfallen, ohne Vorwarnung. Deshalb bis dahin:

- kleine Stücke, jedes für sich fertig (danach läuft die Typprüfung bzw. kompiliert das Backend);
- VOR jedem Stück hier eintragen, was jetzt kommt, NACH jedem Stück, was fertig ist und was als Nächstes kommt;
- zu Beginn einer Sitzung zuerst nachsehen, ob der oberste Eintrag einen angefangenen Schritt nennt, und den Stand an
  Dateien und Git belegen;
- auf dem Pi nur Schritte, die für sich stehen (Bau abgekoppelt, erst bauen, dann starten).

Nach dem 2026-12-03 diesen Abschnitt löschen (ebenso die Regel `interruptions-until-2026-12-03`).

## Reihenfolge der nächsten Arbeiten (Nutzer, 2026-11-11 14:20)

1. Markt (Shop) bauen.
2. Rechte der FileClass updaten (`WRITER` wird „darf hochladen“, dazu „Metadaten bearbeiten“).
3. Danach den Dateizugriff besprechen, an echten Datensätzen und konkreten Fällen; dann wird noch einmal umgebaut.
4. Die Suche kommt nach dem Markt (`konzept-file-kern.md`, Abschnitt 14).

## 2026-12-03 21:10 – Nachricht: Zweck bestätigt, Kontrolle erst nach dem Kapitel; oauth2-Starter auf den neuen umstellen

- Ansage (wörtlich): „ja notiere 1-4 mal so, allerdings 4. erst nachdem wir das komplette spring kapitel
  abgeschlossen haben! vorher nichts prüfen. zu deinen rückfragen. 1. das sage ich dir dann, das ist nur für dich zum
  wissen, dass noch "mehr" an themen kommen wird. 2. ich meine beides, das hängt ja auch zwangsläufig zusammen. 3. ja
  meine idee ist ja dass wir hier in diesem regelwerk das so formulieren können und "vorlagen" hinterlegen können,
  dass wir in jedem projekt das wir in zukunft zusammen auf die beine stellen werden, unsere wissensdatenbank als
  regel und vorlagen werk hernehemen können. 4. ja du kannst das umbenennen, allerdings hoffe ich auch dass es dann
  nicht nur oberflächlich umbenannt ist, sondern sauber niedergeschrieben und auch implementiert ist! eben DAS NEUE!
  also so benannt UND AUCH SO IMPLEMENTIERT!“
- Deutung: Punkte 1 bis 3 gelten ab jetzt; Punkt 4 (Kontrolle der Umsetzung, Abweichungen melden) erst nach dem
  ganzen Spring-Kapitel, vorher keine Prüfung. Themen der Arbeit kommen später vom Nutzer. Workflows = Abläufe im Code
  UND Arbeitsabläufe. Wissensdatenbank = Regel- und Vorlagenwerk für alle künftigen gemeinsamen Projekte; Regelseite
  ausführlich, im Speicher je Regel ein Satz mit Link, vor der Arbeit vergleichen. Starter umstellen, und zwar ganz:
  neuer Name, neue Module, Code und Doku passend.
- Plan: (a) Regel nachziehen; (b) alten und neuen Starter vergleichen (POMs, Abhängigkeitsbaum), Code auf alte
  Klassen und Schlüssel durchsuchen, Migrationshinweise von Spring lesen; (c) `pom.xml` umstellen, bauen, Baum
  vergleichen; (d) Doku und Seite 1 nachziehen; (e) vormerken, Push durch den Nutzer, auf dem Pi prüfen (Anmeldung).
- (a) Regeln nachgezogen: `code-chapter-outlook` (Punkte 1 bis 3 gelten, Kontrolle erst nach dem Spring-Kapitel,
  Antworten 1 bis 3, Regel- und Vorlagenwerk), `memory-location` (Regelseiten = ausführliche Fassung), `MEMORY.md`.
- Dazwischen Nachricht des Nutzers (21:12, wörtlich): „und noch eine info, gerade habe ich in git gepusht! ich möchte
  nun auch das neue kapitel in der wissensdatenbank auf der pi-webseite sehen! da ist bis jetzt nu mathe und physik“.
  Push geprüft: `35678c8` und `0448cd5` enthalten Element `CODE`, Theme und Doku. Starter-Umstellung zurückgestellt.
- Bau nur `frontend` auf dem Pi (Einzelheiten in `setup.md`), neues Werkzeug `pi-bau/gebieter-start.sh`. Gliederung
  INFORMATIK (78) / SPRING_BOOT (79) / PROJEKT_UND_KONFIGURATION (80). `anlegen.sh`: Sperre „ohne Zeilen“ gilt nur
  noch für Seiten mit Gleichungen. Drei Seiten angelegt (21:17, 21:22, 21:25), je abgemeldet 204, von außen geprüft
  (beim ersten Mal fand der Firefox den Namen nicht, zweiter Versuch gut). 377 Seiten. Suche findet sie.
- (b) Verglichen: Der alte und der neue Starter ziehen dieselben drei Module nach (`spring-boot-starter`,
  `spring-boot-starter-security`, `spring-boot-security-oauth2-resource-server`; POMs aus `~/.m2` und von Maven
  Central). Migrationsleitfaden Spring Boot 4.0 (GitHub-Wiki, nur gelesen): alte Namen veraltet, „Each starter has a
  test starter companion“. Unser Code nutzt nur Klassen von Spring Security (`JwtDecoder`/`JwtEncoder` mit Nimbus,
  `BearerTokenResolver`, `JwtAuthenticationConverter`), keine Boot-Autokonfiguration, keine Schlüssel
  `spring.security.oauth2.*`, keine Ausschlüsse; Übersetzen mit Warnungen zu veralteten Schnittstellen: keine.
- (c) `pom.xml`: `spring-boot-starter-security-oauth2-resource-server` (Kommentar mit altem Namen und Grund) und
  Test-Starter `spring-boot-starter-security-oauth2-resource-server-test` (Scope `test`). Abhängigkeitsliste vorher
  232, nachher 236: zur Laufzeit nur der Starter getauscht, für Tests `spring-security-test` und zwei Starter dazu.
  `./mvnw clean package -DskipTests` ohne Warnungen, Jar enthält dieselben Security-Bibliotheken. Test
  `contextLoads` NICHT laufen lassen (bräuchte Postgres, Solr, SFTP des Pi); die echte Probe ist die Anmeldung auf dem
  Pi nach dem Bau.
- (d) Regel `security-concept` (Pakete: neuer Name, Test-Starter, Grund), Konzept 4f, Seite 1 (Figur, Erklärung mit
  altem Namen, 16 Abhängigkeiten, Test-Starter mit Code) nachgezogen und lokal gemessen; Seite 1 kommt erst nach dem
  Bau des Backends auf den Pi, damit Seite und Code übereinstimmen.
- **Angefangen 21:40: (e) Push des Nutzers abwarten, dann Backend auf dem Pi bauen, Anmeldung prüfen, Seite 1 auf dem Pi ändern.**

## 2026-12-03 20:47 – Nachricht: Zweck der Informatik-Seiten (für den Nutzer, Regeln für Claude, Kontrolle)

- Ansage (wörtlich): „also nur zum klarstellen, das ganze wissensdatenbank ding, ist in erster linie für mich, sprich
  dass ich sämtliche dinge dann so ferteinert notieren kann, dass ich die anhand meiner beispiele durchgehen kann und
  dann "hoffentlich" wieder verstehe. darum würde ich bei spring nun alles zusammenfassen, was für unser aktuelles
  bakcend und auch weitgehend das für die arbeit relevant ist. sprich irgendwelche workflows und sonstiges will ich da
  vor allem sauber und erklärend darstellen. ziel ist es auch dann, dass du darauf zugreigen kannst wenn da regel und
  guidelines aller arten hinterlegt sind. sprich wenn ich mit dir über ein thema rede und etwas unklar sein sollte dann
  stell rückfragen und überprüfe bei den dingen, ob du anhand der regelseite auch weisst was zu tun ist, denn gerade
  jetzt bei spring und danach docker und typescript, ist das zum einen für mich zum anderen stelle ich mir schoin vor,
  dass wir da regeln festhalten die für dich allgemein gültig sind. sprich ich will nicht NUR unser backend erklähren
  sondern schon einen tick allgmeiner, aber dieses backend dient als sehr gute vorlage. zusätzlich könen wir das als
  kontrolle machen, also ob das was du im detail implementiert hast auch so ist wie ich es mir vorgestellt habe, denn
  im detail habe ich das noch nicht kontrolliert“
- Deutung: Informatik-Seiten (Spring, danach Docker, TypeScript) sind (1) sein Nachschlagewerk an seinen Beispielen,
  (2) etwas allgemeiner als nur unser Backend, das Backend als Vorlage, dazu, was für die Arbeit wichtig ist,
  (3) Ort für Regeln und Richtlinien, die ich lese; bei Unklarheit frage ich nach und prüfe, ob die Regelseite reicht,
  (4) Kontrolle: Abweichungen des Codes von seinen Vorstellungen fallen beim Schreiben auf und werden einzeln gemeldet.
- Plan: Regel `code-chapter-outlook` und Konzept 4f nachziehen; die drei Seiten von Kapitel 1 um Allgemeines ergänzen,
  das wir nicht nutzen, das aber üblich ist (Profile, Gradle); offen fragen: Themen der Arbeit, was „Workflows“ heißt,
  wo eine Regel verbindlich steht (Regelseite oder Speicher).
- Regel `code-chapter-outlook` (Zweck, Kontrolle, offene Frage zur verbindlichen Regel; Zeile in `MEMORY.md`) und
  Konzept 4f (Zweck, Stand Kapitel 1, Funde, offene Fragen) nachgezogen.
- „Einen Tick allgemeiner“ auf Kapitel 1 angewandt: Seite 1 Box „Anderswo: Gradle und neue Projekte“ (Gradle, Scopes
  dort, `bootRun`/`bootJar`, `start.spring.io`); Seite 2 Box „Profile: Werte je Umgebung“ (`application-prod.yaml`,
  `spring.profiles.active`, `---` mit `on-profile`, `@Profile`, „bei uns nicht“, `NETWORK_PROFILE` ist keins) und
  Aufgabe 5; in Aufgabe 2 eine abgeleitete „Regel“ zu Vorgaben als Beobachtung umgeschrieben (alle 12 Platzhalter mit
  Vorgabe sind Werte, die fehlen dürfen; `TOTP_ENCRYPTION_KEY` laut Kommentar: ohne ihn geht nur das Einrichten
  nicht). Seiten 1 und 2 neu gemessen: nichts verkleinert. Werkzeuge gespiegelt.
- **Erledigt bzw. ersetzt: 20:54: Antworten des Nutzers abwarten (Themen der Arbeit, „Workflows“, wo Regeln verbindlich stehen, oauth2-Starter) und seinen Push.**

## 2026-12-03 20:10 – Nachricht: Spring, erstes Kapitel (Abhängigkeiten, application.yaml, .env)

- Ansage (wörtlich): „so ich würde in spring gerne basic anfangen. also erst mal mit welche dependencies nutzen wir,
  dann wie nutzen wir die application yml und wie binden wir eine env datei ein. zweites kapitel dann wie sieht ein
  controller aus etc das machen wir aber später. für die ganze spring geschichte gild: schau alles auf der jeweiligen
  doku von spring nach aber kopiere es nicht, sondern schreibe es mit eigenen worten, ich will auch die code beispiele
  drin haben, aber teilweise dann vereinfacht dass sie für mich verständlciher uznd vor allem konkreter sind, das
  klären wir aber dann im detail, mach erst mal 1.“
- Deutung: Rubrik Informatik, Kapitel „Spring Boot“, erstes Unterkapitel „Abhängigkeiten und Konfiguration“ mit drei
  Seiten: (1) Maven und die Abhängigkeiten unseres Backends (`pom.xml`), (2) Konfiguration mit der `application.yaml`,
  (3) Umgebungsvariablen und die `.env`-Datei. Zweites Unterkapitel (Controller …) später. Regel für alle Spring-Seiten:
  in der offiziellen Spring-Doku nachlesen, NICHT abschreiben, mit eigenen Worten; Code-Beispiele aus unserem Projekt,
  teils vereinfacht und konkreter; nie Zugangsdaten (Beispielwerte statt echter).
- Plan: (a) Element `CODE` in der lokalen Vorschau ansehen; (b) `pom.xml`, `application.yaml`, `compose.yaml`,
  `backend/start.sh` lesen; (c) Spring-Doku nachlesen (per `curl`, nur lesen); (d) drei Seiten schreiben, lokal
  ansehen; (e) Push durch den Nutzer (Element `CODE`), Bau auf dem Pi; (f) Rubrik, Kapitel, Unterkapitel, Seiten anlegen.
- Scratchpad war nach einem Neustart leer: Werkzeuge aus `~/.local/share/gebieter9k-werkzeuge` zurückgeholt,
  Gliederung, Feldnamen und Seitenliste (374) frisch vom Pi geladen.
- (a) Element `CODE` in der lokalen Vorschau angesehen (Probeseite nur im Scratchpad): Java, YAML, Shell gefärbt,
  Titel mit Dateipfad, Sprache rechts, Code im Satz mit Backticks; berichtigt: Tab-Breite 4 (`base.css`), Schlüssel in
  YAML/JSON Bordeaux statt grün (Theme). Bau ohne Fehler, vorgemerkt. Push durch den Nutzer möglich.
- `vormerken.sh` meldete 2 Treffer aus Kommentarzeilen der `.env` in meinem Protokolleintrag; per Hash geprüft (Werte
  nie ausgegeben): es sind die Dateinamen `backend/start.sh` und `compose.yaml`, kein Geheimnis.
- (b) gelesen: `pom.xml` (Parent `spring-boot-starter-parent` 4.1.2, Java 25, Starter data-jpa, webmvc, mail,
  oauth2-resource-server, Treiber postgresql (runtime), spring-security-crypto, dazu jsch, tika, solrj, imageio-jpeg,
  jsoup mit eigener Version; Test-Starter), `compose.yaml` (Dienst backend: `environment` mit NETWORK_PROFILE=DOCKER und
  Hosts, `.env` als Datei nach `/.env`), `Dockerfile` (WORKDIR /app), `start.sh` (erkennt NETWORK_PROFILE am Host-Key),
  Kopf der `application.yaml` (`spring.config.import: optional:file:../.env[.properties]`, Platzhalter mit
  Vorgabe, verschachtelt). `.env.example` liegt im Repo (Schlüssel ohne echte Werte).
- (c) Spring-Doku gelesen (docs.spring.io, per curl nur lesend, als Text im Scratchpad `doku-spring/`): externe
  Konfiguration (Reihenfolge der Quellen, `spring.config.import` mit `optional:` und Endungs-Hinweis `[.properties]`,
  Kodierung ISO-8859-1 als Vorgabe, Platzhalter mit Vorgabe, YAML → flache Schlüssel, lockere Bindung, Namen von
  Umgebungsvariablen, Maps mit `[…]`, `@Value` gegen `@ConfigurationProperties`), Build-Systeme (verwaltete Versionen,
  Starter), Maven-Plugin (was der Parent mitbringt). Funde: (1) Doku nennt 4.1.3 und 4.2.0 stabil, wir haben 4.1.2;
  (2) `spring-boot-starter-oauth2-resource-server` ist veraltet zugunsten `spring-boot-starter-security-oauth2-resource-server`;
  (3) `.env` wird als Properties ohne `[encoding=utf-8]` gelesen (Umlaute in Werten würden falsch gelesen). Im Code
  nichts geändert. Bei uns: 287 `@Value` in 51 Dateien, kein `@ConfigurationProperties`. Starter-POMs aus `~/.m2`
  gelesen (webmvc → starter, jackson, tomcat, http-converter, webmvc; starter → logging, autoconfigure, snakeyaml).
- (d) Seite 1 „Maven und die Abhängigkeiten unseres Backends“ (`seite_sp_abhaengigkeiten.py`, MAVEN_UND_ABHAENGIGKEITEN,
  INFORMATIK/SPRING_BOOT/PROJEKT_UND_KONFIGURATION) geschrieben: Maven, Wrapper, Parent mit Versionsliste, vier
  Starter mit Figur (Regler wählt Starter, rechts was er nachzieht, aus den POMs in `~/.m2`), Bibliotheken mit eigener
  Version, Exclusion, Scopes, 4 Aufgaben; Versionen als Code statt Formel. Lokal gemessen: nichts verkleinert, Figur
  gezeichnet. Werkzeuge: `pruefung/` mit `jsxgraphcore.js` aus der dauerhaften Kopie bzw. aus `node_modules`
  ergänzt; `vorschau.sh` nimmt jetzt `SECTIONS=` (lokale Gliederung mit Informatik). Theme: Farbe für XML-Tags.
- (d) Seite 2 „Konfiguration mit der application.yaml“ (`seite_sp_yaml.py`, KONFIGURATION_MIT_APPLICATION_YAML)
  geschrieben: YAML in Kürze, flache Schlüssel, `spring.*` gegen `gebiter.*`, `@Value` im Konstruktor mit Umwandlung
  (`int`, `Duration`, `List<String>`, `boolean` aus `gebiter.tika.ocr-enabled`), Platzhalter mit und ohne Vorgabe,
  kebab-case, Namen mit Punkten in `"[…]"`, `@ConfigurationProperties` als Alternative, 4 Aufgaben. Alle Schlüssel
  gegen unsere `application.yaml` geprüft. Lokal gemessen (1300/1000/760): nichts verkleinert, Code-Blöcke angesehen.
- (d) Seite 3 „Umgebungsvariablen und die .env-Datei“ (`seite_sp_env.py`, UMGEBUNGSVARIABLEN_UND_ENV_DATEI)
  geschrieben: `.env` mit Beispielwerten (keine echte IP, kein echter DB-Name), `spring.config.import` (`file:`,
  `optional:`, `[.properties]` = Kurzform von `[extension=.properties]`), Rangfolge mit Figur (zwei Regler:
  Umgebungsvariable und `.env`-Eintrag für `SMTP_PORT`, markiert die gewinnende Quelle), leere Werte, Container
  (`WORKDIR /app` → `/.env`, `environment` schlägt `.env`, `GEBITER_COOKIE_SECURE`), `NETWORK_PROFILE` mit `start.sh`
  (vereinfacht), Fallen beim Schreiben der `.env`, `.env.example`, 4 Aufgaben. In Figuren `&#95;` statt `_` (sonst
  Tiefstellung). Seite 2 ergänzt: fehlender Platzhalter bei `spring.*` gegen `@Value`.
- Mit den Jars von Spring Boot 4.1.2 geprüft (Scratchpad `versuch-env/`, Kopie in der dauerhaften Werkzeugkopie):
  `GEBITER_COOKIE_SECURE` wirkt nur als echte Umgebungsvariable, nicht aus der `.env`; Anführungszeichen bleiben im
  Wert, ein Backslash fällt weg, `Grüße` wird ohne `encoding` zu `GrÃ¼Ãe`; ein leerer Wert verhindert die Vorgabe;
  ein unauflösbarer Platzhalter bleibt bei `spring.*` als Text stehen, `@Value` bricht ab. Unsere `.env` gezählt (nur
  Zahlen): 28 Wertzeilen, keine mit Umlaut, Backslash oder Anführungszeichen.
- Alle drei Seiten lokal gemessen (1300/1000/760): nichts verkleinert, beide Figuren gezeichnet, alle Verweise
  verlinkt. Werkzeuge in `~/.local/share/gebieter9k-werkzeuge` gespiegelt.
- **Offen seit 20:43: Push des Elements `CODE` durch den Nutzer abwarten (vorgemerkt), dann Bau auf dem Pi, Gliederung, drei Seiten anlegen.**

## 2026-12-02 20:10 – Nachricht: ideales Gas, Freiheitsgrade, Energie im Raum, van der Waals; dann Suchmodul bauen

- Ansage (wörtlich): „haben wir rumgerechne mit idealem gas? auch das mit f/2 nkt? also die freiheitsgrade, und je
  molekülform habe ich ja unterschiedliche freiheitsgrade. also vibration und rotation. ich kann mich da auch an eine
  rechnung erinnern, dss es temperaur unabhängig war, wie viel energie in einem raum war, spndern nur abhängig vom
  luftdruck, prüfe mal ob wir das haben wenn nein dann nachreichen, auch van der waals zeug prüfen, und dann direkt
  bitte das suchmodul bauen und gegebenenfalls den solr wissenskern erweitern, so dass die suche vernünftig geht, das
  müssten wir ja einmal autocpoy in ein edg n gram für die wichtigen worte oder dann ein lowercase und exakt word match
  reicht für die normalen worte. git ist gepusht“
- Meine Deutung: (a) Bestand prüfen: Rechnen mit dem idealen Gas, U = f/2 nkT, Freiheitsgrade je Molekülform
  (Translation, Rotation, Schwingung, Einfrieren), Energie der Luft in einem Raum = f/2 · p · V (bei festem Druck
  unabhängig von der Temperatur), van der Waals; Fehlendes als Seite oder Abschnitt nachreichen. (b) Dann das
  Suchmodul auf den Pi bringen (Push ist da): Felder im Solr-Manager, Backend und Frontend bauen, Seiten speichern,
  prüfen. „Edge-N-Gram für die wichtigen Wörter“ = Titel (schon `text_edge`) und Schlagwörter (Ngram-Zwilling);
  normale Wörter im Text über `text_suche` (klein geschrieben, ganze Wörter samt Wortstamm).
- 20:13 Bestand: ideales Gas (pV = nRT mit Figur und Aufgaben, „Temperatur, Wärme und ideales Gas“), Druck aus Stößen,
  Maxwell, U = f/2 nRT und C_V = f/2 R mit f = 3, 5, 6 und „Schwingung friert ein“ („Kinetische Gastheorie“ e1, e2),
  κ = (f+2)/f („Erster Hauptsatz …“ c1), Θ_rot/Θ_vib („Rotation und Schwingung von Molekülen“ c1), van der Waals mit
  kritischem Punkt, reduzierter Form, Figur, Joule-Thomson und Inversionstemperatur („Reale Gase …“), Energie der
  Raumluft NUR als Aufgabe 6 in „Übungen: Thermodynamik“ (12,5 MJ, temperaturunabhängig). Es fehlen: Freiheitsgrade
  je Molekülform (linear, gewinkelt, 3N−5/3N−6 Schwingungen, CO₂, H₂O, CH₄), C_V(T) mit Einfrieren als Figur, die
  Raumenergie als Erklärung, innere Energie des Van-der-Waals-Gases und Ausdehnung ins Vakuum, Partialdrücke.
  Plan: (A) neue Seite „Freiheitsgrade, Molekülform und Energie eines Gases“ (`seite_th_freiheitsgrade.py`,
  `THERMODYNAMIK` Platz 3, Figur C_V/R über lg T für H₂, N₂, Cl₂, CO₂, H₂O; Modell in Python gegen Messwerte geprüft:
  CO₂ 28,7/28,8, H₂O 25,2/25,3, CH₄ 27,3/27,4, Cl₂ 25,5/25,6 J/(mol K)); (B) „Reale Gase …“ um „Die Anziehung kostet
  Energie“ (U = f/2 nRT − an²/V, Überströmen ins Vakuum, N₂ 1 → 2 L: −3,3 K) mit `pi_pflege`; (C) „Übungen: Ideales
  Gas, Freiheitsgrade und reale Gase“ (16 Aufgaben, hinter „Reale Gase …“). Danach Link-Durchlauf, dann das Suchmodul.
- 20:17 „Freiheitsgrade, Molekülform und Energie eines Gases“ (`seite_th_freiheitsgrade.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): `FREIHEITSGRADE_UND_ENERGIE_DER_GASE`, 3 Gleichungen (f1, f2, u1), Platz 3 in `THERMODYNAMIK`.
  Figur C_V/R über lg T (Gas und Temperatur per Regler; Rotator-Tabelle aus Python, Einstein-Funktion je Schwingung);
  CO₂ bei 295 K 3,44 R, H₂ zeigt alle drei Stufen. Energie der Raumluft U = f/2 pV (Emden 1938). Gemessen: nichts
  verkleinert. 372 Seiten.
- 20:18 „Reale Gase und Phasenübergänge“ mit `pi_pflege.py` ergänzt (eine Anmeldung, abgemeldet 204): Abschnitt „Die
  Anziehung kostet Energie“ mit w4 (U = f/2 nRT − an²/V) und w5 (Abkühlung beim Überströmen ins Vakuum, N₂ 1 → 2 L:
  −3,3 K), Abgrenzung zu Joule-Thomson; 7 statt 5 Gleichungen, gemessen nichts verkleinert.
- 20:21 „Übungen: Ideales Gas, Freiheitsgrade und reale Gase“ (`seite_ueb_gase.py`) auf dem Pi: `UEBUNGEN_IDEALES_GAS_UND_REALE_GASE`,
  Platz 10, `EXERCISE`, 16 Aufgaben (Dalton als Gleichung), gemessen nichts verkleinert. Link-Durchlauf 9 um 20:27: 5
  Sätze von Hand → 5 Links (Kinetische Gastheorie, Übungen Thermodynamik Aufgabe 6, Rotation und Schwingung, Erster
  Hauptsatz, Wellen: Grundbegriffe), zurückgelesen gleich; `pi_vergleich` 8 von 8, zweiter Probelauf 0; 301
  Handverweise; Werkzeuge gespiegelt. Doku: Konzept (Absatz „Nachtrag Gase“), `setup.md` (IDs). **Nachtrag Gase fertig.**
  373 Seiten, 62 Übungsseiten.
- 20:30 Solr-Manager (eine Anmeldung, abgemeldet 204): `searchText` angelegt (id 64), `tags` mit Ngram-Zwilling;
  Abgleich 26 Felder in Solr. 20:31 bis 20:32 Bau (`83f50ff`): Backend 29 s, Frontend 8 s, Start 18,1 s, 0 ERROR,
  0 WARN; Hilfsdateien auf dem Pi gelöscht. Endpunkt ohne Anmeldung geprüft (Treffer ohne `content`/`searchText`,
  leer → 400).
- 20:33 bis 20:50 alle Seiten einmal gespeichert: Lauf 1 brach an meiner eigenen Grenze (590 s) ab, 236 Seiten, ohne
  Abmelden (die Sitzung läuft von selbst ab); Lauf 2 mit Zeitbudget 137 Seiten, 0 Fehler, abgemeldet; Solr: 373 von
  373 mit `searchText`. `lastChangedAt` aller Seiten ist dadurch neu; die alten Werte gesichert
  (`~/.local/share/gebieter9k-werkzeuge/pi/vor-suchtext-alle-seiten.json`). Suchproben (Brewster, Energie Raum
  Luftdruck, Nonius, van der Waals, Schrödinger, Eigenwert, Brew, Laserkühlung, Freiheitsgrad) und `/wissen?q=…` im
  Firefox ohne Fenster: passt. Doku: `KNOWLEDGE.md` (Zeile 22, Ngram der Schlagwörter, Getestet), `setup.md`, Regel.
  **Suchmodul auf dem Pi.**
- 20:58 Bericht an den Nutzer geschickt, aber auf Englisch (ebenso mehrere Zwischenmeldungen). Nutzer: „wir reden deutsch
  du vollidiot“. Regel `always-german` angelegt; Bericht auf Deutsch neu gegeben.
- 21:00 Nutzer: „1 verstehe ich nicht zu 2. ja prüfe die schlagworte ob da sämtliche schlagworte vorhanden sind, das
  solltest du ja hinbekommen“. Deutung: (1) mit einem Beispiel aus der Trefferliste neu erklären, dann ja/nein
  abwarten; (2) für jede Seite prüfen, ob ihre wichtigen Begriffe (fett gesetzte Begriffe, Namen, Titelwörter) als
  Schlagwort dastehen, Fehlendes ergänzen, Schreibweisen vereinheitlichen. Plan: Liste aller Seiten mit Schlagworten
  laden, Kandidaten aus dem Inhalt ziehen, ansehen, ergänzen über eine zentrale Liste, die `write_page` einmischt (so
  bleiben Skripte und Pi gleich), auf dem Pi nur das Feld `tags` ändern.
- Schlagworte: Bestand 373 Seiten, je 2 bis 20 (Mittel 9), alle klein; Varianten „van der waals/van-der-waals“,
  „fermigas/fermi-gas“. Fett gesetzte Begriffe ohne Schlagwort: 2118, nach strengem Filter 1204; von Hand je Kapitel
  ausgewählt (nur Fachbegriffe und Namen, Grundform) und um Synonyme ergänzt: `tools/zusatz_schlagworte.json`, 206
  Seiten, 528 Einträge; `seiten_helfer.write_page` mischt sie ein (`merged_tags`, keine Dubletten in anderer
  Schreibweise). 193 Skripte neu erzeugt, 14 frühe Seiten ohne Skript aus den Pi-Schlagworten. 21:05 bis 21:09 auf dem
  Pi nur das Feld `tags` geändert (eine Anmeldung, abgemeldet 204): 200 Seiten, 488 Schlagworte netto dazu, 0 Fehler,
  zurückgelesen 200 von 200 gleich. Suchprobe: Brechungsindex, Atommüll, Zwillingsparadoxon, Boyle-Mariotte,
  Faradayscher Käfig, Transitmethode treffen die richtige Seite. Alter Stand gesichert
  (`~/.local/share/gebieter9k-werkzeuge/pi/vor-schlagworten-seiten-mit-tags.json`), Werkzeuge gespiegelt, Doku
  `KNOWLEDGE.md`. **Schlagworte fertig.**
- 21:12 Nutzer zu Frage 1: „nein weder noch, bleib bei wörtern und einheiten. also wenn die formel einen namen hat wie
  mitternachtsformel oder gasgleichung nimm das als suche“. Deutung: Formeln nicht als Text in die Suche; gesucht wird
  über Wörter. Hat eine Formel einen Namen, muss die Seite über diesen Namen gefunden werden (als Schlagwort, auch
  gängige andere Namen wie abc-Formel, pq-Formel). Plan: alle Gleichungen mit dem Text davor durchgehen, Namen
  (…formel, …gleichung, …gesetz, …satz, …regel, …relation, Formel/Gesetz/Satz von …) sammeln, gegen die
  Schlagworte prüfen, fehlende über `zusatz_schlagworte.json` ergänzen, auf dem Pi nur `tags` ändern, Suche prüfen.
- Formelnamen: aus dem Text vor jeder Gleichung 296 Namen auf 168 Seiten gesammelt; viele nur benutzt (Kettenregel,
  Spektralsatz), deshalb von Hand nur die Namen auf der einführenden Seite genommen, dazu ein Abgleich mit 43 bekannten
  Formelnamen. 21:15 auf dem Pi (nur `tags`, eine Anmeldung, abgemeldet 204): 27 Seiten, 39 Namen dazu (z. B.
  zustandsgleichung, brechungsgesetz, e=mc², cauchy-schwarz-ungleichung, hubble-gesetz, geiger-nuttall-regel), 0 Fehler,
  zurückgelesen gleich. Suche trifft jeweils die einführende Seite zuerst. Fehlt ganz: Mitternachtsformel (auch abc-,
  pq-Formel), Satz von Vieta, Linsenschleiferformel; binomische Formeln auf 5 Seiten benutzt, nirgends eingeführt.
- 21:21 „Binomische Formeln und quadratische Gleichungen“ (`seite_gl_quadratisch.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): `QUADRATISCHE_GLEICHUNGEN`, 8 Gleichungen, MATHE/GRUNDLAGEN direkt Platz 1; Figur Parabel (a, b, c,
  Nullstellen, Scheitel, Diskriminante, komplexe Lösungen); gemessen nichts verkleinert. Suche: „Mitternachtsformel“,
  „pq-Formel“, „Satz von Vieta“ finden die Seite. Link-Durchlauf 10 (21:23): 5 Verweise (Komplexe Zahlen, Lineare DGL
  2. Ordnung, Hyperbelfunktionen, Charakteristisches Polynom, Eigenwerte), zurückgelesen gleich, `pi_vergleich` 4 von 4,
  zweiter Probelauf 0. Doku: `KNOWLEDGE.md` (Regel Formelnamen), Konzept, `setup.md`. 374 Seiten, 62 Übungsseiten.
- Bericht 21:29 gegeben. Nutzer: „mit was machen wir weiter“. Antwort nach seiner Ansage vom 2026-12-01 (Regel
  `code-chapter-outlook`): als Nächstes Spring Boot und TypeScript an unserem eigenen Code, erstes Stück vorgeschlagen;
  offen aus der Liste vom 2026-11-11: FileClass-Rechte, Dateizugriff besprechen, Dateisuche (Baustein `SolrSearchService`
  steht jetzt).
- Nutzer (21:3x): „wir machen eine wissensdatenbank informatik und starten mit spring“. Deutung: neue Rubrik
  „Informatik“ in der Wissensdatenbank, erstes Kapitel Spring (Spring Boot), an unserem eigenen Code (Regel
  `code-chapter-outlook`). Plan: Bestand des Formats prüfen (gibt es Code-Blöcke, Inline-Code?), Rubrik und Kapitel
  anlegen, Seitenplan für das erste Stück ins Konzept (Abschnitt 4f), dann Seite für Seite.
- Format geprüft: Elemente CONTENT_BOX, COLLAPSIBLE, HEADING, PARAGRAPH, HINT, LIST, EQUATION, FIGURE; KEIN Code-Block,
  kein Inline-Code (`docu/blockcontent.md`, „Offen“ nennt Bilder und Tabellen). Für Spring-Seiten nötig. Plan erstes
  Stück: (1) Element `CODE` im Paket `blockcontent` (`language`, `title` z. B. Dateipfad, `code`; Anzeige mit
  Syntaxfarben über highlight.js, Farben im Theme, Zeilen umbrechen statt Scrollbox; Editor mit Sprache, Titel,
  Textfeld) und Inline-Code mit Backticks; Format bleibt Fassung 2 (nur ein Element dazu), Code selbst nicht in
  `searchText`, nur der Titel. (2) Push durch den Nutzer, Bau auf dem Pi. (3) Rubrik `INFORMATIK`, Kapitel
  `SPRING_BOOT`, Seitenplan im Konzept 4f, erste Seite „Der Weg eines Requests“. Flussdiagramme vorerst als FIGURE.
- 21:33 bis 21:36 Element `CODE` gebaut: `blockcontent/code/codeLanguages.ts` (13 Sprachen), `code/codeHighlighter.ts`
  (highlight.js 11.12.0, exakt gepinnt, nur diese Sprachen registriert), Typen, `ElementReader` (unbekannte Sprache →
  Fehler), `CodeElementView` (Titel, Sprache, Quelltext, Umbruch statt Rollfeld), `CodeElementEditor` (Sprache, Titel,
  Textfeld), Eintrag in `elementKinds`/`elementViews`, Texte; Code im Satz mit Backticks (`InlineNode`, Parser, Anzeige);
  Stile in `base.css` und Theme. `tsc -b` und `npm run build` ohne Fehler. NICHT im Browser angesehen. Doku
  `blockcontent.md` (Zeile CODE, Backticks). Keine Seite enthält Backticks.
- Nutzer: „speicher den spring plan mal ab das machen wir morgen“. Plan abgelegt: Konzept Abschnitt 4f, Regel
  `code-chapter-outlook` ergänzt.
- 2026-12-03: Sitzung neu begonnen, Protokoll gelesen; Stand wie oben.

## 2026-12-02 15:03 – Nachricht: Brewster-Winkel, Feder, Exoplaneten, erst Seiten, dann Suche mit Link im Frontend

- Ansage (wörtlich): „brewster winkel hätte ich auch gerne erklärt schau mal ob wir den schoin haben, auch feder
  aufgaben also die energie in einer gespannten feder oder wie man die eigenfrequenz berechnet bei einem feder
  schwingpendel. im frontend musst du wissensdatenbank noch verlinken, denn wir brauchen ein suchmodul auf der wissens
  hauptseite, weisst du was da zu tun ist? also baue erst die seiten fertig und dann die suche. und zu deiner 2. frage,
  ja mach dazu auch eine seite“
- Meine Deutung: „erst die Seiten fertig“ beantwortet Frage 1, also die Suche nach Stück 9 (Konzept 4e). Frage 2
  (Exoplaneten): ja, eigene Seite in Astrophysik.
- Plan: (1) Bestand Brewster-Winkel und Feder (Spannenergie, Eigenfrequenz Federpendel, Aufgaben) genau ansehen,
  Lücken füllen. (2) Seite „Exoplaneten“ (Transit, Radialgeschwindigkeit, …) in Astrophysik. (3) Stücke 6 bis 9.
  (4) Danach Suche: Solr-Felder (Volltext ganze Wörter, Schlagworte Edge-N-Gram), Such-Endpunkt ohne Anmeldung,
  Suchfeld auf der Hauptseite `/wissen`, Link zur Wissensdatenbank in der Navigation; vorher Schlagworte aller Seiten
  prüfen. Die Frage „weißt du, was da zu tun ist?“ beantworte ich nach einem Blick in den Code.
- 15:07 Bestand (inhalte.json + lokale Seiten): **Brewster-Winkel** nur als Absatz mit Formel auf „Reflexion und Brechung“
  (`tan α_B = n₂/n₁`, Glas 56,3°, Wasser 53,1°) und Aufgabe 12 in „Übungen: Wellen und Optik“; keine Herleitung,
  keine Fresnel-Formeln, kein Polarisator, keine Doppelbrechung; Malus steht auf „Elektromagnetische Wellen“.
  **Feder:** ½kx² auf „Arbeit, Energie und Leistung“ (Federkanone), Federpendel ω₀ = √(k/m) auf „Schwingungen“,
  dazu Aufgaben 10 und 21 in „Übungen: Mechanik“; es fehlen Federn in Reihe und parallel, Energie zwischen zwei
  Dehnungen, v(x), senkrechte Feder mit Energiebilanz, Masse der Feder. **Exoplaneten:** nichts.
- Frontend: Kachel „Wissensdatenbank“ gibt es auf Start- und Login-Seite (`home/homeTiles.ts`); `/wissen` springt
  zur ersten Rubrik (`KnowledgeStartPage`), eine Hauptseite fehlt; im Kopf (`AppHeader`) nur das Logo. Kern:
  `title` TEXT_EDGE, `summary` TEXT_SUCHE, `tags` STRING; kein Feld mit dem Text des Inhalts.
- Plan für jetzt (vorgezogen aus Stück 8 und 7): (a) „Polarisation, Fresnel-Formeln und Brewster-Winkel“ in
  `WELLEN_UND_OPTIK` hinter „Reflexion und Brechung“ (Rang 4); (b) „Federn: Energie, Schaltungen und Federpendel“
  in `MECHANIK` hinter „Schwingungen“ und „Übungen: Federn und Federpendel“ hinter „Übungen: Mechanik“; (c)
  „Exoplaneten“ in Astrophysik hinter „Galaxien …“? (Platz beim Schreiben festlegen). Danach Stück 6.
- 15:16 „Polarisation, Fresnel-Formeln und Brewster-Winkel“ auf dem Pi (eine Anmeldung, abgemeldet 204):
  `POLARISATION_UND_BREWSTER_WINKEL` (`seite_wo_polarisation.py`), veröffentlicht, 10 Gleichungen, Platz 4 in
  Wellen und Optik. Inhalt: s/p, Fresnel-Formeln aus den Randbedingungen (Rechenweg), Winkelform, Figur R_s/R_p über α
  (Regler n, Richtung, α; in Python geprüft: Glas 45° 9,20 %/0,85 %, von innen 40° 39,05 %/10,01 %), Herleitung
  Brewster und Dipolbild, Anwendungen, Doppelbrechung und λ/4, sechs Aufgaben. Gemessen 1300/1000/760: nichts
  verkleinert. Außenansicht: erst 0 (Leitung langsam, Skript 81 s), mit `figurprobe.sh` gezeichnet. 336 Seiten.
  Handverweise (Reflexion und Brechung, Elektromagnetische Wellen) kommen im Link-Durchlauf nach den Federn und
  Exoplaneten.
- 15:33 „Federn: Energie, Schaltungen und Federpendel“ auf dem Pi (eine Anmeldung, abgemeldet 204):
  `FEDERN_UND_FEDERPENDEL` (`seite_mech_federn.py`), veröffentlicht, 11 Gleichungen, Platz 7 in Mechanik (hinter
  Schwingungen). Inhalt: Schraubenfeder k = Gd⁴/(8D³n) mit Rechenweg, Arbeit zwischen zwei Dehnungen mit Figur
  (k = 200 N/m, 10→20 cm 3 J, falsch 1 J), Reihe/parallel und der Körper zwischen zwei Wänden, senkrechte Feder,
  v(x) und A aus Anfangswerten mit Energiefigur (A 8 cm, x 3 cm: 22,5/137,5 mJ, 0,74 m/s), Federmasse m_F/3, zwei
  Körper mit reduzierter Masse, sechs Aufgaben. Bei 760 war (5) auf 0,84 verkleinert, umgebrochen, danach sauber. Von
  außen: 2 von 2 Figuren gezeichnet.
- 15:35 „Übungen: Federn und Federpendel“ auf dem Pi (eine Anmeldung, abgemeldet 204):
  `UEBUNGEN_FEDERN_UND_FEDERPENDEL` (`seite_ueb_federn.py`), Art `EXERCISE`, 1 Gleichung, Platz 10 (hinter Übungen:
  Mechanik). 19 Aufgaben in fünf Typen, alle Zahlen in Python geprüft (u. a. Fall auf Feder 10,9 cm/219 N, Bungee
  21,0 m/2,4 g, Prellbock 14,1 cm/141 kN/0,44 s, Auto 1,44/1,29 Hz, Federmasse aus zwei Messungen k 20,2 N/m und
  m_F 85 g). 338 Seiten, 55 Übungsseiten.
- 15:41 „Exoplaneten: Nachweis und Eigenschaften“ auf dem Pi (eine Anmeldung, abgemeldet 204): `EXOPLANETEN`
  (`seite_ap_exoplaneten.py`), veröffentlicht, 6 Gleichungen, Platz 5 in Astrophysik (hinter Sternentstehung).
  Inhalt: Radialgeschwindigkeit mit Herleitung von K und Mindestmasse, Transit (Tiefe, Wahrscheinlichkeit, Dauer) mit
  Figur der Lichtkurve aus der Überdeckung zweier Kreise (Regler R_p/R⋆, b, Zeit; in Python geprüft: k 0,1/b 0,3 1 %,
  2,92 h; k 0,15/b 0,95 1,56 %), weitere Methoden, Funde, Gleichgewichtstemperatur und habitable Zone, sechs Aufgaben
  (Sonne 12,5 m/s bzw. 0,089 m/s, 51 Peg b 0,48 M_J/0,053 AE, Transittiefen, Dichte 0,28 g/cm³, TRAPPIST-1e 228 K).
  Von außen: 1 von 1 Figuren gezeichnet. 339 Seiten, 55 Übungsseiten.
- 15:42–16:07 Link-Durchlauf 4: neun Handverweise (Block „Brewster, Federn, Exoplaneten“ in `pi_seitenlinks.py`,
  jetzt 243), Probelauf 10 neue Links auf 9 Seiten, 9 von 9 greifen. `--anwenden`: erster Versuch brach beim Lesen
  ab (Namensauflösung, nichts geschrieben); zweiter: 9 geändert, 0 Fehler, abgemeldet 204, nur das Zurücklesen
  scheiterte an der Namensauflösung. Acht Skripte nachgezogen (wo_brechung, ed_wellen, mech_schwingungen,
  mech_energie, ueb_mechanik, ap_entstehung, art_tests, srt_doppler), `pi_vergleich`: 12 von 12 gleich (mit den vier
  neuen Seiten). Zweiter Probelauf (nach einem Netzaussetzer wiederholt): 0 neue Links, 0 offen. Werkzeuge gespiegelt.
- 16:08 Doku: Konzept 4e (Zeilen 7 und 8 mit den vorgezogenen Seiten, Absatz „Nachträge auf Wunsch des Nutzers“),
  `setup.md` privat (vier IDs), Regel `knowledge-base-module` (Antwort zur Suche, Stand 16:07). `vormerken.sh`:
  0 Treffer. Nichts committet. Bericht an den Nutzer mit dem Plan für die Suche (Felder `searchText` TEXT_SUCHE aus
  dem Inhalt und Edge-N-Gram für `tags`, Endpunkt `/api/share/knowledge-page/search` mit Highlighting, Schlagworte
  prüfen, Hauptseite `/wissen` mit Suchfeld) und Frage 1: Eintrag „Wissensdatenbank“ im Kopf der Seite gemeint?
- 16:11 **Plan Stück 6 (Statistische Physik).** Themen als Anregung: KIT „Statistische Physik“ (Theorie F, Inhalt
  2015 und 2017: Wahrscheinlichkeit, mikrokanonisch/kanonisch/großkanonisch, Quantenstatistik, Bose-Gas und BEC,
  Photonen, Phononen, Fermi-Gas, Spin-Systeme, Pauli-Paramagnetismus, van der Waals/Virial, Ising 1D,
  Molekularfeld, Landau, Fluktuationen, kritische Exponenten, Master-/Fokker-Planck-/Langevin-Gleichung, Boltzmann-
  Transport), Suchtreffer Jena, Kiel, Dresden, Darmstadt, Bayreuth, Hamburg (Fluktuationen, Brownsche Bewegung,
  Landau). Bestand (nur verlinken, nicht wiederholen): Boltzmann-Faktor, Maxwell-Verteilung, Gleichverteilung,
  freie Weglänge („Kinetische Gastheorie“), Entropie und ihre Bedeutung („Zweiter Hauptsatz und Entropie“), Potentiale
  und Maxwell-Relationen, van der Waals, Planck und Stefan-Boltzmann („Wärmestrahlung“), Fermi-Verteilung („Freies
  Elektronengas“), Einstein/Debye, Curie und Ferromagnet („Magnetismus der Festkörper“), Binomial/Normalverteilung
  (Mathe). Neues Kapitel `PHYSIK/STATISTISCHE_PHYSIK` auf Platz 12 (nach Molekülphysik, vor Festkörperphysik), ohne
  Unterkapitel, 15 Seiten: 1 „Mikrozustände, Makrozustände und Entropie“, 2 „Phasenraum und mikrokanonisches
  Ensemble“, 3 „Kanonisches Ensemble und Zustandssumme“, 4 „Zwei-Niveau-System, Paramagnet und Oszillator“,
  5 „Großkanonisches Ensemble und chemisches Potential“, 6 „Quantenstatistik: Fermionen und Bosonen“, 7 „Das ideale
  Fermi-Gas“, 8 „Das ideale Bose-Gas und Bose-Einstein-Kondensation“, 9 „Photonen und Phononen“, 10 „Ising-Modell und
  Molekularfeld“, 11 „Phasenübergänge: Landau-Theorie und kritische Exponenten“, 12 „Fluktuationen, Brownsche Bewegung
  und Diffusion“, 13 „Entropie, Information und Irreversibilität“ (Shannon, Maximum-Entropie, H-Theorem und
  Boltzmann-Gleichung, Landauer), 14 „Übungen: Statistische Physik 1“ (Seiten 1–5), 15 „Übungen: Statistische
  Physik 2“ (Seiten 6–13). Jede Theorieseite mit Figur, Regler und sechs Aufgaben.
- 16:13 Kapitel `PHYSIK/STATISTISCHE_PHYSIK` angelegt (id 77, Platz 12 nach Molekülphysik; eine Anmeldung, abgemeldet
  204). Skripte heißen `seite_stp_*` (`seite_sp_*` ist schon Skalarprodukt).
- 16:18 **Fehler gefunden und behoben:** In „Polarisation …“ (8) und „Federn …“ (5) stand die Begründung einer
  Umformung als roher LaTeX-Text („(\beta= 90^\circ- \alpha_B)“), weil `reason()` alles in `\text{…}` setzt. Geprüft:
  Formeln in `$…$` innerhalb von `\text` setzt MathLive richtig (ältere Seiten, z. B. „Übungen: Jordan-Normalform“
  (27), am Bild gesehen), nur ohne `$` nicht. Neu im Helfer: `reason_math()`; `reason()` bricht ab, wenn außerhalb von
  `$…$` ein Backslash, `^` oder `_` steht. Beide Seiten neu erzeugt, bei 760 gemessen (sauber), mit `pi_pflege.py`
  geändert (eine Anmeldung, abgemeldet 204), Vergleich 2 von 2 gleich.
- 16:23 Seite 1 „Mikrozustände, Makrozustände und Entropie“ (`seite_stp_mikro.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): `MIKROZUSTAENDE_UND_ENTROPIE`, 10 Gleichungen, Platz 1. Figur Ω/Ω_max über n/N aus der
  Stirling-Form mit Regler lg N (ab 10⁴,5 zusätzlich als Strich, sonst zu schmal zum Zeichnen); Aufgaben in Python
  geprüft (252/1024, ln C(100,50) 66,78 / 69,31 / 66,79, 4σ 3·10⁻⁵, R ln 2 5,76 J/K, 33 K / ∞ / −179 K). Bei 760
  war der Rechenweg (5) auf 0,96: Begründung aus der Kette in den Text. Vor dem Messen `pi/sections.json` neu laden,
  sonst kennt die Vorschau ein neues Kapitel nicht. Von außen: 1 von 1 Figuren gezeichnet. 340 Seiten.
- 16:32 Seite 2 „Phasenraum und mikrokanonisches Ensemble“ (`seite_stp_phasenraum.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): 6 Gleichungen, Platz 2. Figur Anteil (r/R)ⁿ einer Kugel in n Dimensionen (Regler n 3 bis 3000;
  300: 95,1 % in der 1-%-Schale). Sackur-Tetrode in Python geprüft (Ar 154,8, He 126,2 J/(mol K), λ He 0,05 nm,
  Elektronen in Cu 4,3 nm gegen 0,23 nm Abstand). Bei 760 drei Gleichungen verkleinert, auf zwei Zeilen gesetzt,
  danach sauber. Von außen: Figur gezeichnet. 341 Seiten.
- 16:37 Seite 3 „Kanonisches Ensemble und Zustandssumme“ (`seite_stp_kanonisch.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): 10 Gleichungen, Platz 3. Figur Besetzung gleich weit liegender Niveaus (Regler k_BT/ε; bei ε:
  Z 1,58, P₀ 63,2 %, U 0,58 ε, in Python geprüft). JessieCode-Lehre: eine Hilfsvariable `x =` in einer Text-Funktion
  gab „Invalid left-hand side of assignment“, umbenannt in `bx`. Bei 760 zwei Gleichungen verkleinert, als `aligned`
  gesetzt, danach sauber. Von außen: Figur gezeichnet. 342 Seiten.
- 16:42 Seite 4 „Zwei-Niveau-System, Paramagnet und Oszillator“ (`seite_stp_modelle.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): 7 Gleichungen, Platz 4. Zwei Figuren: Schottky (U, C, S über k_BT/ε; Maximum 0,4392 bei 0,4168,
  in Python geprüft) und Paramagnet tanh mit Curie-Gerade (Regler B, T; 1 T/1 K 58,6 %). Nur verlinkt: tanh-Formel
  und Curie (Magnetismus der Festkörper), Einstein (Wärmekapazität fester Körper). Bei 760 zwei Gleichungen
  umgebrochen. Von außen: 2 von 2 Figuren gezeichnet. 343 Seiten.
- 16:47 Seite 5 „Großkanonisches Ensemble und chemisches Potential“ (`seite_stp_grosskanonisch.py`) auf dem Pi (eine
  Anmeldung, abgemeldet 204): 8 Gleichungen, Platz 5. Figur Langmuir-Isotherme für N₂ (Regler ε, T; 0,45 eV/300 K:
  p½ 16,5 kPa, 85,8 % bei 1 bar; in Python geprüft); Saha: halb ionisiert bei 10²⁰ m⁻³ 9000 K, 10²³ 14 000 K; μ(He)
  −0,33 eV. Bei 760 drei Gleichungen umgebrochen. Von außen: Figur gezeichnet. 344 Seiten.
- 16:53 Seite 6 „Quantenstatistik: Fermionen und Bosonen“ (`seite_stp_quanten.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): 8 Gleichungen, Platz 6. Figur ⟨n⟩ für FD, BE, klassisch (bei 1: 0,27/0,58/0,37); nλ³ in Python
  (N₂ 1,7·10⁻⁷, He-4 flüssig 4,5, Cu 6800, Weißer Zwerg 1,3·10⁴); pV = 2U/3 hergeleitet. Wort „Kasten“ (Behälter für
  Teilchen) durch „Behälter“ ersetzt. Bei 760 (4) auf 0,80: Fallunterscheidung in den Text. 345 Seiten.
- 16:58 Seite 7 „Das ideale Fermi-Gas“ (`seite_stp_fermi.py`) auf dem Pi (eine Anmeldung, abgemeldet 204): 7 Gleichungen,
  Platz 7. Zwei Figuren: besetzte Zustände D·f (Regler T/T_F) und μ(T) genau aus einer in Python gerechneten Tabelle
  (Liste in JessieCode mit linearer Interpolation; Nulldurchgang 0,99 T_F; Sommerfeld bei 0,5 T_F 7 % daneben) mit
  Sommerfeld und klassischem Grenzfall. Neu gegenüber „Freies Elektronengas“/„Kompakte Objekte“: 3/5 E_F, p₀ = 2/5 n
  E_F (Cu 3,8·10¹⁰ Pa), Sommerfeld mit Herleitungsskizze, Pauli-Paramagnetismus hergeleitet, relativistisch n^{4/3},
  Kern (37 MeV), He-3, kalte Atome. 346 Seiten.
- 17:04 Seite 8 „Das ideale Bose-Gas und Bose-Einstein-Kondensation“ (`seite_stp_bose.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): 4 Gleichungen, Platz 8. Figur Kondensatanteil und C/(Nk) mit Knick bei T_c (oberhalb Tabelle aus
  Python, Polylog über Robinson-Entwicklung, da mpmath/scipy fehlen; C(T_c) 1,9257). He-4 3,1 K, Rb 400 nK, Falle
  450 nK. Bei 760 drei Gleichungen umgebrochen. 347 Seiten.
- 17:10 Seite 9 „Photonen und Phononen“ (`seite_stp_photonen.py`) auf dem Pi (eine Anmeldung, abgemeldet 204):
  8 Gleichungen, Platz 9. Figur Besetzung, Photonenzahl und Energie über ħω/k_BT (Maxima 1,59 und 2,82, in Python
  geprüft); a = 7,566·10⁻¹⁶, σ = ac/4, U/N = 2,70 kT, Phononengas = Debye-T³ (gezeigt). Planck in λ, Wien,
  Stefan-Boltzmann, Debye nur verlinkt. Bei 760 drei Gleichungen umgebrochen. 348 Seiten.
- 17:15 Seite 10 „Ising-Modell und Molekularfeld“ (`seite_stp_ising.py`) auf dem Pi (eine Anmeldung, abgemeldet
  204): 8 Gleichungen, Platz 10. Figur spontane Magnetisierung Quadratgitter: Molekularfeld (Tabelle aus Python,
  T_c = 4J) gegen Onsager/Yang (T_c = 2,269 J; bei 2J 0,96/0,91). Transfermatrix-Aufgabe (Ring aus vier Spins,
  Z = 121,23 per Abzählen und per Matrix in Python geprüft). Weiss-Gleichung und zeichnerische Lösung nur verlinkt
  (Magnetismus der Festkörper). Bei 760 zwei Gleichungen umgebrochen. 349 Seiten.
- 17:20 Seite 11 „Phasenübergänge: Landau-Theorie und kritische Exponenten“ (`seite_stp_landau.py`) auf dem Pi (eine
  Anmeldung, abgemeldet 204): 5 Gleichungen, Platz 11. Figur Landau-Funktion mit Reglern T/T_c und h, Gleichgewicht
  aus 20 unrollten Newton-Schritten (in Python geprüft). Exponenten MF/2D/3D, Universalität, Opaleszenz,
  Renormierung; Übergang erster Ordnung mit m⁶ hergeleitet. Bei 1000/760 drei Gleichungen umgebaut. 350 Seiten.
- 17:26 Seite 12 „Fluktuationen, Brownsche Bewegung und Diffusion“ (`seite_stp_brown.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): 8 Gleichungen, Platz 12. Figur Gauß-Kurve der Diffusion mit Regler t (Breite √(2Dt)). Zahlen in
  Python: D Kugel 1 µm 4,3·10⁻¹³ m²/s, Perrin-Aufgabe k 1,38·10⁻²³ / N_A 6,0·10²³, Johnson 12,9/6,5 µV, Duft 14 h.
  Wärmeleitungsgleichung und Gauß-Lösung nur verlinkt (Fourier-Methoden). Einstein-Beziehung auch aus Fokker-Planck.
  351 Seiten.
- 17:32 Seite 13 „Entropie, Information und Irreversibilität“ (`seite_stp_information.py`) auf dem Pi (eine
  Anmeldung, abgemeldet 204): 5 Gleichungen, Platz 13. Figur binäre Entropie (p 0,9: 0,47 Bit). Max-Entropie mit
  Lagrange, Boltzmann-Gleichung/H-Theorem/Einwände, Transport, Dämon, Szilard, Landauer (2,9·10⁻²¹ J). JessieCode:
  `.toFixed` nicht benutzt, `zahl()` genommen. Bei 760 drei Gleichungen umgebrochen. 352 Seiten. Alle 13
  Theorieseiten von Stück 6 stehen.
- 17:36 „Übungen: Statistische Physik 1“ (`seite_ueb_stp1.py`) auf dem Pi (eine Anmeldung, abgemeldet 204): Art
  `EXERCISE`, 1 Gleichung, Platz 14, 16 Aufgaben in fünf Typen (Zahlen in Python 17:34: Einstein 28…100…28/462,
  Gummi 1,7·10⁻⁵ N/m, Ne/Ar 8,5 J/(mol K), HCl Z 19,7, Spin 1 0,575, NMR 3,2·10⁻⁵ und −0,028 K, H₂/N₂ 0,072/0,42,
  Langmuir 0,45 eV, Dampfdruck ≈ 7 kPa, Saha Sonne 1,3·10⁻⁴). 353 Seiten.
- 17:40 „Übungen: Statistische Physik 2“ (`seite_ueb_stp2.py`) auf dem Pi (eine Anmeldung, abgemeldet 204): Art
  `EXERCISE`, Platz 15, 16 Aufgaben (Zahlen in Python 17:37). **Alle 15 Seiten von Stück 6 stehen**, Reihenfolge 1–15
  wie geplant. 354 Seiten, 57 Übungsseiten.
- 17:41–17:55 Link-Durchlauf 5: 13 Handverweise (Block „Statistische Physik: Verweise älterer Seiten“, jetzt 256),
  Probelauf (zweiter Versuch nach Netzaussetzer): 22 neue Links auf 18 Seiten, 13 von 13 greifen. `--anwenden`:
  18 geändert, 0 Fehler, abgemeldet 204, 18 von 18 zurückgelesen gleich. Zwölf ältere Skripte nachgezogen
  (th_entropie, th_kinetisch, th_strahlung, th_real, fk_elektronengas, fk_magnetismus, fk_supraleitung, fk_halbleiter,
  fk_waerme, ap_kompakt, ap_aufbau, lg_hamilton), sechs stp-Skripte neu erzeugt: `pi_vergleich` 18 von 18 gleich.
  `pi/maxwell.json` (für `seite_th_real.py`) fehlte; aus der Maxwell-Konstruktion neu gerechnet, gibt die Seite auf
  dem Pi genau wieder, dauerhaft gesichert unter `~/.local/share/gebieter9k-werkzeuge/pi/`. Zweiter Probelauf: 0.
  **Stück 6 fertig (17:55).** 354 Seiten, 57 Übungsseiten.
- 17:56 Doku zu Stück 6: Konzept 4e (Zeile 6 fertig, Absatz „Stück 6 fertig“), blockcontent („Was an den Seiten zur
  statistischen Physik aufgefallen ist“, sechs Lehren), `setup.md` privat (15 IDs, Kapitel 77), Regel Stand 17:55.
  `vormerken.sh`: 0 Treffer. Nichts committet.
- 17:57 **Plan Stück 7 (Mechanik).** Bestand: „Drehbewegung“ hat Trägheitsmoment, Steiner, Rollen, Drehimpuls und
  Präzession als Kasten (p1, Erdachse 26 000 Jahre); „Die Newtonschen Gesetze“ hat Scheinkräfte als Formel (s1,
  Zentrifugal und Coriolis, Tiefdruck); Trägheitstensor nur als Beispiel bei Matrizen/Tensoren; zu Fluiden nichts.
  Acht neue Seiten im Kapitel `MECHANIK` (ohne Unterkapitel), Skripte `seite_mk_*`: 6 „Trägheitstensor und
  Hauptachsen“, 7 „Kreisel: Euler-Gleichungen, Präzession und Nutation“, 8 „Rotierende Bezugssysteme: Zentrifugal- und
  Corioliskraft“ (hinter Drehbewegung); nach Gravitation 12 „Ruhende Fluide: Druck, Auftrieb und
  Oberflächenspannung“, 13 „Strömungen: Kontinuität und Bernoulli“, 14 „Zähe Strömungen: Viskosität, Hagen-Poiseuille
  und Reynolds-Zahl“; hinter den Übungsseiten 17 „Übungen: Starrer Körper und rotierende Bezugssysteme“, 18 „Übungen:
  Fluide“. Danach Lagrange/Hamilton ab 19. Jede Theorieseite mit Figur, Regler und sechs Aufgaben.
- 18:01 „Trägheitstensor und Hauptachsen“ (`seite_mk_tensor.py`) auf dem Pi (eine Anmeldung, abgemeldet 204):
  5 Gleichungen, Platz 6 in Mechanik. Figur Platte mit ω und L (Regler θ, a/b; 30°/2: 36,59°, in Python geprüft).
  Unwucht 15,5 N m / 155 N, Quader 0,025/0,050/0,065 kg m². JessieCode: `atan2` nicht verwendet (`atan(ly/lx)`).
  Bei 760 zwei Gleichungen umgebrochen. 355 Seiten.
- 18:04 „Kreisel: Euler-Gleichungen, Präzession und Nutation“ (`seite_mk_kreisel.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): 5 Gleichungen, Platz 7. Figur Nutationsbögen der Achse (Regler ω_N/ω_P; 10: 9,92°, in Python
  geprüft); mittlere Achse instabil (Quader 0,48 ω), Euler-Periode der Erde 305 Tage, Spielzeugkreisel 2,7 s / 13 Hz /
  1,6°. Bogensekunden als `^{\prime\prime}` (zwei Stellen, sonst schneidet Python den Rohstring). 356 Seiten.
- 18:09 „Rotierende Bezugssysteme: Zentrifugal- und Corioliskraft“ (`seite_mk_rotierend.py`) auf dem Pi (eine
  Anmeldung, abgemeldet 204): 5 Gleichungen, Platz 8. Figur Puck auf drehender Scheibe (Regler Umdrehungen).
  Zahlen in Python: 0,034 m/s², 84 min, Eimer 8,0 cm, Foucault Berlin 30,2 h, Ostabweichung 1,4 cm, Zug 4,7 kN,
  geostrophischer Wind 7,5 m/s. 357 Seiten.
- 18:12 „Ruhende Fluide: Druck, Auftrieb und Oberflächenspannung“ (`seite_mk_hydrostatik.py`) auf dem Pi (eine
  Anmeldung, abgemeldet 204): 4 Gleichungen, Platz 12. Figur schwimmender Quader (Regler ρ_K, ρ_F; Eis/Meer 89,46 %).
  Zahlen in Python (Taucher 3,96 bar, Hebebühne 147 N, Krone 16,7 g/cm³, Kapillar 2,9/14,7/73 cm, Blase 5 Pa). 358 Seiten.
- 18:16 „Strömungen: Kontinuität und Bernoulli“ (`seite_mk_bernoulli.py`) auf dem Pi (eine Anmeldung, abgemeldet
  204): 3 Gleichungen, Platz 13. Figur Venturi-Rohr mit Steigrohren (Regler Querschnitt, v₁; 0,5/2 m/s: 0,61 m, 6 kPa).
  Zahlen in Python (Schlauch 82 cm, Torricelli 5,9 m/s, Prandtl 208/280 km/h, Dach 54 kN, Venturi 11,1 L/s, c_A 1,9).
  Flügel ohne den Mythos der gleichen Laufzeit. 359 Seiten.
- 18:19 „Zähe Strömungen: Viskosität, Hagen-Poiseuille und Reynolds-Zahl“ (`seite_mk_viskos.py`) auf dem Pi (eine
  Anmeldung, abgemeldet 204): 8 Gleichungen, Platz 14. Figur Poiseuille-Profil (Regler R; 0,8: 40,96 %/64 %). Zahlen
  in Python (Ader 41 %/2,44, Nadel 4,8 kPa, Schluff 1,4 mm/s Re 0,06, Aorta Re 2300, Fallschirm 54/6,6 m/s). Reihenfolge
  Mechanik geprüft: 6–8 neu, 12–14 Fluide, Übungen 15/16, Lagrange ab 17. 360 Seiten.
- 18:22 „Übungen: Starrer Körper und rotierende Bezugssysteme“ (`seite_ueb_starr.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): Art `EXERCISE`, 1 Gleichung, Platz 17, 14 Aufgaben (Zahlen in Python 18:20: Stab 3,6 N m, Würfel
  2/3 ma², Erde 2,1·10²⁹ J, Rad 4,8 s, Karussell 5,5/2,1 m/s², Station 20 s / 6 %, Geschoss 160 m, Spiegel 15/min,
  Sydney 42,9 h). 361 Seiten.
- 18:25 „Übungen: Fluide“ (`seite_ueb_fluide.py`) auf dem Pi (eine Anmeldung, abgemeldet 204): Art `EXERCISE`,
  1 Gleichung, Platz 18, 14 Aufgaben (Zahlen in Python 18:23). **Alle acht Seiten von Stück 7 stehen.** 362 Seiten,
  59 Übungsseiten.
- 18:26–18:31 Link-Durchlauf 6: sechs Handverweise (Block „Mechanik Stück 7“, jetzt 262), Probelauf 12 Links auf
  9 Seiten, 6 von 6 greifen; `--anwenden`: 9 geändert, 0 Fehler, abgemeldet 204, 9 von 9 zurückgelesen gleich. Skripte
  nachgezogen (mech_drehung, mech_newton, te_tensoren, divrot, lg_beispiele) und neu erzeugt: `pi_vergleich` 9 von 9.
  Zweiter Probelauf 0. **Stück 7 fertig (18:31).** 362 Seiten, 59 Übungsseiten.
- 18:32 Doku zu Stück 7: Konzept 4e (Zeile 7 fertig, Absatz), blockcontent („Was an den Seiten zur Mechanik (Stück 7)
  aufgefallen ist“, vier Lehren), `setup.md` privat (acht IDs), Regel. Dabei bemerkt: Ich hatte mehrere Uhrzeiten
  vorweggenommen (z. B. „Stück 7 fertig 18:35“, echt 18:31). Alle betroffenen Stellen in Protokoll, Konzept,
  `setup.md` und Regel auf die Zeiten der Werkzeuge berichtigt. `vormerken.sh` folgt.
- Regel `log-current-work` um die Lehre zu vorweggenommenen Uhrzeiten ergänzt (nur Zeiten aus den Werkzeugen).
  `vormerken.sh` nach den Berichtigungen: 0 Treffer.
- **Plan Stück 8 (Wellen und Optik, Rest).** Bestand: Schallgeschwindigkeit, Dezibel, Doppler, Machscher Kegel
  („Wellen: Grundbegriffe“), Saiten, Pfeifen, Klangfarbe („Überlagerung und stehende Wellen“), Auge, Lupe, Mikroskop,
  Fernrohr, Abbildungsfehler („Linsen und optische Abbildung“), Auflösungsgrenze („Beugung“), Einstein-Koeffizienten
  und Inversion (Atomphysik, Zwei-Niveau-Seite); Polarisation steht seit heute. Neu, Skripte `seite_wo_*`:
  „Akustik: Hören, Musik und Ultraschall“ (Platz 3, hinter Überlagerung), „Optische Instrumente: Linsensysteme, Kamera
  und Auflösung“ (hinter Linsen), „Der Laser“ (hinter Beugung), „Übungen: Laser, Instrumente und Akustik“ (ans Ende).
  Jede Theorieseite mit Figur, Regler und sechs Aufgaben.
- 18:36 „Der Laser“ (`seite_wo_laser.py`) auf dem Pi (eine Anmeldung, abgemeldet 204): 4 Gleichungen, Platz 8 in
  Wellen und Optik (hinter Beugung). Figur Verstärkungsprofil mit Resonatormoden (Regler L, Schwelle; 30 cm/50 %:
  3 Moden, 500 MHz; Doppler-Breite Neon 1,51 GHz in Python). Zahlen: Schwelle 1,8 %/m, Gauß-Strahl 0,4 mrad / 150 km
  am Mond, Pointer 2,7·10¹⁵ Photonen/s, Ti:Sa 21 fs. 363 Seiten.
- 18:41 „Optische Instrumente: Linsensysteme, Kamera und Auflösung“ (`seite_wo_instrumente.py`) auf dem Pi (eine
  Anmeldung, abgemeldet 204): 5 Gleichungen, Platz 6 (hinter Linsen). Figur zwei Linsen mit Strahlmatrizen (Regler d,
  f₂; −20/5 cm: f 13,33 cm, Brennpunkt 6,67 cm dahinter, in Python mit Matrizen geprüft). Kamera (DOF 1,7 m, H 10 m),
  Abbe 196 nm, ELT 3,1·10⁷, EHT 33 µas. 364 Seiten.
- 18:46–18:50 „Akustik: Hören, Musik und Ultraschall“ (`seite_wo_akustik.py`): erster Versuch brach beim
  Verbindungsaufbau zum ersten Anmeldeschritt ab (Zeitüberschreitung im Netz; Anfrage nie beim Server, keine Sitzung,
  kein Einmalcode verbraucht, nichts angelegt). Zweiter Versuch 18:50 (eine Anmeldung, abgemeldet 204): `AKUSTIK`,
  5 Gleichungen, Platz 3; genau eine Seite mehr im Kern (365). Figur Zweiklang mit Cent und nächstem reinen
  Intervall (Quinte 701,955 Cent). Zahlen in Python (Gehörgang 3,4 kHz, Komma 23,5 Cent, Terz +13,7, R Luft/Gewebe
  99,9 %, Gewebe/Knochen 43 %, Nachhall 3,2/0,68 s, Flasche 126 Hz). Reihenfolge Wellen und Optik: 1 Wellen,
  2 Überlagerung, 3 Akustik, 4 Reflexion, 5 Polarisation, 6 Linsen, 7 Instrumente, 8 Interferenz, 9 Beugung, 10 Laser,
  11 Übungen.
- Übungsseite „Übungen: Polarisation, Laser, Instrumente und Akustik“ angelegt 18:57 (`UEBUNGEN_POLARISATION_LASER_INSTRUMENTE_AKUSTIK`, Platz 12, `EXERCISE`, 16 Aufgaben, 1 Gleichung; 366 Seiten, 60 Übungsseiten).
- Link-Durchlauf 7 angewendet 19:10 (erster Versuch 19:05 brach beim Lesen an der Namensauflösung ab, vor der
  Anmeldung, nichts geschrieben): 22 Sätze von Hand → 33 Links auf 20 Seiten (12 zu Laser, Instrumenten, Akustik;
  10 lose Nennungen „nächste/vorige Seite“ mit Titel benannt: Analysis, Statistik, ART, Kernphysik, Teilchenphysik
  und drei Seiten der statistischen Physik). 20 Skripte nachgezogen, `pi_vergleich` 20 von 20 gleich, zweiter
  Probelauf 0; 284 Handverweise; Werkzeuge gespiegelt. **Stück 8 fertig (19:10).** 366 Seiten, 60 Übungsseiten.
- Den vorigen Eintrag hatte ich auf Englisch geschrieben; auf Deutsch neu gefasst.
- Doku zu Stück 8: Konzept 4e (Zeile 8 fertig 19:10, Absatz „Stück 8 fertig“), blockcontent („Was an den Seiten zu
  Wellen und Optik (Stück 8) aufgefallen ist“, zwei Lehren; die zu Bogensekunden stand schon da), `setup.md` privat
  (vier IDs), Regel (Stand 19:10). `vormerken.sh`: 0 Treffer. Nichts committet.
- **Plan Stück 9 (Physik/Grundlagen).** Bestand: Kapitel `PHYSIK/GRUNDLAGEN` (id 27) hat nur „Bewegung: Ort,
  Geschwindigkeit, Beschleunigung“ (Rang 1). Messunsicherheit, Fehlerfortpflanzung, Ergebnis runden und angeben
  stehen in Mathe („Messunsicherheit und Fehlerfortpflanzung“), die Ausgleichsgerade als Rechnung in Lineare Algebra
  („Orthogonale Projektion und Ausgleichsrechnung“), natürliche Einheiten in „Natürliche Einheiten und relativistische
  Kinematik“, Voltmeter und Amperemeter in „Strom, Widerstand und Leistung“: nur verlinken. Es fehlen SI, Vorsätze,
  Umrechnen, Dimensionsanalyse, Abschätzen, Messgeräte (Nonius, Messschraube), Auflösung, Richtigkeit und Präzision,
  Diagramme und Linearisieren. Neu in `GRUNDLAGEN`, Skripte `seite_gl_*`, jede Theorieseite mit Figur, Regler und
  sechs Aufgaben: (1) „Physikalische Größen und das SI-Einheitensystem“ (Figur: Zehnerpotenzen von 10⁻¹⁵ m bis
  10²⁶ m mit Vorsatz und Beispiel), (2) „Dimensionsanalyse und Abschätzen“ (Figur: Quadrat-Würfel-Gesetz), (3)
  „Messgeräte: Nonius, Messschraube und Auflösung“ (Figur: Messschieber mit Nonius zum Ablesen), (4) „Messdaten
  auswerten: Diagramme und Linearisieren“ (Figur: Planetendaten linear und doppelt-logarithmisch), (5) „Übungen:
  Größen, Einheiten und Messen“. „Bewegung“ rückt hinter die Übungen (Rang 6).
- 19:21 „Physikalische Größen und das SI-Einheitensystem“ (`seite_gl_si.py`) auf dem Pi (eine Anmeldung, abgemeldet
  204): `GROESSEN_UND_EINHEITEN`, 5 Gleichungen, Platz 1 in `PHYSIK/GRUNDLAGEN` (Bewegung jetzt 2). Figur Zehnerpotenzen
  10⁻¹⁵ bis 10²⁶ m mit Vorsatz, Bereich und Beispielen (Liste aus Python; Lichtjahr, Proxima 40 Pm, Andromeda 24 Zm,
  Universum 880 Ym in Python geprüft). Gemessen 1300/1000/760: nichts verkleinert (Gleichung (1) dafür ohne Beispiel).
  367 Seiten. Verweis auf „Dimensionsanalyse und Abschätzen“ wird Link, sobald die Seite steht.
- 19:26 „Dimensionsanalyse und Abschätzen“ (`seite_gl_dimension.py`) auf dem Pi (eine Anmeldung, abgemeldet 204):
  `DIMENSIONSANALYSE_UND_ABSCHAETZEN`, 6 Gleichungen, Platz 2 (Bewegung jetzt 3). Figur Quadrat-Würfel-Gesetz (Regler
  lg k, vier Balken auf logarithmischer Achse: k, k², k³, 1/k). Zahlen in Python: Planck-Länge 1,6·10⁻³⁵ m, -Zeit
  5,4·10⁻⁴⁴ s, Fluchtgeschwindigkeit 11,2 km/s, Druckwelle 1,0·10¹⁴ J (25 kt), Atmosphäre 5,3·10¹⁸ kg. JessieCode:
  auch `h` geht als Name einer Hilfsvariable nicht (wie `x`), `hq` genommen. Gemessen: nichts verkleinert. 368 Seiten.
- 19:31 „Messgeräte: Nonius, Messschraube und Auflösung“ (`seite_gl_messgeraete.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): `MESSGERAETE`, 5 Gleichungen, Platz 3 (Bewegung jetzt 4). Figur Messschieber mit Nonius (Regler
  Länge 0 bis 30 mm; blau die Null, rot der deckende Strich, Messwert als Text). Begriffe, Δ/√12 mit Link auf „Weitere
  Verteilungen“ (g3), Messschraube, Digitalanzeige (Prozent plus Digits), Zeit, Masse, Temperatur, Strom kurz.
  Gemessen: nichts verkleinert (Gleichung (5) zweizeilig). 369 Seiten.
- 19:37 „Messdaten auswerten: Diagramme und Linearisieren“ (`seite_gl_auswerten.py`) auf dem Pi (eine Anmeldung,
  abgemeldet 204): `MESSDATEN_AUSWERTEN`, 6 Gleichungen, Platz 4 (Bewegung jetzt 5). Figur acht Planeten in drei
  Darstellungen (Regler: linear, doppelt-logarithmisch mit Steigung 1,5, T² über a³), Achsen und Beschriftung je
  Darstellung aus Listen. Pendelreihe in Python: m = 4,04 s²/m, g = (9,77 ± 0,09) m/s². Ausgleichsgerade mit S_xy/S_xx
  (Herleitung verlinkt auf g2 der Ausgleichsrechnung). Gemessen: nichts verkleinert. 370 Seiten.
- 19:40 „Übungen: Größen, Einheiten und Messen“ (`seite_ueb_grundlagen.py`) auf dem Pi (eine Anmeldung, abgemeldet
  204): `UEBUNGEN_GROESSEN_EINHEITEN_MESSEN`, Platz 5, `EXERCISE`, 16 Aufgaben, 1 Gleichung; Bewegung jetzt 6. Gemessen:
  nichts verkleinert. 371 Seiten, 61 Übungsseiten.
- 19:43 „Physikalische Größen und das SI-Einheitensystem“ mit `pi_pflege.py` berichtigt (eine Anmeldung, abgemeldet
  204): Die Umrechnung Celsius → Kelvin stand als eigene Gleichung schon auf „Temperatur, Wärme und ideales Gas“ (t1);
  jetzt nur Verweis darauf, 4 statt 5 Gleichungen. Dabei wurde der Verweis auf „Dimensionsanalyse und Abschätzen“ Link.
- Link-Durchlauf 8 angewendet 19:46: 12 Sätze von Hand → 12 Links auf 11 Seiten (Ausgleichsrechnung, Schwingungen,
  Gravitation, Bewegung, Strom, Temperatur, natürliche Einheiten, Weitere Verteilungen, Messunsicherheit ×2,
  Exponentialfunktion, Zähe Strömungen), zurückgelesen gleich. „Bewegung“ hat kein Skript (nur auf dem Pi). 10 Skripte
  nachgezogen; `pi_vergleich` 15 von 15 gleich (mit den fünf neuen Seiten); zweiter Probelauf 0; 296 Handverweise;
  Werkzeuge gespiegelt. **Stück 9 fertig (19:48).** 371 Seiten, 61 Übungsseiten.
- Die WEITER-Zeile von 19:40 stand über zwei Zeilen und wurde deshalb nicht zur Zeile „Angefangen“; hier von Hand
  nachgezogen (`protokoll.py` erkennt nur eine einzeilige WEITER-Zeile).
- Doku zu Stück 9: Konzept 4e (Zeile 9 fertig 19:48, Absatz „Stück 9 fertig“ mit dem Satz, dass alle neun Stücke
  fertig sind), blockcontent („Was an den Seiten zu den Grundlagen (Stück 9) aufgefallen ist“, vier Lehren),
  `setup.md` privat (fünf IDs, Berichtigung 19:43), Regel (Stand 19:48). `vormerken.sh`: 0 Treffer. Nichts committet.
- **Bauplan Suchmodul (19:51, nach Blick in den Code).** Bestand: Im Backend gibt es noch keine Suchabfrage (kein
  edismax, kein Highlighting); die Suchgewichte stehen schon je Feld im Solr-Manager (`KNOWLEDGE`: title 5, tags 4,
  summary 3). Die Vorlage liegt nicht auf dem Laptop; ihr Highlighting ist in `konzept-file-kern.md` Abschnitt 14
  beschrieben (unified, Fundstelle zwischen zwei Markierzeichen, Ausschnitt geht mit zum Client). Schritte, je für sich
  fertig: (1) generischer Such-Baustein im Paket `solr` (qf aus den Suchgewichten der Felddefinitionen, Filter,
  Highlighting), damit die Dateisuche ihn später auch nimmt; (2) Feld `searchText` (TEXT_SUCHE, gespeichert, „Wer
  liest“ leer, Suchgewicht 1) über den Solr-Manager, gefüllt vom Backend aus dem Inhalt ohne Formeln, Links und
  Fettdruck (`KnowledgeContentReader`); (3) `POST /api/share/knowledge-page/search`; (4) alle Seiten einmal mit
  unverändertem Inhalt speichern, damit `searchText` gefüllt wird; Schlagworte aller Seiten prüfen; (5) Frontend:
  `/wissen` mit Suchfeld und Treffern (Suchbegriff in der Adresse `?suche=`), ohne Suchbegriff die Rubriken; Link
  „Wissensdatenbank“ im Kopf jeder Seite. Auf den Pi kommt der Code nur über Git: Commit und Push macht der Nutzer.
- 19:52 Entwurf Schritt (1), nach dem Lesen von `SolrDocumentFieldService`, `SolrDocumentService`, `SolrFieldType`,
  `application.yaml` (Suchgewicht −1 = nicht durchsucht, 0 bis 10 = Faktor in `qf`, steht dort schon) und
  `KnowledgePageService` (Inhalt geändert → `equationGuids` neu; dort kommt `searchText` dazu):
  `SolrDocumentFieldService.getSearchFieldWeights(core)` (Felder mit Gewicht ≥ 0 und indexiert, dazu ihr
  Ngram-Zwilling mit demselben Gewicht); neuer `SolrSearchService.createSearchQueryParams(core, Suchtext,
  Highlight-Felder)` (edismax, qf, tie, mm, hl unified mit zwei Markierzeichen, Ausschnittlänge; Werte in
  `gebiter.solr.search.*`); `SolrDocumentService.searchSolrDocuments` liefert `SolrSearchPage` (Dokumente +
  Highlighting je id, Record im dto-Paket). Der Aufrufer ergänzt fq, fl, rows.
- 19:55 Schritt (1) gebaut, kompiliert ohne Fehler (`./mvnw -o compile`): `application.yaml` `gebiter.solr.search.*`
  (Parser edismax, Highlighting unified, höchstens 200 Zeichen und 50 Treffer, tie 0,1, mm 100%, Markierzeichen
  U+0002/U+0003, Ausschnitt 180 Zeichen); `solr/dto/SolrSearchPage`; `SolrDocumentFieldService.getSearchFieldWeights`;
  `SolrDocumentService.searchSolrDocuments`; neu `solr/service/SolrSearchService` (`createSearchQueryParams`,
  `searchSolrDocuments`). Noch nicht auf dem Pi (Code nur über Git).
- 19:57 Schritt (2) gebaut, kompiliert: `gebiter.knowledge.field.search-text: searchText`;
  `gebiter.knowledge.content.*` um Titel-, Text- und Listenschlüssel, Muster für Formel, Gleichungsverweis, Fettdruck,
  Link und den Platzhalter „…“ für Formeln; `KnowledgeContentReader.readSearchText`; `KnowledgePageService` setzt
  `searchText` beim Anlegen und wenn sich der Inhalt ändert (Backend-Feld, nie vom Client). Mit einem Wegwerf-Programm
  an „Messgeräte …“ geprüft: 74 Zeilen, keine `$`, `[[`, `**`, `](/` mehr, Links nur mit Text. Reihenfolge auf dem
  Pi: ERST das Feld im Solr-Manager anlegen, DANN das neue Backend, sonst scheitert jedes Speichern an einem
  unbekannten Feld.
- 19:59 Schritt (3) gebaut, kompiliert: Records `KnowledgePageSearchRequest` (`language`, `searchText`),
  `KnowledgePageSearchHit` (Feld-Map ohne Inhalt + je Feld ein Ausschnitt), `KnowledgePageSearchResult` (`foundCount`,
  `hits`); `KnowledgePageService.searchPublishedKnowledgePages` (nur PUBLISHED, Sprache aktiv, Ausschnitte aus
  title, summary, searchText); `POST /api/share/knowledge-page/search`. Abfrage nur lesend direkt gegen Solr auf dem Pi
  geprüft (Skript im Scratchpad, Zugang aus `.env`, nicht ausgegeben): „Brewster Winkel“ → 4 Treffer, die
  Polarisationsseite vorn (Score 42 gegen 11), Fundstellen zwischen U+0002/U+0003. **Panne:** Beim Suchen in
  `docu/setup.md` nach „/solr/“ wurden zwei Zeilen mit dem Solr-Kennwort ausgegeben (Filter griff nicht); dem Nutzer
  melden. Künftig in `setup.md` nur zählen oder nach festen Schlüsseln suchen.
- 20:00 Entwurf Frontend nach dem Lesen (`KnowledgeStartPage` leitet heute nur zur ersten Rubrik um; im Subheader ist
  „Wissensdatenbank“ nur Text; `useUrlTextParam`, `useCachedLoadedData`, Origin aus `navigation/`; Konzept
  Navigation: zentrale Suche mit `?q=`): Deutung von „wissensdatenbank verlinken“: „Wissensdatenbank“ im Subheader
  wird Link auf `/wissen`, die Hauptseite mit der Suche. `/wissen`: Suchfeld (`?q=`, REPLACE nach Tipp-Pause), ohne
  Suchtext Kacheln der Rubriken, mit Suchtext die Treffer (`useCachedLoadedData('KNOWLEDGE_SEARCH', …)`) mit Art,
  Titel, Ort (Rubrik › Kapitel) und Ausschnitt; ein Treffer öffnet die Seite mit Origin „Suche“. Global:
  `solr/solrSearchHighlight.ts` (Markierzeichen wie `gebiter.solr.search.highlight-*`), `components/HighlightSnippet.tsx`.
- 20:08 Frontend gebaut (Typprüfung und `npm run build` ohne Fehler): `KnowledgeStartPage` ist die Hauptseite mit
  Suchfeld (`?q=`), Kacheln der Rubriken ohne Suchtext, Treffer mit Suchtext (`KnowledgeSearchHitList`);
  „Wissensdatenbank“ im Subheader ist Link auf `/wissen`; global `components/HighlightSnippet.tsx`,
  `solr/solrSearchHighlight.ts`; Typen und `searchPublishedKnowledgePages` im Hook; `searchText` auch im
  `KnowledgeSolrFieldNameSet` (Backend und Frontend), damit kein Feldname im Frontend steht; Texte, CSS (base + Theme).
  Mit der lokalen Vorschau (Ersatz-Suche im Scratchpad-Werkzeug `vorschau.py`) angesehen: Kacheln, Trefferliste mit
  markierter Fundstelle, Link im Subheader. Doku: `solr-cores/KNOWLEDGE.md` (geplantes Feld, Abschnitt „Suche“,
  Endpunkt, Verwendung), `solr-cores/README.md` („Freitextsuche“), `konzept-file-kern.md` Abschnitt 14.
- 20:08 Bericht an den Nutzer: Stücke 8 und 9 fertig, Suchmodul gebaut und vorgemerkt; Fragen: (1) Link im
  Subheader so gemeint? (2) Push?

## 2026-12-02 06:36 – Nachricht: Matrizen prüfen und ergänzen, Suche, Kern-Teilchen-Astro gründlicher

- Ansage (wörtlich): „prüfe auch ob wir hermitsche matrizen drin haben, inverse berechnen, generelle matrixrechnungen
  und die relation wo wir das in der physik brauchen, also arum haben wir ja überhaupt die mathematik um etwas in der
  physik beschreiben zu können. in einem deutlich späteren schritt will ich ja zu den ganzen seiten auch noch
  implementierungen haben, die das in einer schönen simulation oder sonstigen coolen berechnung grafisch darstellen,
  aber das nur als ausblick, so langsam dürfte es auch sinnvoller sein, wenn du sicherstellst dass die ganzen seiten
  genügend repräsentative schlagworte haben und wir ein suchmodul machen, dass in der wissensdatenbank sucht. das ist
  ja auch der hauptgag warum wir das in einem solr kern ablegen, dass wir eine pfeilschnelle solr volltextsuche haben.
  sprich normale worte nur bei einem voll match und die schlagworte mit edge n gram aufgearbeitet. zurück zur matrix,
  auch erklährt haben was selbsadjungiert ist und auch immer was das jeweils dann für rechnungen und umstellungen
  bedeutet da bitte alle kniffe die es zur matrix rechnung gibt. du hast auch bei KTA die ganzen elementarteilchen
  spinerhaltungen und co vergessen, das war SCHLAMPIG!!!! schau da bei anderen unis was die alle im modul kert teilchen
  astro alles haben. ich meine da war auch was mit ko und kontravarianten matrizenrechnungen. für alles gilt prüfe o es
  schon da ist, ich habe noch nicht alle seiten durchgearbeitet / mach weiter“
- Plan: (1) „Kernaufbau und Bindungsenergie“ fertig prüfen und anlegen (war geschrieben). (2) Bestand Matrizen prüfen
  (hermitesch, selbstadjungiert, Inverse, Rechenregeln, Bezug zur Physik, ko- und kontravariant), fehlende Seiten
  schreiben. (3) Modulinhalte von Kern-, Teilchen- und Astrophysik an Universitäten nachsehen (nur als Themenliste,
  nichts übernehmen), Plan für Stück 5 vollständig machen (Quantenzahlen, Spin, Erhaltungssätze, Symmetrien, …).
  (4) Ausblick Simulationen und Wunsch Suchmodul (Volltext nur bei vollem Wort, Schlagworte mit Edge-N-Gram) in die
  Regeln; Reihenfolge der Suche beim Nutzer erfragen.
- **Seite fertig 06:39**: „Kernaufbau und Bindungsenergie“ (`seite_kp_bindung.py`, Key
  `KERNAUFBAU_UND_BINDUNGSENERGIE`; k1, k2): Nukleonen und Nuklidkarte, Bindungsenergie aus dem Massendefekt (Fe-56:
  492 MeV, 8,79 je Nukleon; Helium-Beispiel bleibt auf „Energie und Masse“), Tröpfchenmodell mit Figur (B/A nach
  Weizsäcker gegen gemessene Werte, A per Regler, Beiträge der Glieder), Kernkraft und magische Zahlen, sechs Aufgaben.
  Formel in Python an bekannten Kernen geprüft (Fe 8,85/8,79; Pb 7,86/7,87; U 7,62/7,57); in Aufgabe 2 hatte ich das
  Coulomb-Glied falsch (1003 statt 961 MeV), vor dem Anlegen berichtigt.
- Seite auf dem Pi angelegt 06:39 (eine Anmeldung, abgemeldet 204): `KERNAUFBAU_UND_BINDUNGSENERGIE`,
  veröffentlicht, 2 `equationGuids` (`01a23543-8940-7afb-9f6d-8521b36f8fb8_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: NICHT ANGESEHEN; 289 Seiten im Kern.
- Außenansicht beim Anlegen scheiterte am Bildschirmfoto (TypeError), Probe: Figur gezeichnet. `ansehen.py` fängt
  ein gescheitertes Bildschirmfoto jetzt ab und schreibt den Stand als letzte Zeile (gespiegelt).
- **Bestand Matrizen (06:45, alle 289 Seiten neu geladen und durchsucht):** Inverse vorhanden („Inverse Matrix“: 2×2,
  Gauß-Jordan, Regeln; Übungen). Rechenregeln nur knapp („Matrizen und Matrizenprodukt“); es fehlen Spur, Blockmatrizen,
  Potenzen, Adjunkte und Cayley-Hamilton für die Inverse, Neumann-Reihe, Matrixgleichungen als Sammlung. Hermitesch,
  selbstadjungiert, adjungiert, unitär nur in Nebensätzen. Ko- und kontravariant: Grundidee und Metrik auf
  „Vierervektoren“; Summenkonvention, Kronecker-Delta, Levi-Civita, Dualbasis, Tensoren als Mathematik fehlen.
  Plan (Lineare Algebra 1):
  1. `RECHENREGELN_UND_KNIFFE_DER_MATRIZENRECHNUNG` „Rechenregeln und Kniffe der Matrizenrechnung“ (Matrizen, Platz 3).
  2. `ADJUNGIERTE_HERMITESCHE_UND_UNITAERE_MATRIZEN` „Adjungierte, hermitesche und unitäre Matrizen“ (Skalarprodukt und
     Orthogonalität, Platz 5; Übungen rücken auf 6).
  3. `MATRIZEN_IN_DER_PHYSIK` „Wo Matrizen in der Physik vorkommen“ (Matrizen, Platz 4; Übersicht mit Beispielen und
     Links auf die Physikseiten).
  4. Neues Unterkapitel `TENSOREN` „Indexschreibweise und Tensoren“: Summenkonvention, Kronecker- und Levi-Civita-Symbol;
     Dualbasis und ko-/kontravariante Komponenten (Grundidee bleibt auf „Vierervektoren“, verlinkt); Tensoren; Übungen.
  Danach Kern-, Teilchen- und Astrophysik (Modulinhalte nachsehen).
- **Seite fertig 06:50**: „Rechenregeln und Kniffe der Matrizenrechnung“ (`seite_mat_kniffe.py`, Key
  `RECHENREGELN_UND_KNIFFE_DER_MATRIZENRECHNUNG`; k1–k10): Grundregeln als Liste mit Links (nichts doppelt), Spur und
  zyklisches Vertauschen, symmetrischer/antisymmetrischer Teil, Inverse ohne Gauß (Cayley-Hamilton), Neumann-Reihe mit
  Figur (Teilsummen per Regler, in Python geprüft), Blockmatrizen und Schur-Komplement, Sherman-Morrison, Matrixgleichungen
  und Kommutatoren, je Abschnitt ein Physik-Hinweis, sechs Aufgaben. Zahlen in der Figur erst nur zweistellig (Abstand
  „0“), jetzt drei bzw. vier Stellen.
- Seite auf dem Pi angelegt 06:50 (eine Anmeldung, abgemeldet 204): `RECHENREGELN_UND_KNIFFE_DER_MATRIZENRECHNUNG`,
  veröffentlicht, 10 `equationGuids` (`01a2354e-1a8b-7100-bf79-cf4822a5a507_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 10 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 290 Seiten im Kern.
- **Seite fertig 06:55**: „Adjungierte, hermitesche und unitäre Matrizen“ (`seite_sp_hermitesch.py`, Key
  `ADJUNGIERTE_HERMITESCHE_UND_UNITAERE_MATRIZEN`; h1–h6): komplexes Skalarprodukt, Adjungierte mit Regeln,
  selbstadjungiert = hermitesch (Hinweis zum Unterschied bei Operatoren), unitär und e^(−iHt) mit Figur (Eigenwerte
  von H auf der reellen Achse, von U auf dem Einheitskreis, t per Regler), normale Matrizen, ein eigener Abschnitt
  „Was man damit rechnen und umstellen darf“, Physik-Abschnitt, sechs Aufgaben (Beispiele in Python geprüft). In
  Figurtexten macht JSXGraph aus ^ eine Hochstellung: exp(…) geschrieben.
- Seite auf dem Pi angelegt 06:55 (eine Anmeldung, abgemeldet 204): `ADJUNGIERTE_HERMITESCHE_UND_UNITAERE_MATRIZEN`,
  veröffentlicht, 6 `equationGuids` (`01a23552-4afe-7d1e-9650-f52e25cb8950_de`), Platz 5. Von außen ohne Anmeldung
  angesehen: 6 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 291 Seiten im Kern.
- **Seite fertig 07:00**: „Wo Matrizen in der Physik vorkommen“ (`seite_mat_physik.py`, Key `MATRIZEN_IN_DER_PHYSIK`;
  p1–p5): drei Grundaufgaben (Gleichungssystem, Koordinatenwechsel, Eigenwertproblem) mit je einem Beispiel
  (Netzwerk, Drehung und Lorentz mit Rapidität, gekoppelte Pendel und Hauptachsen, Zwei-Niveau-System mit Figur der
  vermiedenen Kreuzung, Δ per Regler) und Links auf 23 Seiten, sechs Aufgaben. Figur erst mit falschem
  Seitenverhältnis (0,99 statt 0,71, Steigung der Diagonale verzerrt), berichtigt; Werte wie in Python (Δ = −4:
  −4,24/0,24, 5 %; Δ = 1: −0,62/1,62, 72 %).
- Seite auf dem Pi angelegt 07:00 (eine Anmeldung, abgemeldet 204): `MATRIZEN_IN_DER_PHYSIK`, veröffentlicht, 5
  `equationGuids` (`01a23557-427e-79f4-a3de-cbe27b4b9476_de`), Platz 4. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 292 Seiten im Kern.
- Unterkapitel angelegt 07:04 (`pi_gliederung.py`, eine Anmeldung, abgemeldet 204):
  `MATHE/LINEARE_ALGEBRA_EINS/TENSOREN` „Indexschreibweise und Tensoren“ (id 75), als neuntes Unterkapitel.
- **Seite fertig 07:07**: „Summenkonvention, Kronecker-Delta und Levi-Civita-Symbol“ (`seite_te_index.py`, Key
  `SUMMENKONVENTION_KRONECKER_UND_LEVI_CIVITA`; i1–i7): Summenkonvention mit Regeln, Kronecker-Delta, Levi-Civita für
  Kreuzprodukt, Spatprodukt und Determinante, Figur (ε_ijk als Matrix bei festem k, k per Regler, in allen drei
  Stellungen geprüft), Epsilon-Delta-Identität mit doppeltem Kreuzprodukt, symmetrisch mal antisymmetrisch, Physik
  (Drehimpuls, Vertauschungsrelationen), sechs Aufgaben.
- Seite auf dem Pi angelegt 07:07 (eine Anmeldung, abgemeldet 204): `SUMMENKONVENTION_KRONECKER_UND_LEVI_CIVITA`,
  veröffentlicht, 7 `equationGuids` (`01a2355d-4279-7b1a-a1f6-04f434fe6d76_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 7 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 293 Seiten im Kern.
- **Seite fertig 07:11**: „Dualbasis: ko- und kontravariante Komponenten“ (`seite_te_dual.py`, Key
  `DUALBASIS_KO_UND_KONTRAVARIANT`; d1–d6): Dualbasis, beide Komponentenarten als Skalarprodukte, inverse Metrik,
  Kreuzprodukt-Formel (reziprokes Gitter verlinkt), Basiswechsel in Matrixform (oben mit S⁻¹, unten mit S), Einordnung
  physikalischer Größen (Gradient kovariant, Polarkoordinaten), Figur (schiefe Basis und Dualbasis, Winkel per Regler),
  sechs Aufgaben. Grundidee und Bild der zwei Komponentenarten bleiben auf „Vierervektoren“ (verlinkt, nicht wiederholt).
- Seite auf dem Pi angelegt 07:11 (eine Anmeldung, abgemeldet 204): `DUALBASIS_KO_UND_KONTRAVARIANT`,
  veröffentlicht, 6 `equationGuids` (`01a23561-43ff-7076-b530-c6d7692c2509_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 6 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 294 Seiten im Kern.
- **Seite fertig 07:16**: „Tensoren und ihr Verhalten beim Basiswechsel“ (`seite_te_tensoren.py`, Key
  `TENSOREN_UND_BASISWECHSEL`; t1–t5): Stufe, Umrechnen beim Drehen (T′ = R T Rᵀ) mit Figur (symmetrischer Tensor als
  Ellipse, Achsen per Regler, Komponenten ändern sich, Spur und Determinante nicht, Hauptachsen bei 31,7°), lineare
  Abbildung (S⁻¹AS) gegen Bilinearform (SᵀgS), äußeres Produkt, Verjüngen, Quotientenregel, Tensoren der Physik
  (Trägheitstensor mit Formel, Spannung, Leitfähigkeit, Relativität), sechs Aufgaben. Trägheits-, Spannungs- und
  allgemeine Tensoren gab es im Bestand nicht (geprüft).
- Seite auf dem Pi angelegt 07:16 (eine Anmeldung, abgemeldet 204): `TENSOREN_UND_BASISWECHSEL`, veröffentlicht, 5
  `equationGuids` (`01a23565-9a76-7eb1-b53e-97bfbc647ffe_de`), Platz 3. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 295 Seiten im Kern.
- **Seite fertig 07:19**: „Übungen: Indexschreibweise und Tensoren“ (`seite_ueb_tensoren.py`, Key
  `UEBUNGEN_INDEXSCHREIBWEISE_UND_TENSOREN`, `EXERCISE`; x3, e3 als Gleichungen): 16 Aufgaben in vier Typen
  (Indexschreibweise, Levi-Civita, Dualbasis und Basiswechsel, Tensoren), Zahlen in Python nachgerechnet.
- Seite auf dem Pi angelegt 07:19 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_INDEXSCHREIBWEISE_UND_TENSOREN`,
  veröffentlicht, 2 `equationGuids` (`01a23568-65ad-747c-b1bf-410a8bd97ec2_de`), Platz 4, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 2 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 296 Seiten im Kern.
- Link-Durchlauf Matrizen und Tensoren, angewendet 07:35: 16 Handverweise (Block „# Matrizen, hermitesch, Tensoren
  (2026-12-02 07:21)“, jetzt 184) auf Matrizenprodukt, Inverse Matrix, Spektralsatz, Skalarprodukte und Normen,
  Postulate, Spin, Vierervektoren ×2, Metrik und Abstand, Feldstärketensor, Koordinaten und Basiswechsel,
  Charakteristisches Polynom, Kreuzprodukt, Drehbewegung, Reziprokes Gitter, Spannung/Dehnung; 15 Seiten geändert,
  zurückgelesen gleich. In 11 Skripten nachgezogen (vier Seiten ohne Skript). Offen: zweiter Probelauf (erst
  Zeitgrenze, dann Internet weg: „Temporary failure in name resolution“, 07:43) und Vergleich der 19 Skripte mit
  dem Pi (`skripte_matrix.txt` im Arbeitsordner, Werkzeuge gespiegelt).
- Netz wieder da (07:4x): zweiter Probelauf 0; Vergleich der 19 Skripte (neue Matrizen- und Tensorseiten, berührte
  ältere, Kernaufbau) mit dem Pi: 19 von 19 gleich. **Matrizen-Teil fertig**: 7 neue Seiten (Rechenregeln und Kniffe,
  Wo Matrizen in der Physik vorkommen, Adjungierte/hermitesche/unitäre Matrizen, Unterkapitel Indexschreibweise und
  Tensoren mit Summenkonvention/Levi-Civita, Dualbasis, Tensoren, Übungen); 296 Seiten, 49 Übungsseiten.
- Doku zum Matrizen-Teil nachgezogen (08:02): Konzept 4e „Nachtrag Lineare Algebra 1“, `blockcontent.md` (Lehren:
  ^ und _ in Figurtexten, zahl() zweistellig, Seitenverhältnis, Bestand zuerst, Netzausfall), `setup.md` (privater
  Block mit allen IDs), Stand in der Regel; vorgemerkt, 0 Treffer geheimer Werte.
- **Themenlisten Kern-, Teilchen- und Astrophysik (08:08)**, nur als Anregung gelesen: Heidelberg (Gliederung „Physik V“
  2006/07 und Skript „Physik V – PEP4“), Ulm und Marburg (Modul „Kern-, Teilchen- und Astrophysik“), BTU Cottbus
  („Kern- und Teilchenphysik, Kosmologie“, „Teilchen- und Astroteilchenphysik“), Göttingen (Astrophysik). HU Berlin
  sperrt Programme aus (nicht umgangen). Bestand: Teilchenphysik fehlt ganz (Quark, Lepton, Hadron, Isospin, Parität
  als Symmetrie, Feynman, Gluon, Higgs, W/Z, Neutrinooszillation: 0 Treffer); Kernphysik nur Radioaktivität,
  Zerfallsketten, Kernaufbau; Astrophysik nur über die ART-Seiten (Schwarzschild, Friedmann, Gravitationswellen).
  Auch die Werkzeuge der Quantenmechanik fehlen: Addition von Drehimpulsen (Clebsch-Gordan) und Fermis Goldene Regel.
- **Plan Stück 5 (Reihenfolge des Schreibens):**
  1. Quantenmechanik: „Addition von Drehimpulsen“ (nach „Spin und Stern-Gerlach-Versuch“; Gesamtdrehimpuls der
     Feinstruktur verlinkt), „Zeitabhängige Störung und Fermis Goldene Regel“ (nach „Zeeman-Effekt“).
  2. Neues Unterkapitel „Werkzeuge und Messmethoden“ (erstes im Kapitel): „Natürliche Einheiten und relativistische
     Kinematik“ (Schwerpunktsenergie, Schwelle; Stöße bleiben auf „Energie und Masse“), „Wirkungsquerschnitt,
     Zerfallsbreite und Resonanzen“ (Luminosität, Breit-Wigner; Linienbreite verlinkt).
  3. Teilchenphysik: „Der Teilchenzoo: Leptonen, Quarks und Austauschteilchen“, „Erhaltungssätze: Ladung, Baryonen- und
     Leptonenzahl, Drehimpuls und Spin“, „Feynman-Diagramme“, „Isospin“, „Das Quarkmodell: Mesonen und Baryonen“,
     „Parität, Ladungskonjugation und CP-Verletzung“, „Übungen: Erhaltungssätze und Quarkmodell“, „Starke
     Wechselwirkung: Farbe, Gluonen und tiefinelastische Streuung“, „Schwache Wechselwirkung: W, Z und Quarkmischung“,
     „Neutrinos und Neutrinooszillation“, „Elektroschwache Vereinigung und das Higgs-Boson“, „Übungen: Wechselwirkungen
     und Standardmodell“.
  4. Werkzeuge und Messmethoden weiter: „Wechselwirkung von Strahlung mit Materie“, „Teilchendetektoren“,
     „Teilchenbeschleuniger“, „Übungen: Werkzeuge und Messmethoden“.
  5. Kernphysik 4 bis 11: „Größe der Kerne, Formfaktoren und Kernmomente“, „Kernmodelle: Fermigas und Schalenmodell“,
     „Alpha-, Beta- und Gammazerfall“, „Kernreaktionen“, „Kernspaltung und Reaktor“, „Kernfusion“, „Kernphysik in der
     Medizin: Strahlentherapie, PET und MRT“, „Übungen: Kernphysik“.
  6. Astrophysik: „Sterne beobachten: Helligkeit, Entfernung, Spektralklassen“, „Sternaufbau: Gleichgewicht und
     Energietransport“, „Energiequellen der Sterne: pp-Kette und CNO-Zyklus“, „Sternentwicklung und
     Hertzsprung-Russell-Diagramm“, „Kompakte Objekte: Weiße Zwerge und Neutronensterne“, „Supernovae und die Entstehung
     der Elemente“, „Galaxien und Dunkle Materie“, „Das frühe Universum: Nukleosynthese und Hintergrundstrahlung“,
     „Kosmische Strahlung und Astroteilchenphysik“, „Übungen: Astrophysik“.
  Nur verlinkt, nicht doppelt: Stöße und Paarbildung („Energie und Masse“), Linienbreite und Auswahlregeln
  („Übergänge, Lebensdauer und Einstein-Koeffizienten“), Gamow-Faktor („Potentialstufe und Tunneleffekt“), Fermi-Gas
  („Freies Elektronengas“), Schwarze Löcher, Friedmann, Gravitationswellen (ART), Dosis („Radioaktivität“), Noether
  (Mechanik). Später als Richtung: Relativistische Quantenmechanik (Klein-Gordon, Dirac, γ-Matrizen), Lie-Gruppen
  SU(2)/SU(3) als Mathe-Seite.
- **Seite fertig (gemessen kurz vor 08:19)**: „Addition von Drehimpulsen“ (`seite_qm_drehimpulsaddition.py`, Key `ADDITION_VON_DREHIMPULSEN`;
  d1–d9): Regel für j und m mit Zählprobe, Abzählen der Zustände mit Figur (Gitter |m₁, m₂⟩ und Pyramide der
  Multipletts, 2j₁ und 2j₂ per Regler, bei 0/0, 1/½, 3/2/2 und 3/3 angesehen), Triplett und Singulett, S₁·S₂ aus dem
  Quadrat, Leiteroperatoren, Clebsch-Gordan-Koeffizienten (mit Racah-Formel in Python nachgerechnet), Erhaltung des
  Gesamtdrehimpulses in Zerfällen (Neutrino im Betazerfall, ρ⁰ → π⁺π⁻, Landau-Yang), sechs Aufgaben. In JessieCode
  müssen die Regler VOR den Funktionen stehen, die sie lesen (sonst „undefined“).
- Seite auf dem Pi angelegt 08:19 (eine Anmeldung, abgemeldet 204): `ADDITION_VON_DREHIMPULSEN`, veröffentlicht,
  9 `equationGuids` (`01a2359f-cf61-769c-8396-d39e5210fe02_de`), Platz 15 (Feinstruktur, Zeeman, Übungen rücken auf
  16–18). Von außen ohne Anmeldung angesehen: 9 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 297 Seiten.
- **Seite fertig (gemessen kurz vor 08:26)**: „Zeitabhängige Störung und Fermis Goldene Regel“ (`seite_qm_goldene_regel.py`,
  Key `ZEITABHAENGIGE_STOERUNG_UND_GOLDENE_REGEL`; g1–g8): Ansatz, Koeffizienten in erster Ordnung, konstante Störung
  mit Figur (sin²(ωt/2)/ω², t per Regler; Höhe t²/4, Nullstellen ±2π/t, Fläche πt/2, numerisch geprüft), Goldene
  Regel, periodische Störung, Zustandsdichte freier Teilchen und Photonen, Lebensdauer und Breite Γ = ħ/τ, Grenzen,
  sechs Aufgaben (Breite bei 1 ns 4,1 µeV, Betaspektrum aus dem Phasenraum, Z-Boson 2,6·10⁻²⁵ s).
- Seite auf dem Pi angelegt 08:26 (eine Anmeldung, abgemeldet 204): `ZEITABHAENGIGE_STOERUNG_UND_GOLDENE_REGEL`,
  veröffentlicht, 8 `equationGuids` (`01a235a5-f283-779f-ab61-605461fb1474_de`), Platz 18 (Übungen auf 19). Von außen
  ohne Anmeldung angesehen: 8 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 298 Seiten.
- Unterkapitel angelegt 08:27 (`pi_gliederung.py`, eine Anmeldung, abgemeldet 204):
  `PHYSIK/KERN_TEILCHEN_UND_ASTROPHYSIK/WERKZEUGE_UND_MESSMETHODEN` „Werkzeuge und Messmethoden“ (id 76), als erstes
  Unterkapitel (Reihenfolge 76, 71, 72, 73).
- **Seite fertig (gemessen kurz vor 08:32)**: „Natürliche Einheiten und relativistische Kinematik“
  (`seite_wm_kinematik.py`, Key `NATUERLICHE_EINHEITEN_UND_KINEMATIK`; n1–n8): Einheiten und ħc, natürliche Einheiten,
  invariante Masse (Higgs aus zwei Photonen), Schwerpunktsenergie mit Figur (Kollider gegen feste Scheibe, E per
  Regler, Werte wie in Python), Schwelle (Antiproton 5,63 GeV), Zweikörperzerfall, sechs Aufgaben (π⁰-Schwelle
  144,7 MeV, Λ → pπ⁻ 101 MeV, LHC an fester Scheibe 10¹⁷ eV). Stöße und Paarbildung bleiben auf „Energie und Masse“.
- Seite auf dem Pi angelegt 08:32 (eine Anmeldung, abgemeldet 204): `NATUERLICHE_EINHEITEN_UND_KINEMATIK`,
  veröffentlicht, 8 `equationGuids` (`01a235ab-906b-7aa0-9bde-6d94de871a91_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 8 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 299 Seiten.
- **Seite fertig (gemessen kurz vor 08:39)**: „Wirkungsquerschnitt, Zerfallsbreite und Resonanzen“
  (`seite_wm_wirkungsquerschnitt.py`, Key `WIRKUNGSQUERSCHNITT_UND_RESONANZEN`; w1–w7): Rate und Wirkungsquerschnitt mit
  Größenordnungen, differentiell (Rutherford verlinkt), Luminosität, Schwächung und freie Weglänge, Breit-Wigner mit
  Höhe aus den Spins, Partialbreiten, Z-Resonanz mit Figur (Zahl der Neutrinoarten per Regler, Gipfel 47,6/41,4/36,4 nb
  wie in Python; Hinweis auf die Abstrahlung im Anfangszustand), sechs Aufgaben.
- Seite auf dem Pi angelegt 08:39 (eine Anmeldung, abgemeldet 204): `WIRKUNGSQUERSCHNITT_UND_RESONANZEN`, veröffentlicht,
  7 `equationGuids` (`01a235b1-7617-7e45-86a9-108bc8d35052_de`), Platz 2. Von außen ohne Anmeldung angesehen:
  7 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 300 Seiten.
- **Seite fertig (gemessen kurz vor 08:46)**: „Der Teilchenzoo: Leptonen, Quarks und Austauschteilchen“ (`seite_tp_zoo.py`,
  Key `TEILCHENZOO`; z1–z3): Generationen als Tabelle (ohne `\hline`, das der Formelsatz nicht kennt), Hadronen,
  Massen mit Figur (logarithmisch, Steckbrief je Teilchen per Regler; Listen in JessieCode funktionieren),
  Antiteilchen, vier Wechselwirkungen, Reichweite und Yukawa-Potential, wer was spürt, sechs Aufgaben.
- Seite auf dem Pi angelegt 08:46 (eine Anmeldung, abgemeldet 204): `TEILCHENZOO`, veröffentlicht, 3 `equationGuids`
  (`01a235b7-ed14-7cde-b98f-219972cc5df8_de`), Platz 1. Von außen ohne Anmeldung angesehen: 3 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 301 Seiten.
- **Seite fertig (gemessen kurz vor 08:53)**: „Erhaltungssätze: Ladung, Baryonen- und Leptonenzahl, Drehimpuls und Spin“
  (`seite_tp_erhaltung.py`, Key `ERHALTUNGSSAETZE_DER_TEILCHENPHYSIK`; e1–e7): absolute Erhaltungsgrößen, Strangeness
  und Übersicht stark/elektromagnetisch/schwach, Reaktions-Prüfer als Figur (zwölf Reaktionen, Bilanzen rechnet das
  Skript aus den Quantenzahlen), Drehimpuls und Spin in Reaktionen (gerade Änderung halbzahliger Spins, Spin aus der
  Winkelverteilung, Photonen), Helizität und Unterdrückung π → eν (1,28·10⁻⁴ in Python), sechs Aufgaben.
- Seite auf dem Pi angelegt 08:53 (eine Anmeldung, abgemeldet 204): `ERHALTUNGSSAETZE_DER_TEILCHENPHYSIK`,
  veröffentlicht, 7 `equationGuids` (`01a235be-f064-739d-8b54-79178d44efa0_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 7 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 302 Seiten.
- Frage an den Nutzer (08:56, im Text gestellt): Wann das Suchmodul kommen soll, direkt nach Stück 5 oder erst nach
  den Stücken 6 bis 9. Antwort steht aus; bis dahin weiter an Stück 5.
- **Seite fertig (gemessen kurz vor 09:02)**: „Feynman-Diagramme“ (`seite_tp_feynman.py`, Key `FEYNMAN_DIAGRAMME`;
  f1–f4): Bausteine, Kopplung und Ordnung (Positronium), vier Diagramme als Figur (e⁺e⁻ → μ⁺μ⁻, Møller, Compton,
  Betazerfall; Linien mit NaN-Koordinaten ein- und ausgeblendet), Propagator und Rutherford, Fermi-Konstante und
  g_W = 0,65 (α_W ≈ 1/29, in Python), σ = 4πα²/3s = 86,9 nb/s, Schleifen, sechs Aufgaben. JessieCode kennt kein
  „!=“ (Parse error): nur „==“ verwenden.
- Seite auf dem Pi angelegt 09:02 (eine Anmeldung, abgemeldet 204): `FEYNMAN_DIAGRAMME`, veröffentlicht, 4
  `equationGuids` (`01a235c6-aa9f-7956-a12c-71a56c14db23_de`), Platz 3. Von außen ohne Anmeldung angesehen:
  4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 303 Seiten.
- **Seite fertig (gemessen kurz vor 09:08)**: „Isospin“ (`seite_tp_isospin.py`, Key `ISOSPIN`; i1–i5): Nukleon-Dublett,
  Multipletts, Gell-Mann-Nishijima, Zerlegung mit Clebsch-Gordan (Verweis auf d9 der Drehimpuls-Seite), Amplituden,
  Δ-Resonanz mit Figur (Amplitude I = 1/2 per Regler, am Gipfel 9 : 1 : 2 bzw. 9 : 1,16 : 2,08 wie in Python),
  Brechung (Massen, Spiegelkerne ³H/³He 0,76 MeV), sechs Aufgaben (pp → dπ⁺ doppelt so häufig wie np → dπ⁰).
- Seite auf dem Pi angelegt 09:08 (eine Anmeldung, abgemeldet 204): `ISOSPIN`, veröffentlicht, 5 `equationGuids`
  (`01a235cb-dfbf-768e-8b97-d328ffc50301_de`), Platz 4. Von außen ohne Anmeldung angesehen: 5 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 304 Seiten.
- **Seite fertig (gemessen kurz vor 09:14)**: „Das Quarkmodell: Mesonen und Baryonen“ (`seite_tp_quarkmodell.py`, Key
  `QUARKMODELL`; q1–q5): Quantenzahlen u, d, s, Multipletts 8 ⊕ 1 und 10 ⊕ 8 ⊕ 8 ⊕ 1, Figur mit fünf Multipletts in
  der I₃-S-Ebene (Name, Quarkinhalt, Masse; per Regler), Spins aus der Drehimpulsaddition, Abstandsregel und Ω⁻ (1681
  vorhergesagt, 1672 gemessen), μ_p/μ_n = −3/2 (gemessen −1,46), Δ⁺⁺ und Farbe, schwere Quarks, sechs Aufgaben.
- Seite auf dem Pi angelegt 09:14 (eine Anmeldung, abgemeldet 204): `QUARKMODELL`, veröffentlicht, 5 `equationGuids`
  (`01a235d2-213a-79be-b8e4-3269533b9020_de`), Platz 5. Von außen ohne Anmeldung angesehen: 5 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 305 Seiten.
- **Seite fertig (gemessen kurz vor 09:21)**: „Parität, Ladungskonjugation und CP-Verletzung“ (`seite_tp_paritaet.py`, Key
  `PARITAET_UND_CP_VERLETZUNG`; c1–c6): Parität von Zuständen und Teilchen, Wu-Experiment mit Figur (Verteilung vor
  und nach der Paritätsoperation, a per Regler; erst mit senkrechter Spiegellinie gezeichnet, an der sich aber der
  Spin umkehren müsste: berichtigt), C-Parität (π⁰, Positronium), Neutrinos und CP, neutrale Kaonen und CP-Verletzung,
  Kobayashi-Maskawa, CPT und Materie im Universum, sechs Aufgaben.
- Seite auf dem Pi angelegt 09:21 (eine Anmeldung, abgemeldet 204): `PARITAET_UND_CP_VERLETZUNG`, veröffentlicht,
  6 `equationGuids` (`01a235d7-9a07-7f63-bc31-66bb09bcfb7d_de`), Platz 6. Von außen ohne Anmeldung angesehen:
  6 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 306 Seiten.
- **Seite fertig (gemessen kurz vor 09:24)**: „Übungen: Erhaltungssätze und Quarkmodell“ (`seite_ueb_teilchen1.py`, Key
  `UEBUNGEN_ERHALTUNGSSAETZE_UND_QUARKMODELL`, 16 Aufgaben in fünf Typen, u. a. Entdeckungsreaktion des Ω⁻,
  Δ → Nπ nur mit L = 1, K*⁺ → K⁰π⁺ : K⁺π⁰ = 2 : 1, Gell-Mann-Okubo, Wasserstoff 2s).
- Seite auf dem Pi angelegt 09:24 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_ERHALTUNGSSAETZE_UND_QUARKMODELL`,
  veröffentlicht, 2 `equationGuids` (`01a235da-c012-7b62-8d3a-df5cd2f2a21c_de`), Platz 7, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 2 Gleichungen, keine Fehler; 307 Seiten, 50 Übungsseiten.
- **Seite fertig (gemessen kurz vor 09:29)**: „Starke Wechselwirkung: Farbe, Gluonen und tiefinelastische Streuung“
  (`seite_tp_stark.py`, Key `STARKE_WECHSELWIRKUNG`; s1–s5): Farbe und acht Gluonen, R-Verhältnis mit Figur (Zahl der
  Farben per Regler, ungefähre Messplateaus grau und so beschriftet; N_c = 3 gibt 2,13/3,55/3,90), Potential und
  Confinement, laufende Kopplung (α_s(m_Z) = 0,118 mit Λ = 0,088 GeV in Python), tiefinelastische Streuung, Jets,
  Quark-Gluon-Plasma, sechs Aufgaben.
- Seite auf dem Pi angelegt 09:29 (eine Anmeldung, abgemeldet 204): `STARKE_WECHSELWIRKUNG`, veröffentlicht,
  5 `equationGuids` (`01a235df-bddc-7131-974c-bf7f62d2ee44_de`), Platz 8. Von außen ohne Anmeldung angesehen:
  5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 308 Seiten.
- **Seite fertig (gemessen kurz vor 09:34)**: „Schwache Wechselwirkung: W, Z und Quarkmischung“ (`seite_tp_schwach.py`, Key
  `SCHWACHE_WECHSELWIRKUNG`; w1–w3): geladene Ströme, Myonzerfall (τ = 2,19 µs aus G_F in Python), fünfte Potenz,
  Leptonenuniversalität (τ-Lebensdauer 2,91·10⁻¹³ s vorhergesagt), Cabibbo-Drehung mit Figur (Winkel per Regler),
  CKM-Matrix und Unitarität, neutrale Ströme, W und Z, neun Zerfallskanäle des W, sechs Aufgaben.
- Seite auf dem Pi angelegt 09:34 (eine Anmeldung, abgemeldet 204): `SCHWACHE_WECHSELWIRKUNG`, veröffentlicht,
  3 `equationGuids` (`01a235e4-2ba0-7c18-beca-d787562925fa_de`), Platz 9. Von außen ohne Anmeldung angesehen:
  3 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 309 Seiten.
- **Seite fertig (gemessen kurz vor 09:38)**: „Neutrinos und Neutrinooszillation“ (`seite_tp_neutrinos.py`, Key
  `NEUTRINOS_UND_OSZILLATION`; o1–o4): Nachweis und drei Sorten, Sonnen- und atmosphärische Neutrinos, SNO,
  Oszillation zweier Sorten mit Herleitung, Figur (Überlebenswahrscheinlichkeit über L/E, Mischung und Δm² per
  Regler; erstes Minimum 496 km/GeV wie in Python), PMNS, offene Fragen (KATRIN < 0,45 eV), sechs Aufgaben
  (Schwelle inverser Betazerfall 1,806 MeV, Reaktor 2,0 km, SN 1987A).
- Seite auf dem Pi angelegt 09:38 (eine Anmeldung, abgemeldet 204): `NEUTRINOS_UND_OSZILLATION`, veröffentlicht,
  4 `equationGuids` (`01a235e8-150b-7d3d-9d0c-938bcbee27f8_de`), Platz 10. Von außen ohne Anmeldung angesehen:
  4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 310 Seiten.
- **Seite fertig (gemessen kurz vor 09:43)**: „Elektroschwache Vereinigung und das Higgs-Boson“ (`seite_tp_higgs.py`, Key
  `ELEKTROSCHWACH_UND_HIGGS`; h1–h4): Weinberg-Drehung, sin²θ_W = 0,223, m_W-Vorhersage 80,3 GeV, warum Massen ein
  Problem sind, Higgs-Potential mit Figur (Vorzeichen per Regler, Kugel im Minimum), Massen und Yukawa-Kopplungen
  (v = 246,2 GeV, λ = 0,13 in Python), das Higgs-Boson 2012, Grenzen des Standardmodells, sechs Aufgaben.
- Seite auf dem Pi angelegt 09:43 (eine Anmeldung, abgemeldet 204): `ELEKTROSCHWACH_UND_HIGGS`, veröffentlicht,
  4 `equationGuids` (`01a235ec-b370-7614-8611-68a0eb79263c_de`), Platz 11. Von außen ohne Anmeldung angesehen:
  4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 311 Seiten.
- **Seite fertig (gemessen kurz vor 09:47)**: „Übungen: Wechselwirkungen und Standardmodell“ (`seite_ueb_teilchen2.py`, Key
  `UEBUNGEN_WECHSELWIRKUNGEN_UND_STANDARDMODELL`, 16 Aufgaben in vier Typen, u. a. B-Lebensdauer 1,5 ps aus
  Myonzerfall und |V_cb|, Sonnenneutrinos 6,4·10¹⁰ cm⁻² s⁻¹, goldener Kanal H → 4ℓ).
- Seite auf dem Pi angelegt 09:47 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_WECHSELWIRKUNGEN_UND_STANDARDMODELL`,
  veröffentlicht, 1 `equationGuids` (`01a235ef-8237-7786-9f9f-709648c125b8_de`), Platz 12, Art `EXERCISE`;
  312 Seiten, 51 Übungsseiten. **Teilchenphysik komplett (12 Seiten).**
- **Link-Durchlauf fertig (10:02 angewandt, 10:06 zweiter Probelauf 0):** 18 Sätze von Hand (Block „Kern-/Teilchenphysik,
  Werkzeuge, Drehimpulsaddition, Goldene Regel“ in `pi_seitenlinks.py`, jetzt 202 Handverweise) auf 15 Seiten: Spin,
  Feinstruktur, Mehrelektronenatome (→ Addition von Drehimpulsen), Übergänge (→ Goldene Regel), Radioaktivität (→
  Schwache Wechselwirkung, Neutrinos), Energie und Masse (→ Kinematik, Teilchenzoo), Rutherford (→ Wirkungsquerschnitt,
  Feynman), Kernaufbau (→ Isospin), Adjungierte (→ CKM), Summenkonvention (→ Farbe im Quarkmodell), Noether (→
  Erhaltungssätze), Wo Matrizen … (→ Neutrinooszillation), Gruppen (→ Isospin, Quarkmodell), dazu zwei „nächste Seite“
  auf Teilchenzoo und Isospin benannt. Zurückgelesen 15 von 15 gleich; Skripte nachgezogen; Vergleich 29 von 29
  gleich (Liste `skripte_kta.txt`); 312 Seiten, 51 Übungsseiten. Offen: „Kernaufbau“ nennt eine Seite „Kernspaltung und
  Kernfusion“; die Seite bekommt genau diesen Titel (statt „Kernspaltung und Reaktor“ und „Kernfusion“ getrennt) oder
  der Verweis wird beim Anlegen angepasst.
- Doku nachgezogen (bis 10:08): Konzept 4e (Zeile 5 und Absatz „Stück 5, erster Teil“), `blockcontent.md` (Lehren
  Teilchenphysik: JessieCode-Fallen, NaN-Ausblenden, kein `\hline`, Physik der Figur prüfen), `setup.md` (privater
  Block mit allen IDs), Stand in der Regel; vorgemerkt, 0 Treffer geheimer Werte.
- **Seite fertig (gemessen kurz vor 10:12)**: „Wechselwirkung von Strahlung mit Materie“ (`seite_wm_strahlung.py`, Key
  `STRAHLUNG_UND_MATERIE`; r1–r4): Bethe-Formel mit Figur (Wasser/Blei und βγ per Regler, Minimum 2,05 bzw. 1,14
  MeV cm²/g wie in Python, ohne Dichte-Effekt gekennzeichnet), Reichweite und Bragg-Kurve, Bremsstrahlung und
  Strahlungslänge, Tscherenkow, Photonen, Neutronen, sechs Aufgaben. Nennt „Teilchendetektoren“ (folgt; Link im
  nächsten Durchlauf).
- Seite auf dem Pi angelegt 10:12 (eine Anmeldung, abgemeldet 204): `STRAHLUNG_UND_MATERIE`, veröffentlicht,
  4 `equationGuids` (`01a23606-ae95-7edc-b45b-8295a4417cd5_de`), Platz 3. Von außen ohne Anmeldung angesehen:
  4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 313 Seiten.
- **Seite fertig (gemessen kurz vor 10:17)**: „Teilchendetektoren“ (`seite_wm_detektoren.py`, Key `TEILCHENDETEKTOREN`;
  d1–d4): Gas- und Halbleiterdetektoren, Szintillatoren, Impuls aus der Krümmung mit Figur (zwei Spuren, p und B per
  Regler, r und Pfeilhöhe wie in Python; Feldrichtung erst falsch als ⊙ gezeichnet, nach q v × B auf ⊗ berichtigt;
  Flugzeitformel erst mit c³, berichtigt auf c), Kalorimeter, Teilchen unterscheiden, Detektor am Kollider, sechs
  Aufgaben.
- Seite auf dem Pi angelegt 10:17 (eine Anmeldung, abgemeldet 204): `TEILCHENDETEKTOREN`, veröffentlicht,
  4 `equationGuids` (`01a2360b-a0f8-756a-b65a-d0f780e687b0_de`), Platz 4. Von außen ohne Anmeldung angesehen:
  4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 314 Seiten.
- **Seite fertig (gemessen kurz vor 10:23)**: „Teilchenbeschleuniger“ (`seite_wm_beschleuniger.py`, Key
  `TEILCHENBESCHLEUNIGER`; b1–b4): elektrostatisch und Tandem, Linearbeschleuniger, Zyklotron mit Figur (Spiralbahn
  eines Protons, halbe Umläufe per Regler; Spalt erst senkrecht gezeichnet, berichtigt: waagrecht zwischen den Dosen),
  Synchrotron und Fokussierung, Synchrotronstrahlung (LEP 3,4 GeV, LHC 6,7 keV je Umlauf in Python), Kollider und
  Anwendungen, sechs Aufgaben.
- Seite auf dem Pi angelegt 10:23 (eine Anmeldung, abgemeldet 204): `TEILCHENBESCHLEUNIGER`, veröffentlicht,
  4 `equationGuids` (`01a23610-dc0f-7440-91ea-5013bb23c3f1_de`), Platz 5. Von außen ohne Anmeldung angesehen:
  4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 315 Seiten.
- **Seite fertig (gemessen kurz vor 10:27)**: „Übungen: Werkzeuge und Messmethoden“ (`seite_ueb_werkzeuge.py`, Key
  `UEBUNGEN_WERKZEUGE_UND_MESSMETHODEN`, 16 Aufgaben in fünf Typen, u. a. Z aus zwei Myonen, J/ψ an fester Scheibe
  9400 GeV, pile-up 50, Tscherenkow in Luft 1,4°, Energie im LHC-Strahl 362 MJ).
- Seite auf dem Pi angelegt 10:27 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_WERKZEUGE_UND_MESSMETHODEN`,
  veröffentlicht, 1 `equationGuids` (`01a23614-7f29-7dde-b188-b117da7d7078_de`), Platz 6, Art `EXERCISE`; 316 Seiten,
  52 Übungsseiten. **Werkzeuge und Messmethoden komplett (6 Seiten).**
- **Seite fertig (gemessen kurz vor 10:33)**: „Größe der Kerne, Formfaktoren und Kernmomente“ (`seite_kp_groesse.py`, Key
  `KERNGROESSE_UND_KERNMOMENTE`; g1–g5): Elektronenstreuung und Formfaktor, homogene Kugel mit Figur (|F|²
  logarithmisch, A per Regler; erste Nullstelle qR = 4,49, Blei 14,3° bei 500 MeV wie in Python; Seitenverhältnis
  erst verrechnet, Achsen umskaliert), Radius und Dichte, Fermi-Verteilung, Kernspin, Kernmagneton und NMR,
  Quadrupolmoment, sechs Aufgaben. Nennt „Kernmodelle: Fermigas und Schalenmodell“ (folgt).
- Seite auf dem Pi angelegt 10:33 (eine Anmeldung, abgemeldet 204): `KERNGROESSE_UND_KERNMOMENTE`, veröffentlicht,
  5 `equationGuids` (`01a23619-e816-7eab-b82f-62fa073d81eb_de`), Platz 4. Von außen ohne Anmeldung angesehen:
  5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 317 Seiten.
- **Seite fertig (gemessen kurz vor 10:39)**: „Kernmodelle: Fermigas und Schalenmodell“ (`seite_kp_modelle.py`, Key
  `KERNMODELLE`; m1–m3): Fermigas (p_F 263 MeV/c, E_F 37 MeV), Schalenmodell mit Figur (Niveauschema für N = 0–6,
  Strichlänge = 2j + 1, Farbe = l, Spin-Bahn-Kopplung per Regler; mit D = 0,025 und C = 0,14 ħω liegen die Lücken bei
  2, 8, 20, 28, 50, 82, 126, in Python geprüft und im Skript berechnet), Spin und Parität von ¹⁷O, ⁴¹Ca, ¹⁵N, ²⁰⁹Bi,
  Grenzen, sechs Aufgaben (Asymmetrie aus dem Fermigas).
- Seite auf dem Pi angelegt 10:39 (eine Anmeldung, abgemeldet 204): `KERNMODELLE`, veröffentlicht, 3 `equationGuids`
  (`01a2361f-881b-744d-8fc1-1ebd0c2e51a2_de`), Platz 5. Von außen ohne Anmeldung angesehen: 3 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 318 Seiten.
- **Seite fertig (gemessen kurz vor 10:44)**: „Alpha-, Beta- und Gammazerfall“ (`seite_kp_zerfaelle.py`, Key
  `ALPHA_BETA_GAMMA_ZERFALL`; z1–z5): Q-Werte aus Atommassen, Alphazerfall und Rückstoß, Betaspektrum mit Fermi-Funktion
  als Figur (Art, Q, Z per Regler; Kupfer-64 mittlere Energie 0,19/0,28 MeV wie Python und Literatur), Kurie,
  Auswahlregeln Fermi/Gamow-Teller, Doppelbeta, Gammaübergänge, Isomere, Konversion, sechs Aufgaben.
- Seite auf dem Pi angelegt 10:44 (eine Anmeldung, abgemeldet 204): `ALPHA_BETA_GAMMA_ZERFALL`, veröffentlicht,
  5 `equationGuids` (`01a23624-65de-74b7-8ff1-d4fd0be75920_de`), Platz 6. Von außen ohne Anmeldung angesehen:
  5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 319 Seiten.
- **Seite fertig (gemessen kurz vor 10:50)**: „Kernreaktionen“ (`seite_kp_reaktionen.py`, Key `KERNREAKTIONEN`; r1–r5):
  Schreibweise, Q-Wert, Schwelle, Coulombwall mit Figur (Geschoss und Zielkern per Regler; p+Pb 14,2 MeV, α+U 28,4 MeV
  wie in Python; erst zu hoch gezeichnet, Energieachse gestaucht, Topfwand ergänzt), Compoundkern, Neutronen und
  1/v-Gesetz, Aktivierung, Anwendungen, sechs Aufgaben (Rutherford 1919, Chadwick 1932).
- Seite auf dem Pi angelegt 10:50 (eine Anmeldung, abgemeldet 204): `KERNREAKTIONEN`, veröffentlicht, 5
  `equationGuids` (`01a23629-5825-7349-8c7a-05ed194d90f8_de`), Platz 7. Von außen ohne Anmeldung angesehen:
  5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 320 Seiten.
- **Seite fertig (gemessen kurz vor 10:55)**: „Kernspaltung und Reaktor“ (`seite_kp_spaltung.py`, Key
  `KERNSPALTUNG_UND_REAKTOR`; s1–s3): Entdeckung, Spaltbarriere und Z²/A, warum U-235 thermisch spaltet, Energiebilanz
  und Spaltprodukte, Kettenreaktion mit Figur (prompt gegen verzögert, k per Regler; 0,07 s gegen 55 s wie in
  Python), Vier-Faktor-Formel, Reaktor, Nachzerfallswärme, Abfall, Oklo, sechs Aufgaben.
- Seite auf dem Pi angelegt 10:55 (eine Anmeldung, abgemeldet 204): `KERNSPALTUNG_UND_REAKTOR`, veröffentlicht,
  3 `equationGuids` (`01a2362d-ed7f-7bdf-8d2f-2c5beb106c62_de`), Platz 8. Von außen ohne Anmeldung angesehen:
  3 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 321 Seiten.
- **Seite fertig (gemessen kurz vor 11:00)**: „Kernfusion“ (`seite_kp_fusion.py`, Key `KERNFUSION`; f1–f4): Reaktionen
  und Q-Werte, Coulombwall und Tunneln, Gamow-Fenster mit Figur (kT per Regler; D-T bei 10 keV: E₀ 30,9 keV, Breite
  40,6 keV wie in Python), Lawson-Kriterium, Tokamak/Stellarator/NIF, Fusion in Sternen, sechs Aufgaben.
- Seite auf dem Pi angelegt 11:00 (eine Anmeldung, abgemeldet 204): `KERNFUSION`, veröffentlicht, 4 `equationGuids`
  (`01a23632-9bd1-7419-a847-7a6e7292680a_de`), Platz 9. Von außen ohne Anmeldung angesehen: 4 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 322 Seiten.
- **Seite fertig (gemessen kurz vor 11:05)**: „Kernphysik in der Medizin: Strahlentherapie, PET und MRT“
  (`seite_kp_medizin.py`, Key `KERNPHYSIK_IN_DER_MEDIZIN`; md1–md5): linear-quadratisches Modell und Fraktionierung,
  Strahlentherapie, Tracer, SPECT, PET mit Flugzeit, Therapie mit Nukliden, MRT mit Figur (T1-Erholung dreier Gewebe,
  TR per Regler; 0,81/0,63/0,22 bei 1 s wie in Python), Gradient und Fourier, Dosis im Vergleich, sechs Aufgaben.
  Zahl der Protonen je Liter Wasser erst falsch (10²⁸), berichtigt auf 7·10²⁵.
- Seite auf dem Pi angelegt 11:05 (eine Anmeldung, abgemeldet 204): `KERNPHYSIK_IN_DER_MEDIZIN`, veröffentlicht,
  5 `equationGuids` (`01a23637-3884-7d15-9924-8c47fb432ae1_de`), Platz 10. Von außen ohne Anmeldung angesehen:
  5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 323 Seiten.
- **Seite fertig (gemessen kurz vor 11:10)**: „Übungen: Kernphysik“ (`seite_ueb_kernphysik.py`, Key `UEBUNGEN_KERNPHYSIK`,
  16 Aufgaben in fünf Typen, u. a. Curie aus Radium, Kalium 40 im Körper, Blei 207/209 im Schalenmodell, Natrium 22,
  Schwelle ⁷Li(p,n), Massenverlust der Sonne, Protonentherapie).
- Erster Versuch 11:10: Zeitüberschreitung beim POST (60 s), Abmeldung 204; Seitenliste zweimal geprüft (11:13,
  323 Seiten, Seite nicht da), deshalb ein zweiter Versuch: auf dem Pi angelegt 11:14 (eine Anmeldung, abgemeldet
  204): `UEBUNGEN_KERNPHYSIK`, veröffentlicht, 1 `equationGuids` (`01a2363f-69de-7894-8735-0f40ce48e92f_de`), Platz 11,
  Art `EXERCISE`; 324 Seiten, 53 Übungsseiten (genau eine Seite dazu). **Kernphysik komplett (11 Seiten).**
- **Link-Durchlauf 2 fertig (11:24 angewandt):** 10 Sätze von Hand (Block „Werkzeuge 3-6 und Kernphysik 4-11“, jetzt
  212 Handverweise) auf Kernaufbau (Verweis jetzt auf „Kernspaltung und Reaktor“ und „Kernfusion“, dazu
  Schalenmodell), Radioaktivität (→ Strahlung und Materie, Medizin), Magnetfeld (→ Beschleuniger), Hertzscher Dipol
  (→ Beschleuniger), Tunneleffekt (→ Kernfusion, Zerfälle), Spin (→ Medizin), Rutherford (→ Kerngröße); dazu zwei
  automatische Links auf neuen Seiten. Zurückgelesen 9 von 9 gleich; Skripte nachgezogen; Vergleich 19 von 19 gleich
  (Liste `skripte_kta2.txt`); zweiter Probelauf 0; 324 Seiten, 53 Übungsseiten.
- Doku-Zwischenstand bis 11:31: Konzept 4e („Stück 5, zweiter Teil“), `setup.md` (IDs), Regel-Stand; vorgemerkt, 0 Treffer.
- **Seite fertig (gemessen kurz vor 11:35)**: „Sterne beobachten: Helligkeit, Entfernung, Spektralklassen“
  (`seite_ap_beobachten.py`, Key `STERNE_BEOBACHTEN`; o1–o5): Parallaxe und Parsec, Größenklassen, Entfernungsmodul mit
  Figur (Objekt und Entfernung per Regler; Sonne bei 1 AE −26,7 wie in Python), Leuchtkraft und Wien, Spektralklassen,
  Standardkerzen, sechs Aufgaben. Lehre: `''` für Bogensekunden in Python-Rohstrings trennt den String; `^{\prime\prime}`.
- Seite auf dem Pi angelegt 11:35 (eine Anmeldung, abgemeldet 204): `STERNE_BEOBACHTEN`, veröffentlicht,
  5 `equationGuids` (`01a23652-f139-7734-bdfb-249e3d506dad_de`), Platz 1. Von außen ohne Anmeldung angesehen:
  5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 325 Seiten.
- **Seite fertig (gemessen kurz vor 11:41)**: „Sternaufbau: Gleichgewicht und Energietransport“ (`seite_ap_aufbau.py`, Key
  `STERNAUFBAU`; ss1–ss4): hydrostatisches Gleichgewicht, Virialsatz (2,9 MK mittlere Temperatur), drei Zeitskalen
  (1 h, 3·10⁷ a, 10¹⁰ a), Strahlung als Irrfahrt mit Figur (400 Schritte, feste Saat, Schrittzahl per Regler; Werte
  wie in Python), Konvektion, L ∝ M^3,5, Eddington, sechs Aufgaben.
- Seite auf dem Pi angelegt 11:41 (eine Anmeldung, abgemeldet 204): `STERNAUFBAU`, veröffentlicht, 4 `equationGuids`
  (`01a23658-1665-7877-b983-d940c6c280a8_de`), Platz 2. Von außen ohne Anmeldung angesehen: 4 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 326 Seiten.
- **Seite fertig (gemessen kurz vor 11:46)**: „Energiequellen der Sterne: pp-Kette und CNO-Zyklus“ (`seite_ap_ppcno.py`, Key
  `PP_KETTE_UND_CNO`; pc1–pc5): Bilanz 26,73 MeV, pp-Kette mit Flaschenhals und Zweigen, CNO-Zyklus (\xrightarrow
  geht im Formelsatz) und Stickstoff, Temperaturabhängigkeit mit Figur (T per Regler; Anteil CNO 1,6 %/96,5 % bei
  15,7/25 Mio. K, Schnitt 20,3 Mio. K wie in Python; erst zu flach, senkrecht gestreckt), Heliumbrennen und
  Hoyle-Zustand, sechs Aufgaben.
- Seite auf dem Pi angelegt 11:46 (eine Anmeldung, abgemeldet 204): `PP_KETTE_UND_CNO`, veröffentlicht, 5
  `equationGuids` (`01a2365d-1287-7484-9be3-49c991a13874_de`), Platz 3. Von außen ohne Anmeldung angesehen:
  5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 327 Seiten.
- **Seite fertig (gemessen kurz vor 11:52)**: „Sternentwicklung und Hertzsprung-Russell-Diagramm“ (`seite_ap_hrd.py`, Key
  `STERNENTWICKLUNG_HRD`; h1–h2): HRD als Figur (Linien gleichen Radius, sechs bekannte Sterne, Hauptreihe als
  Näherung, Masse per Regler; 10 M☉: 3160 L☉, 17 200 K, 3·10⁷ a wie in Python; Sirius B mit R = 0,0084 R☉ → 0,025 L☉
  statt widersprüchlicher Tabellenwerte), Lebensdauer, Lebenslauf, schwere Sterne, Sternhaufen, sechs Aufgaben.
- Seite auf dem Pi angelegt 11:52 (eine Anmeldung, abgemeldet 204): `STERNENTWICKLUNG_HRD`, veröffentlicht,
  2 `equationGuids` (`01a23662-2eb7-7119-820a-b46a77ebf4f0_de`), Platz 4. Von außen ohne Anmeldung angesehen:
  2 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 328 Seiten.
- **Seite fertig (gemessen kurz vor 11:57)**: „Kompakte Objekte: Weiße Zwerge und Neutronensterne“ (`seite_ap_kompakt.py`,
  Key `KOMPAKTE_OBJEKTE`; k1–k5): Entartungsdruck, Masse-Radius-Beziehung mit Figur (Näherung nach Nauenberg, Masse per
  Regler; 0,6 M☉ → 8629 km, 0,44 t/cm³ wie in Python), Chandrasekhar-Grenze, Neutronensterne, Pulsare (Krebs 3,8·10⁸ T),
  Verschmelzungen, sechs Aufgaben.
- Seite auf dem Pi angelegt 11:57 (eine Anmeldung, abgemeldet 204): `KOMPAKTE_OBJEKTE`, veröffentlicht, 5
  `equationGuids` (`01a23666-dc54-739c-a69c-d6c75e7dd030_de`), Platz 5. Von außen ohne Anmeldung angesehen:
  5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 329 Seiten.
- **Seite fertig (gemessen kurz vor 12:01)**: „Supernovae und die Entstehung der Elemente“ (`seite_ap_supernovae.py`, Key
  `SUPERNOVAE_UND_NUKLEOSYNTHESE`; sn1–sn2): Kernkollaps und Neutrinos, 1987A, Typ Ia mit Figur (Leistung aus Ni-56 und
  Co-56, Bateman, Nickelmasse per Regler; nach 100 d 3,5·10³⁵ W wie in Python; erst Tage gegen Zehnerpotenzen ohne
  Umrechnung und Hochzahlen mit ^, beides berichtigt: y = 50 (log P − 33,5), Hochzahlen als Unicode), Elemente bis
  Eisen, s- und r-Prozess, Kilonova, sechs Aufgaben.
- Seite auf dem Pi angelegt 12:01 (eine Anmeldung, abgemeldet 204): `SUPERNOVAE_UND_NUKLEOSYNTHESE`, veröffentlicht,
  2 `equationGuids` (`01a2366a-aabc-7082-b01e-c0b50bf2b300_de`), Platz 6. Von außen ohne Anmeldung angesehen:
  2 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 330 Seiten.
- **Seite fertig (gemessen kurz vor 12:06)**: „Galaxien und Dunkle Materie“ (`seite_ap_galaxien.py`, Key
  `GALAXIEN_UND_DUNKLE_MATERIE`; ga1–ga2): Milchstraße und Sgr A*, Galaxienarten, Rotationskurve mit Figur (Hernquist plus
  pseudoisothermer Halo, Halo per Regler; 205 km/s bei der Sonne, 98 km/s bei 40 kpc ohne Halo wie in Python), Haufen,
  Linsen, Geschosshaufen, Kandidaten, sechs Aufgaben.
- Seite auf dem Pi angelegt 12:06 (eine Anmeldung, abgemeldet 204): `GALAXIEN_UND_DUNKLE_MATERIE`, veröffentlicht,
  2 `equationGuids` (`01a2366e-a7e5-711e-83f0-eac17ab24273_de`), Platz 7. Von außen ohne Anmeldung angesehen:
  2 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 331 Seiten.
- 12:14 Astrophysik 8 „Das frühe Universum: Nukleosynthese und Hintergrundstrahlung“ auf dem Pi angelegt (eine Anmeldung, abgemeldet 204): `FRUEHES_UNIVERSUM`, veröffentlicht, 4 Gleichungen, Platz 8. Figur Heliumanteil über der Zahl der Neutrinoarten geprüft (N = 3 → 0,247 im Messband, N = 4 → 0,26). Gleichung (2) bei 760 px verkleinert, mit `aligned` geteilt, danach nichts verkleinert. Von außen ohne Anmeldung: 1 von 1 Figuren gezeichnet, keine Fehler; 332 Seiten im Kern.
- Vorher geprüft (12:16): GZK, IceCube, Knie, Fermi-Beschleunigung, Gammablitze, Neutrinoastronomie gab es nirgends; Höhenstrahlung, Myonen, Tscherenkow und Schauer gibt es auf „Zeitdilatation …“, „Wechselwirkung von Strahlung mit Materie“, „Teilchendetektoren“ und werden nur verlinkt.
- 12:32 Astrophysik 9 „Kosmische Strahlung und Astroteilchenphysik“ auf dem Pi angelegt (eine Anmeldung, abgemeldet 204): `KOSMISCHE_STRAHLUNG` (`seite_ap_kosmisch.py`; ks1–ks8), veröffentlicht, 8 Gleichungen, Platz 9. Zwei Figuren: Fluss über E mit Zählraten (Modell 1,06·10⁴ (E/GeV)^−1,7, Knie 4·10¹⁵, Knöchel 5·10¹⁸, Abbruch; bei 10¹⁹ eV 1 je km² in 4,94 Jahren wie in Python) und Schauerprofil nach Greisen (10¹⁵ eV: Xmax 602 g/cm², Nmax 9,04·10⁵; 10²⁰ eV: 1028 g/cm²). Gleichung (1) bei 760 px verkleinert, mit `aligned` geteilt. Von außen ohne Anmeldung: 2 von 2 Figuren gezeichnet, keine Fehler; 333 Seiten im Kern.
- 12:40 Beim Planen der Übungen geprüft: Sternentstehung (Jeans-Masse, Freifallzeit, Protostern, Hayashi, Braune Zwerge, Anfangsmassenfunktion), Staub/Extinktion und interstellares Medium gibt es auf keiner Seite (nur „Rayleigh-Jeans“ und die 21-cm-Linie auf „Addition von Drehimpulsen“). Fester Bestandteil der Astro-Teile in KTA-Modulen, also nachgeholt: neue Seite „Interstellares Medium und Sternentstehung“ (`STERNENTSTEHUNG`, `seite_ap_entstehung.py`, is1–is5, Figur Jeans-Masse über der Dichte, Regler T und n; geprüft 10 K/10⁴ → 5,38 M☉, 100 K/10⁶ → 17 M☉). Platz 4 vor dem HRD; Plätze sind Ränge, die folgenden Seiten rücken um eins nach. Gleichung (3) bei 760 px geteilt.
- 12:42 `STERNENTSTEHUNG` auf dem Pi angelegt (eine Anmeldung, abgemeldet 204), veröffentlicht, 5 Gleichungen, Platz 4; Reihenfolge nachgelesen: 1 Sterne beobachten, 2 Sternaufbau, 3 pp/CNO, 4 Sternentstehung, 5 HRD, 6 Kompakte Objekte, 7 Supernovae, 8 Galaxien, 9 Frühes Universum, 10 Kosmische Strahlung. Von außen ohne Anmeldung: 1 von 1 Figuren gezeichnet, keine Fehler; 334 Seiten im Kern.
- 12:48 „Übungen: Astrophysik“ auf dem Pi angelegt (eine Anmeldung, abgemeldet 204): `UEBUNGEN_ASTROPHYSIK` (`seite_ueb_astrophysik.py`, u1–u16, fünf Typen), veröffentlicht, Art `EXERCISE`, 2 Gleichungen, Platz 11. Alle Ergebnisse vorher in Python gerechnet (Sirius 2,06 + 1,03 M☉, Wega M = 0,73/m = 0,16, Strahlungsdruck 5·10⁻⁴, Sonne 1,0·10¹⁰ a, Krebspulsar 4,5·10³¹ W/τ 1260 a, z = 0,235, Akkretion 0,17, Sgr A* 4,3·10⁶ M☉, 411 cm⁻³, T_ν 1,95 K, kosmische Strahlung 3 % der SN-Leistung, 18 TeV, GRB 1,2·10⁴⁵ J). Von außen ohne Anmeldung: keine Fehler; 335 Seiten, 54 Übungsseiten. Damit sind alle 11 Seiten Astrophysik da.
- 13:05 Link-Durchlauf 3: 21 Handverweise älterer Seiten auf die neuen Astro-Seiten in `pi_seitenlinks.py` (Block „Astrophysik: Verweise älterer Seiten …“), Probelauf: 27 neue Links auf 23 Seiten, 21 von 21 Handverweisen greifen. Jetzt `--anwenden`.
- 13:09 erstes `--anwenden` brach in der Lesephase an der Namensauflösung ab (Netzausfall), vor der Anmeldung, nichts geschrieben; 13:09–13:14 neu gestartet: 23 Seiten geändert, 0 Fehler, 23 von 23 zurückgelesen und gleich (eine Anmeldung, abgemeldet 204).
- 13:15 20 Skripte nachgezogen (art_einstein, art_kosmologie, art_schwarzschild, art_tests, art_wellen, kp_bindung, kp_fusion, kp_groesse, kp_reaktionen, kp_zerfallsketten, mech_drehung, mech_gravitation, mol_rotschwing, qm_drehimpulsaddition, srt_dilatation, tp_higgs, tp_neutrinos, tp_zoo, wm_kinematik, wm_strahlung), neu erzeugt mit ap_hrd, ap_kompakt, ap_galaxien: `pi_vergleich` 23 von 23 gleich.
- 13:16–13:18 Nachtrag: HRD verweist im Einstieg auf „Interstellares Medium und Sternentstehung“ (Handverweis + Skript), angewendet: 1 Seite, zurückgelesen gleich. Vergleich der fünf neuen bzw. geänderten Astro-Seiten: 5 von 5 gleich. Werkzeuge gespiegelt.
- 13:35 Zweiter Probelauf (nach einem weiteren Netzaussetzer neu gestartet): 0 neue Links, 0 Handverweise offen. Link-Durchlauf 3 fertig.
- 13:37 Doku zum Abschluss von Stück 5: Konzept 4e (Zeile 5 „fertig 13:35“, Absatz „Stück 5, dritter Teil“), blockcontent („Was an den Seiten zur Astrophysik aufgefallen ist“, sechs Lehren), `setup.md` privat (IDs der 11 Astro-Seiten), Regel-Stand 13:35. `vormerken.sh`: erst 1 Treffer (eine kurze Ziffernfolge aus einer Kommentarzeile der `.env` steckte zufällig in der Zeichenkette der Ziffern 0–9 einer neuen blockcontent-Zeile; kein Wert offengelegt), Zeile umformuliert, danach 0 Treffer. Nichts committet.
- **Stück 5 fertig (13:35).** 335 Seiten, 54 Übungsseiten.
- Bericht an den Nutzer geschickt (Fragen: Suchmodul jetzt oder nach Stück 9; Seite Exoplaneten). Antwort 15:03, siehe dort.

## 2026-12-01 14:03 – Auftrag: Wissensdatenbank Mathe und Physik komplett abschließen

- Ansage (wörtlich): „ja mach 1. schliesses wir erst die wissensdatenbank für physik und mathe komplett ab, dann würde
  ich spring boot und type script machen. also grundlegendes, wie arbeiten wir mit hooks wie wird ein request
  bearbeitet, aufbau von spring in controller service und repo, sftp client broker, sämtliche tokens und
  zugriffssteuerungen, wie wir tabellen aus postgres im ram vorrätig halten um schnell darauf zugreifen zu können. da
  möchte ich dann auch flussdiagramme und der gleichen im frontend darstellen, also unser wissensdatenbank exitor wird
  dafür höchstwahrscheinlich erweitert werden. aber das nur als ausblick, erst mathe und physik“
- Ausblick als Regel `code-chapter-outlook` abgelegt (Index-Zeile in `MEMORY.md`).
- Laptop war neu gestartet (Arbeitsordner leer): aus `~/.local/share/gebieter9k-werkzeuge` zurückkopiert,
  `jsxgraphcore.js` aus `node_modules` geholt, `sections.json`, `field-name-set.json`, `alle-seiten.json` öffentlich
  neu geladen (48 Abschnitte, 219 Seiten). Nicht mehr da: `pi/maxwell.json` (nur für `seite_th_real.py`, bei Bedarf
  neu rechnen), `pi/vierervektoren.json`, Pläne.
- Bestand geprüft. Leer oder dünn: Mathe/Analysis 1 (Reelle Zahlen, Folgen, Reihen, Stetigkeit, Elementare
  Funktionen, Funktionenfolgen leer; Differentialrechnung ohne Grundlagen), Mathe/Lineare Algebra 1 (Algebraische
  Grundbegriffe, Lineare Gleichungssysteme, Matrizen, Skalarprodukt und Orthogonalität leer). Physik: Anfänge der
  Quantenmechanik, Atomphysik, Kern- und Teilchenphysik, Statistische Physik fehlen; Mechanik ohne starren Körper,
  beschleunigte Bezugssysteme und Fluide; Optik ohne Polarisation und Laser; Physik/Grundlagen nur eine Seite.
- Reihenfolge (von mir, wie in der Literatur; Stand je Stück im Konzept, Abschnitt 4e): 1 Analysis 1,
  Differentialrechnung zuerst (Antwort „ja mach 1“), dann Reelle Zahlen, Folgen, Reihen, Stetigkeit, Elementare
  Funktionen, Funktionenfolgen; 2 Lineare Algebra 1 auffüllen; 3 Quantenmechanik-Grundlagen; 4 Atomphysik;
  5 Kern- und Teilchenphysik; 6 Statistische Physik; 7 Mechanik-Ergänzungen; 8 Optik-Ergänzungen; 9 Physik-Grundlagen.
- Plan Stück 1 (Differentialrechnung, vor Newton und Taylor, Plätze 1 bis 6): 1 „Die Ableitung“, 2 „Ableitungsregeln“,
  3 „Mittelwertsatz der Differentialrechnung“, 4 „Kurvendiskussion: Monotonie, Extrema, Krümmung“, 5 „Die Regel von
  l’Hospital“, 6 „Übungen: Differentialrechnung“. Newton, Taylor-Polynom, Taylorreihe, Übungen: Taylor rücken auf 7–10.
- **Seite 1 fertig 14:07**: „Die Ableitung“ (`seite_dr_ableitung.py`, Unterkapitel `DIFFERENTIALRECHNUNG`; d1, d2, t1,
  t2, b1, s1, k1): Differenzenquotient, Figur (Sekante → Tangente, x0 und h per Regler), Tangente und lineare Näherung,
  Ableitungen aus der Definition, nicht differenzierbar, höhere Ableitungen, sechs Aufgaben.
- Seite auf dem Pi angelegt 14:07 (eine Anmeldung, abgemeldet 204): `DIE_ABLEITUNG`, veröffentlicht, 7
  `equationGuids` (`01a231b7-9efb-75e6-bede-3e613e0a8397_de`), Platz 1. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 220 Seiten im Kern.
- **Seite 2 fertig 14:11**: „Ableitungsregeln“ (`seite_dr_regeln.py`; r1–r6, i1): Linearität, Produktregel mit Figur
  (wachsendes Rechteck f·g, Ecke verschwindet), Quotient, Kette, Umkehrfunktion, logarithmisch, implizit; Tabelle der
  Grundfunktionen nur verlinkt (Hauptsatz); sechs Aufgaben.
- Seite auf dem Pi angelegt 14:11 (eine Anmeldung, abgemeldet 204): `ABLEITUNGSREGELN`, veröffentlicht, 7
  `equationGuids` (`01a231bb-3328-7bf5-aac6-00b0acf6bb19_de`), Platz 2. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 221 Seiten im Kern.
- **Seite 3 fertig 14:14**: „Mittelwertsatz der Differentialrechnung“ (`seite_dr_mittelwert.py`; f1, r1, m1, s1, c1):
  Fermat, Rolle, Mittelwertsatz mit Figur (a, b per Regler; die Figur sucht bis zu drei Stellen ξ selbst),
  Folgerungen, Schrankensatz, verallgemeinerter Satz, sechs Aufgaben (u. a. Abschnittskontrolle, √101).
- Seite auf dem Pi angelegt 14:14 (eine Anmeldung, abgemeldet 204): `MITTELWERTSATZ_DER_DIFFERENTIALRECHNUNG`,
  veröffentlicht, 5 `equationGuids` (`01a231be-41f2-7d36-8ec3-3c1fde8d987d_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 222 Seiten im Kern.
- **Seite 4 fertig 14:18**: „Kurvendiskussion: Monotonie, Extrema, Krümmung“ (`seite_dr_kurven.py`, Key
  `KURVENDISKUSSION`; e1, e2, k1, w1, o1): Monotonie, Extrema (auch höhere Ableitungen), Krümmung, Wendepunkt, Figur
  (f, f′, f″ von x³/3 − px, p per Regler), Vorgehen, Optimieren (Schachtel), sechs Aufgaben (u. a. Dose).
- Seite auf dem Pi angelegt 14:18 (eine Anmeldung, abgemeldet 204): `KURVENDISKUSSION`, veröffentlicht, 5
  `equationGuids` (`01a231c1-a1ea-7149-962e-63fccf7fc763_de`), Platz 4. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 223 Seiten im Kern.
- **Seite 5 fertig 14:22**: „Die Regel von l’Hospital“ (`seite_dr_hospital.py`, Key `REGEL_VON_L_HOSPITAL`; h1, w1,
  w1b, w2): Regel mit Begründung, Beispiele, Sinus-Zirkel, Rangordnung des Wachstums mit Figur (xⁿ gegen eˣ
  logarithmisch, Schnittpunkt per Bisektion), andere Formen und e, Vorsicht, sechs Aufgaben.
- Seite auf dem Pi angelegt 14:22 (eine Anmeldung, abgemeldet 204): `REGEL_VON_L_HOSPITAL`, veröffentlicht, 4
  `equationGuids` (`01a231c5-048a-7753-9c2e-30254d0bd4a3_de`), Platz 5. Von außen ohne Anmeldung angesehen: 4
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 224 Seiten im Kern.
- **Seite 6 fertig 14:25**: „Übungen: Differentialrechnung“ (`seite_ueb_differential.py`, Art `EXERCISE`): 24 Aufgaben in
  sechs Typen (u. a. Brechungsgesetz aus Fermat, Leistungsanpassung). Unterkapitel Differentialrechnung jetzt: 1–6 neu,
  7 Newton, 8 Taylor-Polynom, 9 Taylorreihe, 10 Übungen: Taylor. 225 Seiten, 36 Übungsseiten.
- Seite auf dem Pi angelegt 14:25 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_DIFFERENTIALRECHNUNG`, veröffentlicht,
  1 `equationGuids` (`01a231c7-c7c7-7a1c-a2b2-edbad60a0487_de`), Platz 6, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 225 Seiten im Kern.
- 14:32 Link-Durchlauf Differentialrechnung: 9 Handverweise (Block „# Differentialrechnung (2026-12-01 14:32)“ in
  `pi_seitenlinks.py`, jetzt 69), dazu 3 automatische Links auf den neuen Seiten; 11 Seiten geändert, 11 von 11
  zurückgelesen gleich, zweiter Probelauf 0. Auch die Pi-Seiten ohne Skript (Newton-Verfahren, Taylor-Polynom,
  Taylorreihe, Übungen: Taylor) haben je einen Link. In 7 Skripte übernommen, Vergleich mit dem Pi 11 von 11 gleich.
- Plan Unterkapitel „Reelle Zahlen“ (Analysis 1, Platz 2), Reihenfolge wie in der Literatur: 1 „Körper- und
  Anordnungsaxiome“, 2 „Betrag und Ungleichungen“ (Dreiecksungleichung, Fallunterscheidung, Bernoulli mit Link auf
  „Vollständige Induktion“), 3 „Supremum und Vollständigkeit“ (Schranken, Archimedes, √2 nicht rational),
  4 „Intervallschachtelung und Abzählbarkeit“ (Wurzel durch Halbieren, ℚ abzählbar, ℝ nicht), 5 „Übungen: Reelle
  Zahlen“. Jede Seite mit Figur und Aufgaben.
- **Seite 1 fertig 14:37**: „Körper- und Anordnungsaxiome“ (`seite_rz_axiome.py`, Key `KOERPER_UND_ANORDNUNGSAXIOME`;
  z1, k1, n1, o1, o2, u1): Zahlbereiche, Körperaxiome und Folgerungen (0·a = 0), Anordnung mit Figur (Verschieben
  erhält, Malnehmen mit c < 0 dreht die Reihenfolge, c per Regler), Intervalle, Ungleichungen lösen, sechs Aufgaben.
- Seite auf dem Pi angelegt 14:37 (eine Anmeldung, abgemeldet 204): `KOERPER_UND_ANORDNUNGSAXIOME`, veröffentlicht,
  6 `equationGuids` (`01a231d2-f99a-7551-8ce7-487ecdb0baec_de`), Platz 1. Von außen ohne Anmeldung angesehen: 6
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 226 Seiten im Kern.
- **Seite 2 fertig 14:42**: „Betrag und Ungleichungen“ (`seite_rz_betrag.py`, Key `BETRAG_UND_UNGLEICHUNGEN`; b1, b2, d1, d2,
  e1, q1, m1): Betrag, Umgebung, Dreiecksungleichung (auch nach unten), Ungleichungen mit Beträgen, Figur
  (|x − 1| + |x + 2| unter y = k, k per Regler), Bernoulli (Beweis bleibt auf „Vollständige Induktion“, Verweis auf
  deren Gleichung), Mittel-Ungleichung, sechs Aufgaben.
- Seite auf dem Pi angelegt 14:42 (eine Anmeldung, abgemeldet 204): `BETRAG_UND_UNGLEICHUNGEN`, veröffentlicht, 7
  `equationGuids` (`01a231d7-f90f-77b0-aa5a-4326c937b916_de`), Platz 2. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 227 Seiten im Kern.
- **Seite 3 fertig 14:48**: „Supremum und Vollständigkeit“ (`seite_rz_supremum.py`, Key `SUPREMUM_UND_VOLLSTAENDIGKEIT`; w1,
  m0, s1, s2, a1, d1): √2 irrational, Schranken, Supremum mit ε-Kriterium, Figur (Menge 1 − 1/n, Streifen (1 − ε, 1]
  per Regler, erstes Element darin), Vollständigkeitsaxiom, Archimedes, ℚ dicht, sechs Aufgaben.
- Seite auf dem Pi angelegt 14:48 (eine Anmeldung, abgemeldet 204): `SUPREMUM_UND_VOLLSTAENDIGKEIT`, veröffentlicht,
  6 `equationGuids` (`01a231dd-6b84-75c6-b7c4-c95007504130_de`), Platz 3. Von außen ohne Anmeldung angesehen: 6
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 228 Seiten im Kern.
- **Seite 4 fertig 14:53**: „Intervallschachtelung und Abzählbarkeit“ (`seite_rz_schachtelung.py`, Key
  `INTERVALLSCHACHTELUNG_UND_ABZAEHLBARKEIT`; i1, h1, z1, p1, c1): Satz mit Beweis, offene Intervalle und ℚ als
  Gegenbeispiele, √2 durch Halbieren mit Figur (Zeile je Schritt, n per Regler, Mitte und Quadrat), Dezimalbrüche und
  Perioden, ℤ und ℚ abzählbar, Cantors Diagonalverfahren, sechs Aufgaben.
- Seite auf dem Pi angelegt 14:53 (eine Anmeldung, abgemeldet 204): `INTERVALLSCHACHTELUNG_UND_ABZAEHLBARKEIT`,
  veröffentlicht, 5 `equationGuids` (`01a231e1-dfc8-7fdb-adfd-4400b33328ff_de`), Platz 4. Von außen ohne Anmeldung
  angesehen: 5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 229 Seiten im Kern.
- **Seite 5 fertig 14:56**: „Übungen: Reelle Zahlen“ (`seite_ueb_reelle_zahlen.py`, Art `EXERCISE`): 20 Aufgaben in
  fünf Typen (Axiome, Ungleichungen, Beträge, Supremum, Schachtelung/Dezimalbrüche/Abzählen). Unterkapitel Reelle
  Zahlen damit fertig: 5 Seiten. 230 Seiten, 37 Übungsseiten.
- Seite auf dem Pi angelegt 14:56 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_REELLE_ZAHLEN`, veröffentlicht, 3
  `equationGuids` (`01a231e4-7cdf-7f4a-9da5-95fd23d9f22a_de`), Platz 5, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 3 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 230 Seiten im Kern.
- 14:59 Link-Durchlauf Reelle Zahlen: 6 Handverweise (Block „# Reelle Zahlen (2026-12-01 14:59)“, jetzt 75), dazu 4
  automatische; 8 Seiten geändert, 8 von 8 zurückgelesen gleich, zweiter Probelauf 0. In 5 Skripte übernommen
  (`VOLLSTAENDIGE_INDUKTION` hat kein Skript), Vergleich mit dem Pi 10 von 10 gleich.
- Plan Unterkapitel „Folgen“ (Analysis 1, Platz 4). „Folgen und Kompaktheit“ (Analysis 2) behandelt Punktfolgen im
  ℝⁿ und setzt Bolzano-Weierstraß für Zahlenfolgen „aus Analysis 1“ voraus; das kommt hier mit Beweis. Seiten:
  1 „Folgen und Grenzwerte“ (ε-Definition, Eindeutigkeit, beschränkt, divergent, gegen unendlich), 2 „Rechnen mit
  Grenzwerten“ (Grenzwertsätze, Einschließung, wichtige Grenzwerte), 3 „Monotone Folgen und die Zahl e“ (Monotonie-
  kriterium, Heron, e), 4 „Teilfolgen, Häufungspunkte und Cauchy-Folgen“ (Bolzano-Weierstraß in ℝ, lim sup, Cauchy),
  5 „Übungen: Folgen“.
- **Seite 1 fertig 15:04**: „Folgen und Grenzwerte“ (`seite_fo_grenzwert.py`, Key `FOLGEN_UND_GRENZWERTE`; g1, g2, b1,
  e1): explizit und rekursiv, ε-Definition mit Figur (aₙ = 2 + 3(−1)ⁿ/n, Streifen per Regler, N und Glieder davor
  rot), Grenzwert aus der Definition, eindeutig und beschränkt, divergent und bestimmt divergent, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:04 (eine Anmeldung, abgemeldet 204): `FOLGEN_UND_GRENZWERTE`, veröffentlicht, 4
  `equationGuids` (`01a231ec-2666-7b0c-82ff-cfeeb10289e5_de`), Platz 1. Von außen ohne Anmeldung angesehen: 4
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 231 Seiten im Kern.
- **Seite 2 fertig 15:09**: „Rechnen mit Grenzwerten“ (`seite_fo_rechnen.py`, Key `RECHNEN_MIT_GRENZWERTEN`; s1, s2,
  r1, p1, e1, e2, w1, w2, w3): Grenzwertsätze mit Beweis, Brüche aus Polynomen, Einschließen, geometrische Folge mit
  Figur (qⁿ, q per Regler, alle Fälle), n-te Wurzeln, Wachstum, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:09 (eine Anmeldung, abgemeldet 204): `RECHNEN_MIT_GRENZWERTEN`, veröffentlicht, 9
  `equationGuids` (`01a231f0-862e-7598-a1ef-033713bd0c04_de`), Platz 2. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 232 Seiten im Kern.
- **Seite 3 fertig 15:14**: „Monotone Folgen und die Zahl e“ (`seite_fo_monoton.py`, Key
  `MONOTONE_FOLGEN_UND_DIE_ZAHL_E`; m1, m2, h1, e0, e0b, e1, e2): Monotonie prüfen, Monotoniekriterium mit Beweis,
  Heron mit Figur (Treppe an f(x) = (x + 2/x)/2, Start per Regler), e als Intervallschachtelung, Zinseszins, sechs
  Aufgaben.
- Seite auf dem Pi angelegt 15:14 (eine Anmeldung, abgemeldet 204): `MONOTONE_FOLGEN_UND_DIE_ZAHL_E`,
  veröffentlicht, 7 `equationGuids` (`01a231f4-c618-7441-99bc-ff34ecefcfcb_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 7 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 233 Seiten im Kern.
- **Seite 4 fertig 15:18**: „Teilfolgen, Häufungspunkte und Cauchy-Folgen“ (`seite_fo_teilfolgen.py`, Key
  `TEILFOLGEN_HAEUFUNGSPUNKTE_UND_CAUCHY_FOLGEN`; t1, l1, b1, c1, c2): Teilfolgen, Häufungspunkte, lim sup/lim inf
  mit Figur ((−1)ⁿ(1 + 1/n), Streifen der Breite ε, Zählung darüber/darunter), Bolzano-Weierstraß mit Beweis durch
  Halbieren, Cauchy-Kriterium, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:18 (eine Anmeldung, abgemeldet 204): `TEILFOLGEN_HAEUFUNGSPUNKTE_UND_CAUCHY_FOLGEN`,
  veröffentlicht, 5 `equationGuids` (`01a231f8-8cdb-78f0-a7c9-c62dc1ea4c1d_de`), Platz 4. Von außen ohne Anmeldung
  angesehen: 5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 234 Seiten im Kern.
- **Seite 5 fertig 15:21**: „Übungen: Folgen“ (`seite_ueb_folgen.py`, Art `EXERCISE`): 20 Aufgaben in fünf Typen
  (Definition, Ausrechnen, rekursiv/monoton, Teilfolgen/Cauchy, wahr oder falsch). Unterkapitel Folgen damit fertig:
  5 Seiten. 235 Seiten, 38 Übungsseiten.
- Seite auf dem Pi angelegt 15:21 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_FOLGEN`, veröffentlicht, 1
  `equationGuids` (`01a231fb-3a33-7b34-814e-22d9e474c708_de`), Platz 5, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 235 Seiten im Kern.
- 15:22 Link-Durchlauf Folgen: 6 Handverweise (Block „# Folgen (2026-12-01 15:22)“, jetzt 81), dazu 3 automatische;
  6 Seiten geändert, 6 von 6 zurückgelesen gleich, zweiter Probelauf 0. In 4 Skripte übernommen, Vergleich mit dem
  Pi 9 von 9 gleich.
- Plan Unterkapitel „Reihen“ (Analysis 1, Platz 5). „Taylorreihe“ setzt Quotientenkriterium, Leibniz-Kriterium und
  harmonische Reihe voraus und behandelt den Konvergenzradius; deshalb keine eigene Seite zu Potenzreihen. Seiten:
  1 „Reihen und Partialsummen“ (geometrische, harmonische, Teleskopreihe, notwendiges Kriterium, Regeln, Cauchy),
  2 „Konvergenzkriterien für Reihen“ (Majorante, Minorante, Quotient, Wurzel, Leibniz, Integralvergleich), 3 „Absolute
  Konvergenz und Umordnung“ (Umordnungssatz, Riemann, Cauchy-Produkt), 4 „Übungen: Reihen“.
- **Seite 1 fertig 15:29**: „Reihen und Partialsummen“ (`seite_re_partialsummen.py`, Key `REIHEN_UND_PARTIALSUMMEN`;
  r1, r2, g1, g2, h1, t1, c1): Partialsummen, geometrische Reihe mit Figur (sₙ und Grenzwert, q per Regler),
  notwendiges Kriterium, harmonische Reihe, Teleskopreihen, Regeln, Cauchy-Kriterium, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:29 (eine Anmeldung, abgemeldet 204): `REIHEN_UND_PARTIALSUMMEN`, veröffentlicht, 7
  `equationGuids` (`01a23202-932a-7262-8502-289fc101e57f_de`), Platz 1. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 236 Seiten im Kern.
- **Seite 2 fertig 15:32**: „Konvergenzkriterien für Reihen“ (`seite_re_kriterien.py`, Key
  `KONVERGENZKRITERIEN_FUER_REIHEN`; i1, i2, q1, l1, l2): Majorante/Minorante, Integralkriterium mit Figur (Rechtecke
  unter und über 1/xˢ, s per Regler, Summe der ersten 1000 Glieder), Quotient, Wurzel, Leibniz mit Fehlerschranke,
  Wegweiser, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:32 (eine Anmeldung, abgemeldet 204): `KONVERGENZKRITERIEN_FUER_REIHEN`,
  veröffentlicht, 5 `equationGuids` (`01a23205-aca3-76a0-8805-036337ed7a20_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 237 Seiten im Kern.
- **Seite 3 fertig 15:35**: „Absolute Konvergenz und Umordnung“ (`seite_re_umordnung.py`, Key
  `ABSOLUTE_KONVERGENZ_UND_UMORDNUNG`; a1, p1, p2, p3): absolut und bedingt, beide Umordnungssätze mit Figur
  (alternierende harmonische Reihe auf ein Ziel t umgeordnet, t per Regler, 150 Partialsummen), Cauchy-Produkt mit
  Gegenbeispiel, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:35 (eine Anmeldung, abgemeldet 204): `ABSOLUTE_KONVERGENZ_UND_UMORDNUNG`,
  veröffentlicht, 4 `equationGuids` (`01a23208-7732-7895-977d-310499d86224_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 238 Seiten im Kern.
- **Seite 4 fertig 15:38**: „Übungen: Reihen“ (`seite_ueb_reihen.py`, Art `EXERCISE`): 20 Aufgaben in fünf Typen
  (Werte, Konvergenz, alternierend, Umordnung/Produkt, Anwendungen). Unterkapitel Reihen damit fertig: 4 Seiten.
  239 Seiten, 39 Übungsseiten.
- Seite auf dem Pi angelegt 15:38 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_REIHEN`, veröffentlicht, 1
  `equationGuids` (`01a2320b-1bd7-75b0-87ee-a78dd6991327_de`), Platz 4, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 239 Seiten im Kern.
- 15:39 Link-Durchlauf Reihen: 6 Handverweise (Block „# Reihen (2026-12-01 15:39)“, jetzt 87; Taylorreihe zweimal,
  Übungen: Taylor, Koch-Kurve, Laurentreihen, Konvergenz von Fourier-Reihen), dazu 1 automatischer; 6 Seiten
  geändert, 6 von 6 zurückgelesen gleich, zweiter Probelauf 0. In 2 Skripte übernommen (die übrigen drei Seiten haben
  keins), Vergleich mit dem Pi 6 von 6 gleich.
- Plan Unterkapitel „Stetigkeit“ (Analysis 1, Platz 6). „Stetigkeit in mehreren Veränderlichen“ (Analysis 2) hat
  Definition im Raum, Gegenbeispiele und den Satz vom Maximum allgemein; hier die Grundlagen in einer Veränderlichen.
  Seiten: 1 „Grenzwerte von Funktionen“ (Folgen und ε-δ, einseitig, im Unendlichen, sin x/x), 2 „Stetige Funktionen“
  (Definition, Bausteine, Arten von Unstetigkeit, Fortsetzung), 3 „Zwischenwertsatz und Satz vom Maximum“ (mit
  Beweisen, Nullstellen, Umkehrfunktion), 4 „Gleichmäßige Stetigkeit“ (Lipschitz, Satz von Heine), 5 „Übungen:
  Stetigkeit“.
- **Seite 1 fertig 15:46**: „Grenzwerte von Funktionen“ (`seite_st_grenzwerte.py`, Key `GRENZWERTE_VON_FUNKTIONEN`;
  d1, d2, b1, w1, w2): Folgen- und ε-δ-Definition, Beispiele mit Figur (x² bei 1, zu ε das größte δ, Graphstück im
  Streifen), einseitig, im Unendlichen, uneigentlich, Rechenregeln, sin x/x, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:46 (eine Anmeldung, abgemeldet 204): `GRENZWERTE_VON_FUNKTIONEN`, veröffentlicht, 5
  `equationGuids` (`01a23212-6d49-7963-bfdf-329e49da090d_de`), Platz 1. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 240 Seiten im Kern.
- **Seite 2 fertig 15:50**: „Stetige Funktionen“ (`seite_st_stetig.py`, Key `STETIGE_FUNKTIONEN`; s1, s2): Definition
  dreifach, Bausteine, differenzierbar ⇒ stetig, Arten von Unstetigkeit mit Figur (hebbar, Sprung, Pol, Oszillation
  per Regler), stetige Fortsetzung, Dirichlet-Funktion, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:50 (eine Anmeldung, abgemeldet 204): `STETIGE_FUNKTIONEN`, veröffentlicht, 2
  `equationGuids` (`01a23215-b4c5-70be-86ec-1758a7633337_de`), Platz 2. Von außen ohne Anmeldung angesehen: 2
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 241 Seiten im Kern.
- **Seite 3 fertig 15:54**: „Zwischenwertsatz und Satz vom Maximum“ (`seite_st_zwischenwert.py`, Key
  `ZWISCHENWERTSATZ_UND_SATZ_VOM_MAXIMUM`; z1, z2, z2b, m1): Zwischenwertsatz mit Beweis durch Halbieren und Figur
  (x³ − 3x + 1, alle ξ mit f(ξ) = c, c per Regler), Anwendungen, Satz vom Maximum mit Beweis und Gegenbeispielen,
  stetige Umkehrfunktionen, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:54 (eine Anmeldung, abgemeldet 204): `ZWISCHENWERTSATZ_UND_SATZ_VOM_MAXIMUM`,
  veröffentlicht, 4 `equationGuids` (`01a23219-b912-7e24-897d-40f49057b17e_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 242 Seiten im Kern.
- **Seite 4 fertig 15:58**: „Gleichmäßige Stetigkeit“ (`seite_st_gleichmaessig.py`, Key `GLEICHMAESSIGE_STETIGKEIT`;
  g1, l1): Definition und Unterschied, Beispiele/Gegenbeispiele mit Figur (größtes δ für 1/x an der Stelle a, a und ε
  per Regler), Lipschitz, Satz von Heine mit Beweis, Integrierbarkeit, sechs Aufgaben.
- Seite auf dem Pi angelegt 15:58 (eine Anmeldung, abgemeldet 204): `GLEICHMAESSIGE_STETIGKEIT`, veröffentlicht, 2
  `equationGuids` (`01a2321c-ff1f-7c01-901f-f4270b72013e_de`), Platz 4. Von außen ohne Anmeldung angesehen: 2
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 243 Seiten im Kern.
- **Seite 5 fertig 16:00**: „Übungen: Stetigkeit“ (`seite_ueb_stetigkeit.py`, Art `EXERCISE`): 20 Aufgaben in fünf
  Typen (Grenzwerte, Stetigkeit prüfen, Zwischenwertsatz, Maximum/gleichmäßig, wahr oder falsch). Unterkapitel
  Stetigkeit damit fertig: 5 Seiten. 244 Seiten, 40 Übungsseiten.
- Seite auf dem Pi angelegt 16:00 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_STETIGKEIT`, veröffentlicht, 1
  `equationGuids` (`01a2321f-576a-7082-be0e-d5002050954f_de`), Platz 5, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 244 Seiten im Kern.
- 16:01 Link-Durchlauf Stetigkeit: 6 Handverweise (Block „# Stetigkeit (2026-12-01 16:01)“, jetzt 93), dazu 1
  automatischer; 7 Seiten geändert, 7 von 7 zurückgelesen gleich, zweiter Probelauf 0. In 6 Skripte übernommen,
  Vergleich mit dem Pi 11 von 11 gleich.
- Plan Unterkapitel „Elementare Funktionen“ (Analysis 1, Platz 7). Vorhanden: Euler-Formel und Additionstheoreme
  („Polarform und Euler-Formel“), Reihen als Taylorreihen („Taylorreihe“), Ableitungen von ln, arcsin, arctan
  („Ableitungsregeln“); Hyperbelfunktionen werden auf vielen Seiten benutzt, haben aber keine eigene. Seiten:
  1 „Exponentialfunktion und Logarithmus“ (Reihe, Funktionalgleichung, ln, aˣ, logₐ), 2 „Sinus, Kosinus und die
  Zahl π“ (Reihen, π als Nullstelle, Periode, Tangens), 3 „Arkusfunktionen“ (Umkehrungen auf Teilintervallen), 4
  „Hyperbelfunktionen“ (cosh, sinh, tanh, Umkehrungen, Kettenlinie), 5 „Übungen: Elementare Funktionen“.
- **Seite 1 fertig 16:10**: „Exponentialfunktion und Logarithmus“ (`seite_ef_exp.py`, Key
  `EXPONENTIALFUNKTION_UND_LOGARITHMUS`; e1, f1, f2, l1, l2, l2b, a1, a2): Exponentialreihe, Funktionalgleichung über
  das Cauchy-Produkt, Folgerungen, ln, aˣ und logₐ mit Figur (Basis per Regler, Spiegelung an y = x), sechs Aufgaben.
- Seite auf dem Pi angelegt 16:10 (eine Anmeldung, abgemeldet 204): `EXPONENTIALFUNKTION_UND_LOGARITHMUS`,
  veröffentlicht, 8 `equationGuids` (`01a23228-3bef-76e7-9433-ecd4408b044f_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 8 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 245 Seiten im Kern.
- **Seite 2 fertig 16:15**: „Sinus, Kosinus und die Zahl π“ (`seite_ef_trig.py`, Key `SINUS_KOSINUS_UND_DIE_ZAHL_PI`;
  r1–r5, p1, p2): Reihen, Euler-Formel, Additionstheoreme (Herleitung bleibt auf „Polarform und Euler-Formel“),
  π als doppelte erste Nullstelle des Kosinus mit Figur (Partialsummen, deren erste Nullstelle, Grad per Regler),
  Periodizität, Werte, Tangens, Bogenmaß, sechs Aufgaben.
- Seite auf dem Pi angelegt 16:15 (eine Anmeldung, abgemeldet 204): `SINUS_KOSINUS_UND_DIE_ZAHL_PI`, veröffentlicht,
  7 `equationGuids` (`01a2322c-9acf-7684-9a83-eb7e6d81308e_de`), Platz 2. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 246 Seiten im Kern.
- **Seite 3 fertig 16:19**: „Arkusfunktionen“ (`seite_ef_arkus.py`, Key `ARKUSFUNKTIONEN`; a1, a2, a3, l1, l1b, d1,
  d1b): arcsin, arccos, arctan mit Figur (Funktion, umgekehrtes Stück, Spiegelbild, per Regler), Rückweg und alle
  Lösungen, Ableitungen und ∫1/(1 + x²), sechs Aufgaben.
- Seite auf dem Pi angelegt 16:19 (eine Anmeldung, abgemeldet 204): `ARKUSFUNKTIONEN`, veröffentlicht, 7
  `equationGuids` (`01a23230-2ab8-7282-9ec2-fab6c1df8a33_de`), Platz 3. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 247 Seiten im Kern.
- **Seite 4 fertig 16:23**: „Hyperbelfunktionen“ (`seite_ef_hyperbel.py`, Key `HYPERBELFUNKTIONEN`; h1, h1b, h2, h2b,
  r1, r2, u1–u3): Definition, Reihen, Regeln, Hyperbel mit Figur (Kreis- und Hyperbelsektor gleicher Fläche, t per
  Regler), Areafunktionen, Kettenlinie, Rapidität, Kriechfall, sechs Aufgaben.
- Seite auf dem Pi angelegt 16:23 (eine Anmeldung, abgemeldet 204): `HYPERBELFUNKTIONEN`, veröffentlicht, 9
  `equationGuids` (`01a23234-457e-7cdf-9802-4b0e0792524f_de`), Platz 4. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 248 Seiten im Kern.
- **Seite 5 fertig 16:25**: „Übungen: Elementare Funktionen“ (`seite_ueb_elementar.py`, Art `EXERCISE`): 20 Aufgaben
  in fünf Typen (exp/ln, sin/cos, Arkus, Hyperbel, Grenzwerte). Unterkapitel Elementare Funktionen damit fertig:
  5 Seiten. 249 Seiten, 41 Übungsseiten.
- Seite auf dem Pi angelegt 16:25 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_ELEMENTARE_FUNKTIONEN`,
  veröffentlicht, 1 `equationGuids` (`01a23236-68ff-79fe-9580-a19c17b57c8a_de`), Platz 5, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 249 Seiten im Kern.
- 16:27 Link-Durchlauf Elementare Funktionen: 7 Handverweise (Block „# Elementare Funktionen (2026-12-01 16:27)“, jetzt
  100), dazu 1 automatischer; 7 Seiten geändert, 7 von 7 zurückgelesen gleich, zweiter Probelauf 0. In 7 Skripte
  übernommen, Vergleich mit dem Pi 12 von 12 gleich.
- Plan Unterkapitel „Funktionenfolgen“ (Analysis 1, Platz 10, letztes Unterkapitel). „Konvergenz von Fourier-Reihen“
  und „Taylorreihe“ benutzen gleichmäßige Konvergenz und Konvergenzradius; hier die Grundlagen. Seiten: 1 „Punktweise
  und gleichmäßige Konvergenz“, 2 „Vertauschen von Grenzwerten“ (Integral, Ableitung, Gegenbeispiele),
  3 „Funktionenreihen und Potenzreihen“ (Weierstraß-Kriterium, gliedweise ableiten und integrieren), 4 „Übungen:
  Funktionenfolgen“.
- **Seite 1 fertig 16:33**: „Punktweise und gleichmäßige Konvergenz“ (`seite_ff_konvergenz.py`, Key
  `PUNKTWEISE_UND_GLEICHMAESSIGE_KONVERGENZ`; p1, g1, g2, s1, c1): punktweise, xⁿ mit springender Grenzfunktion,
  Supremumsnorm, gleichmäßig mit Figur (xⁿ, größter Abstand auf [0, q], n und q per Regler), Stetigkeit der
  Grenzfunktion, Cauchy-Kriterium, sechs Aufgaben.
- Seite auf dem Pi angelegt 16:33 (eine Anmeldung, abgemeldet 204): `PUNKTWEISE_UND_GLEICHMAESSIGE_KONVERGENZ`,
  veröffentlicht, 5 `equationGuids` (`01a2323c-d3a8-761b-97b0-4ade3f673a65_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 250 Seiten im Kern.
- **Seite 2 fertig 16:36**: „Vertauschen von Grenzwerten“ (`seite_ff_vertauschen.py`, Key `VERTAUSCHEN_VON_GRENZWERTEN`;
  d1, i1, i2, a1): Reihenfolge zählt, Integral und Grenzwert mit Beweis und Figur (wandernde Zacke mit Fläche 1,
  n per Regler), Ableitung und Grenzwert, Satz von Dini, sechs Aufgaben.
- Seite auf dem Pi angelegt 16:36 (eine Anmeldung, abgemeldet 204): `VERTAUSCHEN_VON_GRENZWERTEN`, veröffentlicht, 4
  `equationGuids` (`01a2323f-fb77-75d0-8c2a-3991e505b1ca_de`), Platz 2. Von außen ohne Anmeldung angesehen: 4
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 251 Seiten im Kern.
- **Seite 3 fertig 16:39**: „Funktionenreihen und Potenzreihen“ (`seite_ff_reihen.py`, Key
  `FUNKTIONENREIHEN_UND_POTENZREIHEN`; w1, g1, g2): Weierstraß-Kriterium mit Beweis, gleichmäßige Konvergenz im
  Innern mit Figur (Arkustangensreihe, Abstand innen und bei 1,2, Gliederzahl per Regler), gliedweise ableiten und
  integrieren, sechs Aufgaben.
- Seite auf dem Pi angelegt 16:39 (eine Anmeldung, abgemeldet 204): `FUNKTIONENREIHEN_UND_POTENZREIHEN`,
  veröffentlicht, 3 `equationGuids` (`01a23243-1261-7688-bd7e-0a61fc8a602b_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 3 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 252 Seiten im Kern.
- **Seite 4 fertig 16:42**: „Übungen: Funktionenfolgen“ (`seite_ueb_funktionenfolgen.py`, Art `EXERCISE`): 16 Aufgaben
  in vier Typen. Unterkapitel Funktionenfolgen damit fertig: 4 Seiten. Analysis 1 hat jetzt in allen Unterkapiteln
  Seiten. 253 Seiten, 42 Übungsseiten.
- Seite auf dem Pi angelegt 16:42 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_FUNKTIONENFOLGEN`, veröffentlicht, 1
  `equationGuids` (`01a23245-527f-7262-a78c-406d58aafcb1_de`), Platz 4, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 253 Seiten im Kern.
- 16:43 Link-Durchlauf Funktionenfolgen: 3 Handverweise (Block „# Funktionenfolgen (2026-12-01 16:43)“, jetzt 103),
  dazu 2 automatische; 4 Seiten geändert, 4 von 4 zurückgelesen gleich, zweiter Probelauf 0; Vergleich 6 von 6.
- Blockende Analysis 1: alle 52 heute geschriebenen oder berührten Skripte neu erzeugt, Vergleich mit dem Pi 52 von
  52 gleich. Doku: `konzept-wissensdatenbank.md` 4e (Stück 1 fertig, Liste der Seiten), `blockcontent.md` (sechs
  Lehren: Polygon-Ecken einzeln, Grenzen als Funktionen, NaN zum Umschalten, Reglerrundung, Abschneiden und
  Pixelmaße, Zahlen vorher rechnen), `setup.md` (privater Block mit allen 34 Seiten-IDs), Regel
  `knowledge-base-module` (Stand 16:43).
- 16:49 vorgemerkt (`vormerken.sh`: 0 Treffer geheimer Werte, Werkzeuge in `~/.local/share/gebieter9k-werkzeuge`
  gespiegelt). Nichts committet, nichts am Code, kein Bau. Stück 1 (Analysis 1) abgeschlossen.
- 16:49 vorgemerkt; Stück 1 (Analysis 1) abgeschlossen, Bericht an den Nutzer.
- **Ansage 17:18 (wörtlich):** „ich glaube zu radioaktivem zerfall, wachstum und wärmefluss haben wir noch nichts,
  prüfe das mal, wenn ja ok wenn noch nicht vorhanden dann nachtragen. und ich glaube mit einer art latex konnte man
  skizzen und schaubilder "zeichnen" hat mir mal zu hochschulzeiten wer gesagt, weisst du was ich meine und wäre das
  auch was für uns? und das ganze kapitel kern teilchen astrophysik haben wir glaube noch nicht“
- Plan: 1. alle Seiten nach Zerfall, Wachstum, Wärmeleitung und nach Kern-, Teilchen-, Astrophysik durchsuchen
  (Vermutung des Nutzers belegen); 2. Fehlendes nachtragen, Verwandtes mitnehmen; 3. Frage zu LaTeX-Zeichnungen (TikZ)
  beantworten; 4. Astrophysik in Konzept 4e aufnehmen.
- **Nachricht 17:20 (wörtlich):** „danach mach weiter mit Als Nächstes kommt Stück 2, Lineare Algebra, was du
  vorgeschlagen hast“ – also erst diese Prüfung samt Nachtrag, dann Stück 2.
- 17:20 Befund (alle 253 Seiten öffentlich neu gelesen und durchsucht):
  - **Wärmefluss: vorhanden.** „Wärmetransport“ (Thermodynamik: Wärmeleitung, Wärmeübergang und -durchgang, Abkühlen
    nach Newton), „Wärmestrahlung“, die Wärmeleitungsgleichung auf „Fourier-Methoden für Differentialgleichungen“.
  - **Wachstum: vorhanden**, mathematisch: „Trennung der Variablen“ (Beispiel 1 Wachstum und Zerfall, Beispiel 4
    logistisches Wachstum), beschränktes Wachstum auf „Lineare Differentialgleichungen erster Ordnung“.
  - **Radioaktiver Zerfall: nur als Rechenbeispiel** (N′ = −λN und Halbwertszeit auf „Trennung der Variablen“,
    C-14-Aufgabe, Massendefekt auf „Energie und Masse“). Strahlungsarten, Aktivität, Dosis, Zerfallsketten und
    Altersbestimmung fehlen.
  - **Kern-, Teilchen-, Astrophysik: fehlt** (kein Kapitel; „Nukleon“, „Quark“, „Kernfusion“, „Hauptreihe“ kommen
    nirgends vor). Kern/Teilchen steht als Stück 5 in Konzept 4e, Astrophysik noch nicht.
- Plan Nachtrag: Kapitel `PHYSIK/KERN_TEILCHEN_UND_ASTROPHYSIK` „Kern-, Teilchen- und Astrophysik“ (wie der Band der
  Literatur) nach Festkörperphysik, vor Werkstoffkunde, mit Unterkapiteln Kernphysik, Teilchenphysik, Astrophysik.
  Jetzt in Kernphysik: 1 „Radioaktivität“ (Strahlungsarten, Zerfallsgleichungen, Aktivität, Zerfallsgesetz als
  Statistik, Abschirmung, Dosis), 2 „Zerfallsketten und Altersbestimmung“. Der Rest des Kapitels bleibt Stück 5,
  Astrophysik kommt dort dazu. Danach Stück 2.
- **Kapitel angelegt 17:21** (`pi_gliederung.py`, eine Anmeldung, abgemeldet 204): `PHYSIK/KERN_TEILCHEN_UND_ASTROPHYSIK`
  (id 70) mit `KERNPHYSIK` (71), `TEILCHENPHYSIK` (72), `ASTROPHYSIK` (73); Kapitel auf Platz 12, Werkstoffkunde
  rückt auf 13 (Reihenfolge der ids: 27, 60, 68, 61, 62, 63, 24, 69, 51, 67, 64, 70, 65).
- **Seite 1 fertig 17:26**: „Radioaktivität“ (`seite_kp_radioaktivitaet.py`, Key `RADIOAKTIVITAET`; k1, z1, z2, g1,
  g1b, g2, a1, d1): Nuklide, α/β/γ mit Zerfallsgleichungen, Zerfallsgesetz als Zufallsgesetz mit Figur (225 Kerne mit
  festen Zufallslebensdauern, Startwert 163; Zeit per Regler; Treppe der übrigen neben N₀·2^(−t/T)), Aktivität,
  Zählstatistik, Abschirmung, Dosis, sechs Aufgaben. Inhalt 107 500 Zeichen (die 450 Punkte der Figur).
- Seite auf dem Pi angelegt 17:26 (eine Anmeldung, abgemeldet 204): `RADIOAKTIVITAET`, veröffentlicht, 8
  `equationGuids` (`01a2326d-f17b-796e-9eeb-05599ef1a3ab_de`), Platz 1. Von außen ohne Anmeldung angesehen: 8
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 254 Seiten im Kern.
- **Seite 2 fertig 17:30**: „Zerfallsketten und Altersbestimmung“ (`seite_kp_zerfallsketten.py`, Key
  `ZERFALLSKETTEN_UND_ALTERSBESTIMMUNG`; k1, k1b, l1, t1, g1, c1, u1): Mutter und Tochter mit Lösung und Figur (Kette
  A → B → C, beide Halbwertszeiten per Regler, Maximum der Tochter), säkulares und laufendes Gleichgewicht, natürliche
  Reihen und Radon, C-14 und Uran-Blei, sechs Aufgaben.
- Seite auf dem Pi angelegt 17:30 (eine Anmeldung, abgemeldet 204): `ZERFALLSKETTEN_UND_ALTERSBESTIMMUNG`,
  veröffentlicht, 7 `equationGuids` (`01a23271-998b-7ef1-96ff-17f1d5e95bef_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 7 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 255 Seiten im Kern.
- 17:31 Link-Durchlauf Radioaktivität: 5 Handverweise (Block „# Radioaktivität (2026-12-01 17:31)“, jetzt 108),
  dazu 1 automatischer; 6 Seiten geändert, 6 von 6 zurückgelesen gleich, zweiter Probelauf 0; in 5 Skripte
  übernommen, Vergleich 7 von 7 gleich. Doku: Konzept 4e (Stück 5 jetzt „Kern-, Teilchen- und Astrophysik“, angefangen),
  `setup.md` (privater Block mit Gliederung und beiden Seiten-IDs).
- Frage des Nutzers zu LaTeX-Zeichnungen: gemeint ist TikZ (PGF), dazu pgfplots, circuitikz, tikz-feynman. Antwort mit
  Abwägung im Chat (KaTeX kann es nicht; TikZJax im Browser oder SVG beim Schreiben erzeugen; interaktiv bleibt
  JSXGraph). Entscheidung liegt beim Nutzer; nichts gebaut.
- 17:34 vorgemerkt (0 Treffer). TikZ-Antwort an den Nutzer geschickt (Empfehlung: JSXGraph bleibt; TikZ als SVG erst
  mit der Editor-Erweiterung im Code-Kapitel gegen Mermaid abwägen; nichts gebaut).
- **Stück 2 Lineare Algebra 1, Plan 17:35.** Vorhanden: „Basis“ (Erzeugendensystem, Unabhängigkeit, Dimension),
  „Koordinaten und Basiswechsel“, „Basiswechsel bei linearen Abbildungen“, „Determinanten entwickeln“, Eigenwerte
  komplett; anschaulich in Grundlagen: „Vektoren und Komponenten“, „Skalarprodukt“, „Kreuzprodukt“. Neu, in der
  Reihenfolge der Unterkapitel:
  - Algebraische Grundbegriffe: „Gruppen“ (mit Permutationen), „Ringe, Körper und Restklassen“, Übungen.
  - Lineare Gleichungssysteme: „Lineare Gleichungssysteme und Gauß-Verfahren“, „Lösungsmengen und Rang“, Übungen.
  - Matrizen: „Matrizen und Matrizenprodukt“, „Inverse Matrix“, Übungen.
  - Vektorräume: „Vektorräume und Unterräume“ (vor „Basis“).
  - Lineare Abbildungen: „Lineare Abbildungen und ihre Matrix“, „Kern, Bild und Rang“ (vor dem Basiswechsel).
  - Determinanten: „Die Determinante“ (Eigenschaften, Leibniz, Volumen, Produktsatz, Cramer; vor dem Entwickeln).
  - Skalarprodukt und Orthogonalität: „Skalarprodukte und Normen“, „Orthonormalbasen und Gram-Schmidt“,
    „Orthogonale Projektion und Ausgleichsrechnung“, „Orthogonale Matrizen und Spektralsatz“, Übungen.
  Zusammen 18 Seiten; nach jedem Unterkapitel Link-Durchlauf.
- **Seite 1 fertig 17:39**: „Gruppen“ (`seite_ag_gruppen.py`, Key `GRUPPEN`; f1, p1): Definition, Beispiele mit Figur
  (acht Symmetrien des Quadrats, a und b per Regler, beide Reihenfolgen), Folgerungen, Untergruppen, Lagrange,
  Permutationen und Signum, sechs Aufgaben. Gelernt: Zuweisungen an Parameter einer JessieCode-Funktion wirken nicht
  (Ecken blieben stehen); Formeln ausgeschrieben.
- Seite auf dem Pi angelegt 17:39 (eine Anmeldung, abgemeldet 204): `GRUPPEN`, veröffentlicht, 2 `equationGuids`
  (`01a23279-96a7-7dc4-8015-9586b2c355f1_de`), Platz 1. Von außen ohne Anmeldung angesehen: 2 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 256 Seiten im Kern.
- **Seite 2 fertig 17:43**: „Ringe, Körper und Restklassen“ (`seite_ag_ringe.py`, Key `RINGE_KOERPER_UND_RESTKLASSEN`; r1,
  r1b, m1, e1, e1b, e2): Ringe, Körper (Axiome nur verlinkt), Nullteiler, Restklassen mit Figur (Multiplikationstafel
  von ℤ/n, n per Regler, Inverse blau, Nullteiler rot), Primzahl-Satz, euklidischer Algorithmus, Fermat, sechs Aufgaben.
- Seite auf dem Pi angelegt 17:43 (eine Anmeldung, abgemeldet 204): `RINGE_KOERPER_UND_RESTKLASSEN`, veröffentlicht,
  6 `equationGuids` (`01a2327d-0e90-71d5-a547-fdab60364b4e_de`), Platz 2. Von außen ohne Anmeldung angesehen: 6
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 257 Seiten im Kern.
- **Seite 3 fertig 17:45**: „Übungen: Algebraische Grundbegriffe“ (`seite_ueb_algebra.py`, Art `EXERCISE`): 16 Aufgaben in vier
  Typen (Gruppen erkennen, Permutationen, modulo n, Ringe und Körper). Unterkapitel Algebraische Grundbegriffe fertig.
- Seite auf dem Pi angelegt 17:45 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_ALGEBRAISCHE_GRUNDBEGRIFFE`,
  veröffentlicht, 1 `equationGuids` (`01a2327f-54fe-7b15-a8a7-5c55bec22df0_de`), Platz 3, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 258 Seiten im Kern.
- Link-Durchlauf Algebraische Grundbegriffe: 1 Handverweis („Körper- und Anordnungsaxiome“: ℤ ist nur ein Ring),
  1 Seite geändert, zurückgelesen gleich; Vorwärtsverweise auf noch fehlende LA-Seiten bleiben bis dahin Text.
  Vergleich 4 von 4 gleich.
- **Seite 1 fertig 17:50**: „Lineare Gleichungssysteme und Gauß-Verfahren“ (`seite_lgs_gauss.py`, Key
  `LINEARE_GLEICHUNGSSYSTEME_UND_GAUSS_VERFAHREN`; f1, b1, b2, u1, u2): Form, drei Fälle mit Figur (zwei Geraden, a und c
  per Regler), Zeilenumformungen, Gauß am Beispiel, freie Unbekannte, Pivotsuche, sechs Aufgaben.
- Seite auf dem Pi angelegt 17:50 (eine Anmeldung, abgemeldet 204): `LINEARE_GLEICHUNGSSYSTEME_UND_GAUSS_VERFAHREN`,
  veröffentlicht, 5 `equationGuids` (`01a23284-0ff4-7869-8b6b-72197f29a36d_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 259 Seiten im Kern.
- **Seite 2 fertig 17:54**: „Lösungsmengen und Rang“ (`seite_lgs_rang.py`, Key `LOESUNGSMENGEN_UND_RANG`; r1, l1, l2): Rang,
  Lösbarkeit und Parameterzahl mit Figur (Stufenform eines Systems mit a und b per Regler, Rang und Fall), Gestalt
  spezielle + homogene Lösung, quadratische Systeme, sechs Aufgaben.
- Seite auf dem Pi angelegt 17:54 (eine Anmeldung, abgemeldet 204): `LOESUNGSMENGEN_UND_RANG`, veröffentlicht, 3
  `equationGuids` (`01a23287-3250-7d7f-828a-7ae157e51ad6_de`), Platz 2. Von außen ohne Anmeldung angesehen: 3
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 260 Seiten im Kern.
- **Seite 3 fertig 17:56**: „Übungen: Lineare Gleichungssysteme“ (`seite_ueb_lgs.py`, Art `EXERCISE`): 16 Aufgaben in vier
  Typen (Gauß, Parameter, Gestalt, Anwendungen). Unterkapitel Lineare Gleichungssysteme fertig.
- Seite auf dem Pi angelegt 17:56 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_LINEARE_GLEICHUNGSSYSTEME`,
  veröffentlicht, 1 `equationGuids` (`01a23289-71cb-7c9b-ad62-a8e0e66801f9_de`), Platz 3, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 261 Seiten im Kern.
- Link-Durchlauf Lineare Gleichungssysteme: 4 Handverweise (Eigenwerte und Eigenvektoren, Koordinaten und
  Basiswechsel, Eigenräume und Vielfachheiten, Lineare DGL erster Ordnung), 1 automatischer; 5 Seiten geändert,
  zurückgelesen gleich, zweiter Probelauf 0; Vergleich 4 von 4 gleich.
- **Seite 1 fertig 18:02**: „Matrizen und Matrizenprodukt“ (`seite_mat_produkt.py`, Key `MATRIZEN_UND_MATRIZENPRODUKT`; d1, v1,
  p1, p2, t1): Matrizen, Matrix mal Vektor mit Figur (2×2-Matrix bildet ein F ab, vier Einträge per Regler, Spalten als
  Bilder von e₁, e₂), Produkt als Hintereinanderausführung, Rechenregeln, Transponierte, sechs Aufgaben.
- Seite auf dem Pi angelegt 18:02 (eine Anmeldung, abgemeldet 204): `MATRIZEN_UND_MATRIZENPRODUKT`, veröffentlicht,
  5 `equationGuids` (`01a2328f-2fee-7f1f-b9a9-152305739f40_de`), Platz 1. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 262 Seiten im Kern.
- **Seite 2 fertig 18:05**: „Inverse Matrix“ (`seite_mat_inverse.py`, Key `INVERSE_MATRIX`; d1, f1, g1, g2, g3, r1): Definition,
  2×2-Formel mit Figur (Bild des Einheitsquadrats, Fläche ad − bc, A⁻¹ per Regler), Gauß-Jordan mit Elementarmatrizen,
  Regeln und GL(n), sechs Aufgaben.
- Seite auf dem Pi angelegt 18:05 (eine Anmeldung, abgemeldet 204): `INVERSE_MATRIX`, veröffentlicht, 6
  `equationGuids` (`01a23291-e36a-7dd1-b791-c8f8a8df70d9_de`), Platz 2. Von außen ohne Anmeldung angesehen: 6
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 263 Seiten im Kern.
- **Seite 3 fertig 18:08**: „Übungen: Matrizen“ (`seite_ueb_matrizen.py`, Art `EXERCISE`): 16 Aufgaben in vier Typen
  (Produkte, Inverse, Matrixgleichungen, Anwendungen). Unterkapitel Matrizen fertig.
- Seite auf dem Pi angelegt 18:08 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_MATRIZEN`, veröffentlicht, 1
  `equationGuids` (`01a23294-0029-7edb-8c64-672b72dbf2d5_de`), Platz 3, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 264 Seiten im Kern.
- Link-Durchlauf Matrizen: 3 Handverweise (Koordinaten und Basiswechsel, Jacobi-Matrix zweimal), 6 automatische
  auf die neuen LA-Seiten; 7 Seiten geändert, zurückgelesen gleich, zweiter Probelauf 0; Vergleich 9 von 9 gleich.
- **Seite fertig 18:14**: „Vektorräume und Unterräume“ (`seite_vr_unterraeume.py`, Key `VEKTORRAEUME_UND_UNTERRAEUME`;
  v1, v1b, v2, h1, h2): Definition, Beispiele bis Funktionen, Unterraumkriterium mit Figur (Gerade y = mx + c, u + w und
  2u, Unterraum nur bei c = 0), Spann, Schnitt, Summe, Dimensionsformel, sechs Aufgaben. Platz 1; „Basis“ jetzt 2,
  „Koordinaten und Basiswechsel“ 3, Übungen 4.
- Seite auf dem Pi angelegt 18:14 (eine Anmeldung, abgemeldet 204): `VEKTORRAEUME_UND_UNTERRAEUME`, veröffentlicht,
  5 `equationGuids` (`01a2329a-2c2f-7e74-9974-635892f056ae_de`), Platz 1. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 265 Seiten im Kern.
- **Seite fertig 18:18**: „Lineare Abbildungen und ihre Matrix“ (`seite_la_matrix.py`, Key
  `LINEARE_ABBILDUNGEN_UND_IHRE_MATRIX`; d1, d1b, m1, m2, p1, h1): Definition, Spalten = Bilder der Basisvektoren mit
  Figur (Drehung, Spiegelung, Projektion, Scherung eines Hauses, Art und Winkel per Regler, Matrix), Ableitung als
  Matrix, Hintereinander, sechs Aufgaben. Platz 1; Basiswechsel jetzt 2, Übungen 3.
- Seite auf dem Pi angelegt 18:18 (eine Anmeldung, abgemeldet 204): `LINEARE_ABBILDUNGEN_UND_IHRE_MATRIX`,
  veröffentlicht, 6 `equationGuids` (`01a2329d-1e03-7625-a02b-ae91f6ad6bd3_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 6 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 266 Seiten im Kern.
- **Seite fertig 18:21**: „Kern, Bild und Rang“ (`seite_la_kern.py`, Key `KERN_BILD_UND_RANG`; k1, k1b, i1, r1, b1): Kern und
  Bild, injektiv ⇔ Kern null, Dimensionsformel mit Figur (Bild des Einheitskreises unter (1 2; t 4), Zusammenfallen
  bei t = 2 mit Kern und Bild), Folgerungen, Rechnen mit Gauß, sechs Aufgaben. Platz 2.
- Seite auf dem Pi angelegt 18:21 (eine Anmeldung, abgemeldet 204): `KERN_BILD_UND_RANG`, veröffentlicht, 5
  `equationGuids` (`01a232a0-2bdb-78bf-99d1-f5dfa1a1b30b_de`), Platz 2. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 267 Seiten im Kern.
- **Seite fertig 18:25**: „Die Determinante“ (`seite_det_determinante.py`, Key `DIE_DETERMINANTE`; a1, g1, l1, p1, c1):
  Fläche mit Vorzeichen mit Figur (Parallelogramm, Winkel von v₂ per Regler, blau/orange), Grundeigenschaften, Gauß,
  Leibniz, Produktsatz, Cramer, sechs Aufgaben. Platz 1; „Determinanten entwickeln“ jetzt 2, Übungen 3. Gelernt: ein
  Vieleck mit NaN-Ecken bleibt sichtbar stehen; das inaktive Vieleck fällt jetzt auf den Ursprung zusammen.
- Seite auf dem Pi angelegt 18:25 (eine Anmeldung, abgemeldet 204): `DIE_DETERMINANTE`, veröffentlicht, 5
  `equationGuids` (`01a232a3-f76e-7a02-a978-cf65f1853a4f_de`), Platz 1. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 268 Seiten im Kern.
- Link-Durchlauf Vektorräume, Lineare Abbildungen, Determinanten: 7 Handverweise (Basis, Basiswechsel bei linearen
  Abbildungen, Determinanten entwickeln, Übungen: Determinanten, Charakteristisches Polynom, Transformationsformel,
  Eigenwerte und Eigenvektoren), 8 automatische; 13 Seiten geändert, zurückgelesen gleich, zweiter Probelauf 0.
  Vergleich der 10 berührten Skripte mit dem Pi: 10 von 10 gleich.
- **Seite fertig 18:40**: „Skalarprodukte und Normen“ (`seite_sp_normen.py`, Key `SKALARPRODUKTE_UND_NORMEN`; s1, s2,
  g1, f1, n1, c1, c2, c3, c4, w1, w2, p1, p2, a5): drei Regeln, Gram-Matrix, Skalarprodukt für Funktionen, Hinweis
  hermitesch, Norm, Cauchy-Schwarz mit Beweis (Aufklapper), Winkel und Pythagoras (1 und x auf [0, 1]: 30°),
  Parallelogrammgleichung und Polarisation, Figur (Ellipse der Länge 1 für G = (1 c; c 1), c per Regler, e₁, e₂ und
  das senkrechte w), sechs Aufgaben. Grundlagen („Skalarprodukt“, „Norm und Metrik“) verlinkt statt wiederholt.
  Figur bei c = −0,8, 0 und 0,8 angesehen, Werte wie in Python (w = (±1,333; 1,667), Winkel 143,1° und 36,9°).
- Seite auf dem Pi angelegt 18:40 (eine Anmeldung, abgemeldet 204): `SKALARPRODUKTE_UND_NORMEN`, veröffentlicht, 14
  `equationGuids` (`01a232b1-6454-7071-b5fb-2e28b1cf897c_de`), Platz 1. Von außen ohne Anmeldung angesehen: 13
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 269 Seiten im Kern.
- **Seite fertig 18:52**: „Orthonormalbasen und Gram-Schmidt“ (`seite_sp_gram_schmidt.py`, Key
  `ORTHONORMALBASEN_UND_GRAM_SCHMIDT`; o1, k1, k2, g1, g2, b1–b4, l1, l2, q1, q2): Orthonormalsysteme und lineare
  Unabhängigkeit, Koordinaten als Skalarprodukte, Parseval, Gram-Schmidt mit Figur (v₁ = (3, 1), v₂ = (t; 2,5) per
  Regler, Anteil grün, Rest rot, e₂ fest), Beispiel im Raum, Legendre-Polynome, A = QR, sechs Aufgaben. Figur bei
  t = −2 und 3,5 wie in Python (⟨e₁, v₂⟩ = −1,11 und 4,11; u₂ = (−0,95; 2,85) und (−0,4; 1,2)). Bei 760 px waren
  (8) und (11) verkleinert (0,68 und 0,53): u₃ auf drei Zeilen, Legendre-Polynome untereinander; dann nichts mehr.
- Seite auf dem Pi angelegt 18:52 (eine Anmeldung, abgemeldet 204): `ORTHONORMALBASEN_UND_GRAM_SCHMIDT`,
  veröffentlicht, 13 `equationGuids` (`01a232bc-af6f-7cb5-969b-01d8b6c0316d_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 13 Gleichungen, 0 von 1 Figuren gezeichnet, keine Fehler; 270 Seiten im Kern.
- Die Außenansicht beim Anlegen meldete „0 von 1 Figuren gezeichnet“. Geprüft mit eigener Probe (Firefox ohne
  Fenster, länger gewartet): Die Leitung war langsam (Hauptskript 78 s, Zeichenbibliothek 50 s), danach war die Figur
  gezeichnet (SVG mit 17 Elementen, Werte bei t = 1: 1,74 und (−0,65; 1,95)). Kein Fehler im Inhalt.
- **Seite fertig 19:12**: „Orthogonale Projektion und Ausgleichsrechnung“ (`seite_sp_projektion.py`, Key
  `ORTHOGONALE_PROJEKTION_UND_AUSGLEICHSRECHNUNG`; c1, c2, c3, p1, p2, n1, n2, g1, g2): orthogonales Komplement,
  (im A)⊥ = ker Aᵀ, Projektion als nächster Punkt, Projektionsmatrizen, Normalgleichungen, kleinste Quadrate (Gauß
  1801 Ceres, Legendre 1805), Ausgleichsgerade mit Figur (vier Messpunkte, Probegerade durch den Schwerpunkt, Steigung
  per Regler, Quadrate der Abweichungen als Flächen), sechs Aufgaben. Figur bei b = 0, 1, 2 wie in Python (Summe 6,
  1, 6). Eine Regressionsseite gab es noch nicht (geprüft); Verweis auf „Messunsicherheit und Fehlerfortpflanzung“.
- Seite auf dem Pi angelegt 19:12 (eine Anmeldung, abgemeldet 204): `ORTHOGONALE_PROJEKTION_UND_AUSGLEICHSRECHNUNG`,
  veröffentlicht, 9 `equationGuids` (`01a232ce-df8c-7ee2-8183-074834ba3d59_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 9 Gleichungen, 0 von 1 Figuren gezeichnet, keine Fehler; 271 Seiten im Kern.
- Außenansicht wieder „0 von 1“ wegen der langsamen Leitung; mit der Probe nachgesehen: gezeichnet (SVG, 38 Elemente,
  Startwert b = 0,4 mit Summe 2,8 wie in Python).
- **Seite fertig 19:35**: „Orthogonale Matrizen und Spektralsatz“ (`seite_sp_spektralsatz.py`, Key
  `ORTHOGONALE_MATRIZEN_UND_SPEKTRALSATZ`; o1, o2, o3, o3b, y1, y2, s1, s2, h1): orthogonale Matrizen (Drehung,
  Spiegelung, O(n)), symmetrische Matrizen (reelle Eigenwerte mit Beweis im Aufklapper, senkrechte Eigenvektoren),
  Spektralsatz mit Beweisidee und Figur (A = (2 1; 1 2), x auf dem Einheitskreis per Regler, Ax, Eigenrichtungen),
  Hauptachsen und Definitheit, Anwendungen (Hesse, Normalmoden, hermitesch), sechs Aufgaben. Figur bei 0°, 30°, 45°,
  135°, 180° wie in Python (26,6°, 9,9°, Eigenvektor, Eigenvektor, 26,6°). Bei 760 px war (3) verkleinert (0,69):
  Dreh- und Spiegelmatrix in zwei Gleichungen; dann nichts mehr.
- Seite auf dem Pi angelegt 19:35 (eine Anmeldung, abgemeldet 204): `ORTHOGONALE_MATRIZEN_UND_SPEKTRALSATZ`,
  veröffentlicht, 9 `equationGuids` (`01a232e4-1895-7c6e-9611-fc6018ff5a0f_de`), Platz 4. Danach brach `anlegen.sh`
  wegen der langsamen Leitung ab: Außenansicht ohne Ergebnis, die Seitenliste kam nur halb an (343 KB, `-m 30`).
  Liste mit 240 s Zeitgrenze neu geholt und geprüft (272 Seiten, 45 Übungsseiten, Plätze 1–4 richtig), Werkzeuge von
  Hand gespiegelt. Außenansicht mit der Probe (zweiter Ladeversuch): Figur gezeichnet, Startwert 30° mit 9,9°.
- Werkzeug `anlegen.sh` robuster (20:21): Seitenliste mit 240 s Zeitgrenze, bis zu drei Versuche, erst nach
  JSON-Prüfung übernommen; `ansehen.py` wartet bis 120 s und übersteht eine leere Antwort.
- **Seite fertig 20:24**: „Übungen: Skalarprodukt und Orthogonalität“ (`seite_ueb_skalarprodukt.py`, Key
  `UEBUNGEN_SKALARPRODUKT_UND_ORTHOGONALITAET`, `EXERCISE`): 16 Aufgaben in vier Typen (Skalarprodukte und Normen,
  Orthonormalbasen, Projektion und Ausgleich, orthogonale und symmetrische Matrizen), alle Zahlen in Python
  nachgerechnet. Bei 760 px war (2) verkleinert (0,97): Gleichungssystem untereinander; dann nichts mehr.
- Seite auf dem Pi angelegt 20:24 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_SKALARPRODUKT_UND_ORTHOGONALITAET`,
  veröffentlicht, 2 `equationGuids` (`01a23310-bef9-75ef-8a64-8fad00894373_de`), Platz 5, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 2 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 273 Seiten im Kern.
- Link-Durchlauf Skalarprodukt und Orthogonalität (angewendet 20:35): 14 Handverweise (Übungen: Basis und
  Koordinaten, Periodische Funktionen und Orthogonalität ×3, Hesse-Matrix und Extrema, Kleine Schwingungen und
  Normalmoden, Schrödinger-Gleichung als Eigenwertgleichung, Norm und Metrik, Kugelflächenfunktionen, Übungen:
  Eigenwerte und Diagonalisieren, Diagonalisierbarkeit, Skalarprodukt (neuer Punkt „Allgemein“), Messunsicherheit
  und Fehlerfortpflanzung, Gruppen), 5 automatische; 16 Seiten geändert, zurückgelesen gleich, zweiter Probelauf 0.
  In 9 Skripten nachgezogen (Skalarprodukt, Diagonalisierbarkeit, Übungen: Basis und Koordinaten haben kein Skript);
  `seite_ueb_eigenwerte.py`: alte Escape-Warnung `',\ '` → `r',\ '` (Ausgabe gleich). Vergleich der 13 berührten
  Skripte mit dem Pi: 13 von 13 gleich.
- **Stück 2 fertig (20:40–20:45):** alle 20 Skripte des Stücks (Lineare Algebra 1 und Kernphysik) neu erzeugt und mit
  dem Pi verglichen: 20 von 20 gleich. Doku: `konzept-wissensdatenbank.md` 4e (Zeile 2 „fertig 2026-12-01, 20:40“,
  Absatz mit allen 18 Seiten), `blockcontent.md` Abschnitt „Was an den Seiten zu Lineare Algebra 1 aufgefallen ist“
  (sechs Punkte), `setup.md` privater Block 17:35 bis 20:40 mit allen IDs, Regel `knowledge-base-module` Stand
  20:40. `figurprobe.sh`/`.py` zu den Werkzeugen gelegt und gespiegelt.
- Vorgemerkt 20:47 (0 Treffer geheimer Werte; dabei eine ältere Änderung an `solr-cores/KNOWLEDGE.md` vom 2026-11-29).
  Zwischenstand an den Nutzer geschickt.
- **Stück 3 Quantenmechanik: Anfänge, Plan 20:47** (Auftrag 14:03, Konzept 4e Nr. 3). Vorhanden in `QUANTENMECHANIK`
  (ohne Unterkapitel): 1 „Schrödinger-Gleichung als Eigenwertgleichung“ (Wellenfunktion und Normierung, Orts- und
  Impulsoperator, Hamilton-Operator, unendlich hoher Topf), 2–9 Kugelkoordinaten bis Zeeman. Der Oszillator steht nur
  als Ergebnis auf „Rotation und Schwingung von Molekülen“, Materiewellen nur kurz auf „Interferenz“. Es fehlen
  Hohlraumstrahlung, Photoeffekt, Compton, de Broglie, Unschärfe, endlicher Topf, Tunneleffekt, Oszillator mit
  Herleitung, Postulate. Plan (Plätze nach dem Einfügen; die vorhandenen 2–9 rücken auf 11–18):
  1. `HOHLRAUMSTRAHLUNG_UND_PLANCKS_QUANTEN` „Hohlraumstrahlung und Plancks Quanten“ (Wien, Stefan-Boltzmann,
     Rayleigh-Jeans und die UV-Katastrophe, Plancks Formel; Figur Spektrum mit Temperatur-Regler).
  2. `PHOTOEFFEKT_UND_COMPTON_EFFEKT` „Photoeffekt und Compton-Effekt“ (E = hf, Austrittsarbeit, Gegenfeldmethode;
     Photonenimpuls, Compton-Formel; Figur).
  3. `MATERIEWELLEN_UND_DOPPELSPALT` „Materiewellen und Doppelspalt“ (de Broglie, Davisson-Germer, Doppelspalt mit
     einzelnen Elektronen, Wahrscheinlichkeitsdeutung; Normierung bleibt auf Platz 5, verlinkt).
  4. `WELLENPAKETE_UND_UNSCHAERFERELATION` „Wellenpakete und Unschärferelation“ (Überlagerung, Gruppen- und
     Phasengeschwindigkeit, Δx Δp ≥ ħ/2, Abschätzungen; Beweis über Cauchy-Schwarz verlinkt).
  5. vorhanden: „Schrödinger-Gleichung als Eigenwertgleichung“.
  6. `ENDLICHER_POTENTIALTOPF` „Der endliche Potentialtopf“ (gebundene Zustände, Bestimmungsgleichung grafisch,
     Ausläufer in die Wand; Figur mit Tiefe per Regler).
  7. `POTENTIALSTUFE_UND_TUNNELEFFEKT` „Potentialstufe und Tunneleffekt“ (Reflexion an der Stufe, Barriere,
     Durchlässigkeit; Alphazerfall verlinkt auf „Radioaktivität“, Rastertunnelmikroskop).
  8. `HARMONISCHER_OSZILLATOR` „Der harmonische Oszillator“ (Leiteroperatoren, E = ħω(n + ½), Hermite-Funktionen;
     Figur n per Regler).
  9. `POSTULATE_DER_QUANTENMECHANIK` „Die Postulate der Quantenmechanik“ (Zustand, hermitesche Operatoren, Messung,
     Erwartungswert, Kommutator, Zeitentwicklung; Spektralsatz verlinkt).
  10. `UEBUNGEN_ANFAENGE_DER_QUANTENMECHANIK` „Übungen: Anfänge der Quantenmechanik“ (16 Aufgaben).
- Planänderung 20:48 nach Prüfung („jedes Thema nur einmal“): Hohlraumstrahlung, Planck-Gesetz,
  Ultraviolett-Katastrophe, Wien und Stefan-Boltzmann stehen schon auf „Wärmestrahlung“ (Thermodynamik, Platz 11, mit
  Figur); die Breiten-Unschärfe von Signalen auf „Fourier-Transformation“ und „Faltung und Delta-Distribution“
  (Abschnitt „Energie und Unschärfe“). Seite 1 des Plans entfällt, die neuen Seiten verlinken dorthin. Neue Plätze:
  1 Photoeffekt und Compton-Effekt, 2 Materiewellen und Doppelspalt, 3 Wellenpakete und Unschärferelation,
  4 vorhanden Schrödinger, 5 Der endliche Potentialtopf, 6 Potentialstufe und Tunneleffekt, 7 Der harmonische
  Oszillator, 8 Die Postulate der Quantenmechanik, 9 Übungen; die vorhandenen 2–9 rücken auf 10–17.
- **Seite fertig 20:53**: „Photoeffekt und Compton-Effekt“ (`seite_qm_photoeffekt.py`, Key
  `PHOTOEFFEKT_UND_COMPTON_EFFEKT`; e1–e4, c0, c1, c2, d1, d2): Beobachtungen, Einsteins Gleichung, Figur 1
  (Geraden für Cäsium und Zink, Frequenz per Regler, sichtbarer Bereich gelb), Gegenfeldmethode und Millikan,
  Photonen zählen (1240 eV nm, innerer Photoeffekt verlinkt auf „Halbleiter“), Compton mit Herleitung im Aufklapper
  und Figur 2 (Impulsdreieck, Winkel per Regler), sechs Aufgaben. Planck und Hohlraum verlinkt auf „Wärmestrahlung“,
  p = h/λ auf „Energie und Masse“. Figuren bei f = 4, 7, 16 und θ = 0°, 60°, 180° wie in Python (1,65/2,89/6,62 eV;
  λ′ = λ, 1,5 λ, 3 λ). Konzept 4e Zeile 3 „angefangen“.
- Seite auf dem Pi angelegt 20:53 (eine Anmeldung, abgemeldet 204): `PHOTOEFFEKT_UND_COMPTON_EFFEKT`,
  veröffentlicht, 9 `equationGuids` (`01a2332b-734a-7e30-9608-647af2388ccf_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 7 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 274 Seiten im Kern.
- **Seite fertig 21:01**: „Materiewellen und Doppelspalt“ (`seite_qm_materiewellen.py`, Key
  `MATERIEWELLEN_UND_DOPPELSPALT`; m1, m2, g1, b1): de Broglie mit Beispielen (Elektron, Neutron, C₆₀, Baseball,
  relativistisch 200 kV), Davisson und Germer, Thomson, Doppelspalt mit einzelnen Elektronen, Figur (500 Treffer mit
  festem Zufall, N per Regler, darunter Häufigkeit gegen |ψ|²), Borns Deutung mit Mischglied, sechs Aufgaben. Doppelspalt-
  Formeln bleiben auf „Interferenz“, Normierung auf „Schrödinger-Gleichung als Eigenwertgleichung“ (verlinkt). Erst
  175 KB Inhalt (600 Treffer, lange Bedingungsketten), mit Hilfsfunktionen `hy`/`c` und 500 Treffern 108 KB (wie
  „Radioaktivität“). Balken bei N = 10 wie in Python (3 und 2 Treffer abgeschnitten, sonst je einer).
- Seite auf dem Pi angelegt 21:01 (eine Anmeldung, abgemeldet 204): `MATERIEWELLEN_UND_DOPPELSPALT`, veröffentlicht,
  4 `equationGuids` (`01a23332-897b-70e2-b85d-04ce16baff7f_de`), Platz 2. Von außen ohne Anmeldung angesehen: 4
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 275 Seiten im Kern.
- **Seite fertig 21:07**: „Wellenpakete und Unschärferelation“ (`seite_qm_unschaerfe.py`, Key
  `WELLENPAKETE_UND_UNSCHAERFERELATION`; w1–w4, u1, u2, v1–v5, s1, s2): ebene Welle und Paket, Gaußsches Paket mit
  Figur (σ per Regler, oben Re ψ und Hülle, unten |φ(k)|², rot ±Δx und ±Δk), Heisenberg mit Kommutator, Energie und
  Zeit (Linienbreite), Phasen- und Gruppengeschwindigkeit, Auseinanderlaufen (Elektron 0,1 nm: τ = 1,7·10⁻¹⁶ s; Kugel
  1 g, 1 µm: 2·10¹⁹ s), Abschätzungen (Bohr-Radius und −13,6 eV, Nullpunktsenergie, keine Elektronen im Kern), sechs
  Aufgaben. Δt·Δω ≥ ½ bleibt auf „Faltung und Delta-Distribution“, Gruppengeschwindigkeit der Wellen auf „Überlagerung
  und stehende Wellen“ (verlinkt). „Kasten“ in Aufgabe 6 durch „Potentialtopf“ ersetzt. Figur bei σ = 0,5 und 3 wie
  in Python (Δk = 1 und 0,17).
- Seite auf dem Pi angelegt 21:07 (eine Anmeldung, abgemeldet 204): `WELLENPAKETE_UND_UNSCHAERFERELATION`,
  veröffentlicht, 13 `equationGuids` (`01a23338-6990-7d0a-91f0-ba33eca27a88_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 13 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 276 Seiten im Kern.
- **Seite fertig 21:19**: „Der endliche Potentialtopf“ (`seite_qm_endlicher_topf.py`, Key `ENDLICHER_POTENTIALTOPF`;
  t1–t5): Lösungen innen und außen, Eindringtiefe, Anschlussbedingungen, Bestimmungsgleichungen (Newton-Verfahren
  verlinkt), Zahl der Zustände ⌈2z₀/π⌉, Figur (Topf mit bis zu vier Zuständen, z₀ per Regler; Nullstellen in Python
  per Bisektion als Tabelle je Reglerstellung), Beispiel 1-nm-Schicht mit 1 eV (0,19 und 0,70 eV statt 0,38 und
  1,50 eV), sechs Aufgaben. Figur bei z₀ = 1, 3,25, 6 wie in Python (E/V₀ = 0,55; 0,14/0,52/0,99; 0,05/0,2/0,44/0,76).
- Seite auf dem Pi angelegt 21:19 (eine Anmeldung, abgemeldet 204): `ENDLICHER_POTENTIALTOPF`, veröffentlicht, 5
  `equationGuids` (`01a23342-d047-7059-8f06-a7f29feb1655_de`), Platz 5. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 277 Seiten im Kern.
- **Seite fertig 21:25**: „Potentialstufe und Tunneleffekt“ (`seite_qm_tunneleffekt.py`, Key
  `POTENTIALSTUFE_UND_TUNNELEFFEKT`; p1, p2, b1, b2): Stufe mit Reflexion auch bei E > V₀ (Rechenweg im Aufklapper),
  Barriere exakt und genähert, Figur (|ψ|² exakt, Energie und Breite per Regler; Formeln in Python gegen die komplexe
  Rechnung geprüft, Abweichung 10⁻¹⁶), Anwendungen (Alphazerfall U-238/Po-212, Rastertunnelmikroskop, Sonne, Flash),
  sechs Aufgaben. Figur bei (0,5; 2), (0,1; 0,5), (0,9; 4) wie in Python (T = 21,08 %, 59,76 %, 11,93 %).
- Seite auf dem Pi angelegt 21:25 (eine Anmeldung, abgemeldet 204): `POTENTIALSTUFE_UND_TUNNELEFFEKT`,
  veröffentlicht, 4 `equationGuids` (`01a23348-86a9-7f6d-9d3d-a4240f843213_de`), Platz 6. Von außen ohne Anmeldung
  angesehen: 4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 278 Seiten im Kern.
- **Seite fertig 21:30**: „Der harmonische Oszillator“ (`seite_qm_oszillator.py`, Key `HARMONISCHER_OSZILLATOR`;
  o1–o6, o3b, o4b, o4c, h1, h2): Hamilton-Operator, Leiteroperatoren mit Rechenweg, Leiter nach oben und unten,
  E = ħω(n + ½), Hermite-Funktionen, Figur (Parabel, Niveaus, |ψ_n|² und klassische Dichte, n per Regler; Anteil
  außerhalb der Umkehrpunkte in Python integriert: 15,73 % bis 7,02 %), Moleküle, Phononen, Photonen, sechs Aufgaben.
  Die Molekülseite behält Ergebnis und Grundzustand, verweist künftig hierher. Bei 760 px (5) verkleinert (0,96):
  Kommutator als eigene Gleichung.
- Seite auf dem Pi angelegt 21:30 (eine Anmeldung, abgemeldet 204): `HARMONISCHER_OSZILLATOR`, veröffentlicht, 11
  `equationGuids` (`01a2334d-9b5c-7a2e-83d0-4dd65c5f9464_de`), Platz 7. Von außen ohne Anmeldung angesehen: 10
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 279 Seiten im Kern.
- **Seite fertig 21:35**: „Die Postulate der Quantenmechanik“ (`seite_qm_postulate.py`, Key
  `POSTULATE_DER_QUANTENMECHANIK`; q1–q8, r1): fünf Postulate (Zustand, hermitesche Operatoren, Bornsche Regel,
  Zustand nach der Messung, Zeitentwicklung), Erwartungswert und Streuung mit Spin-Figur (θ per Regler, Balken für
  Messungen längs z und x, Erwartungswerte als Projektionen), Kommutator und Robertson mit Beweis über Cauchy-Schwarz
  im Aufklapper, sechs Aufgaben. Figur bei 0°, 105°, 270° wie in Python (37 %/98 %, −0,26/0,97); „−0“ bei 270° durch
  Runden vor dem Vorzeichen behoben.
- Seite auf dem Pi angelegt 21:35 (eine Anmeldung, abgemeldet 204): `POSTULATE_DER_QUANTENMECHANIK`, veröffentlicht,
  9 `equationGuids` (`01a23352-03d6-7a48-859a-f859c9640361_de`), Platz 8. Von außen ohne Anmeldung angesehen: 8
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 280 Seiten im Kern.
- **Seite fertig 21:38**: „Übungen: Anfänge der Quantenmechanik“ (`seite_ueb_qm_anfaenge.py`, Key
  `UEBUNGEN_ANFAENGE_DER_QUANTENMECHANIK`, `EXERCISE`): 16 Aufgaben in vier Typen (Photonen und Materiewellen,
  Unschärfe und Wellenpakete, Töpfe und Barrieren, Oszillator und Postulate), alle Zahlen in Python nachgerechnet.
- Seite auf dem Pi angelegt 21:38 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_ANFAENGE_DER_QUANTENMECHANIK`,
  veröffentlicht, 1 `equationGuids` (`01a23354-fc8e-7547-9dc7-d6a994c713cb_de`), Platz 9, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 281 Seiten im Kern.
- Link-Durchlauf Anfänge der Quantenmechanik (angewendet 21:44): 17 Handverweise (Block „# Anfänge der
  Quantenmechanik (2026-12-01 21:41)“, jetzt 154) auf Schrödinger-Gleichung als Eigenwertgleichung ×3, Rotation und
  Schwingung von Molekülen, Interferenz, Wärmestrahlung, Energie und Masse, Faltung und Delta-Distribution,
  Born-Oppenheimer, Radioaktivität, Halbleiter, Gitterschwingungen und Phononen, Drehimpuls, Spin, Skalarprodukte und
  Normen, Orthogonale Matrizen und Spektralsatz, Wasserstoffatom; dazu automatische Links. 18 Seiten geändert,
  zurückgelesen gleich, zweiter Probelauf 0. In 17 Skripten nachgezogen; Vergleich der 23 berührten Skripte (dazu alle
  neuen) mit dem Pi: 23 von 23 gleich.
- **Stück 3 fertig (21:46):** Konzept 4e Zeile 3 „fertig 2026-12-01, 21:46“ mit Absatz, `blockcontent.md` Abschnitt
  „Was an den Seiten zu den Anfängen der Quantenmechanik aufgefallen ist“ (fünf Punkte), `setup.md` privater Block
  20:47 bis 21:46 mit allen IDs, Regel `knowledge-base-module` Stand 21:46, Werkzeuge gespiegelt.
- Vorgemerkt 21:46 (0 Treffer geheimer Werte). Zwischenbericht zu Stück 3 an den Nutzer.
- **Stück 4 Atomphysik, Plan** (Auftrag 14:03, Konzept 4e Nr. 4). Neues Kapitel `PHYSIK/ATOMPHYSIK` „Atomphysik“ ohne
  Unterkapitel, Platz 10 zwischen Quantenmechanik und Molekülphysik. Vorhanden und nur verlinkt: Ablenkwinkel der
  Rutherford-Streuung („Zentralkräfte und Zweikörperproblem“), Pauli-Prinzip und 2n² („Spin und Stern-Gerlach-Versuch“),
  exakte Energien und Orbitale des Wasserstoffs („Wasserstoffatom: Radialgleichung und Orbitale“), Feinstruktur, Zeeman.
  Seiten:
  1. `RUTHERFORD_STREUUNG_UND_ATOMKERN` „Rutherford-Streuung und der Atomkern“ (Wirkungsquerschnitt aus b(θ),
     Geiger und Marsden, Kerngröße; Figur Bahnen je Stoßparameter).
  2. `SPEKTRALLINIEN_UND_BOHRSCHES_ATOMMODELL` „Spektrallinien und das Bohrsche Atommodell“ (Balmer, Rydberg, Serien,
     Bohrs Postulate, reduzierte Masse und Deuterium, wasserstoffähnliche Ionen, Grenzen; Figur Termschema).
  3. `FRANCK_HERTZ_VERSUCH` „Der Franck-Hertz-Versuch“ (Stromkurve mit Regler, 4,9 eV, UV-Linie).
  4. `MEHRELEKTRONENATOME_UND_PERIODENSYSTEM` „Mehrelektronenatome und Periodensystem“ (Abschirmung,
     Besetzungsreihenfolge, Hundsche Regeln; Figur Ionisierungsenergien).
  5. `ROENTGENSTRAHLUNG` „Röntgenstrahlung und das Moseley-Gesetz“ (Bremsstrahlung, Duane-Hunt, Kα, Moseley; Figur
     Spektrum einer Röhre mit Spannung per Regler).
  6. `UEBERGAENGE_UND_EINSTEIN_KOEFFIZIENTEN` „Übergänge, Lebensdauer und Einstein-Koeffizienten“ (Absorption,
     spontane und erzwungene Emission, Linienbreiten, Auswahlregeln, Besetzungsumkehr als Vorstufe des Lasers).
  7. `UEBUNGEN_ATOMPHYSIK` „Übungen: Atomphysik“ (16 Aufgaben).
- Kapitel angelegt 21:49 (`pi_gliederung.py`, eine Anmeldung, abgemeldet 204): `PHYSIK/ATOMPHYSIK` „Atomphysik“ (id 74),
  Reihenfolge der Physik-Kapitel gesetzt (200), Atomphysik auf Platz 10.
- **Seite fertig 21:52**: „Rutherford-Streuung und der Atomkern“ (`seite_at_rutherford.py`, Key
  `RUTHERFORD_STREUUNG_UND_ATOMKERN`; r1–r4): Geiger und Marsden, Ablenkwinkel (verlinkt auf Zentralkräfte), Figur
  (Hyperbelbahnen für zehn Stoßparameter, Energie per Regler, am Bildrand abgeschnitten), Wirkungsquerschnitt mit
  Rechenweg, Beispiel Gold 7,7 MeV (14,8 fm, Anteil 4·10⁻⁵ bei 1 µm), Kernradius, sechs Aufgaben. Figur bei E = 0,5,
  1, 4 wie in Python (127°/53°, 90°/28°, 28°/7°).
- Seite auf dem Pi angelegt 21:52 (eine Anmeldung, abgemeldet 204): `RUTHERFORD_STREUUNG_UND_ATOMKERN`,
  veröffentlicht, 4 `equationGuids` (`01a23361-7e67-7aa0-8513-d08d78d7ef01_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 282 Seiten im Kern.
- **Seite fertig 21:58**: „Spektrallinien und das Bohrsche Atommodell“ (`seite_at_bohr.py`, Key
  `SPEKTRALLINIEN_UND_BOHRSCHES_ATOMMODELL`; b1–b4, b2b): Linienspektrum, Rydberg-Formel und Serien, Bohrs drei
  Postulate mit Rechenweg, Termschema als Figur (Serie und oberes Niveau per Regler, λ und Farbbereich), reduzierte
  Masse und Deuterium (0,18 nm), Ionen mit einem Elektron, Grenzen des Modells, sechs Aufgaben. Figur bei 3→2, 6→2,
  6→1, 4→3 wie in Python (656,5 / 410,3 / 93,8 / 1875,6 nm). Bei 760 px (2) verkleinert (0,88): a₀ eigene Gleichung.
- Seite auf dem Pi angelegt 21:58 (eine Anmeldung, abgemeldet 204): `SPEKTRALLINIEN_UND_BOHRSCHES_ATOMMODELL`,
  veröffentlicht, 5 `equationGuids` (`01a23366-f65c-777f-ae96-dc34115f1658_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 283 Seiten im Kern.
- **Seite fertig 22:03**: „Der Franck-Hertz-Versuch“ (`seite_at_franck_hertz.py`, Key `FRANCK_HERTZ_VERSUCH`; f1):
  Aufbau, Stromkurve nach einem einfachen Modell (ausdrücklich als Modell gekennzeichnet; Kontaktspannung 2,7 V,
  Maxima bei 6,9 / 11,8 / 16,7 / 21,6 / 26,5 V) mit Spannung per Regler und Anregungszonen in der Röhre, Linie bei
  254 nm, Neon, sechs Aufgaben. Erst zählte die Röhre ohne Kontaktspannung (6 Zonen bei 30 V gegen 5 Einbrüche);
  jetzt rechnen Röhre und Kurve beide mit U − 2,7 V (bei 30 V fünf, bei 15 V zwei Zonen bei 0,40 und 0,80).
- Seite auf dem Pi angelegt 22:03 (eine Anmeldung, abgemeldet 204): `FRANCK_HERTZ_VERSUCH`, veröffentlicht, 1
  `equationGuids` (`01a2336b-9023-7df7-bb99-24396b05eb00_de`), Platz 3. Von außen ohne Anmeldung angesehen: 1
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 284 Seiten im Kern.
- **Seite fertig 22:07**: „Mehrelektronenatome und Periodensystem“ (`seite_at_periodensystem.py`, Key
  `MEHRELEKTRONENATOME_UND_PERIODENSYSTEM`; m1, m2): Abschirmung und Z_eff (Li 1,26), Abhängigkeit von ℓ,
  Besetzungsreihenfolge, Perioden 2/8/8/18/18/32/32 (statt 2n², Pauli verlinkt), Figur (erste Ionisierungsenergien
  Z = 1–20 als Tabellenwerte, Element per Regler mit Konfiguration und Grundzustand), Hundsche Regeln mit C, N, O,
  sechs Aufgaben. Figur bei Z = 1, 8, 19 angesehen (H 13,60; O 13,62 ³P₂; K 4,34).
- Seite auf dem Pi angelegt 22:07 (eine Anmeldung, abgemeldet 204): `MEHRELEKTRONENATOME_UND_PERIODENSYSTEM`,
  veröffentlicht, 2 `equationGuids` (`01a2336e-fadb-72f1-9907-3d9a03c9acde_de`), Platz 4. Von außen ohne Anmeldung
  angesehen: 2 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 285 Seiten im Kern.
- **Seite fertig 22:11**: „Röntgenstrahlung und das Moseley-Gesetz“ (`seite_at_roentgen.py`, Key `ROENTGENSTRAHLUNG`;
  x1, x2): Röhre, Bremsstrahlung und Duane-Hunt, K-Linien und Moseley (Cu 8,0 keV/155 pm gegen gemessen 8,05/154),
  Figur (Spektrum einer Molybdän-Röhre als Modell: Kramers-Band und Kα/Kβ erst über 20 kV, Spannung per Regler),
  Anwendungen, sechs Aufgaben. Figur bei 15, 30, 40 kV angesehen (λmin 82,7 / 41,3 / 31,0 pm). Erst `max` und
  `?:` im Figurtext (gibt es in JessieCode nicht sicher), ersetzt durch eine Hilfsfunktion; bei 760 px (2) verkleinert
  (0,73): Moseley-Gleichung auf zwei Zeilen.
- Seite auf dem Pi angelegt 22:11 (eine Anmeldung, abgemeldet 204): `ROENTGENSTRAHLUNG`, veröffentlicht, 2
  `equationGuids` (`01a23373-28dc-7ffc-a846-6a8b933ae9f8_de`), Platz 5. Von außen ohne Anmeldung angesehen: 2
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 286 Seiten im Kern.
- **Seite fertig 22:16**: „Übergänge, Lebensdauer und Einstein-Koeffizienten“ (`seite_at_einstein.py`, Key
  `UEBERGAENGE_UND_EINSTEIN_KOEFFIZIENTEN`; e1–e7, e2c, e4b): drei Vorgänge, Einstein-Relationen aus Planck mit
  Rechenweg, Lebensdauer, natürliche und Doppler-Breite (Na 1,7 GHz gegen 10 MHz), Auswahlregeln und metastabile
  Zustände (21-cm-Linie verlinkt auf „Feinstruktur“, dort geprüft), Besetzungsumkehr mit Figur (zwei gegen vier
  Niveaus, Pumprate per Regler), sechs Aufgaben. Laser nur als Ausblick ohne Seitentitel (kommt mit Stück 8).
  Figur bei W = 0, 2, 10 A wie in Python (0,4 und 0,67 bei 2 A).
- Seite auf dem Pi angelegt 22:16 (eine Anmeldung, abgemeldet 204): `UEBERGAENGE_UND_EINSTEIN_KOEFFIZIENTEN`,
  veröffentlicht, 9 `equationGuids` (`01a23376-fc02-7f1f-a5f2-bf30b5b760e9_de`), Platz 6. Von außen ohne Anmeldung
  angesehen: 8 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 287 Seiten im Kern.
- **Seite fertig 22:21**: „Übungen: Atomphysik“ (`seite_ueb_atomphysik.py`, Key `UEBUNGEN_ATOMPHYSIK`, `EXERCISE`;
  s1, m3 als Gleichungen): 16 Aufgaben in vier Typen (Rutherford und Kern, Spektren, mehrere Elektronen und
  Röntgenlinien, Übergänge), alle Zahlen in Python nachgerechnet. Erst ohne Gleichung (Messung fand keine Zeilen,
  Übungsseiten brauchen eine), dann zwei Aufgaben mit Gleichung; bei 760 px (1) verkleinert (0,75): R_H in den Text.
- Seite auf dem Pi angelegt 22:21 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_ATOMPHYSIK`, veröffentlicht, 2
  `equationGuids` (`01a2337c-0c89-7ff6-b7fa-436b2778024a_de`), Platz 7, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 2 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 288 Seiten im Kern.
- Link-Durchlauf Atomphysik (angewendet 22:26): 14 Handverweise (Block „# Atomphysik (2026-12-01 22:23)“, jetzt 168)
  auf Zentralkräfte, Wasserstoffatom ×2 (dabei „2, 8 und 18 sind die Längen der Perioden“ berichtigt), Spin, Zeeman,
  Rotation und Schwingung, Der Hertzsche Dipol, Weitere Verteilungen, Molekülorbitale, Wellenpakete, Radioaktivität,
  Kristallstruktur, dazu zwei eigene Seiten: Ich hatte „Hertzscher Dipol“ statt „Der Hertzsche Dipol“ geschrieben
  (Probelauf meldete „Titel ohne Seite“), auf dem Pi und in den Skripten berichtigt. 13 Seiten geändert, zurückgelesen
  gleich, zweiter Probelauf 0; 18 Skripte mit dem Pi verglichen: 18 von 18 gleich.
- **Stück 4 fertig (22:27):** Konzept 4e Zeile 4 „fertig 2026-12-01, 22:27“ mit Absatz, `blockcontent.md` Abschnitt
  „Was an den Seiten zur Atomphysik aufgefallen ist“ (fünf Punkte), `setup.md` privater Block 21:48 bis 22:27 mit allen
  IDs, Regel `knowledge-base-module` Stand 22:27, Werkzeuge gespiegelt.
- Vorgemerkt 22:28 (0 Treffer). Zwischenbericht zu Stück 4 an den Nutzer.
- **Stück 5 Kern-, Teilchen- und Astrophysik, Plan** (Konzept 4e Nr. 5; Kapitel id 70 mit Unterkapiteln KERNPHYSIK 71,
  TEILCHENPHYSIK 72, ASTROPHYSIK 73). Vorhanden: „Radioaktivität“, „Zerfallsketten und Altersbestimmung“; Massendefekt am
  Heliumkern auf „Energie und Masse“; Neutronensterne, Schwarze Löcher, Friedmann und Hintergrundstrahlung in der ART.
  Neue Seiten (Platz im Unterkapitel):
  - KERNPHYSIK: 3 `KERNAUFBAU_UND_BINDUNGSENERGIE` „Kernaufbau und Bindungsenergie“ (Nuklidkarte, Bindungsenergie je
    Nukleon, Tröpfchenmodell mit Figur), 4 `KERNSPALTUNG_UND_KERNFUSION` „Kernspaltung und Kernfusion“, 5
    `UEBUNGEN_KERNPHYSIK` „Übungen: Kernphysik“.
  - TEILCHENPHYSIK: 1 `TEILCHEN_UND_WECHSELWIRKUNGEN` „Teilchen und Wechselwirkungen: das Standardmodell“, 2
    `ERHALTUNGSSAETZE_UND_ZERFAELLE` „Erhaltungssätze, Zerfälle und Feynman-Diagramme“, 3 `BESCHLEUNIGER_UND_DETEKTOREN`
    „Beschleuniger und Detektoren“, 4 `UEBUNGEN_TEILCHENPHYSIK` „Übungen: Teilchenphysik“.
  - ASTROPHYSIK: 1 `STERNE_ENERGIE_UND_ENTWICKLUNG` „Sterne: Energiequelle und Entwicklung“, 2 `STERNLEICHEN` „Weiße
    Zwerge, Neutronensterne und Schwarze Löcher“, 3 `URKNALL_UND_ELEMENTE` „Urknall und die Entstehung der Elemente“, 4
    `UEBUNGEN_ASTROPHYSIK` „Übungen: Astrophysik“.
- 22:29–22:31 Seite „Kernaufbau und Bindungsenergie“ geschrieben (`seite_kp_bindung.py`), Inhalt ohne Formelfehler, Figur bei A = 10, 56, 238 gezeichnet; weiter im Abschnitt 2026-12-02 06:36.

## 2026-11-30 22:47 – Auftrag: Integralrechnung in Analysis 1

- Ansage (wörtlich, Antwort auf meine Frage, ob ich die fehlende Integralrechnung ergänzen soll): „ja mach“.
- Geprüft: Unterkapitel `MATHE/ANALYSIS_EINS/INTEGRALRECHNUNG` (id 37) gibt es, ohne Seiten. Integrale werden schon
  benutzt (Mehrfach-, Kurven- und Oberflächenintegrale, Bogenlänge, Fourier, Residuensatz, Statistik, Arbeit), aber
  die Grundlagen fehlen. Ebenfalls leer: Reelle Zahlen, Folgen, Reihen, Stetigkeit, Elementare Funktionen,
  Funktionenfolgen; Differentialrechnung hat nur Newton-Verfahren und Taylor (im Bericht nennen, nicht bauen).
- Plan: neun Seiten im Unterkapitel Integralrechnung, Titel genau so, je mit Figur und Aufgaben: 1 „Das bestimmte
  Integral und Riemann-Summen“, 2 „Stammfunktion und Hauptsatz“, 3 „Partielle Integration“, 4 „Integration durch
  Substitution“, 5 „Partialbruchzerlegung“, 6 „Uneigentliche Integrale“, 7 „Anwendungen der Integralrechnung“,
  8 „Numerische Integration“ (verwandt), 9 „Übungen: Integralrechnung“. Danach Links (auch von den Seiten, die
  Integrale schon benutzen), Vergleich, Doku.
- **Seite 1 fertig 22:51**: „Das bestimmte Integral und Riemann-Summen“ (`seite_int_riemann.py`, Unterkapitel
  `INTEGRALRECHNUNG`; r1, r3, r4, e1, e2, e2b, e3, m1, m2): Riemann-Summen mit Figur (JSXGraph `riemannsum`,
  n und Art per Regler; die Summe rechnet die Figur selbst, weil JessieCode `.Value()` daran nicht erlaubt),
  Definition, ∫x² aus der Definition, Rechenregeln, Mittelwertsatz, sechs Aufgaben.
- Seite auf dem Pi angelegt 22:51 (eine Anmeldung, abgemeldet 204): `BESTIMMTES_INTEGRAL_UND_RIEMANN_SUMMEN`,
  veröffentlicht, 9 `equationGuids` (`01a22e71-2fd2-73dc-9ab9-f459fb37a0d6_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 9 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 211 Seiten im Kern.
- **Seite 2 fertig 22:56**: „Stammfunktion und Hauptsatz“ (`seite_int_hauptsatz.py`; i1, h1, h1_a, s1, t1, h2, h3,
  h4): Integralfunktion mit Figur (Fläche bis x oben, F mit Tangente unten; Fläche als feine Riemann-Summe zwischen
  Achse und Kurve, weil eine geschlossene Kurve am Sprung abriss), Hauptsatz beide Teile, Grundintegrale als Tabelle
  (`\hline` kennt der Prüfer nicht, deshalb `{l|l}`), Physik, variable Grenzen, sechs Aufgaben.
- Seite auf dem Pi angelegt 22:56 (eine Anmeldung, abgemeldet 204): `STAMMFUNKTION_UND_HAUPTSATZ`, veröffentlicht, 8
  `equationGuids` (`01a22e75-2dad-7a9d-874a-18431fad7703_de`), Platz 2. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 212 Seiten im Kern.
- **Seite 3 fertig 22:59**: „Partielle Integration“ (`seite_int_partiell.py`; p1, p2, b1–b7): Regel, LIATE,
  geometrische Bedeutung mit Figur (zwei Flächen aus Polygonen mit 24 beweglichen Ecken), Beispiele (Potenzen,
  Faktor 1, im Kreis, Reduktionsformel/Wallis, mit Grenzen), sechs Aufgaben (u. a. Gammafunktion, Fourier-Koeffizienten).
- Seite auf dem Pi angelegt 22:59 (eine Anmeldung, abgemeldet 204): `PARTIELLE_INTEGRATION`, veröffentlicht, 9
  `equationGuids` (`01a22e78-9d0f-764a-b18d-74cf92f30009_de`), Platz 3. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 213 Seiten im Kern.
- **Seite 4 fertig 23:02**: „Integration durch Substitution“ (`seite_int_substitution.py`; s1–s6): Regel mit
  Figur (gleich große Flächen über x und über u = x², Regler b), lineare und logarithmische Substitution, Beispiele,
  Substitution rückwärts (Kreis, sinh, Weierstraß), sechs Aufgaben (u. a. Ellipse, Normierung der Normalverteilung).
- Seite auf dem Pi angelegt 23:02 (eine Anmeldung, abgemeldet 204): `INTEGRATION_DURCH_SUBSTITUTION`,
  veröffentlicht, 6 `equationGuids` (`01a22e7b-335a-7733-b329-f0c4f6e44711_de`), Platz 4. Von außen ohne Anmeldung
  angesehen: 6 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 214 Seiten im Kern.
- **Seite 5 fertig 23:06**: „Partialbruchzerlegung“ (`seite_int_partialbruch.py`; p1–p3, b1, b2, i1, i2):
  Polynomdivision, Ansatz-Tabelle (ohne Wörter in der Formel), Zuhaltemethode, Teile integrieren, Figur zu
  1/(x² + q) (ln, Doppelpol, arctan), sechs Aufgaben (u. a. logistisch, Laplace). Partialbrüche wurden auf
  „Laplace-Transformation“ und „Trennung der Variablen“ schon benutzt; beim Link-Durchlauf dorthin verlinken.
- Seite auf dem Pi angelegt 23:06 (eine Anmeldung, abgemeldet 204): `PARTIALBRUCHZERLEGUNG`, veröffentlicht, 7
  `equationGuids` (`01a22e7e-e365-77ea-9d99-d4228c58f5c8_de`), Platz 5. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 215 Seiten im Kern.
- **Seite 6 fertig 23:10**: „Uneigentliche Integrale“ (`seite_int_uneigentlich.py`; u1–u4, k1, w1): zwei Arten,
  Hauptwert, Potenzen als Maßstab mit Figur (p und Abschnitt b per Regler, beide Seiten), Vergleichskriterium,
  bedingte Konvergenz, wichtige Werte (Gauß verlinkt auf „Transformationsformel“ g4), Arbeit ins Unendliche,
  sechs Aufgaben (u. a. Gabriels Horn, C-14).
- Seite auf dem Pi angelegt 23:10 (eine Anmeldung, abgemeldet 204): `UNEIGENTLICHE_INTEGRALE`, veröffentlicht, 6
  `equationGuids` (`01a22e82-829d-7469-a4f6-5b44cb050e65_de`), Platz 6. Von außen ohne Anmeldung angesehen: 6
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 216 Seiten im Kern.
- **Seite 7 fertig 23:13**: „Anwendungen der Integralrechnung“ (`seite_int_anwendungen.py`; a1, v0–v2, m1, s1, s2,
  g1): Fläche zwischen Kurven, Cavalieri, Rotationskörper mit Figur (Vase mit Querschnitten, Regler b), Schalen,
  Mantelfläche, Schwerpunkt, Guldin, Physik; Bogenlänge und Trägheitsmoment nur verlinkt; sechs Aufgaben.
- Seite auf dem Pi angelegt 23:13 (eine Anmeldung, abgemeldet 204): `ANWENDUNGEN_DER_INTEGRALRECHNUNG`,
  veröffentlicht, 8 `equationGuids` (`01a22e85-1cc5-79bf-ac24-90e79923b94d_de`), Platz 7. Von außen ohne Anmeldung
  angesehen: 8 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 217 Seiten im Kern.
- **Seite 8 fertig 23:17**: „Numerische Integration“ (`seite_int_numerisch.py`; n1, n2, n4, f1, f2, r1): Mittelpunkt,
  Trapez, Simpson mit Figur (`riemannsum` mit 'trapezoidal'/'simpson', Summe selbst gerechnet, deutsche Zahlen
  über eigene Formatfunktion), Fehler, Beispiel e^(−x²), Richardson, Romberg, Gauß, sechs Aufgaben.
- Seite auf dem Pi angelegt 23:17 (eine Anmeldung, abgemeldet 204): `NUMERISCHE_INTEGRATION`, veröffentlicht, 6
  `equationGuids` (`01a22e89-2fc9-7824-b454-8a0b3e19cc5d_de`), Platz 8. Von außen ohne Anmeldung angesehen: 6
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 218 Seiten im Kern.
- **Seite 9 fertig 23:20**: „Übungen: Integralrechnung“ (`seite_ueb_integral.py`, Art `EXERCISE`): 25 neue Aufgaben in
  sechs Typen. Alle neun Seiten im Unterkapitel Integralrechnung stehen; 219 Seiten, 35 Übungsseiten.
- Seite auf dem Pi angelegt 23:20 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_INTEGRALRECHNUNG`, veröffentlicht, 2
  `equationGuids` (`01a22e8b-cd7d-79f3-89be-fb5919ff6e90_de`), Platz 9, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 2 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 219 Seiten im Kern.
- **Link-Durchlauf fertig**: Probelauf 18 neue Links auf 15 Seiten (7 Vorwärtsverweise, 11 Sätze von Hand: Laplace und
  Trennung → Partialbruchzerlegung; Trennung, Transformationsformel, Bogenlänge → Substitution; Gradientenfelder,
  Wahrscheinlichkeit → Hauptsatz; Normalverteilung → numerische Integration; Residuen-Integrale → uneigentliche
  Integrale; Fourier-Reihen, lineare DGL erster Ordnung → partielle Integration); angewendet (eine Anmeldung,
  abgemeldet 204), 15 von 15 zurückgelesen und gleich; zweiter Probelauf 0. Dieselben Änderungen in elf älteren
  Skripten; `pi_vergleich.py`: 19 von 19 gleich, 103 Links. 219 Seiten, 35 Übungsseiten.
- **Doku fertig**: Konzept Abschnitt 4d (neu, mit den weiter leeren Unterkapiteln), Lücke in 4c als erledigt markiert,
  `blockcontent.md` Abschnitt „Integralrechnung“ (sechs Punkte), `setup.md` privater Block mit allen ids, Regel
  `knowledge-base-module` (Stand 23:25).
- **Vorgemerkt 23:26** (`vormerken.sh`): Dateien unter `docu/`; Treffer geheimer Werte: 0; HEAD weiter `e131ab4`,
  nichts committet. Kein Code geändert, kein Bau. **Auftrag 22:47 erledigt.** Nicht selbst gesehen: Regler auf dem
  Pi bedient, Links dort angeklickt, Telefon, Chrome.
- **23:26 Bericht gegeben.** Nächster Auftrag: Abschnitt „2026-12-01 14:03“ darüber.

## 2026-11-30 21:53 – Auftrag: Lagrange-Mechanik, extra ausführlich, mit vielen Beispielaufgaben

- Ansage (wörtlich, Antwort auf meine Frage nach der Lagrange-Mechanik): „ja bitte extra ausführlich lagrange
  mechanik mit genügend beispielaufgaben“.
- Geprüft (Regel: genannte Themen prüfen, Verwandtes mitnehmen): Vorhanden und nur verlinkt: Lagrange-Multiplikatoren
  („Extrema mit Nebenbedingungen“), zwei gekoppelte Pendel und ω₀ aus V″ („Schwingungen“), Systeme linearer
  Differentialgleichungen, Wirkung und Lagrangedichte der Felder („Feldtheorie: der Feldstärketensor“), effektives
  Potential der ART, Kepler. Fehlt: Zwangsbedingungen, d’Alembert, Lagrange-Gleichungen, Variationsrechnung,
  Noether, Normalmoden als Verfahren, Hamilton-Mechanik.
- Plan: in `PHYSIK/MECHANIK` nach „Übungen: Mechanik“ (Plätze 9 bis 18) zehn Seiten, Titel genau so, je mit Figur und
  Aufgaben: 9 „Zwangsbedingungen und generalisierte Koordinaten“, 10 „Das Prinzip von d’Alembert und die
  Lagrange-Gleichungen“, 11 „Lagrange-Gleichungen: Beispiele Schritt für Schritt“, 12 „Variationsrechnung und
  Hamiltonsches Prinzip“, 13 „Zwangskräfte und Lagrange-Multiplikatoren“, 14 „Erhaltungsgrößen und das
  Noether-Theorem“, 15 „Zentralkräfte und Zweikörperproblem“, 16 „Kleine Schwingungen und Normalmoden“,
  17 „Hamilton-Mechanik“ (verwandt), 18 „Übungen: Lagrange- und Hamilton-Mechanik“. Danach Links, Vergleich, Doku.
- **Seite 9 fertig 21:58**: „Zwangsbedingungen und generalisierte Koordinaten“ (`seite_lg_zwang.py`; z1, f1, q1, q2,
  t1, t2, t2b, d1, d1b, d2, d3): Freiheitsgrade, holonom/skleronom/rheonom/nicht holonom, generalisierte Koordinaten,
  Konfigurationsraum mit Figur (Doppelpendel und Torus, zwei Regler), T als quadratische Form, Doppelpendel,
  Zwangskräfte, sechs Aufgaben. Gelernt: Der Prüfer kennt `\dots` nicht, `\ldots` geht.
- Seite auf dem Pi angelegt 21:58 (eine Anmeldung, abgemeldet 204):
  `ZWANGSBEDINGUNGEN_UND_GENERALISIERTE_KOORDINATEN`, veröffentlicht, 11 `equationGuids`
  (`01a22e40-e6c6-7863-9e8e-6b936f05c599_de`), Platz 9. Von außen ohne Anmeldung angesehen: 10 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 201 Seiten im Kern.
- **Seite 10 fertig 22:04**: „Das Prinzip von d’Alembert und die Lagrange-Gleichungen“ (`seite_lg_lagrange.py`;
  v1, v2, a1, g1, g2, h1, h2, l0, l1, l2, b1–b4): virtuelle Arbeit mit Figur (Pendel, F, Z, δr, Regler 0°–80°),
  Hebel, d’Alembert, generalisierte Kräfte, Herleitung (Rechenweg), L = T − V, Rezept, Pendel, Fallmaschine,
  sechs Aufgaben (Hebel, Feder, schiefe Ebene mit Reibung, Rolle mit Trägheit, Eichung, Dissipationsfunktion).
- Seite auf dem Pi angelegt 22:04 (eine Anmeldung, abgemeldet 204):
  `PRINZIP_VON_D_ALEMBERT_UND_LAGRANGE_GLEICHUNGEN`, veröffentlicht, 14 `equationGuids`
  (`01a22e46-5033-773e-81c4-1ea726a04c0a_de`), Platz 10. Von außen ohne Anmeldung angesehen: 12 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 202 Seiten im Kern.
- **Seite 11 fertig 22:10**: „Lagrange-Gleichungen: Beispiele Schritt für Schritt“ (`seite_lg_beispiele.py`, Key
  `LAGRANGE_GLEICHUNGEN_BEISPIELE`; r1, k1–k3, w1, w2, w2b, p1, p2, z1, z2, s1, s2, d1, d2, f1–f3, e1–e3): neun
  durchgerechnete Systeme (Draht, Ring mit Figur „effektives Potential, Symmetriebrechung“, Keil, bewegte
  Aufhängung, Rollen, Kugel- und Kegelpendel, Doppelpendel, Federpendel, Ladung im Feld), sechs Aufgaben.
  Bei 760 waren sechs Gleichungen zu breit; geteilt, danach keine.
- Seite auf dem Pi angelegt 22:10 (eine Anmeldung, abgemeldet 204): `LAGRANGE_GLEICHUNGEN_BEISPIELE`,
  veröffentlicht, 21 `equationGuids` (`01a22e4b-2768-7d8a-9698-4cb65a5232ca_de`), Platz 11. Von außen ohne Anmeldung
  angesehen: 20 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 203 Seiten im Kern.
- **Seite 12 fertig 22:16**: „Variationsrechnung und Hamiltonsches Prinzip“ (`seite_lg_variation.py`; j1–j4, el, b1,
  c1–c3, k1, h1–h3): Funktionale, Euler-Lagrange mit Figur (Länge benachbarter Wege, L(ε)), Beltrami,
  Brachistochrone mit Figur (Zykloide gegen Gerade, Regler für das Ziel), Kettenlinie, Hamiltonsches Prinzip,
  relativistische Wirkung, Ausblick Felder und Feynman, sechs Aufgaben. Aufgefallen: In Analysis 1 fehlt die
  Integralrechnung ganz (auch partielle Integration); hier nur die Formel im Text, im Bericht nennen.
  Für den Link-Durchlauf merken: Geodäten (Euler-Lagrange im Rechenweg) und Feldstärketensor (Ausblick Wirkung)
  von Hand auf diese Seite verlinken.
- Seite auf dem Pi angelegt 22:16 (eine Anmeldung, abgemeldet 204): `VARIATIONSRECHNUNG_UND_HAMILTONSCHES_PRINZIP`,
  veröffentlicht, 13 `equationGuids` (`01a22e50-c0ff-7f1e-b2b8-2cfb7ce8fc64_de`), Platz 12. Von außen ohne Anmeldung
  angesehen: 11 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 204 Seiten im Kern.
- **Seite 13 fertig 22:19**: „Zwangskräfte und Lagrange-Multiplikatoren“ (`seite_lg_multiplikatoren.py`; m1–m4,
  p1–p3, k1, k2, a1, c1): Methode mit Herleitung, erste Art, Bedingungen an Geschwindigkeiten, Seilkraft des Pendels
  mit Figur (Startwinkel 10°–170°, schlaffes Seil grau), Abheben von der Kuppe (48,2°), Fallmaschine, Kette,
  sechs Aufgaben (u. a. Dido, rollende Scheibe nicht holonom).
- Seite auf dem Pi angelegt 22:19 (eine Anmeldung, abgemeldet 204): `ZWANGSKRAEFTE_UND_LAGRANGE_MULTIPLIKATOREN`,
  veröffentlicht, 11 `equationGuids` (`01a22e54-1818-7137-a811-95f8383df8db_de`), Platz 13. Von außen ohne Anmeldung
  angesehen: 11 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 205 Seiten im Kern.
- **Seite 14 fertig 22:23**: „Erhaltungsgrößen und das Noether-Theorem“ (`seite_lg_noether.py`; z1, e1–e3, n1, n2):
  zyklische Koordinaten, h und Energie (mit Gegenbeispiel drehender Draht), Noether mit Beweis, Figur (Oszillator,
  Drehsymmetrie per Regler gebrochen, L_z(t) und E), Tabelle Symmetrie → Erhaltungsgröße, Runge-Lenz, sechs
  Aufgaben (u. a. Schraubensymmetrie, Galilei → Schwerpunktsatz).
- Seite auf dem Pi angelegt 22:23 (eine Anmeldung, abgemeldet 204): `ERHALTUNGSGROESSEN_UND_NOETHER_THEOREM`,
  veröffentlicht, 6 `equationGuids` (`01a22e57-4ea6-70f2-be57-2b5c2dcab8c3_de`), Platz 14. Von außen ohne Anmeldung
  angesehen: 6 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 206 Seiten im Kern.
- **Seite 15 fertig 22:28**: „Zentralkräfte und Zweikörperproblem“ (`seite_lg_zentral.py`; z0, z1, z1b, c1–c3, c3b,
  b1–b3, r1): reduzierte Masse (Erde–Mond, Sonne–Jupiter, Wasserstoff), effektives Potential mit Figur (Kepler,
  ℓ und E per Regler, Bahn daneben, zu kleine Energie wird auf den Kreis begrenzt), Binet, Exzentrizität,
  Runge-Lenz, Bertrand, Rutherford, sechs Aufgaben. Kepler-Gesetze nur verlinkt.
- Seite auf dem Pi angelegt 22:28 (eine Anmeldung, abgemeldet 204): `ZENTRALKRAEFTE_UND_ZWEIKOERPERPROBLEM`,
  veröffentlicht, 11 `equationGuids` (`01a22e5b-bf9c-7c96-9214-2688f4f6e945_de`), Platz 15. Von außen ohne Anmeldung
  angesehen: 11 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 207 Seiten im Kern.
- **Seite 16 fertig 22:33**: „Kleine Schwingungen und Normalmoden“ (`seite_lg_normalmoden.py`; s1–s6, p1, p1b, p2,
  p2b, m1, m2, m2b): quadratische Näherung mit Massen- und Steifigkeitsmatrix, Eigenwertproblem, Orthogonalität,
  Normalkoordinaten, Nullmoden, Doppelpendel mit Figur (Form 1, 2 oder gemischt, Zeit per Regler), dreiatomiges
  Molekül (CO₂: Modell 1,91, gemessen 1,69), sechs Aufgaben. Zwei gekoppelte Pendel nur verlinkt („Schwingungen“).
- Seite auf dem Pi angelegt 22:33 (eine Anmeldung, abgemeldet 204): `KLEINE_SCHWINGUNGEN_UND_NORMALMODEN`,
  veröffentlicht, 13 `equationGuids` (`01a22e60-31ad-7c34-80db-f21f3d1750bb_de`), Platz 16. Von außen ohne Anmeldung
  angesehen: 13 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 208 Seiten im Kern.
- **Seite 17 fertig 22:36**: „Hamilton-Mechanik“ (`seite_lg_hamilton.py`; h0–h2, k1, k2, f1, p1, p2, l1): Legendre
  (verlinkt Thermodynamische Potentiale), kanonische Gleichungen mit Herleitung, Phasenraum mit Figur (Pendel,
  Separatrix, Energie per Regler), Fläche und Bohr-Sommerfeld, Poisson-Klammern und Kommutator, Liouville,
  sechs Aufgaben.
- Seite auf dem Pi angelegt 22:36 (eine Anmeldung, abgemeldet 204): `HAMILTON_MECHANIK`, veröffentlicht, 9
  `equationGuids` (`01a22e63-2478-76f0-8bb9-10fb0eac5c9a_de`), Platz 17. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 209 Seiten im Kern.
- **Seite 18 fertig 22:40**: „Übungen: Lagrange- und Hamilton-Mechanik“ (`seite_ueb_lagrange.py`, Art `EXERCISE`):
  27 neue Aufgaben in sechs Typen (L aufstellen, Gleichungen lösen, Erhaltungsgrößen, Zwangskräfte,
  Variationsrechnung, Hamilton und Normalmoden). Alle zehn Seiten stehen (Mechanik Plätze 9 bis 18); 210 Seiten.
- Seite auf dem Pi angelegt 22:40 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_LAGRANGE_UND_HAMILTON_MECHANIK`,
  veröffentlicht, 2 `equationGuids` (`01a22e67-62d2-7a3e-a1fe-d2aa4c2d3d93_de`), Platz 18, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 2 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 210 Seiten im Kern.
- **Link-Durchlauf fertig 22:45**: Probelauf 20 neue Links auf 12 Seiten (13 Vorwärtsverweise, 7 von Hand:
  Feldstärketensor und Geodäten → Variationsrechnung, Schwingungen → Normalmoden, Schwarzschild und Kepler-Gesetze →
  Zentralkräfte, Thermodynamische Potentiale und Schrödinger-Gleichung → Hamilton-Mechanik); angewendet (eine
  Anmeldung, abgemeldet 204), 12 von 12 zurückgelesen und gleich; zweiter Probelauf 0. Dieselben Änderungen in
  sieben älteren Skripten; `pi_vergleich.py`: 17 von 17 gleich, 144 Links. 210 Seiten, 34 Übungsseiten.
- **Doku fertig**: Konzept Abschnitt 4c (neu) und ART-Absatz angepasst, `blockcontent.md` Abschnitt
  „Lagrange-Mechanik“ (sechs Punkte), `setup.md` privater Block mit allen ids, Regel `knowledge-base-module`
  (Stand 22:45). Berichtigung: Der Eintrag zum Link-Durchlauf hieß zuerst „22:47“, echte Zeit 22:45.
- **Vorgemerkt 22:46** (`vormerken.sh`): Dateien unter `docu/`; Treffer geheimer Werte: 0; HEAD weiter `e131ab4`,
  nichts committet. Kein Code geändert, kein Bau. **Auftrag 21:53 erledigt.** Nicht selbst gesehen: Regler auf dem
  Pi bedient, Links dort angeklickt, Telefon, Chrome.
- **22:46 Bericht gegeben.** Nächster Auftrag: Abschnitt „2026-11-30 22:47“ darüber.

## 2026-11-30 16:35 – Auftrag: Fourier, Plasmonenkopplung und Valenzbänder, Thermodynamik, Eisen-Kohlenstoff, ART

- Ansage (wörtlich): „in mathe will ich noch super ausführlich die fourier zerlegung und entwicklung haben, als
  theorie und mit einigen aufgaben die das jeweils nochmal konkret verdeutlichen. wenn ich dir themen nenne prüfe
  auch immer ob wir diese themen schon haben und wenn nein ob es noch verwandte themen gibt, die wir dann
  mitaufgreifen könnnten. in der festkörper und oder molekülphysik sollten wir auch auf jeden fall die
  plasmonenkopplung behandeln und ich meine die valenzbänder, zumindest kann ich mich daran noch shemenhaft
  erinnern. und thermodynamik nicht vergessen das kreisprozess gerechne. bei werkstoffkunde auch das eisen
  kohlenstoff zeug behandeln. zu deinen fragen: 1. du kannst das gern umordnen wie es in der literatur üblich ist.
  werkstoffkunde würde ich bei physik lassen, weil das ja so zu sgen nur ein wenn auch ein sehr umfangreiches modul
  ist. ergänzung. mach auch noch ein kapitel allgemeine relativitätstheorie, wenn wir schon ein SRT haben ;)“
- Neue Regel für immer (in `Vollidiot` festhalten): Nennt der Nutzer Themen, prüfe ich, ob es sie schon gibt, und
  wenn nicht, welche verwandten Themen mit aufgegriffen werden können.
- Antworten auf meine Fragen: (1) Kapitel in Physik so ordnen, wie es in der Literatur üblich ist. (2) Werkstoffkunde
  bleibt ein Kapitel in Physik.
- Geprüft 16:35 (Seitenliste vom Pi, 157 Seiten): Fourier nur als Nebenthema auf „Reelle Integrale mit dem
  Residuensatz“; keine Laplace-Transformation; keine Thermodynamik (nur Wärmekapazität fester Körper,
  Wärmeleitung durch Phononen, Wärmedehnung); keine Molekülphysik; keine Plasmonen (Drude-Modell steht auf
  „Freies Elektronengas“); Valenzband auf „Bändermodell“ und „Halbleiter“, aber ohne Bänder aus Atomorbitalen;
  Eisen-Kohlenstoff nur als Stahlecke auf „Eisen und Stahl“ (dort auch Härten und Glühen); keine ART (vorhanden:
  „Gravitation und Kepler-Gesetze“, „Vierervektoren“, „Feldtheorie: der Feldstärketensor“).
- Plan (Reihenfolge des Nutzers, je Kapitel wie bisher: schreiben, prüfen, getrennt messen, anlegen, verlinken,
  vergleichen, Doku, vormerken):
  0. Regel speichern; Kapitel in Physik umordnen (Grundlagen, Mechanik, Thermodynamik, Elektrizitätslehre,
     Elektrodynamik, Wellen und Optik, SRT, ART, Quantenmechanik, Molekülphysik, Festkörperphysik, Werkstoffkunde;
     neue Kapitel werden beim Anlegen an ihren Platz gesetzt).
  1. Mathe, neues Kapitel „Fourier-Analysis“: Orthogonalität, Fourier-Reihen (reell, komplex), Konvergenz mit
     Gibbs und Parseval, Fourier-Transformation, Faltung und Delta, Anwendungen auf Differentialgleichungen,
     diskrete Transformation und Abtasttheorem; verwandt dazu Laplace-Transformation; zwei Übungsseiten.
  2. Physik, neues Kapitel „Molekülphysik“ (verwandt, Grundlage für beides): Born-Oppenheimer, H₂⁺ und
     Molekülorbitale, Hybridisierung, Rotation und Schwingung, Übungen. In der Festkörperphysik dazu: „Bänder aus
     Atomorbitalen“ (Tight-Binding, Valenzband von Silizium), „Plasmonen“, „Plasmonenkopplung“; Übungen ergänzen.
  3. Physik, neues Kapitel „Thermodynamik“ mit vielen gerechneten Kreisprozessen (ideales Gas, Hauptsätze,
     Zustandsänderungen, Carnot, Otto, Diesel, Joule, Stirling, Entropie, reale Gase, Potentiale, Übungen).
  4. Werkstoffkunde: vollständiges Eisen-Kohlenstoff-Diagramm und Wärmebehandlung (ZTU) als eigene Seiten;
     „Eisen und Stahl“ dann ohne Doppelungen, mit Links.
  5. Physik, neues Kapitel „Allgemeine Relativitätstheorie“.
- Regel gespeichert 16:37: `Vollidiot/check-topics-and-related.md` (Themen prüfen, Verwandtes mitnehmen), Zeile im
  Index; drei andere Index-Zeilen dafür kürzer gefasst (Einzelheiten stehen in den Regel-Dateien), Index 16,4 KiB.
- Kapitel in Physik umgeordnet 16:39: `pi_gliederung.py` kann jetzt auch die Kapitel einer Rubrik ordnen (Plan mit
  `chapterKeysInOrder`; derselbe Endpunkt `PUT /api/admin/knowledge-section/listing-position`, den es für
  Unterkapitel schon gab). Eine Anmeldung, 200, abgemeldet 204. Von außen gelesen: Grundlagen 1, Mechanik 2,
  Elektrizitätslehre 3, Elektrodynamik 4, Wellen und Optik 5, SRT 6, Quantenmechanik 7, Festkörperphysik 8,
  Werkstoffkunde 9. Adressen der Seiten unverändert (sie enthalten nur Keys).
- **Kapitel 1 dieses Auftrags (Fourier-Analysis), Plan, 16:40.** Neues Kapitel `MATHE/FOURIER_ANALYSIS` hinter
  Funktionentheorie. Seiten (Titel genau so): 1 „Periodische Funktionen und Orthogonalität“, 2 „Fourier-Reihen“,
  3 „Komplexe Fourier-Reihe“, 4 „Konvergenz von Fourier-Reihen“, 5 „Übungen: Fourier-Reihen“, 6
  „Fourier-Transformation“, 7 „Faltung und Delta-Distribution“, 8 „Fourier-Methoden für Differentialgleichungen“,
  9 „Diskrete Fourier-Transformation und Abtasttheorem“, 10 „Laplace-Transformation“ (verwandt), 11 „Übungen:
  Fourier-Transformation“. Jede Theorieseite bekommt am Ende einen Block „Aufgaben zu dieser Seite“ (drei bis fünf
  Aufgaben mit Ansatz und Lösung zum Aufklappen), weil der Nutzer Aufgaben will, „die das jeweils nochmal konkret
  verdeutlichen“. Verlinkt statt neu geschrieben: Skalarprodukt, Basis, Euler-Formel, Taylorreihe, Fourier-Integrale
  mit dem Residuensatz, erzwungene Schwingung, Wellengleichung, Saite, Einzelspalt, Normalverteilung, Wechselstrom.
- **Kapitel `MATHE/FOURIER_ANALYSIS` angelegt 16:40** (id 66, 201) und in derselben Anmeldung auf Platz 7 gesetzt
  (vor Statistik, 200, abgemeldet 204); von außen gelesen.
- Fourier-Analysis, Seite 1 „Periodische Funktionen und Orthogonalität“ (`seite_fa_orthogonal.py`): 15 Gleichungen
  (p1 bis p3, s1, s2 Skalarprodukt und Norm, o1 bis o3 Orthogonalität mit Rechenweg o1a, o1b, k1 bis k3
  Koeffizienten und beste Näherung, x1 Beispiel, a4_l1 in einer Aufgabe), fünf Aufgaben mit Ansatz und Lösung,
  eine Figur mit zwei Reglern (Produkt zweier Grundschwingungen auf einer Periode, positive Fläche rot, negative
  blau; das Integral wird angezeigt). Neu in Figuren: Fläche unter einer Kurve mit dem JSXGraph-Element
  `integral` (vorher an einer Probe getestet; seine vier Hilfspunkte ausgeblendet). Links auf „Polarform und
  Euler-Formel“, „Skalarprodukt“, „Basis“, „Taylorreihe“. Nachgerechnet: alle Orthogonalitätsrelationen für
  m, n = 0 bis 3 numerisch, Beispiel b₁ = 2 und dass es das Minimum ist, Aufgaben (a₁ = −4, π²/3, −2/3, Normen).
  Erste Messung 16:44: Zeilen (3) und (10) bei 760 verkleinert, NICHT hochgeladen; beide auf zwei Zeilen, zweite
  Messung 16:44 bei 1300/1000/760: nichts verkleinert, 11 von 11 Aufklappern offen; Bild angesehen.
- Seite auf dem Pi angelegt 16:45 (eine Anmeldung, abgemeldet 204): `PERIODISCHE_FUNKTIONEN_UND_ORTHOGONALITAET`,
  veröffentlicht, 15 `equationGuids` (`01a22d21-beed-72c5-af7f-aad61c7a0416_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 12 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 158 Seiten im Kern.
- Vorwärtsverweise auf dieser Seite, noch ohne Link: „Komplexe Fourier-Reihe“, „Fourier-Reihen“ (zweimal).
- Fourier-Analysis, Seite 2 „Fourier-Reihen“ (`seite_fa_reihen.py`): 18 Gleichungen (r1 Reihe, y1, y2 Symmetrie, b1
  bis b8 die vier Grundbeispiele Rechteck, Sägezahn, Dreieck, gleichgerichteter Sinus, a1 Amplitude und Phase, x1
  Rechteckspannung 1 kHz, h1 Sinusreihe auf [0, L], vier Gleichungen in Aufgaben), sechs Aufgaben mit Lösung,
  eine Figur mit zwei Reglern (Funktion und Zahl der Glieder; drei Perioden, Teilsumme, Amplitudenspektrum bis
  n = 12, fehlender Anteil der mittleren Leistung). Neu in Figuren: Schleife `for (…; …; …)` in einer Funktion
  (vorher an einer Probe getestet, Wert gleich der Rechnung). Die Koeffizientenformeln stehen nur auf Seite 1
  und sind verlinkt. Nachgerechnet: alle Koeffizienten der Beispiele und Aufgaben für n = 1 bis 6 numerisch,
  Mittelwerte, Amplituden 6,37/2,12/1,27 V, π²/6, Leistungsanteil 6,69 % in der Figur. Erste Messung 16:51:
  sieben Zeilen bei 760 verkleinert (ausgeschriebene Reihen), NICHT hochgeladen; jede auf zwei Zeilen, ein
  „mit“ aus einer Formelzeile genommen; letzte Messung 16:52 bei 1300/1000/760: nichts verkleinert, 12 von 12
  Aufklappern offen; Bild angesehen.
- Seite auf dem Pi angelegt 16:53 (eine Anmeldung, abgemeldet 204): `FOURIER_REIHEN`, veröffentlicht, 18
  `equationGuids` (`01a22d28-eec0-7860-a943-50a2b083254c_de`), Platz 2. Von außen ohne Anmeldung angesehen: 14
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 159 Seiten im Kern.
- Vorwärtsverweise auf dieser Seite, noch ohne Link: „Konvergenz von Fourier-Reihen“ (zweimal), „Fourier-Methoden
  für Differentialgleichungen“ (zweimal).
- Fourier-Analysis, Seite 3 „Komplexe Fourier-Reihe“ (`seite_fa_komplex.py`): 13 Gleichungen (u1 Euler, c1 bis c3
  Reihe, Orthogonalität, Koeffizienten, z1, z2 Umrechnung, g1 bis g3 Verschieben, Ableiten, Modulieren mit
  Rechenweg g2a, p1 Pulsfolge, zwei in Aufgaben), fünf Aufgaben mit Lösung, eine Figur mit Regler (Pulsfolge
  oben, Koeffizienten c₋₁₂ bis c₁₂ als Balken mit der Hülle sin x/x unten; Tastverhältnis einstellbar; bei 0,25
  und 0,1 angesehen). Links auf „Polarform und Euler-Formel“ (zweimal), „Fourier-Reihen“ (zweimal), „Periodische
  Funktionen und Orthogonalität“. Nachgerechnet (numerisch): Orthogonalität, Rechteck, e^t, Dreieck und seine
  Ableitung, Verschiebung um eine Viertelperiode, Umrechnung an einer beliebigen reellen Funktion, Pulsfolge
  c₀ bis c₄, 0,225 und 0,159. Messungen 16:56 (Zeile (3) bei 760 auf 0,96, NICHT hochgeladen; Formel gekürzt),
  16:57 sauber, nach einer Wortänderung 16:58 noch einmal sauber; Bild angesehen. **Fehler von mir:** Die letzte
  Messung und das Anlegen standen in einem Befehl. Die Sperre in `anlegen.sh` hat die Messung geprüft (sauber),
  es ist also nichts Falsches hochgegangen; trotzdem halte ich die Regel „nie verketten“ wieder ein.
- Seite auf dem Pi angelegt 16:58 (eine Anmeldung, abgemeldet 204): `KOMPLEXE_FOURIER_REIHE`, veröffentlicht, 13
  `equationGuids` (`01a22d2d-aaa1-76c9-9129-3d5694a0df75_de`), Platz 3. Von außen ohne Anmeldung angesehen: 10
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 160 Seiten im Kern.
- Vorwärtsverweise auf dieser Seite, noch ohne Link: „Fourier-Methoden für Differentialgleichungen“,
  „Fourier-Transformation“, „Faltung und Delta-Distribution“.
- Fourier-Analysis, Seite 4 „Konvergenz von Fourier-Reihen“ (`seite_fa_konvergenz.py`): 8 Gleichungen (d1
  Dirichlet, d2 gleichmäßige Konvergenz, g1 Gibbs-Konstante, p1, p2 Parseval komplex und reell, p3 π²/8 aus
  Parseval, k1 Klirrfaktor, a2_l1 π⁴/90 in einer Aufgabe), fünf Aufgaben mit Lösung, eine Figur mit Regler
  (Teilsumme des Rechtecks nahe am Sprung, erste Spitze markiert, Grenzwert 1,179 eingezeichnet; bei n = 9 und
  n = 99 angesehen). Links auf „Fourier-Reihen“ (viermal), „Komplexe Fourier-Reihe“, „Periodische Funktionen
  und Orthogonalität“, „Taylorreihe“. Vorab ausgerechnet und nachgeprüft: Gibbs-Konstante 1,1790 (8,95 % der
  Sprunghöhe), Lage und Höhe der ersten Spitze für n = 1 bis 199, Leibniz-Reihe, π⁴/90, Koeffizienten von
  t³ − π²t, Klirrfaktoren 0,483 und 0,803, nötige Gliederzahlen 41 und 61. In der Figur zuerst ungerundete
  Zahlen (Hilfsfunktion stand hinter ihrer Verwendung) und Achsenzahlen auf der Kurve; behoben. Getrennt
  gemessen 17:02 bei 1300/1000/760: nichts verkleinert, 10 von 10 Aufklappern offen; Bild angesehen.
- Seite auf dem Pi angelegt 17:02 (eine Anmeldung, abgemeldet 204): `KONVERGENZ_VON_FOURIER_REIHEN`, veröffentlicht,
  8 `equationGuids` (`01a22d31-d7b4-7ac5-b61d-826b5010cf8e_de`), Platz 4. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 161 Seiten im Kern.
- Fourier-Analysis, Seite 5 „Übungen: Fourier-Reihen“ (`seite_fa_ueb_reihen.py`, Art Übung): 19 selbst geschriebene
  Aufgaben mit Ansatz und Lösung in vier Typen (Koeffizienten berechnen 5, Periode, Symmetrie, Umformen 6,
  Konvergenz und Parseval 4, Anwendungen 4: Tiefpass, Gleichrichter, gezupfte Saite, Lautsprecher); keine
  Aufgabe doppelt zu den Aufgaben auf den Theorieseiten. Alle Koeffizienten vorab numerisch gegen die
  geschlossenen Formeln gerechnet (e^−|t|, halber Sägezahn, Pulsfolge, cos(t/2), t komplex, cosh(t − π),
  Tiefpass 11,4/2,35/0,95 V, Gleichrichter 207/138/27,6 V, Saite, 23 Teiltöne). In der Zusammenfassung stand
  „zwanzig“, berichtigt auf neunzehn. Getrennt gemessen 17:07 bei 1300/1000/760: nichts verkleinert, 38 von 38
  Aufklappern offen; Bild angesehen.
- Seite auf dem Pi angelegt 17:07 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_FOURIER_REIHEN`, veröffentlicht, 7
  `equationGuids` (`01a22d36-0c51-7741-97dd-1e753d17aa60_de`), Platz 5, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 0 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 162 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Faltung und Delta-Distribution“.
- Fourier-Analysis, Seite 6 „Fourier-Transformation“ (`seite_fa_transformation.py`): 16 Gleichungen (h1 Übergang von
  der Reihe, d1, d2 Transformation und Rücktransformation, b1 bis b4 Rechteck, einseitige und zweiseitige
  Exponentialfunktion, Gauß mit Rechenweg b4a, r1 bis r5 Rechenregeln, drei in Aufgaben), fünf Aufgaben mit
  Lösung, eine Figur mit zwei Reglern (Puls oben, Spektrum unten; Rechteck, Gauß, zweiseitig exponentiell bei
  gleicher Halbwertsbreite; Produkt der Halbwertsbreiten 7,58/5,55/2,77, vorab ausgerechnet; drei Stellungen
  angesehen, erste Nullstelle nachgemessen). Links auf „Komplexe Fourier-Reihe“ (zweimal), „Reelle Integrale mit
  dem Residuensatz“, „Normalverteilung“, „Schwingungen“, „Beugung“. Nachgerechnet (numerische Integrale): alle
  vier Grundbeispiele bei drei Frequenzen, 1/(1 + t²) (Abweichung nur durch Abschneiden des Integrals, belegt),
  alle fünf Rechenregeln an der Gauß-Funktion, Aufgaben 3 bis 5. Erste Messung 17:12: Zeile (16) bei 760
  verkleinert, NICHT hochgeladen; auf zwei Zeilen, zweite Messung 17:13 bei 1300/1000/760: nichts verkleinert;
  Bild angesehen.
- Seite auf dem Pi angelegt 17:13 (eine Anmeldung, abgemeldet 204): `FOURIER_TRANSFORMATION`, veröffentlicht, 16
  `equationGuids` (`01a22d3b-7c92-7d97-b1fb-6bd5ea8ead35_de`), Platz 6. Von außen ohne Anmeldung angesehen: 12
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 163 Seiten im Kern.
- Fourier-Analysis, Seite 7 „Faltung und Delta-Distribution“ (`seite_fa_faltung.py`): 11 Gleichungen (f1 Faltung,
  s1, s2 Faltungssatz mit Rechenweg s1a, l1 lineare Systeme, t1 bis t3 Delta und Spektren, p1 Plancherel, p2
  Unschärferelation, a4_l1 in einer Aufgabe), sechs Aufgaben mit Lösung, eine Figur mit zwei Reglern (oben f
  und das gespiegelte, verschobene g mit der Fläche ihres Produkts, unten das Ergebnis mit Punkt; g wählbar:
  Rechteck oder e^−τ). **Fehler in der Figur, beim Ansehen bemerkt:** Das JSXGraph-Element `integral` füllt
  immer bis zur Achse y = 0; bei einer angehobenen Grundlinie war ein breites Band gefüllt. Obere Grundlinie
  auf y = 0 gelegt. Links auf „Fourier-Transformation“ (viermal), „Komplexe Fourier-Reihe“, „Normalverteilung“,
  „Wechselstrom“, „Ein- und Ausschaltvorgänge“. Nachgerechnet (numerisch): beide Faltungen der Figur an mehreren
  Stellen, Gauß mal Gauß (Breiten 0,4 und 0,3 geben 0,5), Transformierte des Dreiecks, Plancherel, Unschärfe der
  Gauß-Funktion = 1/2, Delta als Grenzwert schmaler Pulse, Übertragungsfunktion des RC-Glieds, Aufgabe 5
  (0,865 und 0,117). Getrennt gemessen 17:17 bei 1300/1000/760: nichts verkleinert, 13 von 13 Aufklappern
  offen; Bild angesehen.
- Seite auf dem Pi angelegt 17:18 (eine Anmeldung, abgemeldet 204): `FALTUNG_UND_DELTA_DISTRIBUTION`,
  veröffentlicht, 11 `equationGuids` (`01a22d3f-f034-7f53-94cf-931a7076e23a_de`), Platz 7. Von außen ohne Anmeldung
  angesehen: 9 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 164 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Diskrete Fourier-Transformation und Abtasttheorem“.
- Fourier-Analysis, Seite 8 „Fourier-Methoden für Differentialgleichungen“ (`seite_fa_dgl.py`): 10 Gleichungen (s1
  bis s3 Schwinger mit periodischer Kraft und Übertragungsfunktion, w1 bis w3 Wärmeleitung mit Produktansatz und
  Sinusreihe, v1, v2 Saite, g1, g2 Wärmeleitung ohne Ränder), fünf Aufgaben mit Lösung, zwei Figuren mit Reglern:
  Schwinger mit Rechteckkraft (Anregung und Dämpfung einstellbar; Auslenkung aus 21 Gliedern, stärkste
  Oberschwingung wird genannt; bei Ω = 0,33 und 0,9 angesehen), abkühlender Stab (Zeit einstellbar; volle Reihe
  und erstes Glied; Mitte 77,23 °C bei τ = 0,05 und 47,45 °C bei 0,1 wie vorab gerechnet). Links auf „Lineare
  Differentialgleichungen zweiter Ordnung“ (zweimal), „Trennung der Variablen“, „Wellen: Grundbegriffe“,
  „Überlagerung und stehende Wellen“ und vier Seiten des Kapitels. Nachgerechnet: alle Lösungen durch Einsetzen
  in ihre Gleichungen (numerische Ableitungen), Wärmeleitungskern, Zeitkonstanten 921 s und 102 s, Breiten
  4,7/14,8/46,9 cm, 14 Minuten, Beträge bei Ω = 0,33 (im Entwurf 4,24 für Ω = 1/3, jetzt 4,20 passend zum
  Regler). Erste Messung 17:23: Zeilen (8) und (10) bei 760 verkleinert, NICHT hochgeladen; auf zwei Zeilen,
  zweite Messung 17:24 sauber; Bild angesehen.
- Seite auf dem Pi angelegt 17:25 (eine Anmeldung, abgemeldet 204): `FOURIER_METHODEN_FUER_DIFFERENTIALGLEICHUNGEN`,
  veröffentlicht, 10 `equationGuids` (`01a22d46-69c1-735a-87cf-914693ba7225_de`), Platz 8. Von außen ohne Anmeldung
  angesehen: 10 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 165 Seiten im Kern.
- Fourier-Analysis, Seite 9 „Diskrete Fourier-Transformation und Abtasttheorem“ (`seite_fa_dft.py`): 8 Gleichungen
  (n1 Abtasttheorem, n2 Rekonstruktion, n3 Aliasing, d1, d2 DFT und Umkehrung, d3 Beispiel N = 4 von Hand, f1, f2
  FFT), fünf Aufgaben mit Lösung, zwei Figuren mit Reglern: Aliasing (Signalfrequenz einstellbar, Abtastwerte und
  die langsamste Schwingung durch dieselben Werte; bei 3 Hz und 13 Hz angesehen), Leckeffekt (DFT von 32 Werten,
  Perioden im Fenster und Hann-Fenster einstellbar; Werte 0,61/0,66 und 0,42 wie vorab gerechnet). Links auf
  „Faltung und Delta-Distribution“ (zweimal), „Fourier-Transformation“, „Komplexe Fourier-Reihe“, „Konvergenz
  von Fourier-Reihen“, „Polarform und Euler-Formel“ (Einheitswurzeln). Nachgerechnet: DFT von (1, 2, 0, −1) und
  Rückweg, Kosinus mit 3 Perioden auf 16 Werten, Rekonstruktion eines bandbegrenzten Signals mit der Spaltfunktion,
  Aliasing (gleiche Abtastwerte), Orthogonalität der Einheitswurzeln, FFT-Zerlegung für alle m, Zahlen der
  Aufgaben. Erste Messung 17:29: drei Zeilen verkleinert, zwei davon mit Text in der Formel; Text in die Sätze
  gezogen, die FFT-Zerlegung auf zwei Zeilen, „statt“ als Pfeil; ein ungenauer Satz zur FFT genau gefasst (und
  nachgerechnet). Letzte Messung 17:30 sauber; Bild angesehen.
- Seite auf dem Pi angelegt 17:31 (eine Anmeldung, abgemeldet 204):
  `DISKRETE_FOURIER_TRANSFORMATION_UND_ABTASTTHEOREM`, veröffentlicht, 8 `equationGuids`
  (`01a22d4b-b15f-7b46-b516-29ff583d49b6_de`), Platz 9. Von außen ohne Anmeldung angesehen: 8 Gleichungen, 2 von 2
  Figuren gezeichnet, keine Fehler; 166 Seiten im Kern.
- Fourier-Analysis, Seite 10 „Laplace-Transformation“ (verwandt; `seite_fa_laplace.py`): 11 Gleichungen (d1
  Definition, p1 Tabelle der Paare, r1 bis r4 Ableitung mit Anfangswerten, Dämpfung, Verzögerung, Faltung, x1
  bis x3 drei Anfangswertprobleme, h1 Übertragungsfunktion, a3_l1 in einer Aufgabe), sechs Aufgaben mit Lösung,
  eine Figur mit zwei Reglern (Pole in der s-Ebene, stabile Halbebene eingefärbt, daneben die Impulsantwort; bei
  δ = 0,2, 1 und −0,1 angesehen). Links auf „Fourier-Transformation“, „Faltung und Delta-Distribution“,
  „Residuensatz“, „Lineare Differentialgleichungen erster und zweiter Ordnung“, „Ein- und Ausschaltvorgänge“.
  Nachgerechnet (numerische Laplace-Integrale bei s = 1,3 + 0,4i): alle Paare der Tabelle und der Aufgaben,
  Ableitungsregel, alle Lösungen durch Einsetzen in die Gleichungen samt Anfangswerten, Endwert 3/2. Getrennt
  gemessen 17:34 bei 1300/1000/760: nichts verkleinert, 12 von 12 Aufklappern offen; Bild angesehen.
- Seite auf dem Pi angelegt 17:35 (eine Anmeldung, abgemeldet 204): `LAPLACE_TRANSFORMATION`, veröffentlicht, 11
  `equationGuids` (`01a22d4f-7b1b-7703-abde-67e56fd7dc4a_de`), Platz 10. Von außen ohne Anmeldung angesehen: 10
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 167 Seiten im Kern.
- Fourier-Analysis, Seite 11 „Übungen: Fourier-Transformation“ (`seite_fa_ueb_trans.py`, Art Übung): 18 selbst
  geschriebene Aufgaben mit Ansatz und Lösung in vier Typen (Transformationen 5, Regeln, Faltung, Plancherel 4,
  Delta, Abtasten, DFT 4, Anwendungen und Laplace 5). Alle Ergebnisse vorab numerisch geprüft (Transformierte
  von t e^−at, Dreieck, Wellenzug, verschobener modulierter Gauß, verschobener Lorentz, t·Gauß; ∫ sin²x/x² = π;
  Faltung von e^−|t| mit sich selbst an drei Stellen; DFT; Speichenrad −1,2 Hz; Linienbreite 9,9 MHz; 80 MHz;
  drei Laplace-Lösungen). Vier Verweise standen ohne Seitennamen (nur „(↗)“); ergänzt. Messungen 17:39, 17:41,
  17:42 jeweils sauber, 36 von 36 Aufklappern offen; Bild angesehen.
- Seite auf dem Pi angelegt 17:43 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_FOURIER_TRANSFORMATION`,
  veröffentlicht, 8 `equationGuids` (`01a22d56-e9e4-7871-b258-76079ce61777_de`), Platz 11, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 0 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 168 Seiten im Kern.
- **Kapitel Fourier-Analysis abgeschlossen, 17:44 bis 17:50.** Drei lose Sätze auf älteren Seiten von Hand benannt
  („Überlagerung und stehende Wellen“: Klangfarbe → „Fourier-Reihen“; „Reelle Integrale mit dem Residuensatz“:
  Fourier-Transformationen → „Fourier-Transformation“; „Weitere Verteilungen“: Linienbreite →
  „Fourier-Transformation“). Probelauf 18 Links auf 9 Seiten; `--anwenden` 17:46: eine Anmeldung, abgemeldet 204,
  geändert 9, Fehler 0, zurückgelesen und gleich 9 von 9. **Fehler im Link-Werkzeug bemerkt:** Der zweite
  Probelauf meldete denselben Satz noch einmal, weil mein Eintrag Text anhängt und der alte Text im neuen
  enthalten bleibt; ein dritter Lauf hätte ihn verdoppelt. Auf dem Pi steht er nur einmal (gezählt).
  `pi_seitenlinks.py` überspringt einen Eintrag jetzt, wenn der Teil des neuen Textes vor dem Seitentitel schon da
  ist; danach Probelauf 0. Alle 14 Skripte neu erzeugt und verglichen: gleich 14 von 14, 134 Links, 168 Seiten,
  29 Übungsseiten. Werkzeuge gespiegelt.
- Doku nachgezogen: Konzept Abschnitt 4a (Antworten des Nutzers, Umordnung) und neuer Abschnitt 4b (Themen vom
  2026-11-30 mit Prüfergebnis und Stand), `blockcontent.md` (Abschnitt „Was an den Seiten zur Fourier-Analysis
  aufgefallen ist“, acht Punkte), `setup.md` (privat: Umordnung, ids der elf Seiten), Regel
  `knowledge-base-module` (Antworten, neuer Auftrag, Stand 17:46).
- **Vorgemerkt 17:50** (`vormerken.sh`): dieselben vier Dateien unter `docu/`; Treffer geheimer Werte: 0; HEAD weiter
  `e131ab4`, nichts committet. Kein Code geändert, kein Bau.
- **Punkt 2 des Auftrags, Plan, 17:52.** Plasmonenkopplung und Valenzbänder gehören in die Festkörperphysik; als
  verwandtes Thema und Grundlage für beides kommt ein Kapitel „Molekülphysik“ nach Quantenmechanik: Molekülorbitale
  sind dieselbe Rechnung wie Bänder aus Atomorbitalen (Kette, Ring), und die Kopplung zweier Plasmonen wird genau
  wie zwei Atomorbitale in bindende und lockernde Moden aufgespalten. Vorhanden und nur verlinkt: Wasserstoffatom
  und Orbitale, Pauli-Prinzip, Drehimpuls, Trägheitsmoment, Schwingungen, Bindung in Festkörpern, Bändermodell,
  Drude-Modell (Freies Elektronengas). Seiten (Titel genau so):
  - Molekülphysik: 1 „Born-Oppenheimer-Näherung und das Wasserstoff-Molekülion“, 2 „Molekülorbitale und chemische
    Bindung“, 3 „Hybridisierung und konjugierte Moleküle“, 4 „Rotation und Schwingung von Molekülen“, 5 „Übungen:
    Molekülphysik“.
  - Festkörperphysik, eingeschoben: „Plasmonen“ und „Plasmonenkopplung“ nach „Freies Elektronengas“, „Bänder aus
    Atomorbitalen“ nach „Bändermodell“; neue Aufgaben als zusätzlicher Typ auf „Übungen: Festkörperphysik“. Die
    Seiten dahinter rücken nach; dafür neues Werkzeug `pi_plaetze.py` (Plätze mehrerer Seiten in einer Anmeldung
    über das normale Ändern).
- **Kapitel angelegt 17:52** (`pi_gliederung.py`, eine Anmeldung, Abmelden 204): `PHYSIK/MOLEKUELPHYSIK`
  „Molekülphysik“ (Zeile 201); Reihenfolge der Physik von außen gelesen: 1 Grundlagen, 2 Mechanik,
  3 Elektrizitätslehre, 4 Elektrodynamik, 5 Wellen und Optik, 6 SRT, 7 Quantenmechanik, 8 Molekülphysik,
  9 Festkörperphysik, 10 Werkstoffkunde.
- **Seite 1 angelegt 18:06** (eine Anmeldung, Abmelden 204): `BORN_OPPENHEIMER_UND_WASSERSTOFF_MOLEKUELION`
  „Born-Oppenheimer-Näherung und das Wasserstoff-Molekülion“, Platz 1, 26 Gleichungen, zwei Figuren (Potentialkurven
  U₊/U₋ und Dichte entlang der Achse, Abstand je mit Regler), sechs Aufgaben. Verwandt aufgenommen, weil es fehlte:
  das Variationsprinzip mit Beweis. Zahlen vorher nachgerechnet: LCAO 2,49 a₀ und 1,76 eV, mit ζ = 1,24 dann
  2,00 a₀ und 2,35 eV, genau 2,00 a₀ und 2,79 eV. Messung: bei 760 px war das Gleichungssystem in Matrixform
  verkleinert (0,92), jetzt zwei Zeilen und die Säkulargleichung eigens; danach in allen Breiten nichts verkleinert,
  15 von 15 Aufklappern offen. Von außen ohne Anmeldung: 22 Gleichungen sichtbar (4 in geschlossenen Aufklappern),
  2 Figuren gezeichnet, keine Probleme. Mein Fehler beim Aufruf: zuerst den Dateinamen mit Ordner übergeben; die Sperre
  hat abgebrochen, bevor etwas gesendet wurde.
- **Seite 2 angelegt 18:16** (eine Anmeldung, Abmelden 204): `MOLEKUELORBITALE_UND_CHEMISCHE_BINDUNG`
  „Molekülorbitale und chemische Bindung“, Platz 2, 9 Gleichungen, drei Figuren (Überlappung σ/π als Skizze;
  Schema der Molekülorbitale Li₂ bis Ne₂ mit Regler für das Molekül, Elektronen nach Hund, Wechsel σ2p/π2p
  zwischen N₂ und O₂; polare Bindung im Modell mit zwei Niveaus, Δ einstellbar), sieben Aufgaben. Verwandt
  aufgenommen: Ansatz von Heitler und London, parallele Spins und Austausch (verlinkt auf „Magnetismus der
  Festkörper“), Ionizitätsgrad. Zahlen für H₂ selbst nachgerechnet (Zwei-Elektronen-Integrale über 1s-Orbitale):
  Molekülorbital-Ansatz 2,7 eV bei 0,85 Å, Heitler-London 3,2 eV bei 0,87 Å; die 10 eV für parallele Spins stehen
  ausdrücklich als Wert dieses Ansatzes da. Messung: nichts verkleinert, 14 von 14 Aufklappern offen; von außen
  9 Gleichungen, 3 Figuren gezeichnet, keine Probleme.
- **Seite 3 angelegt 18:24** (eine Anmeldung, Abmelden 204): `HYBRIDISIERUNG_UND_KONJUGIERTE_MOLEKUELE`
  „Hybridisierung und konjugierte Moleküle“, Platz 3, 10 Gleichungen, zwei Figuren (Hybridorbital als
  Polardiagramm, Mischung n einstellbar, Winkel aus cos θ = −1/n; Hückel-Niveaus für Kette oder Ring mit 2 bis 12
  Atomen samt Skizze des Moleküls, Elektronen nach Hund, π-Energie, Lücke und Gewinn durch Delokalisierung), sechs
  Aufgaben. Verwandt aufgenommen: freie Elektronenpaare (Wasser, Ammoniak), Einfach-/Doppel-/Dreifachbindung,
  Regel 4n + 2, Farbe langer Ketten, Polyacetylen, Übergang zu Diamant und Graphit. Figuren geprüft mit Benzol,
  Cyclobutadien (zwei ungepaarte Elektronen, kein Gewinn) und Kette aus 7 Atomen (halb besetztes Niveau bei α).
  Messung: nichts verkleinert, 13 von 13 Aufklappern offen; von außen 10 Gleichungen, 2 Figuren gezeichnet.
- **Seite 4 angelegt 18:30** (eine Anmeldung, Abmelden 204): `ROTATION_UND_SCHWINGUNG_VON_MOLEKUELEN`
  „Rotation und Schwingung von Molekülen“, Platz 4, 16 Gleichungen, zwei Figuren (Morse-Potential mit seinen
  Niveaus, ħω/Dₑ einstellbar; Schwingungs-Rotations-Spektrum von H³⁵Cl mit R- und P-Zweig, Temperatur einstellbar),
  sieben Aufgaben. Verwandt aufgenommen, weil es fehlte: der quantenmechanische harmonische Oszillator mit
  Herleitung über Leiteroperatoren (die Seite „Gitterschwingungen und Phononen“ nennt nur das Ergebnis und bekommt
  beim Link-Durchgang am Kapitelende einen Verweis hierher); dazu Franck-Condon-Prinzip und charakteristische
  Temperaturen. Zahlen nachgerechnet (CO 1,13 Å; HCl 516 N/m, DCl 2145 cm⁻¹, D₀ 4,43 eV; H₂ nach Morse 17 statt
  15 Niveaus, so auch im Text). Messung: nichts verkleinert, 15 von 15 Aufklappern; von außen 13 Gleichungen
  (3 in geschlossenem Aufklapper), 2 Figuren gezeichnet.
- **Seite 5 angelegt 18:40** (eine Anmeldung, Abmelden 204): `UEBUNGEN_MOLEKUELPHYSIK` „Übungen: Molekülphysik“,
  Platz 5, Art `EXERCISE`, zwanzig Aufgaben in fünf Typen (Variationsprinzip und LCAO; Molekülorbitale; Hybride und
  Hückel; Rotation und Schwingung; gemischt), alle Zahlen vorher nachgerechnet. Vor dem Messen geändert: Aufgabe b1
  sprach vom „Kasten“ (Teilchen im Kasten), jetzt „unendlich hoher Potentialtopf“ wie auf der Schrödinger-Seite;
  die Seite hatte keine abgesetzte Gleichung (Sperre hätte gegriffen), jetzt drei, die beiden Linienformeln auf je
  zwei Zeilen (bei 760 px vorher 0,84). Kapitel Molekülphysik damit vollständig: 5 Seiten.
- **Festkörperphysik, Plätze 18:41:** neue Reihenfolge 1 Kristall … 6 Freies Elektronengas, 7 Plasmonen,
  8 Plasmonenkopplung, 9 Bändermodell, 10 Bänder aus Atomorbitalen, 11 Halbleiter, 12 Magnetismus,
  13 Supraleitung, 14 Übungen. Zuerst die vorhandenen Seiten umsetzen (`pi_plaetze.py`, eine Anmeldung).
- **Plätze 18:43, ohne Wirkung und ohne Schaden** (`pi_plaetze.py`, eine Anmeldung, Abmelden 204): fünf Seiten
  sollten auf 9, 11, 12, 13, 14 rücken. Das Backend antwortete 7→9, 7→11, 7→11, 8→11, 8→11; danach standen von außen
  alle fünf wieder auf 7 bis 11 in der alten Reihenfolge. Ursache, am Code belegt
  (`KnowledgePageService.createListingPositionsWithPageAt`): Der Platz ist ein Rang; jedes Setzen zählt alle
  Geschwister ab 1 neu durch, ein Platz hinter dem letzten heißt „ans Ende“. Meine fünf Schritte haben sich so genau
  aufgehoben. Inhalte vorher und nachher über den öffentlichen Einzelabruf verglichen (Titel, Zusammenfassung,
  Inhalt, Tags, Gleichungen, Status): gleiche Prüfsummen. Mein Fehler: das Verhalten nicht vorher am Code
  nachgesehen. Folge: Die neuen Seiten bekommen beim Anlegen direkt ihren Rang (7, 8, 10); Beschreibung von
  `pi_plaetze.py` berichtigt.
- **Plasmonen angelegt 18:49** (eine Anmeldung, Abmelden 204): `PLASMONEN` „Plasmonen“, Festkörperphysik Platz 7;
  die Seiten dahinter sind wie erwartet nachgerückt (Bändermodell 8 … Übungen 12). 12 Gleichungen, zwei Figuren
  (Reflexionsvermögen eines Drude-Metalls, ħωₚ und ε∞ einstellbar; Absorption einer kleinen Kugel aus Silber oder
  Gold, Umgebung einstellbar), sechs Aufgaben. Verwandt aufgenommen, weil es fehlte: die dielektrische Funktion
  nach Drude mit n = √ε und Reflexion; dazu Oberflächenplasmonen, Polaritonen, Fröhlich-Bedingung mit Herleitung
  des Dipols einer Kugel. Zahlen nachgerechnet (Na 6,0 eV/205 nm, Al 15,8 eV, Ionosphäre 9 MHz, Silber in Wasser
  403 nm, Gold 498 nm). Vor dem Hochladen berichtigt: zwei Seitentitel („Reflexion und Brechung“, „Kondensator“),
  eine zweifelhafte Begründung in Aufgabe a4 (Oxidschicht) gestrichen. Messung: nichts verkleinert, 14 von 14
  Aufklappern; von außen 10 Gleichungen, 2 Figuren gezeichnet.
- **Plasmonenkopplung angelegt 18:55** (eine Anmeldung, Abmelden 204): `PLASMONENKOPPLUNG` „Plasmonenkopplung“,
  Platz 8 (Bändermodell 9 … Übungen 13). 6 Gleichungen, zwei Figuren (Spektrum eines Kugelpaars gegen eine
  einzelne Kugel, Abstand d/a, Richtung des Felds und Metall einstellbar; Skizze der vier Moden mit Ladungen),
  sechs Aufgaben. Inhalt: Dipolmodell mit Herleitung der Resonanz, längs ins Rote und quer ins Blaue, dunkle
  gegenphasige Moden, Grenzen des Modells, Hybridisierung wie bei Molekülorbitalen (verlinkt), Anwendungen,
  starke Kopplung mit Molekülen (dieselbe Formel wie zwei verschiedene Atome, verlinkt). Zahlen nachgerechnet
  (Silberpaar in Wasser bei d = 2,2a: 431/392 nm gegen 403 nm; Berührung 442 nm). Vor dem Hochladen berichtigt:
  „Ring“ statt „hohle Kugel“ bei der Nanoschale; Formel der starken Kopplung bei 760 px 0,91, jetzt zwei Zeilen.
  Von außen: 6 Gleichungen, 2 Figuren gezeichnet, keine Probleme.
- **Bänder aus Atomorbitalen angelegt 19:01** (eine Anmeldung, Abmelden 204): `BAENDER_AUS_ATOMORBITALEN`, Platz 10;
  Festkörperphysik jetzt in der geplanten Reihenfolge 1 … 14 (von außen gelesen). 6 Gleichungen, zwei Figuren (Ring
  aus N Atomen als Punkte auf der Bandkurve, besetzt/halb/leer; s- und p-Band einer Kette, Kopplung einstellbar,
  Lücke grau oder Überlappung), sechs Aufgaben. Valenzband aus bindenden, Leitungsband aus lockernden
  sp³-Kombinationen, schwere und leichte Löcher, direkte und indirekte Lücke (das Warum: Impuls des Photons; die
  Folgen stehen auf „Halbleiter“ und sind verlinkt), d-Bänder. Vor dem Hochladen: halb besetzte Niveaus eigens
  markiert, Figur 2 flacher, Text zum Niveauabstand als Näherung für großes N gekennzeichnet (bei N = 4 war er
  irreführend). Messung: nichts verkleinert, 13 von 13 Aufklappern; von außen 6 Gleichungen, 2 Figuren gezeichnet.
- **Zwei Seiten geändert 19:03 und 19:10** (je eine Anmeldung, Abmelden 204):
  - `BAENDER_AUS_ATOMORBITALEN`: Aufgabe a1 war dieselbe Rechnung wie Aufgabe e2 auf „Übungen: Festkörperphysik“
    (Band mit t = 1 eV, a = 0,3 nm, m* = 0,42 m). Ersetzt durch s-Band gegen d-Band (0,24 m gegen 0,81 m) mit
    Verweis auf die Übungsseite. Neu gemessen, nichts verkleinert.
  - `UEBUNGEN_FESTKOERPERPHYSIK`: neuer „Typ 7: Plasmonen und Bänder aus Atomorbitalen“ mit sieben Aufgaben
    (Lithium 8,05 eV/154 nm; Silber bei 2 eV ε = −15,25, 25 nm; Oberflächenplasmon an Luft/Glas 3,67/3,34 eV;
    Prisma-Winkel 43,5°; Plasmonen-Lineal 431→412 nm; quadratisches Gitter mit Fermi-Fläche als Quadrat; Phonon
    beim Silizium 1700-mal so viel Wellenzahl wie das Photon), Einleitung „dreizehn Seiten“, Zusammenfassung
    „Vierundvierzig Aufgaben …“, zwei Tags. Vorher mit dem alten Stand verglichen: alle übrigen Abschnitte
    unverändert. Vor dem Hochladen berichtigt: Verweis „Aufgabe g2“ (die Seite zeigt fortlaufende Nummern).
    Messung: nichts verkleinert.
- Mein Fehler im Eintrag 19:01: „WEITER“ über zwei Zeilen, dadurch keine offene Zeile; um 19:11 von Hand gesetzt.
- **Link-Durchgang 19:15** (eine Anmeldung, Abmelden 204): achtzehn Links auf elf Seiten, davon sieben Sätze von
  Hand in `BY_HAND` (Phononen → „Rotation und Schwingung von Molekülen“ für die Herleitung des Oszillators; Bindung →
  „Molekülorbitale und chemische Bindung“ und „Hybridisierung und konjugierte Moleküle“; Bändermodell und Halbleiter
  → „Bänder aus Atomorbitalen“; Magnetismus → Austausch beim H₂; Freies Elektronengas → „Plasmonen“). Zurückgelesen:
  11 von 11 gleich; zweiter Probelauf: 0. Dieselben Sätze in die sieben Skripte übernommen; danach 19 Skripte
  (Festkörperphysik 14, Molekülphysik 5) neu erzeugt und mit dem Pi verglichen: 19 von 19 gleich.
- **Doku 19:20:** Konzept Abschnitt 4b (Zeile „Plasmonenkopplung, Valenzbänder“ jetzt vorhanden, Stand Molekülphysik
  und Festkörper), `blockcontent.md` neuer Abschnitt „Was an den Seiten zur Molekülphysik, zu Plasmonen und Bändern
  aufgefallen ist“ (neun Punkte, u. a. Platz als Rang, Übungsseite braucht eine abgesetzte Gleichung, Aufgaben-
  verweise) und dort in Punkt 8 des Fourier-Abschnitts „Kasten“ durch „ContentBox“ ersetzt; `setup.md` privater
  Block mit ids; Gedächtnis `knowledge-base-module` (Stand 19:15).
- **Vorgemerkt 19:19** (`vormerken.sh`): vier Dateien unter `docu/`; Treffer geheimer Werte: 0; HEAD weiter `e131ab4`,
  nichts committet. Kein Code geändert, kein Bau. Punkt 2 des Auftrags ist damit fertig.
- **Punkt 3 des Auftrags, Plan, 19:20.** Geprüft (Seitenliste vom Pi): Zur Thermodynamik gibt es nichts; Wärmeleitung
  kommt nur als Beispiel vor („Fourier-Methoden für Differentialgleichungen“, „Gitterschwingungen und Phononen“),
  Wärmestrahlung, Boltzmann-Verteilung und Entropie fehlen ganz. Neues Kapitel `PHYSIK/THERMODYNAMIK`
  „Thermodynamik“ nach Mechanik, zwölf Seiten (Titel genau so), jede Theorieseite mit Figur und eigenen Aufgaben,
  Schwerpunkt Kreisprozesse wie gewünscht:
  1 „Temperatur, Wärme und ideales Gas“, 2 „Kinetische Gastheorie“ (mit Maxwell-Verteilung, Boltzmann-Faktor,
  Höhenformel, Gleichverteilungssatz; verwandt), 3 „Erster Hauptsatz und Zustandsänderungen“, 4 „Kreisprozesse und
  Carnot-Prozess“ (mit Kältemaschine und Wärmepumpe), 5 „Zweiter Hauptsatz und Entropie“, 6 „Technische
  Kreisprozesse“ (Otto, Diesel, Joule, Stirling, Dampf), 7 „Übungen: Kreisprozesse“, 8 „Reale Gase und
  Phasenübergänge“, 9 „Thermodynamische Potentiale“, 10 „Wärmetransport“, 11 „Wärmestrahlung“ (verwandt),
  12 „Übungen: Thermodynamik“. Verlinkt statt neu: Arbeit und Energie, Rotation und Schwingung von Molekülen
  (Wärmekapazität der Gase), Wärmekapazität fester Körper, Wärmeleitungsgleichung, Zustandsdiagramme.
- **Kapitel angelegt 19:19** (`pi_gliederung.py`, eine Anmeldung, Abmelden 204): `PHYSIK/THERMODYNAMIK`
  „Thermodynamik“ (Zeile 68), von außen gelesen auf Platz 3 nach Mechanik; die Kapitel dahinter rücken nach
  (Elektrizitätslehre 4 … Werkstoffkunde 11).
- **Seite 1 angelegt 19:23** (eine Anmeldung, Abmelden 204): `TEMPERATUR_WAERME_UND_IDEALES_GAS` „Temperatur, Wärme
  und ideales Gas“, Platz 1, 7 Gleichungen, zwei Figuren (Isothermen eines Mols, T und V einstellbar; Erwärmen von
  1 kg Eis zu Dampf, Wärme einstellbar), sechs Aufgaben. Wärmedehnung und Wärmespannung nicht neu, sondern verlinkt
  („Spannung, Dehnung und Hookesches Gesetz“); neu nur die Volumenausdehnung und die Anomalie des Wassers. Vor dem
  Messen: Wörter in einer Formel (`\text{beim Schmelzen}`) in den Satz verlegt; Beschriftungen der Figur in die
  Legende. Messung: nichts verkleinert, 12 von 12 Aufklappern; von außen 7 Gleichungen, 2 Figuren gezeichnet.
- **Seite 2 angelegt** (siehe Zeile darunter, eine Anmeldung, Abmelden 204): `KINETISCHE_GASTHEORIE` „Kinetische
  Gastheorie“, Platz 2, 10 Gleichungen, eine Figur (Maxwell-Verteilung, Gas und Temperatur einstellbar, drei
  Geschwindigkeiten als Linien), sechs Aufgaben. Verwandt aufgenommen: Gleichverteilungssatz, Boltzmann-Faktor,
  Höhenformel, freie Weglänge. Zahlen nachgerechnet (N₂ 422/476/517 m/s, Skalenhöhe 8,4 km, 66 nm). In der Figur
  wurde „v_rms“ als Tiefstellung verstümmelt, jetzt „√⟨v²⟩“; Achse bis 3000 m/s. Messung: nichts verkleinert.
- **Seite 2 war um 19:27 angelegt** (Uhrzeit im Eintrag darüber fehlte).
- **Seite 3 angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204):
  `ERSTER_HAUPTSATZ_UND_ZUSTANDSAENDERUNGEN` „Erster Hauptsatz und Zustandsänderungen“, Platz 3, 7 Gleichungen, eine
  Figur (ein Mol Luft im p-V-Diagramm, Art der Änderung und Faktor einstellbar, Fläche der Arbeit gefüllt, W, Q, ΔU
  und Endzustand angezeigt), sechs Aufgaben (Diesel 994 K/66 bar, Isotherme 1729 J, Isobare, Luftpumpe 150 °C,
  Schall 343/1007 m/s, trockenadiabatischer Gradient 9,8 K/km). Wörter in Formeln („konst.“) durch den
  Anfangszustand ersetzt. Messung: nichts verkleinert.
- **Seite 4 angelegt** (Uhrzeit in der Zeile von `anlegen.sh` unten; eine Anmeldung, Abmelden 204):
  `KREISPROZESSE_UND_CARNOT_PROZESS` „Kreisprozesse und Carnot-Prozess“, Platz 4, 5 Gleichungen, zwei Figuren
  (Energieflüsse von Wärmekraft- und Kältemaschine als Skizze; Carnot-Prozess eines Mols einatomigen Gases im
  p-V-Diagramm, beide Temperaturen und Ausdehnung einstellbar, Wärmen, Arbeit und η angezeigt), sechs
  Rechenaufgaben (Carnot ganz durchgerechnet, Kraftwerk, Kühlschrank, Wärmepumpe, Rechteckprozess gegen Carnot).
  Vor dem Messen: in der Skizze hatte ich Unicode-Hochzeichen als Tiefstellung benutzt (darunter ein Beta), jetzt
  Klartext; Regler auseinandergerückt. Messung: nichts verkleinert.
- **Seite 5 angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204):
  `ZWEITER_HAUPTSATZ_UND_ENTROPIE` „Zweiter Hauptsatz und Entropie“, Platz 5, 5 Gleichungen, zwei Figuren
  (Entropiezunahme beim Temperaturausgleich zweier Körper, Temperatur einstellbar; Carnot-Prozess im T-S-Diagramm
  als Rechteck, Temperaturen und ΔS einstellbar), sechs Aufgaben (Eis schmilzt 1223 J/K, Wärmeleitung 0,83 J/K,
  Mischen +36 J/K, Erfinder-Maschine −0,17 J/K, freie gegen umkehrbare Ausdehnung, 2⁻¹⁰⁰). Vor dem Messen:
  Seitentitel „Binomial- und Poisson-Verteilung“ berichtigt, Achse der T-S-Figur ohne falsche Skala, Bereich der
  zweiten Figur so, dass die Kurve im Bild bleibt. Messung: nichts verkleinert.
- **Seite 6 angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204): `TECHNISCHE_KREISPROZESSE`
  „Technische Kreisprozesse“, Platz 6, 4 Gleichungen, zwei Figuren (Otto, Diesel oder Joule im p-V-Diagramm mit
  Verdichtung und Einspritzverhältnis, η und Carnot zum Vergleich; Wirkungsgrade über ε bzw. π), sechs
  Rechenaufgaben (Otto ganz durchgerechnet 0,60; Diesel 0,65; Vergleich; Gasturbine 0,54 mit 46 % Verdichterarbeit;
  Stirling mit/ohne Regenerator 0,67/0,27; Gas und Dampf 0,58). Dampfkraftwerk qualitativ (Dampftafeln nötig).
  Messung: nichts verkleinert.
- **Seite 7 angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204): `UEBUNGEN_KREISPROZESSE`
  „Übungen: Kreisprozesse“, Platz 7, Art `EXERCISE`, zwanzig Rechenaufgaben in fünf Typen (Zustandsänderungen;
  Carnot; Kreisprozesse aus einfachen Schritten mit dem Dreieck, auf dessen Gerade die Wärme das Vorzeichen
  wechselt; Motoren und Turbinen; Kältemaschinen und Wärmepumpen), alle Zahlen vorher nachgerechnet. Zusammen
  mit den „Aufgaben zu dieser Seite“ der Seiten 3, 4 und 6 sind es jetzt 38 Aufgaben zu Kreisprozessen und
  Zustandsänderungen. Messung: nichts verkleinert.
- **Seite 8 angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204):
  `REALE_GASE_UND_PHASENUEBERGAENGE` „Reale Gase und Phasenübergänge“, Platz 8, 5 Gleichungen, eine Figur
  (Van-der-Waals-Isothermen in reduzierten Größen, T/Tc einstellbar; die Maxwell-Konstruktion habe ich vorab
  genau gerechnet und als Tabelle 0,80 … 1,00 in die Figur gelegt, geprüft am bekannten Wert 0,647 bei 0,9),
  sechs Aufgaben (CO₂ kritisch 304 K/74 bar, Druck ideal 24,9 gegen 22,4 bar, Siedepunkt Zugspitze 90 °C und
  Topf 120 °C, Dampfdruck bei 20 °C, Druckschmelzen −0,0074 K/bar mit Schlittschuh, kritische Temperatur und
  Gasflasche). Messung: nichts verkleinert.
- **Seite 9 angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204):
  `THERMODYNAMISCHE_POTENTIALE` „Thermodynamische Potentiale“, Platz 9, 7 Gleichungen, eine Figur (freie Enthalpie
  von Eis, Wasser und Dampf, Temperatur einstellbar, stabile Phase angezeigt), sechs Aufgaben (Eis bei ±10 °C,
  größte Arbeit 1729 J, Maxwell-Relation, Abkühlung von CO₂ bei freier Ausdehnung 6,3 K, Kalkbrennen 1110 K,
  Phasenregel). Satz von Schwarz, totales Differential und Integrabilitätsbedingung verlinkt statt erklärt.
  Messung: nichts verkleinert.
- **Seite 10 angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204): `WAERMETRANSPORT`
  „Wärmetransport“, Platz 10, 5 Gleichungen, eine Figur (Temperaturverlauf durch Ziegel und Dämmung, Dicke der
  Dämmung und Außentemperatur einstellbar, U-Wert, Wärmestrom und Grenztemperatur angezeigt), sechs Aufgaben
  (Fenster 214/41 W, Wand 0,22 gegen 2,1 W/(m² K), Grenztemperatur 17,6 °C, Kaffee τ = 14 min, Garzeit 25 min,
  Eis auf dem See 11/22 cm). Wärmeleitungsgleichung, Wiedemann-Franz und Phononen verlinkt. Vor dem Messen:
  Seitentitel „Kirchhoffsche Regeln und Netzwerke“ berichtigt, Beschriftungen entzerrt. Messung: nichts verkleinert.
- **Seite 11 angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204): `WAERMESTRAHLUNG`
  „Wärmestrahlung“, Platz 11, 5 Gleichungen, eine Figur (Planck-Kurve, Temperatur einstellbar, Rayleigh-Jeans zum
  Vergleich, λmax, σT⁴ und Anteil im Sichtbaren durch Integration in der Figur; geprüft bei 2700 K: 7 %), sechs
  Aufgaben (Wien, Sonnentemperatur aus der Solarkonstante 5770 K, Abstrahlung eines Menschen 140 W, Erde 255 K,
  Herleitung von Wien, Thermoskanne 6,3 W/m²). Messung: nichts verkleinert.
- **Seite 12 angelegt 20:09** (eine Anmeldung, Abmelden 204): `UEBUNGEN_THERMODYNAMIK` „Übungen: Thermodynamik“,
  Platz 12, Art `EXERCISE`, zwanzig Aufgaben in fünf Typen (Wärme und Gas; kinetische Gastheorie; Entropie; reale
  Gase, Phasen, Potentiale; Wärmetransport und Strahlung), alle Zahlen vorher nachgerechnet. Kapitel Thermodynamik
  damit vollständig: 12 Seiten, 188 Seiten im Kern, 32 Übungsseiten.
- **Kapitelabschluss Thermodynamik 20:13 bis 20:17:** Link-Durchgang (eine Anmeldung, Abmelden 204): vierzehn Links
  auf elf Seiten, davon vier Sätze von Hand (Rotation und Schwingung → Gleichverteilungssatz; Wärmekapazität fester
  Körper → Gleichverteilungssatz; Fourier-Methoden → Wärmetransport; Schrödinger → Planck-Konstante auf
  „Wärmestrahlung“); zurückgelesen 11 von 11 gleich, zweiter Probelauf 0. Dieselben Sätze in die vier Skripte
  übernommen; Vergleich mit dem Pi: 16 von 16 gleich (Thermodynamik 12, dazu die vier geänderten Seiten). Doku:
  Konzept 4b (Zeile Thermodynamik vorhanden, Stand), `blockcontent.md` neuer Abschnitt „Was an den Seiten zur
  Thermodynamik aufgefallen ist“ (sechs Punkte), `setup.md` privater Block mit ids, Gedächtnis
  `knowledge-base-module` (Stand 20:13).
- **Vorgemerkt 20:16** (`vormerken.sh`): vier Dateien unter `docu/`; Treffer geheimer Werte: 0; HEAD weiter `e131ab4`,
  nichts committet. Kein Code geändert, kein Bau. Punkt 3 des Auftrags ist damit fertig.
- **Punkt 4 des Auftrags, Plan, 20:22.** Geprüft: „Eisen und Stahl“ hat die Stahlecke (bis 1,6 % C, 600 bis
  1000 °C) mit Figur, Härten, Anlassen, Einsatzhärten, Glühen, Stahlsorten und ein paar Sätze Gusseisen; es fehlen
  das ganze Diagramm (δ-Gebiet, Peritektikum bei 1493 °C, Eutektikum und Ledeburit bei 1147 °C, Primärzementit),
  die Gefüge der Gusseisen, das stabile System, ZTU-Schaubilder, Bainit, Härtbarkeit und Stirnabschreckversuch,
  Anlassstufen und weitere Randschichtverfahren. Damit jedes Thema einmal steht:
  - neu „Das Eisen-Kohlenstoff-Diagramm“ (Platz 10): ganzes Diagramm als Figur mit Gebiet, Phasen und
    Hebelgesetz für jeden Punkt; Gefügeschaubild bei Raumtemperatur (zweite Figur); Abkühlen von Stählen und
    Gusseisen; stabiles und metastabiles System; Gusseisensorten (aus „Eisen und Stahl“ hierher).
  - neu „Wärmebehandlung des Stahls“ (Platz 11): ZTU-Schaubild mit Abkühlkurven, Martensit und Bainit,
    Härtbarkeit und Stirnabschreckversuch, Anlassen mit Stufen, Vergüten, alle Glühverfahren, Randschichthärten
    (Härten, Anlassen, Glühen, Einsatzhärten aus „Eisen und Stahl“ hierher).
  - „Eisen und Stahl“ wird zur Übersicht: reines Eisen und Kohlenstoff, neu (verwandt) Herstellung vom Erz zum
    Stahl und Wirkung der Legierungselemente, Stahlsorten und Namen; Links auf die beiden neuen Seiten. Die
    Gleichung `x1` (Hebelgesetz) zieht um; „Übungen: Werkstoffkunde“ Aufgabe f6 bekommt den neuen Verweis und einen
    neuen Typ mit Aufgaben zu Diagramm und Wärmebehandlung. Die Verweise auf „Eisen und Stahl“ in
    „Legierungen und Zustandsdiagramme“ (eutektoid) und „Werkstoffprüfung …“ (Einsatzhärten) zeigen danach auf die
    neuen Seiten.
- **„Das Eisen-Kohlenstoff-Diagramm“ angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204):
  `EISEN_KOHLENSTOFF_DIAGRAMM`, Werkstoffkunde Platz 10, 4 Gleichungen (drei Umwandlungen, Hebelgesetz `h1`), zwei
  Figuren (ganzes Diagramm mit Gebiet, Phasen, Zusammensetzungen und Hebelgesetz für jeden Punkt, geprüft bei
  0,4 %/800 °C und 3 %/1100 °C; Gefügeschaubild bei Raumtemperatur, geprüft bei 3 %), sechs Aufgaben. Messung:
  nichts verkleinert.
- **„Wärmebehandlung des Stahls“ angelegt** (Uhrzeit in der Zeile von `anlegen.sh`; eine Anmeldung, Abmelden 204):
  `WAERMEBEHANDLUNG_DES_STAHLS`, Platz 11, 3 Gleichungen, drei Figuren (ZTU-Schaubild schematisch für 0,45 % C mit
  vier Abkühlkurven, die ich vorher gegen die Umwandlungslinien gerechnet habe: Wasser Martensit, Öl Bainit und
  Martensit, Luft und Ofen Ferrit und Perlit; Stirnabschreckversuch C45 gegen 42CrMo4 als schematische Richtwerte;
  Temperaturbereiche der Glühverfahren in der Stahlecke), sechs Aufgaben (Härtetemperaturen, Ms nach Andrews,
  Stahlwahl nach Jominy, Aufkohlungstiefe 0,35 mm, Abkühlzeit des Kerns 51 s, Festigkeit aus Härte). Vor dem
  Messen: Wörter aus einer Formel genommen (zwei Gleichungen t1, t2), Elementsymbole aufrecht, eine mehrdeutige
  Verweisformulierung berichtigt. Messung: nichts verkleinert.
- **Umbau 20:37 bis 20:41** (je eine Anmeldung, Abmelden 204, je vorher gemessen, nichts verkleinert):
  - `UEBUNGEN_WERKSTOFFKUNDE` (20:37) zuerst, damit kein Verweis ins Leere zeigt: Aufgabe f6 verweist jetzt auf das
    Hebelgesetz `h1` der Seite „Das Eisen-Kohlenstoff-Diagramm“; Einleitung „vierzehn Seiten“; neuer Typ 8 mit fünf
    Aufgaben (unterkritisch gehärtet 91 % Austenit, Gusseisen 3,5 %, Stahl 1,0 %, Aufkohlen 21/11 h, Ms von
    42CrMo4 326 °C); Zusammenfassung „Einundfünfzig Aufgaben …“. Mit dem alten Stand verglichen: nur Einleitung,
    Typ 6 und der neue Typ 8 unterscheiden sich.
  - `EISEN_UND_STAHL` (20:38) als Übersicht: Stahlecke mit Figur, Härten, Anlassen, Glühen und Gusseisen stehen jetzt
    auf den beiden neuen Seiten und werden verlinkt; neu (verwandt) „Vom Erz zum Stahl“ mit den beiden
    Reduktionsgleichungen und „Was die Legierungselemente bewirken“; Stahlsorten wörtlich wie vorher; drei Aufgaben
    (CO₂ 1,18 t je t Eisen, Wasserstoff 54 kg je t, Stahlwahl).
  - `LEGIERUNGEN_UND_ZUSTANDSDIAGRAMME` (20:40): eutektoid → Verweis auf „Das Eisen-Kohlenstoff-Diagramm“.
  - `WERKSTOFFPRUEFUNG_HAERTE_ZAEHIGKEIT_ERMUEDUNG` (20:41): Einsatzhärten → Verweis auf „Wärmebehandlung des Stahls“.
- **Abschluss Eisen-Kohlenstoff 20:43 bis 20:46:** Link-Durchgang (eine Anmeldung, Abmelden 204): drei Links auf der
  Diagramm-Seite, zurückgelesen 1 von 1 gleich, zweiter Probelauf 0. Alle 15 Werkstoffkunde-Skripte neu erzeugt
  und mit dem Pi verglichen: 15 von 15 gleich. Doku: Konzept 4b (Zeile Eisen-Kohlenstoff vorhanden, Stand),
  `blockcontent.md` neuer Abschnitt „Was beim Umbau von „Eisen und Stahl“ aufgefallen ist“ (fünf Punkte),
  `setup.md` privater Block mit ids, Gedächtnis (Stand 20:43).
- **Vorgemerkt 20:45** (`vormerken.sh`): Dateien unter `docu/`; Treffer geheimer Werte: 0; HEAD weiter `e131ab4`,
  nichts committet. Kein Code geändert, kein Bau. Punkt 4 des Auftrags ist damit fertig.
- **Punkt 5 des Auftrags, Plan, 20:48.** Geprüft: Zur ART gibt es nichts; vorhanden und nur verlinkt: SRT (Postulate,
  Zeitdilatation, Lorentz-Transformation, Doppler, Energie), „Vierervektoren: Index oben, Index unten und die Metrik“
  (g_μν aus Basisvektoren, η_μν; ohne mein Skript, Gleichungen deshalb über ihre GUIDs), „Gravitation und
  Kepler-Gesetze“, Feldstärketensor, Satz von Schwarz, Kurvenintegrale. Neues Kapitel
  `PHYSIK/ALLGEMEINE_RELATIVITAETSTHEORIE` nach der SRT, zehn Seiten (Titel genau so), je mit Figur und Aufgaben:
  1 „Äquivalenzprinzip und gekrümmte Raumzeit“ (mit Uhren im Schwerefeld und GPS), 2 „Metrik und Abstand in der
  Raumzeit“, 3 „Geodäten und Christoffel-Symbole“, 4 „Krümmung: Riemann- und Ricci-Tensor“ (mit Gezeitenkräften),
  5 „Die Einstein-Gleichungen“, 6 „Die Schwarzschild-Lösung und Schwarze Löcher“, 7 „Tests der Allgemeinen
  Relativitätstheorie“, 8 „Gravitationswellen“, 9 „Kosmologie: die Friedmann-Gleichungen“ (verwandt), 10 „Übungen:
  Allgemeine Relativitätstheorie“.
- Berichtigung: Der Eintrag „Plan, 20:48“ entstand um 20:45 (Uhr des Werkzeugs).
- **Kapitel angelegt 20:46**: `PHYSIK/ALLGEMEINE_RELATIVITAETSTHEORIE` (id 69), Platz 8 in Physik, direkt nach der SRT
  (Reihenfolge der ids: 27, 60, 68, 61, 62, 63, 24, 69, 51, 67, 64, 65).
- **Seite 1 fertig 20:52**: „Äquivalenzprinzip und gekrümmte Raumzeit“ (`seite_art_aequivalenz.py`, Gleichungen q1–q4):
  schwere = träge Masse, Fahrstuhl mit Skizze, Gezeitenkräfte, Lichtablenkung, Rotverschiebung aus dem Doppler-Effekt,
  dτ/dt ≈ 1 + Φ/c², GPS mit Figur (Gang über der Höhe, Regler; GPS +45,7 / −7,2 / +38,5 µs je Tag, ISS −24,7,
  Ausgleich bei 3186 km Höhe), sechs Aufgaben. Gemessen in 1300/1000/760: nichts verkleinert, Regler an beiden
  Enden im Bild. Verweise auf die noch fehlenden ART-Seiten verlinkt der Durchlauf am Kapitelende.
- Seite auf dem Pi angelegt 20:52 (eine Anmeldung, abgemeldet 204): `AEQUIVALENZPRINZIP_UND_GEKRUEMMTE_RAUMZEIT`,
  veröffentlicht, 4 `equationGuids` (`01a22e04-38d9-7d64-912d-415397f0dce5_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 4 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 191 Seiten im Kern.
- **Seite 2 fertig 20:58**: „Metrik und Abstand in der Raumzeit“ (`seite_art_metrik.py`; m1, m2, t1, t2, k1, k2, u1,
  w1–w3, c1): Linienelement, Eigenzeit, Polarkoordinaten gegen Kugel mit Figur (Umfang eines Breitenkreises, Regler
  5°–175°), Metrik des schwachen Feldes mit Uhren und Licht, sechs Aufgaben. Signatur (+,−,−,−) wie auf
  „Vierervektoren“. Außen 11 von 12 Gleichungen sichtbar: die zwölfte steht im zugeklappten Rechenweg.
- Seite auf dem Pi angelegt 20:58 (eine Anmeldung, abgemeldet 204): `METRIK_UND_ABSTAND_IN_DER_RAUMZEIT`,
  veröffentlicht, 12 `equationGuids` (`01a22e09-d41c-77fb-906a-6c1a40ea768c_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 11 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 192 Seiten im Kern.
- **Seite 3 fertig 21:03**: „Geodäten und Christoffel-Symbole“ (`seite_art_geodaeten.py`; e1, e2, g1, g2, v1–v3,
  p1, p2, s1, n1, n2): größte Eigenzeit am Hochwurf mit Figur (Gipfelhöhe per Regler, Maximum bei gT²/8 = 4,9 m,
  3,57·10⁻¹⁶ s), Herleitung über Euler-Lagrange im Rechenweg, Polarkoordinaten, Großkreise, Newton als Grenzfall,
  sechs Aufgaben. Außen 9 von 13 Gleichungen: vier stehen in zugeklappten Rechenwegen. Eine eigene Seite zur
  Lagrange-Mechanik gibt es nicht; die Euler-Lagrange-Gleichung steht nur im Rechenweg (Kandidat für später).
- Seite auf dem Pi angelegt 21:03 (eine Anmeldung, abgemeldet 204): `GEODAETEN_UND_CHRISTOFFEL_SYMBOLE`,
  veröffentlicht, 13 `equationGuids` (`01a22e0e-92ac-7499-b72f-c2d90107e332_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 9 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 193 Seiten im Kern.
- **Seite 4 fertig 21:09**: „Krümmung: Riemann- und Ricci-Tensor“ (`seite_art_kruemmung.py`; w1, d1, r1, r2, z1, j1,
  x1–x3, c1, c2): Parallelverschiebung auf der Kugel (Skizze, Achtel der Kugel, 90°), Winkelsumme, kovariante
  Ableitung, Riemann-Tensor (Indexfolge wie Carroll), Gezeiten als geodätische Abweichung mit Figur (Teilchenwolke,
  Volumen bleibt zuerst gleich), Ricci-Tensor und Poisson-Gleichung, sechs Aufgaben (u. a. Gauß’ Dreieck 15″,
  Foucault-Pendel, Gezeiten an Schwarzen Löchern).
- Seite auf dem Pi angelegt 21:09 (eine Anmeldung, abgemeldet 204): `KRUEMMUNG_RIEMANN_UND_RICCI_TENSOR`,
  veröffentlicht, 11 `equationGuids` (`01a22e13-cb98-742e-9ff7-08f3e2cce21f_de`), Platz 4. Von außen ohne Anmeldung
  angesehen: 11 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 194 Seiten im Kern.
- **Seite 5 fertig 21:14**: „Die Einstein-Gleichungen“ (`seite_art_einstein.py`; t1–t4, e1–e5, k1, l1):
  Energie-Impuls-Tensor (gab es noch nirgends), Einstein-Tensor und Bianchi-Identität, Feldgleichungen mit κ aus
  Newtons Grenzfall (Rechenweg), Bedeutung, Krümmungsradius über der Dichte mit Figur (Erde, Sonne, Weißer Zwerg,
  Neutronenstern), kosmologische Konstante, sechs Aufgaben. Verabredungen wie Landau-Lifschitz: (+,−,−,−),
  G = +κT. In Figuren zeigt JSXGraph `<sup>` nicht an; Hochzahlen dort als Zeichen ⁰–⁹.
- Seite auf dem Pi angelegt 21:14 (eine Anmeldung, abgemeldet 204): `DIE_EINSTEIN_GLEICHUNGEN`, veröffentlicht, 11
  `equationGuids` (`01a22e18-9bd1-7f31-a4ce-f69b955de513_de`), Platz 5. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 195 Seiten im Kern.
- **Seite 6 fertig 21:20**: „Die Schwarzschild-Lösung und Schwarze Löcher“ (`seite_art_schwarzschild.py`; s1, s2,
  u1, u2, b1–b4, c1, h1): Metrik, rₛ, Birkhoff, Uhren und Rotverschiebung, effektives Potential mit Figur
  (Drehimpuls 1,5–2,6 per Regler, Newton gestrichelt, Kreisbahnen markiert), innerste stabile Bahn 3 rₛ,
  Photonensphäre, Horizont und Singularität, Beobachtungen, sechs Aufgaben.
- Seite auf dem Pi angelegt 21:20 (eine Anmeldung, abgemeldet 204):
  `DIE_SCHWARZSCHILD_LOESUNG_UND_SCHWARZE_LOECHER`, veröffentlicht, 10 `equationGuids`
  (`01a22e1d-9182-7ace-83cb-fc0ecad6cdc4_de`), Platz 6. Von außen ohne Anmeldung angesehen: 8 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 196 Seiten im Kern.
- **Seite 7 fertig 21:24**: „Tests der Allgemeinen Relativitätstheorie“ (`seite_art_tests.py`; p1, p2, l1, l2, d1):
  Periheldrehung mit Herleitung und Rosetten-Figur (Regler), S2, Lichtablenkung mit Skizze und γ, Shapiro, Uhren,
  Gravity Probe B, Doppelpulsare, sechs Aufgaben. Gelernt: `''` für Bogensekunden beendet den Python-String,
  deshalb `^{\prime\prime}`.
- Seite auf dem Pi angelegt 21:24 (eine Anmeldung, abgemeldet 204): `TESTS_DER_ALLGEMEINEN_RELATIVITAETSTHEORIE`,
  veröffentlicht, 5 `equationGuids` (`01a22e21-b81c-7f59-ac23-f236a223d5e0_de`), Platz 7. Von außen ohne Anmeldung
  angesehen: 4 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 197 Seiten im Kern.
- **Seite 8 fertig 21:29**: „Gravitationswellen“ (`seite_art_wellen.py`; h1–h4, q1–q3, c1, c2): Störung der Metrik und
  Wellengleichung (verlinkt „Wellen: Grundbegriffe“), Polarisationen mit Figur (Ring, Phase und +/× per Regler),
  Quadrupolformel, Doppelsterne, Hulse-Taylor, Chirp mit Figur (Chirp-Masse 15–60), Nachweis (Michelson aus
  „Interferenz“), GW150914, GW170817, sechs Aufgaben.
- Seite auf dem Pi angelegt 21:29 (eine Anmeldung, abgemeldet 204): `GRAVITATIONSWELLEN`, veröffentlicht, 9
  `equationGuids` (`01a22e26-4c86-7a0e-bf11-82c20025df68_de`), Platz 8. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 198 Seiten im Kern.
- **Seite 9 fertig 21:36**: „Kosmologie: die Friedmann-Gleichungen“ (`seite_art_kosmologie.py`; f0, f0b, hb, z1, f1–f3,
  n1, r1, r1b, r2, r3, l2): FLRW-Metrik, Hubble, Rotverschiebung, Friedmann mit Herleitung nach Newton, Verdünnung,
  kritische Dichte und Anteile, a(t) mit Figur (Anteil Λ 0–0,9; Alter 13,8 Mrd. Jahre, Beschleunigung seit 6,1),
  heißer Anfang, sechs Aufgaben. Bei 760 waren drei Gleichungen verkleinert; geteilt, danach keine.
- Seite auf dem Pi angelegt 21:36 (eine Anmeldung, abgemeldet 204): `KOSMOLOGIE_DIE_FRIEDMANN_GLEICHUNGEN`,
  veröffentlicht, 13 `equationGuids` (`01a22e2c-1b16-7d5a-a783-ea8923bea21e_de`), Platz 9. Von außen ohne Anmeldung
  angesehen: 12 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 199 Seiten im Kern.
- **Seite 10 fertig 21:40**: „Übungen: Allgemeine Relativitätstheorie“ (`seite_ueb_art.py`, Art `EXERCISE`):
  21 neue Aufgaben in fünf Typen (Uhren, Metrik und Geodäten, Krümmung und Einstein-Gleichungen, Schwarze Löcher,
  Gravitationswellen und Kosmologie); die Gezeiten Sonne/Mond stehen schon auf „Gravitation und Kepler-Gesetze“ und
  kommen nicht doppelt. Alle zehn Seiten des Kapitels stehen; 200 Seiten im Kern.
- Seite auf dem Pi angelegt 21:40 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_ALLGEMEINE_RELATIVITAETSTHEORIE`,
  veröffentlicht, 4 `equationGuids` (`01a22e30-3773-7403-8698-adcc5f75032c_de`), Platz 10, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 4 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 200 Seiten im Kern.
- **Link-Durchlauf ART fertig 21:45**: Probelauf 27 neue Links auf 12 Seiten (21 Vorwärtsverweise innerhalb der ART,
  6 von Hand: „Zeitdilatation …“ → Äquivalenzprinzip, „Relativistischer Doppler-Effekt“ → Kosmologie, „Gravitation
  und Kepler-Gesetze“ → Schwarzschild und Krümmung, „Vierervektoren …“ → Metrik, „Interferenz“ → Gravitationswellen);
  angewendet (eine Anmeldung, abgemeldet 204), 12 von 12 zurückgelesen und gleich; zweiter Probelauf 0. Dieselben
  Änderungen in `seite_srt_dilatation.py`, `seite_srt_doppler.py`, `seite_mech_gravitation.py`,
  `seite_wo_interferenz.py`; `pi_vergleich.py`: 14 von 14 gleich, 91 Links. 200 Seiten, 33 Übungsseiten.
- **Doku fertig**: Konzept 4b (Zeile ART „vorhanden“, Absatz zum Kapitel, „jedes Thema der Liste vom 16:35 hat
  Seiten“), `blockcontent.md` neuer Abschnitt „Allgemeine Relativitätstheorie“ (sechs Punkte), `setup.md` privater
  Block mit allen ids, Regel `knowledge-base-module` (Stand 21:45). Berichtigung: Der Eintrag zum Link-Durchlauf
  hieß zuerst „21:50“, echte Zeit 21:45.
- **Vorgemerkt 21:46** (`vormerken.sh`): Dateien unter `docu/`; Treffer geheimer Werte: 0; HEAD weiter `e131ab4`,
  nichts committet. Kein Code geändert, kein Bau. **Auftrag vom 16:35 damit ganz erledigt** (Fourier, Plasmonen und
  Bänder, Thermodynamik, Eisen-Kohlenstoff, ART). Nicht selbst gesehen: Regler auf dem Pi bedient, Links dort
  angeklickt, Telefon, Chrome.
- **21:47 Bericht gegeben.** Nächster Auftrag: Abschnitt „2026-11-30 21:53“ darüber.

## 2026-11-30 09:13 – Ansage: aufräumen, jedes Kapitel nur einmal, Verweise als klickbarer Link auf die Seite

- Ansage (auf meine Frage, ob ich das überzählige leere Unterkapitel „Komplexe Zahlen“ in der Datenbank löschen
  soll): „ja räume auf ein kapitel bitte nur einmal, wir referenzieren uns sonst auf die seite wenn wir das
  benötigen. also immer al klickbarer link auf die jeweilige seite“
- Verstanden als: (1) die leere Zeile löschen; (2) Regel für immer: Jedes Kapitel oder Thema gibt es nur einmal;
  wird es an anderer Stelle gebraucht, wird auf die Seite verwiesen, und zwar immer als klickbarer Link auf diese
  Seite. Deutung von mir: Das gilt für jede Nennung einer anderen Seite im Text, also auch für die vorhandenen
  Seiten (dort steht der Titel bisher als Text, klickbar ist nur das Zeichen „(↗)“ an einer Gleichung, und manche
  Nennungen haben gar keinen Link).
- Plan:
  1. Zeile `knowledge_section` id 57 auf dem Pi löschen, von außen prüfen.
  2. Regel in `Vollidiot` festhalten.
  3. Seiten-Helfer: Baustein für den Link auf eine Seite (die Schreibweise `[Text](/wissen/…)` gibt es im Format
     schon, kein Code nötig); ab jetzt in jeder neuen Seite verwenden.
  4. Vorhandene Seiten: jede Nennung „Seite „Titel““ in einen Link verwandeln. Erst trocken zählen und ansehen,
     dann in einer Anmeldung ändern, von außen prüfen.
- (1) Erledigt 09:12: per SSH auf dem Pi, erst nur gelesen (Zeilen 31 und 57 angesehen, 38 Zeilen), dann in einer
  Transaktion gelöscht (`delete … where id = 57 and … GRUNDLAGEN … KOMPLEXE_ZAHLEN`, Gegenprüfung auf 37 Zeilen
  und auf Zeile 31, sonst Abbruch ohne Änderung). Von außen: 37 Punkte, „Komplexe Zahlen“ nur noch in Analysis 1,
  Grundlagen hat „Vektoren“ und „Koordinaten“. Kein Neustart nötig, die Gliederung wird frisch gelesen. Die beiden
  Hilfsskripte auf dem Pi unter `/tmp` sind wieder gelöscht.
- (2) Regel festgehalten: `Vollidiot/one-topic-once-link-pages.md` mit Zeile im Index.
- (3) Seiten-Helfer: Die Schreibweise für Links gibt es im Format schon (`[Text](Adresse)`, eine Adresse, die mit
  `/` beginnt, bleibt in der App; `InlineMarkupParser`, `InlineTextView`), kein Code geändert. Neu im Helfer:
  `page_address`, `page_link`, `register_page`, `addresses_by_title` (mit Kurztiteln wie „Vierervektoren“) und
  `link_pages_in_text`; `write_page` verwandelt ab jetzt jede Nennung „Seite „Titel““ von selbst in einen Link.
- (4) Vorhandene Seiten nachgezogen mit dem neuen Werkzeug `pi_seitenlinks.py`: erst trocken (88 Seiten gelesen,
  78 mit zusammen 276 Nennungen; 12 Stellen ohne Titel wie „auf der nächsten Seite“ von Hand benannt; kein Titel
  ohne Seite), die Darstellung an „Satz von Stokes“ in der Vorschau angesehen (Titel unterstrichen als Link, das
  Zeichen „(↗)“ bleibt daneben), dann 09:28 in EINER Anmeldung 78 Seiten geändert (je ein PUT nur mit dem Feld
  `content`), abgemeldet 204. Zurückgelesen: 78 von 78 gleich. Gegenprüfung: zweiter Lauf findet 0; alle 276
  Adressen gehören zu vorhandenen Seiten; drei Seiten von außen angesehen (Stokes, Jordan-Normalform,
  Wasserstoffatom): Gleichungen und Figuren wie vorher, keine Fehler. Die 12 Stellen auch in den lokalen Skripten
  nachgezogen; alle 56 Skripte erzeugen genau den Inhalt, der auf dem Pi steht.
- NICHT gesehen: einen Klick auf einen Link auf dem Pi (in der Vorschau nur die Darstellung). Nicht verlinkt sind
  Nennungen ohne das Wort „Seite“ (z. B. „wie beim Satz von Gauß“ als Name des Satzes).
- Offen als Hinweis an den Nutzer: Die Adresse enthält die Keys; ändert er einen Key, müssen die Links auf diese
  Seite nachgezogen werden (das Werkzeug findet sie nicht von selbst wieder, weil der Titel dann schon ein Link
  ist).
- **Fertig 09:31** (alle vier Punkte). Weiter im Eintrag darunter: Funktionentheorie, Seite 6.

## 2026-11-29 22:50 – Auftrag: alle Themen der Liste schreiben, um verwandte Themen ergänzt

- Ansage (auf meine Frage „Womit soll ich anfangen?“): „mach direkt alle und ergänze die themen noch mit related
  themen wenn es welche gibt“
- Verstanden als: jedes fehlende oder nur angefangene Thema der Liste bekommt Seiten (Theorie und Übungen wie
  bisher), dazu die Themen, die fachlich dazugehören. Reihenfolge von mir gewählt (der Nutzer hat keine genannt;
  mein Vorschlag „zuerst Relativitätstheorie“ stand in der Frage), Voraussetzungen zuerst:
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
- Arbeitsweise wie bisher: je Seite schreiben, nachrechnen, Figuren ansehen, bei drei Breiten messen, Ergebnis
  ansehen, dann anlegen, von außen prüfen, hier eintragen. Nur das nächste Kapitel wird genau geplant; die
  Seitenlisten der späteren Kapitel sind Richtung. Stand je Kapitel: `docu/konzept-wissensdatenbank.md`,
  Abschnitt 4a.
- Vorhandene Seite `VIERERVEKTOREN` gelesen: Metrik mit den Vorzeichen (+, −, −, −), x^μ = (ct, x, y, z); sie
  enthält schon Viererimpuls, E² = (pc)² + (mc²)² und die kinetische Energie. Plan für das Kapitel (ohne
  Unterkapitel, Plätze): 1 Postulate und Gleichzeitigkeit, 2 Zeitdilatation und Längenkontraktion, 3 Übungen dazu,
  4 Lorentz-Transformation (mit Minkowski-Diagramm), 5 Addition von Geschwindigkeiten, 6 Übungen dazu,
  7 Doppler-Effekt, 8 Vierervektoren (vorhanden), 9 Energie und Masse (Anwendungen), 10 Übungen dazu.
- Seite 1 „Die Postulate und die Gleichzeitigkeit“ geschrieben und ohne Pi geprüft: 5 Gleichungen, 1 Figur (Wagen
  mit Blitz in der Mitte, vom Bahnsteig aus, Regler für die Zeit). Nachgerechnet: beide Treffzeiten, ihr
  Unterschied, das Beispiel mit dem wirklichen Zug (6,7 · 10⁻¹⁴ s). Figur gesehen (Beschriftung gekürzt). Gemessen
  bei 1300, 1000 und 760 Pixeln: 5 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite 1 auf dem Pi angelegt 22:53 (eine Anmeldung, abgemeldet 204): `POSTULATE_UND_GLEICHZEITIGKEIT`,
  veröffentlicht, 5 `equationGuids` (`01a2294c-9c22-7622-ac25-07aca3f561d4_de`), Platz 1; `VIERERVEKTOREN` ist von
  selbst auf Platz 2 gerückt. Von außen ohne Anmeldung angesehen: 5 Gleichungen, Figur gezeichnet, keine Fehler.
  Neues Werkzeug `anlegen.sh` (anlegen, ansehen, spiegeln, Plätze zeigen) und `protokoll.py`.
- Seite 2 „Zeitdilatation und Längenkontraktion“ geschrieben und ohne Pi geprüft: 8 Gleichungen, 2 Figuren (bewegte
  Lichtuhr mit Regler für die Geschwindigkeit; γ über v mit Umrechnung für eine Stunde und einen Meter).
  Nachgerechnet: alle genannten Werte von γ, Auto und Raumstation (γ − 1), Pythagoras der Lichtuhr, Myonen (660 m,
  15,8, 10,4 km), Satellit 7,2 µs pro Tag, Zwillinge 20 und 12 Jahre, Werte der Figuren. Figuren gesehen (zwei
  Beschriftungen gekürzt, eine brach um). Gemessen bei 1300, 1000 und 760 Pixeln: 8 Zeilen, nichts verkleinert.
  Erst dann angelegt.
- Seite 2 auf dem Pi angelegt 22:57 (eine Anmeldung, abgemeldet 204): `ZEITDILATATION_UND_LAENGENKONTRAKTION`,
  veröffentlicht, 8 `equationGuids` (`01a22950-10ef-748e-b237-c251c8610deb_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 8 Gleichungen, 2 Figuren gezeichnet, keine Fehler.
- Seite 3 „Übungen: Zeitdilatation und Längenkontraktion“ geschrieben und ohne Pi geprüft: 19 selbst geschriebene
  Aufgaben in vier Typen (Faktor γ, Zeitdilatation, Längenkontraktion, beide Bezugssysteme), 13 Gleichungen in den
  Lösungen. Nachgerechnet: alle Zahlen aller Aufgaben; die Probe fand eine Rundung in Aufgabe 4 („etwa 13
  Nanosekunden“, richtig 12,5) → im Text berichtigt. Gemessen mit 38 geöffneten Aufklappern bei 1300, 1000 und
  760 Pixeln: 13 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:02 (eine Anmeldung, abgemeldet 204):
  `UEBUNGEN_ZEITDILATATION_UND_LAENGENKONTRAKTION`, veröffentlicht, 13 `equationGuids`
  (`01a22954-97b0-7739-9cf7-2d5672b40964_de`), Platz 3, Art `EXERCISE`. Von außen ohne Anmeldung angesehen: 0
  Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 74 Seiten im Kern.
  (Null sichtbare Gleichungen ist richtig: Die Aufgaben sind Text, die Gleichungen stehen in den Lösungen.)
- Seite 4 „Lorentz-Transformation“ geschrieben und ohne Pi geprüft: 17 Gleichungen, 1 Figur (Minkowski-Diagramm:
  Achsen von S′ kippen mit dem Regler, Einheiten auf den gekippten Achsen, ein Ereignis mit seinen Koordinaten in
  beiden Systemen). Verweist auf die vorhandene Seite „Vierervektoren“ (GUID vom Pi gelesen). Nachgerechnet:
  beide Rechenbeispiele mit Umkehrung und Abstand in der Raumzeit (630 000 in beiden Systemen), Zug und Tunnel
  (−0,4 µs, 200 m), die Invarianz allgemein, die Herleitung von γ, die Punkte und Projektionen der Figur für drei
  Geschwindigkeiten. Figur gesehen.
- Beim Messen wurde Gleichung 13 bei 760 Pixeln auf 0,96 verkleinert → lange linke Seite in eine eigene Zeile;
  danach bei 1300, 1000 und 760 Pixeln: 17 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:07 (eine Anmeldung, abgemeldet 204): `LORENTZ_TRANSFORMATION`, veröffentlicht, 17
  `equationGuids` (`01a22959-36e8-731b-a23b-a246ffeba953_de`), Platz 4. Von außen ohne Anmeldung angesehen: 17
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 75 Seiten im Kern.
- Seite 5 „Addition von Geschwindigkeiten“ geschrieben und ohne Pi geprüft: 12 Gleichungen, 1 Figur (u über u′ mit
  zwei Reglern, Gerade von Galilei und Grenze c). Ergänzt um verwandte Themen: Geschwindigkeiten quer zur Bewegung
  und Aberration, Rapidität, Versuch von Fizeau. Nachgerechnet: die Beispiele (0,976 c; 0,8 c; 0,994 c), Licht
  bleibt c, Umkehrung, Herleitung über x/t, quer laufendes Licht, Additionssatz des Tangens hyperbolicus, cosh und
  sinh, Näherung für strömendes Wasser (43 %). Figur in zwei Stellungen gesehen (die Beschriftung der Grenze war
  von der Linie durchgestrichen → ans rechte Ende gesetzt). Gemessen bei 1300, 1000 und 760 Pixeln: 12 Zeilen,
  nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:10 (eine Anmeldung, abgemeldet 204): `ADDITION_VON_GESCHWINDIGKEITEN`,
  veröffentlicht, 12 `equationGuids` (`01a2295c-310a-7b5a-8e6d-806e340c03a7_de`), Platz 5. Von außen ohne Anmeldung
  angesehen: 12 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 76 Seiten im Kern.
- Seite 6 „Übungen: Lorentz-Transformation und Geschwindigkeiten“ geschrieben und ohne Pi geprüft: 17 selbst
  geschriebene Aufgaben in drei Typen (Ereignisse umrechnen, zwei Ereignisse, Geschwindigkeiten), 13 Gleichungen
  in den Lösungen. Nachgerechnet: alle Zahlen aller Aufgaben (eine gerundete Zwischenzahl berichtigt: 0,5493
  statt 0,549). Gemessen mit 34 geöffneten Aufklappern bei 1300, 1000 und 760 Pixeln: 13 Zeilen, nichts
  verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:14 (eine Anmeldung, abgemeldet 204):
  `UEBUNGEN_LORENTZ_TRANSFORMATION_UND_GESCHWINDIGKEITEN`, veröffentlicht, 13 `equationGuids`
  (`01a22960-1f75-7107-9700-120481db4189_de`), Platz 6, Art `EXERCISE`. Von außen ohne Anmeldung angesehen: 0
  Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 77 Seiten im Kern.
- Seite 7 „Relativistischer Doppler-Effekt“ (verwandtes Thema, ergänzt) geschrieben und ohne Pi geprüft:
  10 Gleichungen, 1 Figur (Frequenz bei Annäherung, Entfernung und quer über der Geschwindigkeit, mit Regler).
  Nachgerechnet: Herleitung, geometrisches Mittel der beiden Schallformeln, die Winkelformel in den drei
  Grenzfällen, Galaxie (0,095 c, 28 500 km/s), Radar 4800 Hz, das Zählen der Signale bei den Zwillingen (40 und
  32). Figur gesehen. Beim Messen war die Zeile mit beiden Schallformeln bei 760 Pixeln auf 0,82 verkleinert →
  in zwei Gleichungen geteilt; danach bei 1300, 1000 und 760 Pixeln: 10 Zeilen, nichts verkleinert. Erst dann
  angelegt.
- Seite auf dem Pi angelegt 23:19 (eine Anmeldung, abgemeldet 204): `RELATIVISTISCHER_DOPPLER_EFFEKT`,
  veröffentlicht, 10 `equationGuids` (`01a22964-2563-7c5b-b527-bf357ab86a61_de`), Platz 7. Von außen ohne Anmeldung
  angesehen: 10 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 78 Seiten im Kern.
- Seite 9 „Energie und Masse“ (verwandtes Thema, ergänzt; schließt an die vorhandene Seite „Vierervektoren“ an, vier
  ihrer Gleichungen als Verweisziel) geschrieben und ohne Pi geprüft: 11 Gleichungen, 1 Figur (kinetische Energie
  über der Geschwindigkeit, relativistisch und nach Newton, mit Regler). Nachgerechnet: Elektron nach 1 MV (2,957;
  0,941 c; nach Newton 1,98 c), Protonen im Beschleuniger, 1 kg = 9 · 10¹⁶ J = 25 TWh, erwärmtes Wasser,
  Massendefekt von Helium (0,030376 u; 28,3 MeV; 7,1 MeV je Baustein; 0,75 %), Sonne (4,3 · 10⁹ kg/s; 0,07 %),
  Spaltung, Stoß (2,5 m), Zerfall des Pions (109,8; 4,1; 29,8 MeV, Impulsprobe). Figur gesehen: Die Beschriftung
  „E_kin“ wurde als Index gelesen → ausgeschrieben. Gemessen bei 1300, 1000 und 760 Pixeln: 11 Zeilen, nichts
  verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:22 (eine Anmeldung, abgemeldet 204): `ENERGIE_UND_MASSE`, veröffentlicht, 11
  `equationGuids` (`01a22967-2f3c-7371-b27e-24864378f267_de`), Platz 9. Von außen ohne Anmeldung angesehen: 11
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 79 Seiten im Kern.
- Seite 10 „Übungen: Doppler-Effekt, Energie und Impuls“ geschrieben und ohne Pi geprüft: 16 selbst geschriebene
  Aufgaben in vier Typen (Doppler-Effekt; Energie, Impuls und Geschwindigkeit; Masse und Energie; Stöße und
  Zerfälle), 9 Gleichungen in den Lösungen. Nachgerechnet: alle Zahlen aller Aufgaben. Gemessen mit 32 geöffneten
  Aufklappern bei 1300, 1000 und 760 Pixeln: 9 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:26 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_DOPPLER_EFFEKT_ENERGIE_UND_IMPULS`,
  veröffentlicht, 9 `equationGuids` (`01a2296a-cfd3-7429-aff0-a1c7045e8813_de`), Platz 10, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 0 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 80 Seiten im Kern.
- **Kapitel 1 der Reihenfolge (Spezielle Relativitätstheorie) steht:** zehn Seiten, davon drei Übungsseiten mit
  zusammen 52 Aufgaben. Offen bleibt dort die Feldtheorie (Feldstärketensor); sie kommt nach der Elektrodynamik
  (Kapitel 6 der Reihenfolge). NICHT gesehen (alle neuen Seiten): Regler und Aufklapper auf dem Pi bedient, Nummern
  und Symbole in der Übersicht, Handy, Chrome.
- Doku nachgezogen (23:28): `docu/konzept-wissensdatenbank.md` (Stand Kapitel 1), `docu/setup.md`,
  `docu/blockcontent.md` (fünf Punkte aus der Relativitätstheorie), Regel `knowledge-base-module`; Werkzeuge
  gespiegelt, mit `git add -A code docu` vorgemerkt (neues Werkzeug `vormerken.sh`), 0 Treffer geheimer Werte.
- Gliederung angelegt 23:29 (eine Anmeldung, abgemeldet 204): Kapitel `MATHE/FUNKTIONENTHEORIE` (id 58, Platz 6 in
  Mathe) und Unterkapitel `MATHE/GRUNDLAGEN/KOMPLEXE_ZAHLEN` (id 57).
- **FEHLER von mir:** Das Unterkapitel „Komplexe Zahlen“ gab es schon, leer, in Analysis 1
  (`MATHE/ANALYSIS_EINS/KOMPLEXE_ZAHLEN`, id 31, Platz 3; aus der Gliederung von Analysis 1 vom Vormittag). Ich habe
  vor dem Anlegen nicht in die Gliederung gesehen. Jetzt gibt es zwei: Die Seiten kommen in das vorhandene (id 31);
  das neue unter Grundlagen (id 57) ist leer und überzählig. Löschen kann ich es nicht: Für Punkte der Gliederung
  gibt es keinen Endpunkt zum Löschen (`KnowledgeSectionAdminController` hat nur Anlegen, Ändern, Key,
  Reihenfolge). **OFFEN, dem Nutzer melden:** entweder die Zeile `knowledge_section` id 57 direkt in der Datenbank
  des Pi löschen (leer, keine Seite hängt daran) oder ein Löschen für leere Punkte bauen. Bis dahin steht in
  Mathe → Grundlagen ein leeres „Komplexe Zahlen“.
- Lehre: vor jedem Anlegen in der Gliederung die ganze Gliederung der Rubrik ansehen.
- Seite „Komplexe Zahlen“ geschrieben und ohne Pi geprüft: 11 Gleichungen, 1 Figur (Zahlenebene mit z über zwei
  Regler, Spiegelbild, fester Zahl w und Summe). Nachgerechnet mit komplexer Arithmetik: Produkt, Division,
  Potenzen von i, beide Lösungen der quadratischen Gleichung, alle Rechenregeln an beliebigen Zahlen. Figur
  gesehen. Gemessen bei 1300, 1000 und 760 Pixeln: 11 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:32 (eine Anmeldung, abgemeldet 204): `KOMPLEXE_ZAHLEN`, veröffentlicht, 11
  `equationGuids` (`01a22970-10f6-73e8-9eb1-84901653ba43_de`), Platz 1. Von außen ohne Anmeldung angesehen: 11
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 81 Seiten im Kern.
- Seite „Polarform und Euler-Formel“ geschrieben und ohne Pi geprüft: 14 Gleichungen, 3 Figuren (Einheitskreis mit
  Winkel-Regler; Multiplizieren als Drehen und Strecken mit zwei Reglern; die n Lösungen von zⁿ = 1 als n-Eck).
  Verweist auf die Herleitung der Euler-Formel auf der vorhandenen Seite „Taylorreihe“ (GUID vom Pi gelesen).
  Nachgerechnet mit komplexer Arithmetik: Winkel von −1 + i, besondere Werte, das Produktbeispiel (2√2, 75°),
  (1 + i)⁸ = 16, die drei dritten Wurzeln aus 8, Additionstheoreme, Kosinus und Sinus über Exponentialfunktionen,
  die Summe zweier Schwingungen (5 und 53,1°). Figuren gesehen (ein Dezimalpunkt in einer Beschriftung → Komma).
  Gemessen bei 1300, 1000 und 760 Pixeln: 14 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:35 (eine Anmeldung, abgemeldet 204): `POLARFORM_UND_EULER_FORMEL`, veröffentlicht, 14
  `equationGuids` (`01a22973-4f3d-7cce-bccb-3dab243b488e_de`), Platz 2. Von außen ohne Anmeldung angesehen: 14
  Gleichungen, 3 von 3 Figuren gezeichnet, keine Fehler; 82 Seiten im Kern.
- Seite „Übungen: Komplexe Zahlen“ geschrieben und ohne Pi geprüft: 21 selbst geschriebene Aufgaben in fünf Typen
  (Rechnen, Zahlenebene, Gleichungen, Polarform, Euler-Formel und Schwingungen), 17 Gleichungen. Nachgerechnet:
  alle Aufgaben mit komplexer Arithmetik. Gemessen mit 42 geöffneten Aufklappern bei 1300, 1000 und 760 Pixeln:
  17 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:38 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_KOMPLEXE_ZAHLEN`, veröffentlicht, 17
  `equationGuids` (`01a22976-0a5e-744a-a050-c9b2fcac4944_de`), Platz 3, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 6 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 83 Seiten im Kern.
- Unterkapitel „Komplexe Zahlen“ (Analysis 1, id 31) steht mit drei Seiten.
- Seite „Holomorphe Funktionen“ geschrieben und ohne Pi geprüft: 11 Gleichungen, 1 Figur (Bilder der Geraden x = c
  und y = c unter w = z², Regler für c). Nachgeprüft mit komplexer Arithmetik: Zerlegung von z² und e^z, die
  Ableitung als Grenzwert aus vier Richtungen, das Konjugieren (1 und −1), Cauchy-Riemann und Laplace für e^z über
  Differenzen, Kosinus und Sinus, Periode, Logarithmus, Schnittpunkt und rechter Winkel der Figur. Figur gesehen:
  Die Parabeln liefen durch Regler und Text und der Schnittpunkt aus dem Bild → Kurven am Rand abgeschnitten,
  Regler begrenzt; noch einmal angesehen. Gemessen bei 1300, 1000 und 760 Pixeln: 11 Zeilen, nichts verkleinert.
  Erst dann angelegt.
- Seite auf dem Pi angelegt 23:42 (eine Anmeldung, abgemeldet 204): `HOLOMORPHE_FUNKTIONEN`, veröffentlicht, 11
  `equationGuids` (`01a22979-34a6-7bbd-8410-50d289e7b901_de`), Platz 1. Von außen ohne Anmeldung angesehen: 11
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 84 Seiten im Kern.
- Seite „Komplexe Kurvenintegrale und der Satz von Cauchy“ geschrieben und ohne Pi geprüft: 13 Gleichungen, 1 Figur
  (Kreis als Integrationsweg, der sich über die Ausnahmestelle schieben lässt: 2πi oder 0). Nachgerechnet mit
  numerischen Kurvenintegralen (neuer Helfer `contour` in `flussprobe.py`): Beispiel mit Strecke, Musterintegral
  für zwei Radien, die anderen Potenzen, Cauchy für eine holomorphe Funktion um eine Ellipse, verformter Weg,
  beide Lagen der Figur, beide Beispiele zur Integralformel (2πe·i und −πi), die Formel für die dritte Ableitung,
  der Mittelwert, und dass der Imaginärteil das Umlaufintegral des Wirbelfelds ist. Figur gesehen.
- Beim Messen waren zwei Gleichungen zu breit (bei 760 Pixeln auf 0,91 und 0,66) → zweizeilig gesetzt; danach bei
  1300, 1000 und 760 Pixeln: 13 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 23:45 (eine Anmeldung, abgemeldet 204): `KOMPLEXE_KURVENINTEGRALE_UND_SATZ_VON_CAUCHY`,
  veröffentlicht, 13 `equationGuids` (`01a2297c-63e7-7d96-9a5a-2e1fb782f6da_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 13 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 85 Seiten im Kern.
- Seite „Laurentreihen und Singularitäten“ geschrieben und ohne Pi geprüft: 15 Gleichungen, 1 Figur (Kreis der
  Konvergenz der Reihe von 1/(1 + z²) um einen verschiebbaren Punkt, er reicht bis zu den Stellen ±i).
  Nachgerechnet: alle fünf Reihen gegen die Funktion an einer Stelle, beide Kreisringe von 1/(z(z − 1)), alle
  genannten Residuen über numerische Kurvenintegrale, die Regel für Pole höherer Ordnung an zwei Beispielen.
  Figur gesehen. Beim Messen war die Regel für Pole der Ordnung m bei 760 Pixeln auf 0,87 verkleinert → kürzer
  gefasst (mit Hilfsfunktion g); danach bei 1300, 1000 und 760 Pixeln: 15 Zeilen, nichts verkleinert. Erst dann
  angelegt.
- Seite auf dem Pi angelegt 23:49 (eine Anmeldung, abgemeldet 204): `LAURENTREIHEN_UND_SINGULARITAETEN`,
  veröffentlicht, 15 `equationGuids` (`01a2297f-a148-7b89-949b-84a50aaafbfe_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 15 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 86 Seiten im Kern.
- Seite „Residuensatz“ (Thema aus der Liste des Nutzers) geschrieben und ohne Pi geprüft: 8 Gleichungen, 1 Figur
  (drei Pole mit Residuen, kreisförmiger Weg mit Regler für den Radius: die Summe im Inneren springt beim
  Einschließen eines Pols). Nachgerechnet mit numerischen Kurvenintegralen: die vier Lagen der Figur, alle fünf
  Rechenbeispiele (2πi(e − 1), 0, π, πi, −4πi), Integralformel als Sonderfall, Nullstellen zählen (3 und 1),
  Umlaufsinn und doppelter Umlauf. Figur gesehen. Beim Messen war die Gleichung zum Nullstellenzählen bei
  760 Pixeln auf 0,84 verkleinert → Anzahl als N geschrieben; danach bei 1300, 1000 und 760 Pixeln: 8 Zeilen,
  nichts verkleinert. Erst dann angelegt.
- **Abbruch 2026-11-29, 23:52: Der Laptop ging mitten im Anlegen aus** (Befehl endete mit Code 137; Sitzung des
  Rechners laut `last` bis 23:52, neu gestartet am 2026-11-30 um 09:03). Geprüft am 2026-11-30, 09:05:
  - Die Seite `RESIDUENSATZ` ist angelegt (`01a22982-a357-7b81-b8d2-f6da972badc3_de`, Zeit aus der id 23:52:37),
    Platz 4, 8 `equationGuids`; 87 Seiten im Kern.
  - Der Arbeitsordner unter `/tmp` war weg. Wiederhergestellt aus der dauerhaften Kopie; das Skript der Seite
    fehlte dort (das Spiegeln kam nicht mehr dran) und ist aus dem Mitschnitt der Sitzung zurückgeholt. Der daraus
    erzeugte Inhalt ist Zeichen für Zeichen gleich dem auf dem Pi.
  - Von außen ohne Anmeldung angesehen (09:07): 8 Gleichungen, 1 Figur gezeichnet, keine Fehler.
  - NICHT belegt: ob das Abmelden noch lief. Möglicherweise ist eine Sitzung unter dem Konto des Nutzers offen
    geblieben; sie läuft mit ihrem Token ab.
- Seite „Reelle Integrale mit dem Residuensatz“ geschrieben und ohne Pi geprüft: 12 Gleichungen, 1 Figur
  (Halbkreis-Weg mit Regler für den Radius: Anteil der reellen Achse und des Bogens, zusammen immer π).
  Nachgerechnet: alle Integrale numerisch über die reelle Achse (π, π/6, π/2, π·e^(−k) für zwei k, 2π/√3), die
  beiden Anteile der Figur für zwei Radien, alle Residuen, die Umformung auf den Einheitskreis. Figur gesehen.
  Gemessen bei 1300, 1000 und 760 Pixeln: 12 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 09:10 (eine Anmeldung, abgemeldet 204): `REELLE_INTEGRALE_MIT_DEM_RESIDUENSATZ`,
  veröffentlicht, 12 `equationGuids` (`01a22b81-4c95-7564-bf78-9d99c93567c3_de`), Platz 5. Von außen ohne Anmeldung
  angesehen: 12 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 88 Seiten im Kern.
- Weiter im Eintrag darüber (Ansage des Nutzers vom 2026-11-30); danach hier: Funktionentheorie, Seite 6
  „Übungen: Funktionentheorie“, dann Kapitel 3 der Reihenfolge (Statistik).
- Seite „Übungen: Funktionentheorie“ geschrieben und ohne Pi geprüft: 20 selbst geschriebene Aufgaben in fünf
  Typen (holomorphe Funktionen; Kurvenintegrale und Cauchy; Laurentreihen und Residuen; Residuensatz; reelle
  Integrale), 26 Gleichungen; die fünf Seitenverweise im Vorspann sind Links (von `write_page` gesetzt).
  Nachgerechnet: alle Aufgaben mit komplexer Arithmetik, numerischen Kurvenintegralen und numerischen reellen
  Integralen. Gemessen mit 40 geöffneten Aufklappern bei 1300, 1000 und 760 Pixeln: 26 Zeilen, nichts
  verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 09:37 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_FUNKTIONENTHEORIE`, veröffentlicht, 26
  `equationGuids` (`01a22b99-bea0-7452-a763-d11e11c22b7c_de`), Platz 6, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 14 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 89 Seiten im Kern.
- **Kapitel 2 der Reihenfolge (Komplexe Zahlen und Funktionentheorie) steht:** neun Seiten (Analysis 1 → Komplexe
  Zahlen: drei; Kapitel Funktionentheorie: sechs), davon zwei Übungsseiten mit zusammen 41 Aufgaben.
- Vor dem Anlegen die ganze Gliederung von Mathe angesehen (38 Punkte) und die Seitenliste nach verwandten Titeln
  durchsucht: Statistik gab es weder als Kapitel noch als Seite. Kapitel `MATHE/STATISTIK` angelegt 09:38
  (id 59, Platz 7; eine Anmeldung, abgemeldet 204). Plan für das Kapitel (ohne Unterkapitel): 1 Wahrscheinlichkeit
  und Zufallsgrößen, 2 Erwartungswert und Varianz, 3 Binomial- und Poisson-Verteilung, 4 Normalverteilung (mit
  zentralem Grenzwertsatz), 5 Weitere Verteilungen, 6 Messunsicherheit und Fehlerfortpflanzung (ergänzt),
  7 Übungen.
- Seite 1 „Wahrscheinlichkeit und Zufallsgrößen“ geschrieben und ohne Pi geprüft: 11 Gleichungen, 2 Figuren (drei
  Versuchsreihen: Anteil der Sechsen nach n Würfen, mit festem Startwert erzeugt; Augensumme zweier Würfel als
  Balken mit Regler für „höchstens k“). Nachgerechnet durch Abzählen aller 36 Paare: jede Balkenhöhe, jede
  aufsummierte Wahrscheinlichkeit, das Beispiel zum Satz von Bayes (1/3) auf zwei Wegen. Figuren dreimal gesehen
  (Beschriftungen zu lang oder abgeschnitten → gekürzt, Rand vergrößert). Beim Messen war eine Gleichung mit Text
  bei 760 Pixeln auf 0,98 verkleinert → Text in den Satz davor; danach bei 1300, 1000 und 760 Pixeln: 11 Zeilen,
  nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 09:41 (eine Anmeldung, abgemeldet 204): `WAHRSCHEINLICHKEIT_UND_ZUFALLSGROESSEN`,
  veröffentlicht, 11 `equationGuids` (`01a22b9d-e5d6-71c6-a96f-9274ee753837_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 11 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 90 Seiten im Kern.
- Seite 2 „Erwartungswert und Varianz“ geschrieben und ohne Pi geprüft: 17 Gleichungen, 1 Figur (genaue Verteilung
  des Mittelwerts von 1, 2, 5 und 20 Würfeln, durch Falten berechnet). Der Verweis auf Seite 1 ist ein Link (von
  `write_page` gesetzt). Nachgerechnet mit Brüchen: Würfel (3,5; 91/6; 35/12; 1,71), Roulette (−1/37), Summe und
  Produkt zweier Würfel, die Regeln für aX + b und für Summen, Tschebyschow, Erwartungswert und Varianz des
  Mittelwerts von 20 Würfeln genau (35/12 durch 20), Kovarianz an einem Beispiel. Die Formelprüfung fand einen
  Schreibfehler (`\muX`) → berichtigt. Figur gesehen (abgeschnittene Achsenbeschriftung entfernt). Beim Messen
  waren die beiden Gleichungen zur Kovarianz bei 760 Pixeln verkleinert (0,74 und 0,95) → zweizeilig; danach bei
  1300, 1000 und 760 Pixeln: 17 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 09:45 (eine Anmeldung, abgemeldet 204): `ERWARTUNGSWERT_UND_VARIANZ`, veröffentlicht, 17
  `equationGuids` (`01a22ba1-2f78-7d8b-a36d-52ce83fe5c1e_de`), Platz 2. Von außen ohne Anmeldung angesehen: 17
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 91 Seiten im Kern.
- Seite 3 „Binomial- und Poisson-Verteilung“ geschrieben und ohne Pi geprüft: 9 Gleichungen, 2 Figuren (Balken der
  Binomialverteilung mit Reglern für n und p; Balken der Poisson-Verteilung mit Regler für λ; neuer Baustein
  `dynamic_bars` im Seiten-Helfer). Nachgerechnet: zwei Sechsen bei zehn Würfen (0,291), Erwartungswert und
  Varianz beider Verteilungen durch Aufsummieren, die drei Werte zum Zählrohr (0,018; 0,195; 0,051), der Vergleich
  0,2252 gegen 0,2240, der Grenzwert.
- **Fehler in der Figur gefunden beim Ansehen:** Die Balken waren falsch (Binomial alle null, Poisson viel zu
  hoch). Ursache in einer Probe-Figur eingegrenzt: Eine Funktion, die sich in JessieCode selbst aufruft, rechnet
  falsch (log(5!) kam als 5,61 statt 4,79 heraus). Eingebaut vorhanden und richtig: `binomial`, `factorial`,
  `pow`, `erf`, `ln`, `cosh` (`gamma` ist NICHT die Gammafunktion). Umgestellt, Figuren noch einmal angesehen:
  stimmen.
- Zwei Vorwärtsverweise stehen mit Titel da („Normalverteilung“, „Weitere Verteilungen“); sie werden Links, sobald
  es die Seiten gibt und `pi_seitenlinks.py` am Ende des Kapitels läuft.
- Gemessen bei 1300, 1000 und 760 Pixeln: 9 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 09:49 (eine Anmeldung, abgemeldet 204): `BINOMIAL_UND_POISSON_VERTEILUNG`,
  veröffentlicht, 9 `equationGuids` (`01a22ba5-30c0-7c57-914c-b02dc855569a_de`), Platz 3. Von außen ohne Anmeldung
  angesehen: 9 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 92 Seiten im Kern.
- Seite 4 „Normalverteilung“ geschrieben und ohne Pi geprüft: 10 Gleichungen, 3 Figuren (Dichte mit Reglern für μ
  und σ; gefüllte Fläche innerhalb von ±k Standardabweichungen mit Anteil in Prozent; Balken der
  Binomialverteilung mit der passenden Glockenkurve, Regler für n). Nachgerechnet: alle Werte von Φ, die
  Sigma-Regeln, 5σ, beide Rechenbeispiele (0,043 und 0,012), 100 Münzwürfe (0,0287 gegen genau 0,0284), Fläche,
  Erwartungswert, Varianz und Wendepunkte der Dichte numerisch, Balken gegen Glocke bei n = 30. Figuren dreimal
  gesehen: Die gefüllte Fläche reichte erst nicht bis zur Achse (die Kurve mit Sprung wurde an der Sprungstelle
  getrennt) → als geschlossener Zug ohne Sprung gebaut. Beim Messen war eine Gleichung bei 760 Pixeln auf 0,91
  verkleinert → zweizeilig; danach bei 1300, 1000 und 760 Pixeln: 10 Zeilen, nichts verkleinert. Erst dann
  angelegt.
- Seite auf dem Pi angelegt 09:54 (eine Anmeldung, abgemeldet 204): `NORMALVERTEILUNG`, veröffentlicht, 10
  `equationGuids` (`01a22ba9-5bd7-7eaa-9d7c-cba070160c67_de`), Platz 4. Von außen ohne Anmeldung angesehen: 10
  Gleichungen, 3 von 3 Figuren gezeichnet, keine Fehler; 93 Seiten im Kern.
- Seite 5 „Weitere Verteilungen“ geschrieben und ohne Pi geprüft: 10 Gleichungen, 2 Figuren (Exponentialverteilung
  mit Regler für die mittlere Wartezeit, Erwartungswert und Halbwertszeit markiert; Chi-Quadrat-Dichte mit Regler
  für die Freiheitsgrade). Sechs Verweise auf andere Seiten, alle als Link (unter anderem auf „Reelle Integrale
  mit dem Residuensatz“ für die Fläche der Lorentz-Kurve und auf die Resonanzkurve). Nachgerechnet durch
  numerisches Integrieren: Erwartungswert und Varianz von Gleich-, Exponential- und Chi-Quadrat-Verteilung, kein
  Gedächtnis, Median, E(Z²) = 1 und Var(Z²) = 2, Fläche und halbe Breite der Lorentz-Kurve, alle acht Faktoren
  der Student-Verteilung, die Gammaformel der Figur gegen die Gammafunktion. Figuren gesehen (Achsenbeschriftung
  entzerrt, Legende gekürzt). Beim Messen war eine Gleichung bei 760 Pixeln auf 0,88 verkleinert → zweizeilig;
  danach bei 1300, 1000 und 760 Pixeln: 10 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 09:58 (eine Anmeldung, abgemeldet 204): `WEITERE_VERTEILUNGEN`, veröffentlicht, 10
  `equationGuids` (`01a22bac-f4ea-7c38-8e61-dacbb0392a34_de`), Platz 5. Von außen ohne Anmeldung angesehen: 10
  Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 94 Seiten im Kern.
- Seite 6 „Messunsicherheit und Fehlerfortpflanzung“ (verwandtes Thema, ergänzt) geschrieben und ohne Pi geprüft:
  13 Gleichungen, 1 Figur (zwei Beiträge als kurze Seiten eines rechtwinkligen Dreiecks, die gesamte Unsicherheit
  als lange Seite, zwei Regler). Vorher nachgesehen, was es schon gibt (jedes Thema nur einmal): Das totale
  Differential mit dem Pendel steht auf „Totale Ableitung und Tangentialebene“; die neue Seite verlinkt es und
  leitet nichts doppelt her; ein Beispiel (Widerstand aus Spannung und Strom) gab es dort schon als Übung, deshalb
  hier die Dichte eines Zylinders. Nachgerechnet: die Messreihe (2,010; 0,031; 0,014), g aus dem Pendel (9,772;
  0,0140; 0,14, auch über die partiellen Ableitungen), Dichte (8,053; 0,021; 0,17), Vergleich mit dem
  Literaturwert, gewichteter Mittelwert (9,818; 0,063), die Regeln für Produkt, Quotient und Potenz gegen das
  allgemeine Gesetz. Die Probe fand eine falsch gerundete Zahl (0,0141 statt 0,0140) → berichtigt. Figur gesehen
  (leeren Raum verkleinert). Beim Messen war das Gesetz bei 760 Pixeln auf 0,99 verkleinert → zweizeilig als
  Quadrat; danach bei 1300, 1000 und 760 Pixeln: 13 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 10:02 (eine Anmeldung, abgemeldet 204): `MESSUNSICHERHEIT_UND_FEHLERFORTPFLANZUNG`,
  veröffentlicht, 13 `equationGuids` (`01a22bb0-bfa4-76a1-99cb-db34bffd9ff9_de`), Platz 6. Von außen ohne Anmeldung
  angesehen: 13 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 95 Seiten im Kern.
- Seite 7 „Übungen: Statistik“ geschrieben und ohne Pi geprüft: 22 selbst geschriebene Aufgaben in vier Typen
  (Wahrscheinlichkeit; Erwartungswert und Varianz; Verteilungen; Messunsicherheit), 10 Gleichungen, sechs
  Seitenlinks im Vorspann. Nachgerechnet: alle 22 Aufgaben (Abzählen, Brüche, Verteilungsformeln, die genaue
  Binomialsumme zu Aufgabe 15). Gemessen mit 44 geöffneten Aufklappern bei 1300, 1000 und 760 Pixeln: 10 Zeilen,
  nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 10:05 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_STATISTIK`, veröffentlicht, 10
  `equationGuids` (`01a22bb3-e448-7fa3-8f96-b62f82cfe260_de`), Platz 7, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 1 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 96 Seiten im Kern.
- Vorwärtsverweise nachgezogen 10:07 mit `pi_seitenlinks.py --anwenden` (eine Anmeldung, abgemeldet): auf
  „Binomial- und Poisson-Verteilung“ sind die beiden Nennungen der später geschriebenen Seiten jetzt Links;
  zurückgelesen gleich, und das Skript erzeugt denselben Inhalt.
- **Kapitel 3 der Reihenfolge (Statistik) steht:** sieben Seiten im neuen Kapitel `MATHE/STATISTIK` (id 59), davon
  eine Übungsseite mit 22 Aufgaben. 96 Seiten im Kern, 20 Übungsseiten.
- Vor dem Anlegen die Gliederung von Physik angesehen (Spezielle Relativitätstheorie 1, Grundlagen 2,
  Quantenmechanik 3; kein Kapitel Mechanik) und die vorhandene Seite „Bewegung“ gelesen (Ort, Geschwindigkeit,
  Beschleunigung, gleichmäßig beschleunigte Bewegung, Vektoren). Die bleibt, wo sie ist, und wird verlinkt statt
  wiederholt. Kapitel `PHYSIK/MECHANIK` angelegt 10:13 (id 60, Platz 4; eine Anmeldung, abgemeldet 204). Plan für
  das Kapitel (ohne Unterkapitel): 1 Wurf und Kreisbewegung, 2 Die Newtonschen Gesetze, 3 Arbeit, Energie und
  Leistung, 4 Impuls und Stöße, 5 Drehbewegung, 6 Schwingungen (verlinkt die Lösung der Schwingungsgleichung),
  7 Gravitation und Kepler-Gesetze (ergänzt), 8 Übungen. Die Reihenfolge der Kapitel in Physik (Mechanik steht
  jetzt hinter Quantenmechanik) frage ich den Nutzer am Ende, wenn alle Kapitel da sind.
- Seite 1 „Wurf und Kreisbewegung“ geschrieben und ohne Pi geprüft: 11 Gleichungen, 2 Figuren (Wurfbahn mit Reglern
  für Winkel und Geschwindigkeit; Kreis mit Geschwindigkeits- und Beschleunigungspfeil, Regler für den Winkel).
  Vier Seitenlinks (dreimal „Bewegung“, einmal „Kurven und Bogenlänge“). Nachgerechnet: Bahnkurve, Flugzeit,
  Höhe, Weite an beliebigen Werten, bester Winkel, beide Zahlenbeispiele, Geschwindigkeit und Beschleunigung der
  Kreisbewegung über Differenzen, Auto, Äquator, Raumstation. Figuren gesehen. Gemessen bei 1300, 1000 und
  760 Pixeln: 11 Zeilen, nichts verkleinert. Erst dann angelegt.
- Seite auf dem Pi angelegt 10:15 (eine Anmeldung, abgemeldet 204): `WURF_UND_KREISBEWEGUNG`, veröffentlicht, 11
  `equationGuids` (`01a22bbd-0829-7071-ba20-168cb30606cf_de`), Platz 1. Von außen ohne Anmeldung angesehen: 11
  Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 97 Seiten im Kern.
- **Mechanik, Seite 2 „Die Newtonschen Gesetze“** (`NEWTONSCHE_GESETZE`, `/wissen/physik/mechanik/newtonsche-gesetze`): Kraft und Masse, die drei Gesetze (mit dem Hinweis, dass ein Kräftepaar an verschiedenen Körpern angreift), die wichtigsten Kräfte, das Rezept mit dem Freischneiden, vier Beispiele (schiefe Ebene mit Regler für den Neigungswinkel, zwei Massen an der Rolle, Kurvenfahrt, Waage im Aufzug), Scheinkräfte, die Bewegungsgleichung als Differentialgleichung. Nichts doppelt: Fall mit Reibung, Schwingungsgleichung, zweimal integrieren, Zentripetalbeschleunigung und Inertialsystem sind Links auf die vorhandenen Seiten (6 Links auf 5 Seiten). Geprüft: Formeln ohne Fehler, Figur angesehen (α = 50° und 30°), alle Zahlen nachgerechnet (3,21 m/s²; 1,96 m/s² und 23,5 N; 90 und 64 km/h; 827 N), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 10:21 (eine Anmeldung, abgemeldet 204): `NEWTONSCHE_GESETZE`, veröffentlicht, 13
  `equationGuids` (`01a22bc2-8e06-7946-9d32-0d4f65698ad4_de`), Platz 2. Von außen ohne Anmeldung angesehen: 13
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 98 Seiten im Kern.
- **Mechanik, Seite 3 „Arbeit, Energie und Leistung“** (`ARBEIT_ENERGIE_UND_LEISTUNG`, `/wissen/physik/mechanik/arbeit-energie-und-leistung`): Arbeit (auch als Kurvenintegral), kinetische Energie mit hergeleitetem Arbeitssatz, potentielle Energie (Schwerkraft, Feder), Energieerhaltung mit und ohne Reibung, Figur „Bahn mit Tal und Hügel“ (Regler für den Ort, blauer und roter Strich für potentielle und kinetische Energie), drei Beispiele (Looping mit 5/2 R, Federkanone, Bremsweg), Leistung und Wirkungsgrad. Nichts doppelt: Kurvenintegral, konservative Kraft/Potential, Federkraft, zweites Gesetz und relativistische Energie sind Links (5 Links auf 4 Seiten); die Seiten „Drehbewegung“ und „Gravitation und Kepler-Gesetze“ sind mit ihrem künftigen Titel genannt und werden am Ende des Kapitels zu Links. Geprüft: Formeln ohne Fehler, Figur angesehen (x = 8,3 m: 2,02 m, 12,51 m/s, 20 % / 80 %), alle Zahlen nachgerechnet, eine Zeile mit zwei Textstücken umgebaut (Wörter in den Satz davor), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 10:26 (eine Anmeldung, abgemeldet 204): `ARBEIT_ENERGIE_UND_LEISTUNG`, veröffentlicht,
  16 `equationGuids` (`01a22bc6-ef3b-7037-a97a-be34539cb3e3_de`), Platz 3. Von außen ohne Anmeldung angesehen: 16
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 99 Seiten im Kern.
- **Mechanik, Seite 4 „Impuls und Stöße“** (`IMPULS_UND_STOESSE`, `/wissen/physik/mechanik/impuls-und-stoesse`): Impuls und Kraftstoß, Impulserhaltung, Schwerpunkt (mit Erde und Mond), Einteilung der Stöße, vollkommen inelastischer Stoß mit Energieverlust und ballistischem Pendel, elastischer Stoß mit Herleitung („die Relativgeschwindigkeit kehrt sich um“) und Sonderfällen, Figur „Stoß auf eine ruhende Kugel“ (Regler für das Massenverhältnis 0,2 bis 5), Stöße in der Ebene (rechter Winkel bei gleichen Massen), dazu als verwandtes Thema die Raketengleichung. Nichts doppelt: zweites und drittes Gesetz, Energieerhaltung, Schwerpunkt als Integral und Trennung der Variablen sind Links (5 Links auf 4 Seiten). Geprüft: Formeln ohne Fehler, Figur in drei Stellungen angesehen (gleiche Massen: Pfeil von Kugel 1 verschwindet; 5-fach: Kugel 1 prallt zurück; 0,28-fach: beide laufen weiter), alle Zahlen nachgerechnet (die Formeln für den elastischen Stoß an drei Fällen gegen Impuls- und Energiesatz, die Raketengleichung in 200 000 kleinen Schritten), gemessen bei 1300/1000/760: keine Zeile verkleinert. Lektion: Zwei Brüche untereinander in einer Gleichung brauchen mehr Zeilenabstand (`\\[0.6em]` zwischen den Zeilen; MathLive nimmt das an). - Seite auf dem Pi angelegt 10:32 (eine Anmeldung, abgemeldet 204): `IMPULS_UND_STOESSE`, veröffentlicht, 14
  `equationGuids` (`01a22bcc-654a-7b5d-982c-e9421a0ac140_de`), Platz 4. Von außen ohne Anmeldung angesehen: 14
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 100 Seiten im Kern.
- **Mechanik, Seite 5 „Drehbewegung“** (`DREHBEWEGUNG`, `/wissen/physik/mechanik/drehbewegung`): Winkelgrößen, Drehmoment mit Hebelarm, Gleichgewicht (Wippe, Brett auf zwei Stützen), Trägheitsmoment mit den wichtigsten Werten und dem Satz von Steiner, Grundgesetz der Drehung, Rotationsenergie und Rollen, Figur „Wettrennen am Hang“ (Regler für die Zeit; rutschender Körper, Kugel, Vollzylinder, Ring), Looping mit rollender Kugel (2,7 R), Drehimpuls und seine Erhaltung (Pirouette, Planeten, Neutronenstern), als verwandtes Thema Kreisel und Präzession, Gegenüberstellung geradlinig/Drehung. Nichts doppelt: Kreuzprodukt (M = r × F), die Integrale für Zylinder und Kugel, Schwerpunkt, Energieerhaltung, Looping und die Kreisbewegung sind Links (8 Links auf 6 Seiten); „Gravitation und Kepler-Gesetze“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, eine eigene Klammer um zwei Verweise entfernt, Figur angesehen (t = 1,5 s: 5 m, 3,94 m, 3,68 m, 2,76 m), alle Zahlen nachgerechnet (Stab-Integral in 200 000 Stücken, Brett 221 N und 564 N, Präzession 12,07 s), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 10:36 (eine Anmeldung, abgemeldet 204): `DREHBEWEGUNG`, veröffentlicht, 13
  `equationGuids` (`01a22bd0-0b86-7763-baa8-afcea88d6a29_de`), Platz 5. Von außen ohne Anmeldung angesehen: 13
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 101 Seiten im Kern.
- **Mechanik, Seite 6 „Schwingungen“** (`SCHWINGUNGEN`, `/wissen/physik/mechanik/schwingungen`): vorher nachgelesen, was „Lineare Differentialgleichungen zweiter Ordnung“ schon hat (Lösung der Schwingungsgleichung, drei Fälle der Dämpfung mit Figur, Resonanzkurve mit Figur) und „Polarform und Euler-Formel“ (umlaufender Zeiger); das steht hier nicht noch einmal, sondern ist verlinkt (13 Links auf 8 Seiten). Neu auf dieser Seite: Federpendel mit Amplitude, Phase, Periodendauer; Geschwindigkeit und Energie mit Figur 1 (Regler für die Zeit, Auslenkung und Geschwindigkeit, Anteile der Energie); Faden-, physikalisches und Drehpendel; kleine Schwingungen um jedes Energieminimum; Dekrement und Güte; die drei Bereiche der Resonanz; Schwebung mit Figur 2 (Regler für die zweite Frequenz, Einhüllende gestrichelt); gekoppelte Pendel mit zwei Eigenschwingungen. Geprüft: Formeln ohne Fehler, beide Figuren in zwei Stellungen angesehen (Kurve der Schwebung war zu grob abgetastet, jetzt `doAdvancedPlot: false` mit 2000 Punkten), alle Zahlen nachgerechnet (Periodendauer bei 30° und 90° über das arithmetisch-geometrische Mittel und zur Gegenprobe in kleinen Zeitschritten; Eigenfrequenzen der gekoppelten Pendel über die Eigenwerte), Zeile (1) war bei 760 auf 0,74 verkleinert → geteilt, danach bei 1300/1000/760 keine Zeile verkleinert. - Seite auf dem Pi angelegt 10:42 (eine Anmeldung, abgemeldet 204): `SCHWINGUNGEN`, veröffentlicht, 14
  `equationGuids` (`01a22bd5-720d-7518-b597-b69894513f72_de`), Platz 6. Von außen ohne Anmeldung angesehen: 14
  Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 102 Seiten im Kern.
- **Mechanik, Seite 7 „Gravitation und Kepler-Gesetze“** (`GRAVITATION_UND_KEPLER_GESETZE`, `/wissen/physik/mechanik/gravitation-und-kepler-gesetze`): Gravitationsgesetz, Kugel wirkt wie Punktmasse, Fallbeschleunigung und ihre Abnahme mit der Höhe, potentielle Energie und Fluchtgeschwindigkeit (mit dem Radius, bei dem Licht nicht mehr entkommt), Kreisbahnen (erdnah, Raumstation, geostationär), die drei Kepler-Gesetze mit Figur „Ellipsenbahn“ (zwei Regler: Exzentrizität und Zeit; gefüllt die Fläche, die der Fahrstrahl in T/12 überstreicht), Mars, „die Sonne wiegen“, Halleyscher Komet, als verwandtes Thema die Gezeiten. Nichts doppelt: Feld einer Kugel (Satz von Gauß), konservative Kraft, Energieerhaltung, Drehimpuls, Zentripetalbeschleunigung und Schwerelosigkeit sind Links (6 Links auf 6 Seiten). Geprüft: Formeln ohne Fehler; Figur in zwei Stellungen angesehen (sonnenfern: 1,6 a und 0,5-fache Kreisbahngeschwindigkeit; sonnennah: Fläche kurz und breit); die Kepler-Gleichung in der Figur löse ich mit drei Newton-Schritten über vier Funktionen, von denen keine sich selbst aufruft (Fehler höchstens 5·10⁻⁹, Flächensatz an acht Stellungen nachgerechnet); alle Zahlen nachgerechnet, dabei eine berichtigt (Halleyscher Komet im sonnennächsten Punkt 54,4 statt 54,6 km/s); gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 10:47 (eine Anmeldung, abgemeldet 204): `GRAVITATION_UND_KEPLER_GESETZE`,
  veröffentlicht, 14 `equationGuids` (`01a22bda-08f3-7111-8fd6-e0e50b414f1a_de`), Platz 7. Von außen ohne Anmeldung
  angesehen: 14 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 103 Seiten im Kern.
- **Mechanik, Seite 8 „Übungen: Mechanik“** (`UEBUNGEN_MECHANIK`, `/wissen/physik/mechanik/uebungen-mechanik`, Art Übung): 28 selbst geschriebene Aufgaben mit Ansatz und Lösung zum Aufklappen in sieben Typen (Wurf und Kreisbewegung 3, Kräfte 4, Arbeit und Energie 4, Impuls und Stöße 4, Drehbewegung 5, Schwingungen 4, Gravitation 4); jeder Ansatz verweist auf die Gleichung der Theorieseite (45 Verweise), die sieben Theorieseiten sind oben verlinkt. Geprüft: Formeln ohne Fehler; jede Zahl jeder Lösung nachgerechnet, dabei eine Rundung berichtigt (Satellit in 800 km Höhe: 7456 statt 7455 m/s, Umlauf 6043 statt 6044 s); Zeile (20) war bei 760 auf 0,92 verkleinert → in zwei Gleichungen geteilt, danach bei 1300/1000/760 keine der 35 Zeilen verkleinert. - Seite auf dem Pi angelegt 10:56 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_MECHANIK`, veröffentlicht, 35
  `equationGuids` (`01a22be2-146f-716b-8afd-77a708da55bd_de`), Platz 8, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 0 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 104 Seiten im Kern.
- **Kapitel 4 (Mechanik) abgeschlossen, 10:57 bis 11:05.** `pi_seitenlinks.py --anwenden`: vier Vorwärtsverweise auf drei Seiten sind jetzt Links (eine Anmeldung, abgemeldet 204, zurückgelesen und gleich: 3 von 3); zweiter Probelauf findet 0. Alle acht Skripte neu laufen lassen und mit dem Pi verglichen: 8 von 8 gleich (Links je Seite: 5, 6, 7, 5, 9, 13, 6, 7). Nachgezogen: `docu/konzept-wissensdatenbank.md` (Abschnitt 4a: Zeile „Mechanik allgemein“ auf vorhanden, Stand Kapitel 4, Kapitel 5 als Nächstes), `docu/blockcontent.md` (neuer Abschnitt „Was an den Seiten zur Mechanik aufgefallen ist“, acht Lehren), `docu/setup.md` (privat: ids der acht Seiten), Regel-Datei `knowledge-base-module.md` (Stand 10:57). Stand auf dem Pi: 104 Seiten, 21 Übungsseiten. Nicht gesehen: Regler und Aufklapper auf dem Pi bedient, Klick auf einen Seitenlink auf dem Pi, Telefon, Chrome.
- **Vorgemerkt 11:05** (`vormerken.sh`): `docu/arbeitsprotokoll.md`, `docu/blockcontent.md`, `docu/konzept-wissensdatenbank.md`, `docu/solr-cores/KNOWLEDGE.md`; Treffer geheimer Werte in neuen Zeilen: 0; HEAD weiter `e131ab4`, nichts committet. Kein Code geändert, also kein Bau auf dem Pi.
- **Kapitel 5 (Elektrizitätslehre), Plan, 11:06.** Vorher angesehen: die ganze Gliederung von Physik (Kapitel: Spezielle Relativitätstheorie 1, Grundlagen 2, Quantenmechanik 3, Mechanik 4; kein Kapitel und keine Seite zur Elektrizität) und die Stellen, an denen Elektrisches schon steht und die deshalb nur verlinkt werden: Gaußsches Gesetz und Feld der Kugel („Satz von Gauß“), Durchflutungs- und Induktionsgesetz („Satz von Stokes“), Maxwell-Gleichungen für ruhende Ladungen („Divergenz und Rotation“), Potential („Gradientenfelder und Potential“), Lorentzkraft als Kreuzprodukt („Kreuzprodukt“), Einschwingen mit Zeitkonstante („Lineare Differentialgleichungen erster Ordnung“), Schwingungsgleichung, Dämpfung, Resonanz („Lineare Differentialgleichungen zweiter Ordnung“), Güte und Schwebung („Schwingungen“), komplexe Zeiger („Polarform und Euler-Formel“). Neues Kapitel `PHYSIK/ELEKTRIZITAETSLEHRE` (wird hinten angehängt, Platz 5), ohne Unterkapitel. Seiten: 1 „Ladung, elektrisches Feld und Potential“, 2 „Kondensator“, 3 „Strom, Widerstand und Leistung“, 4 „Kirchhoffsche Regeln und Netzwerke“ (Knoten- und Maschengleichung), 5 „Magnetfeld und Lorentzkraft“, 6 „Induktion und Spule“, 7 „Ein- und Ausschaltvorgänge“ (RC, RL), 8 „Schwingkreis“, 9 „Wechselstrom“ (komplexe Widerstände, Filter, Transformator), 10 „Übungen: Elektrizitätslehre“. Wellen, Maxwell-Gleichungen mit Zeitabhängigkeit und Hertzscher Dipol kommen in Kapitel 6.
- **Kapitel `PHYSIK/ELEKTRIZITAETSLEHRE` angelegt 11:06** (id 61, Platz 5 in Physik, 201, abgemeldet 204; von außen: 40 Punkte in der Gliederung).
- **Elektrizitätslehre, Seite 1 „Ladung, elektrisches Feld und Potential“** (`LADUNG_FELD_UND_POTENTIAL`, `/wissen/physik/elektrizitaetslehre/ladung-feld-und-potential`): Ladung, Coulomb-Gesetz (mit Vergleich zur Gravitation), Feld als Kraft je Ladung, Figur „Feld zweier Ladungen“ (96 Pfeile, Regler für die zweite Ladung von −1 bis +1), Feldlinien und Dipol, Potential, Spannung, Elektronenvolt, homogenes Feld, Beschleunigen und Ablenken von Ladungen, Leiter im Feld, Faradayscher Käfig. Nichts doppelt: Gaußsches Gesetz und Feld der Kugel, wirbelfreies Feld, konservative Kraft, Kurvenintegral, Gravitationsgesetz, Wurfparabel, Arbeitssatz und relativistische Energie sind Links (9 Links auf 8 Seiten). Geprüft: Formeln ohne Fehler; Figur in drei Stellungen angesehen (Dipol: Pfeile von Rot nach Blau; nur eine Ladung; gleiche Ladungen: feldfreier Punkt in der Mitte); alle Zahlen nachgerechnet (0,9 N; Verhältnis 2,3·10³⁹; 27,2 V; 5,9·10⁶ m/s; Ablenkung 2 mm über beide Formen der Formel); eine Bedingung aus der Formel in den Satz davor genommen; gemessen bei 1300/1000/760: keine Zeile verkleinert. Die Seite ist mit 56 000 Zeichen größer als die anderen, weil die Figur jeden der 96 Pfeile einzeln beschreibt. - Seite auf dem Pi angelegt 11:11 (eine Anmeldung, abgemeldet 204): `LADUNG_FELD_UND_POTENTIAL`, veröffentlicht, 9
  `equationGuids` (`01a22bf0-45ab-778b-9754-6f023bf09a97_de`), Platz 1. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 105 Seiten im Kern.
- **Elektrizitätslehre, Seite 2 „Kondensator“** (`KONDENSATOR`, `/wissen/physik/elektrizitaetslehre/kondensator`): Kapazität, Plattenkondensator mit Herleitung, Figur (Regler für den Plattenabstand; Kapazität, dazu Spannung und Energie bei fester Ladung und Ladung und Energie bei fester Spannung), Kugel und Koaxialkabel, Energie und Energiedichte des Felds, „abgetrennt oder an der Quelle“, Kraft zwischen den Platten, Dielektrikum, Parallel- und Reihenschaltung. Links: Feld an der Leiteroberfläche (Seite 1), Gaußsches Gesetz; die Seiten „Kirchhoffsche Regeln und Netzwerke“, „Ein- und Ausschaltvorgänge“ und „Wechselstrom“ sind mit ihrem künftigen Titel genannt. Geprüft: Formeln ohne Fehler, Figur angesehen (3,5 mm: 25,3 pF, 395 V, 1,98 µJ, 2,53 nC, 0,13 µJ, mit den Formeln nachgerechnet), alle Zahlen nachgerechnet (88,5 pF; 113 km²; 709 µF; 8 J; 40 J/m³; Kraft 0,56 mN auch als Ableitung der Energie), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 11:14 (eine Anmeldung, abgemeldet 204): `KONDENSATOR`, veröffentlicht, 8 `equationGuids`
  (`01a22bf2-daa4-7abd-a48b-f825477d595f_de`), Platz 2. Von außen ohne Anmeldung angesehen: 8 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 106 Seiten im Kern.
- **Elektrizitätslehre, Seite 3 „Strom, Widerstand und Leistung“** (`STROM_WIDERSTAND_UND_LEISTUNG`, `/wissen/physik/elektrizitaetslehre/strom-widerstand-und-leistung`): Stromstärke, Driftgeschwindigkeit, Ohmsches Gesetz und seine Grenzen, Figur „Kennlinien“ (Regler für die Spannung; Widerstand 6 Ω als Gerade, Glühlampe 12 V / 24 W gekrümmt, je mit Strom, Widerstand und Leistung), spezifischer Widerstand, Stromdichte und Leitfähigkeit, Temperaturgang, Supraleitung, elektrische Leistung, Leitungsverluste und Hochspannung, Messen. Links: Arbeit im Feld (Seite 1), Leistung und Kilowattstunde (Mechanik); „Wechselstrom“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, Figur angesehen (3 V: 0,5 A und 1,5 W; Lampe 0,93 A, 3,22 Ω, 2,8 W), alle Zahlen nachgerechnet, dabei den Wortlaut berichtigt (50 K wärmer sind bei Kupfer 19,5 %, also „knapp 20 %“), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 11:17 (eine Anmeldung, abgemeldet 204): `STROM_WIDERSTAND_UND_LEISTUNG`, veröffentlicht,
  8 `equationGuids` (`01a22bf5-7fae-7f27-8bc3-901593de4bd2_de`), Platz 3. Von außen ohne Anmeldung angesehen: 8
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 107 Seiten im Kern.
- **Elektrizitätslehre, Seite 4 „Kirchhoffsche Regeln und Netzwerke“** (`KIRCHHOFFSCHE_REGELN_UND_NETZWERKE`, `/wissen/physik/elektrizitaetslehre/kirchhoffsche-regeln-und-netzwerke`; Punkt „Kirchhoff, Maschengleichung“ der Liste des Nutzers): Knotenregel und Maschenregel (Maschengleichung) mit Regeln für die Vorzeichen, Reihen- und Parallelschaltung, Spannungs- und Stromteiler, gemischte Schaltung schrittweise, wirkliche Quelle mit Innenwiderstand und Leistungsanpassung (Figur 1: Leistung im Verbraucher über dem Widerstand, Regler), Netzwerk mit zwei Maschen und zwei Quellen ganz durchgerechnet (Figur 2: Schaltbild mit Regler für die rechte Quelle; ab 8 V liefert auch sie Strom), Regel für die Zahl der Gleichungen, Brückenschaltung. Links: Spannung als Potentialunterschied (Seite 1), Regeln für Kondensatoren (Seite 2). Geprüft: Formeln ohne Fehler, beide Figuren angesehen (5 Ω: 1,71 A, 8,57 V, 14,69 W, 71 %; 10 V: 1,43 A, 0,86 A, 2,29 A, 9,14 V), das Netzwerk mit Brüchen exakt nachgerechnet (18/7, −6/7, 12/7 A; Knoten- und beide Maschengleichungen erfüllt; Leistung 180/7 W = 1260/49 W), ein Textstück aus einer Formel in den Satz genommen, gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 11:21 (eine Anmeldung, abgemeldet 204): `KIRCHHOFFSCHE_REGELN_UND_NETZWERKE`,
  veröffentlicht, 13 `equationGuids` (`01a22bf9-86b9-798d-91aa-e4c42810f7ce_de`), Platz 4. Von außen ohne Anmeldung
  angesehen: 13 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 108 Seiten im Kern.
- **Elektrizitätslehre, Seite 5 „Magnetfeld und Lorentzkraft“** (`MAGNETFELD_UND_LORENTZKRAFT`, `/wissen/physik/elektrizitaetslehre/magnetfeld-und-lorentzkraft`): Lorentzkraft mit Rechte-Hand-Regel, Kreisbahn mit Figur (zwei Regler: Geschwindigkeit und Feld; Radius wächst mit v/B, die Umlaufzeit hängt nur vom Feld ab), Zyklotron, Schraubenbahn, Geschwindigkeitsfilter, spezifische Ladung des Elektrons, Massenspektrometer, Kraft auf einen Leiter, Drehmoment auf eine Schleife (Elektromotor, magnetisches Moment), Hall-Effekt, Felder von Draht, Spule und Schleife, Kraft zwischen zwei Drähten, Eisen im Feld. Nichts doppelt: Kreuzprodukt (F = q v × B), Durchflutungsgesetz und Feld des geraden Drahts (Satz von Stokes), quellenfreies Feld, Zentripetalbeschleunigung, Arbeit, Drehmoment sind Links (8 Links auf 8 Seiten). Geprüft: Formeln ohne Fehler, Figur in zwei Stellungen angesehen (v = 1,5 und B = 0,5: Radius 3, Umlaufzeit 2), alle Zahlen nachgerechnet (3,4 cm; 36 ns; e/m 1,76·10¹¹ C/kg auch über die Herleitung; Hall 0,7 µV; Spule 12,6 mT), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 11:25 (eine Anmeldung, abgemeldet 204): `MAGNETFELD_UND_LORENTZKRAFT`, veröffentlicht,
  10 `equationGuids` (`01a22bfd-1812-7ed9-9a16-dbedbbe7b977_de`), Platz 5. Von außen ohne Anmeldung angesehen: 10
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 109 Seiten im Kern.
- **Elektrizitätslehre, Seite 6 „Induktion und Spule“** (`INDUKTION_UND_SPULE`, `/wissen/physik/elektrizitaetslehre/induktion-und-spule`; Punkt „Spulen“ der Liste des Nutzers): magnetischer Fluss, Induktionsgesetz, Lenzsche Regel und Wirbelströme, bewegter Leiter (auf zwei Wegen, mit Energiebilanz), Generator mit Figur (Regler für den Drehwinkel; links die Schleife von der Seite im Feld, rechts Fluss und Spannung), Selbstinduktion, Induktivität der langen Spule, Energie und Energiedichte des Magnetfelds, Vergleich Spule und Kondensator. Links: Induktionsgesetz als Feldgleichung (Satz von Stokes), Lorentzkraft, Kraft auf den Leiter und Feld der Spule (Seite 5), Energie des Kondensators (Seite 2); „Schwingkreis“, „Ein- und Ausschaltvorgänge“, „Wechselstrom“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, eine eigene Klammer um einen Verweis entfernt, Figur angesehen (150°: Fluss −0,87, Spannung 0,5; Normale und Schleife stehen richtig), alle Zahlen nachgerechnet (157 V; 6,3 mH; 12,6 mJ auch über die Energiedichte mal Volumen; 400 kJ/m³), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 11:28 (eine Anmeldung, abgemeldet 204): `INDUKTION_UND_SPULE`, veröffentlicht, 8
  `equationGuids` (`01a22bff-d138-7c18-8929-4ef8469f9e35_de`), Platz 6. Von außen ohne Anmeldung angesehen: 8
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 110 Seiten im Kern.
- **Elektrizitätslehre, Seite 7 „Ein- und Ausschaltvorgänge“** (`EIN_UND_AUSSCHALTVORGAENGE`, `/wissen/physik/elektrizitaetslehre/ein-und-ausschaltvorgaenge`): Kondensator laden (Gleichung aus der Maschenregel, Figur mit Regler für den Widerstand: Spannung am Kondensator und am Widerstand, Tangente trifft den Endwert bei τ) und entladen, Halbwertszeit, „die Hälfte der Energie geht immer verloren“, Spule ein- und ausschalten, Spannungsspitze und Freilaufdiode, das Rezept Anfangswert/Endwert/Zeitkonstante, Anwendungen. Nichts doppelt: Die Lösung von y′ + a·y = b steht nur auf „Lineare Differentialgleichungen erster Ordnung“ und ist verlinkt; dazu Maschenregel, Q = C·U, Selbstinduktion (4 Links auf 4 Seiten); „Wechselstrom“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, Figur angesehen (4 kΩ: τ = 0,4 s), alle Zahlen nachgerechnet (die halbe Energie im Widerstand als Integral für zwei verschiedene Widerstände; Lösung in die Gleichung eingesetzt; 1260 V; 8,3 V), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 11:31 (eine Anmeldung, abgemeldet 204): `EIN_UND_AUSSCHALTVORGAENGE`, veröffentlicht, 8
  `equationGuids` (`01a22c02-5e00-79fe-a8e0-97e4b15fdf1a_de`), Platz 7. Von außen ohne Anmeldung angesehen: 8
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 111 Seiten im Kern.
- **Elektrizitätslehre, Seite 8 „Schwingkreis“** (`SCHWINGKREIS`, `/wissen/physik/elektrizitaetslehre/schwingkreis`; Punkt „Schwingkreise“ der Liste des Nutzers): Schwingungsgleichung aus der Maschenregel, Thomson-Formel, Ablauf in Viertelperioden mit Figur (Schaltbild mit Vorzeichen der Platten und Strompfeil, zwei Balken für die Energie im Kondensator und in der Spule, Regler für die Zeit), Wörterbuch Mechanik – Elektrizität, Dämpfung mit Grenzwiderstand und Güte, Resonanz mit Spannungsüberhöhung und Bandbreite, Senderwahl mit Drehkondensator, Rückkopplung, Quarz, offener Schwingkreis als Antenne. Nichts doppelt: Lösung der Schwingungsgleichung, Dämpfungsfälle und Resonanzkurve („Lineare Differentialgleichungen zweiter Ordnung“), Federpendel und Güte („Schwingungen“), Maschenregel, Q = C·U, Selbstinduktion, beide Energien sind Links (10 Links auf 5 Seiten); „Wechselstrom“ mit künftigem Titel genannt. Auf dieser Seite heißt die Ladung q, damit Q für die Güte frei bleibt. Geprüft: Formeln ohne Fehler; Figur in drei Stellungen angesehen (0,25 T: Kondensator leer, Strom am größten, 100 % magnetisch; 0,62 T: Platten umgeladen, Pfeil nach links); Vorzeichen des Stroms in Figur und Text in Einklang gebracht (die Figur zeigt die Stärke, der Pfeil die Richtung; der Text erklärt das Minuszeichen); alle Zahlen nachgerechnet (5,0 kHz; 0,32 A; 63 Ω; Güte 16; 320 Hz; 449 pF und 49 pF); gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 11:35 (eine Anmeldung, abgemeldet 204): `SCHWINGKREIS`, veröffentlicht, 8
  `equationGuids` (`01a22c05-e931-77d6-b535-d8f110af0d54_de`), Platz 8. Von außen ohne Anmeldung angesehen: 8
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 112 Seiten im Kern.
- **Elektrizitätslehre, Seite 9 „Wechselstrom“** (`WECHSELSTROM`, `/wissen/physik/elektrizitaetslehre/wechselstrom`): Scheitel- und Effektivwert, Phasenlage und Blindwiderstand von Spule und Kondensator, komplexe Widerstände, Reihenschaltung aus R, L und C mit Figur „Zeigerdiagramm“ (Regler für die Frequenz von 10 bis 150 Hz; Spannungen an Widerstand, Spule und Kondensator als Zeiger, ihre Summe bleibt auf dem Kreis von 230 V), durchgerechnetes Beispiel, Wirkleistung und Leistungsfaktor, Kompensation, Tief- und Hochpass mit Grenzfrequenz, Transformator, Drehstrom. Nichts doppelt: komplexe Zeiger („Polarform und Euler-Formel“), Rechnen mit komplexen Zahlen, Resonanzfrequenz („Schwingkreis“), Regeln des Gleichstroms, Zeitkonstante, Induktionsgesetz, Leitungsverluste sind Links (9 Links auf 8 Seiten). Geprüft: Formeln ohne Fehler; Figur in zwei Stellungen angesehen (50 Hz: 0,9 A, 257 Ω, −39°, 179/141/285 V; 120 Hz: 0,73 A, 316 Ω, +51°); das Beispiel mit komplexen Zahlen nachgerechnet (Zeigersumme genau 230 V; Wirkleistung als Mittelwert von u·i über eine Periode = U·I·cos φ = R·I²); Tiefpass bei der Grenzfrequenz 1/√2; gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 11:39 (eine Anmeldung, abgemeldet 204): `WECHSELSTROM`, veröffentlicht, 11
  `equationGuids` (`01a22c09-b428-7ada-9c2b-0637a13001c3_de`), Platz 9. Von außen ohne Anmeldung angesehen: 11
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 113 Seiten im Kern.
- **Elektrizitätslehre, Seite 10 „Übungen: Elektrizitätslehre“** (`UEBUNGEN_ELEKTRIZITAETSLEHRE`, `/wissen/physik/elektrizitaetslehre/uebungen-elektrizitaetslehre`, Art Übung): 32 selbst geschriebene Aufgaben mit Ansatz und Lösung zum Aufklappen in acht Typen (Feld und Potential 4, Kondensator 3, Strom/Widerstand/Leistung 3, Kirchhoffsche Regeln 5 mit einem Netzwerk aus zwei Maschen, Magnetfeld 4, Induktion 4, Schaltvorgänge 3, Schwingkreis und Wechselstrom 6); jeder Ansatz verweist auf die Gleichung der Theorieseite (55 Verweise), die neun Theorieseiten sind oben verlinkt. Geprüft: Formeln ohne Fehler; jede Zahl jeder Lösung nachgerechnet, dabei eine Rundung berichtigt (Potential in 10 cm Abstand mit der angegebenen Konstante 450 V statt 449 V); gemessen bei 1300/1000/760: keine der 29 Zeilen verkleinert. - Seite auf dem Pi angelegt 11:47 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_ELEKTRIZITAETSLEHRE`, veröffentlicht,
  29 `equationGuids` (`01a22c11-5678-7b15-a12d-723bf8b4cbeb_de`), Platz 10, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 0 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 114 Seiten im Kern.
- **Kapitel 5 (Elektrizitätslehre) abgeschlossen, 11:50 bis 11:55.** `pi_seitenlinks.py --anwenden`: neun Vorwärtsverweise auf fünf Seiten sind jetzt Links (eine Anmeldung, abgemeldet 204, zurückgelesen und gleich: 5 von 5); zweiter Probelauf findet 0. Alle zehn Skripte neu laufen lassen und mit dem Pi verglichen: 10 von 10 gleich, 70 Links im Kapitel. Nachgezogen: `docu/konzept-wissensdatenbank.md` (Abschnitt 4a: Zeilen „Schwingkreise, Spulen, Kondensator“ und „Kirchhoff, Maschengleichung“ auf vorhanden, Stand Kapitel 5, Kapitel 6 als Nächstes), `docu/blockcontent.md` (neuer Abschnitt „Was an den Seiten zur Elektrizitätslehre aufgefallen ist“, sieben Lehren), `docu/setup.md` (privat: ids der zehn Seiten), Regel-Datei `knowledge-base-module.md` (Stand 11:50). Stand auf dem Pi: 114 Seiten, 22 Übungsseiten. Nicht gesehen: Regler und Aufklapper auf dem Pi bedient, Klick auf einen Seitenlink auf dem Pi, Telefon, Chrome.
- **Vorgemerkt 11:56** (`vormerken.sh`): dieselben vier Dateien unter `docu/`; Treffer geheimer Werte in neuen Zeilen: 0; HEAD weiter `e131ab4`, nichts committet. Kein Code geändert, also kein Bau auf dem Pi.
- **Kapitel 6 (Elektrodynamik), Plan, 11:57; Kapitel `PHYSIK/ELEKTRODYNAMIK` angelegt 11:57 (id 62, Platz 6, 201, abgemeldet 204).** Vorher angesehen: Gliederung von Physik (kein Kapitel dazu) und was schon steht und nur verlinkt wird: Maxwell-Gleichungen für ruhende Ladungen und die Regeln „Rotation des Gradienten ist null“ usw. („Divergenz und Rotation“), Gaußsches Gesetz („Satz von Gauß“), Durchflutungs- und Induktionsgesetz in Integralform („Satz von Stokes“), Metrik mit Vorzeichen (+,−,−,−), Vierervektoren und Viererimpuls („Vierervektoren“), Lorentz-Transformation als Matrix („Lorentz-Transformation“), Energiedichten der Felder („Kondensator“, „Induktion und Spule“), offener Schwingkreis („Schwingkreis“). Neues Kapitel `PHYSIK/ELEKTRODYNAMIK` (hinten angehängt, Platz 6), ohne Unterkapitel. Seiten: 1 „Die Maxwell-Gleichungen“ (mit Verschiebungsstrom und Kontinuitätsgleichung), 2 „Elektromagnetische Wellen“, 3 „Energie und Impuls des Feldes“ (Poynting-Vektor, Strahlungsdruck), 4 „Potentiale und Eichung“, 5 „Der Hertzsche Dipol“ (Punkt der Liste des Nutzers), 6 „Feldtheorie: der Feldstärketensor“ (Punkt „Feldtheorie“ der Liste; schließt an die Relativitätstheorie an), 7 „Übungen: Elektrodynamik“.
- **Elektrodynamik, Seite 1 „Die Maxwell-Gleichungen“** (`MAXWELL_GLEICHUNGEN`, `/wissen/physik/elektrodynamik/maxwell-gleichungen`): die vier Gleichungen vollständig in Differential- und Integralform mit Deutung, Lorentzkraft, Verschiebungsstrom am Kondensator mit Figur (Regler für die Zeit beim Laden: ebene Fläche im Umlauf und ausgebeulte Fläche durch den Spalt; Leitungsstrom und Verschiebungsstrom sind immer gleich groß), Kontinuitätsgleichung als Folge, Symmetrie der Gleichungen, Felder in Stoffen. Nichts doppelt: die Gleichungen für ruhende Ladungen und „Divergenz der Rotation ist null“ („Divergenz und Rotation“), die Integralsätze, Lorentzkraft, Induktionsgesetz, Feld im Kondensator sind Links (7 Links auf 6 Seiten); „Elektromagnetische Wellen“ und „Feldtheorie: der Feldstärketensor“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, eine eigene Klammer um zwei Verweise entfernt, Figur angesehen (t = τ: Strom 0,37, Feld 0,63), Zahlen nachgerechnet (Verschiebungsstrom = Leitungsstrom beim Laden als Ableitung; 0,1 mA; 4·10⁻¹⁰ T; 3,00·10⁸ m/s), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:00 (eine Anmeldung, abgemeldet 204): `MAXWELL_GLEICHUNGEN`, veröffentlicht, 12
  `equationGuids` (`01a22c1c-d77e-7dfd-903b-57b98dd26ea5_de`), Platz 1. Von außen ohne Anmeldung angesehen: 12
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 115 Seiten im Kern.
- **Elektrodynamik, Seite 2 „Elektromagnetische Wellen“** (`ELEKTROMAGNETISCHE_WELLEN`, `/wissen/physik/elektrodynamik/elektromagnetische-wellen`; Punkt „Wellen, EM-Felder“ der Liste des Nutzers): Herleitung der Wellengleichung aus den Maxwell-Gleichungen, Lichtgeschwindigkeit aus den Feldkonstanten, warum f(x − ct) eine Welle ist, ebene Welle mit Figur (Regler für die Zeit; elektrisches Feld senkrecht, Magnetfeld quer dazu in Schrägansicht, beide im Takt), Spektrum, Polarisation und Gesetz von Malus, Wellen in Stoffen. Links: Maxwell-Gleichungen (Seite 1), Laplace-Operator („Divergenz und Rotation“); „Der Hertzsche Dipol“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler; Zahlen nachgerechnet; mit Zahlen geprüft, dass die ebene Welle Induktions- und Durchflutungsgesetz erfüllt, dass f(x − ct) die Wellengleichung löst und dass „rot rot = grad div − Δ“ an einem Beispielfeld stimmt; Figur zweimal angesehen und nachgebessert (in der ersten Schrägansicht faltete sich die Kurve des Magnetfelds über sich selbst; jetzt steilere Schrägrichtung, Beschriftung „Ausbreitung“ ans freie Ende); gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:04 (eine Anmeldung, abgemeldet 204): `ELEKTROMAGNETISCHE_WELLEN`, veröffentlicht, 7
  `equationGuids` (`01a22c20-689e-7a62-9184-6391c09189d0_de`), Platz 2. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 116 Seiten im Kern.
- **Elektrodynamik, Seite 3 „Energie und Impuls des Feldes“** (`ENERGIE_UND_IMPULS_DES_FELDES`, `/wissen/physik/elektrodynamik/energie-und-impuls-des-feldes`): Energiedichte, Poynting-Vektor, Satz von Poynting als Energiebilanz, Intensität, Abstandsgesetz mit Figur (Regler für den Abstand; Intensität fällt wie 1/r², das Feld nur wie 1/r), Zahlen für Sonnenlicht, Laserpointer und Rundfunksender, Energiefluss am stromdurchflossenen Draht (der Poynting-Vektor zeigt in den Draht hinein und liefert genau U·I), Impuls des Felds, Strahlungsdruck, Sonnensegel. Links: Energiedichten von Kondensator und Spule, Maxwell-Gleichungen und Kontinuitätsgleichung, E = c·B, Feld um den Draht, elektrische Leistung, E = p·c (8 Links auf 7 Seiten). Geprüft: Formeln ohne Fehler, Figur angesehen (4 m: 0,5 W/m², 19,36 V/m), alle Zahlen nachgerechnet, dabei eine Rundung berichtigt (Feld des Senders 0,24 statt 0,25 V/m), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:07 (eine Anmeldung, abgemeldet 204): `ENERGIE_UND_IMPULS_DES_FELDES`, veröffentlicht,
  8 `equationGuids` (`01a22c23-4896-7da0-a38f-d8ac6621dd03_de`), Platz 3. Von außen ohne Anmeldung angesehen: 8
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 117 Seiten im Kern.
- **Elektrodynamik, Seite 4 „Potentiale und Eichung“** (`POTENTIALE_UND_EICHUNG`, `/wissen/physik/elektrodynamik/potentiale-und-eichung`): Vektorpotential und skalares Potential aus den beiden Maxwell-Gleichungen ohne Quellen, Beispiele (homogenes Feld, ebene Welle), lange Spule mit Figur (Regler für den Abstand von der Achse: außen kein Magnetfeld, aber ein Vektorpotential), Eichfreiheit mit Coulomb- und Lorenz-Eichung, Wellengleichungen mit Quellen, Poisson-Gleichung, retardierte Potentiale, wozu die Potentiale gut sind (Relativitätstheorie, Aharonov-Bohm-Effekt). Links: „Divergenz der Rotation ist null“ und „Rotation des Gradienten ist null“, Maxwell-Gleichungen, Potential der Elektrostatik, Satz von Stokes, Feld der Spule, ebene Welle und Wellengleichung (9 Links auf 6 Seiten); „Der Hertzsche Dipol“ und „Feldtheorie: der Feldstärketensor“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler; mit Zahlen nachgerechnet: Rotation beider Vektorpotentiale des homogenen Felds, ihr Unterschied als Gradient, Felder der ebenen Welle aus dem Potential, Eichtransformation ändert das elektrische Feld nicht, Umlauf des Vektorpotentials der Spule = Fluss; Figur angesehen; Zeile (3) war bei 760 auf 0,87 verkleinert → Nachrechnung in den Satz genommen, danach bei 1300/1000/760 keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:11 (eine Anmeldung, abgemeldet 204): `POTENTIALE_UND_EICHUNG`, veröffentlicht, 10
  `equationGuids` (`01a22c26-b8ed-7d28-bf57-e97c047da48b_de`), Platz 4. Von außen ohne Anmeldung angesehen: 10
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 118 Seiten im Kern.
- **Elektrodynamik, Seite 5 „Der Hertzsche Dipol“** (`HERTZSCHER_DIPOL`, `/wissen/physik/elektrodynamik/hertzscher-dipol`; Punkt „Hertz-Dipol“ der Liste des Nutzers): schwingendes Dipolmoment, Nahfeld und Fernfeld, Fernfeld mit seinen Faktoren (sin θ, 1/r, ω², Beschleunigung zur früheren Zeit), Richtcharakteristik mit Figur (Regler für den Winkel zur Dipolachse; Intensität und Feldstärke als Abstand vom Mittelpunkt), abgestrahlte Leistung, Strahlungswiderstand, Halbwellendipol, Himmelsblau und Abendrot, Larmor-Formel, Bremsstrahlung, Synchrotronstrahlung, Instabilität des klassischen Atoms. Links: retardierte Potentiale, E = c·B, Malus, Intensität und Abstandsgesetz, offener Schwingkreis, Flächenstück der Kugel (7 Links auf 5 Seiten). Geprüft: Formeln ohne Fehler; die Formeln gegeneinander nachgerechnet (Intensität aus dem Feld, Leistung als Integral über die Kugel in 200 000 Schritten, Strahlungswiderstand gegen die Leistungsformel, Larmor-Formel gegen den Dipol: Verhältnis 1 bis auf Rundung der Maschine); Zahlen nachgerechnet (789 Ω; 0,88 Ω; 44 W; 4,4; Fallzeit des klassischen Atoms 1,6·10⁻¹¹ s); Figur zweimal angesehen (der Strahl lief zuerst aus dem Bild, jetzt endet er am äußeren Punkt); gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:14 (eine Anmeldung, abgemeldet 204): `HERTZSCHER_DIPOL`, veröffentlicht, 7
  `equationGuids` (`01a22c29-fbd6-723b-b983-8a73d635d5e6_de`), Platz 5. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 119 Seiten im Kern.
- **Elektrodynamik, Seite 6 „Feldtheorie: der Feldstärketensor“** (`FELDSTAERKETENSOR`, `/wissen/physik/elektrodynamik/feldstaerketensor`; Punkt „Feldtheorie“ der Liste des Nutzers): Vierergradient, Viererstrom, Viererpotential, d’Alembert-Operator, Feldstärketensor aus dem Potential mit seiner Matrix, Maxwell-Gleichungen in zwei Zeilen, Ladungserhaltung aus der Antisymmetrie, Lorentzkraft in Viererschreibweise, Transformation der Felder (reines Magnetfeld → elektrisches Feld im bewegten System; Magnetfeld als elektrisches Feld aus anderem Bezugssystem), die beiden Invarianten, Feld einer bewegten Ladung mit Figur (Regler für v/c: quer verstärkt um γ, längs geschwächt um 1/γ²), Ausblick Lagrangedichte. Metrik (+,−,−,−) wie auf „Vierervektoren“. Links: Vierervektoren und Metrik, Lorentz-Transformation als Matrix, Kontinuitätsgleichung, Lorenz-Eichung, Wellengleichungen der Potentiale, Maxwell-Gleichungen, Lorentzkraft, E = c·B, Coulomb-Gesetz (10 Links auf 7 Seiten). Geprüft: Formeln ohne Fehler; mit Zahlen nachgerechnet (eigene Rechnung mit beliebigen glatten Potentialen und zufälligen Feldern): Tensor aus dem Potential = angegebene Matrix, Transformationsformeln = Λ F Λᵀ, beide Invarianten bleiben, Raum- und Zeitanteil der Lorentzkraft, Feld der bewegten Ladung aus der Transformation (Betrag und radiale Richtung), Lagrangedichte = ½ε₀E² − B²/(2μ₀); Figur angesehen (0,85 c: quer 1,9, längs 0,28); die Matrix zweimal nachgebessert (Einträge mit Schrägstrich statt kleiner Brüche; ohne vorangestelltes Formelzeichen, weil sie bei 760 sonst auf 0,89 verkleinert wurde); gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:20 (eine Anmeldung, abgemeldet 204): `FELDSTAERKETENSOR`, veröffentlicht, 14
  `equationGuids` (`01a22c2e-f7f4-7498-b8c5-15c2cfdedbdc_de`), Platz 6. Von außen ohne Anmeldung angesehen: 14
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 120 Seiten im Kern.
- **Elektrodynamik, Seite 7 „Übungen: Elektrodynamik“** (`UEBUNGEN_ELEKTRODYNAMIK`, `/wissen/physik/elektrodynamik/uebungen-elektrodynamik`, Art Übung): 20 selbst geschriebene Aufgaben mit Ansatz und Lösung zum Aufklappen in sechs Typen (Maxwell-Gleichungen 4, Wellen 4, Energie/Intensität/Strahlungsdruck 4, Potentiale 2, Hertzscher Dipol 3, Felder in bewegten Bezugssystemen 3); jeder Ansatz verweist auf die Gleichung der Theorieseite (40 Verweise), die sechs Theorieseiten sind oben verlinkt. Geprüft: Formeln ohne Fehler; jede Zahl jeder Lösung nachgerechnet (alle stimmen), dazu die Vorzeichen der Felder aus dem Vektorpotential und das Bezugssystem ohne elektrisches Feld über Transformation und Invariante; gemessen bei 1300/1000/760: keine der 16 Zeilen verkleinert. - Seite auf dem Pi angelegt 12:25 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_ELEKTRODYNAMIK`, veröffentlicht, 16
  `equationGuids` (`01a22c33-a53d-79be-8e50-fe1aa3477d92_de`), Platz 7, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 0 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 121 Seiten im Kern.
- **Kapitel 6 (Elektrodynamik) abgeschlossen, 12:26 bis 12:39.** Auf „Schwingkreis“ stand „davon handelt das Kapitel Elektrodynamik“ ohne Link; jetzt „(Seite „Der Hertzsche Dipol“)“ als Link (Pi und Skript). `pi_seitenlinks.py --anwenden` 12:27: sechs Verweise auf vier Seiten sind jetzt Links (eine Anmeldung, abgemeldet 204, zurückgelesen und gleich: 4 von 4). Der Probelauf danach lief wegen langsamer Leitung über sechs Minuten und rutschte in den Hintergrund; ich habe nur den hängenden Leseprozess beendet (der Pi antwortete zu der Zeit wieder in 0,8 s), der Rest lief durch. Wiederholt 12:39: 0 neue Links. Verglichen: 8 von 8 Skripten (sieben des Kapitels und „Schwingkreis“) geben den Inhalt auf dem Pi genau wieder; 55 Links im Kapitel. Nachgezogen: `docu/konzept-wissensdatenbank.md` (Abschnitt 4a: Zeilen „Lorentz-Transformation … Feldtheorie“ und „Wellen, elektromagnetische Felder, Hertzscher Dipol“ auf vorhanden, Stand Kapitel 6, Kapitel 7 als Nächstes), `docu/blockcontent.md` (neuer Abschnitt „Was an den Seiten zur Elektrodynamik aufgefallen ist“, sechs Lehren), `docu/setup.md` (privat: ids der sieben Seiten), Regel-Datei `knowledge-base-module.md` (Stand 12:39). Stand auf dem Pi: 121 Seiten, 23 Übungsseiten. Nicht gesehen: Regler und Aufklapper auf dem Pi bedient, Klick auf einen Seitenlink auf dem Pi, Telefon, Chrome.
- **Vorgemerkt 12:39** (`vormerken.sh`): dieselben vier Dateien unter `docu/`; Treffer geheimer Werte in neuen Zeilen: 0; HEAD weiter `e131ab4`, nichts committet. Kein Code geändert, also kein Bau auf dem Pi.
- **Kapitel 7 (Wellen und Optik), Plan, 12:40.** Vorher angesehen: Gliederung von Physik (kein Kapitel dazu) und die Seitenliste (nichts zu Interferenz, Beugung, Linsen). Schon vorhanden und deshalb nur verlinkt: ebene Welle, Wellengleichung aus den Maxwell-Gleichungen, Spektrum, Polarisation („Elektromagnetische Wellen“), Intensität und Abstandsgesetz („Energie und Impuls des Feldes“), Schwebung, gekoppelte Schwingungen, Resonanz („Schwingungen“), Addieren von Zeigern („Polarform und Euler-Formel“), Doppler-Effekt mit den beiden Formeln für den Schall („Relativistischer Doppler-Effekt“). Neues Kapitel `PHYSIK/WELLEN_UND_OPTIK` (hinten angehängt, Platz 7), ohne Unterkapitel. Seiten: 1 „Wellen: Grundbegriffe“ (Seil, Schall, Wellengleichung, Intensität und Dezibel, Huygens), 2 „Überlagerung und stehende Wellen“ (Eigenfrequenzen von Saite und Pfeife, Dispersion und Gruppengeschwindigkeit), 3 „Reflexion und Brechung“ (Snellius, Totalreflexion, Prisma), 4 „Linsen und optische Abbildung“, 5 „Interferenz“ (Doppelspalt, dünne Schichten, Interferometer), 6 „Beugung“ (Punkt der Liste des Nutzers: Einzelspalt, Gitter, Auflösungsvermögen, Bragg), 7 „Übungen: Wellen und Optik“.
- **Kapitel `PHYSIK/WELLEN_UND_OPTIK` angelegt 12:40** (id 63, Platz 7 in Physik, 201, abgemeldet 204).
- **Wellen und Optik, Seite 1 „Wellen: Grundbegriffe“** (`WELLEN_GRUNDBEGRIFFE`, `/wissen/physik/wellen-und-optik/wellen-grundbegriffe`): Arten von Wellen, harmonische Welle mit Figur „Seilwelle“ (Regler für die Zeit: die Punkte des Seils gehen nur auf und ab, der Wellenberg läuft), Wellengleichung, Geschwindigkeit auf dem Seil, Schall, Intensität und Dezibel, Huygenssches Prinzip, Machscher Kegel. Nichts doppelt: Wellengleichung und f(x − ct), Abstandsgesetz, Energie der Schwingung, zweites Newtonsches Gesetz und die beiden Doppler-Formeln für den Schall sind Links (7 Links auf 5 Seiten); „Reflexion und Brechung“, „Interferenz“, „Beugung“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, Zahlen nachgerechnet (418 m/s; 343 m/s; 11 nm bei 60 dB; 30°), Figur zweimal angesehen (der Text unter dem Regler brach um und ist gekürzt), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:43 (eine Anmeldung, abgemeldet 204): `WELLEN_GRUNDBEGRIFFE`, veröffentlicht, 8
  `equationGuids` (`01a22c44-4399-725f-a099-d9a2cd055211_de`), Platz 1. Von außen ohne Anmeldung angesehen: 8
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 122 Seiten im Kern.
- **Wellen und Optik, Seite 2 „Überlagerung und stehende Wellen“** (`UEBERLAGERUNG_UND_STEHENDE_WELLEN`, `/wissen/physik/wellen-und-optik/ueberlagerung-und-stehende-wellen`): Superposition, Verstärkung und Auslöschung über den Gangunterschied (Beispiel zwei Lautsprecher), stehende Welle aus zwei gegenläufigen Wellen, Knoten und Bäuche, festes und loses Ende, Eigenschwingungen der Saite mit Figur (zwei Regler: Nummer der Eigenschwingung und Zeit), offenes und einseitig geschlossenes Rohr, Klangfarbe, Wellenpaket, Dispersion, Phasen- und Gruppengeschwindigkeit (Wasserwellen, Glasfaser). Nichts doppelt: Schwebung („Schwingungen“), Addieren von Zeigern, Wellengleichung und Geschwindigkeit auf der Saite, Eigenwertgleichung der Quantenmechanik sind Links (5 Links auf 4 Seiten). Geprüft: Formeln ohne Fehler, Zahlen nachgerechnet (1,5 Wellenlängen; 322 Hz; 500 und 250 Hz; Dünung 12,5 und 6,2 m/s; Gruppengeschwindigkeit als Ableitung), Figur angesehen (Nr. 4: fünf Knoten), zwei Wörter aus einer Formelzeile in den Satz genommen, gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:46 (eine Anmeldung, abgemeldet 204): `UEBERLAGERUNG_UND_STEHENDE_WELLEN`,
  veröffentlicht, 6 `equationGuids` (`01a22c47-19b8-7fff-8e43-4599d9771075_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 6 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 123 Seiten im Kern.
- **Wellen und Optik, Seite 3 „Reflexion und Brechung“** (`REFLEXION_UND_BRECHUNG`, `/wissen/physik/wellen-und-optik/reflexion-und-brechung`): Lichtstrahlen, Reflexionsgesetz und Spiegelbild, Brechungsgesetz aus dem Wellenbild, Figur „Grenzfläche Luft/Glas“ (zwei Regler: Einfallswinkel und ob das Licht aus der Luft oder aus dem Glas kommt; über dem Grenzwinkel verschwindet der gebrochene Strahl), scheinbare Tiefe, Totalreflexion mit Glasfaser, reflektierter Anteil, Phasensprung, Brewster-Winkel, Dispersion mit Prisma und Regenbogen, Fermatsches Prinzip. Links: Huygens (Seite 1), Lichtgeschwindigkeit im Stoff und Polarisation („Elektromagnetische Wellen“), festes Ende (Seite 2); „Interferenz“ und „Linsen und optische Abbildung“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, Zahlen nachgerechnet (32°; 48,8°, 41,8°, 24,4°; 4 % und 2 %; 56,3° und 53,1°; am Brewster-Winkel stehen die beiden Strahlen senkrecht), Figur in drei Stellungen angesehen (aus Luft 40° → 25,37°; aus Glas 30° → 48,59°; aus Glas 55°: Totalreflexion), gemessen bei 1300/1000/760: keine Zeile verkleinert. Ein Bild der ganzen Seite habe ich erst nach dem Anlegen angesehen (in Ordnung). Auf dem Pi angelegt 12:49 (eine Anmeldung, abgemeldet 204): `REFLEXION_UND_BRECHUNG`, veröffentlicht, 7 `equationGuids` (`01a22c4a-38ae-7cb5-9182-6b3ac6623b09_de`), Platz 3. Von außen ohne Anmeldung angesehen: 7 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 124 Seiten im Kern.
- **Wellen und Optik, Seite 4 „Linsen und optische Abbildung“** (`LINSEN_UND_OPTISCHE_ABBILDUNG`, `/wissen/physik/wellen-und-optik/linsen-und-optische-abbildung`; verwandtes Thema zur Optik): Sammel- und Zerstreuungslinse, Brennweite aus Form und Glas, Brechkraft, Bildkonstruktion mit Figur (Regler für die Gegenstandsweite; Parallel- und Mittelpunktsstrahl; reelles Bild rechts oder virtuelles Bild links mit gestrichelten Verlängerungen), Abbildungsgleichung, Abbildungsmaßstab, die vier Fälle, Auge und Fehlsichtigkeit, Lupe, Mikroskop, Fernrohr, Abbildungsfehler, Hohlspiegel. Links: Brechungsgesetz und Dispersion (Seite 3); „Beugung“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, Zahlen nachgerechnet (Kamera 51,3 mm und 46 mm; Projektor 5,1 m und 50-fach; Mikroskop 400-fach), Bildpunkt der Figur als Schnitt beider Strahlen in drei Stellungen nachgerechnet, Figur angesehen und nachgebessert (der Mittelpunktsstrahl lief bei der Lupe durch die Beschriftung; jetzt enden beide Strahlen darüber), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:54 (eine Anmeldung, abgemeldet 204): `LINSEN_UND_OPTISCHE_ABBILDUNG`, veröffentlicht,
  6 `equationGuids` (`01a22c4d-fbaa-7402-a0dd-5a5cd54623ae_de`), Platz 4. Von außen ohne Anmeldung angesehen: 6
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 125 Seiten im Kern.
- **Wellen und Optik, Seite 5 „Interferenz“** (`INTERFERENZ`, `/wissen/physik/wellen-und-optik/interferenz`): Kohärenz, Doppelspalt mit Gangunterschied, Bedingungen, Streifenabstand und Intensität, Figur (zwei Regler: Wellenlänge 400 bis 700 nm mit Farbname und Spaltabstand; Helligkeit auf dem Schirm), dünne Schichten mit Phasensprung (Seifenhaut, schwarze Haut), Entspiegelung, Michelson-Interferometer (Michelson und Morley, Gravitationswellen), Ausblick auf das Gitter und auf Materiewellen. Links: Gangunterschied und Amplitude der Summe (Seite 2), Huygens (Seite 1), Phasensprung (Seite 3), Postulate der Relativitätstheorie (6 Links auf 4 Seiten); „Beugung“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, Zahlen nachgerechnet (6,3 mm; 532 nm; 100 nm; 31,65 µm; mittlere Intensität = 2 I₀), Figur zweimal angesehen (die Beschriftung der Achse brach um; Figur nach rechts verbreitert), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 12:57 (eine Anmeldung, abgemeldet 204): `INTERFERENZ`, veröffentlicht, 7 `equationGuids`
  (`01a22c51-8556-769a-b72b-0e5ba5ef8fe4_de`), Platz 5. Von außen ohne Anmeldung angesehen: 7 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 126 Seiten im Kern.
- **Wellen und Optik, Seite 6 „Beugung“** (`BEUGUNG`, `/wissen/physik/wellen-und-optik/beugung`; Punkt „Beugung“ der Liste des Nutzers): Beugung als Interferenz vieler Elementarwellen, Einzelspalt (Minima durch paarweises Auslöschen, Helligkeitsverteilung, Breite des Hauptmaximums) mit Figur 1 (Regler für die Spaltbreite), Doppelspalt mit endlicher Spaltbreite, Gitter mit Figur 2 (Regler für die Zahl der Spalte: Hauptmaxima bleiben, werden schmaler; N − 2 Nebenmaxima), Auflösungsvermögen des Gitters, Rayleigh-Kriterium für Auge, Fernrohr und Mikroskop, Bragg-Bedingung für Kristalle, Poisson-Fleck. Links: Huygens (Seite 1), Bedingungen und Intensität am Doppelspalt (Seite 5), Vergrößerung (Seite 4), komplexe Zeiger (5 Links auf 4 Seiten). Geprüft: Formeln ohne Fehler; Zahlen nachgerechnet (Nebenmaxima 4,72 % und 1,65 % als Maxima der Kurve gesucht; 25 mm; 19,1° und 40,9°; höchstens 3 Ordnungen; Auge 2,2·10⁻⁴ rad; 1,4″ und 0,06″; Bragg 15,8°); für die Gitter-Formel der Figur Höchstwert N², Nullstellen und die Zahl der Nebenmaxima gezählt; beide Figuren angesehen (0,2 mm: Minimum bei 6,33 mm; N = 6: vier Nebenmaxima); gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 13:01 (eine Anmeldung, abgemeldet 204): `BEUGUNG`, veröffentlicht, 7 `equationGuids`
  (`01a22c54-ac2e-789f-bf5b-8b64796dee9a_de`), Platz 6. Von außen ohne Anmeldung angesehen: 7 Gleichungen, 2 von 2
  Figuren gezeichnet, keine Fehler; 127 Seiten im Kern.
- **Wellen und Optik, Seite 7 „Übungen: Wellen und Optik“** (`UEBUNGEN_WELLEN_UND_OPTIK`, `/wissen/physik/wellen-und-optik/uebungen-wellen-und-optik`, Art Übung): 24 selbst geschriebene Aufgaben mit Ansatz und Lösung zum Aufklappen in sechs Typen (Wellen 4, Überlagerung und stehende Wellen 4, Reflexion und Brechung 4, Linsen 4, Interferenz 3, Beugung 5); jeder Ansatz verweist auf die Gleichung der Theorieseite (34 Verweise), die sechs Theorieseiten sind oben verlinkt. Geprüft: Formeln ohne Fehler; jede Zahl jeder Lösung nachgerechnet (alle stimmen); gemessen bei 1300/1000/760: keine der 15 Zeilen verkleinert; ein Bild der Vorschau angesehen. - Seite auf dem Pi angelegt 13:05 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_WELLEN_UND_OPTIK`, veröffentlicht, 15
  `equationGuids` (`01a22c58-d854-718d-a440-44bb9677b846_de`), Platz 7, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 0 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 128 Seiten im Kern.
- **Kapitel 7 (Wellen und Optik) abgeschlossen, 13:07 bis 13:14.** `pi_seitenlinks.py --anwenden` 13:10: sieben Vorwärtsverweise auf vier Seiten sind jetzt Links (eine Anmeldung, abgemeldet 204, zurückgelesen und gleich: 4 von 4). Alle sieben Skripte neu laufen lassen und mit dem Pi verglichen: 7 von 7 gleich, 42 Links im Kapitel. Nachgezogen: `docu/konzept-wissensdatenbank.md` (Abschnitt 4a: Zeile „Beugung“ auf vorhanden; dabei zwei überholte Zeilen berichtigt, die noch „fehlt“ sagten, obwohl die Kapitel seit heute Morgen stehen: „Statistik“ und „Residuensatz“; Stand Kapitel 7, Kapitel 8 als Nächstes), `docu/blockcontent.md` (neuer Abschnitt „Was an den Seiten zu Wellen und Optik aufgefallen ist“, sechs Lehren), `docu/setup.md` (privat: ids der sieben Seiten), Regel-Datei `knowledge-base-module.md` (Stand 13:13). Stand auf dem Pi: 128 Seiten, 24 Übungsseiten. Nicht gesehen: Regler und Aufklapper auf dem Pi bedient, Klick auf einen Seitenlink auf dem Pi, Telefon, Chrome.
- **Vorgemerkt 13:14** (`vormerken.sh`): dieselben vier Dateien unter `docu/`; Treffer geheimer Werte in neuen Zeilen: 0; HEAD weiter `e131ab4`, nichts committet. Kein Code geändert, also kein Bau auf dem Pi.
- **Kapitel 8 (Quantenmechanik, Ergänzungen), Plan, 13:15.** Vorher die vier vorhandenen Seiten des Kapitels `PHYSIK/QUANTENMECHANIK` (id 51) vom Pi gelesen: „Schrödinger-Gleichung als Eigenwertgleichung“ (29 Gleichungen), „Schrödinger-Gleichung in Kugelkoordinaten“ (25), „Kugelflächenfunktionen“ (30; dort stehen schon die Eigenwerte von L² und L_z und die Bedeutung von ℓ und m), „Wasserstoffatom: Radialgleichung und Orbitale“ (30; Energien, Quantenzahlen, Orbitale). Das wird verlinkt, nicht wiederholt. Neue Seiten auf den Plätzen 5 bis 9: 5 „Drehimpuls und magnetisches Moment“ (Vektormodell, Bohrsches Magneton, Larmor-Präzession), 6 „Spin und Stern-Gerlach-Versuch“ (mit Pauli-Prinzip), 7 „Zeeman-Effekt“ (Punkt der Liste des Nutzers; normal und anomal, Landé-Faktor), 8 „Feinstruktur“ (Spin-Bahn-Kopplung, Gesamtdrehimpuls, Feinstrukturkonstante), 9 „Übungen: Drehimpuls, Spin und Zeeman-Effekt“. Kein neues Kapitel in der Gliederung nötig.
- **Quantenmechanik, Seite 5 „Drehimpuls und magnetisches Moment“** (`DREHIMPULS_UND_MAGNETISCHES_MOMENT`, `/wissen/physik/quantenmechanik/drehimpuls-und-magnetisches-moment`): Quantelung von Betrag und Richtung, Figur „Vektormodell“ (zwei Regler: ℓ und m; Pfeil auf dem Halbkreis, erlaubte Höhen gestrichelt, Winkel zur Achse), Vertauschungsrelationen, magnetisches Moment aus dem Kreisstrom, Bohrsches Magneton, Energie im Feld, Larmor-Präzession, Kraft im inhomogenen Feld. Nichts doppelt: Eigenwerte von L² und L_z („Kugelflächenfunktionen“), Quantenzahlen („Wasserstoffatom“), L = r × p und Kreisel („Drehbewegung“), magnetisches Moment der Leiterschleife sind Links (6 Links auf 5 Seiten); „Zeeman-Effekt“ und „Spin und Stern-Gerlach-Versuch“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler, Zahlen nachgerechnet (9,274·10⁻²⁴ J/T; 5,79·10⁻⁵ eV/T; 14 GHz; ħ·ω_L = μ_B·B; Winkel 45°/90°/135° und 35,3°), dabei eine Vergleichszahl berichtigt („rund 35 000-mal“ statt „zehntausendmal“), Figur angesehen (ℓ = 2, m = 2: 2,45 ħ, 35,26°), gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 13:17 (eine Anmeldung, abgemeldet 204): `DREHIMPULS_UND_MAGNETISCHES_MOMENT`,
  veröffentlicht, 9 `equationGuids` (`01a22c63-d4f5-780d-a693-e5151716ffee_de`), Platz 5. Von außen ohne Anmeldung
  angesehen: 9 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 129 Seiten im Kern.
- **Quantenmechanik, Seite 6 „Spin und Stern-Gerlach-Versuch“** (`SPIN_UND_STERN_GERLACH_VERSUCH`, `/wissen/physik/quantenmechanik/spin-und-stern-gerlach-versuch`): der Versuch mit Erwartung und Ergebnis, Figur (Regler für die Feldänderung; zwei Bahnen durch den Magneten bis zum Schirm, daneben grau, was ohne Quantelung zu erwarten wäre), Spin 1/2, magnetisches Moment mit g ≈ 2, Spinoren und Pauli-Matrizen, hintereinandergeschaltete Messungen mit cos²(θ/2), Pauli-Prinzip und Schalenaufbau, Anwendungen. Links: Kraft im inhomogenen Feld, Quantelung und Vertauschungsrelationen (Seite 5), Quantenzahlen („Wasserstoffatom“), „Eigenwerte und Eigenvektoren“ (5 Links auf 3 Seiten); „Feinstruktur“ und „Zeeman-Effekt“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler; Zahlen nachgerechnet (9,3·10⁻²¹ N; 0,26 mm und 1,3 mm; 54,7°; 64 MHz); Pauli-Matrizen nachgerechnet (Spur 0, Determinante −1, also Eigenwerte ±1; Vertauschungsrelation; Eigenvektor von σ_x); Figur angesehen (1500 T/m: ±1,94 mm); gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 13:21 (eine Anmeldung, abgemeldet 204): `SPIN_UND_STERN_GERLACH_VERSUCH`,
  veröffentlicht, 6 `equationGuids` (`01a22c66-d074-76c4-bb42-911d3afbc2dc_de`), Platz 6. Von außen ohne Anmeldung
  angesehen: 6 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 130 Seiten im Kern.
- **Reihenfolge geändert:** „Feinstruktur“ kommt vor den „Zeeman-Effekt“ (Platz 7 statt 8), weil dort der Gesamtdrehimpuls mit j und m_j eingeführt wird, den der anomale Zeeman-Effekt braucht.
- **Quantenmechanik, Seite 7 „Feinstruktur“** (`FEINSTRUKTUR`, `/wissen/physik/quantenmechanik/feinstruktur`): Spin-Bahn-Kopplung (Magnetfeld im Ruhesystem des Elektrons), Gesamtdrehimpuls mit j = ℓ ± 1/2 und m_j, Wert von L·S in beiden Fällen, die gelbe Natriumlinie mit Niveauschema (Figur ohne Regler: Dublett 3p, Übergänge D₁ und D₂), Feinstrukturformel des Wasserstoffs, Feinstrukturkonstante, Lamb-Verschiebung, Hyperfeinstruktur (21-cm-Linie, Atomuhr). Links: Energien des Wasserstoffs, Transformation der Felder („Feldtheorie: der Feldstärketensor“), magnetisches Moment des Spins, Quantelung des Drehimpulses, Auflösungsvermögen des Gitters („Beugung“) (5 Links auf 5 Seiten). Geprüft: Formeln ohne Fehler; Zahlen nachgerechnet (1/137; n = 2: 4,5·10⁻⁵ eV = 11 GHz, auch als Differenz aus der Feinstrukturformel; 0,016 nm; Natrium 2,1 meV; 5,9·10⁻⁶ eV und 21 cm; L·S und Zahl der Zustände für ℓ = 1, 2, 3); eine lange Formelzeile mit dem Wort „oder“ geteilt (das Wort in den Satz); Figur zweimal angesehen (zwei Beschriftungen überdeckten sich mit Linien und sind versetzt); gemessen bei 1300/1000/760: keine Zeile verkleinert. - Seite auf dem Pi angelegt 13:24 (eine Anmeldung, abgemeldet 204): `FEINSTRUKTUR`, veröffentlicht, 7
  `equationGuids` (`01a22c6a-3203-726d-8108-cfdfdc1d140c_de`), Platz 7. Von außen ohne Anmeldung angesehen: 7
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 131 Seiten im Kern.
- **Quantenmechanik, Seite 8 „Zeeman-Effekt“** (`ZEEMAN_EFFEKT`, `/wissen/physik/quantenmechanik/zeeman-effekt`; Punkt „Zeeman-Effekt“ der Liste des Nutzers): Auffächerung der Niveaus, Auswahlregel, Lorentz-Triplett mit Figur (Regler für das Feld; fünf und drei Stufen, neun Übergänge in drei Farben, darunter das Spektrum mit drei Linien), Verschiebung als Frequenz und Wellenlänge, Polarisation längs und quer zum Feld, anomaler Effekt mit Landé-Faktor, Natriumlinien (vier und sechs Linien), Paschen-Back-Effekt, Anwendungen (Sonnenflecken, Magnetresonanz). Links: Energie im Feld und Larmor-Frequenz (Seite 5), magnetisches Moment des Spins (Seite 6), Gesamtdrehimpuls (Seite 7), Auflösungsvermögen („Beugung“), Polarisation (6 Links auf 5 Seiten). Geprüft: Formeln ohne Fehler; Zahlen nachgerechnet (58 µeV/T; 14,0 GHz/T; 0,019 nm; Auflösung 33 000; 28 GHz/T; 36 T); Landé-Faktoren und die Aufspaltungsbilder mit Brüchen ausgezählt (D₁: 4 Übergänge bei ±2/3, ±4/3; D₂: 6 bei ±1/3, ±1, ±5/3; ohne Spin 9 Übergänge und 3 Energien); Figur angesehen (1,5 T: 86,82 µeV, 21 GHz).
- **Fehler von mir bei dieser Seite, 13:28:** Ich habe Messen und Anlegen in einem Befehl mit `&&` verkettet. Die Messung meldete bei 760 Pixeln Zeile (5) auf 0,91 verkleinert (Formel für den Landé-Faktor), das Anlegen lief trotzdem. Die Seite stand so etwa eine Minute auf dem Pi. Behoben 13:29: Formel in der kürzeren, gleichwertigen Form (g = 3/2 + …, an vier Fällen nachgerechnet), neu gemessen bei 1300/1000/760 (keine Zeile verkleinert), Inhalt auf dem Pi ersetzt (`pi_pflege.py`: 200, abgemeldet 204), von außen zurückgelesen: Pi = lokale Datei, neue Formel da, alte weg. Seite angelegt 13:28 (201, abgemeldet 204), id `01a22c6d-2933-7b8c-a577-f1042b8350b3_de`, Platz 8, 6 `equationGuids`; 132 Seiten im Kern.
- **Sperre eingebaut, 13:30, damit das nicht wieder vorkommt:** `fit_alle.py` hält das Ergebnis jeder Messung je Adresse in `pi/messung.json` fest; `anlegen.sh` bricht vor der Anmeldung ab, wenn es für die Adresse keine Messung gibt, wenn die Seiten-Datei jünger ist als die Messung, wenn 760 Pixel nicht gemessen wurden, wenn keine Zeilen gefunden wurden oder wenn eine Zeile verkleinert war. Ausprobiert: „GESPERRT: Für … gibt es keine Messung.“ Werkzeuge in die dauerhafte Kopie gespiegelt.
- **Quantenmechanik, Seite 9 „Übungen: Drehimpuls, Spin und Zeeman-Effekt“** (`UEBUNGEN_DREHIMPULS_SPIN_UND_ZEEMAN_EFFEKT`, `/wissen/physik/quantenmechanik/uebungen-drehimpuls-spin-und-zeeman-effekt`, Art Übung): 17 selbst geschriebene Aufgaben mit Ansatz und Lösung zum Aufklappen in vier Typen (Drehimpuls und magnetisches Moment 4, Spin 5, Feinstruktur 3, Zeeman-Effekt 5); jeder Ansatz verweist auf die Gleichung der Theorieseite (25 Verweise). Geprüft: Formeln ohne Fehler; jede Zahl jeder Lösung nachgerechnet (alle stimmen; Landé-Faktoren und L·S mit Brüchen, Eigenvektoren von σ_y durch Einsetzen); getrennt gemessen: bei 760 waren zwei Zeilen verkleinert ((6) auf 0,96, (11) auf 0,87) → drei Werte untereinander gesetzt und die Einheit nur einmal geschrieben, danach bei 1300/1000/760 keine der 11 Zeilen verkleinert; ein Bild der Vorschau angesehen; erst dann angelegt (die neue Sperre hat die Messung geprüft). - Seite auf dem Pi angelegt 13:36 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_DREHIMPULS_SPIN_UND_ZEEMAN_EFFEKT`,
  veröffentlicht, 11 `equationGuids` (`01a22c75-01ec-7ca0-a4b9-6cfff1babfeb_de`), Platz 9, Art `EXERCISE`. Von außen
  ohne Anmeldung angesehen: 0 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 133 Seiten im Kern.
- **Kapitel 8 (Quantenmechanik, Ergänzungen) abgeschlossen, 13:41 bis 13:47.** Auf „Magnetfeld und Lorentzkraft“ stand „es beschreibt auch den Magnetismus der Atome“ ohne Link; jetzt mit „(Seite „Drehimpuls und magnetisches Moment“)“ als Link (Pi und Skript). `pi_seitenlinks.py` liest die Seiten jetzt mit sechs Verbindungen gleichzeitig (Probelauf 38 s statt über 200 s). `--anwenden` 13:44: fünf Verweise auf drei Seiten sind jetzt Links (eine Anmeldung, abgemeldet 204, zurückgelesen und gleich: 3 von 3); zweiter Probelauf: 0. Der Vergleich mit den lokalen Skripten brach beim ersten Mal an einer Zeitüberschreitung der Leitung ab (nur lesend); daraus ist das Werkzeug `pi_vergleich.py` mit Wiederholung geworden: 6 von 6 gleich (die fünf neuen Seiten und „Magnetfeld und Lorentzkraft“). Nachgezogen: `docu/konzept-wissensdatenbank.md` (Abschnitt 4a: Zeile „Zeeman-Effekt“ auf vorhanden, Stand Kapitel 8, Kapitel 9 als Nächstes), `docu/blockcontent.md` (neuer Abschnitt mit fünf Lehren, darunter die Sperre), `docu/setup.md` (privat: ids der fünf Seiten), Regel-Datei `knowledge-base-module.md` (Stand 13:45, Werkzeuge). Stand auf dem Pi: 133 Seiten, 25 Übungsseiten. Nicht gesehen: Regler und Aufklapper auf dem Pi bedient, Klick auf einen Seitenlink auf dem Pi, Telefon, Chrome.
- **Vorgemerkt 13:46** (`vormerken.sh`): dieselben vier Dateien unter `docu/`; Treffer geheimer Werte in neuen Zeilen: 0; HEAD weiter `e131ab4`, nichts committet. Kein Code geändert, also kein Bau auf dem Pi.
- **Kapitel 9 (Festkörperphysik), Plan, 13:47** (Punkt „gesamte Festkörperphysik“ der Liste des Nutzers). Vorher angesehen: Gliederung von Physik (sieben Kapitel, keines dazu) und die Seitenliste (nichts zu Kristallen, Phononen, Bändern). Schon vorhanden und deshalb nur verlinkt: Bragg-Bedingung („Beugung“), Pauli-Prinzip und Spin („Spin und Stern-Gerlach-Versuch“), magnetisches Moment und Bohrsches Magneton, Teilchen im Potentialtopf („Schrödinger-Gleichung als Eigenwertgleichung“), gekoppelte Schwingungen („Schwingungen“), Gruppengeschwindigkeit („Überlagerung und stehende Wellen“), Leitfähigkeit und Driftgeschwindigkeit („Strom, Widerstand und Leistung“), Hall-Effekt („Magnetfeld und Lorentzkraft“), Verteilungen („Statistik“ in Mathe). Neues Kapitel `PHYSIK/FESTKOERPERPHYSIK` (hinten angehängt, Platz 8), ohne Unterkapitel. Seiten: 1 „Kristallstruktur“, 2 „Reziprokes Gitter und Beugung an Kristallen“, 3 „Bindung in Festkörpern“, 4 „Gitterschwingungen und Phononen“, 5 „Wärmekapazität fester Körper“ (Einstein, Debye), 6 „Freies Elektronengas“ (Drude, Fermi-Energie), 7 „Bändermodell“, 8 „Halbleiter“ (Dotierung, pn-Übergang), 9 „Magnetismus der Festkörper“, 10 „Supraleitung“, 11 „Übungen: Festkörperphysik“.
- **Kapitel `PHYSIK/FESTKOERPERPHYSIK` angelegt 13:47** (id 64, Platz 8 in Physik, 201, abgemeldet 204).
- **Festkörperphysik, Seite 1 „Kristallstruktur“** (`KRISTALLSTRUKTUR`, `/wissen/physik/festkoerperphysik/kristallstruktur`): Gitter und Basis, Elementarzelle, die drei kubischen Gitter mit drehbarer Figur (Regler mit drei Stellungen: einfach kubisch, raumzentriert, flächenzentriert; zusätzliche Atome rot), Koordinationszahl und Raumerfüllung, hexagonal dichteste Packung, Dichte aus der Struktur (Kupfer, Eisen), Kochsalz, Cäsiumchlorid, Diamant, Millersche Indizes und Netzebenenabstand, Baufehler (Leerstellen, Versetzungen, Korngrenzen). Link: Bragg-Bedingung („Beugung“); „Halbleiter“ mit künftigem Titel genannt. Geprüft: Formeln ohne Fehler; Zahlen nachgerechnet (52/68/74 %, Diamant 34 %; Kupfer 8,94 und Eisen 7,88 g/cm³; 209 pm; Leerstellen 9·10⁻⁶ bei 1000 K); Figur in drei Stellungen angesehen (die roten Atome verschwinden, wenn sie nicht zur gewählten Zelle gehören); Wörter aus einer Formel in den Satz genommen; getrennt gemessen bei 1300/1000/760: keine Zeile verkleinert; dann angelegt (Sperre hat geprüft). - Seite auf dem Pi angelegt 13:50 (eine Anmeldung, abgemeldet 204): `KRISTALLSTRUKTUR`, veröffentlicht, 5
  `equationGuids` (`01a22c81-ebc2-72da-b758-cfc7b1029cad_de`), Platz 1. Von außen ohne Anmeldung angesehen: 5
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 134 Seiten im Kern.
- Festkörperphysik, Seite 2 „Reziprokes Gitter und Beugung an Kristallen“ (`seite_fk_reziprok.py`): 9 Gleichungen
  (r1 bis r4, l1 Laue, l2, z1 Brillouin-Zone, s1 Strukturfaktor, s2), eine Figur mit Regler in drei Stellungen
  (welche Reflexe bei einfach kubisch, raumzentriert, flächenzentriert erscheinen; alle drei angesehen). Bragg nicht
  noch einmal hergeleitet, sondern Link auf „Beugung“; dazu Links auf „Kristallstruktur“, „Interferenz“,
  „Polarform und Euler-Formel“. Nachgerechnet: a·b = 2π δ, reziprok zu flächenzentriert ist raumzentriert,
  Auslöschungsregeln aus dem Strukturfaktor (raumzentriert 2, 4, 6, 8, 10, 12; flächenzentriert 3, 4, 8, 11, 12),
  Neutron 0,18 nm, Kupfer 208,7/180,8/127,8 pm und 21,7°/25,2°/37,1° (im Entwurf stand 25,3°, berichtigt).
  Erster Entwurf der Figur hatte einen Schreibfehler im Code (zeichnete nicht), neu aufgebaut. Getrennt gemessen
  13:58 bei 1300/1000/760: nichts verkleinert; Bild bei 760 angesehen.
- Seite auf dem Pi angelegt 13:59 (eine Anmeldung, abgemeldet 204): `REZIPROKES_GITTER_UND_BEUGUNG`, veröffentlicht,
  9 `equationGuids` (`01a22c89-9edd-7568-9145-bf17ab14c678_de`), Platz 2. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 135 Seiten im Kern.
- Vorwärtsverweise auf dieser Seite, noch ohne Link: „Bändermodell“, „Gitterschwingungen und Phononen“.
- Festkörperphysik, Seite 3 „Bindung in Festkörpern“ (`seite_fk_bindung.py`): 6 Gleichungen (b1 Lennard-Jones, b2
  Minimum, b3 Feder-Näherung, i1, i2 Ionenkristall, i3 Madelung-Konstante der Kette), eine Figur mit Regler
  (Paarpotential, Abstoßung und Anziehung einzeln, zwei Atome mit Kraftpfeil; angesehen bei 0,93, 1 und 1,3 r₀).
  Fünf Bindungsarten mit Energien und Eigenschaften, Kochsalz und festes Argon als Beispiele. Links auf „Spin und
  Stern-Gerlach-Versuch“, „Arbeit, Energie und Leistung“, „Taylor-Polynom“, „Taylorreihe“, „Schwingungen“,
  „Kristallstruktur“, „Ladung, elektrisches Feld und Potential“, „Wasserstoffatom“. Nachgerechnet: r₀ = 1,12 σ,
  U'' = 72 ε/r₀², Argon 382 pm, 0,82 N/m, 1,09 σ = 371 pm, 8,6 ε (im Entwurf stand 0,089 eV, richtig 0,090 eV),
  Kochsalz 1,53/5,11/7,8 eV, 2 ln 2 = 1,39, Tetraederwinkel 109,5°. Achsenname lief rechts aus der Figur (Figur
  verbreitert). Erste Messung 14:04: Zeile (6) bei 760 auf 0,81 verkleinert, NICHT hochgeladen; Reihe auf zwei
  Zeilen gesetzt, zweite Messung 14:06 bei 1300/1000/760: nichts verkleinert; Bild bei 760 angesehen.
- Seite auf dem Pi angelegt 14:07 (eine Anmeldung, abgemeldet 204): `BINDUNG_IN_FESTKOERPERN`, veröffentlicht, 6
  `equationGuids` (`01a22c91-3354-76d5-a66f-ea3c19fed787_de`), Platz 3. Von außen ohne Anmeldung angesehen: 6
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 136 Seiten im Kern.
- Vorwärtsverweise auf dieser Seite, noch ohne Link: „Gitterschwingungen und Phononen“, „Halbleiter“, „Freies
  Elektronengas“.
- Festkörperphysik, Seite 4 „Gitterschwingungen und Phononen“ (`seite_fk_phononen.py`): 12 Gleichungen (k1
  Bewegungsgleichung, k2 Ansatz, k2a im Rechenweg, k3 Dispersionsrelation, k4 Schallgeschwindigkeit, k5
  Gruppengeschwindigkeit, z1, z2 zwei Atomsorten, p1, p2 Phononen, m1 Neutronen, w1 Wärmeleitung), zwei Figuren:
  Kette mit Reglern für Wellenzahl und Zeit (Punkt auf der Kurve, Atome darunter; bei q = π/a stehende Welle),
  zwei Zweige mit Regler für das Massenverhältnis (Lücke grau). Angesehen in drei Stellungen. Wellenzahl der
  Gitterschwingung heißt hier q. Links auf „Bindung in Festkörpern“, „Schwingungen“, „Polarform und
  Euler-Formel“, „Überlagerung und stehende Wellen“, „Reziprokes Gitter und Beugung an Kristallen“ (zweimal).
  Nachgerechnet durch Einsetzen der Welle in die Bewegungsgleichungen (eine und zwei Atomsorten, Determinante
  null), Werte am Zonenrand, Kupfer 3,7·10¹³ s⁻¹, 5,9 THz, 24 meV, 36 N/m. Legende der zweiten Figur brach um,
  gekürzt. Getrennt gemessen 14:11 bei 1300/1000/760: nichts verkleinert; Bild bei 1300 angesehen. Von außen 11
  Gleichungen sichtbar, die zwölfte steht im zugeklappten Rechenweg.
- Seite auf dem Pi angelegt 14:12 (eine Anmeldung, abgemeldet 204): `GITTERSCHWINGUNGEN_UND_PHONONEN`,
  veröffentlicht, 12 `equationGuids` (`01a22c96-2354-7d95-b404-c378ca7e6343_de`), Platz 4. Von außen ohne Anmeldung
  angesehen: 11 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 137 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Wärmekapazität fester Körper“.
- Festkörperphysik, Seite 5 „Wärmekapazität fester Körper“ (`seite_fk_waerme.py`): 10 Gleichungen (c1, d1
  Dulong-Petit, e1, e2 Einstein, y1 Zustandsdichte, y1a im Rechenweg, y2 Debye-Frequenz und -Temperatur, y3, y4
  T³-Gesetz, m1 Metalle), eine Figur mit Regler (Debye als Linienzug aus 80 berechneten Stücken, Einstein als
  Funktion, klassischer Wert, vier Stoffe bei 300 K; angesehen). Links zweimal auf „Gitterschwingungen und
  Phononen“. Nachgerechnet: 3R = 24,9; Integral 4π⁴/15; Debye(1) = 0,952, Debye(0,5) = 0,825; Einstein-Formel als
  Ableitung der Energie; Zahl der Schwingungen bis ω_D ist 3N; Kupfer 2610 m/s, 4,5·10¹³ s⁻¹, 342 K; bei 20 K
  0,39 J/(mol K) = 1,5 %; Elektronen überwiegen unter 3,8 K. Messwerte im Entwurf berichtigt (Blei 26,7,
  Silizium 19,8) und der Hinweis ergänzt, dass bei festem Druck gemessen wird. Erste Messung 14:15: Zeile (8)
  bei 760 auf 0,91 verkleinert, NICHT hochgeladen; Integral auf eine zweite Zeile gesetzt, zweite Messung 14:17
  bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 14:18 (eine Anmeldung, abgemeldet 204): `WAERMEKAPAZITAET_FESTER_KOERPER`,
  veröffentlicht, 10 `equationGuids` (`01a22c9b-1547-7a9f-975e-f3ccf0966288_de`), Platz 5. Von außen ohne Anmeldung
  angesehen: 9 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 138 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Freies Elektronengas“.
- Festkörperphysik, Seite 6 „Freies Elektronengas“ (`seite_fk_elektronengas.py`): 12 Gleichungen (d1, d2 Drude,
  f1 Fermi-Wellenzahl, f1a im Rechenweg, f2 Fermi-Energie, f3, z1, z2 Zustandsdichte, v1 Fermi-Verteilung, c1
  Wärmekapazität der Elektronen, r1 Restwiderstand, w1 Wiedemann-Franz), eine Figur mit Regler (Fermi-Verteilung,
  Regler ab 0,004 Fermi-Temperaturen = Kupfer bei Zimmertemperatur; angesehen). Driftgeschwindigkeit, Ohmsches
  Gesetz, Hall-Effekt, Pauli-Prinzip nicht noch einmal geschrieben, sondern Links auf „Strom, Widerstand und
  Leistung“ (zweimal), „Magnetfeld und Lorentzkraft“, „Spin und Stern-Gerlach-Versuch“; dazu „Bindung in
  Festkörpern“, „Gitterschwingungen und Phononen“, „Wärmekapazität fester Körper“. Nachgerechnet für Kupfer:
  τ = 2,5·10⁻¹⁴ s, k_F = 1,36·10¹⁰ m⁻¹, E_F = 7,0 eV, v_F = 1,57·10⁶ m/s, T_F = 81 700 K, ℓ = 39 nm (153
  Abstände), γ = 0,50 mJ/(mol K²), 0,15 J/(mol K); Natrium 3,2 eV, Aluminium 11,7 eV; L = 2,44·10⁻⁸, Kupfer
  2,30·10⁻⁸; Wiedemann-Franz aus den Formeln der Seite hergeleitet (Verhältnis 1). Im Entwurf stand „hundertmal
  weniger“, richtig ist ein Faktor 61 (jetzt „weniger als ein Fünfzigstel“). Getrennt gemessen 14:21 bei
  1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 14:22 (eine Anmeldung, abgemeldet 204): `FREIES_ELEKTRONENGAS`, veröffentlicht, 12
  `equationGuids` (`01a22c9f-2038-79c2-9da1-d00e78f42490_de`), Platz 6. Von außen ohne Anmeldung angesehen: 11
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 139 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Bändermodell“ (zweimal).
- Festkörperphysik, Seite 7 „Bändermodell“ (`seite_fk_baender.py`): 6 Gleichungen (b1 Bloch, g1 stehende Wellen,
  g2 Lücke, g3 Modell mit zwei Wellen auf zwei Zeilen, m1 Geschwindigkeit und Kraft, m2 effektive Masse), zwei
  Figuren: Energie über der Wellenzahl mit Regler für die Stärke des Potentials (Lücke grau, effektive Massen
  als Zahl), feste Skizze der Besetzung bei Metall, Halbleiter, Isolator. Beide angesehen. Links auf „Freies
  Elektronengas“, „Schrödinger-Gleichung als Eigenwertgleichung“, „Reziprokes Gitter und Beugung an Kristallen“,
  „Schwingungen“, „Überlagerung und stehende Wellen“, „Magnetfeld und Lorentzkraft“. Nachgerechnet: Formel g3
  gegen Spur und Determinante der 2×2-Matrix, Lücke 2 V, effektive Massen aus der Krümmung (bei V = 0,3: 0,13 und
  −0,18), E₁ = 4,2 eV bei 0,3 nm. Nach der ersten Messung (14:25, sauber) die einzeln nummerierte Zeile „2 N“ in
  den Satz gesetzt; zweite Messung 14:27 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 14:27 (eine Anmeldung, abgemeldet 204): `BAENDERMODELL`, veröffentlicht, 6
  `equationGuids` (`01a22ca3-b212-79d2-98b7-f4fdde4f6061_de`), Platz 7. Von außen ohne Anmeldung angesehen: 6
  Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 140 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Halbleiter“.
- Festkörperphysik, Seite 8 „Halbleiter“ (`seite_fk_halbleiter.py`): 10 Gleichungen (e1 Dichten von Elektronen
  und Löchern auf zwei Zeilen, e2 effektive Zustandsdichte, e3 Massenwirkungsgesetz, e4 Eigenleitung, l1
  Leitfähigkeit und Beweglichkeit, d1 Donator, j1 Diffusionsspannung, j2 Kennlinie, j3 Sperrschichtbreite, o1
  Grenzwellenlänge), eine Figur mit Regler für die Spannung (links Bandkanten des p-n-Übergangs mit
  Fermi-Niveaus, rechts Kennlinie mit Punkt; angesehen ohne Spannung, bei 0,5 V und bei −0,4 V). Links auf
  „Bändermodell“, „Freies Elektronengas“ (zweimal), „Strom, Widerstand und Leistung“, „Bindung in Festkörpern“,
  „Wasserstoffatom“, „Magnetfeld und Lorentzkraft“, „Kondensator“. Nachgerechnet: 2,5·10¹⁹ cm⁻³; n_i =
  1,08·10¹⁰ cm⁻³ (im Text „rund 10¹⁰“); Verdopplung alle 9,2 K; 3·10⁻⁴ S/m; Donator 0,026 eV und 2,4 nm;
  dotiert 220 S/m, p = 10⁴ cm⁻³, Fermi-Niveau 0,21 eV unter der Kante; U_D = 0,71 V; 60 mV je Dekade; Sperrschicht
  0,43 µm; 1107, 873, 365 nm. In der Figur stand „251,35 µA“, jetzt ganze Zahlen ab 10. Erste Messung 14:32:
  Zeile (9) bei 760 auf 0,95 verkleinert, NICHT hochgeladen; Formel mit Abkürzung 1/N gekürzt, zweite Messung
  14:33 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 14:34 (eine Anmeldung, abgemeldet 204): `HALBLEITER`, veröffentlicht, 10 `equationGuids`
  (`01a22ca9-a722-7485-ab79-fab69b09de38_de`), Platz 8. Von außen ohne Anmeldung angesehen: 10 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 141 Seiten im Kern.
- Festkörperphysik, Seite 9 „Magnetismus der Festkörper“ (`seite_fk_magnetismus.py`): 10 Gleichungen (g1, g2
  Magnetisierung und Suszeptibilität, d1 Diamagnetismus, p1, p2 Curie-Gesetz, p3 Pauli-Paramagnetismus, f1
  Austausch, f2 Molekularfeld, f3, f4 Curie-Weiss), zwei Figuren: zeichnerische Lösung der
  Molekularfeld-Gleichung mit Regler für die Temperatur (rechts die spontane Magnetisierung über T als
  Linienzug), Hystereseschleife mit Regler für das Koerzitivfeld. Beide angesehen. Bohrsches Magneton,
  Zeeman-Energien, Landé-Faktor, Induktionsgesetz und Zustandsdichte nicht noch einmal geschrieben, sondern
  Links auf „Drehimpuls und magnetisches Moment“ (zweimal), „Zeeman-Effekt“ (zweimal), „Induktion und Spule“
  (zweimal), „Freies Elektronengas“, „Magnetfeld und Lorentzkraft“, „Spin und Stern-Gerlach-Versuch“.
  Nachgerechnet: μ_B·B/(k_B·T) = 0,002 bei Zimmertemperatur, 0,67 bei 1 K (59 %); Curie-Konstante für Spin 1/2
  aus der tanh-Formel; Natrium 8·10⁻⁶; Dipol-Energie 0,04 K; Molekularfeld Eisen 1553 T; Eisen 2,2 T;
  m(0,6) = 0,91; Curie-Weiss aus dem Molekularfeld. Getrennt gemessen 14:38 bei 1300/1000/760: nichts
  verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 14:39 (eine Anmeldung, abgemeldet 204): `MAGNETISMUS_DER_FESTKOERPER`, veröffentlicht,
  10 `equationGuids` (`01a22cae-4a41-7034-becd-8bdbe95d3ef4_de`), Platz 9. Von außen ohne Anmeldung angesehen: 10
  Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 142 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Supraleitung“. Auf „Magnetfeld und Lorentzkraft“ steht
  ein Absatz über Stoffe im Magnetfeld ohne Link auf diese Seite; beim Kapitelabschluss nachziehen.
- Festkörperphysik, Seite 10 „Supraleitung“ (`seite_fk_supraleitung.py`): 10 Gleichungen (l1, l2
  London-Gleichungen, l2a im Rechenweg, l3 Eindringtiefe, c1 kritisches Feld, b1 Energielücke, b2, b3
  Isotopeneffekt, q1 Flussquant, j1 Josephson-Frequenz), eine Figur mit zwei Reglern (Zustandsdiagramm von Blei,
  Punkt aus Temperatur und Feld, Text sagt supraleitend oder normalleitend; angesehen). Links auf „Magnetismus
  der Festkörper“, „Induktion und Spule“, „Freies Elektronengas“, „Die Maxwell-Gleichungen“,
  „Gitterschwingungen und Phononen“, „Spin und Stern-Gerlach-Versuch“, „Wärmekapazität fester Körper“.
  Nachgerechnet: Eindringtiefe 53 nm, Flussquant 2,07·10⁻¹⁵ V s, 483,6 GHz je mV, Aluminium 0,36 meV und
  87 GHz, Blei 52,9 mT bei 4,2 K, Isotopeneffekt Quecksilber 4,146 K. Im Entwurf stand „zehntausendmal weniger
  als die Fermi-Energie“, richtig ist ein Faktor 32 600 (jetzt „rund dreißigtausendmal“). Getrennt gemessen
  14:43 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 14:43 (eine Anmeldung, abgemeldet 204): `SUPRALEITUNG`, veröffentlicht, 10
  `equationGuids` (`01a22cb2-0318-7350-9e7c-a9b4373d6a2f_de`), Platz 10. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 143 Seiten im Kern.
- Festkörperphysik, Seite 11 „Übungen: Festkörperphysik“ (`seite_ueb_festkoerper.py`, `UEBUNGEN_FESTKOERPERPHYSIK`,
  `/wissen/physik/festkoerperphysik/uebungen-festkoerperphysik`, Art Übung): 37 selbst geschriebene Aufgaben mit
  Ansatz und Lösung zum Aufklappen in sechs Typen (Kristallstruktur und Beugung 6, Bindung 3, Gitterschwingungen
  und Wärmekapazität 8, Elektronen in Metallen 5, Bänder und Halbleiter 8, Magnetismus und Supraleitung 7); 23
  Gleichungen in den Lösungen; jeder Ansatz verweist mit Link auf die Seite des Kapitels (40 Links). Alle Zahlen
  vorab in einem Zug ausgerechnet und in die Lösungen übernommen. Im Entwurf verwies Aufgabe 19 auf „Aufgabe 23“
  statt 18 (berichtigt). Erste Messung 14:52: Zeile (4) bei 760 auf 0,83 verkleinert, NICHT hochgeladen;
  Strukturfaktor auf zwei Zeilen, zweite Messung 14:53 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- **Beim Anlegen um 14:54 fiel die Namensauflösung aus** (`Temporary failure in name resolution` mitten in der
  Anmeldung). Das Werkzeug meldete „Anlegen nicht bestätigt, Abmelden nicht bestätigt“, weil es nur die letzten
  vier Zeilen der Ausgabe aufhob und dort die Fehlermeldung stand. Geprüft statt angenommen: (1) Seite steht im
  Kern, Platz 11, Art `EXERCISE`, 23 `equationGuids`, id `01a22cbb-d9c2-719d-84ee-821c6b24be78_de`; von außen
  angesehen ohne Fehler; Inhalt auf dem Pi gleich dem lokalen Stand (`pi_vergleich.py`: gleich, 40 Links); 144
  Seiten im Kern, 26 Übungsseiten. (2) Abmelden: auf dem Pi nur gelesen (Skript per `scp`, als Docker-Benutzer
  `psql`, ohne Token, Skript wieder gelöscht): von der Anmeldung um 14:54 lebt keine Sitzung; das Abmelden hat
  also geklappt. Lebende Sitzungen des Kontos um 14:58: Platz 2 (Beginn 24.11. 10:40, zuletzt erneuert 14:50, die
  des Nutzers) und Platz 3 (Beginn 29.11. 16:17, nie erneuert; woher, ist nicht belegt). Nichts geändert.
- Werkzeuge danach fester gemacht: `pi_session.py` versucht einen Aufruf bis zu fünfmal neu, wenn (und nur wenn)
  die Namensauflösung ausfällt, denn dann ist nichts abgeschickt worden; `anlegen.sh` hebt die ganze Ausgabe auf
  (`pi/pflege.txt`) und liest die Bestätigungen aus allen Zeilen. Syntax geprüft, Werkzeuge gespiegelt.
- **Kapitel 9 (Festkörperphysik) abgeschlossen, 14:59 bis 15:06.** Vier lose Sätze auf älteren Seiten von Hand
  benannt (Liste `BY_HAND` und die lokalen Skripte): „Strom, Widerstand und Leistung“ (Halbleiter, Supraleitung),
  „Magnetfeld und Lorentzkraft“ (Hall-Sonden → „Halbleiter“, Dauermagnet → „Magnetismus der Festkörper“).
  Probelauf: 16 neue Links auf 10 Seiten, keine Nennung ohne Seite. `--anwenden` 15:02: eine Anmeldung,
  abgemeldet 204, geändert 10, Fehler 0, zurückgelesen und gleich 10 von 10. Zweiter Probelauf: 0 neue Links.
  Alle 13 Skripte neu erzeugt und mit dem Pi verglichen (`pi_vergleich.py`): gleich 13 von 13, 126 Links, 144
  Seiten im Kern, 26 Übungsseiten.
- Doku nachgezogen: `konzept-wissensdatenbank.md` Abschnitt 4a (Zeile „Gesamte Festkörperphysik“ vorhanden, Stand
  Kapitel 9, Kapitel 10 als Nächstes), `blockcontent.md` (neuer Abschnitt „Was an den Seiten zur Festkörperphysik
  aufgefallen ist“, zehn Punkte), `setup.md` (privat: ids der elf Seiten, die Lese-Abfrage der Sitzungen), Regel
  `knowledge-base-module` (Stand 15:02, Werkzeuge).
- Nicht gesehen: Regler und Aufklapper auf dem Pi bedient, ein Klick auf einen Seitenlink auf dem Pi, Telefon,
  Chrome. Für den Bericht an den Nutzer: Auf seinem Konto lebt neben seiner Sitzung (Platz 2) eine vom 29.11.
  16:17 ohne Erneuerung (Platz 3); woher sie stammt, ist nicht belegt.
- **Vorgemerkt 15:07** (`vormerken.sh`): dieselben vier Dateien unter `docu/`. Erster Lauf: 1 Treffer der Prüfung
  auf geheime Werte. Nachgesehen, ohne den Wert auszugeben: kein Kennwort, sondern der Name des Docker-Benutzers
  auf dem Pi in meiner neuen Protokollzeile; Zeile ohne den Namen gefasst, zweiter Lauf: 0 Treffer. HEAD weiter
  `e131ab4`, nichts committet. Kein Code geändert, also kein Bau auf dem Pi.
- **Kapitel 10 (Werkstoffkunde), Plan, 15:07** (Punkte „emodul biegung, das modul werkstoffkunde, torsion
  biegesteifigkeit“ der Liste des Nutzers). Vorher angesehen: Gliederung von Physik (acht Kapitel, keines dazu)
  und die Seitenliste (nichts zu Spannung und Dehnung, Biegung, Torsion, Gefüge, Zustandsdiagrammen). Schon
  vorhanden und deshalb nur verlinkt: Federkraft („Die Newtonschen Gesetze“), Trägheitsmoment und Drehmoment
  („Drehbewegung“), Drehpendel („Schwingungen“), Feder zwischen Atomen („Bindung in Festkörpern“), Gitter und
  Leerstellen („Kristallstruktur“). Als Kapitel in Physik, wie im Konzept festgehalten, solange der Nutzer keine
  eigene Rubrik will (Frage steht für den Schluss). Seiten (Titel genau so, damit Vorwärtsverweise zu Links
  werden): 1 „Spannung, Dehnung und Hookesches Gesetz“, 2 „Zugversuch und Werkstoffkennwerte“, 3 „Schub und
  Torsion“, 4 „Biegung: Spannungen im Balken“, 5 „Biegelinie und Biegesteifigkeit“, 6 „Knickung“, 7 „Aufbau und
  Gefüge der Metalle“, 8 „Legierungen und Zustandsdiagramme“, 9 „Eisen und Stahl“, 10 „Werkstoffprüfung: Härte,
  Zähigkeit, Ermüdung“, 11 „Kunststoffe, Keramik und Verbundwerkstoffe“, 12 „Korrosion“, 13 „Übungen:
  Werkstoffkunde“.
- **Kapitel `PHYSIK/WERKSTOFFKUNDE` angelegt 15:07** (id 65, 201, abgemeldet 204).
- Werkstoffkunde, Seite 1 „Spannung, Dehnung und Hookesches Gesetz“ (`seite_wk_hooke.py`): 10 Gleichungen (s1
  Spannung, s2 Dehnung, h1 Hooke, h2 Verlängerung, q1 Querkontraktion, q2 Volumenänderung, k1 Kompressionsmodul,
  w1 Energie, t1 Wärmespannung, b1 Beispiel), eine Figur mit zwei Reglern (Stab an der Wand, Kraft und Werkstoff
  einstellbar, Verlängerung 125-fach vergrößert; angesehen). Federkraft, Feder zwischen Atomen und Federenergie
  nicht noch einmal geschrieben, sondern Links auf „Die Newtonschen Gesetze“, „Bindung in Festkörpern“
  (zweimal), „Gitterschwingungen und Phononen“, „Arbeit, Energie und Leistung“. Nachgerechnet: Figur (78,54 mm²,
  102 MPa, 0,049 %, 0,97 mm bei Stahl und 8 kN), Kupfer 31 N/m, Kompressionsmodul Stahl 175 GPa, Schiene 126 MPa,
  Draht 125 MPa, 0,06 %, 1,2 mm, 0,18 µm, 0,037 J/cm³; Volumenänderung und Kompressionsmodul aus kleinen
  Dehnungen. Getrennt gemessen 15:09 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:10 (eine Anmeldung, abgemeldet 204): `SPANNUNG_DEHNUNG_UND_HOOKESCHES_GESETZ`,
  veröffentlicht, 10 `equationGuids` (`01a22ccb-4a63-7081-b918-b09783fe9924_de`), Platz 1. Von außen ohne Anmeldung
  angesehen: 10 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 145 Seiten im Kern.
- Vorwärtsverweise auf dieser Seite, noch ohne Link: „Zugversuch und Werkstoffkennwerte“, „Schub und Torsion“.
- Werkstoffkunde, Seite 2 „Zugversuch und Werkstoffkennwerte“ (`seite_wk_zugversuch.py`): 4 Gleichungen (n1
  Nennspannung und Dehnung, d1 Bruchdehnung und Brucheinschnürung, w1 wahre Spannung, z1 zulässige Spannung),
  eine Figur mit Regler (Spannungs-Dehnungs-Diagramm, Punkt wandert, Entlastung gestrichelt, bleibende Dehnung
  als dicker Strich; angesehen elastisch, plastisch, in der Einschnürung). Link auf „Spannung, Dehnung und
  Hookesches Gesetz“. Nachgerechnet: Auswertung der Probe (300 MPa, 460 MPa, 24 %, 31,2 mm², 60 %, 529 MPa),
  Auslegung (157 MPa, 319 mm², 20,2 mm; im Entwurf stand der Bruch mit dem gerundeten Wert, jetzt mit dem
  ungerundeten), Kurve der Figur stetig an den Nahtstellen. Ein Text der Figur brach um, gekürzt. Getrennt
  gemessen 15:15 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:15 (eine Anmeldung, abgemeldet 204): `ZUGVERSUCH_UND_WERKSTOFFKENNWERTE`,
  veröffentlicht, 4 `equationGuids` (`01a22ccf-8533-7bf9-b9d3-f3f7c95e8bc2_de`), Platz 2. Von außen ohne Anmeldung
  angesehen: 4 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 146 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Aufbau und Gefüge der Metalle“.
- Werkstoffkunde, Seite 3 „Schub und Torsion“ (`seite_wk_torsion.py`): 11 Gleichungen (s1 Schubspannung und
  Schubwinkel, s2 Hooke für Schub, s3 Schubmodul, t1 bis t5 Torsion der Welle mit Herleitung, h1 Hohlwelle, p1
  Leistung, p2 Auslegung), eine Figur mit zwei Reglern (Welle in Seitenansicht und Stirnfläche, Drehmoment und
  Durchmesser einstellbar, Verdrehung fünffach vergrößert; angesehen). Drehmoment, Drehpendel und Polarkoordinaten
  nicht noch einmal geschrieben, sondern Links auf „Drehbewegung“, „Schwingungen“, „Transformationsformel und
  Polarkoordinaten“; dazu „Spannung, Dehnung und Hookesches Gesetz“ (zweimal), „Zugversuch und
  Werkstoffkennwerte“. Nachgerechnet: Schubmodul 81/44/26 GPa, Integral für I_p, Faktoren der Figur (7205 und
  5093), Rohr 148 400 gegen 32 600 mm⁴ (4,6-fach), Welle 157 s⁻¹, 318 N m, 34,3 mm (im Entwurf stand 34,4),
  0,027 rad = 1,5°, Drehpendel 5,0·10⁻⁴ N m und 8,9 s. Getrennt gemessen 15:18 bei 1300/1000/760: nichts
  verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:19 (eine Anmeldung, abgemeldet 204): `SCHUB_UND_TORSION`, veröffentlicht, 11
  `equationGuids` (`01a22cd2-dd9d-7758-90c8-fa7c4ff8c776_de`), Platz 3. Von außen ohne Anmeldung angesehen: 11
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 147 Seiten im Kern.
- Werkstoffkunde, Seite 4 „Biegung: Spannungen im Balken“ (`seite_wk_biegung.py`): 10 Gleichungen (b1 Dehnung
  der Faser, b2 Moment aus den Spannungen, b3 Spannungsverteilung, b4 Widerstandsmoment, f1 Rechteck, f1a im
  Rechenweg, f2 Kreis, f3 Steiner, q1 Schub, x1 Beispiel), eine Figur mit zwei Reglern (Rechteckquerschnitt mit
  einstellbarer Breite und Höhe, daneben die Spannungsverteilung mit Zug und Druck; angesehen). Gleichgewicht
  und Satz von Steiner nicht noch einmal geschrieben, sondern Links auf „Drehbewegung“ (zweimal); dazu
  „Spannung, Dehnung und Hookesches Gesetz“ (zweimal), „Schub und Torsion“, „Zugversuch und
  Werkstoffkennwerte“. Nachgerechnet: Integral des Rechtecks, Kreis als Hälfte des polaren Werts, Brett 6,7 und
  167 cm⁴ (25-fach), Quadratstab 68 cm⁴ gegen IPE 200 (28,7-fach), Träger 10 kN m und 52 MPa, Holzbalken
  114,5 × 229 mm, Zahlen der Figur. Getrennt gemessen 15:21 (vor dem Anlegen um 15:22) bei 1300/1000/760: nichts verkleinert; Bild
  angesehen.
- Seite auf dem Pi angelegt 15:22 (eine Anmeldung, abgemeldet 204): `BIEGUNG_SPANNUNGEN_IM_BALKEN`, veröffentlicht,
  10 `equationGuids` (`01a22cd5-edf4-77e9-941d-1b437200a160_de`), Platz 4. Von außen ohne Anmeldung angesehen: 9
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 148 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Biegelinie und Biegesteifigkeit“.
- Werkstoffkunde, Seite 5 „Biegelinie und Biegesteifigkeit“ (`seite_wk_biegelinie.py`): 8 Gleichungen (d1
  Differentialgleichung, k1 Herleitung Kragarm, k2, z1, z2, z3 Lastfälle, l1 Leichtbau, x1 Beispiel), eine Figur
  mit Schalter und zwei Reglern (Kragarm oder zwei Stützen, Länge und Kraft; Biegelinie dreifach vergrößert).
  Links auf „Biegung: Spannungen im Balken“ (dreimal), „Die Newtonschen Gesetze“, „Schwingungen“. Nachgerechnet:
  alle vier Lastfälle durch numerisches zweimaliges Integrieren des Momentenverlaufs, Faktor 16, Kennzahlen
  √E/ρ (1,8; 3,1; 7,4; 7,7), Träger 3,3 mm, Holzbalken 8,8 mm, Lineal 21 mm und 0,03 mm, Zahlen der Figur.
- **Fehler in der Figur, beim Ansehen bemerkt und behoben:** Beim Umschalten auf „zwei Stützen“ blieb die Wand
  als graue Fläche stehen. Eine Fläche (`polygon`), deren Ecken auf 0/0 gesetzt werden, wird nicht neu gezeichnet;
  das Ausblenden über 0/0 taugt nur für Punkte, Strecken und Pfeile. Jetzt liegen die nicht gebrauchten Flächen
  bei x = −50 außerhalb des Bildes. Zahl der Durchbiegung ab 10 mm ohne Nachkommastellen. Danach getrennt
  gemessen 15:26 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:27 (eine Anmeldung, abgemeldet 204): `BIEGELINIE_UND_BIEGESTEIFIGKEIT`,
  veröffentlicht, 8 `equationGuids` (`01a22cda-2f9e-78e2-8abc-356fc3aef222_de`), Platz 5. Von außen ohne Anmeldung
  angesehen: 8 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 149 Seiten im Kern.
- Werkstoffkunde, Seite 6 „Knickung“ (`seite_wk_knickung.py`): 8 Gleichungen (e1 Gleichung der ausgebogenen
  Lage, e2 Lösung, e3 Eulersche Knicklast, e4 Knicklänge, s1 Schlankheit, s2 Knickspannung, s3 Grenzschlankheit,
  x1 Beispiel), eine Figur mit zwei Reglern (links Knickfigur des gewählten Lagerungsfalls, rechts Knickspannung
  über der Schlankheit für S235 mit Fließen, Tetmajer-Gerade und Euler-Kurve; in vier Stellungen angesehen).
  Schwingungsgleichung nicht noch einmal gelöst, sondern Link auf „Lineare Differentialgleichungen zweiter
  Ordnung“; dazu „Biegelinie und Biegesteifigkeit“, „Biegung: Spannungen im Balken“, „Zugversuch und
  Werkstoffkennwerte“. Nachgerechnet: Rundstab 491 mm⁴, 1,0 kN, 13 MPa, Schlankheit 400; Rohr 6146 mm⁴, 12,7 kN
  (12,5-fach), Schlankheit 113; Holzstütze 100,5 kN (im Text jetzt „rund 100 kN“) und 25 kN; Grenzschlankheit
  104; Tetmajer und Euler treffen sich dort; Fall 3 (tan kl = kl, 0,70, Randbedingungen der Form); Sinus-Form
  erfüllt die Gleichung. In der Figur lief die gestrichelte Kurve durch eine Beschriftung und „235“ stand neben
  dem „F“; beides versetzt. Getrennt gemessen 15:31 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:31 (eine Anmeldung, abgemeldet 204): `KNICKUNG`, veröffentlicht, 8 `equationGuids`
  (`01a22cde-9201-7d2f-93b2-13768e166bab_de`), Platz 6. Von außen ohne Anmeldung angesehen: 8 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 150 Seiten im Kern.
- Werkstoffkunde, Seite 7 „Aufbau und Gefüge der Metalle“ (`seite_wk_gefuege.py`): 7 Gleichungen (t1
  theoretische Schubfestigkeit, s1 Schmid, v1 Kaltverfestigung, h1 Hall-Petch, o1 Ausscheidungen, r1
  Rekristallisationstemperatur, d1 Diffusion), eine Figur mit Regler (links Körner als Quadrate, rechts
  Streckgrenze über 1/√d; Korngröße von 1 bis 200 µm; angesehen bei 2 und 20 µm). Gitter und Leerstellen nicht
  noch einmal geschrieben, sondern Links auf „Kristallstruktur“ (zweimal); dazu „Schub und Torsion“, „Zugversuch
  und Werkstoffkennwerte“. Nachgerechnet: 13 GPa gegen 20 MPa (Faktor 600), Versetzungslänge 10 bis 1000 km je
  cm³, Kaltverfestigung 100 und 1000 MPa, Hall-Petch 144/235/304/810 MPa, Striche und Gerade der Figur,
  Ausscheidungen 150 MPa, Rekristallisationstemperaturen von fünf Metallen, Diffusion 0,47 mm in einer Stunde
  bei 700 °C und 0,26 µm in einem Jahr bei 20 °C. Die Zahl der Körner stand als „251189“ in der Figur, jetzt
  „251 000“. Getrennt gemessen 15:35 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:36 (eine Anmeldung, abgemeldet 204): `AUFBAU_UND_GEFUEGE_DER_METALLE`,
  veröffentlicht, 7 `equationGuids` (`01a22ce2-683e-7e45-874a-7d78f933b736_de`), Platz 7. Von außen ohne Anmeldung
  angesehen: 7 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 151 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Legierungen und Zustandsdiagramme“.
- Werkstoffkunde, Seite 8 „Legierungen und Zustandsdiagramme“ (`seite_wk_zustand.py`): 5 Gleichungen (g1
  Phasenregel, h1 Mengenbilanz, h2 Hebelgesetz, x1, x2 Beispiele), eine Figur mit zwei Reglern (Zustandsdiagramm
  Blei-Zinn mit geraden Linien; Zinngehalt und Temperatur einstellbar; der Text nennt die Phasen, ihre
  Zusammensetzungen und den Anteil nach dem Hebelgesetz, ein dicker Strich zeigt die Konode; in fünf Stellungen
  gezeichnet, zwei angesehen). Links auf „Aufbau und Gefüge der Metalle“ (zweimal). Nachgerechnet: Hebelgesetz
  aus der Mengenbilanz, Kupfer-Nickel 32 %, Blei-Zinn 50 %, Festpunkte der Figur, Werte der Figur bei 40 %/220 °C
  (13,6 %, 46 %, 19 %) und 80 %/200 °C (75,1 %, 98,6 %, 21 %), Linien treffen sich in den Festpunkten. Das Skript
  brach beim ersten Lauf ab (Prozentzeichen im Figurentext trafen auf das Einsetzen mit `%`), behoben mit
  `replace`. Getrennt gemessen 15:41 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:41 (eine Anmeldung, abgemeldet 204): `LEGIERUNGEN_UND_ZUSTANDSDIAGRAMME`,
  veröffentlicht, 5 `equationGuids` (`01a22ce7-c118-7de4-b14d-c4769815df86_de`), Platz 8. Von außen ohne Anmeldung
  angesehen: 5 Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 152 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Eisen und Stahl“.
- Werkstoffkunde, Seite 9 „Eisen und Stahl“ (`seite_wk_stahl.py`): 1 Gleichung (x1 Perlitanteil), eine Figur mit
  zwei Reglern (Stahlecke des Eisen-Kohlenstoff-Diagramms mit geraden Linien; Kohlenstoffgehalt und Temperatur
  einstellbar; der Text nennt Gefüge und Anteile; in fünf Stellungen gezeichnet, zwei angesehen). Inhalt:
  Ferrit, Austenit, Zementit, Perlit, Abkühlen eines Stahls mit 0,4 % Kohlenstoff, Härten und Martensit,
  Anlassen, Vergüten, Einsatzhärten, Glühverfahren, Bezeichnungen der Stähle, Gusseisen. Hebelgesetz, Diffusion,
  Rekristallisation, Curie-Temperatur und Packungsdichte nicht noch einmal geschrieben, sondern Links auf
  „Legierungen und Zustandsdiagramme“ (zweimal), „Aufbau und Gefüge der Metalle“ (zweimal), „Magnetismus der
  Festkörper“, „Kristallstruktur“, „Zugversuch und Werkstoffkennwerte“. Nachgerechnet: Perlit 49 %, Ferrit im
  Perlit 88 %, Zementit 7 % bei 1,2 %, Linien der Figur (819 °C bei 0,4 %, Treffpunkte), Werte der Figur,
  Einsatzhärten √(D·t) = 0,35 mm nach vier Stunden (im Entwurf stand „ein halber Millimeter“, jetzt „einige
  Zehntel Millimeter“). Graue Zeile der Figur brach um, gekürzt. Getrennt gemessen 15:46 bei 1300/1000/760:
  nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:46 (eine Anmeldung, abgemeldet 204): `EISEN_UND_STAHL`, veröffentlicht, 1
  `equationGuids` (`01a22cec-0cf1-7f93-a902-2843f4b2f207_de`), Platz 9. Von außen ohne Anmeldung angesehen: 1
  Gleichungen, 1 von 1 Figuren gezeichnet, keine Fehler; 153 Seiten im Kern.
- Vorwärtsverweis auf dieser Seite, noch ohne Link: „Korrosion“.
- Werkstoffkunde, Seite 10 „Werkstoffprüfung: Härte, Zähigkeit, Ermüdung“ (`seite_wk_pruefung.py`): 9 Gleichungen
  (h1 Brinell, h2 Vickers, h3 Rockwell, h4 Härte und Zugfestigkeit, k1 Kerbschlagarbeit, w1 Zeitfestigkeit, w2
  Formzahl, b1 Spannungsintensität, b2 kritische Risslänge), zwei Figuren mit Regler: Kerbschlagarbeit über der
  Temperatur (Baustahl mit Übergang, austenitischer Stahl flach), Wöhler-Kurve mit einstellbarem
  Spannungsausschlag (Lastwechsel bis zum Bruch und Stunden bei 1500 je Minute). Beide angesehen. Dazu Kriechen,
  Bruchmechanik, zerstörungsfreie Prüfung. Lageenergie und Diffusion nicht noch einmal geschrieben, sondern
  Links auf „Arbeit, Energie und Leistung“, „Aufbau und Gefüge der Metalle“ (zweimal); dazu „Zugversuch und
  Werkstoffkennwerte“, „Eisen und Stahl“. Nachgerechnet: Brinell 229 und 800 MPa, die Vorfaktoren 0,102 und
  0,1891, Hammer 300 J und 120 J, 20 % mehr Spannung kosten 60 % Lebensdauer, 655 000 Lastwechsel = 7,28
  Stunden, Punkte der Wöhler-Figur, Risslängen 7 mm und 60 µm, Modell der Kerbschlag-Figur. Getrennt gemessen
  15:50 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:50 (eine Anmeldung, abgemeldet 204): `WERKSTOFFPRUEFUNG_HAERTE_ZAEHIGKEIT_ERMUEDUNG`,
  veröffentlicht, 9 `equationGuids` (`01a22cef-afe8-7169-afae-b0ee81ad7de7_de`), Platz 10. Von außen ohne Anmeldung
  angesehen: 9 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 154 Seiten im Kern.
- Werkstoffkunde, Seite 11 „Kunststoffe, Keramik und Verbundwerkstoffe“ (`seite_wk_nichtmetalle.py`): 4
  Gleichungen (g1 Gummielastizität, t1 Temperaturwechsel, m1, m2 Mischungsregel längs und quer), zwei Figuren mit
  Regler: E-Modul eines Thermoplasten über der Temperatur (Glasübergang, gummiartiger Bereich, Fließen;
  gestrichelt der vernetzte Fall), Mischungsregel mit einstellbarem Faseranteil (längs und quer). Beide
  angesehen. Links auf „Bindung in Festkörpern“, „Spannung, Dehnung und Hookesches Gesetz“ (zweimal), „Aufbau und
  Gefüge der Metalle“, „Werkstoffprüfung: Härte, Zähigkeit, Ermüdung“, „Biegelinie und Biegesteifigkeit“.
  Nachgerechnet: Gummi 0,4 MPa (ein Zweihunderttausendstel von Stahl), Temperaturwechsel 90 K und 590 K,
  Faserverbund 139 GPa längs und 7,36 GPa quer (Faktor 19), Mischungsregel aus Federn. In der ersten Fassung lief
  die Kurve der ersten Figur unter die Achse und zwei Beschriftungen lagen auf Linien; behoben. Getrennt
  gemessen 15:54 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:54 (eine Anmeldung, abgemeldet 204): `KUNSTSTOFFE_KERAMIK_UND_VERBUNDWERKSTOFFE`,
  veröffentlicht, 4 `equationGuids` (`01a22cf3-910f-78e9-81f1-5d0e112aa973_de`), Platz 11. Von außen ohne Anmeldung
  angesehen: 4 Gleichungen, 2 von 2 Figuren gezeichnet, keine Fehler; 155 Seiten im Kern.
- Werkstoffkunde, Seite 12 „Korrosion“ (`seite_wk_korrosion.py`): 6 Gleichungen (r1 bis r3 Teilreaktionen, f1
  Faraday, f2 Abtragsgeschwindigkeit, z1 Verzundern), eine Figur mit zwei Reglern (Spannungsreihe als
  Zahlenstrahl mit neun Metallen; zwei Metalle wählbar; der Text nennt, welches sich auflöst, und die Spannung;
  angesehen). Dazu Passivität, Erscheinungsformen, Korrosionsschutz. Links auf „Strom, Widerstand und Leistung“,
  „Eisen und Stahl“, „Aufbau und Gefüge der Metalle“, „Werkstoffprüfung: Härte, Zähigkeit, Ermüdung“.
  Nachgerechnet: 10 µA/cm² auf Eisen = 0,12 mm im Jahr, Opferanode 1 kg Zink bei 50 mA = 1,9 Jahre, Zink-Kupfer
  1,10 V. Getrennt gemessen 15:57 bei 1300/1000/760: nichts verkleinert; Bild angesehen.
- Seite auf dem Pi angelegt 15:58 (eine Anmeldung, abgemeldet 204): `KORROSION`, veröffentlicht, 6 `equationGuids`
  (`01a22cf6-9804-756a-925e-d6fb31e23ef3_de`), Platz 12. Von außen ohne Anmeldung angesehen: 6 Gleichungen, 1 von 1
  Figuren gezeichnet, keine Fehler; 156 Seiten im Kern.
- Werkstoffkunde, Seite 13 „Übungen: Werkstoffkunde“ (`seite_ueb_werkstoffkunde.py`, `UEBUNGEN_WERKSTOFFKUNDE`,
  `/wissen/physik/werkstoffkunde/uebungen-werkstoffkunde`, Art Übung): 46 selbst geschriebene Aufgaben mit Ansatz
  und Lösung zum Aufklappen in sieben Typen (Spannung, Dehnung, Hookesches Gesetz 6; Zugversuch 5; Schub und
  Torsion 7; Biegung, Spannungen 6; Biegelinie und Knickung 7; Gefüge, Legierungen, Stahl 7; Prüfung,
  Nichtmetalle, Korrosion 8); 15 Gleichungen in den Lösungen; jeder Ansatz verweist mit Link auf die Seite des
  Kapitels (55 Verweise). Alle Zahlen vorab in einem Zug ausgerechnet und gegen den Text abgeglichen.
- **Lücke im Messwerkzeug, an dieser Seite bemerkt und behoben:** Die erste Messung (16:05) meldete „offene
  Aufklapper: 80“ und 13 Zeilen, die Seite hat aber 92 Aufklapper und 15 Gleichungen. `fit_alle.py` öffnete
  höchstens 80 Aufklapper; zwei Gleichungen (Aufgaben 42 und 45) waren also nicht gemessen. NICHT hochgeladen.
  Jetzt öffnet es bis zu 600, zeigt „x von y“ und trägt es als Problem ein, wenn einer zu bleibt (dann sperrt
  `anlegen.sh`); Bilder bis 24 Stück je Seite. Zweite Messung 16:08: 92 von 92 offen, 15 Zeilen, bei
  1300/1000/760 nichts verkleinert; Bild aus dem hinteren Teil (Aufgaben 41 bis 44) angesehen. Frühere
  Übungsseiten hatten höchstens 37 Aufgaben (74 Aufklapper) und waren nicht betroffen.
- Seite auf dem Pi angelegt 16:08 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_WERKSTOFFKUNDE`, veröffentlicht, 15
  `equationGuids` (`01a22d00-0a00-73c1-af06-a9acb8d97ff9_de`), Platz 13, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 0 Gleichungen, 0 von 0 Figuren gezeichnet, keine Fehler; 157 Seiten im Kern.
- **Kapitel 10 (Werkstoffkunde) abgeschlossen, 16:09 bis 16:15.** Vier lose Sätze auf älteren Seiten von Hand
  benannt (Liste `BY_HAND` und die lokalen Skripte): „Kristallstruktur“ (Versetzungen → „Aufbau und Gefüge der
  Metalle“), „Bindung in Festkörpern“ (Steifigkeit → „Spannung, Dehnung und Hookesches Gesetz“; verformbare
  Metalle → „Aufbau und Gefüge der Metalle“), „Die Newtonschen Gesetze“ (Federkraft → „Spannung, Dehnung und
  Hookesches Gesetz“). Probelauf: 11 neue Links auf 9 Seiten, keine Nennung ohne Seite. `--anwenden` 16:11: eine
  Anmeldung, abgemeldet 204, geändert 9, Fehler 0, zurückgelesen und gleich 9 von 9. Zweiter Probelauf: 0 neue
  Links. Alle 16 Skripte neu erzeugt und mit dem Pi verglichen (`pi_vergleich.py`): gleich 16 von 16, 133 Links,
  157 Seiten im Kern, 27 Übungsseiten.
- Doku nachgezogen: `konzept-wissensdatenbank.md` Abschnitt 4a (Zeile „Werkstoffkunde“ vorhanden, Stand Kapitel
  10, „jedes Thema der Liste hat Seiten“), `blockcontent.md` (neuer Abschnitt „Was an den Seiten zur
  Werkstoffkunde aufgefallen ist“, neun Punkte), `setup.md` (privat: ids der dreizehn Seiten), Regel
  `knowledge-base-module` und ihre Zeile im Index (Stand 16:11, Werkzeug, offene Fragen).
- **Der Auftrag „mach direkt alle und ergänze die Themen noch mit related Themen“ ist damit abgearbeitet:** zehn
  Kapitel in der von mir gewählten Reihenfolge, zuletzt Festkörperphysik (11 Seiten) und Werkstoffkunde (13
  Seiten). Nicht gesehen und deshalb im Bericht genannt: Regler und Aufklapper auf dem Pi bedient, ein Klick auf
  einen Seitenlink auf dem Pi, Telefon, Chrome. Offene Fragen an den Nutzer (nummeriert stellen): Reihenfolge der
  Kapitel in Physik; Werkstoffkunde als eigene Rubrik oder Kapitel in Physik.
- **Vorgemerkt 16:14** (`vormerken.sh`): dieselben vier Dateien unter `docu/`; Treffer geheimer Werte in neuen
  Zeilen: 0; HEAD weiter `e131ab4`, nichts committet. Kein Code geändert, also kein Bau auf dem Pi.
- **Index der Regeln gekürzt, 16:14 bis 16:16** (Hinweis des Systems: `MEMORY.md` war mit 22,2 kB nahe an der
  Lesegrenze): 29 Zeilen kürzer gefasst, jetzt 17,1 kB, weiter eine Zeile je Regel, keine Regel gestrichen. Vor
  dem Kürzen geprüft, dass die herausgenommenen Einzelheiten (Liste der globalen Bausteine, Wege der
  Galerie-Freigabe, Tunnel und Werkzeuge des Laptops, Push-Regeln, Start-Runner, Pi-Zugang und weitere) in den
  jeweiligen Regel-Dateien stehen; alle Verweise zeigen auf vorhandene Dateien.
- Bericht an den Nutzer 16:17 gegeben, die zwei Fragen gestellt; Antworten im Eintrag von 16:35.

## 2026-11-29 22:33 – Themenliste des Nutzers: „Dinge, die wir nicht vergessen dürfen“

- Ansage (mitten in meiner Arbeit an Unterkapitel 6): „mach deine teil fertig, danach: DINGE DIE WIR NICHT VERGESSEN
  DÜRFEN: statistik erwartungswert normalverteilung andere verteilungen, residuensatz, taylorentwicklungen,
  zeemaneffekt, beugung, mechanik allgemein kirchhoff maschengleichung, schwingkreise spulen,kondensator wellen
  emfelder herz dipol, gesamte festkörperphysik, emodul biegung, das modul werkstoffkunde, torsion
  biegesteifigkeit, lienienintegral, feldtheorie lorenztrafo sämtliche dilatationen mit vielen üaufgaben. es kann
  sein dass wir schon was davon haben, ist mir nur gerade eingefallen“
- Verstanden als: erst Unterkapitel 6 zu Ende (zwei Stücke fehlen: Systeme, Übungsseite), dann die Liste
  festhalten, mit dem Bestand abgleichen (was gibt es schon, was fehlt) und berichten. Kein Auftrag, alles sofort
  zu schreiben; die Reihenfolge legt der Nutzer fest.
- Plan:
  1. Sofort: Wortlaut hier und in der Regel `knowledge-base-module` sichern (erledigt mit diesem Eintrag).
  2. Unterkapitel 6 fertig schreiben (Eintrag darunter).
  3. Liste je Thema dem Bestand gegenüberstellen, in `docu/konzept-wissensdatenbank.md` als eigenen Abschnitt
     aufnehmen, Bericht mit Vorschlag, wohin jedes Thema gehört.
- Abgleich mit dem Bestand (22:41, 71 Seiten, über die öffentliche Liste gelesen) steht in
  `docu/konzept-wissensdatenbank.md`, Abschnitt „4a. Themenliste des Nutzers“: vorhanden sind Taylor (vier Seiten)
  und das Linienintegral (Unterkapitel „Kurven und Kurvenintegrale“ und „Satz von Stokes“); angefangen sind
  Relativitätstheorie (eine Seite), Mechanik (eine Seite) und Schwingkreise (nur die Mathematik dahinter); alles
  andere fehlt. **Fertig 22:43** (Schritte 1 bis 3). Offen: Der Nutzer sagt, womit es losgeht.

## 2026-11-29 22:14 – Analysis 2, Unterkapitel 6 „Gewöhnliche Differentialgleichungen“

- Ansage: weiter aus dem stehenden Auftrag „Analysis 2 von vorn füllen, Unterkapitel für Unterkapitel“ („mach
  erstmal so“, zuletzt „mach weiter“); Unterkapitel 5 ist seit 22:12 vollständig, 6 ist das letzte und noch leer.
- Plan, fünf Stücke im Unterkapitel `GEWOEHNLICHE_DIFFERENTIALGLEICHUNGEN` (id 56), jedes für sich fertig; erst
  messen, das Ergebnis ansehen, dann anlegen:
  1. `TRENNUNG_DER_VARIABLEN`, Platz 1: was eine Differentialgleichung ist (Ordnung, Lösungsschar, Anfangswert),
     Richtungsfeld mit Figur, Trennung der Variablen mit Rechenbeispielen (Wachstum und Zerfall, Lösung, die in
     endlicher Zeit unendlich wird, logistisches Wachstum), Existenz und Eindeutigkeit.
  2. `LINEARE_DIFFERENTIALGLEICHUNGEN_ERSTER_ORDNUNG`, Platz 2: homogen, Variation der Konstanten, Aufbau
     „eine Lösung + alle homogenen“, Beispiele.
  3. `LINEARE_DIFFERENTIALGLEICHUNGEN_ZWEITER_ORDNUNG`, Platz 3: konstante Koeffizienten, charakteristische
     Gleichung, drei Fälle, gedämpfte Schwingung mit Figur, rechte Seite und Resonanz.
  4. `SYSTEME_LINEARER_DIFFERENTIALGLEICHUNGEN`, Platz 4: Lösung über Eigenwerte und Eigenvektoren, Anschluss an
     die Jordan-Normalform, Bilder der Lösungen in der Ebene.
  5. Übungsseite, Platz 5, Art `EXERCISE`.
- Plan beim Schreiben geändert: Die Grundbegriffe mit Richtungsfeld und die Trennung der Variablen sind zusammen zu
  lang für eine Seite. Deshalb sechs Stücke statt fünf: zuerst `DIFFERENTIALGLEICHUNG_UND_RICHTUNGSFELD` (Platz 1),
  dann `TRENNUNG_DER_VARIABLEN` (Platz 2); die übrigen rücken um einen Platz.
- Stück 1, Seite „Differentialgleichung und Richtungsfeld“ geschrieben und ohne Pi geprüft: 11 Gleichungen,
  2 Figuren (Richtungsfeld von y′ = x − y mit der Lösung durch einen verschiebbaren Anfangswert; Euler-Verfahren
  mit einstellbarer Schrittweite gegen die genaue Lösung). Nachgerechnet: die vier Euler-Schritte, der genaue Wert
  1,271, die drei Fehler (0,146, 0,070, 0,028), die geschlossene Form der Ecken für die Figur, alle Proben durch
  Einsetzen über Differenzen. Figuren in je zwei Reglerstellungen gesehen: Die Achse lief durch Regler und
  Beschriftung, Striche lagen unter den Zahlen → eigene kurze Achsen, Raster um einen halben Schritt versetzt,
  echtes Minuszeichen in der Anzeige; danach noch einmal angesehen.
- Gemessen bei 1300, 1000 und 760 Pixeln: 11 Zeilen, nichts verkleinert, 2 Figuren. Erst dann angelegt.
- Stück 1 auf dem Pi angelegt 22:19 (eine Anmeldung, abgemeldet 204): `DIFFERENTIALGLEICHUNG_UND_RICHTUNGSFELD`,
  veröffentlicht, 11 `equationGuids` (`01a2292d-7bad-7f22-9d16-7667bbd4eec0_de`), Unterkapitel
  `GEWOEHNLICHE_DIFFERENTIALGLEICHUNGEN` Platz 1. Von außen ohne Anmeldung angesehen: 11 Gleichungen, 2 Figuren
  gezeichnet, keine Fehler. **Stück 1 fertig.**
- Stück 2, Seite „Trennung der Variablen“ geschrieben und ohne Pi geprüft: 15 Gleichungen, 2 Figuren (Lösung von
  y′ = y², die bei x = 1/y(0) endet, mit Regler für den Anfangswert; logistisches Wachstum mit Regler für den
  Anfangswert). Nachgerechnet durch Einsetzen über Differenzen: Wachstum und Zerfall, Halbwertszeit, Anteil 0,30
  bei Kohlenstoff-14, die endende Lösung mit beliebigem Anfangswert, beide Halbkreise, die Partialbrüche und die
  logistische Lösung für drei Anfangswerte (unter K/2, über K/2, über K). Figuren in drei Reglerstellungen
  gesehen: Die Vergleichskurve lief durch Regler und Text, die Linie bei K durch ihre Beschriftung → Regler und
  Text in einen Streifen unter das Bild, Beschriftung links der Achse (neuer Helfer `own_axes` für eigene kurze
  Achsen, mit `y_labels_left`); danach noch einmal angesehen.
- Gemessen bei 1300, 1000 und 760 Pixeln: 15 Zeilen, nichts verkleinert, 2 Figuren. Erst dann angelegt.
- Stück 2 auf dem Pi angelegt 22:24 (eine Anmeldung, abgemeldet 204): `TRENNUNG_DER_VARIABLEN`, veröffentlicht,
  15 `equationGuids` (`01a22931-98fb-7404-b424-0cb9a7a68508_de`), Platz 2. Von außen ohne Anmeldung angesehen:
  15 Gleichungen, 2 Figuren gezeichnet, keine Fehler. **Stück 2 fertig.**
- Stück 3, Seite „Lineare Differentialgleichungen erster Ordnung“ geschrieben und ohne Pi geprüft: 16 Gleichungen,
  1 Figur (Fall mit Reibung: Annäherung an die Endgeschwindigkeit, Regler für die Zeitkonstante, Tangente am
  Anfang). Nachgerechnet durch Einsetzen über Differenzen: beide Rechenbeispiele mit Anfangswert, die
  Stammfunktion von x·eˣ, konstante Koeffizienten, der Fall mit Reibung, 63 % und 95 %, die Lösungsformel an
  einem Beispiel mit a = cos x und b = x (Integral numerisch). Figur gesehen.
- Gemessen bei 1300, 1000 und 760 Pixeln: 16 Zeilen, nichts verkleinert, 1 Figur. Erst dann angelegt.
- Stück 3 auf dem Pi angelegt 22:27 (eine Anmeldung, abgemeldet 204): `LINEARE_DIFFERENTIALGLEICHUNGEN_ERSTER_ORDNUNG`,
  veröffentlicht, 16 `equationGuids` (`01a22934-69c8-7260-84e5-7505fde05c5d_de`), Platz 3. Von außen ohne
  Anmeldung angesehen: 16 Gleichungen, 1 Figur gezeichnet, keine Fehler. **Stück 3 fertig.**
- Stück 4, Seite „Lineare Differentialgleichungen zweiter Ordnung“ geschrieben und ohne Pi geprüft: 20 Gleichungen,
  2 Figuren (gedämpfte Schwingung mit Regler für die Dämpfung: Schwingfall, Grenzfall, Kriechfall; Resonanzkurve
  mit Regler für die Dämpfung). Nachgerechnet über zweite Differenzen: die drei Beispiele mit Anfangswerten, die
  zweite Lösung bei doppelter Nullstelle, die Lösung der Figur für sechs Dämpfungen (Gleichung, Anfangsort, Start
  aus der Ruhe), Amplitude und Phase, das inhomogene Beispiel, erzwungene Schwingung, Resonanzlösung, die
  Amplitudenformel der gedämpften Gleichung über den Ansatz mit Kosinus und Sinus, die Höchstwerte 2,55 und 5,03
  der Resonanzkurve. Figuren in drei Reglerstellungen gesehen (Zeilenabstand unter der ersten vergrößert).
- Beim Messen wurde Gleichung 9 bei 760 Pixeln auf 0,93 verkleinert → die drei Beispielgleichungen zweizeilig
  gesetzt; danach bei 1300, 1000 und 760 Pixeln: 20 Zeilen, nichts verkleinert, 2 Figuren. Erst dann angelegt.
- Stück 4 auf dem Pi angelegt 22:32 (eine Anmeldung, abgemeldet 204):
  `LINEARE_DIFFERENTIALGLEICHUNGEN_ZWEITER_ORDNUNG`, veröffentlicht, 20 `equationGuids`
  (`01a22939-17b2-7918-9a6c-63af26ae257b_de`), Platz 4. Von außen ohne Anmeldung angesehen: 20 Gleichungen,
  2 Figuren gezeichnet, keine Fehler. **Stück 4 fertig.**
- Stück 5, Seite „Systeme linearer Differentialgleichungen“ geschrieben und ohne Pi geprüft: 15 Gleichungen,
  1 Figur (Bahnen in der Ebene für fünf Arten von Eigenwerten, Regler zum Wählen, Pfeile für die Richtung).
  Die Seite verweist auf fünf Gleichungen älterer Seiten (Eigenwertgleichung, Diagonalisierbarkeit mit ihrem
  Beispiel, Matrix-Exponentialfunktion auf „Wofür die Jordan-Normalform gut ist“); deren GUIDs habe ich vom Pi
  gelesen, weil die alten Seiten-Skripte fehlen. Das Rechenbeispiel benutzt die Matrix der Seite
  „Diagonalisierbarkeit“. Nachgerechnet über Differenzen: das Beispiel mit Anfangswert, die Zerlegung nach
  Eigenvektoren, die Determinante des umgeschriebenen Systems, die Drehung mit Drehsinn, der Jordan-Block, das
  Entkoppeln (S⁻¹AS), alle fünf Bahnformeln der Figur. Figur in vier Stellungen gesehen: Der Strudel war mit
  −0,3 ± i zu dicht gewickelt → −0,5 ± i.
- Gemessen bei 1300, 1000 und 760 Pixeln: 15 Zeilen, nichts verkleinert, 1 Figur. Erst dann angelegt.
- Stück 5 auf dem Pi angelegt 22:38 (eine Anmeldung, abgemeldet 204): `SYSTEME_LINEARER_DIFFERENTIALGLEICHUNGEN`,
  veröffentlicht, 15 `equationGuids` (`01a2293e-664b-7c43-b138-bc74c6c25769_de`), Platz 5. Von außen ohne Anmeldung
  angesehen: 15 Gleichungen, 1 Figur gezeichnet, keine Fehler; die fünf Ziele der Verweise auf ältere Seiten
  stehen dort in `equationGuids` (über die öffentliche Liste geprüft). **Stück 5 fertig.**
- Stück 6, Übungsseite geschrieben und ohne Pi geprüft: 20 selbst geschriebene Aufgaben in fünf Typen (Begriffe,
  Einsetzen und Richtungsfeld; Trennung der Variablen mit Abkühlen und Halbwertszeit; lineare Gleichungen erster
  Ordnung; zweiter Ordnung mit gedämpfter Schwingung; Systeme), 39 Gleichungen, keine Figur. Nachgerechnet: alle
  20 Aufgaben (Lösungen durch Einsetzen über Differenzen, Anfangswerte, Euler-Schritte, 42,9 °C, 9,3 Jahre,
  3,46 s⁻¹, Eigenwerte). Gemessen mit 40 geöffneten Aufklappern bei 1300, 1000 und 760 Pixeln: 39 Zeilen, nichts
  verkleinert. Erst dann angelegt.
- Stück 6 auf dem Pi angelegt 22:41 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_DIFFERENTIALGLEICHUNGEN`,
  veröffentlicht, 39 `equationGuids` (`01a22941-d158-75f4-9fdc-ecc1e7667d50_de`), Platz 6, Art `EXERCISE`. Von
  außen ohne Anmeldung: Plätze 1 bis 6 stimmen, 71 Seiten im Kern, 14 Übungsseiten, Analysis 2 hat 33 Seiten;
  Seite angesehen: 13 Gleichungen (die Aufgabenstellungen), keine Fehler. **Stück 6 fertig.**
- NICHT gesehen (alle sechs Seiten): Regler auf dem Pi bewegt, Aufklapper auf dem Pi geöffnet, die Nummern 5.6.1
  bis 5.6.6 und das Symbol „Übung“ in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md` (mit dem neuen Abschnitt „Themenliste“),
  `docu/blockcontent.md`, Regel `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit
  `git add -A code docu`, nicht committet.
- **Fertig 22:43** (sechs Seiten; Unterkapitel 6 und damit das Kapitel Analysis 2 sind vollständig: sechs
  Unterkapitel, 33 Seiten). Wie es weitergeht, hängt an der Themenliste des Nutzers (Eintrag darüber).

## 2026-11-29 21:52 – Analysis 2, Unterkapitel 5 zu Ende: „Satz von Gauß“, „Satz von Stokes“, Übungsseite

- Ansage: weiter aus „mach weiter“ (mein Bericht davor nannte für das Unterkapitel: „Oberflächenintegrale und
  Fluss“, „Divergenz und Rotation“, „die beiden Sätze und eine Übungsseite“); die ersten beiden Seiten stehen seit
  21:47.
- Plan, drei Stücke im Unterkapitel `VEKTORANALYSIS` (id 55), jedes für sich fertig; erst messen, das Ergebnis
  ansehen, dann anlegen:
  1. `SATZ_VON_GAUSS`, Platz 3: der Satz (Fluss durch eine geschlossene Fläche = Integral der Divergenz), warum er
     gilt (Quader nachgerechnet; Zerlegung in Zellen, innere Wände heben sich auf, Figur zum Auseinanderziehen),
     Rechenbeispiele (Kugel, Würfel, Volumen aus der Oberfläche, Halbkugel und ihr Schatten), die Punktquelle
     (Divergenz 0 und trotzdem Fluss 4π), Gaußsches Gesetz mit geladener Kugel (Figur mit Regler).
  2. `SATZ_VON_STOKES`, Platz 4: Green in der Ebene, Stokes im Raum, Anschluss an „Rotation null“ und an die
     doppelte Fläche, Rechenbeispiele, Ausblick Induktionsgesetz.
  3. `UEBUNGEN_VEKTORANALYSIS`, Platz 5, Art `EXERCISE`: selbst geschriebene Aufgaben zu allen vier Seiten.
- Stück 1, Seite „Satz von Gauß“ geschrieben und ohne Pi geprüft: 14 Gleichungen, 2 Figuren (vier Zellen zum
  Auseinanderziehen: innen stehen sich je zwei Pfeile gegenüber; Feldstärke einer gleichmäßig geladenen Kugel mit
  Regler für den Radius der Hüllfläche). Nachgerechnet in reinem Python (`numpy` gibt es auf dem Laptop nicht; neuer
  Helfer `flussprobe.py`): Fluss von (x, y, z) und von (x³, y³, z³) durch die Kugel direkt gegen 4πR³ und 12πR⁵/5,
  Würfel direkt und über die Divergenz (3), Kappe und Boden der Halbkugel (±πR²), Volumen von Kugel und Kegel als
  Fluss (Mantel 0), Punktquelle durch ein verschobenes Ellipsoid (4π), durch eine Kugel neben dem Ursprung (0),
  die Rechnung für den Quader an einem beliebigen Feld, Werte der Figur. Beide Figuren in zwei Reglerstellungen
  gesehen; eine Beschriftung reichte bis an den Rand → gekürzt.
- Beim Ansehen der Vorschau: `\oiint` wird zwar gezeichnet, aber klein (das Zeichen fehlt in den großen Schriften
  von MathLive) → auf `\oint` umgestellt, im Text gesagt, dass manche Bücher das doppelte Zeichen schreiben. Erste
  Messung traf keine Seite (Adresse mit Unterstrichen statt Bindestrichen: 0 Zeilen, 0 Figuren; daran erkannt).
  Danach gemessen bei 1300, 1000 und 760 Pixeln: 14 Zeilen, nichts verkleinert, 2 Figuren. Erst dann angelegt.
- Stück 1 auf dem Pi angelegt 22:00 (eine Anmeldung, abgemeldet 204): `SATZ_VON_GAUSS`, veröffentlicht,
  14 `equationGuids` (`01a2291b-f881-7f23-8fda-a7ac4193fa0f_de`), Platz 3 über das normale Ändern in derselben
  Anmeldung. Von außen ohne Anmeldung: Plätze 1 bis 3 stimmen, 63 Seiten im Kern; Seite angesehen: 14 Gleichungen,
  2 Figuren gezeichnet, keine Fehler. **Stück 1 fertig.**
- Stück 2, Seite „Satz von Stokes“ geschrieben und ohne Pi geprüft: 18 Gleichungen, 2 Figuren (vier Zellen mit
  Umlauf zum Auseinanderziehen; Kappe über einem festen Randkreis, Regler für die Höhe: der Inhalt wächst, der
  Fluss der Rotation bleibt 2π). Nachgerechnet: Green am Beispiel (Umlauf direkt und Integral der Rotation, π/2),
  Ellipse πab, Rechteck an einem beliebigen Feld, Rotation und Umlauf der beiden Beispiele im Raum (πR² auch durch
  die Halbkugel; Dreieck −3/2 über die Fläche und über die drei Kanten, Umlaufsinn gegen die Normale geprüft),
  Wirbelfeld um eine verschobene Ellipse (2π) und neben dem Ursprung (0), Fluss der Rotation durch die Kappe bei
  drei Höhen, Inhalt der Kappe gegen ein Integral (5,33 und 9,04), Draht. Figuren in zwei Reglerstellungen
  gesehen: Die beiden Beschriftungen unter der räumlichen Figur lagen auf dem Boden des Würfels → tiefer gesetzt,
  Figur höher gemacht; in der Vorschau noch einmal angesehen.
- Gemessen bei 1300, 1000 und 760 Pixeln: 18 Zeilen, nichts verkleinert, 2 Figuren. Erst dann angelegt.
- Stück 2 auf dem Pi angelegt 22:06 (eine Anmeldung, abgemeldet 204): `SATZ_VON_STOKES`, veröffentlicht,
  18 `equationGuids` (`01a22921-92db-7cb8-bd9f-39b4f2ffe7da_de`), Platz 4. Von außen ohne Anmeldung: Plätze 1 bis 4
  stimmen, 64 Seiten im Kern; Seite angesehen: 18 Gleichungen, 2 Figuren gezeichnet, keine Fehler.
  **Stück 2 fertig.**
- Stück 3, Übungsseite geschrieben und ohne Pi geprüft: 19 selbst geschriebene Aufgaben in fünf Typen (Flächen und
  ihr Inhalt, Fluss direkt, Divergenz und Rotation, Satz von Gauß, Green und Stokes), 45 Gleichungen, keine Figur.
  Nachgerechnet: alle 19 Aufgaben (Flüsse und Inhalte über numerische Oberflächenintegrale, Umläufe über
  numerische Kurvenintegrale, Divergenz und Rotation über Differenzen, das Potential über seinen Gradienten, der
  Quader über seine sechs Seiten, das Dreieck über seine drei Kanten). Gemessen mit 38 geöffneten Aufklappern bei
  1300, 1000 und 760 Pixeln: 45 Zeilen, nichts verkleinert. Ein doppelter Rechenschritt in Aufgabe 16 ersetzt,
  danach noch einmal gemessen. Erst dann angelegt.
- Stück 3 auf dem Pi angelegt 22:12 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_VEKTORANALYSIS`, veröffentlicht,
  45 `equationGuids` (`01a22927-1b02-785c-bdaa-6c5cf6195844_de`), Platz 5, Art `EXERCISE`. Von außen ohne
  Anmeldung: Plätze 1 bis 5 stimmen, 65 Seiten im Kern, 13 Übungsseiten, Analysis 2 hat 27 Seiten; Seite
  angesehen: 13 Gleichungen (die Aufgabenstellungen; die Lösungen sind zugeklappt), keine Fehler.
  **Stück 3 fertig.**
- NICHT gesehen (alle drei Seiten): Regler auf dem Pi bewegt, Aufklapper auf dem Pi geöffnet, die Nummern 5.5.3 bis
  5.5.5 und das Symbol „Übung“ in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 22:14** (drei Seiten; Unterkapitel 5 „Vektoranalysis“ ist mit fünf Seiten vollständig). Als Nächstes
  Unterkapitel 6 „Gewöhnliche Differentialgleichungen“ (id 56, leer), zuerst „Trennung der Variablen“.

## 2026-11-29 21:41 – Analysis 2, Unterkapitel 5: „Oberflächenintegrale und Fluss“, danach „Divergenz und Rotation“

- Ansage: „mach weiter“ (auf meinen Bericht: „Als Nächstes kommt das fünfte Unterkapitel, „Vektoranalysis“. Ich würde
  mit „Oberflächenintegrale und Fluss“ anfangen, weil die Sätze von Gauß und Stokes darauf aufbauen; danach
  „Divergenz und Rotation“, die beiden Sätze und eine Übungsseite.“)
- Plan, zwei Stücke im Unterkapitel `VEKTORANALYSIS` (id 55, noch leer), jedes für sich fertig; erst messen, das
  Ergebnis ansehen, dann anlegen:
  1. `OBERFLAECHENINTEGRALE_UND_FLUSS`, Platz 1: parametrisierte Flächen (Graph, Kugel, Zylinder), Tangentenvektoren
     und Normalenvektor als Kreuzprodukt (für die Kugel ausgerechnet), Flächeninhalt, Integral einer Funktion über
     eine Fläche, Fluss eines Vektorfelds mit Figur (gekipptes Flächenstück im gleichmäßigen Feld), Rechenbeispiele
     (Kugel, Feld einer Punktquelle, Halbkugel, Ebene).
  2. `DIVERGENZ_UND_ROTATION`, Platz 2: Nabla, Divergenz als Quellstärke, Rotation als Wirbelstärke, Figur mit
     wählbarem Feld, Rechenregeln (rot grad = 0, div rot = 0, div grad = Δ), Rechenbeispiele, Ausblick Maxwell.
- Stück 1, Seite „Oberflächenintegrale und Fluss“ geschrieben und ohne Pi geprüft (21:44): 16 Gleichungen, 1 räumliche
  Figur (gekipptes Flächenstück im gleichmäßigen Feld mit Normale, Regler für den Kippwinkel, Fluss 4·cos α).
  Nachgerechnet über numerische Oberflächenintegrale mit dem Normalenvektor aus Differenzen: Normalenvektor der
  Kugel, Kugeloberfläche, Schale 5,33, Halbkugelschale πR³, Fluss 4πR³, Punktquelle 4π, Halbkugel πR², Ebene ½.
  Beim Messen wurde die Definition des Flusses bei 760 Pixeln auf 0,96 verkleinert → als Kette gesetzt (ebenso
  das Integral einer Funktion); danach bei 1300, 1000 und 760 Pixeln nichts verkleinert. Figur bei 30° und 75°
  gesehen.
- Stück 1 auf dem Pi angelegt 21:44 (eine Anmeldung, abgemeldet 204): `OBERFLAECHENINTEGRALE_UND_FLUSS`,
  veröffentlicht, 16 `equationGuids` (`01a2290d-acaf-722c-9982-f7a646a5f673_de`), Unterkapitel `VEKTORANALYSIS`
  Platz 1, Art `THEORY`. Von außen ohne Anmeldung angesehen: 16 Gleichungen, Figur gezeichnet, keine Fehler.
  **Stück 1 fertig.**
- Stück 2, Seite „Divergenz und Rotation“ geschrieben und ohne Pi geprüft: 15 Gleichungen, 1 Figur (vier wählbare
  Felder als 24 Pfeile, die mit dem Regler wechseln; dazu Divergenz, Rotation und ein Satz zur Deutung).
  Nachgerechnet über Differenzen: Divergenz und Rotation des Rechenbeispiels, die Punktquelle (Divergenz 0, erste
  Ableitung, Rotation 0), die drei Regeln (rot grad = 0, div rot = 0, div grad = Δ) an beliebigen Funktionen, die
  Werte der vier Felder der Figur. Figur mit Feld 1 und Feld 3 gesehen. Erst gemessen (1300, 1000, 760 Pixel:
  nichts verkleinert), dann angelegt.
- Stück 2 auf dem Pi angelegt 21:47 (eine Anmeldung, abgemeldet 204): `DIVERGENZ_UND_ROTATION`, veröffentlicht,
  15 `equationGuids` (`01a22910-63c8-770b-902f-c80ec124e91b_de`), Platz 2, Art `THEORY`. Von außen ohne Anmeldung
  angesehen: 15 Gleichungen, Figur gezeichnet, keine Fehler.
- NICHT gesehen (beide Seiten): Regler auf dem Pi bewegt, die Nummern 5.5.1 und 5.5.2 in der Übersicht, Handy,
  Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 21:48** (zwei Seiten). Als Nächstes im selben Unterkapitel: „Satz von Gauß“ (Fluss durch eine geschlossene
  Fläche = Integral der Divergenz), „Satz von Stokes“ (mit Green in der Ebene), dann die Übungsseite.

## 2026-11-29 21:27 – Analysis 2, Unterkapitel 4: „Dreifachintegrale“, danach Übungsseite

- Ansage: „mach weiter“ (auf meinen Bericht: „Als Nächstes kommt „Dreifachintegrale“ (Zylinder- und Kugelkoordinaten,
  Masse, Schwerpunkt, Trägheitsmoment), danach die Übungsseite zum Unterkapitel.“)
- Plan, zwei Stücke, jedes für sich fertig; jeweils erst messen, das Ergebnis ansehen, dann anlegen:
  1. `DREIFACHINTEGRALE`, Platz 3: Fubini im Raum (Würfel mit Dichte, Tetraeder), Zylinderkoordinaten (Kegelvolumen,
     Trägheitsmoment des Zylinders), Kugelkoordinaten (Masse mit radialer Dichte, Trägheitsmoment der Kugel,
     Schwerpunkt der Halbkugel, Normierung des Grundzustands von Wasserstoff), welche Koordinaten wann. Figur:
     Volumenstück in Kugelkoordinaten mit Reglern für r und θ. Die Dichte heißt dort μ, weil ρ der Abstand von der
     Achse ist.
  2. `UEBUNGEN_MEHRFACHINTEGRALE`, Platz 4, Art Übung.
- Stück 1, Seite „Dreifachintegrale“ geschrieben und ohne Pi geprüft (21:31): 14 Gleichungen, 1 räumliche Figur
  (Volumenstück in Kugelkoordinaten aus zwölf Kanten, Regler für r und θ, genaues Volumen gegen r² sin θ Δr Δθ Δφ).
  Alle acht Rechenbeispiele numerisch nachgerechnet (Würfel 3/2, Tetraeder 1/6, Kegel, Zylinder ½MR², Kugel mit
  abnehmender Dichte, Kugel ⅖MR², Halbkugel 3R/8, Normierung des Grundzustands). In der Figur stand die Näherung
  zuerst am Eckpunkt (0,13 gegen genau 0,21) → mit r und θ aus der Mitte des Stücks (0,21 gegen 0,21). Beim Messen
  wurde die allgemeine Formel bei 760 Pixeln auf 0,79 verkleinert → ohne geschachtelte Klammern gesetzt; danach
  bei 1300, 1000 und 760 Pixeln nichts verkleinert. Figur in zwei Reglerstellungen gesehen.
- Stück 1 auf dem Pi angelegt 21:31 (eine Anmeldung, abgemeldet 204): `DREIFACHINTEGRALE`, veröffentlicht,
  14 `equationGuids` (`01a22901-8bbc-7be1-9d41-82a404974d22_de`), Platz 3, Art `THEORY`. Von außen ohne Anmeldung
  angesehen: 14 Gleichungen, Figur gezeichnet, keine Fehler. **Stück 1 fertig.**
- Stück 2, Übungsseite geschrieben und geprüft: 14 Aufgaben in vier Typen, 26 Gleichungen, 28 Aufklapper, keine
  Formelfehler. Alle 14 Lösungen numerisch nachgerechnet. Die Probe zu Aufgabe 14 (Ellipse, 27π/2) schlug zuerst
  an: Abweichung genau an der Toleranz, weil die Streifensumme an den Rändern der Ellipse langsam konvergiert;
  feiner gerechnet (Abweichung 2·10⁻⁷) und auf einem zweiten Weg (Polarkoordinaten im Einheitskreis) bestätigt.
  Erst gemessen (1300, 1000, 760 Pixel mit allen Aufklappern offen: nichts verkleinert), dann angelegt.
- Stück 2 auf dem Pi angelegt 21:34 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_MEHRFACHINTEGRALE`, veröffentlicht,
  26 `equationGuids` (`01a22904-1d71-73a6-b48f-26cfa5c5ca1e_de`), Platz 4, Art `EXERCISE`. Von außen ohne Anmeldung
  angesehen: 7 Gleichungen der Aufgabenstellungen sichtbar (sieben Aufgaben haben keine eigene), keine Fehler.
- **Unterkapitel „Mehrfachintegrale“ ist damit vollständig:** drei Theorie-Seiten, eine Übungsseite. Analysis 2
  hat jetzt 22 Seiten in vier vollständigen Unterkapiteln.
- NICHT gesehen: Regler auf dem Pi bewegt, die Nummern und Symbole in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 21:35.** Als Nächstes Unterkapitel 5 „Vektoranalysis“: Divergenz und Rotation, Satz von Gauß, Satz von
  Stokes (mit dem Satz von Green in der Ebene), Übungsseite. Dafür fehlen noch Oberflächenintegrale; sie gehören
  an den Anfang dieses Unterkapitels.

## 2026-11-29 21:15 – Analysis 2, Unterkapitel 4: „Doppelintegrale und der Satz von Fubini“, danach „Transformationsformel“

- Ansage: „mach weiter“ (auf meinen Bericht: „Als Nächstes kommt das vierte, „Mehrfachintegrale“: Doppelintegrale
  und der Satz von Fubini, die Transformationsformel mit Polarkoordinaten, Dreifachintegrale in Zylinder- und
  Kugelkoordinaten, dazu eine Übungsseite.“)
- Plan, zwei Stücke im Unterkapitel `MEHRFACHINTEGRALE` (id 54, noch leer), jedes für sich fertig; jeweils erst
  messen, das Ergebnis ansehen, dann anlegen:
  1. `DOPPELINTEGRALE_UND_FUBINI`, Platz 1: Idee (Säulen addieren; räumliche Figur mit Treppenfläche und Regler),
     Satz von Fubini mit der Deutung über Schnittflächen, Bereiche zwischen zwei Graphen (Figur mit Streifen),
     Rechenbeispiele einschließlich „Reihenfolge vertauschen macht das Integral lösbar“, Anwendungen.
  2. `TRANSFORMATIONSFORMEL`, Platz 2: von der Substitutionsregel zur Formel mit der Funktionaldeterminante,
     Polarkoordinaten (Figur zur Fläche einer Gitterzelle), Rechenbeispiele bis zum Gauß-Integral, Ellipse.
- Stück 1, Seite „Doppelintegrale und der Satz von Fubini“ geschrieben und ohne Pi geprüft (21:18): 14 Gleichungen,
  2 Figuren (räumlich: Säulen als Treppenfläche unter der Fläche, Regler für die Zahl der Säulen, Summe gegen den
  genauen Wert; eben: Bereich zwischen Parabel und Gerade mit verschiebbarem Streifen). Alle Integrale numerisch
  nachgerechnet (8; die Säulensummen 8 + 1/n² für n = 1 bis 8; Schnittfläche; (e² − 1)/2; 1/24 in beiden
  Reihenfolgen; (e − 1)/2; Schwerpunkt). Räumliche Figur zuerst zu groß (ragte in die Texte) → Höhe auf zwei
  Drittel gestaucht. Figuren in je zwei Reglerstellungen gesehen. Gemessen bei 1300, 1000 und 760 Pixeln: nichts
  verkleinert.
- Stück 1 auf dem Pi angelegt 21:18 (eine Anmeldung, abgemeldet 204): `DOPPELINTEGRALE_UND_FUBINI`, veröffentlicht,
  14 `equationGuids` (`01a228f5-a001-7fc9-83d7-888c15358570_de`), Unterkapitel `MEHRFACHINTEGRALE` Platz 1, Art
  `THEORY`. Von außen ohne Anmeldung angesehen: 14 Gleichungen, beide Figuren gezeichnet, keine Fehler.
  **Stück 1 fertig.**
- Stück 2, Seite „Transformationsformel und Polarkoordinaten“ geschrieben und ohne Pi geprüft: 14 Gleichungen,
  1 Figur (Zelle im Polargitter, Regler für den Radius, genaue Fläche gegen die Näherung r·Δr·Δφ). Alle Integrale
  numerisch nachgerechnet (Kreisfläche; 8π in Polar- und in kartesischen Koordinaten; Paraboloid 8π; halbe
  Kreisscheibe 2R³/3; Gauß-Integral √π; Ellipse πab), dazu die Zahlen der Figur. Ein Verweis in einen zugeklappten
  Aufklapper der Übungsseite durch die Nummer der Aufgabe ersetzt. Figur bei r = 1,5 und 3 gesehen. Erst gemessen
  (1300, 1000, 760 Pixel: nichts verkleinert), dann angelegt.
- Stück 2 auf dem Pi angelegt 21:21 (eine Anmeldung, abgemeldet 204): `TRANSFORMATIONSFORMEL`, veröffentlicht,
  14 `equationGuids` (`01a228f8-64a1-7a0e-88b5-bd0e3acae186_de`), Platz 2, Art `THEORY`. Von außen ohne Anmeldung
  angesehen: 14 Gleichungen, Figur gezeichnet, keine Fehler.
- NICHT gesehen (beide Seiten): Regler auf dem Pi bewegt, die Nummern 5.4.1 und 5.4.2 in der Übersicht, Handy,
  Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 21:22** (zwei Seiten). Als Nächstes im selben Unterkapitel: „Dreifachintegrale“ (Fubini im Raum, Zylinder-
  und Kugelkoordinaten, Masse, Schwerpunkt, Trägheitsmoment), dann die Übungsseite.

## 2026-11-29 21:03 – Analysis 2, Unterkapitel 3: „Gradientenfelder und Potential“, danach Übungsseite

- Ansage: „mach weiter“ (auf meinen Bericht: „Als Nächstes kommt „Gradientenfelder und Potential“: woran man einem
  Feld ansieht, ob die Arbeit vom Weg abhängt. Die beiden Beispielpaare von eben laufen genau darauf zu. Danach
  folgt die Übungsseite zum Unterkapitel.“)
- Plan, zwei Stücke, jedes für sich fertig:
  1. `GRADIENTENFELDER_UND_POTENTIAL`, Platz 3: Hauptsatz für Kurvenintegrale mit Beweis; drei gleichwertige
     Eigenschaften (Gradientenfeld, wegunabhängig, geschlossene Wege geben null); der Test ∂P/∂y = ∂Q/∂x und wann er
     ausreicht (Gegenbeispiel mit Loch); Potential ausrechnen als Rezept mit zwei Beispielen; Physik (konservative
     Kraft, potentielle Energie). Zwei Figuren mit demselben Aufbau: Weg mit verschiebbarer Ecke in einem
     Gradientenfeld (Arbeit bleibt gleich) und im Feld (−y, x) (Arbeit ändert sich).
  2. `UEBUNGEN_KURVEN_UND_KURVENINTEGRALE`, Platz 4, Art Übung.
- Stück 1, Seite „Gradientenfelder und Potential“ geschrieben und geprüft: 12 Gleichungen, 2 Figuren (Weg von A
  nach B über eine Ecke, die der Regler hebt und senkt, im Feld (y, x) und im Feld (−y, x), jeweils mit der Arbeit
  über die Strecke und über die Ecke). Nachgerechnet: beide Figuren durch numerische Kurvenintegrale (0,75 über jede
  Ecke; −0,75 und −3·h), das Feld mit Loch (Bedingung erfüllt, Umlauf 2π, Umlauf ohne den Ursprung 0), das
  Potential des Rechenbeispiels (Gradient, Integral 13 über zwei Wege), das Beispiel im Raum.
- **Mein Fehler im Ablauf:** Ich habe das Anlegen (21:06) im selben Befehl wie das Messen gestartet; das Messen
  zeigte danach eine Zeile bei 760 Pixeln auf 0,96 verkleinert (Potential als „φ = Integral = Ergebnis“). Die Seite
  stand also wenige Minuten mit dieser Zeile auf dem Pi. Als Kette gesetzt, neu gemessen (1300, 1000, 760: nichts
  verkleinert), Seite auf dem Pi geändert (21:07, eine Anmeldung, abgemeldet 204) und den Inhalt zurückgelesen: gleich
  dem berichtigten. Künftig wieder: erst messen, dann anlegen.
- Stück 1 auf dem Pi: `GRADIENTENFELDER_UND_POTENTIAL` (`01a228ea-36be-7833-ab57-7a9a7fcb57ab_de`), Platz 3, Art
  `THEORY`, 12 `equationGuids`. Von außen ohne Anmeldung angesehen: 12 Gleichungen, beide Figuren gezeichnet, keine
  Fehler. **Stück 1 fertig.**
- Stück 2, Übungsseite geschrieben und geprüft: 14 Aufgaben in fünf Typen, 26 Gleichungen, 28 Aufklapper, keine
  Formelfehler. Alle 14 Lösungen numerisch nachgerechnet (Längen über feine Streckenzüge, Integrale und Arbeit
  über numerische Kurvenintegrale, Potentiale über den Gradienten und einen zweiten Weg). Erst gemessen (1300,
  1000, 760 Pixel mit allen Aufklappern offen: nichts verkleinert), dann angelegt.
- Stück 2 auf dem Pi angelegt 21:10 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_KURVEN_UND_KURVENINTEGRALE`,
  veröffentlicht, 26 `equationGuids` (`01a228ed-e101-7475-ac01-3bbd7d7cbaec_de`), Platz 4, Art `EXERCISE`. Von
  außen ohne Anmeldung angesehen: 8 Gleichungen der Aufgabenstellungen sichtbar (sechs Aufgaben haben keine eigene
  Gleichung), keine Fehler.
- **Unterkapitel „Kurven und Kurvenintegrale“ ist damit vollständig:** drei Theorie-Seiten, eine Übungsseite.
- NICHT gesehen: Regler auf dem Pi bewegt, die Nummern und Symbole in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, Regel `knowledge-base-module`, Kopie der
  Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 21:10.** Als Nächstes Unterkapitel 4 „Mehrfachintegrale“: Doppelintegrale und Satz von Fubini,
  Transformationsformel (Polarkoordinaten), Dreifachintegrale in Zylinder- und Kugelkoordinaten, Übungsseite.

## 2026-11-29 20:53 – Analysis 2, Unterkapitel 3: „Kurven und Bogenlänge“, danach „Kurvenintegrale“

- Ansage: „mach weiter“ (auf meinen Bericht: „Als Nächstes kommt das dritte, „Kurven und Kurvenintegrale“: Kurven und
  Bogenlänge, Kurvenintegrale (Arbeit entlang eines Wegs), Gradientenfelder und Potential, dazu eine Übungsseite.“)
- Plan, zwei Stücke im Unterkapitel `KURVEN_UND_KURVENINTEGRALE` (id 53, noch leer), jedes für sich fertig:
  1. `KURVEN_UND_BOGENLAENGE`, Platz 1: parametrisierte Kurven mit Beispielen (Strecke, Kreis, Schraubenlinie,
     Graph); Tangentenvektor und Geschwindigkeit (Figur: Ellipse mit Regler, Geschwindigkeitspfeil); Bogenlänge
     über Streckenzüge (Figur: Halbkreis mit Regler für die Zahl der Strecken) und als Integral; vier
     Rechenbeispiele (Kreis, Schraubenlinie, Graph, Zykloide); Länge hängt nicht von der Parametrisierung ab.
  2. `KURVENINTEGRALE`, Platz 2: Integral einer Funktion längs einer Kurve (Masse eines Drahts); Integral eines
     Vektorfelds (Arbeit) mit Figur; Rechenbeispiele, darunter eines, bei dem zwei Wege dasselbe ergeben, und
     eines, bei dem nicht; Eigenschaften (Richtung, Zusammensetzen).
- Stück 1, Seite „Kurven und Bogenlänge“ geschrieben und ohne Pi geprüft (20:55): 13 Gleichungen, 2 Figuren (Ellipse mit
  Regler für t, Tangentenvektor und Tempo; Halbkreis mit Streckenzug, Regler für die Zahl der Strecken und der
  Länge). Alle Längen numerisch über feine Streckenzüge nachgerechnet (Kreis, Schraubenlinie 10π, Graph 14/3,
  Zykloide 8, doppelt so schnell durchlaufener Kreis), dazu die Längen der Streckenzüge (2; 3,06; 3,14). Figuren in
  zwei Reglerstellungen gesehen. Vorschau bei 1300, 1000 und 760 Pixeln: nichts verkleinert.
- Stück 1 auf dem Pi angelegt 20:55 (eine Anmeldung, abgemeldet 204): `KURVEN_UND_BOGENLAENGE`, veröffentlicht,
  13 `equationGuids` (`01a228e0-ae2b-7ec1-93af-9c4cc5c80c3a_de`), Unterkapitel `KURVEN_UND_KURVENINTEGRALE`
  Platz 1, Art `THEORY`. Von außen ohne Anmeldung angesehen: 13 Gleichungen, beide Figuren gezeichnet, keine
  Fehler. **Stück 1 fertig.**
- Stück 2, Seite „Kurvenintegrale“ geschrieben und ohne Pi geprüft: 14 Gleichungen, 1 Figur (Kraftfeld (−y, x) als
  Pfeile, Kreis um (1, 0), Regler für t, zurückgelegter Teil hervorgehoben, Kraft und Wegrichtung im Punkt, Arbeit
  bis dorthin). Alle Integrale numerisch nachgerechnet (Draht 2 und 7,5; Kreis 4,5π samt der Stammfunktion der
  Figur; (y, x) über Strecke und Parabel je 1; (−y, x) über beide Halbkreise π und −π; Schwerkraft −8π·mg). Figur
  bei 60° und 200° gesehen. Vorschau bei 1300, 1000 und 760 Pixeln: nichts verkleinert.
- Stück 2 auf dem Pi angelegt 20:58 (eine Anmeldung, abgemeldet 204): `KURVENINTEGRALE`, veröffentlicht,
  14 `equationGuids` (`01a228e3-948e-73da-939b-04e7e97203e6_de`), Platz 2, Art `THEORY`. Von außen ohne Anmeldung
  angesehen: 14 Gleichungen, Figur gezeichnet, keine Fehler.
- NICHT gesehen (beide Seiten): Regler auf dem Pi bewegt, die Nummern 5.3.1 und 5.3.2 in der Übersicht, Handy,
  Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 21:02** (zwei Seiten). Als Nächstes im selben Unterkapitel: „Gradientenfelder und Potential“ (wann das
  Integral nicht vom Weg abhängt; die beiden Beispiele der Seite „Kurvenintegrale“ laufen darauf zu), dann die
  Übungsseite; danach Unterkapitel 4 „Mehrfachintegrale“.

## 2026-11-29 20:44 – Analysis 2, Unterkapitel 2: „Implizite Funktionen und Umkehrsatz“, danach zweite Übungsseite

- Ansage: „mach weiter“ (auf meinen Bericht: „Als Nächstes kommt „Implizite Funktionen und Umkehrsatz“, danach eine
  zweite Übungsseite (totale Ableitung, Taylor, Extrema, Lagrange). Damit wäre das zweite Unterkapitel vollständig.“)
- Plan, zwei Stücke, jedes für sich fertig:
  1. `IMPLIZITE_FUNKTIONEN_UND_UMKEHRSATZ`, Platz 7 (vor den Übungen): der Kreis als Beispiel (wo lässt sich nach y
     auflösen; Figur mit Regler), Satz über implizite Funktionen mit der Formel y′ = −F_x/F_y und ihrer Herleitung,
     implizit ableiten an drei Beispielen (Kreis; x³ + y³ = 3xy mit Figur; y + ln y = x samt Näherung zweiter
     Ordnung), Flächen F(x, y, z) = 0, Umkehrsatz als Sonderfall mit Anschluss an „Jacobi-Matrix“.
  2. `UEBUNGEN_NAEHERUNG_UND_EXTREMA`, ans Ende (Platz 9), Art Übung: Aufgaben zu Tangentialebene und totalem
     Differential, Taylor, Extrema, Lagrange, impliziten Funktionen.
- Stück 1, Seite „Implizite Funktionen und Umkehrsatz“ geschrieben und ohne Pi geprüft (20:47): 15 Gleichungen,
  2 Figuren (Kreis mit Fenster um den Punkt, Tangente und Regler; kartesisches Blatt mit Tangente, senkrechter
  Tangente und Kreuzungspunkt). Nachgerechnet: Steigung am Kreis; Punkt, Ableitungen und Steigung 0,8 am Blatt
  (auch numerisch über die gelöste Kurve); der Punkt mit senkrechter Tangente; g′ = ½ und g″ = ⅛ für
  y + ln y = x; Kugel und ihre Tangentialebene. **Die Probe fand einen Fehler in meinem Text:** Als „genauen
  Wert“ bei x = 1,2 hatte ich 1,1024 geschrieben; richtig ist 1,10246 (gerundet 1,1025). Berichtigt. Figur 1 bei
  55° und 0° gesehen. Vorschau bei 1300, 1000 und 760 Pixeln: nichts verkleinert.
- Stück 1 auf dem Pi angelegt 20:47 (eine Anmeldung, abgemeldet 204): `IMPLIZITE_FUNKTIONEN_UND_UMKEHRSATZ`,
  veröffentlicht, 15 `equationGuids` (`01a228d9-50ce-7753-885d-3bb8192a68b6_de`), in derselben Anmeldung auf Platz 7
  gesetzt (200). Von außen ohne Anmeldung angesehen: 15 Gleichungen, beide Figuren gezeichnet, keine Fehler.
  **Stück 1 fertig.**
- Stück 2, Übungsseite geschrieben und geprüft: 15 Aufgaben in fünf Typen, 38 Gleichungen, 30 Aufklapper, keine
  Formelfehler. Alle 15 Lösungen numerisch nachgerechnet (Ableitungen über Differenzen, Extrema durch Absuchen,
  implizite Funktionen über die numerisch gelöste Gleichung). Vorschau bei 1300, 1000 und 760 Pixeln mit allen
  Aufklappern offen: nichts verkleinert.
- Stück 2 auf dem Pi angelegt 20:50 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_NAEHERUNG_UND_EXTREMA`,
  veröffentlicht, 38 `equationGuids` (`01a228dc-333b-76ea-b98d-92b97f693995_de`), Platz 9, Art `EXERCISE`. Von
  außen ohne Anmeldung angesehen: 15 Gleichungen der Aufgabenstellungen sichtbar, keine Fehler.
- **Unterkapitel „Mehrdimensionale Differentialrechnung“ ist damit vollständig:** sieben Theorie-Seiten (Plätze 1
  bis 7) und zwei Übungsseiten (8 und 9).
- NICHT gesehen: Regler auf dem Pi bewegt, die Nummern und Symbole in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 20:51.** Als Nächstes Unterkapitel 3 „Kurven und Kurvenintegrale“: Kurven und Bogenlänge, Kurvenintegrale
  (über Skalar- und Vektorfelder), Gradientenfelder und Potential, Übungsseite.

## 2026-11-29 20:32 – Analysis 2, Unterkapitel 2: „Hesse-Matrix und Extrema“, danach „Extrema mit Nebenbedingungen“

- Ansage: „mach weiter“ (auf meinen Bericht: „Als Nächstes kommt „Hesse-Matrix und Extrema“ (Minimum, Maximum oder
  Sattel aus der quadratischen Näherung), danach „Extrema mit Nebenbedingungen (Lagrange)“.“)
- Plan, zwei Stücke, jedes für sich fertig:
  1. `HESSE_MATRIX_UND_EXTREMA`, Platz 5 (hinter Taylor, vor den Übungen): notwendige Bedingung Gradient null;
     die quadratische Form entscheidet (positiv definit, negativ definit, indefinit; räumliche Figur mit Reglern
     für a, b, c); Kriterium mit der Determinante für zwei Veränderliche samt Herleitung (quadratisch ergänzen);
     Eigenwerte und Anschluss an die Lineare Algebra; Vorgehen; drei Rechenbeispiele (darunter x³ + y³ − 3xy mit
     Figur und der Fall Determinante null); Rand bei kompakten Mengen.
  2. `EXTREMA_MIT_NEBENBEDINGUNGEN`, Platz 6: Idee (Höhenlinie berührt die Kurve, Gradienten parallel; Figur),
     Lagrange-Bedingungen und Lagrange-Funktion, drei Rechenbeispiele, Bedeutung von λ, Grenzen des Verfahrens.
- Stück 1, Seite „Hesse-Matrix und Extrema“ geschrieben und ohne Pi geprüft (20:34): 14 Gleichungen, 2 räumliche
  Figuren (quadratische Form mit Reglern für a, b, c und dem Urteil; x³ + y³ − 3xy mit Sattel, Minimum und zwei
  Schnitten). Nachgerechnet: quadratische Ergänzung an 2000 Zufallswerten; das Kriterium mit der Determinante
  gegen direktes Abtasten der Form in allen 729 Fällen eines Gitters (eine erste, zu grobe Probe schlug bei
  Determinante null an: die Nullrichtung lag nicht auf dem Abtastgitter; mit berichtigter Probe 0 Abweichungen);
  Eigenwerte gegen Determinante und Spur; alle drei Rechenbeispiele; die Schnitte der Figur; der Rand 4 − 4 cos t.
  Figur 1 als Schüssel und als Sattel gesehen. Vorschau: Ergebnis in der nächsten Zeile.
- Vorschau bei 1300, 1000 und 760 Pixeln: nichts verkleinert. Stück 1 auf dem Pi angelegt 20:35 (eine Anmeldung,
  abgemeldet 204): `HESSE_MATRIX_UND_EXTREMA`, veröffentlicht, 14 `equationGuids`
  (`01a228cd-cb65-77e8-bc08-12de28f3753e_de`), in derselben Anmeldung auf Platz 5 gesetzt (200). Von außen ohne
  Anmeldung angesehen: 14 Gleichungen, beide Figuren gezeichnet, keine Fehler. **Stück 1 fertig.**
- Stück 2, Seite „Extrema mit Nebenbedingungen“ geschrieben und ohne Pi geprüft: 11 Gleichungen, 1 Figur (Kreis,
  Punkt mit Regler für den Winkel, Höhenlinie durch den Punkt, beide Gradienten; Urteil „parallel“ oder „nicht
  parallel“). Alle vier Rechenbeispiele durch Absuchen nachgerechnet (Kreis ±√2; Ellipse ±2 in (±2, ±1); Rechteck
  5 × 5 mit λ = 2,5 und dem Zuwachs 2,56; Ebene: Punkt (1, 2, 2), Abstand 3). Figur zuerst mit verdecktem Pfeil
  und Höhenlinie durch die Legende → neu angeordnet (Texte unter dem Bild, eigene kurze Achsen, Pfeile
  verschieden lang); bei 100° und 45° gesehen. Vorschau bei 1300, 1000 und 760 Pixeln: nichts verkleinert.
- Stück 2 auf dem Pi angelegt 20:39 (eine Anmeldung, abgemeldet 204): `EXTREMA_MIT_NEBENBEDINGUNGEN`,
  veröffentlicht, 11 `equationGuids` (`01a228d1-b1aa-7c6b-b4f9-743873bbf202_de`), in derselben Anmeldung auf Platz 6
  gesetzt (200). Reihenfolge im Unterkapitel: Partielle Ableitungen, Totale Ableitung, Jacobi-Matrix, Taylor,
  Hesse-Matrix und Extrema, Extrema mit Nebenbedingungen, Übungen (Platz 7). Von außen ohne Anmeldung angesehen:
  11 Gleichungen, Figur gezeichnet, keine Fehler.
- NICHT gesehen (beide Seiten): Regler auf dem Pi bewegt, die Nummern in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 20:40** (zwei Seiten). Als Nächstes: „Implizite Funktionen und Umkehrsatz“ (Platz 7), dann die Übungsseite
  zu totaler Ableitung, Taylor, Extrema und Lagrange; damit wäre Unterkapitel 2 vollständig.

## 2026-11-29 20:22 – Analysis 2, Unterkapitel 2: „Totale Ableitung und Tangentialebene“

- Ansage: „weiter“ (auf meinen Bericht: „Als Nächstes geht es im zweiten Unterkapitel weiter. Dort fehlen noch „Totale
  Ableitung und Tangentialebene“, „Taylor in mehreren Veränderlichen“, „Hesse-Matrix und Extrema“, „Extrema mit
  Nebenbedingungen (Lagrange)“ und „Implizite Funktionen und Umkehrsatz“. Ich fange mit der totalen Ableitung an.“)
- Plan: `TOTALE_ABLEITUNG_UND_TANGENTIALEBENE` in `MATHE/ANALYSIS_ZWEI/MEHRDIMENSIONALE_DIFFERENTIALRECHNUNG`, Art
  Theorie. Die Seite gehört zwischen „Partielle Ableitungen“ (Platz 1) und „Jacobi-Matrix“: nach dem Anlegen über
  das normale Ändern auf Platz 2 setzen; die Übungsseite rückt damit ans Ende. Inhalt: von der Tangente zur
  Tangentialebene (räumliche Figur: Fläche mit Ebene, Regler für den Punkt); Definition „total differenzierbar“
  (Fehler klein gegen den Abstand); was daraus folgt und was nicht (Kette der Begriffe); Kriterium „stetige
  partielle Ableitungen“; Rechenbeispiel Tangentialebene und Näherungswert; Nachweis mit der Definition; totales
  Differential mit Fehlerrechnung am Pendel; Gegenbeispiel √|xy| (Figur) mit Rechnung.
- Seite geschrieben und ohne Pi geprüft (20:24): 16 Gleichungen, 2 räumliche Figuren (Fläche mit Tangentialebene, Regler
  für den Punkt; √|xy| mit dem Knick über der Winkelhalbierenden). Nachgerechnet: Tangentialebene und Näherungswert
  13,1 gegen genau 13,129, Normalenform, Zerlegung im Nachweis, partielle Ableitungen des Pendels und die
  Halb-Prozent-Regel, Rest des Gegenbeispiels 1/√2. Figur 1 in zwei Reglerstellungen gesehen. Vorschau bei 1300,
  1000 und 760 Pixeln: nichts verkleinert. `pi_pflege.py` kann jetzt in derselben Anmeldung den Platz setzen
  (`"places": {pageKey: Platz}`, über das normale Ändern).
- Auf dem Pi angelegt 20:25 (eine Anmeldung, abgemeldet 204): `TOTALE_ABLEITUNG_UND_TANGENTIALEBENE`,
  veröffentlicht, 16 `equationGuids` (`01a228c4-a506-738e-a8f0-bb7fa98cabec_de`), danach in derselben Anmeldung
  über das normale Ändern auf Platz 2 gesetzt (200). Reihenfolge im Unterkapitel jetzt: Partielle Ableitungen,
  Totale Ableitung und Tangentialebene, Jacobi-Matrix, Übungen. Von außen ohne Anmeldung angesehen: 16 Gleichungen,
  beide Figuren gezeichnet, keine Fehler. **Diese Seite fertig.**
- Gleich weiter: `TAYLOR_IN_MEHREREN_VERAENDERLICHEN` (Platz 4, vor den Übungen). Inhalt: Taylor entlang einer
  Geraden (g(t) = f(a + t·h)), daraus die quadratische Näherung; Hesse-Matrix und die Kurzform mit hᵀHh; zwei
  Rechenbeispiele (eˣ·cos y im Ursprung; x²y + 3y² in (1, 2) mit genauem Rest); Größe des Fehlers (Schritt halbiert,
  Fehler ein Achtel); Figur: Funktion, lineare und quadratische Näherung entlang einer Richtung mit Regler.
- Seite „Taylor in mehreren Veränderlichen“ geschrieben und ohne Pi geprüft: 18 Gleichungen, 1 Figur (Funktion,
  lineare und quadratische Näherung entlang einer Richtung, Regler für die Richtung). Nachgerechnet: Zahlen von
  Beispiel 1 (1,0831; Fehler 0,017 und 0,0019; halber Schritt 0,00023, Verhältnis 8,05), alle Ableitungen im
  Ursprung, Beispiel 2 samt genauem Rest h₁²h₂, die Form hᵀHh, Steigung und Krümmung der Figur. Zuerst liefen die
  Kurven durch die Beschriftung und zwei Zeilen wurden bei 760 Pixeln auf 0,94 verkleinert → Kurven auf das
  Bildfeld begrenzt, Zeilen geteilt; danach bei 1300, 1000 und 760 Pixeln nichts verkleinert. Figur bei 0°, 45° und
  90° gesehen.
- Auf dem Pi angelegt 20:29 (eine Anmeldung, abgemeldet 204): `TAYLOR_IN_MEHREREN_VERAENDERLICHEN`, veröffentlicht,
  18 `equationGuids` (`01a228c8-ccfb-77f3-8280-6ce834653a0f_de`), in derselben Anmeldung auf Platz 4 gesetzt (200).
  Reihenfolge jetzt: Partielle Ableitungen, Totale Ableitung und Tangentialebene, Jacobi-Matrix, Taylor in mehreren
  Veränderlichen, Übungen. Von außen ohne Anmeldung angesehen: 18 Gleichungen, Figur gezeichnet, keine Fehler.
- NICHT gesehen (beide Seiten): Regler auf dem Pi bewegt, die Nummern in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regeln
  `knowledge-base-module` und `page-tools-durable-copy`, Kopie der Werkzeuge. Vorgemerkt, nicht committet.
- **Fertig 20:30** (zwei Seiten). Als Nächstes im selben Unterkapitel: „Hesse-Matrix und Extrema“ (Platz 5), dann
  „Extrema mit Nebenbedingungen (Lagrange)“, „Implizite Funktionen und Umkehrsatz“, eine zweite Übungsseite.

## 2026-11-29 20:09 – Analysis 2, Unterkapitel 1: „Stetigkeit in mehreren Veränderlichen“, danach Übungsseite

- Ansage: „und weiter“ (auf meinen Bericht: „Als Nächstes kommt „Stetigkeit in mehreren Veränderlichen“ (mit dem Satz
  vom Maximum und der Begründung der Faustregel), danach die Übungsseite zum Unterkapitel.“)
- Plan, zwei Stücke, jedes für sich fertig:
  1. `STETIGKEIT_IN_MEHREREN_VERAENDERLICHEN`, Platz 4, Art Theorie: Definition mit ε und δ und mit Folgen;
     Bausteine (Summen, Produkte, Quotienten, Verkettungen); Gegenbeispiel xy/(x² + y²) entlang von Geraden und in
     Polarkoordinaten (räumliche Figur mit Regler für die Richtung); x²y/(x⁴ + y²): entlang jeder Geraden 0, entlang
     der Parabel ½ (Figur mit zwei Gleitpunkten); Stetigkeit nachweisen durch Abschätzen; Vorgehen; Urbilder offener
     Mengen und damit die Faustregel der Seite „Offene und abgeschlossene Mengen“; Satz vom Maximum und Minimum mit
     Beweis und Rechenbeispiel.
  2. `UEBUNGEN_TOPOLOGIE_UND_STETIGKEIT`, Platz 5, Art Übung: Aufgaben zu allen vier Seiten des Unterkapitels.
- Stück 1, Seite „Stetigkeit in mehreren Veränderlichen“ geschrieben und ohne Pi geprüft (20:13): 17 Gleichungen,
  2 Figuren (räumlich: xy/(x² + y²) als Fläche in Polargitter mit Regler für die Richtung, über jeder Geraden eine
  feste Höhe; eben: Parabel und Gerade mit je einem Gleitpunkt und dem Wert von x²y/(x⁴ + y²) dort). Nachgerechnet:
  Werte entlang der Geraden und in Polarkoordinaten, Werte von g entlang Geraden und Parabel, die Abschätzung
  |h| ≤ |y| ≤ r an 5000 Zufallspunkten, Maximum √2 von x + y auf der Kreisscheibe. Figuren in drei
  Reglerstellungen gesehen; die Gleitpunkte nicht verschoben. Vorschau bei 1300, 1000 und 760 Pixeln: nichts
  verkleinert.
- Stück 1 auf dem Pi angelegt 20:14 (eine Anmeldung, abgemeldet 204): `STETIGKEIT_IN_MEHREREN_VERAENDERLICHEN`,
  veröffentlicht, 17 `equationGuids`, Unterkapitel `TOPOLOGIE_UND_STETIGKEIT` Platz 4, Art `THEORY`
  (`01a228ba-94f6-7f55-9626-38490d7aac8d_de`). Von außen ohne Anmeldung angesehen: 17 Gleichungen, beide Figuren
  gezeichnet, keine Fehler. **Stück 1 fertig.**
- Stück 2, Übungsseite geschrieben und geprüft: 20 Aufgaben in sechs Typen, 37 Gleichungen, 40 Aufklapper, keine
  Formelfehler. 19 Lösungen numerisch nachgerechnet (Aufgabe 8, die Strecke in der Ebene, ist eine reine
  Begründung). Vorschau bei 1300, 1000 und 760 Pixeln mit allen Aufklappern offen: nichts verkleinert.
- Stück 2 auf dem Pi angelegt 20:18 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_TOPOLOGIE_UND_STETIGKEIT`,
  veröffentlicht, 37 `equationGuids`, Platz 5, Art `EXERCISE` (`01a228be-8faa-7552-baa7-ba1002b2c85a_de`). Von außen
  ohne Anmeldung angesehen: 20 Gleichungen der Aufgabenstellungen sichtbar, keine Fehler.
- **Unterkapitel „Topologie und Stetigkeit“ ist damit vollständig:** vier Theorie-Seiten und eine Übungsseite auf
  den Plätzen 1 bis 5.
- NICHT gesehen: Regler, Gleitpunkte und ziehbare Punkte auf dem Pi bewegt, die Nummern und Symbole in der
  Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 20:19.** Als Nächstes Unterkapitel 2 „Mehrdimensionale Differentialrechnung“ weiter: „Totale Ableitung und
  Tangentialebene“, „Taylor in mehreren Veränderlichen“, „Hesse-Matrix und Extrema“, „Extrema mit Nebenbedingungen
  (Lagrange)“, „Implizite Funktionen und Umkehrsatz“, Übungsseite.

## 2026-11-29 19:59 – Analysis 2, Unterkapitel 1: „Offene und abgeschlossene Mengen“

- Ansage: „weiter“ (auf meinen Bericht: „Analysis 2 geht von vorn weiter. Die nächste Seite ist „Offene und
  abgeschlossene Mengen“, danach „Folgen und Kompaktheit im ℝⁿ“, „Stetigkeit in mehreren Veränderlichen“ und eine
  Übungsseite zum Unterkapitel.“)
- Plan: `OFFENE_UND_ABGESCHLOSSENE_MENGEN` in `MATHE/ANALYSIS_ZWEI/TOPOLOGIE_UND_STETIGKEIT`, Platz 2, Art Theorie.
  Inhalt: innere Punkte, Randpunkte, äußere Punkte über die ε-Kugel (Figur: Punkt ziehen, Regler für ε); offen und
  abgeschlossen mit Beispielen, „nicht offen“ ist nicht „abgeschlossen“; Beweis „die offene Kugel ist offen“ mit
  der Dreiecksungleichung; Komplement; Vereinigung und Durchschnitt mit je einem Gegenbeispiel; abgeschlossen heißt
  „Grenzwerte bleiben drin“; Faustregel mit < und ≤; Rechenbeispiele (Skizze mit drei Mengen); beschränkt als
  Ausblick auf Kompaktheit. Schreiben, ohne Pi prüfen, anlegen, von außen ansehen, eintragen.
- Seite geschrieben und ohne Pi geprüft (20:02): 13 Gleichungen, 2 Figuren (Kreisscheibe mit ziehbarem Punkt und Regler
  für ε: innerer Punkt, Randpunkt oder äußerer Punkt, und ob die gezeichnete Kugel hineinpasst; Skizze mit drei
  Mengen: offen, abgeschlossen, keins von beiden). Figur 1 mit ε = 0,6 und 1,5 gesehen; die Stellung „Randpunkt“
  nicht (der Punkt lässt sich im Prüfer nicht ziehen). In der Vorschau zuerst eine Zeile bei 760 Pixeln verkleinert
  (Inneres, Rand und Abschluss nebeneinander, 0,87) → als Liste gesetzt; danach bei 1300, 1000 und 760 Pixeln nichts
  verkleinert.
- Auf dem Pi angelegt 20:03 (eine Anmeldung, abgemeldet 204): `OFFENE_UND_ABGESCHLOSSENE_MENGEN`, veröffentlicht,
  13 `equationGuids`, Unterkapitel `TOPOLOGIE_UND_STETIGKEIT` Platz 2, Art `THEORY`
  (`01a228b0-6826-7587-a36f-35ff16d1203c_de`). Von außen ohne Anmeldung angesehen: 13 Gleichungen, beide Figuren
  gezeichnet, keine Fehler. **Diese Seite fertig.**
- Gleich weiter mit der nächsten Seite desselben Unterkapitels: `FOLGEN_UND_KOMPAKTHEIT` (Platz 3). Inhalt: Folgen
  von Punkten und Konvergenz je Komponente (mit der Kette der Normen), Beispiele samt Spirale (Figur mit ε-Kugel:
  nur endlich viele Glieder liegen außerhalb), Cauchy-Folgen und Vollständigkeit, Satz von Bolzano und Weierstraß
  mit Beweisidee (Figur: Folge mit zwei Häufungspunkten), kompakt = jede Folge hat eine in der Menge konvergente
  Teilfolge, im ℝⁿ genau abgeschlossen und beschränkt (beide Richtungen begründet), Rechenbeispiele, Ausblick Satz
  vom Maximum.
- Seite „Folgen und Kompaktheit“ geschrieben und ohne Pi geprüft (20:07): 10 Gleichungen, 2 Figuren (Spirale aus 60
  Folgengliedern mit ε-Kugel und Regler: Zahl der Glieder außerhalb; Folge mit zwei Häufungspunkten in zwei
  Farben). Nachgerechnet: Grenzwert (2, 0, e), Abstand der Spirale 3/√k, die Zahl der Glieder außerhalb für vier
  Werte von ε gegen die Formel der Figur, beide Teilfolgen, die Folgen der Rechenbeispiele. Figur 1 mit ε = 1 und
  1,7 gesehen. In der Vorschau zuerst die Cauchy-Bedingung bei 760 Pixeln auf 0,93 verkleinert → Wortlaut in den
  Satz davor, Gleichung kurz; danach nichts verkleinert (Ergebnis in der nächsten Zeile).
- Auf dem Pi angelegt 20:07 (eine Anmeldung, abgemeldet 204): `FOLGEN_UND_KOMPAKTHEIT`, veröffentlicht,
  10 `equationGuids`, Unterkapitel `TOPOLOGIE_UND_STETIGKEIT` Platz 3, Art `THEORY`
  (`01a228b4-7c1f-79c8-b9f6-941e031b7479_de`). Vorschau davor bei 1300, 1000 und 760 Pixeln: nichts verkleinert.
  Von außen ohne Anmeldung angesehen: 10 Gleichungen, beide Figuren gezeichnet, keine Fehler.
- NICHT gesehen (beide Seiten): ziehbaren Punkt und Regler auf dem Pi bewegt, die Stellung „Randpunkt“ der ersten
  Figur, die Nummern 5.1.2 und 5.1.3 in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 20:08** (zwei Seiten). Als Nächstes im selben Unterkapitel: „Stetigkeit in mehreren Veränderlichen“, dann die
  Übungsseite; danach Unterkapitel 2 weiter (totale Ableitung, Taylor, Extrema, Lagrange, implizite Funktionen).

## 2026-11-29 19:45 – Wasserstoffatom, danach Gliederung von Analysis 2 anlegen und von vorn füllen

- Ansage: „mach erstmal so“ (auf meine zwei Rückfragen: „1. Soll ich diese Gliederung so anlegen, oder weicht deine
  Vorlesung davon ab …? 2. Was zuerst: das Wasserstoffatom … oder gleich Analysis 2 füllen? Ich würde erst das
  Wasserstoffatom schreiben, weil dann die Reihe abgeschlossen ist, und danach Analysis 2 von vorn.“)
- Verstanden als: Gliederung wie vorgeschlagen (vorläufig, „erstmal“), Reihenfolge wie empfohlen.
- Plan in drei Stücken, jedes für sich fertig:
  1. Seite `WASSERSTOFFATOM` in `PHYSIK/QUANTENMECHANIK`, Platz 4: Radialgleichung mit u = r·R als Gleichung in
     einer Veränderlichen mit effektivem Potential; Bohr-Radius und Rydberg-Energie als Einheiten; Ansatz
     ρ^(ℓ+1)·e^(−κρ) einsetzen und Koeffizienten vergleichen (Grundzustand, −13,6 eV); alle Energien −E_R/n² (die
     Rekursion zum Aufklappen); Zahl der Zustände n²; Spektrallinie als Zahlenbeispiel; Radialfunktionen und
     radiale Aufenthaltswahrscheinlichkeit (Maximum beim Bohr-Radius); Orbitale als Produkt. Figuren: effektives
     Potential mit Energiestufen, radiale Wahrscheinlichkeit (1s bis 3d), Wellenfunktion über der x-z-Ebene.
  2. Gliederung von Analysis 2 auf dem Pi: fünf neue Unterkapitel, Reihenfolge 1 Topologie des ℝⁿ und Stetigkeit,
     2 Mehrdimensionale Differentialrechnung (gibt es), 3 Kurven und Kurvenintegrale, 4 Mehrfachintegrale,
     5 Vektoranalysis, 6 Gewöhnliche Differentialgleichungen.
  3. Analysis 2 von vorn: erste Seite im Unterkapitel 1.
- Stück 1, Seite „Wasserstoffatom: Radialgleichung und Orbitale“ geschrieben und ohne Pi geprüft (19:50):
  30 Gleichungen, 1 Aufklapper (Rekursion für alle Zustände), 3 Figuren (effektives Potential mit erlaubten
  Energien und Regler für ℓ; radiale Aufenthaltswahrscheinlichkeit 1s bis 3d; Betrag der Wellenfunktion über der
  x-z-Ebene für 1s, 2s, 2p_z, 3s, 3p_z, 3d_z²). Nachgerechnet mit den Naturkonstanten: a₀ = 0,529 · 10⁻¹⁰ m,
  E_R = 13,598 eV, Linie 3 → 2 mit 1,889 eV und 656,5 nm; Normierung aller sechs Radialfunktionen, alle sechs lösen
  die Gleichung mit ε = −1/n²; Umformung mit u = r·R; Ansatz (Ableitungen, Koeffizientenvergleich); Rekursion am 3s;
  Maximum bei a₀, Mittel 1,5 a₀; ψ₁₀₀ und ψ₂₁₀ als Produkt. Figuren in drei Reglerstellungen gesehen. Vorschau bei
  1300, 1000 und 760 Pixeln: nichts verkleinert. Gelernt: In einer Funktion der Figur sind Zuweisungen an
  Hilfsgrößen nicht erlaubt (Fehler „Invalid left-hand side of assignment“) → verschachtelte Funktionen; die Achsen
  der räumlichen Ansicht lassen sich mit `<< xAxis: << name: 'x' >>, … >>` benennen.
- Stück 1 auf dem Pi angelegt 19:50 (eine Anmeldung, abgemeldet 204): `WASSERSTOFFATOM`, veröffentlicht,
  30 `equationGuids`, `PHYSIK/QUANTENMECHANIK` Platz 4, Art `THEORY`. Von außen ohne Anmeldung angesehen: 27
  Gleichungen sichtbar (3 im Aufklapper), alle drei Figuren gezeichnet, keine Fehler. **Stück 1 fertig.**
- Stück 2 auf dem Pi 19:51 (eine Anmeldung, abgemeldet 204): Unterkapitel von `MATHE/ANALYSIS_ZWEI` angelegt,
  `knowledge_section` ids 52 `TOPOLOGIE_UND_STETIGKEIT` „Topologie und Stetigkeit“, 53 `KURVEN_UND_KURVENINTEGRALE`,
  54 `MEHRFACHINTEGRALE`, 55 `VEKTORANALYSIS`, 56 `GEWOEHNLICHE_DIFFERENTIALGLEICHUNGEN`; Reihenfolge mit einer
  Anfrage gesetzt (`PUT /api/admin/knowledge-section/listing-position`, 200): 52, 50, 53, 54, 55, 56. Ohne
  Anmeldung nachgelesen: Plätze 1 bis 6 stimmen. Die drei vorhandenen Seiten heißen damit 5.2.1 bis 5.2.3.
  Neues Werkzeug `pi_gliederung.py` (anlegen und ordnen, neu startbar). **Stück 2 fertig 19:52.**
- Stück 3, Seite „Norm und Metrik“ geschrieben und ohne Pi geprüft (19:56): 22 Gleichungen, 1 Aufklapper (Beweis der
  Dreiecksungleichung über Cauchy und Schwarz), 2 Figuren (Dreiecksungleichung mit zwei ziehbaren Vektoren;
  Einheitskreise der p-Normen mit Regler für p und ziehbarem Punkt mit seinen vier Normen). Nachgerechnet:
  Beispiele, die Kette ‖·‖∞ ≤ ‖·‖₂ ≤ ‖·‖₁ ≤ n‖·‖∞ an 5000 Zufallsvektoren, p-Norm für p = 1, 2 und große p,
  Kurve der Figur, beide Gegenbeispiele, diskrete Metrik. Figur 2 für p = 1, 2 und 8 gesehen. Vorschau bei 1300,
  1000 und 760 Pixeln: nichts verkleinert.
- Stück 3 auf dem Pi angelegt 19:56 (eine Anmeldung, abgemeldet 204): `NORM_UND_METRIK`, veröffentlicht,
  22 `equationGuids`, `MATHE/ANALYSIS_ZWEI/TOPOLOGIE_UND_STETIGKEIT` Platz 1 (in der Übersicht also 5.1.1), Art
  `THEORY`. Von außen ohne Anmeldung angesehen: 20 Gleichungen sichtbar (2 im Aufklapper), beide Figuren
  gezeichnet, keine Fehler.
- NICHT gesehen (alle drei Stücke): Regler und ziehbare Punkte auf dem Pi selbst bewegt (andere Stellungen nur im
  Prüfer), die Nummern in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 19:57** (Stücke 1 bis 3). Der Auftrag „Analysis 2 von vorn füllen“ läuft weiter; als Nächstes im
  Unterkapitel „Topologie und Stetigkeit“: „Offene und abgeschlossene Mengen“, dann „Folgen und Kompaktheit im ℝⁿ“,
  dann „Stetigkeit in mehreren Veränderlichen“, dann eine Übungsseite.

## 2026-11-29 19:33 – Seite „Kugelflächenfunktionen“; Frage zu Analysis 2

- Ansage: „ja mach diese punkte! warst du eigentlich ernsthaft schon fertig mit analysis 2“ (auf meinen Vorschlag:
  „Als Nächstes würde ich „Kugelflächenfunktionen“ schreiben: die θ-Gleichung lösen, die Funktionen für ℓ = 0, 1, 2
  angeben und sie als drehbare räumliche Figuren zeigen. Das sind dann schon die Formen der s-, p- und d-Orbitale.“)
- Zur Frage (sofort beantwortet): Nein. In Analysis 2 stehen nur ein Unterkapitel und drei Seiten (das Stück um die
  Jacobi-Matrix). Der Rest der Gliederung ist nicht angelegt; das habe ich in den Berichten nicht deutlich genug
  gesagt. Am Ende dieser Runde: Vorschlag für die Gliederung von Analysis 2 vorlegen, er entscheidet.
- Plan Seite `KUGELFLAECHENFUNKTIONEN` in `PHYSIK/QUANTENMECHANIK`, Platz 3, Art Theorie:
  (1) θ-Gleichung mit x = cos θ zur Legendre-Gleichung umformen, jede Umformung einzeln; (2) Potenzreihenansatz,
  Rekursion, Abbruch nur für ganzes ℓ (Bedingung an den Polen), Legendre-Polynome mit Figur; (3) m ≠ 0: zugeordnete
  Legendre-Funktionen, warum |m| ≤ ℓ; (4) die Funktionen für ℓ = 0, 1, 2 mit Normierung (eine vorgerechnet),
  Eigenwerte von L² und L_z; (5) räumliche Figuren: |Y|² je Richtung (Auswahl per Regler) und die reellen
  Kombinationen p_x, p_y, p_z und die d-Formen mit Vorzeichen in zwei Farben; (6) Probe für Y₂₀ zum Aufklappen.
  Vorher prüfen: Läuft eine räumliche Gitterfläche mit einem Regler mit? Dafür im Prüfer den Regler per Skript
  verstellen (bisher zeigt das Prüfbild nur die Startstellung).
- Prüfer erweitert (19:39): `pruefe_figuren` verstellt mit `REGLER="Figur:Regler=Wert,…"` vor dem Bild die Regler (über
  `setValue` am Zeichenbrett). Probe: Eine räumliche Gitterfläche, deren Radius von einem Regler abhängt, läuft mit
  (Kugel → Hantel → Ring). Damit lassen sich ab jetzt auch andere Reglerstellungen ansehen, nicht nur der Start.
- Seite geschrieben und ohne Pi geprüft: 30 Gleichungen, 1 Aufklapper, 3 Figuren (Legendre-Polynome mit Regler für ℓ;
  |Y|² je Richtung mit Reglern für ℓ und |m|; reelle Kombinationen p und d in zwei Farben). Nachgerechnet:
  Normierung und Orthogonalität aller neun Funktionen bis ℓ = 2, Λ Y = −ℓ(ℓ+1) Y und L_z Y = m Y für alle neun,
  Rekursion (ℓ = 2 und 3), P₀ bis P₄ in der Legendre-Gleichung, zugeordnete Funktionen, Umrechnung der Ableitung,
  p_x und p_y als reelle Kombinationen. Figuren in drei Reglerstellungen gesehen (ℓ = 2, 3, 4; (1,0), (2,1), (1,1)
  mit Hinweis bei zu großem |m|; p_x, d_z², d_xy). Vorschau bei 1300, 1000 und 760 Pixeln: nichts verkleinert.
- Auf dem Pi angelegt 19:39 (eine Anmeldung, abgemeldet 204): `KUGELFLAECHENFUNKTIONEN`, veröffentlicht,
  30 `equationGuids`, `PHYSIK/QUANTENMECHANIK` Platz 3, Art `THEORY`.
- Von außen ohne Anmeldung angesehen (Firefox ohne Fenster, 1300 Pixel): 27 Gleichungen sichtbar (3 im zugeklappten
  Aufklapper), alle drei Figuren gezeichnet, keine Fehler. NICHT gesehen: die Regler auf dem Pi bewegt (die anderen
  Stellungen nur im Prüfer, mit denselben Einstellungen des Zeichenbretts), die Nummer 3.3 in der Übersicht, wie
  flüssig sich die beiden räumlichen Figuren auf einem Handy drehen, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regeln
  `knowledge-base-module` und `page-tools-durable-copy`, Kopie der Werkzeuge. Vorgemerkt, nicht committet.
- Dem Nutzer vorgelegt: was in Analysis 2 fehlt, als Vorschlag für die Gliederung; zwei Rückfragen (Gliederung so
  anlegen? erst Wasserstoffatom oder erst Analysis 2?). Antwort steht aus.
- **Fertig 19:40.**

## 2026-11-29 19:25 – Seite „Schrödinger-Gleichung in Kugelkoordinaten“

- Ansage: „mach“ (auf meinen Vorschlag: „Als Nächstes würde ich „Schrödinger-Gleichung in Kugelkoordinaten“
  schreiben: den Laplace-Operator in Kugelkoordinaten und die Trennung in Radial- und Winkelteil. Daraus fallen
  danach die Kugelflächenfunktionen heraus.“)
- Plan: `SCHROEDINGER_GLEICHUNG_IN_KUGELKOORDINATEN` in `PHYSIK/QUANTENMECHANIK`, Platz 2, Art Theorie.
  Inhalt: (1) Laplace-Operator in Kugelkoordinaten aus den Längen 1, r, r sin θ der Seite „Zylinder- und
  Kugelkoordinaten“, jeder der drei Beiträge einzeln, zwei Proben (r² und z); (2) Winkelteil Λ abspalten, Ansatz
  ψ = R(r)·Y(θ, φ), jede Umformung einzeln bis „links nur r, rechts nur Winkel“, Trennkonstante ℓ(ℓ+1);
  Winkelgleichung als Eigenwertgleichung, Radialgleichung mit Zentrifugalterm; (3) Winkelteil noch einmal trennen:
  Φ = e^{imφ}, m ganzzahlig, weil sich die Welle um die Achse schließen muss (Figur: Welle auf dem Kreis mit Regler
  für m, auch für nicht erlaubte Werte), θ-Gleichung als Ausgangspunkt der nächsten Seite; Probe mit Y = cos θ.
  Die Masse heißt auf dieser Seite μ, weil m die Quantenzahl wird.
- Seite geschrieben und ohne Pi geprüft (19:29): 25 Gleichungen, 1 Figur (cos(mφ) um einen Kreis aufgetragen, Regler für
  m in Viertelschritten; bei ganzen Zahlen „schließt sich“, sonst roter Sprung bei φ = 0; beide Fälle im Prüfbild
  gesehen). Nachgerechnet: die Formel für Δ in Kugelkoordinaten gegen die kartesische an einer beliebigen Funktion,
  beide Proben (r² → 6, z → 0), die getrennten Gleichungen an einer bekannten Lösung (2p-Zustand im
  Coulomb-Potential: beide Seiten = 2, Radialgleichung in beiden Formen, die Gleichung im Raum), Trennung der
  Winkel an Θ = sin θ, Φ = e^{iφ}, Λ cos θ = −2 cos θ. In der Vorschau zuerst zwei Zeilen bei 760 Pixeln verkleinert
  (Beiträge von r und φ mit Begründung daneben, 0,85 und 0,90) → über zwei Zeilen gesetzt, Begründung in den Text;
  danach bei 1300, 1000 und 760 Pixeln nichts verkleinert.
- Auf dem Pi angelegt 19:29 (eine Anmeldung, abgemeldet 204): `SCHROEDINGER_GLEICHUNG_IN_KUGELKOORDINATEN`,
  veröffentlicht, 25 `equationGuids`, `PHYSIK/QUANTENMECHANIK` Platz 2, Art `THEORY`.
- Von außen ohne Anmeldung angesehen (Firefox ohne Fenster, 1300 Pixel): 25 Gleichungen, Figur gezeichnet, keine
  Fehler. NICHT gesehen: die Nummer 3.2 in der Übersicht, den Regler der Figur auf dem Pi bewegt, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 19:30.** Als Richtung: „Kugelflächenfunktionen“ (θ-Gleichung lösen, Y für ℓ = 0, 1, 2, Bilder als
  räumliche Figur), dann „Wasserstoffatom“ (Radialgleichung, Energien, Orbitale).

## 2026-11-29 19:07 – Physik: Kapitel „Quantenmechanik“, Seite „Schrödinger-Gleichung als Eigenwertgleichung“

- Ansage: „ja mach“ (auf meinen Vorschlag: „Als Nächstes würde ich in Physik das Kapitel „Quantenmechanik“ anlegen und
  die erste Seite schreiben: „Schrödinger-Gleichung als Eigenwertgleichung“. Sie schließt direkt an deine
  Eigenwert-Seiten aus der Linearen Algebra an.“)
- Stand vorher: Arbeitsordner da, Git `e131ab4`, vier Doku-Dateien vorgemerkt, Pi erreichbar. In Physik liegen die
  Seiten bisher direkt im Kapitel (keine Unterkapitel); so auch hier.
- Plan: Kapitel `QUANTENMECHANIK` „Quantenmechanik“ in `PHYSIK` (ohne Unterkapitel, nur das nächste Stück). Seite
  `SCHROEDINGER_GLEICHUNG_ALS_EIGENWERTGLEICHUNG`, Art Theorie: Wellenfunktion und Wahrscheinlichkeit; Operatoren
  (Ort, Impuls, ebene Welle als Eigenfunktion des Impulses); Hamilton-Operator aus der Energie; von der
  zeitabhängigen zur stationären Gleichung Ĥψ = Eψ (jede Umformung einzeln); Gegenüberstellung mit A·v = λ·v;
  Rechenbeispiel unendlich hoher Potentialtopf (Randbedingungen → nur bestimmte Energien, Normierung, Zahlenwert
  für ein Elektron); was die Lineare Algebra dazu sagt (reelle Eigenwerte, senkrechte Eigenfunktionen,
  Überlagerung); Ausblick drei Dimensionen. Figur: ψₙ und |ψₙ|² mit Regler für n, daneben die Energiestufen.
  Schreiben, ohne Pi prüfen (Formeln, Figur, Zahlen, Messen bei 1300/1000/760), anlegen, von außen ansehen.
- Seite geschrieben und ohne Pi geprüft (19:11): 29 Gleichungen, 1 Aufklapper, 1 Figur (Potentialtopf mit Regler für n:
  ψ und |ψ|², daneben die Energiestufen 1, 4, 9, … mal E₁). Nachgerechnet: E₁ = 6,025 · 10⁻²⁰ J = 0,376 eV für ein
  Elektron in 1 nm, Übergang 2 → 1 mit 1,128 eV und 1099 nm; Normierung und Orthogonalität numerisch; −ψ″ = k²ψ;
  Impulsoperator auf die ebene Welle; Produktformel der Sinus. In der Vorschau zuerst eine Zeile bei 760 Pixeln auf
  0,98 verkleinert (Eigenwertgleichung kurz und ausgeschrieben nebeneinander) → in zwei Gleichungen geteilt; danach
  bei 1300, 1000 und 760 Pixeln nichts verkleinert.
- Auf dem Pi angelegt 19:11 (eine Anmeldung, abgemeldet 204): Kapitel `PHYSIK/QUANTENMECHANIK` „Quantenmechanik“
  (`knowledge_section` id 51, Platz 3), Seite `SCHROEDINGER_GLEICHUNG_ALS_EIGENWERTGLEICHUNG` direkt im Kapitel,
  veröffentlicht, 29 `equationGuids`, Platz 1, Art `THEORY`.
- Von außen ohne Anmeldung angesehen (Firefox ohne Fenster, 1300 Pixel): in `/wissen/physik` steht „3
  Quantenmechanik“ mit „3.1 Schrödinger-Gleichung als Eigenwertgleichung“ und dem Symbol für Theorie; die Seite
  zeichnet 28 Gleichungen (die 29. im zugeklappten Aufklapper) und die Figur, keine Fehler. NICHT gesehen: den Regler
  der Figur bewegt (im Prüfbild nur n = 1), Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 19:14.** Als Richtung: Laplace-Operator in Kugelkoordinaten und Trennung der Schrödinger-Gleichung in
  Radial- und Winkelteil, dann Kugelflächenfunktionen, dann Wasserstoffatom und Orbitale.

## 2026-11-29 18:56 – Seite „Zylinder- und Kugelkoordinaten“

- Ansage: „weiter“ (auf meinen Vorschlag: „Als Nächstes würde ich „Zylinder- und Kugelkoordinaten“ schreiben, in
  Mathe → Grundlagen → Koordinaten hinter „Koordinatentransformation“, mit räumlicher Figur. Das ist der erste
  Schritt auf deinem Weg zu den Orbitalen.“)
- Stand vorher: Arbeitsordner da (Laptop seit 18:38 an), Git `e131ab4`, drei Doku-Dateien vorgemerkt, Pi erreichbar.
- Plan: `ZYLINDER_UND_KUGELKOORDINATEN` in `MATHE/GRUNDLAGEN/KOORDINATEN`, Art Theorie, Platz 2. Inhalt: wozu,
  Zylinderkoordinaten (Abstand von der Achse als ρ, damit er sich vom r der Kugel unterscheidet), Kugelkoordinaten
  in der Schreibweise der Physik (θ von der z-Achse, φ in der x-y-Ebene; dieselbe wie auf „Jacobi-Matrix“),
  Umrechnen in beide Richtungen mit Beispielen, Volumenelemente mit Kugelvolumen und Kugeloberfläche, die
  Einheitsvektoren am Punkt (Spalten der Jacobi-Matrix, auf Länge 1 gebracht; gebraucht für Gradient und
  Laplace-Operator auf dem Weg zur Schrödinger-Gleichung), typische Fehler. Figuren räumlich mit Reglern.
  Schreiben, ohne Pi prüfen (Formeln, Figuren, Zahlen, Messen bei 1300/1000/760), anlegen, von außen ansehen.
- Seite geschrieben und ohne Pi geprüft (19:02): 16 Gleichungen, 3 räumliche Figuren mit Reglern (Zylinderkoordinaten
  mit ρ, φ, z; Kugelkoordinaten mit r, θ, φ samt Schatten, Längen- und Breitenkreis; Einheitsvektoren als drei
  Pfeile am Punkt auf einer Gitterkugel). Nachgerechnet: beide Umrechnungsbeispiele ((−1, 1, 2) → φ = 135°;
  (1, 1, √2) → r = 2, θ = φ = 45°), Einheitsvektoren senkrecht und Länge 1, e_r × e_θ = e_φ, Spaltenlängen 1, r,
  r sin θ, die drei Integrale numerisch. In der Vorschau bei 1300, 1000 und 760 Pixeln keine Zeile verkleinert.
  Anschluss an „Koordinatentransformation“ über die GUID ihrer Gleichung „x = r cos φ“ (die Seite stammt aus einem
  älteren Lauf, ihr Skript gibt es nicht mehr).
- Auf dem Pi angelegt 19:02 (eine Anmeldung, abgemeldet 204): `ZYLINDER_UND_KUGELKOORDINATEN`, veröffentlicht,
  16 `equationGuids`, Unterkapitel `KOORDINATEN` Platz 2 (hinter „Koordinatentransformation“), Art `THEORY`.
- Von außen ohne Anmeldung angesehen (Firefox ohne Fenster, 1300 Pixel): 16 Gleichungen, alle drei Figuren
  gezeichnet, keine Fehler; der Verweis auf „Koordinatentransformation“ steht als Link da. NICHT gesehen: die Nummer
  1.2.2 in der Übersicht, das Drehen der Figuren mit der Maus und das Ziehen der Regler (im Prüfbild nur die
  Startstellung), Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/blockcontent.md`, Regel
  `knowledge-base-module`, Kopie der Werkzeuge. Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 19:04.** Als Richtung: Physik → „Quantenmechanik“ (Schrödinger-Gleichung als Eigenwertgleichung usw.); das
  Kapitel ist nicht angelegt.

## 2026-11-29 18:42 – Übungsseite zu partiellen Ableitungen und Jacobi-Matrix

- Ansage: „is gepusht mach weiter“ (auf meinen Vorschlag: „Als Nächstes würde ich die Übungsseite zu beiden Seiten
  schreiben („Übungen: Partielle Ableitungen und Jacobi-Matrix“, mit Ansatz und Lösung zum Aufklappen wie bei der
  Linearen Algebra).“)
- Gepusht ist `e131ab4` („solrmapping16“): gegenüber dem Stand auf dem Pi (`707205d`) nur vier Doku-Dateien, kein
  Code. Also KEIN Bau auf dem Pi.
- **Vorgefunden 18:42: Der Laptop war neu gestartet (4 Minuten an), der Arbeitsordner unter `/tmp` leer.** Alle
  Werkzeuge zum Schreiben und Prüfen der Seiten waren weg (Helfer, Prüfer für Formeln und Figuren, Vorschau,
  Anmeldung am Pi, Pflege-Skript). Pi und Repo sind davon nicht berührt.
- Wiederhergestellt 18:45 aus dem Mitschnitt der Sitzung (letzte Fassung jeder Datei, spätere Nachbesserungen erneut
  angewendet). Beleg: Die beiden Seiten von heute neu erzeugt, ihr Inhalt ist Zeichen für Zeichen der auf dem Pi.
  NICHT wiederhergestellt: die Skripte der älteren Seiten (ihr Inhalt steht auf dem Pi; eine spätere Änderung geht
  vom Inhalt auf dem Pi aus) und das nachgestellte Backend für die Verwaltung (bei Bedarf aus dem Mitschnitt).
- Damit das nicht wieder passiert: Kopie der Werkzeuge dauerhaft unter `~/.local/share/gebieter9k-werkzeuge`
  (`tools`, `pi-bau`, `rettung`), außerhalb des Repos, ohne geheime Werte; nach jeder Änderung an einem Werkzeug
  nachziehen. Regel `page-tools-durable-copy`.
- Plan: `UEBUNGEN_PARTIELLE_ABLEITUNGEN_UND_JACOBI_MATRIX` „Übungen: Partielle Ableitungen und Jacobi-Matrix“ im
  Unterkapitel `MEHRDIMENSIONALE_DIFFERENTIALRECHNUNG`, Art Übung (zum ersten Mal gleich beim Anlegen gesetzt),
  Platz 3. Aufgaben selbst geschrieben, je mit Ansatz und Lösung zum Aufklappen: partielle Ableitungen rechnen,
  Gradient und Richtungsableitung, zweite Ableitungen, Jacobi-Matrix aufstellen und auswerten, lineare Näherung,
  Kettenregel, Funktionaldeterminante (Zylinder- und Kugelkoordinaten), Umkehrbarkeit. Jede Lösung nachrechnen,
  bei 1300/1000/760 Pixeln messen, anlegen, von außen ansehen.
- Seite geschrieben und ohne Pi geprüft (18:52): 16 Aufgaben in sieben Typen, 47 Gleichungen, 32 Aufklapper, keine
  Formelfehler. Alle 16 Lösungen numerisch nachgerechnet (Ableitungen über Differenzenquotienten, Näherungen gegen
  die genauen Werte, Determinante der Kugelkoordinaten samt beiden Unterdeterminanten). In der Vorschau zuerst eine
  Zeile bei 760 Pixeln verkleinert (Matrix der Kugelkoordinaten, 0,75) → als Ganzes gesetzt; danach bei 1300, 1000
  und 760 Pixeln nichts verkleinert. Helfer `write_page` kann jetzt die Art der Seite mitgeben.
- Auf dem Pi angelegt 18:52 (eine Anmeldung, abgemeldet 204): `UEBUNGEN_PARTIELLE_ABLEITUNGEN_UND_JACOBI_MATRIX`,
  veröffentlicht, 47 `equationGuids`, Platz 3, Art `EXERCISE` gleich beim Anlegen mitgegeben und so gespeichert
  (das Anlegen mit Art war bis jetzt ungeprüft; die Vorgabe `THEORY` hatte sich um 17:36 gezeigt).
- Von außen ohne Anmeldung angesehen (Firefox ohne Fenster, 1300 Pixel): Seite zeichnet, 15 Gleichungen der
  Aufgabenstellungen sichtbar, die übrigen in den zugeklappten Aufklappern, keine Fehler. NICHT gesehen: das Symbol
  „Übung“ und die Nummer 5.1.3 in der Übersicht, Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, `docu/solr-cores/KNOWLEDGE.md`, Regeln
  `knowledge-base-module` und `page-tools-durable-copy` (neu). Vorgemerkt mit `git add -A code docu`, nicht committet.
- **Fertig 18:53.**

## 2026-11-29 17:24 – Analysis 2: Partielle Ableitungen und Jacobi-Matrix (zwei Seiten)

- Ansage: „weiter“ (auf meinen Vorschlag von 17:22: „Als Nächstes würde ich die Jacobi-Matrix angehen: ein neues
  Kapitel „Analysis 2“ mit „Partielle Ableitungen“ und „Jacobi-Matrix“, mit Anschluss an „Koordinatentransformation“.“)
- Hintergrund: Wunsch des Nutzers vom Vormittag („jakobimatrix war glaube ich auch ganz wichtig“).
- Plan:
  1. Gliederung: Kapitel `ANALYSIS_ZWEI` „Analysis 2“ in Mathe und darin EIN Unterkapitel
     `MEHRDIMENSIONALE_DIFFERENTIALRECHNUNG` „Mehrdimensionale Differentialrechnung“. Die übrige Gliederung von
     Analysis 2 lege ich nicht ungefragt an (nur das nächste Stück); die Reihenfolge lässt sich jetzt ziehen.
  2. `PARTIELLE_ABLEITUNGEN` „Partielle Ableitungen“: Funktionen mehrerer Veränderlicher, Definition und Rechnen,
     Gradient mit Höhenlinien, zweite Ableitungen und Satz von Schwarz, Warnung (partiell differenzierbar heißt nicht
     stetig). Figuren: Fläche mit Punkt und den beiden Schnittkurven; Höhenlinien mit Gradient zum Ziehen.
  3. `JACOBI_MATRIX` „Jacobi-Matrix“: Abbildungen mit mehreren Komponenten, Definition, beste lineare Näherung,
     Polarkoordinaten (Determinante r und woher das r im Flächenelement kommt), Kettenregel als Matrixprodukt,
     Sonderfälle Gradient und Geschwindigkeit, Umkehrung, Rechenbeispiel. Figur: Polargitter mit den Spalten der
     Jacobi-Matrix als Pfeile.
  Je Seite: schreiben, ohne Pi prüfen (Leser, Formeln, Figuren, Messen bei 1300/1000/760, Zahlen nachrechnen), dann
  beide anlegen (Art: Theorie), von außen ansehen, eintragen.
- Räumliche Figur ausprobiert: `curve3d(view, fx, fy, fz, [a, b])` und Punkte mit berechneten Koordinaten gehen
  (bisher nur Flächen als Gitter, Strecken und Kugeln benutzt). Damit lässt sich eine Fläche mit den beiden
  Schnittkurven durch einen Punkt und deren Tangenten zeichnen.
- Seite 1 „Partielle Ableitungen“ geschrieben und ohne Pi geprüft (17:29): 13 Gleichungen, 2 Figuren (räumlich: Fläche
  f = 3 − x²/4 − y²/2 mit Reglern für den Punkt, Schnittkurven und Tangenten, Steigungen als Zahlen; eben:
  Höhenlinien derselben Funktion mit ziehbarem Punkt, Gradient und Richtung der Höhenlinie). Ableitungen numerisch
  nachgerechnet (alle Beispiele, gemischte zweite Ableitung, Gegenbeispiel xy/(x² + y²)). In der Vorschau bei 1300,
  1000 und 760 Pixeln keine Zeile verkleinert (die Fallunterscheidung als Ganzes gesetzt). Noch NICHT auf dem Pi.
- Seite 2 „Jacobi-Matrix“ geschrieben und ohne Pi geprüft (17:36): 18 Gleichungen, 1 Figur (Polarkoordinaten: Gitter aus
  Kreisen und Strahlen, ziehbarer Punkt, die beiden Spalten der Jacobi-Matrix als Pfeile, kleines Flächenstück mit
  der Fläche 0,5 · 0,3 · r). Nachgerechnet: Jacobi-Matrix des Beispiels in (1, 2) numerisch, lineare Näherung
  (2,45; 5,3; 2,25) gegen genau (2,4805; 5,3025; 2,255), det J = r, J · J⁻¹ = E, Kettenregel (2r, 0). In der
  Vorschau zuerst eine Zeile bei 760 Pixeln verkleinert (Produkt der Kettenregel, 0,84) → in drei Gleichungen
  geteilt; danach bei 1300, 1000 und 760 Pixeln nichts verkleinert. Dabei gefunden und behoben: doppelte Klammern
  um zwei Verweise, zu enge Brüche in der Matrix der Definition, fehlender Abstand nach `\bigl(` (jetzt `\left(`,
  auch auf Seite 1).
- Auf dem Pi angelegt 17:36 (eine Anmeldung, abgemeldet 204): Kapitel `ANALYSIS_ZWEI` „Analysis 2“
  (`knowledge_section` id 49, in Mathe an fünfter Stelle, hinter Lineare Algebra 1), Unterkapitel
  `MEHRDIMENSIONALE_DIFFERENTIALRECHNUNG` (id 50), Seiten `PARTIELLE_ABLEITUNGEN` (Platz 1, 13 Gleichungen) und
  `JACOBI_MATRIX` (Platz 2, 18 Gleichungen), beide veröffentlicht, Art `THEORY` (vom Backend beim Anlegen gesetzt:
  das war das erste echte Anlegen seit dem Feld `pageKind`).
- Von außen ohne Anmeldung angesehen (Firefox ohne Fenster, 1300 Pixel): beide Seiten zeichnen alle Gleichungen und
  alle drei Figuren, keine Fehler. NICHT gesehen: die Nummern 5, 5.1, 5.1.1 und 5.1.2 in der Übersicht (das Bild
  zeigt nur den Anfang der Rubrik; die Plätze stimmen laut Schnittstelle), Handy, Chrome.
- Nachgezogen: `docu/setup.md`, `docu/konzept-wissensdatenbank.md`, Regel `knowledge-base-module`. Vorgemerkt mit
  `git add -A code docu`, nicht committet.
- **Fertig 17:39.** Offen als Richtung: Übungsseite zu partiellen Ableitungen und Jacobi-Matrix; „Analysis 2“ steht
  hinter Lineare Algebra 1 (lässt sich in der Wissensdatenbank ziehen).

## 2026-11-29 17:19 – Art der Seite: Feld im Kern anlegen, Bau auf dem Pi, Übungsseiten markieren

- Ansage: „ist gepusht mach weiter“
- Plan, in dieser Reihenfolge (wie im Eintrag darunter festgehalten): (1) Stand im Git ansehen; (2) Feld `pageKind` im
  Kern `KNOWLEDGE` über den SolrManager anlegen, Vorlage `pageKey`; (3) Backend und Frontend bauen und starten, Log
  ansehen; (4) die sieben Übungsseiten auf `EXERCISE` stellen; (5) von außen ansehen; (6) Feldtabelle in der Doku
  nachtragen, eintragen.
- (1) Gepusht ist `707205d` („solrmapping15“, 17:18): Art der Seite mit Symbol, 20 Dateien; `main` gleich `origin/main`.
- (2) 17:19 unter dem Konto des Nutzers (abgemeldet 204): Der Kern `KNOWLEDGE` hatte 20 Felder, `pageKind` fehlte.
  Angelegt über `POST /api/admin/solr-field` nach der Vorlage `pageKey` (STRING, indexiert, gespeichert, docValues,
  „vom Client“ ja, lesen ab `ANY`, nicht Pflicht), Anzeigename „Art“, Position 20: 201, id 63.
- (3) Pi, 17:20: vorher Last 0,00, 12 GiB RAM verfügbar, Platte 13 %, 44,6 °C. Abgekoppeltes Skript: Images als
  `:vorher` (Backend `dfb8ed27cc39`, Frontend `9bd290b415f2`), `git pull --ff-only` von `dac5ad3` auf `707205d`,
  `backend` gebaut (24 s), `frontend` gebaut (8 s), beide gestartet 17:20:39. Backend: „Started Gebiter9kApplication
  in 16.863 seconds“ (17:20:56), 0 ERROR, 0 WARN; „Solr-Abgleich KNOWLEDGE: 24 Felder in Solr, 0 neu, 0 angepasst“.
  Der neue YAML-Schlüssel greift also. Neue Images: Backend `027c4af3cd97`, Frontend `6fa9d0371ee2`. Danach 49,0 °C,
  `/tmp` leer, Verbindung zu.
- (4) 17:21 unter dem Konto des Nutzers (abgemeldet 204): unbekannte Art `QUATSCH` → 400; die sieben Übungsseiten auf
  `EXERCISE` gestellt, je 200 (Vollständige Induktion, Taylor, Basis und Koordinaten, Basiswechsel bei Abbildungen,
  Determinanten, Eigenwerte und Diagonalisieren, Jordan-Normalform). Danach 7 Seiten mit `EXERCISE`, 26 ohne Feld
  (gelten als Theorie). Welche Seiten Übungsseiten sind, habe ich hier einmal von Hand festgelegt (es sind die sieben,
  die ich als Übungsseiten geschrieben habe); ab jetzt steht es im Feld.
- (5) 17:22 von außen ohne Anmeldung im Firefox ohne Fenster: `/wissen/mathe` mit 7 Symbolen „Übung“ (2.1.3, 2.8.4,
  4.4.3, 4.5.2, 4.6.2, 4.7.5, 4.7.9) und 24 „Theorie“, `/wissen/physik` mit 2 „Theorie“, keine Griffe. Bild gesehen:
  Buch vor Theorieseiten, Klemmbrett mit Haken vor Übungsseiten.
- (6) Feldtabelle in `docu/solr-cores/KNOWLEDGE.md` nachgetragen (Position 20, id 63), private Anleitung ergänzt.
- **Fertig 17:22.** NICHT geprüft: eine Seite mit Art neu anlegen (kein Probe-Dokument im echten Kern angelegt; dass Solr
  das Feld annimmt, zeigen die sieben Änderungen), die Zeile „Art“ im Editor am echten Pi, Handy, Chrome. Doku mit
  `git add` vorgemerkt, nicht committet. Nächster Schritt: wartet auf die Ansage des Nutzers.

## 2026-11-29 16:56 – Übungsseite Eigenwerte; Übungsseiten mit eigenem Symbol kennzeichnen

- Ansage: „ja mach weiter, noch ein nachtrag die übungsseiten bitte einheitlich mit einem eigenen symbol
  kennzeichnen, dass man sofort sieht ob es sich um eine theorie seite oder übungsseite handelt“
- Heißt: (1) Die vorgeschlagene Übungsseite „Übungen: Eigenwerte und Diagonalisieren“ schreiben und hinter
  „Diagonalisierbarkeit“ setzen. (2) Neu: Jede Seite zeigt, ob sie Theorie oder Übung ist; Übungsseiten tragen überall
  dasselbe Symbol.
- Plan:
  1. Inhalt: Seite `UEBUNGEN_EIGENWERTE_UND_DIAGONALISIEREN` (Lineare Algebra 1 → `EIGENWERTE`), elf Aufgaben, ohne Pi
     prüfen (Leser, Formeln, Messen, nachrechnen), anlegen, über das Ändern auf Platz 5 setzen, von außen ansehen.
  2. Symbol: NICHT aus Titel („Übungen: …“) oder Schlagwort ableiten (Regel: Modell nie aus dem Inhalt ableiten),
     sondern die Art der Seite als eigenes Feld des Dokuments führen. Erst lesen, wie Status und Felder heute laufen,
     dann den Bau hier festhalten.
- Schritt 1 fertig: „Übungen: Eigenwerte und Diagonalisieren“, elf Aufgaben in sechs Typen (berechnen bei zwei und
  drei Zeilen, ohne Rechnung, Eigenraum und Vielfachheiten, diagonalisierbar oder nicht auch mit Parameter,
  Diagonalisieren mit Probe und A^k, komplexe Eigenwerte der Drehung), 25 Gleichungen. Jede Lösung nachgerechnet
  (Eigenvektoren, Polynom an vier Stellen, A·S = S·D, A^k für k = 1, 2, 4, 7, A⁴ = (422 203; 406 219)). In der Vorschau
  bei 1300, 1000 und 760 Pixeln mit allen 22 Aufklappern offen keine Zeile verkleinert.
- 16:58 auf dem Pi angelegt (abgemeldet 204): `01a22807-9cde-772b-a471-5561d50e857a_de`
  `UEBUNGEN_EIGENWERTE_UND_DIAGONALISIEREN` (`EIGENWERTE`), zunächst Platz 9. 16:59 über `PUT
  /api/admin/knowledge-page` mit `listingPosition` 5 hinter „Diagonalisierbarkeit“ gesetzt (abgemeldet 204); im Kern
  nachgelesen: 5 Übungen: Eigenwerte, 6 Invariante Unterräume, 7 Jordan-Normalform, 8 Wofür …, 9 Übungen:
  Jordan-Normalform. Von außen gesehen (17:00): die Seite lädt.
- Dabei gelernt: Zwei Anmeldungen im selben 30-Sekunden-Fenster gehen nicht (der Einmalcode gilt nur einmal, die
  zweite bekam 401). Kein blinder zweiter Versuch: nächstes Fenster abgewartet, dann einmal angemeldet. Das
  Anmelde-Werkzeug merkt sich jetzt den benutzten Zeitschritt und wartet von selbst.
- Schritt 2, Bestand gelesen: Der Status einer Seite ist ein Feld mit Enum im Backend (`KnowledgePageStatus`), im
  Frontend je Wert ein Aussehen (`knowledgePageStatusLooks.ts`), im Editor eine Zeile mit Knöpfen. Felder eines Kerns
  legt man im SolrManager an (`POST /api/admin/solr-field`); wie sie heißen, kommt aus der YAML.
- Gebaut nach demselben Muster (`clean compile`, Typprüfung und `npm run build` ohne Fehler):
  - Backend: Enum `KnowledgePageKind` (`THEORY`, `EXERCISE`), YAML `gebiter.knowledge.field.page-kind: pageKind`,
    Feldname in `KnowledgeSolrFieldNames` und im DTO fürs Frontend, Prüfung in `createCheckedFieldValues` (ohne
    Angabe Theorie, unbekannter Wert 400).
  - Frontend: `knowledge/page/knowledgePageKinds.ts` (Arten, Symbol je Art) und `KnowledgePageKindMark.tsx`; Symbol
    vor dem Titel in der Lese-Übersicht, im Reiter „Seiten“ und in der Box „Seiten“ der Gliederung; im Editor die
    Zeile „Art“ mit zwei Knöpfen; beim Anlegen einer Seite die Wahl der Art (Vorgabe Theorie). Stile in `base.css`
    (Abstand) und im Theme (Theorie gedämpft, Übung in Bordeaux).
  - Symbole: Buch (`bi-book`) für Theorie, Klemmbrett mit Haken (`bi-clipboard-check`) für Übung. Der Stift blieb
    außen vor, er steht schon für „bearbeiten“.
- Entscheidung dabei: Auch Theorieseiten tragen ein Symbol. So stehen alle Titel gleich eingerückt, und man sieht bei
  jeder Seite sofort die Art. Eine weitere Art (z. B. Formelsammlung) wäre ein Wert im Enum und ein Eintrag im Frontend.
- Im Firefox ohne Fenster gegen das nachgestellte Backend gesehen (Einzelheiten in `docu/solr-cores/KNOWLEDGE.md`,
  „Getestet“): Lese-Ansicht, beide Listen im Wissensmanager, Umschalten im Editor.
- KEIN Kontextstart gemacht (neuer `@Value`): Er liefe über die Leitung gegen die Datenbank des Pi, und das Internet
  fällt heute immer wieder aus. Schlüssel in der YAML und im `@Value` von Hand abgeglichen; auf dem Pi sichere ich das
  alte Image und sehe mir den Start im Log an.
- Stand 17:05: alles mit `git add` vorgemerkt, NICHT committet.
- **Nächster Schritt: Der Nutzer committet und pusht. Danach auf dem Pi in DIESER Reihenfolge: (1) im SolrManager das
  Feld `pageKind` im Kern `KNOWLEDGE` anlegen (STRING, indexiert, gespeichert, docValues, „vom Client“ ja, lesen ab
  `ANY`; Vorlage: das Feld `pageKey`), BEVOR das neue Backend läuft (es schreibt die Art beim Anlegen immer mit);
  (2) Backend und Frontend bauen und starten, Log ansehen; (3) die sieben Übungsseiten auf `EXERCISE` stellen (sechs
  von vorher und die neue); (4) von außen ansehen; (5) Feldtabelle in `docu/solr-cores/KNOWLEDGE.md` nachtragen.**

## 2026-11-29 16:47 – Ordnen in der Lese-Ansicht: Bau auf dem Pi und Prüfung dort

- Ansage: „aktueller stand ist gepusht, soll ich jetzt eigentlich schon unterkapitel per drag and drop verschieben
  können?“
- Antwort, die sich daraus ergibt: unter `/wissen` erst, wenn das gepushte Frontend auf dem Pi gebaut ist; das mache
  ich jetzt. Im Wissensmanager ging es schon.
- Plan: (a) Stand im Git ansehen; (b) Pi: nur das Frontend bauen und starten; (c) am echten Pi unter `/wissen/mathe`:
  ohne Anmeldung keine Griffe, angemeldet ein Unterkapitel und eine Seite mit der Maus hin und zurück (warten, bis der
  Griff frei ist), Reihenfolge am Ende wie vorher (sonst über die Schnittstelle herstellen), Abmelden mit Wiederholung;
  (d) eintragen.
- (a) Gepusht ist `dac5ad3` („solrmapping14“, 16:46): das Ordnen in der Lese-Ansicht samt Doku; `main` gleich
  `origin/main`.
- (b) Pi, 16:48: vorher Last 0,00, 12 GiB RAM verfügbar, Platte 13 %, 44,6 °C. Abgekoppeltes Skript: Images als
  `:vorher` (Backend `dfb8ed27cc39`, Frontend `894fffe6f50e`), `git pull --ff-only` von `a228a04` auf `dac5ad3`, nur
  `frontend` gebaut (8 s) und gestartet 16:48:26, neues Image `9bd290b415f2`; Backend unverändert. Danach 46,9 °C,
  `/tmp` leer, Verbindung zu.
- (c) 16:49 am echten Pi im Firefox ohne Fenster unter `/wissen/mathe`: ohne Anmeldung 30 Seiten, 0 Griffe;
  angemeldet unter dem Konto des Nutzers 42 Griffe. Mit der MAUS am Griff: Unterkapitel „Vektorräume“ hinter „Lineare
  Abbildungen“ („4.4 Lineare Abbildungen“, „4.5 Vektorräume“; Bild mitten im Ziehen gesehen: Griff links, gezogenes
  Stück hervorgehoben) und zurück, Griff jeweils nach 1,4 s wieder frei. Seite „Basis“ hinter „Koordinaten und
  Basiswechsel“ gezogen und gespeichert (im Kern nachgelesen: 1 Koordinaten und Basiswechsel, 2 Basis). Das
  Zurückziehen der Seite hat mein Prüfskript NICHT ausgeführt (es griff nach dem Text „ Basis“ die falsche Zeile,
  „… und Basiswechsel“); die Seite habe ich deshalb über die Schnittstelle auf Platz 1 zurückgesetzt (200).
  Abgemeldet 204.
- Von außen nachgelesen: Seiten 1 Basis, 2 Koordinaten und Basiswechsel, 3 Übungen; Unterkapitel 1 bis 8 und Kapitel
  1 bis 4 wie vorher.
- **Fertig 16:50.** Der Admin kann unter `/wissen` Kapitel, Unterkapitel und Seiten per Ziehen ordnen. NICHT geprüft: ein
  Kapitel am echten Pi in der Lese-Ansicht ziehen (nur gegen das nachgestellte Backend), Handy, Chrome. Offen beim
  Nutzer: die Gliederung auf das normale Ändern umstellen (Frage vom 15:39 unbeantwortet). Doku mit `git add`
  vorgemerkt, nicht committet.
- 16:53 Rückmeldung des Nutzers: „sauber nun gehts, wie machen wir weiter“. Das Ordnen in der Lese-Ansicht funktioniert
  also bei ihm. Mein Vorschlag (noch KEINE Ansage, nichts angefangen): als Nächstes die Übungsseite „Übungen:
  Eigenwerte und Diagonalisieren“ (Lineare Algebra 1 → Eigenwerte), nach dem Anlegen hinter „Diagonalisierbarkeit“
  auf Platz 5 gesetzt. Als Richtung danach genannt: Jacobi-Matrix (Analysis 2), der Weg zu den Orbitalen (Physik), die
  leeren Unterkapitel 4.1 bis 4.3 und 4.8, als Code die Überschrift mit Nummer auf der geöffneten Seite samt
  „vorige/nächste Seite“ und das Stück zu den Dateien.

## 2026-11-29 16:13 – „ich kann immer noch keine Seiten bzw. Kapitel verschieben“: nachsehen statt annehmen

- Ansage: „ist gepusht, ich kann aber immer noch keine seiten bzw kapitel in der wissensdantenbank  erschieben“
- Was ich weiß: Am echten Pi ließen sich um 15:58 im Wissensmanager, Reiter „Gliederung“, eine Seite und ein
  Unterkapitel mit der Maus verschieben (Firefox ohne Fenster, unter seinem Konto). Was ich NICHT weiß: wo und wie er
  es versucht (im Wissensmanager oder in der Wissensdatenbank unter `/wissen`, dort gibt es kein Ziehen), und ob sein
  Browser den neuen Stand geladen hat.
- Plan: (a) im Zugriffsprotokoll des nginx auf dem Pi nachsehen, welche Aufrufe sein Browser seit 16:01 gemacht hat
  (Verwaltung oder Lese-Ansicht, welcher Stand des Frontends, Antworten auf `PUT`); (b) das gepushte Frontend bauen;
  (c) danach am echten Pi noch einmal mit der Maus ziehen (Kapitel, Unterkapitel, Seite); (d) berichten, was belegt ist.
- (a) Zugriffsprotokoll des nginx (16:13, Kopie danach gelöscht): Sein Firefox hat seit 16:03 nur `/wissen/mathe`
  geladen (16:03, 16:04, 16:10), eine Seite geöffnet (16:11) und `POST /api/share/knowledge-page/resolve` aufgerufen.
  KEIN Aufruf von `/api/admin/knowledge-page/resolve` (den macht nur der Wissensmanager) und kein einziges `PUT`. Er
  hat es also in der Wissensdatenbank selbst versucht; dort ist nichts ziehbar. Geladen war das Frontend von 15:46.
- (b) Pi, 16:14: vorher Last 0,16, 12 GiB RAM verfügbar, Platte 13 %, 44,6 °C. Abgekoppeltes Skript: Images als
  `:vorher` (Backend `dfb8ed27cc39`, Frontend `b2715ad171d5`), `git pull --ff-only` von `fb0d15c` auf `a228a04`
  („solrmapping13“), nur `frontend` gebaut (8 s) und gestartet 16:14:31, neues Image `894fffe6f50e`; Backend
  unverändert. Danach 47,4 °C, `/tmp` leer, Verbindung zu.
- (c) 16:15 am echten Pi im Firefox ohne Fenster: ohne Anmeldung `/wissen/mathe` mit „1.1 Vektoren“ bis „4.7
  Eigenwerte“, „1.0.1 Figuren (Testseite)“, „4.7.6 Jordan-Normalform“. Angemeldet im Reiter „Gliederung“ mit der
  Maus: Seite, Unterkapitel und Kapitel je einen Platz nach unten gezogen, alle drei gespeichert. Die gezogene Seite
  „Basis“ trägt das neue „Geändert“ (die Korrektur greift). Das Zurückziehen griff bei Seite und Unterkapitel NICHT:
  Mein Skript wartete fest 3 Sekunden, der Griff war da noch gesperrt (es wird gespeichert und neu geladen).
- 16:17 zweiter Lauf, der wartet, bis der Griff wieder frei ist: Seite hin (Griff frei nach 0,9 s) und zurück
  (3,1 s), Unterkapitel hin (1,9 s) und zurück (8,9 s), jeweils gespeichert, Reihenfolge am Ende wie vorher. Davor
  die vertauschte Reihenfolge aus dem ersten Lauf über die Schnittstelle wiederhergestellt (Seite 200, Unterkapitel
  200).
- ABGEBROCHEN 16:18: Beim Aufräumen fiel die Namensauflösung aus (Internet weg). Das Skript konnte sich nicht mehr
  abmelden; die Cookies sind mit dem Prozess weg. Es ist also EINE Sitzung unter dem Konto des Nutzers offen
  geblieben, die ich nicht mehr schließen kann; sie endet, wenn ihr Token abläuft. Dem Nutzer sagen.
- Ansagen des Nutzers währenddessen: „die nummern zeigt es nun an aber drag and drop geht noch nciht“ und „so wieder
  internet mach weiter“.
- Heißt: Die Nummern sieht er in der Wissensdatenbank (`/wissen`), und dort will er ziehen. Belegt durch (a). Also
  jetzt bauen: Ziehen direkt in der Lese-Ansicht, nur für den Admin (Kapitel, Unterkapitel, Seiten), mit denselben
  globalen Bausteinen (Griff, Vorschau).
- 16:40 (Internet wieder da) von außen nachgelesen: Seiten in „Vektorräume“ 1 Basis, 2 Koordinaten und Basiswechsel,
  3 Übungen; Unterkapitel 1 bis 8 und Kapitel 1 bis 4 in der alten Reihenfolge. Nichts steht vertauscht.
- Gebaut (Typprüfung und `npm run build` ohne Fehler), nur Frontend:
  - `Knowledge.tsx`: gibt `mayReorder` (Admin) und `reloadKnowledgeBase` mit.
  - `KnowledgePageEntry.tsx` (neu): Eintrag einer Seite, für den Admin mit Griff; für alle anderen unverändert.
  - `KnowledgePageList.tsx` (neu): Seiten eines Orts im Sortier-Bereich; speichert über `changeKnowledgePage` den
    Platz der Seite, an deren Stelle gezogen wurde.
  - `KnowledgeSubChapterSection.tsx` (neu): Unterkapitel mit Griff vor der Überschrift.
  - `KnowledgeChapterBox.tsx`: Unterkapitel im Sortier-Bereich; schickt alle Unterkapitel des Kapitels.
  - `KnowledgeChapterList.tsx` (neu): Kapitel einer Rubrik im Sortier-Bereich, Griff vor dem Titel.
  - global: `ContentBox` mit `titlePrefix` (Stelle vor dem Titel). Stile: Aufbau in `base.css`, Hervorhebung des
    gezogenen Stücks im Theme.
- Im Firefox ohne Fenster gegen das nachgestellte Backend: als Admin 42 Griffe; Seite, Unterkapitel und Kapitel mit
  der Maus gezogen und richtig gespeichert (siehe `docu/solr-cores/KNOWLEDGE.md`, „Getestet“); Bilder mitten im Ziehen
  gesehen; als Besucher 0 Griffe, Ansicht sonst gleich.
- Doku nachgezogen (`KNOWLEDGE.md`, `KnowledgeSection.md`, Konzept).
- Stand 16:45: alles mit `git add` vorgemerkt, NICHT committet. NICHT geprüft: auf dem Pi, Handy, Chrome.
- **Nächster Schritt: Der Nutzer committet und pusht. Danach auf dem Pi nur das Frontend bauen und starten; angemeldet
  unter `/wissen/mathe` eine Seite mit der Maus hin und zurück ziehen (warten, bis der Griff wieder frei ist), ohne
  Anmeldung prüfen, dass keine Griffe da sind. Dabei auf das Abmelden achten: erst abmelden, dann alles andere.**

## 2026-11-29 16:04 – Nummern vor den Überschriften beim Lesen; Kleinigkeiten zur Reihenfolge

- Ansage: „ja die nummer nsollen vor den überschriften stehen. wenn du meinst dass das so übersichtlicher ist, änder
  auch die anderen kleinigkeiten“
- Heißt: (1) In der Wissensdatenbank stehen die Nummern vor den Überschriften: Kapitel „4 Lineare Algebra 1“,
  Unterkapitel „4.7 Eigenwerte“, Seite „4.7.6 Jordan-Normalform“. (2) Die Kleinigkeit mit dem „Geändert“ beim Tausch
  zweier Nachbarn beheben; weitere Kleinigkeiten nach meinem Urteil, wenn es dadurch übersichtlicher wird.
- Plan:
  1. Nummern beim Lesen. Regel: Kapitel zählen in ihrer Rubrik, Unterkapitel in ihrem Kapitel, Seiten in ihrem
     Unterkapitel, jeweils in der Reihenfolge, in der sie dastehen (beim Lesen zählen nur veröffentlichte Seiten).
     Kapitel ohne Unterkapitel: Seiten „3.1“, „3.2“. Stehen in einem Kapitel MIT Unterkapiteln Seiten direkt im
     Kapitel, bekommen sie die 0 an der Stelle des Unterkapitels („1.0.1“), damit sie nicht mit „1.1 Vektoren“
     zusammenfallen. Orte: Übersicht einer Rubrik und eines Kapitels (Titel der ContentBox, Überschrift des
     Unterkapitels, Einträge der Seiten) und die Überschrift der geöffneten Seite.
  2. „Geändert“: Der globale Sortier-Bereich gibt den Key der gezogenen Zeile mit; die Box „Seiten“ ändert genau
     diese Seite. Das Erraten aus zwei Reihenfolgen (`findMovedItem`) fällt weg.
  3. Meine Kleinigkeit dazu: Der Reiter „Seiten“ ordnet seine Liste nach der Gliederung (Rubrik, Kapitel,
     Unterkapitel, Platz). Seit die Plätze je Unterkapitel zählen, stünden sonst alle ersten Seiten vorn, dann alle
     zweiten.
  4. Prüfen (Typprüfung, Bau, Firefox gegen das nachgestellte Backend), Doku, vormerken; nach dem Push des Nutzers
     nur das Frontend auf dem Pi bauen und von außen ansehen.
- Bestand gelesen: Überschriften gibt es in den Übersichten (Kapitel als Titel der ContentBox, Unterkapitel, Einträge
  der Seiten). Die geöffnete Seite zeigt ihren eigenen Titel gar nicht (nur den Inhalt); dort kommt deshalb keine
  Nummer hin.
- Ansage des Nutzers mitten in der Arbeit (zwischen 16:04 und 16:10, die Uhrzeit habe ich nicht gemessen): „denk dran alles was wir mit drag and drop sortieren, bzw. in dem fall
  umsortieren, soll einen handel bekommen und eine dropvorschau! das sollte sich aufgrund unserer SOLID regel auch von
  alleine ergeben“. Belegt: Die Box „Seiten“ nutzt die zentrale Tabelle mit `onReorder` (globaler Sortier-Bereich,
  `useSortableItem`); Griff links und Vorschau beim Ziehen (die anderen Zeilen rücken live beiseite, die gezogene ist
  hervorgehoben) kommen daher, nichts davon ist eigens gebaut. Im Bild mitten im Ziehen gesehen.
- Gebaut (Typprüfung und `npm run build` ohne Fehler):
  1. Nummern: `knowledge/knowledgeNumbers.ts` (Regel), `KnowledgeChapterBox` setzt die Nummer vor Kapitel,
     Unterkapitel und Seiten.
  2. „Geändert“: `SortableArea.onReorder(reorderedItems, movedItemKey)`, durchgereicht von `Table`, `Matrix` und
     `useListingOrder`; `KnowledgeSectionPageBox` ändert genau die gezogene Seite; `components/findMovedItem.ts`
     gelöscht. Angepasst, weil sie `reorder` selbst aufrufen: `FileExtensionTab`.
  3. Reiter „Seiten“: `sortKnowledgePagesByOutline.ts`, Liste nach der Gliederung geordnet.
- Im Firefox ohne Fenster gegen das nachgestellte Backend (Kopie der 32 Seiten vom Pi, Stand nach dem Durchzählen):
  `/wissen/mathe` mit „1 Grundlagen“, „1.0.1 Figuren (Testseite)“, „1.1 Vektoren“, „2.8.2 Taylor-Polynom“,
  „3.1 Selbstähnlichkeit“, „4.7 Eigenwerte“, „4.7.6 Jordan-Normalform“; Nachbarn nach oben und nach unten getauscht:
  gespeichert wird jeweils die gezogene Seite; Bild mitten im Ziehen; Reiter „Seiten“ in der Reihenfolge der
  Gliederung. Backend unverändert.
- Doku nachgezogen (`KNOWLEDGE.md`, `KnowledgeSection.md`, Konzept), Regel `drag-drop-handle-and-preview` angelegt.
- Stand 16:10: alles mit `git add` vorgemerkt, NICHT committet. NICHT geprüft: auf dem Pi, Handy, Chrome.
- **Nächster Schritt: Der Nutzer committet und pusht. Danach auf dem Pi nur das Frontend bauen und starten und von
  außen ohne Anmeldung `/wissen/mathe` ansehen (Nummern).**

## 2026-11-29 15:53 – Reihenfolge der Seiten: zweiter Bau, Ziehen am echten Pi prüfen

- Ansage: „ist gepusht, ich kann noch nichts per drag and drop sortieren.“
- Heißt: Der Stand, in dem der Service den Platz selbst annimmt, ist gepusht; auf dem Pi läuft noch der alte (dort
  kommt der Platz nicht an, das erklärt die Seiten). Ob damit alles erklärt ist („nichts“ kann auch Kapitel und
  Unterkapitel meinen oder das Ziehen mit der Maus), prüfe ich am echten Pi statt es anzunehmen.
- Plan: (a) Stand im Git ansehen; (b) Pi: nur das Backend bauen und starten; (c) am echten Backend eine Seite auf
  einen anderen Platz setzen, nachlesen, zurücksetzen; (d) im Firefox ohne Fenster am echten Pi angemeldet (unter dem
  Konto des Nutzers) mit der MAUS ziehen: eine Seite und ein Unterkapitel, jeweils hin und zurück; (e) vorhandene
  Seiten je Ort durchzählen; (f) eintragen.
- (a) Gepusht ist `fb0d15c` („solrmapping12“, 15:53): die Änderung am Service und die Doku; `main` gleich `origin/main`.
- (b) Pi, 15:54: vorher Last 0,00, 12 GiB RAM verfügbar, Platte 13 %, 45,2 °C, alle 5 Container liefen. Abgekoppeltes
  Skript: Images als `:vorher` (Backend `f4735f4073df`, Frontend `b2715ad171d5`, der Stand `1c37ff5`), `git pull
  --ff-only` auf `fb0d15c`, nur `backend` gebaut (24 s) und gestartet 15:54:36. Backend: „Started Gebiter9kApplication
  in 17.312 seconds“ (15:54:53), 0 ERROR, 0 WARN, neues Image `dfb8ed27cc39`. Danach 49,6 °C, `/tmp` leer, Verbindung zu.
- (c) 15:55 am echten Backend unter dem Konto des Nutzers (eine Anmeldung, abgemeldet 204), `PUT
  /api/admin/knowledge-page` mit `listingPosition`: „Figuren (Testseite)“ von Platz 2 auf 1; in „Vektoren“ (Plätze
  3, 4, 5) die letzte Seite auf Platz 1 → 1 Kreuzprodukt, 2 Vektoren und Komponenten, 3 Skalarprodukt; zurück auf
  Platz 3 → Reihenfolge wie vorher, Plätze 1, 2, 3; Platz 99 → bleibt letzte. Abgelehnt mit 400: 0, −3, 2,5, „drei“,
  leer; danach unverändert. Der Platz kommt also an, ohne dass am SolrManager etwas geändert wurde.
- (e) Im selben Lauf alle Orte durchgezählt, deren Plätze nicht 1 bis n waren (erste Seite auf Platz 1):
  Differentialrechnung 4–7 → 1–4, Determinanten 8, 14 → 1, 2, Eigenwerte 1, 2, 3, 4, 9, 10, 11, 15 → 1–8, Lineare
  Abbildungen 7, 13 → 1, 2, Vektorräume 5, 6, 12 → 1–3. Endstand: alle zwölf Orte 1 bis n, Reihenfolge unverändert.
  Nebenwirkung: Die jeweils geänderte Seite hat ein neues „Geändert“ (Verschieben ist ein Bearbeiten).
- (d) 15:58 bis 16:00 am echten Pi im Firefox ohne Fenster, angemeldet unter dem Konto des Nutzers (Sitzung in den
  Firefox übernommen, am Ende dort abgemeldet, 204), Reiter „Gliederung“ mit `?rubric=MATHE&chapter=
  LINEARE_ALGEBRA_EINS&subChapter=VEKTORRAEUME`: vier Tabellen, 17 Griffe. Mit der MAUS am Griff gezogen: Seite
  „Basis“ von Platz 1 auf 2 (Toast „Reihenfolge gespeichert“, Bild gesehen) und zurück; Unterkapitel „Algebraische
  Grundbegriffe“ von 1 auf 2 und zurück. Von außen nachgelesen: Seiten 1 Basis, 2 Koordinaten und Basiswechsel,
  3 Übungen; Unterkapitel 1 bis 4 wie vorher. Zwei Stolpersteine dabei, beide nicht am Code: Mein Prüfskript hatte
  beim ersten Lauf nicht fertig gescrollt (Sitzung trotzdem abgemeldet), beim zweiten fiel kurz die Namensauflösung
  aus (vor der Anmeldung, keine Sitzung offen).
- Aufgefallen (nicht geändert): Tauschen zwei NACHBARN den Platz, lässt sich aus den beiden Reihenfolgen nicht
  ablesen, welche der beiden gezogen wurde. Beim Zurückziehen von „Basis“ bekam deshalb „Koordinaten und Basiswechsel“
  die Änderung (Platz 2) und damit das neue „Geändert“. Die Reihenfolge stimmt in jedem Fall. Abhilfe wäre, dass der
  Sortier-Bereich den Key der gezogenen Zeile mitgibt.
- **Fertig 16:01.** Die Seiten lassen sich auf dem Pi per Ziehen ordnen. NICHT geprüft: Handy, Chrome. Offen beim
  Nutzer: Nummern auch beim Lesen zeigen (Frage gestellt); die Gliederung auf das normale Ändern umstellen (Frage vom
  15:39 unbeantwortet). Doku mit `git add` vorgemerkt, nicht committet.

## 2026-11-29 15:44 – Reihenfolge der Seiten: Bau auf dem Pi; der Platz soll nicht am SolrManager hängen

- Ansage: „ist gepusht! der solr manager sollte recht wenig mit der seitennummerierung also der positionierung zu tun
  haben. das feld kann wie jedes andere JEDER lesen in seiner response. verstehe deine frage also nicht wirklich“
- Belegt: gepusht ist `1c37ff5` (15:40), der Stand mit dem Umbau auf das normale Ändern; `main` gleich `origin/main`.
- Heißt (mein Verständnis): (1) Bauen. (2) Dass das Ändern des Platzes an einem Schalter im SolrManager hängt („vom
  Client“ am Feld `listingPosition`), will er nicht: Den Platz soll das Backend selbst annehmen. Im gepushten Stand
  hängt es noch daran. (3) Meine Frage 1 (Nummern beim Lesen) hat er als Frage nach dem Leserecht verstanden; das Feld
  ist für jeden lesbar, daran lag es nie. Die Frage war eine nach der Anzeige; neu und mit Beispiel stellen.
- Plan: (a) sauber übersetzen (`clean compile`), (b) Pi: Stand ansehen, Images sichern, pullen, Backend und Frontend
  bauen, starten, prüfen; (c) am echten Backend nachsehen, ob ein genannter Platz ankommt; (d) Service so ändern, dass
  er den Platz selbst annimmt, gleich was am Feld bei „vom Client“ steht (dafür ist noch ein Push nötig, danach nur
  das Backend neu bauen); (e) Doku und Regel anpassen.
- (a) `./mvnw -o -DskipTests clean compile` ohne Fehler (15:44).
- (b) Pi, 15:45 bis 15:46: vorher Last 0,01, 12 GiB RAM verfügbar, Platte 13 %, 42,5 °C, alle 5 Container liefen.
  Abgekoppeltes Skript (`nohup`, `pipefail`): Images als `:vorher` gesichert (Backend `66fc4ae60f06`, Frontend
  `e885adac25a7`, der Stand `1e5e205`), `git pull --ff-only` auf `1c37ff5`, `backend` gebaut (23 s), `frontend` gebaut
  (8 s), beide gestartet 15:46:02. Backend: „Started Gebiter9kApplication in 17.456 seconds“ (15:46:20), 0 ERROR,
  0 WARN. Neue Images: Backend `f4735f4073df`, Frontend `b2715ad171d5`. Danach 43,5 °C, `/tmp` auf dem Pi leer,
  Verbindung zu. Von außen: `/` 200, `/wissen` 200, `/api/share/knowledge-section` 200, `/api/session` ohne Anmeldung 401.
- (c) 15:47 am echten Backend unter dem Konto des Nutzers (eine Anmeldung, abgemeldet 204): `PUT
  /api/admin/knowledge-page` mit `{"listingPosition": 1}` für „Figuren (Testseite)“ → 200, die Seite bleibt auf Platz
  2, `lastChangedAt` unverändert. Belegt: Im gebauten Stand fällt der Platz still weg, weil das Feld in der
  Feldtabelle nicht „vom Client“ trägt. Folge im Reiter „Gliederung“ auf dem Pi: Eine Seite ziehen meldet
  „gespeichert“, ändert aber nichts.
- (d) Service geändert (15:49, `clean compile` ohne Fehler): `changeKnowledgePage` liest einen genannten Platz direkt aus
  dem JSON des Clients (`readRequestedListingPosition`: ganze Zahl ab 1), gleich was am Feld bei „vom Client“ steht;
  über die allgemeine Übernahme der Felder wird der Platz nie gesetzt (er steht wieder bei den Feldern, die nur das
  Backend setzt). Oberfläche unverändert.
- (e) Doku (`docu/solr-cores/KNOWLEDGE.md`) und Regeln angepasst. Mit `git add` vorgemerkt, NICHT committet.
- **Nächster Schritt: Der Nutzer committet und pusht noch einmal. Danach auf dem Pi nur das Backend bauen und starten,
  dann am echten Backend: eine Seite auf einen anderen Platz setzen und nachlesen, zurücksetzen; die vorhandenen
  Seiten je Ort einmal durchzählen (erste Seite auf Platz 1).**

## 2026-11-29 15:17 – Wissensdatenbank: Reihenfolge ordnen (Kapitel, Unterkapitel, Seiten) per Ziehen

- Ansage: „ja wir sollten die kapitel wie auch die untrekapitel nummerieren! sprich per drag and drop das ordnen
  können und dann in den jeweiligen solr dokumenten speichern“ (Antwort auf meine Frage, ob ich das Umsortieren der
  Seiten als Nächstes bauen soll).
- Heißt (mein Verständnis, erst am Code prüfen): Ja zum Umsortieren der Seiten. Dazu sollen auch Kapitel und
  Unterkapitel ihre Nummer (ihren Platz) per Ziehen bekommen; der Platz wird gespeichert, bei Seiten in ihrem
  Solr-Dokument.
- Plan: (1) lesen, was es gibt (Doku zum Kern `KNOWLEDGE`, `KnowledgeSection`, Backend und Oberfläche der Verwaltung);
  (2) danach hier festhalten, was fehlt, und bauen: Backend zuerst, dann Oberfläche, dann Doku; (3) lokal prüfen
  (Typprüfung, Bau, Tests); (4) der Nutzer committet und pusht, danach baue ich auf dem Pi.
- Bestand gelesen (15:21), am Code belegt:
  - Rubriken, Kapitel und Unterkapitel lassen sich im Wissensmanager, Reiter „Gliederung“, SCHON per Ziehen ordnen
    (Griff links in jeder der drei Tabellen, `PUT /api/admin/knowledge-section/listing-position`). Ihr Platz steht
    in Postgres (`knowledge_section.listing_position`), nicht in Solr: Die Gliederung liegt nach der Vorgabe vom
    2026-11-27 in Postgres („das mapping der ganzen keys zum anzeigetext in postgres“), die Seiten tragen nur die Keys.
  - Seiten: Der Platz steht im Solr-Dokument (`listingPosition`), wird beim Anlegen vergeben (Zahl der Seiten des
    Kapitels + 1) und lässt sich nicht ändern. Im Reiter „Seiten“ stehen alle Seiten in EINER Tabelle.
  - Eine Nummer ist nirgends zu sehen, weder im Wissensmanager noch beim Lesen.
- Was ich baue (in dieser Reihenfolge):
  1. Backend: `PUT /api/admin/knowledge-page/listing-position` mit allen Geschwistern (Seiten derselben Sprache,
     desselben Kapitels und Unterkapitels) von oben nach unten; sie bekommen die Plätze 1 bis n in ihren
     Solr-Dokumenten (eine Anfrage, ein Commit). Eine neue oder verschobene Seite kommt hinter den höchsten Platz
     ihrer Geschwister (statt Zahl der Seiten des Kapitels + 1; das wäre mit Plätzen je Unterkapitel falsch).
  2. Oberfläche: im Reiter „Gliederung“ eine vierte Box „Seiten“ unter den Unterkapiteln (Seiten des gewählten
     Unterkapitels bzw. die Seiten direkt im gewählten Kapitel), mit Griff zum Ziehen wie die drei Boxen darüber;
     dazu in allen vier Tabellen vorn die Spalte „Nr.“ (der Platz). Abweichung von meiner Ansage „im Reiter Seiten“:
     Dort stehen alle Seiten aller Kapitel in einer Liste, ziehen lässt sich aber nur unter Geschwistern; die Gliederung
     hat die Auswahl Rubrik → Kapitel → Unterkapitel schon.
  3. Doku: `docu/solr-cores/KNOWLEDGE.md`, `docu/entities/KnowledgeSection.md`, Konzept.
  4. Nach dem Bau auf dem Pi: die vorhandenen Seiten einmal über den neuen Endpunkt in ihrer heutigen Reihenfolge
     durchnummerieren (heute zählen ihre Plätze je Kapitel, nicht je Unterkapitel).
- Offen für den Nutzer (nach dem Bau fragen): ob die Nummern auch beim Lesen stehen sollen („4 Lineare Algebra 1“,
  „4.7 Eigenwerte“).
- Backend gebaut und übersetzt (15:23, `./mvnw -o compile` ohne Fehler): DTO `KnowledgePageListingOrder`,
  `KnowledgePageService.changeKnowledgePageListingPositions` (prüft: Liste nennt genau die Geschwister; setzt 1 bis n
  mit `setFieldValuesOfSolrDocuments`), `findNextListingPositionAmongSiblings` und `querySiblingSolrDocuments` statt
  `countKnowledgePagesOfChapter`, im Ändern zählt jetzt auch ein anderes Unterkapitel als anderer Ort; Controller
  `PUT /api/admin/knowledge-page/listing-position`.
- Oberfläche gebaut (Typprüfung und `npm run build` ohne Fehler): `useKnowledgePage.changeKnowledgePageListingPositions`,
  neue `KnowledgeSectionPageBox`, `KnowledgeSectionTab` lädt die Seiten der Sprache und führt `subChapter` in der
  Adresse, `KnowledgeSectionLevelBox` mit Spalte „Nr.“ und Knopf „Darin“ auch am Unterkapitel („8 Seiten“, „1 Seite“).
- Im Firefox ohne Fenster gegen ein nachgestelltes Backend gesehen (Kopie der Gliederung und der 32 Seiten vom Pi):
  vier Boxen mit Nummern; die letzte der acht Seiten in „Eigenwerte“ per Tastatur am Griff zwei Plätze nach oben
  gezogen: eine Anfrage mit allen acht ids, danach Plätze 1 bis 8, Toast „Reihenfolge gespeichert“; Kapitel ohne
  gewähltes Unterkapitel zeigt „Seiten direkt in Grundlagen“. Beim ersten Versuch blieb die Seite weiß: Das lag am
  nachgestellten Backend (die Online-Anzeige im Kopf braucht `/api/users-online/count`), nicht am neuen Code.
- Doku nachgezogen: `docu/solr-cores/KNOWLEDGE.md` (Feld, Regel „Reihenfolge“, Endpunkt, Verwendung, Getestet),
  `docu/entities/KnowledgeSection.md`, `docu/konzept-wissensdatenbank.md`.
- Stand 15:33: alles mit `git add` vorgemerkt, NICHT committet. NICHT geprüft: das echte Backend gegen Solr, Ziehen mit
  der Maus, Handy, Chrome.
- 15:36 Ansage des Nutzers mitten in der Arbeit: „die nummer ändern machst du hoffentlich über den selben endpunkt wie
  den edit, denn das ist ja nichts anderes“
- Heißt: KEIN eigener Endpunkt für die Reihenfolge der Seiten. Der Platz ist ein Feld der Seite und wird über
  `PUT /api/admin/knowledge-page` geändert (`{"id": "…", "fieldValuesByFieldName": {"listingPosition": 3}}`); die
  Geschwister rücken im Backend auf. So hatte ich es NICHT gebaut (eigener Endpunkt mit der Liste aller Geschwister).
- Umbau, Plan: (1) Backend: `PUT …/listing-position`, DTO `KnowledgePageListingOrder` und
  `changeKnowledgePageListingPositions` wieder entfernen; `listingPosition` ist beim Ändern kein Feld mehr, das nur
  das Backend setzt; nennt der Client es, rückt die Seite an diesen Platz und alle Geschwister werden von 1 an
  durchgezählt (eine Anfrage an Solr). (2) Oberfläche: Nach dem Loslassen wird die EINE gezogene Seite mit ihrem neuen
  Platz über `changeKnowledgePage` gespeichert. (3) Doku anpassen. (4) Auf dem Pi muss am Feld `listingPosition` im
  SolrManager „vom Client“ an sein (heute aus), sonst fällt der Wert still weg.
- Umbau fertig (15:38): Backend übersetzt; `PUT …/listing-position`, DTO und `changeKnowledgePageListingPositions` sind
  wieder weg. `changeKnowledgePage` nimmt `listingPosition` an (`readRequestedListingPosition`,
  `createListingPositionsWithPageAt`): Die Seite rückt an den Platz, alle Seiten des Orts werden von 1 an durchgezählt,
  eine Anfrage an Solr. Oberfläche: `saveKnowledgePageOrder` sucht die gezogene Seite (`components/findMovedItem.ts`,
  global, an sechs Fällen geprüft) und ändert sie über `changeKnowledgePage`. Im Firefox gegen das nachgestellte
  Backend: EIN `PUT /api/admin/knowledge-page` mit `listingPosition` 6, danach Plätze 1 bis 8 in neuer Reihenfolge.
  Doku angepasst (`KNOWLEDGE.md`, Konzept).
- Stand: alles mit `git add` vorgemerkt, NICHT committet. NICHT geprüft: das echte Backend gegen Solr, Ziehen mit der
  Maus, Handy, Chrome.
- **Nächster Schritt: Der Nutzer committet und pusht. Danach auf dem Pi: (a) Backend und Frontend bauen und starten;
  (b) im SolrManager am Feld `listingPosition` des Kerns `KNOWLEDGE` „vom Client“ anschalten (heute aus; ohne das
  ändert das Ziehen nichts); (c) einmal je Ort die erste Seite auf Platz 1 setzen, damit alle vorhandenen Seiten von 1
  an durchgezählt sind (heute z. B. in „Eigenwerte“ 1, 2, 3, 4, 9, 10, 11, 15); (d) eine Seite hin und zurück ziehen
  und die Plätze im Kern nachlesen.**

## 2026-11-29 14:59 – Lineare Algebra 1: Übungsseiten zu Basis, Basiswechsel, Determinanten, Jordan-Normalform

- Ansage: „weiter“ (auf meinen Vorschlag von 14:58: „Als Nächstes würde ich die Übungsseiten zu den Seiten der
  Linearen Algebra von heute schreiben (Basiswechsel, Determinanten entwickeln, Jordan-Normalform bestimmen).“)
- Heißt: Übungsseiten im Format von „Übungen: Taylor“ (Aufgabe, Aufklapper „Ansatz“ mit der Vereinfachung, Aufklapper
  „Lösung“), Aufgaben selbst geschrieben, jede Lösung nachgerechnet.
- Plan: je Unterkapitel eine Übungsseite (so am 2026-11-29 09:47 festgehalten); der Basiswechsel liegt in zwei
  Unterkapiteln, deshalb vier Seiten statt drei. Seite für Seite schreiben, ohne Pi prüfen (Leser, Formeln, Messen bei
  1300/1000/760, Zahlen nachrechnen), anlegen, von außen ansehen, hier eintragen:
  1. `UEBUNGEN_BASIS_UND_KOORDINATEN` „Übungen: Basis und Koordinaten“ (`VEKTORRAEUME`): Basis prüfen (auch mit
     Parameter), Koordinaten bestimmen, Koordinaten umrechnen (alt nach neu, zwischen zwei Basen), Polynome,
     Basis und Dimension eines Unterraums.
  2. `UEBUNGEN_BASISWECHSEL_BEI_ABBILDUNGEN` „Übungen: Basiswechsel bei Abbildungen“ (`LINEARE_ABBILDUNGEN`): Matrix
     in neuer Basis, Abbildung aus der Geometrie (Spiegelung, Projektion), ähnlich oder nicht.
  3. `UEBUNGEN_DETERMINANTEN` „Übungen: Determinanten“ (`DETERMINANTEN`): entwickeln, erst Nullen erzeugen, vier
     Zeilen, Parameter, Rechenregeln.
  4. `UEBUNGEN_JORDAN_NORMALFORM` „Übungen: Jordan-Normalform“ (`EIGENWERTE`): Normalform aus den Vielfachheiten,
     mit Basis, alle möglichen Normalformen, ähnlich oder nicht, Potenz, Minimalpolynom.
- Seite 1 fertig: „Übungen: Basis und Koordinaten“, zwölf Aufgaben in fünf Typen, 30 Gleichungen, jede Lösung
  nachgerechnet, in der Vorschau bei 1300, 1000 und 760 Pixeln mit allen 24 Aufklappern offen keine Zeile
  verkleinert. 15:02 auf dem Pi angelegt (abgemeldet 204): `01a2279d-ace4-7956-bf0c-5e665b4ab88f_de`
  `UEBUNGEN_BASIS_UND_KOORDINATEN` (`VEKTORRAEUME`); 15:03 von außen gesehen, lädt.
- Seite 2 fertig: „Übungen: Basiswechsel bei Abbildungen“, neun Aufgaben in vier Typen, 24 Gleichungen, jede Lösung
  nachgerechnet, in der Vorschau bei 1300, 1000 und 760 Pixeln mit allen 18 Aufklappern offen keine Zeile verkleinert.
  Auf dem Pi angelegt und von außen gesehen (15:06), `UEBUNGEN_BASISWECHSEL_BEI_ABBILDUNGEN` (`LINEARE_ABBILDUNGEN`);
  die id steht in `docu/setup.md`.
- Seite 3 fertig: „Übungen: Determinanten“, zehn Aufgaben in sechs Typen, 18 Gleichungen, jede Determinante
  nachgerechnet, in der Vorschau bei 1300, 1000 und 760 Pixeln mit allen 20 Aufklappern offen keine Zeile verkleinert.
  Auf dem Pi angelegt und von außen gesehen (15:09), `UEBUNGEN_DETERMINANTEN` (`DETERMINANTEN`); die id steht in
  `docu/setup.md`.
- Seite 4 fertig: „Übungen: Jordan-Normalform“, elf Aufgaben in sieben Typen, 33 Gleichungen, jede Lösung
  nachgerechnet (Ränge, A·S = S·J, Potenzformel für k = 1, 2, 3, 6, Lösung der Differentialgleichung), in der
  Vorschau bei 1300, 1000 und 760 Pixeln mit allen 22 Aufklappern offen keine Zeile verkleinert. 15:13 auf dem Pi
  angelegt (abgemeldet 204) und von außen gesehen, `UEBUNGEN_JORDAN_NORMALFORM` (`EIGENWERTE`).
- **Fertig 15:14.** Vier Übungsseiten mit zusammen 42 Aufgaben stehen auf dem Pi (ids in `docu/setup.md`); jede steht
  in ihrem Unterkapitel an letzter Stelle (die Liste ordnet nach dem Platz, und der wird beim Anlegen vergeben). Nicht
  geprüft: Aufklapper auf dem Pi von Hand öffnen, Handy, Chrome. Offen in Lineare Algebra 1: eine Übungsseite zu
  Eigenwerten, Eigenvektoren und Diagonalisieren, dazu die übrigen Seiten der Gliederung. Nächster Schritt: wartet
  auf die Ansage des Nutzers.
- Dem Nutzer dazu gesagt (ein Punkt, Antwort offen): Die Reihenfolge der Seiten lässt sich nicht ändern (bekannt,
  steht in `docu/solr-cores/KNOWLEDGE.md` unter „noch nicht gebaut“). Folge: Jede Theorieseite, die später in einem
  dieser Unterkapitel dazukommt, steht hinter der Übungsseite, zum Beispiel „Ableitung“ hinter „Übungen: Taylor“.
  Mein Ansatz: als nächstes Stück Code „Reihenfolge der Seiten ändern“ bauen, wie es für die Gliederung schon geht
  (Liste der ids in der gewünschten Reihenfolge, im Reiter „Seiten“ per Ziehen).

## 2026-11-29 14:45 – Analysis 1: Taylor-Polynom, Taylorreihe, Übungen: Taylor (drei Seiten)

- Ansage: „ja leg los“ (auf meinen Vorschlag von 14:43: Taylor mit drei Seiten als Nächstes).
- Heißt: drei Seiten in Mathe → Analysis 1 → `DIFFERENTIALRECHNUNG`, in dieser Reihenfolge.
- Plan, Seite für Seite (schreiben, ohne Pi prüfen: Leser, Formeln, Figuren, Messen bei 1300/1000/760, Zahlen
  nachrechnen; dann anlegen, von außen ansehen, hier eintragen):
  1. `TAYLOR_POLYNOM` „Taylor-Polynom“: Idee (Polynom, das in Wert und Ableitungen übereinstimmt), Formel und woher
     die Fakultäten kommen, Beispiele eˣ und Wurzel (√1,1), Restglied nach Lagrange mit Fehlerschranke, die
     üblichen Näherungen für kleine x, Vorgehen und typische Fehler. Figuren: sin x mit Regler für den Grad und
     ziehbarem Entwicklungspunkt; Wurzel mit Fehler und Schranke an einer ziehbaren Stelle.
  2. `TAYLORREIHE` „Taylorreihe“: vom Polynom zur Reihe, die Reihen zum Auswendigwissen, Konvergenzradius (mit Rand),
     Reihe konvergiert, aber nicht gegen die Funktion (e^(−1/x²)), Rechnen mit Reihen statt Ableiten (einsetzen,
     multiplizieren, gliedweise integrieren, Ableitungen aus Koeffizienten ablesen), Euler-Formel. Figuren:
     ln(1 + x) mit Regler für den Grad (innen besser, außen schlechter); e^(−1/x²).
  3. `UEBUNGEN_TAYLOR` „Übungen: Taylor“: Format wie „Übungen: Vollständige Induktion“ (Aufgabe, Aufklapper „Ansatz“,
     Aufklapper „Lösung“); Typen: Polynom aufstellen, Näherungswert und Fehler, Grenzwerte, Reihe durch Einsetzen
     und Konvergenzradius. Aufgaben selbst geschrieben.
- Seite 1 „Taylor-Polynom“ geschrieben und ohne Pi geprüft (14:51): 19 Gleichungen, 2 Figuren (sin x mit Regler für
  den Grad 0 bis 9 und ziehbarem Entwicklungspunkt; Wurzel mit T₂ um 1, ziehbare Stelle, Fehler und Schranke als
  Zahlen). Zahlen nachgerechnet (T₄(1) = 65/24, √1,1 ≈ 1,04875, Fehler 0,0000588 unter der Schranke 0,0000625,
  Schranke hält an fünf weiteren Stellen). In der Vorschau bei 1300, 1000 und 760 Pixeln keine Zeile verkleinert
  (zwei Summen umgebrochen). Gefunden und behoben: `\'` in einem Text ist in der Formel ein Akzent, kein
  Ableitungsstrich (stattdessen `^{\prime}`). Noch NICHT auf dem Pi (alle drei Seiten zusammen).
- Seite 2 „Taylorreihe“ geschrieben und ohne Pi geprüft (14:55): 22 Gleichungen, 2 Figuren (ln(1 + x) mit Regler für den
  Grad 1 bis 15 und grünem Streifen der Konvergenz; e^(−1/x²) mit seiner Taylorreihe null). Reihen an Zahlen
  nachgerechnet (Einsetzen, Produkt, Arkustangens, ln 2, π/4, vierte Ableitung 12). In der Vorschau bei 1300, 1000
  und 760 Pixeln keine Zeile verkleinert. Noch NICHT auf dem Pi.
- Seite 3 „Übungen: Taylor“ geschrieben und ohne Pi geprüft: 29 Gleichungen, elf Aufgaben in fünf Typen (Polynom
  aufstellen: ln x um 1, tan x um 0; Näherungswert und Fehler: cos 0,2, Grad für e auf 10⁻³; Grenzwerte:
  (sin x − x)/x³, (ln(1 + x) − x)/(1 − cos x), (x − sin x cos x)/x³; Reihe und Konvergenzradius: 1/(2 − x),
  x² e^(−x) mit fünfter Ableitung, Σ k xᵏ/3ᵏ mit Rand; Ungleichung eˣ ≥ 1 + x), je mit Aufklapper „Ansatz“ und
  „Lösung“, am Ende „Was sonst noch vorkommt“. Jede Lösung an Zahlen nachgerechnet. In der Vorschau bei 1300, 1000
  und 760 Pixeln mit allen 22 Aufklappern offen keine Zeile verkleinert.
- 14:57 auf dem Pi angelegt (eine Anmeldung, abgemeldet 204), veröffentlicht, alle im Unterkapitel
  `DIFFERENTIALRECHNUNG`: `01a22798-6638-7ae9-aa55-d3e4c9e23cf6_de` `TAYLOR_POLYNOM`,
  `01a22798-6f05-71c4-a671-929c13e41cfe_de` `TAYLORREIHE`, `01a22798-7763-70e6-8871-878494c9ab6c_de`
  `UEBUNGEN_TAYLOR`. Von außen im Firefox gesehen (14:57): alle drei laden, vier Figuren gezeichnet, kein
  Formelfehler.
- **Fertig 14:58.** Nicht geprüft: Figuren mit der Maus bedienen (Regler, Punkte ziehen), Aufklapper auf dem Pi von Hand
  öffnen, Handy, Chrome. Nächster Schritt: wartet auf die Ansage des Nutzers.

## 2026-11-29 14:11 – Lineare Algebra 1: Basis und Basiswechsel, Determinanten entwickeln, Jordan-Normalform (sieben Seiten)

- Vorher (14:06, neue Sitzung): Der Nutzer fragte „so wo waren wir stehen geblieben, mit was machen wir weiter“; ich
  habe den Stand genannt (fertig 11:12, nichts Angefangenes) und die drei nächsten Punkte: (1) „Basis“, „Koordinaten
  und Basiswechsel“, „Basiswechsel bei linearen Abbildungen“; (2) „Determinanten entwickeln“; (3) Haupträume und
  Jordan-Normalform samt wofür sie gut ist. Dabei den Regel-Index `MEMORY.md` gekürzt (war über der Grenze, die Zeile
  zur Wissensdatenbank wurde beim Laden abgeschnitten; ihre Einzelheiten stehen jetzt in der Regel selbst).
- Ansage: „mach punkte 1-3 gründlich sauber und mit schönen erklärungen skizzen und rechenbeispielen“
- Heißt: alle drei Punkte jetzt, sieben Seiten, jede mit Erklärung, Skizzen (Figuren) und durchgerechneten Beispielen.
- Plan, Seite für Seite (schreiben, ohne Pi prüfen: Leser, Formeln, Figuren, Messen bei 1300/1000/760, Zahlen
  nachrechnen; dann anlegen, von außen ansehen, hier eintragen):
  1. `BASIS` „Basis“ (Unterkapitel `VEKTORRAEUME`)
  2. `KOORDINATEN_UND_BASISWECHSEL` „Koordinaten und Basiswechsel“ (`VEKTORRAEUME`)
  3. `BASISWECHSEL_BEI_LINEAREN_ABBILDUNGEN` „Basiswechsel bei linearen Abbildungen“ (`LINEARE_ABBILDUNGEN`)
  4. `DETERMINANTEN_ENTWICKELN` „Determinanten entwickeln“ (`DETERMINANTEN`)
  5. `INVARIANTE_UNTERRAEUME_UND_HAUPTRAEUME` „Invariante Unterräume und Haupträume“ (`EIGENWERTE`)
  6. `JORDAN_NORMALFORM` „Jordan-Normalform“ (`EIGENWERTE`)
  7. `WOFUER_DIE_JORDAN_NORMALFORM_GUT_IST` „Wofür die Jordan-Normalform gut ist“ (`EIGENWERTE`)
- Der Scratchpad ist leer (neue Sitzung): Werkzeuge zuerst neu schreiben (Anmeldung, Helfer für Seiten, Prüfung von
  Inhalt und Figuren, Vorschau ohne Pi, Pflege auf dem Pi).
- Werkzeuge neu angelegt (14:13): Anmeldung, Helfer für Seiten, Prüfung von Inhalt und Figuren, Vorschau ohne Pi mit
  Messen und Bildern in Stücken, Pflege auf dem Pi, Ansehen von außen.
- Seiten 1 bis 4 geschrieben und ohne Pi geprüft (Leser, Formeln, Figuren, Zahlen nachgerechnet; in der Vorschau bei
  1300, 1000 und 760 Pixeln keine Zeile verkleinert, dafür vier lange Gleichungen als Kette gesetzt):
  - „Basis“: 12 Gleichungen, 2 Figuren (Gitter einer Basis mit drei ziehbaren Punkten und Zerlegung; drei Vektoren in
    der Ebene, Regler zeigt viele Darstellungen desselben Vektors). Inhalt: die zwei Bedingungen (erzeugend,
    unabhängig), Begründung „unabhängig heißt eindeutig“, Rechenbeispiel mit Determinante und Gegenbeispiel,
    Koordinaten ausrechnen, Dimension, Basen von Polynomen (Taylor als Basiswechsel).
  - „Koordinaten und Basiswechsel“: 13 Gleichungen, 2 Figuren (zwei Gitter übereinander mit ziehbarem Vektor; Skizze
    „welche Matrix in welche Richtung“). Inhalt: neu nach alt durch Einsetzen (v = S c), alt nach neu über
    Gleichungssystem oder Inverse, Merksätze und Probe zur Richtung, warum Koordinaten gegenläufig sind
    (kontravariant), zwei beliebige Basen, Beispiel mit drei Komponenten.
  - „Basiswechsel bei linearen Abbildungen“: 12 Gleichungen, 2 Figuren (Skizze der zwei Wege mit A, B, S, S⁻¹;
    Spiegelung mit ziehbarem Vektor). Inhalt: B = S⁻¹ A S, Spiegelung an einer schrägen Geraden (Matrix in passender
    Basis hinschreiben, zurückrechnen, Probe), gegebene Matrix in neuer Basis spaltenweise (ergibt die
    Diagonalisierung), was gleich bleibt (Determinante, Spur, Rang, Eigenwerte), verschiedene Basen vorn und hinten.
  - „Determinanten entwickeln“: 10 Gleichungen, 1 Figur (Matrix mit gestrichener Zeile und Spalte, Regler geht die
    erste Zeile durch). Inhalt: Regel mit Schachbrett der Vorzeichen, Beispiel mit drei Zeilen nach Zeile und nach
    Spalte, vier Zeilen mit Nullen, erst Nullen erzeugen, Fälle ohne Rechnung, Sarrus mit Warnung, Parameter.
- 14:22 auf dem Pi angelegt (eine Anmeldung, abgemeldet 204), veröffentlicht:
  `01a22778-297a-708e-8a3e-c32030788080_de` `BASIS`, `01a22778-3683-75ea-9613-fc13ccacc7ac_de`
  `KOORDINATEN_UND_BASISWECHSEL` (beide `VEKTORRAEUME`), `01a22778-413b-759d-8ddd-3b74176a5ee9_de`
  `BASISWECHSEL_BEI_LINEAREN_ABBILDUNGEN` (`LINEARE_ABBILDUNGEN`), `01a22778-4aa6-73bf-bf90-98a0d80a7233_de`
  `DETERMINANTEN_ENTWICKELN` (`DETERMINANTEN`). Von außen im Firefox gesehen (14:23): alle vier laden, sieben Figuren
  gezeichnet, kein Formelfehler.
- Seiten 5 bis 7 geschrieben und ohne Pi geprüft (Leser, Formeln, Figuren, alle Matrizen nachgerechnet; in der
  Vorschau bei 1300, 1000 und 760 Pixeln keine Zeile verkleinert, dafür sechs Zeilen mit Matrixprodukten als Kette
  über zwei Zeilen gesetzt):
  - „Invariante Unterräume und Haupträume“: 15 Gleichungen, 2 Figuren (Gerade mit ziehbarem Punkt und ihr Bild unter
    B = (2 1; 0 2): nur die x-Achse bleibt; Skizze der Kette e₂ → e₁ → 0). Inhalt: invarianter Unterraum und wozu
    (Blockform), Hauptvektor und Stufe, Kette, Hauptraum als Kern einer Potenz (Dimension = algebraische Vielfachheit,
    Begründung der Invarianz im Aufklapper), Rechenbeispiel mit drei Zeilen (χ = (2 − λ)³, Rang 1, N² = 0, Kette).
  - „Jordan-Normalform“: 18 Gleichungen, 2 Figuren (Matrix mit sechs Zeilen und drei farbigen Blöcken; Kette
    v₃ → v₂ → v₁ → 0). Inhalt: Satz und Jordan-Blöcke, was ein Block tut (Spalten lesen), Zahl und Größe der Blöcke
    aus a, g und den Kernen der Potenzen samt der kleinen Fälle, Rechenbeispiel mit zwei Zeilen (M = (4 1; −1 2)) und
    mit drei Zeilen (die Matrix von Seite 5), je mit Basis und Probe A·S = S·J, Vorgehen in sechs Schritten, zwei
    typische Fehler.
  - „Wofür die Jordan-Normalform gut ist“: 28 Gleichungen, 2 Figuren (Einträge von J^k über k mit Regler für den
    Eigenwert; aperiodischer Grenzfall mit Reglern für Startwert und Startgeschwindigkeit). Inhalt: Steckbrief
    (ähnlich genau bei gleichen Blöcken, Gegenbeispiel), Potenzen über J = λE + N, Rechenbeispiel M^k mit Probe und
    Abkürzung bei nur einem Eigenwert, Verhalten auf lange Sicht, e^(Jt) und woher der Faktor t kommt, Beispiel
    ẍ + 2ẋ + x = 0, eine Formel für beides (über der Diagonale steht die Ableitung), Cayley-Hamilton, Grenze beim
    Rechnen mit gerundeten Zahlen.
- Dabei gefunden und behoben: Ein Verweis bringt seine Klammern mit; „(“ + Verweis + „)“ ergab „((↗))“. An sechs
  Stellen die eigenen Klammern entfernt, auch auf den schon angelegten Seiten „Basis“ und „Basiswechsel bei linearen
  Abbildungen“.
- 14:38 auf dem Pi (eine Anmeldung, abgemeldet 204), veröffentlicht, alle im Unterkapitel `EIGENWERTE`:
  `01a22787-28c4-7ca6-afaa-f66d87474d56_de` `INVARIANTE_UNTERRAEUME_UND_HAUPTRAEUME`,
  `01a22787-335d-7af1-93e7-1a73c07c1274_de` `JORDAN_NORMALFORM`, `01a22787-3c2b-7ef4-ae79-be9936ea88d8_de`
  `WOFUER_DIE_JORDAN_NORMALFORM_GUT_IST`; `BASIS` und `BASISWECHSEL_BEI_LINEAREN_ABBILDUNGEN` geändert (200).
  Von außen im Firefox gesehen (14:39): alle drei laden, je zwei Figuren gezeichnet, kein Formelfehler.
- **Fertig 14:40.** Alle sieben Seiten des Auftrags stehen. Nicht geprüft: Figuren mit der Maus bedienen (Punkt
  ziehen, Regler), Handy, Chrome. Nächster Schritt: wartet auf die Ansage des Nutzers (vorgemerkt: Übungen zu den
  Sternthemen, Rest von Lineare Algebra 1 und Analysis 1, Taylor, Jacobi-Matrix, Kugelflächenfunktionen, das Stück
  zu den Dateien).
- 14:42 hat der Nutzer die Doku committet und gepusht (`236a642`, nur `docu/`, kein Bau auf dem Pi nötig).
- 14:43 Frage des Nutzers: „wie machen wir weiter“. Mein Vorschlag (noch KEINE Ansage, nichts angefangen): Taylor,
  sein ältester offener Wunsch mit „wichtig“ („taylorreihe ist wichtig und taylor polynomentwicklung“), wie am
  2026-11-29 09:47 festgehalten als zwei Seiten mit Übungen in Analysis 1 → `DIFFERENTIALRECHNUNG`: „Taylor-Polynom“,
  „Taylorreihe“, „Übungen: Taylor“. Als Richtung danach genannt: Übungen zu den Seiten von heute, Jacobi-Matrix
  (Analysis 2), der Weg zu den Orbitalen (Physik), das Stück zu den Dateien (Code).

## 2026-11-29 11:06 – Lineare Algebra 1, zweite Runde: Eigenräume und Vielfachheiten, Diagonalisierbarkeit

- Ansage: „ja mach weiter“
- Heißt: Die Reihenfolge der Runden aus dem Eintrag 10:54 gilt; jetzt Runde 1 daraus.
- Plan: zwei Seiten im Unterkapitel `EIGENWERTE`: „Eigenräume und Vielfachheiten“ (algebraische und geometrische
  Vielfachheit, Eigenraum als Lösungsmenge, ein Beispiel mit genug und eines mit zu wenig Eigenvektoren, räumliche
  Figur mit Ebene und Gerade) und „Diagonalisierbarkeit“ (Eigenbasis, A = S D S⁻¹, Potenzen, Kriterien, Rezept). Je
  Seite schreiben, ohne Pi prüfen (Leser, Formeln, Figuren, Messen bei 1300/1000/760, Zahlen nachrechnen), anlegen,
  von außen ansehen, eintragen.
- Geschrieben und ohne Pi geprüft (Leser, Formeln, Figuren, Zahlen nachgerechnet; in der Vorschau bei 1300, 1000 und
  760 Pixeln keine Zeile verkleinert, dafür auf „Diagonalisierbarkeit“ eine lange Zeile zur Kette umgebaut und eine
  Notiz durch einen Satz ersetzt):
  - „Eigenräume und Vielfachheiten“: 13 Gleichungen, 2 Figuren (räumlich: Ebene und Gerade als Eigenräume, drehbar;
    eben: Scherung, bei der nur eine Richtung bleibt). Inhalt: algebraische und geometrische Vielfachheit, g = n − Rang,
    1 ≤ g ≤ a, Vorgehen, Beispiel mit drei Zeilen OHNE Determinante (Rang von A − E, dritter Eigenwert aus der Spur),
    Beispiel mit zu wenigen Eigenvektoren, Begründung für g ≤ a über eine Blockmatrix, „Was man sofort sieht“.
  - „Diagonalisierbarkeit“: 10 Gleichungen, 1 Animation, 1 Figur (Vektor ziehen: Zerlegung in die Eigenrichtungen,
    A streckt nur die Anteile). Inhalt: A S = S D spaltenweise, A = S D S⁻¹, Beispiel mit Probe ohne Inverse, Potenzen
    (S⁻¹ S hebt sich auf), Kriterium über die Vielfachheiten, Fälle, die man sofort erkennt, zwei Gegenbeispiele,
    Vorgehen, Ausblick auf die Jordan-Normalform.
- 11:10 auf dem Pi angelegt (eine Anmeldung, abgemeldet 204), Unterkapitel `EIGENWERTE`, veröffentlicht:
  `01a226c8-f87e-7d73-a37b-bc91e3606610_de` `EIGENRAEUME_UND_VIELFACHHEITEN`,
  `01a226c8-ffd3-7f4e-8730-7bdeda346450_de` `DIAGONALISIERBARKEIT`. Von außen im Firefox gesehen (11:12): beide Seiten
  laden, drei Figuren gezeichnet, kein Formelfehler. Nicht gesehen: Figuren mit der Maus bedienen (auch das Drehen
  der räumlichen Figur), die Animation, Handy, Chrome.
- **Fertig 11:12.** Nächste Runde: „Basis“, „Koordinaten und Basiswechsel“, „Basiswechsel bei linearen Abbildungen“
  (Unterkapitel `VEKTORRAEUME` und `LINEARE_ABBILDUNGEN`).

## 2026-11-29 10:54 – Lineare Algebra 1 anlegen, zuerst Eigenwerte; Wunsch Kugelflächenfunktionen

- Ansage: „ja extrem gut aufbearbeitet will ich eigenwertgleichung eigenwerte eigenvektoren unterräume und JNF warum
  die so wertvoll ist ;) und was ich auch noch gerne hätte ist irgenwo die kugelflächenfunktion, denn für einen dgl
  ansatz nehmen wir doch die kugelflächenfunktion und lösen damit die schrödinger gleichung und bekommen so die coolen
  orbitale, koffekt?“
- Heißt: (1) Lineare Algebra 1 mit der Gliederung vom 10:49 gilt. (2) Besonders gründlich will er das Unterkapitel
  Eigenwerte: Eigenwertgleichung, Eigenwerte, Eigenvektoren, die Unterräume dazu (Eigenräume, Haupträume) und die
  Jordan-Normalform samt dem, wofür sie gut ist. Die JNF stand nicht in meiner Liste: kommt dazu. (3) Neuer Wunsch:
  Kugelflächenfunktionen, irgendwo; dazu seine Frage, ob sein Bild stimmt (Ansatz → Schrödinger-Gleichung → Orbitale).
  Auf meine zweite Frage (erst Analysis 1 weiter oder gleich Lineare Algebra) hat er nicht eigens geantwortet; ich
  lese das „ja“ und die Betonung so, dass es jetzt mit den Eigenwerten losgeht.
- Meine Antwort zu (3): im Kern ja. Genauer: Der Ansatz ist das Produkt ψ = R(r) · Y(θ, φ) (Trennung der
  Veränderlichen in Kugelkoordinaten). Die Kugelflächenfunktionen sind nicht der Ansatz, sondern kommen als Lösung des
  Winkelanteils heraus (Eigenfunktionen des Drehimpulsquadrats, Eigenwert l(l+1)ħ²), für JEDES kugelsymmetrische
  Potential dieselben; der Radialteil hängt vom Potential ab und liefert beim Wasserstoff die Energien. Orbital =
  Radialteil mal Kugelflächenfunktion; die Formen kommen vom Winkelanteil. Es ist dieselbe Eigenwertgleichung wie in
  der linearen Algebra, nur mit einem Operator statt einer Matrix.
- Unterkapitel „Eigenwerte“ neu, 8 Seiten: Eigenwerte und Eigenvektoren ★; Charakteristisches Polynom ★; Eigenräume
  und Vielfachheiten ★; Diagonalisierbarkeit ★; Invariante Unterräume und Haupträume; Jordan-Normalform ★; Wofür die
  Jordan-Normalform gut ist (Potenzen, Exponentialfunktion einer Matrix, Systeme von Differentialgleichungen);
  Anwendungen. Das Kapitel hat damit 42 Seiten.
- Kugelflächenfunktionen, Richtung (nicht geschrieben): Physik → neues Kapitel „Quantenmechanik“ mit
  „Schrödinger-Gleichung als Eigenwertgleichung“, „Trennung in Kugelkoordinaten“, „Kugelflächenfunktionen“,
  „Wasserstoffatom: Radialteil und Orbitale“. Vorher nötig: „Zylinder- und Kugelkoordinaten“ (Mathe → Grundlagen).
  Orbitale als räumliche Gitterfläche gehen in der Figur (am 08:26 ausprobiert).
- Plan: (a) Kapitel `LINEARE_ALGEBRA_EINS` und acht Unterkapitel auf dem Pi anlegen. (b) Erste Runde, zwei Seiten,
  gründlich: „Eigenwerte und Eigenvektoren“ (Gleichung, Bild zum Anfassen, Rechenweg, Eigenraum als Unterraum) und
  „Charakteristisches Polynom“ (2×2 und 3×3, Proben über Spur und Determinante, Sonderfälle, komplexe Eigenwerte).
  Schreiben, ohne Pi prüfen (Leser, Formeln, Figuren, Messen, Zahlen nachrechnen), anlegen, ansehen. Nächste Runde:
  „Eigenräume und Vielfachheiten“, „Diagonalisierbarkeit“; danach die beiden Seiten zur Jordan-Normalform.
- Dazwischen (Nutzer, während der Arbeit, 10:55): „und auch die basistransformation will ich ganz ausführlich haben,
  also auf basis eingehen“ und „jakobimatrix war glaube ich auch ganz wichtig und das determinanten entwickeln“.
  Heißt für die Gliederung: „Basis“ wird eine eigene, ausführliche Seite (getrennt von „Dimension“); der Basiswechsel
  wird zwei Seiten („Koordinaten und Basiswechsel“ für Vektoren, „Basiswechsel bei linearen Abbildungen“); „Determinanten
  entwickeln (Laplace)“ wird eine eigene Seite mit Übungen neben „Determinanten mit dem Gauß-Verfahren“. Das Kapitel
  hat damit 45 Seiten. Die Jacobi-Matrix gehört nicht in die Lineare Algebra 1, sondern zu Analysis 2 (Ableiten bei
  mehreren Veränderlichen; Funktionaldeterminante beim Wechsel der Koordinaten, schließt an „Koordinatentransformation“
  an): als wichtiges Thema dort vorgemerkt. Reihenfolge der Runden: Eigenwerte (jetzt), dann Basis und Basiswechsel,
  dann Determinanten entwickeln, dann die Jordan-Normalform (braucht Diagonalisierbarkeit davor).
- (a) 10:55 auf dem Pi unter dem Konto des Nutzers (abgemeldet 204): Kapitel `LINEARE_ALGEBRA_EINS` „Lineare Algebra 1“
  (`knowledge_section` id 40, Adresse `/wissen/mathe/lineare-algebra-eins`), Unterkapitel ids 41 bis 48:
  `ALGEBRAISCHE_GRUNDBEGRIFFE`, `LINEARE_GLEICHUNGSSYSTEME`, `MATRIZEN`, `VEKTORRAEUME`, `LINEARE_ABBILDUNGEN`,
  `DETERMINANTEN`, `EIGENWERTE`, `SKALARPRODUKT_UND_ORTHOGONALITAET`.
- (b) Geschrieben und ohne Pi geprüft (Leser, Formeln, Figuren, in der Vorschau bei 1300, 1000 und 760 Pixeln keine
  Zeile verkleinert, Beispiele mit Zahlen nachgerechnet):
  - „Eigenwerte und Eigenvektoren“: 24 Gleichungen, 2 Animationen, 2 Figuren (Vektor im Kreis ziehen und sehen, wann
    A·v auf derselben Linie liegt; 24 Vektoren per Regler in ihre Bilder überführen, Eigenräume als Geraden). Inhalt:
    die Frage hinter der Gleichung, wofür man Eigenwerte braucht (bis zur Schrödinger-Gleichung), Umstellen zu
    (A − λE)v = 0 und det(A − λE) = 0, ein Beispiel in drei Schritten mit Probe, Eigenraum als Unterraum (mit
    Begründung), lineare Unabhängigkeit bei verschiedenen Eigenwerten (mit Begründung), Drehung ohne reelle
    Eigenwerte, „Was man sofort sehen kann“.
  - „Charakteristisches Polynom“: 13 Gleichungen, 1 Figur (Parabel mit Reglern für Spur und Determinante). Inhalt:
    Formel für zwei Zeilen über Spur und Determinante, die beiden Proben (Summe und Produkt der Eigenwerte), ein
    Beispiel mit drei Zeilen (nach der Zeile mit Nullen entwickeln, Faktoren stehen lassen), Sonderfälle,
    mehrfache Nullstellen (Vorgriff auf die Jordan-Normalform), komplexe Eigenwerte der Drehung.
- 11:00 auf dem Pi angelegt (abgemeldet 204), Unterkapitel `EIGENWERTE`, veröffentlicht:
  `01a226c0-2578-7c1e-bb00-722a97559708_de` `EIGENWERTE_UND_EIGENVEKTOREN`,
  `01a226c0-2c63-76d3-9519-170b038923fa_de` `CHARAKTERISTISCHES_POLYNOM`. Von außen im Firefox gesehen (11:02): beide
  Seiten laden, drei Figuren gezeichnet, kein Formelfehler; die Kapitelübersicht. Nicht gesehen: Figuren mit der Maus
  bedienen, Animationen, Handy, Chrome.
- **Fertig 11:02.** Nächste Runden in dieser Reihenfolge: (1) „Eigenräume und Vielfachheiten“, „Diagonalisierbarkeit“;
  (2) „Basis“, „Koordinaten und Basiswechsel“, „Basiswechsel bei linearen Abbildungen“; (3) „Determinanten entwickeln
  (Laplace)“; (4) „Invariante Unterräume und Haupträume“, „Jordan-Normalform“, „Wofür die Jordan-Normalform gut ist“.
  Vorgemerkt außerhalb des Kapitels: Jacobi-Matrix (Analysis 2), Kugelflächenfunktionen und Orbitale (Physik).

## 2026-11-29 10:49 – Frage: als Nächstes Lineare Algebra 1 oder Analysis 2?

- Ansage: „ok nun linalg 1 oder analysis 2?“
- Heißt: Er will meine Einschätzung, welches Kapitel als Nächstes drankommt. Kein Auftrag zum Schreiben.
- Meine Antwort (10:49): Lineare Algebra 1. Gründe: Analysis 2 (mehrere Veränderliche: Jacobi- und Hesse-Matrix,
  Definitheit, Extrema) setzt Matrizen, Determinanten und Eigenwerte voraus; die vorhandenen Seiten (Vektoren,
  Skalarprodukt, Kreuzprodukt, Metrik als Matrix, affine Abbildungen beim Barnsley-Farn) führen direkt dorthin;
  Analysis 2 baut auf Analysis 1 auf, und davon stehen erst 4 von rund 58 Seiten. Dazu gesagt: Mit einem weiteren
  Kapitel wird die Lücke in Analysis 1 nicht kleiner.
- Themenvorschlag Lineare Algebra 1 mitgegeben (nichts angelegt), Kapitel `LINEARE_ALGEBRA_EINS`, 8 Unterkapitel,
  38 Seiten (★ = Übungen):
  1. **Algebraische Grundbegriffe:** Gruppen; Ringe und Körper; Rechnen in endlichen Körpern
  2. **Lineare Gleichungssysteme:** Gauß-Verfahren ★; Zeilenstufenform und Rang ★; Lösungsmenge und Lösbarkeit ★;
     Gleichungssysteme mit Parameter ★
  3. **Matrizen:** Rechnen mit Matrizen ★; Matrixprodukt; Inverse Matrix ★; Transponierte und besondere Matrizen;
     Elementarmatrizen
  4. **Vektorräume:** Vektorraum und Unterraum ★; Linearkombination und Erzeugnis; Lineare Unabhängigkeit ★; Basis und
     Dimension ★; Summe und Durchschnitt von Unterräumen
  5. **Lineare Abbildungen:** Lineare Abbildung; Kern und Bild ★; Dimensionssatz ★; Darstellungsmatrix ★;
     Basiswechsel ★; Isomorphie
  6. **Determinanten:** Determinante und ihre Eigenschaften; Berechnen (Gauß, Laplace, Sarrus) ★; Determinante,
     Invertierbarkeit und Volumen; Cramersche Regel
  7. **Eigenwerte:** Eigenwerte und Eigenvektoren ★; Charakteristisches Polynom ★; Diagonalisierbarkeit ★;
     Anwendungen (Matrixpotenzen, Rekursionen)
  8. **Skalarprodukt und Orthogonalität:** Skalarprodukt und Norm; Orthogonalität und Gram-Schmidt ★; Orthogonale
     Projektion ★; Orthogonale und unitäre Matrizen; Symmetrische Matrizen und Hauptachsentransformation ★;
     Definitheit ★
- Fragen an den Nutzer: (1) Lineare Algebra 1 mit dieser Gliederung? (2) Erst Analysis 1 weiterschreiben oder gleich
  mit Lineare Algebra 1 anfangen?
- Antwort des Nutzers: siehe Eintrag darüber.

## 2026-11-29 10:21 – Theorie zu Fraktalen aus dem Repo des Nutzers in die Wissensdatenbank; Pi auf `1e5e205`

- Ansage: „https://github.com/codergod1337/JupyterNotebooks/tree/main/Fraktale da haben wir mal was zu fraktale
  gemacht, die theorie dazu will ich auch drin haben! und die code teile, also die plots machen wir dann in einem
  weiteren schritt in einer überarbeiteten version als jupyter oder pythonprojekt download. git ist gepusht“
- Heißt: (1) Sein eigenes Repo ansehen (Verzeichnis `Fraktale`); die THEORIE daraus soll in die Wissensdatenbank.
  (2) Code und Plots kommen NICHT jetzt: später, überarbeitet, als Jupyter- oder Python-Projekt zum Herunterladen
  (das ist das offene Stück zu den Dateien). (3) Er hat gepusht (`1e5e205` „solrmapping8“: ein Kommentar in
  `knowledgePaths.ts` und Doku): nach der festen Regel den Pi nachziehen.
- Plan: (a) Pi: `git pull`, Frontend bauen und starten (abgekoppelt). (b) Repo flach in ein eigenes leeres
  Verzeichnis im Scratchpad klonen, nur lesen, nichts daraus ausführen; aufschreiben, was an Theorie drinsteht.
  (c) Daraus die Seite(n) zu Fraktalen schreiben, ohne Pi prüfen, anlegen, ansehen.
- (a) Pi, 10:23 (abgekoppeltes Skript, nur Frontend): vorher Last 0,00, 12 GiB RAM verfügbar, 44,4 °C; Frontend-Image als
  `:vorher` (`91e904b42144`), `git pull --ff-only` auf `1e5e205`, `frontend` gebaut (6 s, Image `e885adac25a7`),
  `up -d --wait frontend`: der Container lief weiter (geändert war nur ein Kommentar, der Inhalt des Images ist
  gleich). Über nginx: `/` 200, `/wissen/mathe/analysis-eins` 200, `/api/session` 401. `/tmp` leer, Verbindung zu.
- (b) Repo flach nach `scratchpad/fremd/` geklont, nur gelesen (zwei Notebooks als Daten, nichts ausgeführt), danach
  gelöscht. `Fraktale/vortrag.ipynb` (54 Zellen): Beispielbilder (Barnsley-Farn mit seinen vier affinen Abbildungen,
  Sierpinski-Dreieck, Mandelbrot-Menge, Burning Ship), Selbstähnlichkeit (F als Vereinigung seiner Bilder,
  Kontraktionen, exakt/statistisch/quasi), Koch-Kurve (Ähnlichkeitsdimension, Box-Dimension mit Vorgehen, unendliche
  Länge), Newton-Verfahren (Vorschrift, quadratische und lineare Konvergenz, Scheitern, Prüfung im Nachhinein),
  komplexe Nullstellen (Einheitswurzeln über die Polarform, Hauptsatz der Algebra), Newton-Fraktal (jeder Randpunkt
  grenzt an alle Einzugsgebiete), Quellen. `fractals.ipynb`: dasselbe auf Englisch, ausführlicher zur Koch-Kurve.
- (c) Daraus vier Seiten geschrieben, ohne Pi geprüft (Leser, Formeln, Figuren, in der Vorschau bei 1300, 1000 und
  760 Pixeln keine Zeile verkleinert; auf „Newton-Verfahren“ dafür eine Gleichung umgestellt), Zahlen nachgerechnet:
  - „Selbstähnlichkeit“ (14 Gleichungen, 2 Figuren: Sierpinski-Dreieck mit Regler für die Schritte; Bahn der Folge
    z² + c mit ziehbarem c),
  - „Koch-Kurve und fraktale Dimension“ (12 Gleichungen, 3 Animationen, 2 Figuren: Koch-Kurve mit Regler; Gerade im
    Log-Log-Diagramm),
  - „Newton-Verfahren“ (9 Gleichungen, 3 Animationen, 2 Figuren: Tangentenschritte mit ziehbarem Startwert für
    x² − 2 und für den Kreislauf bei x³ − 2x + 2),
  - „Newton-Fraktal“ (9 Gleichungen, 2 Figuren: Einheitswurzeln mit Regler; Einzugsgebiete von z³ = 1 als grobes
    Raster aus 706 Rechtecken, darüber der ziehbare Startwert mit zwölf Schritten).
  Von mir dazu, nicht aus dem Vortrag: Fläche der Koch-Schneeflocke (8/5 des Dreiecks, geometrische Reihe), die
  Herleitung der Newton-Vorschrift aus der Tangente, das Beispiel √2 mit Zahlen, der Kreislauf 0 ↔ 1, die Erklärung
  des wilden Rands über den Punkt 0 und seine Urbilder, der Beweis, dass reelle Startwerte x₀ > 0 gegen 1 laufen.
  Weggelassen: die Zähltabelle der Kästchen (1, 3, 14, 68; hängt vom Gitter ab) und die Bilder (kommen mit den
  Programmen).
- Auf dem Pi unter dem Konto des Nutzers, 10:38 (eine Anmeldung, abgemeldet 204): Kapitel `FRAKTALE` „Fraktale“
  (`knowledge_section` id 39, Adresse `/wissen/mathe/fraktale`); Seiten veröffentlicht:
  `01a226ab-5ccf-719f-b859-2d3f9b04eeab_de` `SELBSTAEHNLICHKEIT`, `01a226ab-6616-711a-8985-98aa5204b3b1_de`
  `KOCH_KURVE_UND_DIMENSION`, `01a226ab-75fe-7e1f-b1ee-8a1d50ad2098_de` `NEWTON_FRAKTAL` (alle im Kapitel
  `FRAKTALE`), `01a226ab-6e31-757f-b7e8-a33dfdb964a1_de` `NEWTON_VERFAHREN` (Analysis 1 → Differentialrechnung).
- Von außen im Firefox gesehen (10:41): alle vier Seiten laden, alle acht Figuren gezeichnet, kein Formelfehler; die
  Übersicht `/wissen/mathe/fraktale`. Nicht gesehen: Figuren mit der Maus bedienen, Animationen, Handy, Chrome.
- Offen aus dieser Ansage: Code und Plots der Notebooks, überarbeitet, als Jupyter- oder Python-Projekt zum
  Herunterladen (braucht das nächste Stück zu den Dateien: FileClass für Programme, Upload, Element „Datei“).
- **Fertig 10:41.**

## 2026-11-29 09:57 – Analysis 1 anlegen, erste Runde schreiben; Seite zu Fraktalen

- Ansage: „ja das passt soweit, bijektiv injektiv und das zeug machst du bitte auch mit rein! ÜBERSICHTLICH mit
  skizzen. taylorreihe ist wichtig und taylor polynomentwicklung. fraktale würde ich eine steite widmen, denn aber in
  kombination mit informatik. weil ich es beeindruckend fand, wenn wir sowas wie das newtnfraktal plotten in kombi mit
  komplexen zahlen. wann was konvergiert und wann nicht. startwerte bei gewollter konvergenz weit weg von
  fraktalgrenzen. oder meinst du das passt da nicht dazu?“
- Heißt: (1) Die Gliederung vom 09:47 gilt. (2) Injektiv, surjektiv, bijektiv: eigene, übersichtliche Seite mit
  Skizzen (ich nehme sie aus „Abbildungen“ heraus, Unterkapitel 1 hat damit 7 Seiten). (3) Taylor ist ihm wichtig:
  Taylor-Polynom (Entwicklung) und Taylorreihe werden zwei Seiten, beide mit Übungen. (4) Neu: eine Seite zum
  Newton-Fraktal, verbunden mit Informatik (Programm dazu). (5) Frage an mich, ob das dazu passt: beantworten.
- Meine Antwort zu (5): passt, als Abschluss von „Differentialrechnung“: Seite „Newton-Verfahren“ (reell, wann es
  konvergiert, Startwert) und Seite „Newton-Fraktal“ (dasselbe Verfahren für z³ = 1 in der komplexen Ebene,
  Einzugsgebiete, Startwerte fern der Grenzen). Heute geht in der Figur: Startwert ziehen und den Weg der Iteration
  sehen, dazu ein grobes Raster der Einzugsgebiete. Das feine Bild mit Hineinzoomen braucht entweder ein Bild-Element
  oder das Python-Programm zum Herunterladen (das nächste Stück zu den Dateien); beides ist nicht gebaut.
- Plan: (a) Kapitel `ANALYSIS_1` und zehn Unterkapitel auf dem Pi anlegen; (b) erste Runde, drei Seiten: „Injektiv,
  surjektiv, bijektiv“ (sein ausdrücklicher Wunsch), „Vollständige Induktion“, „Übungen: Vollständige Induktion“ (Muster
  für die Übungen); je Seite schreiben, ohne Pi prüfen (Leser, Formeln, Figuren, Messen bei 1300/1000/760), anlegen,
  von außen ansehen, eintragen.
- 09:59: erster Versuch am Pi gescheitert (Zeitüberschreitung schon beim ersten Schritt der Anmeldung, nichts angelegt).
  Deshalb zuerst offline geschrieben. Neu im Scratchpad: `tools/vorschau.py` (Vorschau OHNE Pi: Frontend aus `dist`,
  Gliederung und Seiten aus Dateien), damit sich neue Seiten vor dem Anlegen ansehen und ausmessen lassen.
- Geschrieben und ohne Pi geprüft (Leser, jede Formel gesetzt, jede Figur gezeichnet, in der Vorschau bei 1300, 1000
  und 760 Pixeln keine Zeile verkleinert, alle Rechnungen der Aufgaben mit Zahlen nachgerechnet):
  - „Injektiv, surjektiv, bijektiv“: 11 Gleichungen, 4 Animationen, 3 Figuren (Übersicht mit vier Pfeilbildern;
    Pfeilspitzen zum Ziehen mit Anzeige injektiv/surjektiv/bijektiv; waagrechte Gerade am Graphen von x²).
  - „Vollständige Induktion“: 10 Gleichungen, 3 Animationen, 2 Figuren (Dominosteine mit Regler; zwei Treppen ergeben
    ein Rechteck), Beispiele Summenformel und Bernoulli-Ungleichung, typische Fehler.
  - „Übungen: Vollständige Induktion“: 6 Aufgaben (zwei Summenformeln, zwei Ungleichungen, Teilbarkeit, rekursive
    Folge), je Aufgabe Aufklapper „Ansatz“ und „Lösung“; 19 Gleichungen, die Lösungen als Kette in EINER Gleichung mit
    der Begründung rechts daneben. Aufgaben selbst geschrieben.
- 10:16 auf dem Pi unter dem Konto des Nutzers (zwei Anmeldungen, je abgemeldet 204): Der Key `ANALYSIS_1` wurde
  abgelehnt (400: ein Key muss mit einem Großbuchstaben enden), angelegt deshalb `ANALYSIS_EINS` „Analysis 1“
  (`knowledge_section` id 28, Adresse `/wissen/mathe/analysis-eins`) mit den zehn Unterkapiteln (ids 29 bis 38:
  `GRUNDBEGRIFFE`, `REELLE_ZAHLEN`, `KOMPLEXE_ZAHLEN`, `FOLGEN`, `REIHEN`, `STETIGKEIT`, `ELEMENTARE_FUNKTIONEN`,
  `DIFFERENTIALRECHNUNG`, `INTEGRALRECHNUNG`, `FUNKTIONENFOLGEN`). Seiten (veröffentlicht, Unterkapitel
  `GRUNDBEGRIFFE`): `01a22697-a8b5-7769-a7cf-fdcfe7da7899_de` `INJEKTIV_SURJEKTIV_BIJEKTIV`,
  `01a22697-af7b-712e-8a08-ad9be8371502_de` `VOLLSTAENDIGE_INDUKTION`,
  `01a22697-b6b6-744a-825f-28b9a3cc0a9e_de` `UEBUNGEN_VOLLSTAENDIGE_INDUKTION`.
- Von außen im Firefox gesehen (10:19): alle drei Seiten laden, 3 + 2 Figuren gezeichnet, kein Formelfehler; die
  Kapitelübersicht zeigt „Analysis 1 → Grundbegriffe“ mit den drei Seiten. Nicht gesehen: Figuren mit der Maus bedienen
  (Pfeilspitzen ziehen, Regler der Dominosteine), Animationen abspielen, Handy, Chrome.
- Nachgezogen: `konzept-wissensdatenbank.md`, `blockcontent.md`, `setup.md` (privat), Regeln; im Code nur ein Kommentar
  (`knowledgePaths.ts`: das Beispiel `ANALYSIS_1` war kein gültiger Key).
- **Fertig 10:19.** Nächste Runde (Vorschlag): „Abbildungen“, „Summen- und Produktzeichen“, „Binomialkoeffizienten
  und binomischer Lehrsatz“.

## 2026-11-29 09:47 – Vorschlag: Themen für Mathe → Analysis 1; Übungsaufgaben

- Ansage: „ich denke wir können mit mathe analisis 1 beginnen. und je unterüberüberschrift eine seite. mach mir doch
  mal einen themenvorschlag anhand von den gängigen analysis 1 themen. generell will ich auch übungsaufgaben zu den
  themen die ich wichtig finde, bei denen sämtliche mögliche fragestellungen, ansätze und gängige vereinfachung bei uni
  prüfungen dran kommen könnten“
- Heißt: Auf meine Frage (Dateien oder nächste Seiten) kommt als Nächstes Inhalt, und zwar Analysis 1 statt der
  nächsten Grundlagen-Seiten; das nächste Stück zu den Dateien wartet. Verlangt ist jetzt NUR ein Themenvorschlag,
  noch keine Seite. Meine Deutung von „je unterüberüberschrift eine seite“: Kapitel „Analysis 1“, darunter
  Unterkapitel, darunter je Unterüberschrift eine Seite (das ist genau Rubrik → Kapitel → Unterkapitel → Seite). Neu
  als Vorgabe: Übungsaufgaben zu den Themen, die ER wichtig findet, mit allen prüfungsüblichen Fragestellungen,
  Ansätzen und Vereinfachungen.
- Vorschlag (an den Nutzer gegeben 09:50), aus dem üblichen Stoff einer Analysis-1-Vorlesung, nichts übernommen, im
  Netz nichts nachgeschlagen: Kapitel `ANALYSIS_1` mit 10 Unterkapiteln und 55 Seiten (★ = dort schlage ich Übungen vor):
  1. **Grundbegriffe:** Aussagen und Beweisarten; Mengen; Abbildungen; Vollständige Induktion ★; Summen- und
     Produktzeichen; Binomialkoeffizienten und binomischer Lehrsatz ★
  2. **Reelle Zahlen:** Körper- und Anordnungsaxiome; Betrag und Ungleichungen ★; Supremum und Infimum ★;
     Vollständigkeit und archimedische Eigenschaft; Abzählbarkeit
  3. **Komplexe Zahlen:** Rechnen mit komplexen Zahlen ★; Polarform und Eulersche Formel; Wurzeln und Gleichungen ★
  4. **Folgen:** Konvergenz und Grenzwert ★; Rechenregeln und Einschließungssatz ★; Monotone und beschränkte Folgen ★;
     Teilfolgen und Häufungspunkte; Cauchy-Folgen; Wichtige Grenzwerte und die Zahl e ★; Limes superior und inferior
  5. **Reihen:** Konvergenz von Reihen ★; Vergleichskriterien ★; Quotienten- und Wurzelkriterium ★; Alternierende
     Reihen und Leibniz ★; Absolute Konvergenz und Umordnung; Cauchy-Produkt; Potenzreihen und Konvergenzradius ★
  6. **Stetigkeit:** Grenzwerte von Funktionen ★; Stetigkeit ★; Zwischenwertsatz ★; Maximum und Minimum;
     Umkehrfunktionen; Gleichmäßige Stetigkeit ★
  7. **Elementare Funktionen:** Exponentialfunktion und Logarithmus; Allgemeine Potenz; Sinus und Kosinus;
     Arkusfunktionen; Hyperbelfunktionen
  8. **Differentialrechnung:** Ableitung und Differenzierbarkeit ★; Ableitungsregeln ★; Mittelwertsatz ★; Monotonie
     und Extrema ★; Konvexität und Wendepunkte; Regel von L'Hospital ★; Taylor-Formel und Taylorreihe ★
  9. **Integralrechnung:** Riemann-Integral; Hauptsatz und Stammfunktionen ★; Partielle Integration ★; Substitution ★;
     Partialbruchzerlegung ★; Uneigentliche Integrale ★
  10. **Funktionenfolgen:** Punktweise und gleichmäßige Konvergenz ★; Grenzwerte vertauschen; Potenzreihen ableiten
      und integrieren
- Übungen, mein Vorschlag: je Unterkapitel eine eigene letzte Seite „Übungen: …“ (in der Prüfung kommen die Verfahren
  gemischt), je Aufgabentyp eine ContentBox, je Aufgabe die Stellung, einblendbar „Ansatz“ und einblendbar „Lösung“
  mit Schritten und Animationen. Geht mit den vorhandenen Elementen (Aufklapper mit eigenem Titel), kein neues Modell.
  Aufgaben schreibe ich selbst im Stil von Klausuren, nichts übernommen.
- Dem Nutzer gesagt: Sechs Themen meiner Grundlagen-Liste vom 08:13 (komplexe Zahlen, Exponentialfunktion und
  Logarithmus, Sinus und Kosinus, Ableitung, Integral, Taylor) schreibe ich nur einmal, in Analysis 1. Erste Runde wäre
  „Vollständige Induktion“, „Summen- und Produktzeichen“ und „Übungen: Vollständige Induktion“ als Muster.
- Fragen an den Nutzer: (1) Gliederung so? (2) Stimmen die ★?
- Antwort des Nutzers 09:57: Gliederung passt, siehe Eintrag 09:57.

## 2026-11-29 09:38 – Pi bauen: `fd80fac` (Schrift verkleinern, FileClass ohne Anmeldung lesbar)

- Ansage: „aktueller stand ist in git“
- Heißt: Der Nutzer hat committet und gepusht (`fd80fac` „solrmapping7“, 25 Dateien, liegt auf GitHub; Arbeitsbaum
  sauber). Nach der festen Regel baue ich den Pi jetzt, ohne zu fragen.
- Plan: Verbindung zum Pi, Bauskript per `scp`, abgekoppelt starten (erst bauen, dann starten, alte Images als
  `:vorher`), Log verfolgen; danach von außen prüfen (Seite lädt, neue Endpunkte ohne Anmeldung: normale Datei 404,
  Matrix), `setup.md`, hier eintragen.
- Vorher auf dem Pi (09:39): Last 0,01, 12 GiB RAM verfügbar, Platte 13 %, 44,4 °C, alle 5 Container liefen, Stand
  `4eab8e0`, Klon sauber bis auf die drei alten `._`-Dateien.
- Bau (abgekoppeltes Skript, `nohup`, `pipefail`): laufende Images als `:vorher` gesichert (Backend `0810c2134498`,
  Frontend `19ece98b4c64`), `git pull --ff-only` auf `fd80fac`, `backend` gebaut (24 s), `frontend` gebaut (8 s),
  erst danach beide gestartet (09:40:13). Backend: „Started Gebiter9kApplication in 17.445 seconds“, 0 ERROR,
  0 WARN. Danach 53,2 °C. Skripte, Log und PID-Datei aus `/tmp` gelöscht, Verbindung zu.
- Geprüft auf dem Pi über nginx: `/` 200, `/wissen` 200, `/api/session` ohne Anmeldung 401,
  `/api/share/knowledge-section` 200; neu: `/api/share/file-document/<64 Nullen>` 404, `…/download/<64 Nullen>` 404,
  `/api/share/file-document/keine-id` 400.
- Von außen geprüft (09:42 bis 09:45):
  - Dateien: unter dem Konto des Nutzers nur gelesen (31 Einträge an FileClass-Rechten, keiner mit `ANY`; 32 Dateien
    für alle sichtbar, 1 für Angemeldete, 15 nur Autor), abgemeldet. Neun echte Dateien (vier für alle sichtbar, eine
    für Angemeldete, vier nur Autor) OHNE Anmeldung: `/api/share/file-document/<id>` und `…/download/<id>` je 404;
    der alte Weg `/api/file-document/<id>` ohne Anmeldung 401; mit Anmeldung (Admin) weiter 200.
  - Verkleinern: ausgeliefert wird `index-Dct-PHJR.js`; „Skalarprodukt“ und „Bewegung“ bei 1300, 1000 und 760 Pixeln
    ohne Maßstab an einer Zeile, bei 500 Pixeln je sieben Zeilen mit Maßstab (0,47 bis 0,97): Das Netz greift.
  - Matrix „FileClass-AR“ im Firefox ohne Fenster unter dem Konto des Nutzers angesehen (nur gelesen; Sitzung per API,
    Cookies in den Browser, danach im Browser und per API abgemeldet, je 204): erste Spalte „Alle, auch ohne
    Anmeldung“, dahinter Admin, Moderator, Freigabe, User, File-Manager; 8 FileClasses, die neue Spalte überall leer.
  - NICHT geprüft: der gute Fall (eine Datei, die ein Besucher bekommt), weil noch keine FileClass `ANY` hat; das
    Setzen von „L“ in der neuen Spalte (hätte Daten geändert); der Lesefilter für einen angemeldeten User ohne ADMIN
    (es gibt kein solches Konto, mit dem ich mich anmelden kann).
  - Gesehen, nicht untersucht: In der Ecke der Matrix ist der erste Pinsel „·“ am linken Rand angeschnitten (Fenster
    1500 Pixel breit); die Ecke habe ich nicht geändert.
- `setup.md` (privat) und Regeln nachgezogen.
- **Fertig 09:45.** Offen: Doku-Nachträge dieses Eintrags sind nicht committet (nur `docu/`). Nächstes Stück zu den
  Dateien steht im Eintrag 08:55; was zuerst kommt (Dateien oder die nächste Runde Seiten), entscheidet der Nutzer.

## 2026-11-29 09:17 – Gleichungen so bauen, dass nie verkleinert werden muss; gzip ist kein Thema

- Ansage: „nein aber du versuchst nach möglichkeit gleichungen so zu strukturieren, dass wir niemals die schrift
  runterskalieren müssen!!! also nach möglichkeit mit teilen und zeilenumbrüchen arbeiten, wenn es die übersicht
  irgendwie zulässt, und zu deiner nervigen frage 2 was willst du […] mit gzip im nginx? hakts bei dir? warum
  brauchen wir das, was hast du wieder für eine […] struktur, dass das überhaupt nötig ist????“
- Heißt: (1) Keine Untergrenze für das Verkleinern. (2) Regel für mich beim Schreiben: Gleichungen teilen oder über
  mehrere Zeilen setzen, damit das Verkleinern gar nicht erst greift, soweit die Übersicht es zulässt; das Verkleinern
  bleibt nur das Netz darunter. (3) gzip: Frage beantworten (nichts braucht es, es wäre nur eine kürzere Übertragung),
  nicht bauen, nicht wieder fragen.
- Plan: Regel speichern. Dann auf allen sieben Seiten messen, welche Zeilen verkleinert würden (neues Frontend lokal,
  Daten lesend vom Pi, Fenster 1300, 1000 und 760 Pixel), diese Gleichungen umbauen (mehrzeilig oder geteilt), ohne Pi
  prüfen, auf dem Pi ändern (nur Inhalt), von außen ansehen. Die Notiz an „Skalarprodukt“ (7) kommt dabei zurück.
- Gemessen (09:19, alle sieben Seiten, Inhalt vom Pi): bei 1300 Pixeln würde 1 Zeile verkleinert (Kreuzprodukt 10),
  bei 1000 vier (Skalarprodukt 7; Kreuzprodukt 10, 11, 14), bei 760 zwölf (dazu Skalarprodukt 6, 8; Kreuzprodukt 9;
  Bewegung 6, 7; Vierervektoren 23, 24, 25). Koordinatentransformation, Figuren-Testseite und Vektoren: keine.
- Umgebaut (09:25, Skripte im Scratchpad, „Vierervektoren“ am Inhalt vom Pi): Produkt zweier Klammern in zwei
  Zeilen (Malpunkt bzw. Kreuz vor der zweiten), ausmultiplizierte Summen mit EINEM Produkt je Zeile, in „Bewegung“ die
  Strecke Δx ohne Doppelbruch ausgerechnet und erst danach durch Δt geteilt (jetzt 16 Gleichungen), in
  „Vierervektoren“ (23) bis (25) zweizeilig. Wo auch dann Notiz und Knopf nicht mehr passten (Kreuzprodukt 10, 11),
  steht die Begründung als Satz im Rechenweg; an Skalarprodukt (7) steht die Notiz „e_x · e_y = 0“ wieder.
  Neu gemessen mit dem umgebauten Inhalt: bei 1300, 1000 und 760 Pixeln wird auf keiner Seite eine Zeile verkleinert.
- Auf dem Pi geändert (09:25, eine Anmeldung unter dem Konto des Nutzers, abgemeldet 204; nur Inhalt, kein Bau):
  „Skalarprodukt“ (18 Gleichungen), „Kreuzprodukt“ (22), „Bewegung“ (jetzt 16), „Vierervektoren“ (27).
- Gesehen: „Skalarprodukt“, „Kreuzprodukt“, „Bewegung“ von außen im Firefox; Animationen abgespielt an Skalarprodukt
  (6) (neun Teile fliegen) und (7) (zwei gestrichen, Notiz steht), Bewegung (7) (zwei gestrichen). „Vierervektoren“
  von außen zweimal gescheitert (Leitung: Zeitüberschreitung, einmal Name nicht auflösbar), deshalb mit dem lokal
  ausgelieferten Frontend und dem gespeicherten Inhalt vom Pi angesehen: (23) bis (25) stehen zweizeilig.
- Regeln: neu `equations-never-scaled`; `decided-leave-as-is` um gzip ergänzt (nicht wieder fragen). Doku:
  `blockcontent.md` (Regel beim Schreiben mit Beispielen, „Getestet“), `setup.md` (privat).
- Dem Nutzer zu gzip geantwortet: nichts braucht es, keine Folge unserer Struktur, Thema erledigt.
- **Fertig 09:36.** Offen bleibt nur: Code vom 08:55 (Schrift verkleinern, FileClass ohne Anmeldung) wartet auf den
  Push des Nutzers, danach baue ich auf dem Pi. Nächstes Stück zu den Dateien steht im Eintrag 08:55.

## 2026-11-29 08:55 – Gleichung, die nicht in die Zeile passt: Schrift verkleinern; FileClass anonym lesbar

- Ansage: „ja das sollte nicht sein, können wir in sochen fällen wenn eine gleichung nicht in eine zeile passt die
  schrift runterskalieren bis es dann reinpasst? etwas nicht lesen zu können ist bei einer rechnung oder allgemein einer
  gleichung NICHT akzeptabel / zur frage 2. ich würde unsere python scripte die wir erstellen und hochladen nicht an
  eine anmeldung knüpfen. sprich die fileclass sollte auch anonym lesen dürfen“
- Heißt: (A) Auftrag: Passt eine Gleichung samt Notiz und Abspiel-Knopf nicht in ihre Zeile, wird ihre Schrift so
  weit verkleinert, bis sie passt (statt meines Vorschlags, die Notiz umzubrechen). (B) Entscheidung zu den Dateien an
  Wissensseiten: kein Zwang zur Anmeldung; die FileClass dieser Dateien soll auch ohne Anmeldung lesbar sein. Die Frage
  zu `gzip` ist nicht beantwortet.
- Plan: (A) zuerst, ein Stück für sich: Zeile der Gleichung misst sich und setzt ihren Maßstab (Paket `blockcontent`,
  Maße in `base.css`), Flug der Animation mit derselben Schriftgröße, Typprüfung, Bau, im Firefox ansehen
  (Skalarprodukt Zeile 7 mit Notiz), Doku. (B) danach: nachlesen, wie FileClass-Rechte, Lesefilter und Abruf einer
  Datei heute gebaut sind, dann das nächste baubare Stück („FileClass: lesen ohne Anmeldung“) bauen bzw. EIN Problem
  dazu nennen, falls eines im Weg steht.
- (A) gebaut und lokal geprüft (09:02): neu `blockcontent/elements/equationFitScale.ts` (Messen und Rechnen) und
  `useEquationFitScale.ts` (Hook mit ResizeObserver); geändert `EquationElementView.tsx` (Teile der Zeile tragen
  `data-equation-part`, Maßstab als CSS-Variable `--blockcontent-equation-scale` an der Zeile), `FormulaView.tsx`
  (`FORMULA_SELECTOR`), `base.css` (Schriftgröße mal Maßstab), `animation.css` (Notiz schrumpft mit). Typprüfung und
  Bau ohne Fehler. Im Firefox (neues Frontend lokal, Daten lesend vom Pi) bei 1600/1300/1000/760/500 Pixeln: nichts
  steht über; Zeile (7) von „Skalarprodukt“ mit Notiz: Maßstab 0,91/0,87/0,62/0,41/0,19. Doku: `blockcontent.md`.
  Zweifel für den Nutzer: auf schmalen Schirmen wird eine lange Gleichung winzig (0,19 bei 500 Pixeln).
- Nicht committet, nicht auf dem Pi. Nach Push und Bau: die Notiz „e_x · e_y = 0“ wieder an Zeile (7) von
  „Skalarprodukt“ setzen (steht dort seit 08:41 als Satz, weil sie über die Nummer lief).
- (B) nachgelesen (09:02 bis 09:08): Rechte einer FileClass = `FileClassAccessRole` (lesen, bearbeiten, hochladen je
  AR); beim Upload wandern die Leserechte als `readerAccessRoleKeys` ins Dokument; die eine Lesegrenze steht im
  `FileDocumentResolveService`; das Konzept sah „ohne Anmeldung: `visibility:ANY` und eine FileClass, die das erlaubt“
  schon vor; für Solr-Felder gibt es seit 2026-11-27 den festen Wert `ANY` bei „Wer liest“. Kein Problem im Weg.
- (B) gebaut (09:13), Stück „FileClass: lesen ohne Anmeldung“:
  - Backend: `FileClassAccessRoleService` (an der Stelle eines Rechts darf `ANY` stehen, nur mit Lesen, sonst 400),
    `FileDocumentResolveService` (Lesegrenze kennt Besucher: `readerAccessRoleKeys:ANY` UND `visibility:ANY`; für
    Angemeldete zählt `ANY` zu ihren Rollen), neu `FileDocumentShareController` (`GET /api/share/file-document/{id}`,
    `GET /api/share/file-document/download/{id}`), Kommentar in `application.yaml`. Keine neue Tabelle, keine neue
    Spalte, kein neues Solr-Feld. Kompiliert (`mvnw clean compile`, auch die Tests).
  - Frontend: neu `auth/access/readerAny.ts` (`READER_ANY`, vorher `SOLR_FIELD_READER_ANY` in `solr/SolrField.ts`,
    jetzt für beide Stellen), Matrix „FileClass-AR“ mit der ersten Spalte „Alle, auch ohne Anmeldung“ (jeder Pinsel
    setzt dort nur „L“, Hoverlay am Kopf), Anzeige im Tab „FileClass“ und auf der Seite einer Datei,
    `getReadableFileClassKeys`. Typprüfung und Bau ohne Fehler.
  - Doku: `entities/FileClassAccessRole.md`, `konzept-lesezugriff.md` (Abschnitt 4), `solr-cores/FILE.md` (Feld 6,
    zwei Endpunkte), `konzept-wissensdatenbank.md` (Frage 7, Richtung 6).
  - NICHT geprüft: nichts davon lief gegen ein echtes Backend (hier gibt es keins); die Matrix habe ich im Browser nicht
    gesehen (hinter der Anmeldung). Geprüft ist: es kompiliert, und der Code-Weg ohne Anmeldung führt nur über den
    neuen Controller (alle Aufrufer der geänderten Methoden durchgesehen).
- Aufgefallen, NICHT angefasst: (1) Die YAML sagt „ein Recht mit dem Key `ANY` darf es nicht geben“, der
  `AccessRoleService` prüft das aber nicht. (2) Ändert man die Rechte einer FileClass, behalten vorhandene Dokumente
  ihre `readerAccessRoleKeys` vom Upload (steht so auch im Kommentar der Matrix); „ohne Anmeldung“ wirkt also nur für
  Dateien, die danach hochgeladen werden.
- Nicht committet, nicht auf dem Pi. Nach Push: Pi bauen; dann von außen prüfen: eine normale Datei ist unter
  `/api/share/file-document/<id>` 404; die Matrix zeigt die neue Spalte.
- Nächstes Stück zu den Dateien (nicht begonnen): FileClass für Programme mit `ANY` „L“, Upload-Weg aus dem Editor
  einer Wissensseite (eigenes Ziel, eigener Endpunkt, Sichtbarkeit „alle“, nginx-Liste der Upload-Pfade), dann das
  Element „Datei“ im Inhalt und das Feld mit den Dateien im Dokument der Seite.
- **Fertig 09:13: beide Stücke gebaut, warten auf den Push des Nutzers.**

## 2026-11-29 08:18 – Vier Seiten schreiben (Vektoren, Skalarprodukt, Kreuzprodukt, Bewegung); Dateien aus dem Kern FILE verlinken

- Ansage: „ja das finde ich gut. zu einigen dingen später würde ich auch gerne python jupyter notebooks oder ganze
  programme anbieten, die dann eine simulation zu der geschichte machen. sprich wir müssen bei unseren wissensseiten
  das verlinken von unseren files im file solr kern ermöglichen“
- Heißt: Der Vorschlag vom 08:13 gilt (drei Kapitel „Grundlagen“, Unterkapitel in Mathe), anfangen mit den vier
  Seiten. Neu als Vorgabe: Wissensseiten sollen Dateien aus dem Kern FILE verlinken können (Notebooks, Programme zum
  Herunterladen; meine Deutung: nicht in der App ausgeführt, die Entscheidung vom 2026-11-21 bleibt).
- Plan: (1) nachlesen, wie Dateien, Rechte und Referenzen funktionieren, dem Nutzer EIN Problem dazu nennen (Seiten sind
  ohne Anmeldung lesbar, Dateien nicht) mit Ansatz und Frage; (2) die Seiten einzeln: schreiben (Skript im
  Scratchpad), lokal prüfen, auf dem Pi unter seinem Konto anlegen, hier eintragen. Reihenfolge: Vektoren und
  Komponenten, Skalarprodukt, Kreuzprodukt (vorher 3D in der Figur ausprobieren), Bewegung (Physik → Grundlagen).
  Dazu die Gliederung: Unterkapitel `VEKTOREN` und `KOORDINATEN` in Mathe → Grundlagen, Kapitel `GRUNDLAGEN` in Physik.
  Kein Code, kein Push nötig: Seiten sind Inhalt.
- Schritt 1 fertig: Frage zu den Dateien an den Nutzer gegeben („Sollen Besucher ohne Anmeldung verlinkte Dateien
  herunterladen dürfen, oder nur Angemeldete?“), Antwort steht aus; gebaut wird dazu erst nach der Antwort.
- Dazwischen (Nutzer, während der Arbeit): „nur als info für dich, wir müssen auch 3d skizzen darstellen können. das
  ist für molekülphysik strukturen und orbitale zwingend nötig“. Ausprobiert (08:26, Firefox ohne Fenster, die Figur
  wie in der App): räumlich geht mit der vorhandenen Bibliothek ohne Änderung am Code, geschrieben als
  `view = view3d(…)`, dann `point3d(view, x, y, z)`, `line3d(view, A, B)`, `sphere3d(view, M, r)`,
  `parametricsurface3d(view, fx, fy, fz, [u…], [v…])`. Gezeichnet: Vektoren mit Regler, Wasser-Molekül aus Kugeln und
  Bindungen, p-Orbital als zwei Gitterflächen. Nicht geht in der Sprache der Figur: `view.create(…)`, `.Z()`.
  Grenze: Flächen nur als Gitter (keine gefüllte, schattierte Oberfläche), keine Molekül-Dateien. Ob das für
  Molekülphysik reicht oder eine zweite Art Figur dazukommt, ist offen (nichts gebaut, steht in `blockcontent.md`).
- Werkzeuge im Scratchpad neu (der alte Stand war weg): `tools/seiten_helfer.py`, je Seite ein Skript, Prüfung des
  Inhalts mit dem echten Leser (`pruefe_inhalt.mjs`) und der Figuren im Firefox (`pruefe_figuren.sh`).
- Seite 1 „Vektoren und Komponenten“ geschrieben und ohne Pi geprüft (08:28): 7 Gleichungen, 3 Figuren, 1 Animation,
  kein Formelfehler, alle Figuren zeichnen.
- Auf dem Pi unter dem Konto des Nutzers (angemeldet, abgemeldet 204), fertig 08:31: Gliederung id 25
  `MATHE/GRUNDLAGEN/VEKTOREN` „Vektoren“, id 26 `MATHE/GRUNDLAGEN/KOORDINATEN` „Koordinaten“, id 27
  `PHYSIK/GRUNDLAGEN` „Grundlagen“; „Koordinatentransformation“ steht jetzt im Unterkapitel `KOORDINATEN` (Adresse
  bleibt, das Unterkapitel steht nicht darin); Seite `01a22635-ace9-71e5-b9d3-55d9a6d6899e_de` „Vektoren und
  Komponenten“ (`VEKTOREN_UND_KOMPONENTEN`, veröffentlicht, 7 `equationGuids`). Von außen im Firefox gesehen:
  `/wissen/mathe/grundlagen/vektoren-und-komponenten` mit 7 Gleichungen, 3 gezeichneten Figuren, Verweisen, Knopf der
  Animation; Kapitelübersicht mit „Vektoren“ und „Koordinaten“. Nicht gesehen: Figuren mit der Maus ziehen, Animation
  abspielen.
- Eigener Fehler an Seite 1 gefunden und behoben (08:35): Wurzelziehen und Kürzen standen in EINEM Schritt; jetzt
  Ausgang, Rechenweg (Wurzel auf beiden Seiten), Ergebnis, wie auf „Koordinatentransformation“. Seite hat 8 Gleichungen.
- Seite 2 `01a2263b-183e-7197-a88c-086d70a3dbe0_de` „Skalarprodukt“ (`SKALARPRODUKT`, Unterkapitel `VEKTOREN`,
  veröffentlicht, 18 Gleichungen, 5 Animationen, 1 Figur) angelegt 08:35, von außen gesehen. Animation zum
  Ausmultiplizieren abgespielt (9 fliegende Teile). Dabei gefunden: (a) ein Teil, der an ZWEI Stellen landet, braucht
  zwei ids übereinander (`\htmlData{id=axA}{\htmlData{id=axB}{…}}`), weil der Editor je id nur EIN Verhalten kennt;
  (b) in einer langen Zeile schieben sich Notiz und Abspielknopf über die Gleichungsnummer (Zeile mit vier Produkten);
  im Inhalt gelöst: Begründung als Satz im Rechenweg statt als Notiz. Zahlen in Figuren mit Dezimalkomma (Helfer `zahl`).
- Seite 3 „Kreuzprodukt“ geschrieben und ohne Pi geprüft (08:41): 22 Gleichungen, 4 Animationen, 2 Figuren (eine
  räumlich mit Regler und Parallelogramm, eine in der Ebene), kein Formelfehler. Die Rechnung im Raum steht als
  mehrzeilige Gleichung (`aligned` in EINER Gleichung), ob das gut aussieht, zeigt erst der Pi.
- Seite 3 `01a22640-3fc9-7823-a367-ccf187df866d_de` „Kreuzprodukt“ (`KREUZPRODUKT`, Unterkapitel `VEKTOREN`,
  veröffentlicht, 22 Gleichungen, 4 Animationen, 2 Figuren) angelegt 08:41, von außen gesehen. Mehrzeilige Gleichungen
  im Rechenweg stehen richtig (Vorzeichen in eigener Spalte, nachgebessert 08:45). „Skalarprodukt“ geändert (Satz statt
  Notiz in der langen Zeile).
- Seite 4 `01a22644-7f7a-74ed-8451-45403a75f5fc_de` „Bewegung: Ort, Geschwindigkeit, Beschleunigung“ (`BEWEGUNG`,
  Physik → Grundlagen, ohne Unterkapitel, veröffentlicht, 15 Gleichungen, 2 Animationen, 4 Figuren) angelegt 08:45, von
  außen gesehen (`/wissen/physik/grundlagen/bewegung`). „Vektoren und Komponenten“ dabei noch einmal geändert (Regler
  mit Dezimalkomma).
- Jede Anmeldung unter dem Konto des Nutzers wieder abgemeldet (viermal 204). Kein Code geändert, kein Bau, kein Push
  nötig.
- Nachgezogen (08:49): `docu/blockcontent.md` (Vorgabe 3D, „Räumlich“ und „Text in Figuren“ unter „Figuren“, „Offen“
  Punkt 5, neuer Abschnitt „Was an den vier Grundlagen-Seiten aufgefallen ist“), `docu/konzept-wissensdatenbank.md`
  (Grundlagen-Seiten, Richtung 6 und 7, offene Frage 7), `docu/setup.md` (privat), Regel `knowledge-base-module`.
- **Fertig 08:49.** Nicht gesehen: Figuren mit der Maus ziehen und drehen, Handy, Chrome, die Seiten im Editor
  des Wissensmanagers. Die Skripte der Seiten liegen nur im Scratchpad (kann verschwinden); maßgeblich ist der Inhalt
  im Kern.
- Offen beim Nutzer: (1) Dateien an Seiten: ohne Anmeldung herunterladbar oder nur für Angemeldete? (2) `gzip` auf
  dem Pi einschalten? (3) lange Zeile: Notiz und Abspiel-Knopf laufen über die Gleichungsnummer, Vorschlag: bei
  Platzmangel unter die Gleichung umbrechen (nur `base.css`). In Physik steht „Grundlagen“ hinter „Spezielle
  Relativitätstheorie“ (Reihenfolge im Wissensmanager am Griff änderbar).
- Nächste Runde (nach dem Ansehen durch den Nutzer): aus der Liste vom 08:13, Vorschlag „Basis und Basiswechsel“,
  „Zylinder- und Kugelkoordinaten“, „Newtons Gesetze“.

## 2026-11-29 08:13 – Vorschlag: welche Seiten in Mathe → Grundlagen

- Ansage: „so was hälst du davon weitere wissensdantenbank einträge zu machen, wir haben ja schon ein kleines beispiel
  zur koordinaten transformation. wenn du zu diesen themen dann von universitäten ähnliche dinge findest nimm das auch
  als inspiration, aber bitte nie einfach dinge kopieren. mach doch mal einen vorschlag was wir alles zu grundlagen
  machen könnten. also zu welchen themen wir eine seite kredenzen ;)“
- Gelesen: Protokoll (Stand Pi `4eab8e0`, nichts Angefangenes offen), Konzept Abschnitt 1. Im Netz nur die
  Inhaltsverzeichnisse von Vorkursen und „Rechenmethoden“ angesehen (Münster, Frankfurt, Bielefeld, Mainz, Göttingen,
  TU Dresden, LMU), nur für die Auswahl der Themen; nichts übernommen.
- Vorschlag (an den Nutzer gegeben 08:13), 16 Seiten in vier Unterkapiteln, je Seite eine Figur zum Anfassen und eine
  Herleitung: **Vektoren** (Vektoren und Komponenten; Skalarprodukt; Kreuzprodukt; Basis und Basiswechsel; Was ist
  eine Metrik), **Koordinaten** (Koordinatentransformation [gibt es]; Zylinder- und Kugelkoordinaten; Drehungen),
  **Funktionen** (Sinus/Kosinus am Einheitskreis; Exponentialfunktion und Logarithmus; komplexe Zahlen und Eulersche
  Formel), **Ableiten und Integrieren** (Ableitung; Integral mit Substitution und partieller Integration; Taylor;
  partielle Ableitung und Gradient; erste Differentialgleichungen). Anfangen würde ich mit Vektoren → Skalarprodukt →
  Kreuzprodukt. Zweifel: Kreuzprodukt und Kugelkoordinaten brauchen räumliche Bilder, 3D in der Figur ist nicht
  ausprobiert.
- Zwischenansage: „und obacht ich will ein mathe - grundlagen, physik grundlagen, evtl noch chemie“. Vorschlag
  deshalb für alle drei: **Physik → Grundlagen** (Größen und Einheiten; Messen und Unsicherheit; Bewegung: Ort,
  Geschwindigkeit, Beschleunigung; Newtons Gesetze; Arbeit und Energie; Impuls und Stöße; Drehbewegung; Schwingungen;
  Wellen und Überlagerung; Felder und Potential; Bezugssysteme) und **Chemie → Grundlagen** (Atombau und
  Periodensystem; Stoffmenge und Mol; chemische Bindung; Reaktionsgleichungen; ideales Gas; Gleichgewicht; Säuren und
  Basen; Redox; Energie bei Reaktionen; Reaktionsgeschwindigkeit). Physik und Chemie aus Allgemeinwissen, dafür nichts
  im Netz angesehen.
- **Stand 08:14: Vorschlag gegeben, warte auf seine Antwort (Frage 1). Nichts geschrieben, nichts angelegt.**

## 2026-11-27 16:21 – Push auf den Pi bringen: Figur, GUIDs, Verweise, Feld equationGuids, drei Seiten

- Ansage: „push ist durch.“
- Plan (Reihenfolge aus dem Eintrag 16:06, Stück 5): (a) Stand prüfen, Pi `git pull`, backend und frontend bauen,
  starten; (b) Feld `equationGuids` im Kern KNOWLEDGE über `POST /api/admin/solr-field` anlegen und prüfen, dass Solr
  es kennt, BEVOR eine Seite geschrieben wird; (c) Demoseite neu schreiben, Rubrik `PHYSIK` und Kapitel
  `SPEZIELLE_RELATIVITAETSTHEORIE` anlegen, „Figuren (Testseite)“ und „Vierervektoren“ anlegen; (d) prüfen:
  `equationGuids` im Dokument, Auflösen über `equationGuid`, im Browser Seite, Verweise, `/wissen/gleichung/<guid>`;
  (e) `setup.md`, Doku, Protokoll.
- (a) fertig (16:23): lokal = `origin/main` = `4eab8e0` („solrmapping6“), 87 Dateien; Pi gebaut (Backend 23 s, Frontend
  21 s), gestartet, Backend oben 16:23:01, 0 ERROR.
- (b) fertig (16:24): Feld `equationGuids` angelegt (`solr_field` id 62), der Abgleich hat es in Solr angelegt.
- (c) fertig (16:26): Demoseite neu (18 `equationGuids`), Rubrik `PHYSIK` (id 23) und Kapitel (id 24), Seiten
  „Figuren (Testseite)“ und „Vierervektoren“ angelegt (27 `equationGuids`); abgemeldet 204.
- (d) fertig (16:28): Auflösen über `equationGuid` ohne Anmeldung richtig (auch leer und 400); im Firefox von außen:
  Seiten, Verweise, Anker, „(↗)“, `/wissen/gleichung/<guid>`, Figuren (kalt nach etwa 4 s).
- (e) fertig (16:30): `setup.md`, `docu/blockcontent.md`, `KNOWLEDGE.md`; `/tmp` auf dem Pi leer, Verbindung zu.
- **FERTIG 16:30. Der Nutzer sieht es sich an.** Offen als Frage an ihn: nginx liefert Skripte unkomprimiert (gzip).
  Nicht committet: `docu/arbeitsprotokoll.md`, `docu/blockcontent.md`, `docu/solr-cores/KNOWLEDGE.md`.

## 2026-11-27 16:06 – Gleichungen referenzieren und verlinken; Gleichung bekommt intern eine GUID

- Ansage: „gleichungen referenzieren BENÖTIGEN WIR! ich möchte die auch verlinken. sprich eine gleichung bewkommt eine
  guid intern und im frontened zählen wir einfach laufend je seite durch, oder etwas vergleichbares!“
- Plan in Stücken (nach jedem läuft `npx tsc -b`):
  1. Format: `EQUATION` und `COLLAPSIBLE` tragen `guid` (UUID, vom Editor vergeben) statt `id`; Animationen nennen in
     `from` die GUID; überall im Code `guid` statt `id` (Naming-Regel: guid = UUID).
  2. Verweis im Text: `[[equation:<guid>]]` wird zur Nummer der Gleichung als Link; im Editor ein Knopf in der
     Textleiste, der die Gleichungen der Seite zur Wahl stellt.
  3. Verlinken: jede Gleichung hat einen Anker (`#eq-<guid>`), ihre Nummer ist der Link dorthin; eine Adresse mit
     Anker öffnet die Aufklapper um die Gleichung, rollt zu ihr und hebt sie hervor.
  4. Die drei Seiten-Skripte auf GUIDs umstellen, auf der SRT-Seite Verweise benutzen; lokal prüfen; Doku, Regeln.
  5. Nach dem Push: Pi (wie im Eintrag 15:50 geplant, jetzt mit diesem Stand).
- Zwischenansage (während Stück 2): „ja stelle dann auch sicher dass eine seite also das solr doc ein eigenes
  multivalued feld hat mit den gleichungs-guids dann können wir eine gleichung serverweit referenzieren. also für die
  suche. sprich wenn ich eine gleichung habe, kann ich die seite mit der gleichungsguid auflösen und dann direkt zu der
  jeweiligen gleichung springen, weisst du was ich meine? das bietet sich dann auch für code snippet sehr gut an“
- Stück 1 fertig (zwischen 16:06 und 16:17, Uhrzeit nicht einzeln festgehalten): `guid` statt `id` an `EQUATION` und `COLLAPSIBLE` (Format, Leser prüft UUID, Editor vergibt
  `crypto.randomUUID()`, Animationen, Adress-Parameter `open`); `tsc` grün.
- Stücke 2 und 3 fertig (ebenso): `equationAnchor.ts`, `inline/EquationReferenceLink.tsx`, `InlineReferenceContext.ts`,
  `elements/useEquationTarget.ts`, `EquationTargetContext.ts`, `EquationChoiceList.tsx` (auch im Popup „Animationen“),
  `editor/EquationReferencePopup.tsx`, Knopf „#“ in der Textleiste; Nummer der Gleichung ist ihr Link.
- Dazu (Zwischenansage) fertig (ebenso): Backend `KnowledgeContentReader`, Feld `equationGuids`
  (`gebiter.knowledge.field.equation-guids`, `gebiter.knowledge.content.*`), `KnowledgePageResolveRequest.equationGuid`,
  `./mvnw -o clean compile` grün; Frontend `/wissen/gleichung/<guid>` (`KnowledgeEquationPage.tsx`), Verweis auf
  Gleichungen anderer Seiten als „(↗)“.
- Stück 4 fertig (16:17): Seiten-Skript mit GUIDs (uuid5 aus Seiten-Key und Name, also stabil) und Verweisen; im Firefox
  gegen das nachgestellte Backend: Verweise, Anker, Aufklappen über die Adresse, „Zurück“, Sprung zur anderen Seite,
  `/wissen/gleichung/<guid>`, unbekannte GUID, Editor-Knopf. Doku (`blockcontent.md`, `KNOWLEDGE.md`, Konzept), Regel.
- **Stand 16:17: lokal fertig, `tsc`, `build` und Backend-Kompilieren grün, vorgemerkt, NICHT committet (macht der
  Nutzer). Als Nächstes Stück 5, sobald er gepusht hat, in DIESER Reihenfolge:** (a) Pi `git pull`, backend UND
  frontend bauen, starten; (b) unter seinem Konto das Feld `equationGuids` im Kern KNOWLEDGE anlegen
  (`POST /api/admin/solr-field`, nach dem Muster von `tags`: STRING, indexiert, gespeichert, mehrwertig, docValues,
  „vom Client“ NEIN, „Wer liest“ ANY) und prüfen, dass der Abgleich es in Solr anlegt, BEVOR eine Seite geschrieben
  wird; (c) Demoseite neu schreiben (PUT), Rubrik `PHYSIK` und Kapitel `SPEZIELLE_RELATIVITAETSTHEORIE` anlegen,
  „Figuren (Testseite)“ und „Vierervektoren“ anlegen (POST); (d) prüfen: `equationGuids` im Dokument,
  `POST /api/share/knowledge-page/resolve` mit `equationGuid`, `/wissen/gleichung/<guid>` im Browser.

## 2026-11-27 15:50 – Element „Figur“ (JSXGraph) einbauen; Prüfstein: SRT-Seite mit schwieriger Herleitung

- Ansage: „ja bau das mal ein, ich habe dir diese themen nur aufgelistet, weil ich befürchte dass dein modell noch
  nciht ausreichend ist um komplizierte mathematische herleitungen darzustellen die wir in quantenmechanik
  molekülphysik oder sonstigen fächern benötigen werden. da müssen wir ja noch integrieren und substituieren und was
  weiss ich noch nicht alles! da glaube ich reicht dein modell noch nicht aus. du kannst sonst auch gerne mal eine
  wissensseite zur SRT oder ART machen mit dem "G - mü nü" der ko und kontravariante scheiss! den so darstellen und
  erklären dass ich ihn endlich verstehe. oder relativistische impulse! das will ich darstellen können und auch
  editieren können mit unserem "editor"“
- Plan in Stücken (nach jedem läuft `npx tsc -b`):
  1. `jsxgraph` 1.14.3 ins Frontend; Element `FIGURE` (Text in JessieCode, Ausschnitt, Seitenverhältnis): Anzeige
     `blockcontent/figure/`, Bearbeiten-Teil, Leser, CSS. Die alte Skizze (`SKETCH`, `sketch/`) fällt dafür weg (angekündigt
     in der Antwort davor: ein Weg zu zeichnen); die Skizze der Demoseite wird eine Figur.
  2. Drei Seiten als Skripte im Scratchpad: Demoseite (Skizze → Figur), Testseite mit den fünf Figuren, SRT-Seite
     „Vierervektoren“ (ko-/kontravariant an einer Figur, Metrik, Minkowski, Viererimpuls, kinetische Energie mit
     partieller Integration und Substitution). Lokal im Firefox gegen das nachgestellte Backend prüfen.
  3. Doku, Regeln. Ehrlich festhalten, was an der SRT-Seite NICHT ging.
  4. Nach dem Push: Pi bauen; Rubrik „Physik“ / Kapitel „Spezielle Relativitätstheorie“ anlegen; die drei Seiten
     unter dem Konto des Nutzers schreiben.
- Stück 1 fertig (15:56), `npx tsc -b` und `npm run build` grün: `jsxgraph` 1.14.3 in `package.json`; neu
  `blockcontent/figure/` (`FigureView.tsx`, `JsxGraphFigureModule.ts`, `FigureBoundingBox.ts`, `figureTexts.ts`),
  `elements/FigureElementView.tsx`, `editor/FigureElementEditor.tsx`, `editor/NumberField.tsx`,
  `components/AutoSizeTextArea.tsx` (global, auch vom Code-Feld benutzt); Element `FIGURE` in Format, Leser, Listen;
  gelöscht: `sketch/`, `SketchEditor`, Element `SKETCH`, ihr CSS. JSXGraph ist ein eigenes Stück (259 kB gepackt),
  geladen erst mit der ersten Figur. Im Scratchpad geprüft: Die Sprache kann Regler, die von selbst laufen, Text mit
  Rechnung, Winkel, Pfeile, Flächen unter Kurven; `document` und `window` sind darin nicht erreichbar.
- Stück 2 fertig (16:02): Skript `…/scratchpad/tools/build_seiten_v3.py` schreibt drei Seiten nach `…/scratchpad/seiten/`:
  `koordinatentransformation-v3.json` (Figur statt Skizze), `figuren-testseite.json` (5 Figuren),
  `vierervektoren.json` (5 ContentBoxen, 27 Gleichungen, 2 Figuren, 7 Animationen). Im Firefox gegen das nachgestellte
  Backend (`serve_manager_v3.py`): alle 8 Figuren gezeichnet, kein Formelfehler, Animation abgespielt; Editor der
  SRT-Seite: Figur-Text ändern, kaputter Text, Ausschnitt, Formel mit Integral tippen, speichern. Die Achsen zeigen
  die Null (Vorgabe des Nutzers zu Skizzen); die Koordinaten beim Zeigen auf einen Punkt kommen von der Bibliothek.
- Stück 3 fertig (16:02): `docu/blockcontent.md` (Figuren; neuer Abschnitt „Was an der ersten schwierigen Seite gefehlt
  hat“), `KNOWLEDGE.md`, Konzept; Regeln `frontend-structure`, `MEMORY.md`.
- **Stand 16:02: lokal fertig, `tsc` und `build` grün, vorgemerkt, NICHT committet (macht der Nutzer). Als Nächstes Stück
  4, sobald er gepusht hat:** Pi `git pull`, NUR frontend bauen und starten; DANN sofort (a) die Demoseite neu
  schreiben (sie hat auf dem Pi noch `SKETCH` → „unbekanntes Element“), (b) Rubrik `PHYSIK` „Physik“ und Kapitel
  `SPEZIELLE_RELATIVITAETSTHEORIE` „Spezielle Relativitätstheorie“ anlegen (`POST /api/admin/knowledge-section`),
  (c) die Seiten „Figuren (Testseite)“ und „Vierervektoren“ anlegen (`POST /api/admin/knowledge-page`). Ist das
  Scratchpad weg: die Seiten stehen dann nirgends sonst, Skript nach `docu/blockcontent.md` neu schreiben.

## 2026-11-27 15:41 – Offene Fragen des Nutzers: Animationen anlegen/verdrahten, komplexere Skizzen und Plots (Bibliothek?)

- Ansage: „ok ob wir damit arbeiten können kann ich noch nicht abschlißend sagen, da ich noch nicht genau weiss wie wir
  die animationen anlegen und verdrahten und wie wir komplexere skizzen anlegen. vielleicht benötigen wir da auch noch
  die einere oder andere biliothek. zum beispiel spektrallinien einzeichnen können oder die bolzmannverteilung plotten
  oder der efeld in einem leiter oder die ortskurve eines pendels plotten, solche dinge müssen wir ja auch alles
  darstellen und anlegen können. oder doppelspaltexperiment“
- Plan: NICHTS im Projekt bauen. (1) Im Scratchpad eine fertige Bibliothek für Skizzen/Plots an seinen fünf Beispielen
  ausprobieren (neueste Version, Lizenz, als Text definierbar); (2) kurz antworten: wie Animationen heute angelegt
  werden (am Beispiel), was sie nicht können; ein Vorschlag für Skizzen mit Beleg; Frage nummeriert.
- Schritt 1 fertig (15:43), nur im Scratchpad (`…/scratchpad/skizzencheck`), nichts im Projekt: JSXGraph 1.14.3 (neueste
  Version laut npm, 2026-11-06, MIT oder LGPL, keine Abhängigkeiten, 996 kB, gepackt 259 kB). Eine Figur als TEXT in
  der Sprache der Bibliothek (JessieCode, `board.jc.parse(text)`), im Firefox ohne Fenster gezeichnet, 0 Fehler:
  Spektrallinien (Balmer, farbige Strecken auf einer Achse in nm), Maxwell-Boltzmann mit Regler T, E-Feld einer
  Punktladung als Vektorfeld, Ortskurve eines Pendels mit Zeit-Regler, Doppelspalt-Intensität mit Reglern d und b.
  Bild: `…/scratchpad/shots/600-skizzencheck.png` (links der Text, rechts die Figur). NICHT ausprobiert: Regler
  bewegen im Test (mein Prüfskript griff daneben), Differentialgleichungen, 3D, bewegte Wellenbilder, Einbau in React.
- Schritt 2 fertig (15:43): Antwort an den Nutzer: wie Animationen heute angelegt werden (ids in der Gleichung, Popup,
  Übergang n → n+1) und was sie nicht können (nichts über mehrere Gleichungen, keine Verbindung zu Skizzen);
  Vorschlag JSXGraph als Element „Figur“ (Text links, Figur rechts), Frage 1 ja/nein/anders.
- **Stand 15:43: warte auf die Antwort. Im Projekt kein Code geändert.** Nicht committet: `docu/arbeitsprotokoll.md`,
  `docu/blockcontent.md`.

## 2026-11-27 15:32 – Push auf den Pi bringen: Editor in Zeilen, ContentBox (Stück 5 des Eintrags 15:23)

- Ansage: „ist gepusht, musst du noch bauen oder hast du schon?“
- Plan: (1) Stand prüfen; (2) Pi: `git pull`, nur frontend bauen und starten; (3) SOFORT die Seite mit `CONTENT_BOX`
  neu schreiben (PUT nur `content`), abmelden; (4) von außen ansehen; (5) `setup.md`, Protokoll.
- Schritt 1 fertig (15:32): lokal = `origin/main` = `cd569a8` („solrmapping5“), 35 Dateien seit `04098bd`, nur
  Frontend und Doku.
- Schritt 2 fertig (15:33): Pi auf `cd569a8`, `frontend` gebaut (8 s), gestartet 15:33:10, altes Image `:vorher`.
- Schritt 3 fertig (15:33): Seite mit `CONTENT_BOX` neu geschrieben (8 441 Zeichen), abgemeldet 204, gegengelesen.
- Schritt 4 fertig (15:35): von außen im Firefox: Seite, Abspielen; angemeldet nur angesehen: Editor in Zeilen,
  nicht in einer ContentBox, kein eigener Scrollbereich, Ansicht JSON, Popup; abgemeldet 204. Keine Fehler.
- Schritt 5 fertig (15:35): `setup.md`, `docu/blockcontent.md`; `/tmp` auf dem Pi leer, Verbindung zu.
- **FERTIG 15:35. Der Nutzer sieht es sich an.** Nicht committet: `docu/arbeitsprotokoll.md`, `docu/blockcontent.md`.
  Auf dem Pi NICHT ausprobiert: im Editor ändern und speichern.

## 2026-11-27 15:23 – Editor umbauen: je ContentBox links ihre Definition, rechts sie selbst; ein Scrollbalken; „Kasten“ heißt ContentBox

- Ansage (nach dem Ansehen auf dem Pi): „darstellung viel besser ich will aber im editor kein inbox gescrolle! wir
  zeigen beim bearbeiten immer contenbox NENNE DEN GOTTVERDAMMTEN KASTEN AUCH CONTENTBOX!!! und eine kontentbox rechts
  hat links davon den code/ bzw den inhalt der sie definiert. wir machen nur einen scrollbalken auf der hauptansicht.
  den editor will ich selbst nicht in einer contenbox angezeigt haben, denn da wollen wir den maximalen platz, da wir
  ja die contentboxen in der "vorschau" haben so wie den code dazu je box. also hoffe du hast die aufgabe nun verstanden“
- So verstanden: (a) überall „ContentBox“ statt „Kasten“ (Oberfläche, Format `CONTENT_BOX` statt `BOX`, Code, Doku);
  (b) der Editor ist eine Folge von Zeilen: je Element der obersten Ebene links seine Definition (Ansicht „Elemente“:
  seine Karte; Ansicht „JSON“: sein Code), rechts es selbst, so wie die Seite es zeigt; (c) kein eigener Scrollbereich
  mehr, nur die Seite rollt; (d) der Editor steht nicht in einer ContentBox und nutzt die volle Breite; Speichern,
  Ansichten und „Animationen“ in einer Leiste, die oben stehen bleibt.
- Stücke: 1. Umbenennen `BOX` → `CONTENT_BOX`, „Kasten“ → „ContentBox“; 2. Zeilen-Editor, JSON je Element, Leiste,
  volle Breite; 3. lokal im Firefox prüfen; 4. Doku, Regeln; 5. nach dem Push: Pi bauen und die Seite mit
  `CONTENT_BOX` neu schreiben (sonst zeigt sie „unbekanntes Element BOX“).
- Stück 1 fertig (15:25): Format `CONTENT_BOX`, Oberfläche „ContentBox“ / „Neue ContentBox“, Code
  `ContentBoxElement`, `ContentBoxElementView.tsx`, `ContentBoxElementEditor.tsx`, Kommentare; `tsc` grün.
- Stück 2 fertig (15:27): `BlockContentFrame.tsx` (Rahmen für Formeln und Animationen, von Seite und Editor benutzt),
  `editor/ElementCardEditor.tsx`, `AddElementDropdown.tsx`, `ElementEditorScope.tsx` (statt `ElementsEditor.tsx`),
  `JsonValueEditor.tsx` (Code eines Elements, so hoch wie sein Text), `BlockContentEditor.tsx` neu (Leiste, Zeilen,
  `actions`), `KnowledgePageContentEditor.tsx` ohne ContentBox mit `main-wide`; CSS in `base.css` und `default.css`.
- Stück 3 fertig (15:28): `npm run build` grün; im Firefox gegen das nachgestellte Backend: Editor nicht in einer
  ContentBox, 1640 von 1700 px breit, kein eigener Scrollbereich, Leiste bleibt oben, 8 Zeilen (links Karte, rechts
  ContentBox), id vergeben, neue ContentBox mit Gleichung getippt, Ansicht JSON mit 10 Code-Feldern (halb getippt,
  gültig, unbekannte Art), Popup, Speichern. Keine Fehler.
- Stück 4 fertig (15:30): `docu/blockcontent.md`, `KNOWLEDGE.md`, Konzept; Regeln `wording-contentbox`,
  `editor-rows-one-scrollbar`, `MEMORY.md`.
- **Stand 15:30: lokal fertig, vorgemerkt, NICHT committet (macht der Nutzer). Als Nächstes Stück 5, sobald er gepusht
  hat:** Pi `git pull`, NUR frontend bauen und starten (Backend unverändert), DANN sofort die Seite mit `CONTENT_BOX`
  neu schreiben (PUT, `…/scratchpad/seiten/koordinatentransformation-v2.json`; die alte mit `BOX` zeigt sonst
  „unbekanntes Element BOX“).

## 2026-11-27 15:07 – Push auf den Pi bringen: Inhalt Fassung 2 (Stück 5 des Eintrags 14:30)

- Ansage: „ist gepusht bau fertig dann schau ich mir deinen pfusch an“
- Plan: (1) Stand prüfen (lokal = origin, was sich seit `d1abbf5` geändert hat); (2) Pi: `git pull`, backend und
  frontend bauen, dann starten (abgekoppelt, alte Images als `:vorher`); (3) SOFORT danach die Seite
  „Koordinatentransformation“ unter dem Konto des Nutzers in Fassung 2 schreiben (PUT nur `content`), abmelden;
  (4) von außen im Firefox ansehen; (5) `setup.md`, Doku, Protokoll.
- Schritt 1 fertig (15:07): lokal = `origin/main` = `04098bd` („solrmapping3“), 128 Dateien seit `d1abbf5`, außerhalb
  von Frontend und Doku nur `application.yaml`.
- Schritt 2 fertig (15:08): Pi auf `04098bd`, Backend 23 s, Frontend 20 s gebaut, gestartet, Backend oben 15:08:51,
  0 ERROR, 0 WARN; alte Images `:vorher`.
- Schritt 3 fertig (15:09): Seite auf dem Pi in Fassung 2 (8 393 Zeichen, `elements` + `animations`, Fassung 2 vom
  Backend eingetragen), abgemeldet 204, ohne Anmeldung gegengelesen.
- Schritt 4 fertig (15:15): von außen im Firefox: Seite, Aufklappen, Abspielen; angemeldet nur angesehen: Editor mit
  18 Formelfeldern, Popup; abgemeldet 204. Keine Fehler.
- Schritt 5 fertig (15:15): `setup.md`, `docu/blockcontent.md` (Test auf dem Pi), Regel `knowledge-base-module`; `/tmp`
  auf dem Pi leer, Verbindung zu.
- **FERTIG 15:15. Der Nutzer sieht es sich jetzt an; ob der Vorschlag brauchbar ist, sagt er danach.** Nicht committet:
  `docu/arbeitsprotokoll.md`, `docu/blockcontent.md`. Auf dem Pi NICHT ausprobiert: im Editor ändern und speichern.

## 2026-11-27 14:30 – BAUEN: Inhalt Fassung 2 (Elemente, Formeln über MathLive, Animationen als eigenes Modul)

- Ansage: „ja bau es endlich, wir haben lang und breit übefr die anforderungen geredet, und deinen dreck sehe ich erst
  wenn der editor funktioniert, also ob dein neuer vorschlag brauchbar ist“
- Gebaut wird der Vorschlag aus dem Eintrag 14:25 (dort steht das Format). Stücke:
  1. `mathlive` 0.111.4 ins Frontend; Paket `blockcontent/formula/` (setzen, Formelfeld, id vergeben). Kompiliert für sich.
  2. Umbau in einem Zug (dazwischen kompiliert es NICHT): Format 2, Leser, Anzeige je Element, `animation/`, Editor je
     Element, Popup „Animationen“; `math/`, `formulatext/`, `derivation/`, Karten „Größen“ und „Rechnung“ löschen.
  3. Demoseite in Fassung 2 schreiben (Skript im Scratchpad), lokal im Firefox gegen das nachgestellte Backend ansehen:
     Seite, Editor, Popup, Abspielen.
  4. Backend `content-format-version: 2`; Doku (`blockcontent.md`, `KNOWLEDGE.md`, Konzept), Regeln.
  5. Nach dem Push des Nutzers: Pi bauen (backend + frontend), Seite auf dem Pi in Fassung 2 schreiben.
- Stück 1 fertig (14:36), `npx tsc -b` grün: `mathlive` 0.111.4 in `package.json`/`package-lock.json`; neu
  `blockcontent/formula/`: `FormulaRenderer.ts`, `MathLiveFormulaRenderer.ts`, `useFormulaRenderer.ts`,
  `FormulaView.tsx`, `formulaIds.ts`, `splitLatexAtRelation.ts`, `MathLiveFormulaFieldModule.ts`, `FormulaField.tsx`,
  `formulaTexts.ts`. Noch von nichts benutzt. Stand im Git davor: `d1abbf5`.
- Stück 2 fertig (14:50), `npx tsc -b --force` GRÜN: Format 2 (`BlockContentJson.ts`: `elements` + `animations`),
  `elements/` (JSON, Modell, `ElementReader`, je Element eine Anzeige, Liste `elementViews.ts`), `sketch/` (eigener
  Leser, eigene Farbwahl statt „Größen“), `animation/` (Modell, Leser, `FlightAnimator`, Abspieler, Notiz + Knopf an
  der Gleichung über `EquationAddition`, Popup), `editor/` (je Element ein Bearbeiten-Teil, Liste `elementKinds.ts`,
  `ElementListEditor`, Knopf „Animationen“), `formula/FormulaPopup.tsx` für die Formel im Satz. Gelöscht: `math/`,
  `formulatext/`, `derivation/`, `BoxBlockView.tsx`, Karten „Größen“/„Rechnung“/„Kasten“, `FormulaInput.tsx`.
  CSS in `base.css` und `default.css` umgestellt. Noch NICHT im Browser gesehen.
- Zwischenansage des Nutzers (während Stück 3): „alles was mit animation zu tun hat bitte in eine eigene animation.css,
  das will ich weder in base noch in default css haben!“ Erledigt: `code/frontend/src/styles/animation.css` (Maße UND
  Farben des Animations-Moduls, im Layer `base`), eingebunden von `EquationAnimationProvider.tsx` und
  `EquationAnimationPopup.tsx`; in `base.css` und `default.css` steht nichts mehr dazu.
- Stück 3 fertig (15:00): `npm run build` grün. Demoseite Fassung 2 aus `…/scratchpad/tools/build_koordinatentransformation_v2.py`
  (6 Kästen, 2 Zwischenüberschriften, 18 Gleichungen, 4 Aufklapper, 10 Animationen, 8 393 Zeichen). Im Firefox ohne
  Fenster gegen das nachgestellte Backend gesehen: Seite (Nummern (1)…(18), Relationszeichen untereinander, Aufklapper
  in der Adresse `?open=c1`), Abspielen (aus der Notiz, Durchstreichen, Wandern, Bogen beim Seitentausch), Editor (42
  Karten, 18 Formelfelder, id vergeben, mit echten Tasten getippt, neues Element), Popup „Animationen“ (19 Gleichungen,
  Verhalten gewählt, Notiz getippt), JSON-Ansicht, Speichern (PUT). Keine Fehler in der Konsole.
- Stück 4 fertig (15:02): `application.yaml` `gebiter.knowledge.content-format-version: 2` (das Backend trägt sie bei
  jeder Änderung des Inhalts ein, sonst kein Backend-Code geändert); `docu/blockcontent.md` neu geschrieben,
  `docu/solr-cores/KNOWLEDGE.md` und `docu/konzept-wissensdatenbank.md` nachgezogen; Regeln `css-base-and-theme`
  (Ausnahme `animation.css`), `frontend-structure`, `knowledge-base-module`, `MEMORY.md`.
- **Stand 15:02: lokal fertig, `npx tsc -b` und `npm run build` grün, NICHT committet (macht der Nutzer). Als Nächstes
  Stück 5, sobald er gepusht hat:** Pi `git pull`, backend UND frontend bauen und starten; DANN sofort die Seite
  „Koordinatentransformation“ auf dem Pi in Fassung 2 schreiben (PUT unter seinem Konto, Inhalt aus
  `…/scratchpad/seiten/koordinatentransformation-v2-content.json`; ist das Scratchpad weg: Skript
  `build_koordinatentransformation_v2.py` neu schreiben nach `docu/blockcontent.md`). Bis dahin zeigt die Seite auf
  dem Pi nach dem Bau „… älteres Format (Fassung 1) …“ statt ihres Inhalts.

## 2026-11-27 14:25 – Vorschlag statt Bau: Editor nur Elemente und ids, Animationen als eigenes Modul mit Popup

- Ansage (während ich das Paket las, noch nichts gebaut): „was an dem editor nun so kompliziert sein soll erschliesst
  sich mir nicht, wir haben formeln und eine hand voll html elemente die animationen benötigen wir ja in einem
  separaten modul. sprich wir müssen ja nur die gleichungsnummer angeben und dann welches element mit welcher id sich
  wie in der nächsten gleichungsnummer verhält, das hat aber nichts im editor zu suchen, dort definiere ich nur die ids
  der elemente und animationen stelle ich mir in einem popup vor“ und „mach einfach einen vernünftigen SOLID vorschlag
  […]“
- Heißt: NICHT weiterbauen wie im Eintrag 14:21 geplant (dort steckte die Rechnung mit Schritten und Umformungen im
  Editor). Erst Vorschlag, dann sein Ja.
- Vorschlag (an den Nutzer gegeben 14:25), Fassung 2 des Inhalts, alles in EINEM Dokument:
  - `elements`: eine Handvoll Elemente, jedes mit genau einer Anzeige und einem Bearbeiten-Teil: Kasten (enthält
    wieder Elemente), Überschrift, Absatz, Liste, Hinweis, Gleichung (LaTeX, laufende Nummer, feste Kennung),
    Aufklapper (z. B. „Rechenweg“), Skizze (vorerst wie heute).
  - `animations`: getrennt davon, je Gleichung der Übergang zur nächsten: Notiz der Umformung und je id, was mit dem
    Teil geschieht (wandert zu id, wird gestrichen, kommt dazu). Bearbeitet in einem Popup, nicht in den Elementen.
  - Pakete: `blockcontent/` (Format, Leser, Anzeige je Element), `blockcontent/formula/` (MathLive dahinter:
    `FormulaView`, `FormulaField` mit „id vergeben“), `blockcontent/editor/` (nur Elemente), `blockcontent/animation/`
    (Modell, Abspieler = heutiger `TermFlightAnimator`, Popup).
  - Fliegt raus: `math/`, `formulatext/`, die Klassen der Rechnung in `derivation/`, Karte „Größen“, Karte „Rechnung“.
- **Stand 14:25: warte auf die Antwort (Frage 1: so bauen ja/nein/anders). Im Projekt kein Code geändert, MathLive noch
  nicht im Projekt installiert (nur im Scratchpad).** Nicht committet: `docu/arbeitsprotokoll.md`,
  `docu/blockcontent.md`, `docu/konzept-wissensdatenbank.md`.

## 2026-11-27 14:21 – Bauen: Formeln über MathLive, Namen an Teilen, ganze Seite (Kästen, Zwischenabschnitte) im Inhalt

- Ansage: „und ganz wichtig wir definieren immer die ganze seite in einem solr wissens dokument! sprich contentboxen
  und zwischen abschnitte oder sonstiges muss auch im richtext abbildbar sein! dann bau mal dss ich testen kann“
- Heißt: Vorschlag MathLive angenommen („dann bau mal“). Neu als Vorgabe: Die ganze Seite steht in EINEM Dokument;
  Kästen (ContentBox), Abschnitte dazwischen und Sonstiges gehören in den Inhalt und in den Editor.
- Plan in Stücken, nach jedem läuft `npx tsc -b`:
  1. Lesen, was da ist (`blockcontent/`), Format Fassung 2 festlegen.
  2. MathLive 0.111.4 einbauen: Anzeige einer Formel (`FormulaView`), Formelfeld mit Benennen (`FormulaField`).
  3. Format 2 lesen und anzeigen: Blöcke = Kasten ODER Element direkt auf der Seite; Elemente = Zwischenüberschrift,
     Absatz, Liste, Gleichung, Rechnung, Hinweis, Skizze. Rechnung und Animation an den Namen. `math/` und
     `formulatext/` löschen.
  4. Editor auf Format 2.
  5. Demoseite in Format 2 schreiben, lokal im Firefox ansehen (nachgestelltes Backend).
  6. Backend: `content-format-version` 2. Doku (`blockcontent.md`, `KNOWLEDGE.md`, Konzept), Regeln.
  7. Nach dem Push des Nutzers: Pi bauen, Seite auf dem Pi in Format 2 schreiben.
- Stück 1 angefangen 14:21 (nur gelesen), dann vom Nutzer umgelenkt, siehe Eintrag darüber. Nichts gebaut.

## 2026-11-27 14:15 – Vorschlag: fertiger Formel-Editor im Editor, Namen an Teilen der Formel für die Animation

- Ansage: „normales latex hilf uns nichts, denn wir sollten jedem element eine id mitgeben KÖNNEN, genau dann wenn es
  in eine animation muss, kannst du […] nun etwas vorschlagen mit dem wir das umsetzen können. ich will das rad auch
  nciht neu erfinden müssen. ich stelle mir vielleicht einen formeleditor innerhalb vom richtexteditor vor. dann haben
  wir auch eine übersicht wie viele gleichungen wir auf einer seite haben, latex style“
- Plan: NUR Vorschlag, nichts im Projekt bauen. (1) nachsehen, worauf der heutige Rich-Text-Editor der Plattform
  aufsetzt; (2) im Scratchpad (nicht im Projekt) einen fertigen Formel-Editor ausprobieren: neueste Version, Lizenz,
  bleiben Namen an Teilen beim Setzen und beim Bearbeiten erhalten, gehen Maxwell, Integral mit Grenzen, Bra/Ket,
  Matrix; (3) Vorschlag in einer Nachricht, Frage nummeriert; Konzept nachziehen.
- Schritt 1 fertig (14:15): Der Rich-Text-Editor der Plattform (`components/RichTextEditor.tsx`) ist Eigenbau
  (`contentEditable` + `execCommand`), keine Bibliothek im Projekt.
- Schritt 2 fertig (14:18), nur im Scratchpad (`…/scratchpad/formelcheck`), nichts im Projekt: MathLive 0.111.4
  (neueste Version laut npm, 2026-10-31, MIT, keine Abhängigkeiten). Gesetzt in Node und im Firefox ohne Fenster:
  Name an einem Teil (`\cssId{r1}{…}` → `id`, `\htmlData{mark=r1}{…}` → `data-mark`) steht im gesetzten Bild als
  eigenes Element mit Lage; im Eingabefeld `<math-field>` bleibt er beim Laden und beim Weitertippen erhalten; eine
  Auswahl bekommt per `insert('\cssId{name}{#@}')` einen Namen; ohne Fehler gesetzt: Maxwell, Integral mit Grenzen,
  Ket, Bra-Ket, Matrix, Indizes, `\cancel`. Größe: Editor 847 kB (gepackt 229 kB), nur Anzeige 401 kB (113 kB),
  Schriften 260 kB. NICHT ausprobiert: Einbau in die React-App, das Wandern zwischen zwei Zeilen.
  Bild: `…/scratchpad/shots/200-formelcheck.png`.
- Schritt 3 fertig (14:18): Vorschlag an den Nutzer (MathLive als Formelfeld im Editor, Namen per Markieren, Baustein
  „Gleichung“ mit Nummer, Liste der Gleichungen), Konzept und Regel nachgezogen.
- **Stand 14:18: warte auf die Antwort des Nutzers (Frage 1: MathLive ja/nein/anders). Kein Code geändert.** Nicht
  committet: `docu/arbeitsprotokoll.md`, `docu/blockcontent.md`, `docu/konzept-wissensdatenbank.md`.

## 2026-11-27 14:09 – Kritik des Nutzers: Format und Formel-Eingabe sind aus dem Inhalt der Demoseite abgeleitet

- Ansage (nach dem Ansehen des Editors auf dem Pi): „du sollst nicht ein modell anhand des inhalts entwerfen […]“ und
  „wir wollen da später formaln und herleitungen aus der elektrodynamik und quantenmechanik abbilden, da funktioniert
  das mit deiner […] eingabe so nicht mehr“.
- Was stimmt: Der Term-Baum (`blockcontent/math/`: Summe, Produkt, Bruch, Potenz, Wurzel, Funktion, Klammer, Minus) und
  die getippte Schreibweise (`blockcontent/formulatext/`) kennen genau das, was die Koordinatentransformation braucht.
  `∇ × E = −∂B/∂t`, `∮`, Indizes, Matrizen, `Ĥ|ψ⟩` lassen sich weder eingeben noch ablegen.
- Plan: NICHT bauen, bevor er ja sagt. Eine Nachricht: was, Auswirkung, Ansatz (Formeln als LaTeX getippt und so
  abgelegt, Teile für die Animation benannt; Term-Baum und eigene Schreibweise fliegen raus), Frage 1 ja/nein/anders.
- Festgehalten 14:09: Regel `model-not-from-content` (neu), `knowledge-base-module` und `MEMORY.md` nachgezogen,
  `docu/konzept-wissensdatenbank.md` (Entscheidungen), `docu/blockcontent.md` (Offen).
- **Stand 14:09: warte auf die Antwort des Nutzers. Kein Code geändert.** Nicht committet: `docu/arbeitsprotokoll.md`,
  `docu/blockcontent.md`, `docu/konzept-wissensdatenbank.md`.

## 2026-11-27 14:02 – Push `d1abbf5` auf den Pi bringen (Editor mit Karten, Auszeichnung, Minus, Skizze, neue Seite)

- Ansage: „hab gepusht“
- Geprüft 14:02: lokal = `origin/main` = `d1abbf5`; seit dem Stand des Pi (`b972d64`) nur Frontend und Doku, Backend und
  Compose unverändert; kein geheimer Wert aus `code/.env` im Diff (8 geprüft, 0 Treffer).
- Plan: (1) Pi: `git pull`, `frontend` bauen und starten; (2) von außen und angemeldet im Browser ansehen (Seite,
  Link „Seite bearbeiten“, Editor mit Karten, „neue Seite“ nur öffnen, nichts anlegen); (3) `setup.md`, Protokoll.
- Schritt 1 fertig (14:02): Pi von `b972d64` auf `d1abbf5`, `frontend` gebaut (7 s) und gestartet, altes Image
  `:vorher` (`1c442a1411aa`), nginx ok, `/solr/` weiter da, `/tmp` leer, Verbindung zu.
- Schritt 2 fertig (14:04): im Firefox von außen. Ohne Anmeldung: Seite mit 6 Kästen, kein Bearbeiten-Link. Angemeldet
  unter dem Konto des Nutzers, nur angesehen, abgemeldet (204): Link „Seite bearbeiten“ → Editor („Zurück zu
  Koordinatentransformation“), 7 Karten, 28 Formelfelder ohne Fehler, 4 Leisten, Skizze als 8 Elementzeilen, Vorschau
  6 Kästen, Ansicht JSON 23 014 Zeichen; Popup „neue Seite“ öffnet mit Rubrik „Mathe“. Keine Fehler.
- Schritt 3 fertig (14:04): `setup.md` (Bau 14:02), `docu/blockcontent.md` (Test auf dem Pi).
- **FERTIG 14:04.** Nicht committet (macht der Nutzer): `docu/arbeitsprotokoll.md`, `docu/blockcontent.md`. Auf dem Pi
  NICHT ausprobiert: im Editor ändern und speichern, „neue Seite“ wirklich anlegen. Nächste offene Stücke: Seite
  verschieben, Reihenfolge der Seiten, Indizes/Vektoren/Integrale, Überschriften/Bilder/Tabellen, HTML-Editor ablösen.

## 2026-11-27 13:37 – Die fehlenden Stücke des Editors einbauen

- Ansage, wörtlich (auf meine Liste „Noch nicht drin“): „dann mach es rein du fauler sack“
- Lage 13:37: letzter Commit weiter `b972d64` (= `origin/main`); der ganze Editor von 13:24–13:36 liegt lokal und
  ungepusht (63 Einträge in `git status`, Typprüfung und Bau grün).
- Stücke, jedes für sich grün:
  1. Text: fett, kursiv, Link, Formel mitten im Satz, dazu Listen (`blockcontent/inline/`, Teil `LIST`).
  2. Minus in Formeln (Term `NEGATIVE`: Modell, Zeichner, Leser, getippte Formeln).
  3. Neue Seite im Browser anlegen (Wissensmanager, Reiter „Seiten“, geführt).
  4. Skizze im Editor als Liste ihrer Elemente mit Feldern.
  Nicht dabei, wie gesagt: den HTML-Editor (Profiltext usw.) ablösen.
- Stück 1 im Code (13:41), Typprüfung grün, im Browser noch nicht gesehen: `blockcontent/inline/` (`InlineMarkupParser.ts`:
  `**fett**`, `*kursiv*`, `[Text](Adresse)`, `$Formel$`, `\` nimmt die Bedeutung; nachsichtig, Offenes bleibt Text;
  `InlineNode.ts`, `InlineTextView.tsx`: Links nur `https://`, `http://`, `mailto:` oder intern `/…`); Teil `LIST`
  (`ordered`, `items`); `BlockContentReader` liest Auszeichnung in Absatz, Hinweis, Listenpunkt (eine Formel im Satz,
  die sich nicht lesen lässt, bleibt als Text mit Hinweis stehen); `BoxBlockView`; Editor: `InlineTextArea.tsx`
  (Leiste fett/kursiv/Link/Formel), Liste in `BoxBlockCard.tsx`.
- Stück 2 im Code (13:41): `math/NegativeTerm.ts`, `visitNegativeTerm`, Summe zeichnet „−“ vor einem negativen Summanden;
  JSON `NEGATIVE`; getippt `a - b`, `-a`, `x^-1`, auch mit dem echten Minuszeichen. Probe mit Node: 57 Fälle, 0 falsch
  (alle 20 Formeln der Demoseite weiter gleich).
- Stück 3 im Code (13:46): `knowledgemanager/page/NewKnowledgePagePopup.tsx` (Rubrik → Kapitel → Unterkapitel, wenn
  es welche gibt → Titel und Key mit Vorschlag aus dem Titel), Knopf „neue Seite“ in `KnowledgePageTab.tsx`,
  `useKnowledgePage.createKnowledgePage`; die Seite entsteht als Entwurf mit `{"blocks":[]}`, danach der Editor.
- Stück 4 im Code (13:46): `blockcontent/editor/SketchEditor.tsx` (Feld, Nullpunkt, Länge der 1, Achsen; Elemente
  Punkt, Strecke, Winkel, rechter Winkel als Zeilen mit Zahlenfeldern), `BoxBlockCard.tsx` nutzt ihn statt des
  JSON-Felds; `BlockContentJson.ts` mit den Typen der Skizze; der Leser nimmt geleerte freiwillige Texte als „nicht
  vorhanden“.
- Alle vier geprüft (13:45): Typprüfung und Bau grün; im Firefox gegen das nachgestellte Admin-Backend: Auszeichnung
  (fett, kursiv ineinander, Link außen/innen, Formel im Satz, kaputte Formel als Text mit Hinweis), Leiste „fett“,
  Liste nummeriert, `cos φ - 1 = -x / r` mit zwei Minuszeichen, Skizze mit 8 Elementzeilen (Punkt verschoben, Punkt
  angehängt), speichern; „neue Seite“: Schritte erscheinen nacheinander, Key-Vorschlag
  `WAS_IST_EINE_METRIK_UEBUNG`, nach dem Anlegen der Editor des Entwurfs. Keine Fehler. Gegen das echte Backend
  NICHT geprüft.
- Doku (13:46): `docu/blockcontent.md` (Auszeichnung, `LIST`, `NEGATIVE`, Editor, Offenes, Tests),
  `solr-cores/KNOWLEDGE.md`, Konzept.
- **Wartet auf den Nutzer (13:46): Commit + Push** (alles seit `b972d64`: Link „Seite bearbeiten“, globales Paket
  `blockcontent`, Karten-Editor, Auszeichnung, Minus, Skizze, neue Seite). Danach Pi bauen (nur `frontend`) und dort
  ansehen. Offen und nicht angefangen: HTML-Editor ablösen, Seite verschieben, Reihenfolge der Seiten, Indizes/
  Vektoren/Integrale, Überschriften/Bilder/Tabellen im Text.

## 2026-11-27 13:24 – Editor-Modus bauen wie vorgeschlagen, und zwar als ALLGEMEINEN Editor (nicht nur Wissensdatenbank)

- Ansage, wörtlich: „ok zueück zur ausgangsfrage, ja bauen den editor mal so. ganz wichtig ich würde das genre als
  allgemeinen richtext editor nutzen wollen, wenn wir uns schon die mühe machen so ein ding anzulegen dann gleich
  richtig, stimmst du mir zu?“
- Meine Antwort (im Chat): ja, mit zwei Punkten: (1) Format, Leser, Anzeige und Editor kommen in ein eigenes globales
  Paket, unabhängig von der Wissensdatenbank; (2) „Rich-Text“ ist es erst mit fett, kursiv, Links, Listen im Text, das
  kommt als eigener Schritt; der vorhandene HTML-Editor (`components/RichTextEditor`, gespeicherte Texte) wird nicht
  im selben Zug abgelöst.
- Bestätigt ist damit der Vorschlag von 13:14: Bausteine als Karten mit Feldern, Formeln als getippter Text
  (`r · cos φ = r#weg · x / r`; `/` Bruch, `^` Potenz, `√( )`, Funktionen; Größen am Zeichen erkannt; `#name`
  zum Verfolgen), Vorschau daneben, JSON als zweite Ansicht.
- Stücke, jedes für sich grün (der Nutzer committet auch mittendrin):
  A. Umzug ins globale Paket `code/frontend/src/blockcontent/` (bisher `knowledge/content`, `knowledge/math`,
     `knowledge/derivation`, `knowledge/sketch`); Namen `Knowledge…` → `Block…`/neutral; CSS-Klassen `knowledge-…`
     des Inhalts → `blockcontent-…`. Kein Verhalten ändert sich.
  B. Formeln als Text: Leser und Schreiber (Text ↔ Term-JSON), Probe: Die Demoseite übersteht hin und zurück.
  C. Editor: Karten je Baustein mit Feldern, Ansicht „JSON“ daneben, im Wissensmanager eingesetzt.
  D. Doku, Protokoll. Danach (eigene Stücke): Skizze als Elementliste, neue Seite anlegen, Text mit fett/kursiv/Link/
     Liste, Minus und weitere Schreibweisen in Formeln.
- Lokal liegt noch ungepusht der Link „Seite bearbeiten“ von 13:13 (kommt mit dem nächsten Commit mit).
- Stück A fertig (13:27): umgezogen nach `code/frontend/src/blockcontent/` (`math/`, `derivation/`, `sketch/`, dazu
  `BlockContent.ts`, `BlockContentReader.ts`, `BlockContentError.ts`, `BlockContentView.tsx`, `BoxBlockView.tsx`,
  `SketchContent.ts`, `SketchContentView.tsx`, `blockContentFormat.ts`); CSS-Klassen des Inhalts heißen
  `blockcontent-…`; Typprüfung grün. Dateien nur verschoben (`mv`, kein `git mv`: der Index bleibt unberührt).
- Stück B fertig (13:28): `blockcontent/BlockContentJson.ts` (Typen des JSON), `blockcontent/formulatext/`:
  `FormulaTextParser.ts` (Text → Term-JSON), `FormulaTextPrinter.ts` (Term-JSON → Text), `FormulaTextError.ts`,
  `formulaHighlights.ts`. Schreibweise: `+`, `·`/`*`, `/` (bindet stärker als das Produkt), `^`, `√( )`/`sqrt( )`,
  Funktion = Name aus ≥ 2 Buchstaben vor einem Term oder ein Buchstabe direkt vor einer Klammer, `( )` sichtbar
  (fällt als Zähler/Nenner/Exponent/Radikand weg), `{ }` unsichtbar, Größe am Zeichen erkannt, Marke `#name` mit
  Farbe `:0`–`:5`, Gleichung `links = rechts`, Verweis `@name`. Kein Minus (der Term-Baum kennt es nicht). Probe mit
  Node (`tools/formula_roundtrip.ts`, Wegwerf): alle 20 Formeln der Demoseite hin und zurück gleich, z. B.
  `r#radiusFactor · cos#cosine φ = r#cancelledRadiusFactor · x / r` und
  `√#rootOfRadiusSquared:5(r^2#squareOfRadius:5) = √#rootOfSumOfSquares:5(x^2 + y^2)`; 19 eigene Fälle stabil,
  9 Fehlerfälle abgelehnt mit Meldung. Typprüfung grün.
- Stück C lokal fertig (13:35), nicht committet. Neu `blockcontent/editor/`: `BlockContentEditor.tsx` (Ansichten
  „Bausteine“/„JSON“ in der Adresse `?editorView=json`, Vorschau daneben), `BlockContentCardsEditor.tsx`,
  `QuantitiesCard.tsx`, `BoxBlockCard.tsx`, `DerivationBlockCard.tsx`, `FormulaInput.tsx`, `EditorCard.tsx`,
  `listChanges.ts`, `blockContentEditorTexts.ts`; `knowledgemanager/page/KnowledgePageContentEditor.tsx` nutzt den
  Editor (nur noch Stand, Verwerfen, Speichern); `BlockContentReader` duldet leeren Titel/Absatz/Hinweis (im Editor
  entstehen sie leer), `BoxBlockView` zeichnet leere nicht; `base.css` (`.blockcontent-editor…`, Vorschau richtet
  sich per Container-Abfrage nach ihrer eigenen Breite), `default.css`. Typprüfung und Bau grün. Im Firefox gegen
  das nachgestellte Admin-Backend: 7 Karten, 28 Formelfelder, Formel ändern, kaputte Formel (Meldung, Inhalt
  bleibt), Titel/Absatz, Zeile und Kasten anhängen/verschieben/entfernen, Farbe einer Größe, Ansicht JSON und zurück,
  speichern. Gegen das echte Backend NICHT geprüft.
- Stück D fertig (13:35): neu `docu/blockcontent.md` (Format, Formel-Schreibweise, Editor, Offenes; der Format-Abschnitt
  ist aus `solr-cores/KNOWLEDGE.md` dorthin umgezogen), `KNOWLEDGE.md` und Konzept nachgezogen, Regeln.
- **Wartet auf den Nutzer (13:35): Commit + Push** (enthält auch den Link „Seite bearbeiten“ von 13:13). Danach Pi bauen
  (nur `frontend`) und Editor dort im Browser ansehen. Nächste Stücke, nicht angefangen: Skizze als Elementliste,
  neue Seite im Browser anlegen, Text mit fett/kursiv/Link/Liste, Minus in Formeln.

## 2026-11-27 13:19 – Solr-Passwort: `.env` im Workspace gegen `.env` auf dem Pi prüfen

- Ansage, wörtlich: „prüfe mal bitte ob das solr user pw in der env datei auf dem pi gleich ist wie das in der env datei
  in diesem workspace“
- Geprüft 13:19, nur über SHA-256 und Längen, kein Wert ausgegeben: `SOLR_PASSWORD` Laptop = Pi-`.env` = laufender
  Container (`/run/secrets/solr_password`), je 32 Zeichen, je genau eine Zeile; `SOLR_USER` ebenfalls überall gleich.
  Nichts geändert, `/tmp` auf dem Pi leer. Fertig.

## 2026-11-27 13:09 – Edit-Funktion für die Wissensseiten: auf jeder Seite verlinkt, Editor-Modus, Vorschlag

- Ansage, wörtlich: „so dann jetzt eine edit funktion für die wissensseiten bitte. auf jeder seite will ich die verlinkt
  haben und dann in einem editor modus bearbeiten können, mach da gleich mal einen vorschlag“
- Davor (13:05) seine Frage, wo der Reverse Proxy eingestellt ist: beantwortet (nur
  `/gebiter9k/mounts/nginx/conf/default.conf` auf dem Pi, nicht im Repo; Compose unverändert).
- Lage 13:09: Der Nutzer hat um 13:04 `b972d64` („solrmapping“) committet und gepusht, Arbeitsverzeichnis sauber. Darin:
  der Editor im Wissensmanager (Reiter „Seiten“, Editor je Seite mit JSON und Vorschau), die Notiz ohne Pflicht, Doku.
  Seit dem Stand des Pi (`a8f5df2`) nur Frontend und Doku, kein Backend, kein Compose.
- Plan: (1) Pi bauen (nur `frontend`), (2) die Seite auf dem Pi ändern (`PUT`, ohne „kürzen“, „Seiten tauschen“,
  „hebt sich auf“), ansehen; (3) auf jeder Wissensseite für den Admin ein Link „Seite bearbeiten“ in den Editor
  (lokal, braucht den nächsten Push); (4) Vorschlag für den Editor-Modus im Bericht: EIN Vorschlag, kurz, mit Beispiel.
- Schritt 1 fertig (13:10): Pi von `a8f5df2` auf `b972d64`, nur `frontend` gebaut (8 s) und gestartet; altes Image
  als `:vorher` (`183f09943158`); nginx-Konfiguration im neuen Container ok, `/solr/` weiter 200 bzw. 401; `/tmp` leer.
- Schritt 2 fertig (13:12): Seite auf dem Pi unter dem Konto des Nutzers geändert, `PUT /api/admin/knowledge-page`
  nur mit `content` → 200 (10 386 → 10 236 Zeichen; die sechs Notizen mit „kürzen“, „Seiten tauschen“, „hebt sich
  auf“ sind weg; Titel, Status, Platz, `createdAt` unverändert, `lastChangedAt` neu). Damit ist das Ändern über HTTP
  geprüft: kaputter Inhalt 400, leerer Titel 400, unbekannte id 404. Im Firefox ohne Fenster auf dem Pi: Seite ohne
  Anmeldung zeigt nur „| · r“ und „| √“, 5 Abspiel-Knöpfe, keins der Wörter. Dann im Browser unter dem Konto des
  Nutzers angemeldet (Passwort + Code aus der `.env`), NUR angesehen, abgemeldet (204): Reiter „Seiten“ mit der
  Seite, Editor (Ort, Titel, Adresse, Schlagwörter, Status; 23 014 Zeichen JSON, Vorschau 6 Kästen, „Zurück zu
  Seiten“), Solr-Manager mit den Kernen FILE und KNOWLEDGE, bei KNOWLEDGE 19 Felder mit „Alle, auch ohne
  Anmeldung“. Die offenen Punkte „gegen das echte Backend nicht geprüft“ sind damit erledigt.
- Schritt 3 lokal fertig (13:14), nicht committet: `knowledge/KnowledgePageView.tsx` zeigt dem Admin über dem Inhalt
  „Seite bearbeiten“ (Link in den Editor, die Seite als Origin), `knowledgeTexts.ts`, `base.css`
  (`.knowledge-page-actions`); im Editor heißt der Origin für „Seite ansehen“ jetzt „Editor“
  (`KnowledgePageFieldsBox.tsx`, `knowledgePageTexts.ts`). Typprüfung und Bau grün; im Firefox gegen die
  nachgestellten Backends: Admin sieht den Link, Editor zeigt „Zurück zu Koordinatentransformation“, zurück geht;
  Besucher sieht keinen Link. Doku: `solr-cores/KNOWLEDGE.md`, `konzept-navigation.md`, `setup.md` (Bau 13:10).
- Schritt 4: Vorschlag für den Editor-Modus steht im Bericht an den Nutzer (Bausteine als Karten mit Feldern, Formeln
  als getippter Text, JSON bleibt als zweite Ansicht). NICHT gebaut, wartet auf sein Ja.
- **Wartet auf den Nutzer (13:14):** Commit + Push für den Link „Seite bearbeiten“ (dann Pi bauen, nur `frontend`), und
  seine Antwort zum Vorschlag.

## 2026-11-27 12:40 – Solr-Admin-Oberfläche von außen erreichbar machen (Reverse Proxy auf dem Pi)

- Ansage, wörtlich: „sag mal du kannst doch auf dem pi bestimmt noch einen reverse proxy einreichten dass ich auf die
  solr admin oberfläche komme, da haben wir ja ein absolut solides passwort gewählt, das sollte also keinen
  nennenswerten risiken darstellen“
- Davor (12:36) Frage „also auf dem pi ist der neuste stand und ich kann testen?“: ja; Pi auf `a8f5df2`, sein Commit
  `9e26baf` (12:26) ändert nur einen Kommentar und die Doku, deshalb kein neuer Bau.
- Lage: Die nginx-Konfiguration liegt NICHT im Repo, sondern auf dem Pi unter
  `/gebiter9k/mounts/nginx/conf/default.conf` (seit 2026-11-08); auf dem Laptop gibt es keine Kopie. Weg laut
  `setup.md`: Datei per `scp` nach `/tmp`, mit `nginx -t` in einem Wegwerf-Container prüfen, dann ersetzen.
- Plan: (1) die Datei vom Pi holen und lesen, nichts ändern; (2) einen Block `location /solr/` ergänzen, der an
  `solrhost:8983` weiterreicht (Solrs eigene Anmeldung bleibt die einzige Hürde, wie vom Nutzer gewollt); (3) auf dem
  Pi prüfen (`nginx -t`), alte Datei sichern, ersetzen, nginx neu laden; (4) von außen prüfen: ohne Anmeldung 401, mit
  den Zugangsdaten aus der `.env` 200; (5) `setup.md`, `infrastruktur.md`. Meinen Zweifel im Bericht einmal nennen.
- Schritt 1 und 2 fertig (12:44): Datei geholt (92 Zeilen, vom 2026-11-19); neuer Block `location /solr/` vor
  `location /`: `proxy_pass` über eine Variable mit `resolver 127.0.0.11` (so startet nginx auch, wenn Solr gerade nicht
  läuft). Sonst nichts geändert. Kopien nur im Scratchpad (`nginx/default.conf.pi`, `nginx/default.conf`).
- Schritt 3 fertig (12:42 auf dem Pi): `nginx -t` im Wegwerf-Container ok, alte Datei gesichert
  (`/gebiter9k/mounts/nginx/default.conf.vor-solr-2026-11-27`), ersetzt, `nginx -s reload`. Auf dem Pi und von außen:
  `/solr/` 200, `/solr/admin/info/system` ohne Anmeldung 401, mit den Zugangsdaten 200 (Solr 10.1.0, Kerne FILE und
  KNOWLEDGE), falsches Passwort 401; App unverändert (`/`, `/solrmanager`, `/wissen/mathe` 200, `/api/session` 401).
- **Problem (12:44), im Firefox gesehen:** Die Oberfläche lässt sich so NICHT anmelden. Solr 10 ruft Teile über seine
  V2-API auf (`/api/node/system`, `/api/cores`, `/api/cores/<Kern>/config/params`); das landet beim Backend der App,
  dessen 401 hält die Oberfläche für „OpenID Connect“. Abhilfe: in nginx die Pfade `/api/cores`, `/api/node`,
  `/api/cluster` (gibt es in der App nicht) ebenfalls an Solr geben.
- **Zweite Ansage (12:45), wörtlich:** „ausserdem hast du noch keinen editor für die einzelne wissensdatenbank seite, ich
  muss ja sehen was du da für eine scheisse gebaut hast :P und ich habe dir auch gesagt ich will kein kürzen und seite
  tauschen lesen“
- Heißt: (a) „nicht ausformulieren“ galt auch den WÖRTERN in der Notiz der Umformung. Ich hatte nur die Sätze darunter
  entfernt und „kürzen“, „Seiten tauschen“, „hebt sich auf“ stehen lassen. Soll: Die Notiz ist nur Rechenschreibweise
  („· r“, „√“, „arctan“); ein Schritt ohne solche Schreibweise (Kürzen, Seiten tauschen) hat keine Notiz, nur den
  Abspiel-Knopf. (b) Der Editor für eine Seite im Wissensmanager, damit er den Inhalt sieht und ändern kann.
- Reihenfolge: 3b Solr-Oberfläche zu Ende (steht halb auf dem Pi); 4 Notiz ohne Wörter (Frontend, Format, danach die
  Seite auf dem Pi ändern); 5 Seiten im Wissensmanager (Liste, Editor). 4 und 5 brauchen Commit + Push des Nutzers.
- Schritt 3b fertig (12:46): nginx gibt jetzt auch `/api/cores`, `/api/node`, `/api/cluster` an Solr (Regex-Block,
  geht dem Block `/api/` der App vor); `nginx -t` ok, Sicherung
  `/gebiter9k/mounts/nginx/default.conf.vor-solr-api-2026-11-27`, neu geladen. Auf dem Pi: `/api/node/system` ohne
  Anmeldung 401 mit `xBasic` von Solr, mit Anmeldung 200; `/api/solr-field` und `/api/share/knowledge-section` der App
  unverändert. Im Firefox von außen: `/solr/` zeigt Solrs Login-Maske (Basic), Anmeldung geht, Dashboard (Solr
  10.1.0), Kern `KNOWLEDGE` (1 Dokument), Abfrage `*:*` liefert es. `/tmp` auf dem Pi leer, Verbindung zu.
- Dritte und vierte Ansage (12:47), wörtlich: „junge du sollst den verfickten solr container durchmappen“ und „nicht die
  solr oberfläche nachbauen du dummer vollidiot“. Es IST nur durchgereicht (die originale Oberfläche des Containers);
  meine Zwischenmeldungen („Login-Maske, Dashboard“) klangen nach Nachbau. Kurz richtiggestellt.
- Schritt 5 fertig (12:48): `setup.md` (Abschnitt „Solr-Admin-Oberfläche von außen“, Tabellenzeile der `default.conf`),
  `infrastruktur.md` (Abschnitt Solr), Regel `infrastructure`.
- Schritt 4 lokal fertig (12:49), nicht committet: `DerivationOperation.notation` darf `null` sein,
  `DerivationOperationNote` zeigt ohne Notiz nur den Abspiel-Knopf, `KnowledgeContentReader` liest `notation`
  freiwillig; `solr-cores/KNOWLEDGE.md` und Konzept nachgezogen. Inhalt der Seite neu gebaut ohne „kürzen“, „Seiten
  tauschen“, „hebt sich auf“ (`scratchpad/seiten/koordinatentransformation.json`, 10 236 Zeichen). Typprüfung und Bau
  grün; im Firefox gegen das nachgestellte Backend: Notizen nur noch „| · r“ bzw. „| √“, drei bzw. zwei
  Abspiel-Knöpfe, Strich erst beim zweiten Abspielen, keine Fehler. OFFEN: die Seite auf dem Pi ändern (`PUT`), erst
  nach dem nächsten Bau dort (das Frontend auf dem Pi verlangt die Notiz noch).
- Editor lokal fertig (12:57), nicht committet. Neu unter `code/frontend/src/knowledgemanager/page/`:
  `KnowledgePageTab.tsx` (Liste), `KnowledgePageEditorPage.tsx`, `KnowledgePageFieldsBox.tsx`,
  `KnowledgePageContentEditor.tsx`, `knowledgePageTexts.ts`, `knowledgePageStatusLooks.ts`,
  `describeKnowledgePagePlace.ts`; geändert `knowledge/page/useKnowledgePage.ts` (Admin-Funktionen),
  `KnowledgePageDocument.ts` (`getKnowledgePageTexts`), `KnowledgeManager.tsx` (Reiter „Seiten“),
  `knowledgeManagerPaths.ts`, `App.tsx` (Routen), `components/EditTextPopup.tsx` (neu `emptyAllowed`, global),
  `base.css`, `default.css`. Typprüfung und Bau grün; im Firefox gegen ein nachgestelltes Admin-Backend
  (`tools/serve_manager.py`) durchgeklickt: Liste, Editor, Inhalt ändern/verwerfen/speichern, kaputter Inhalt gesperrt
  mit Stelle, Titel, Key (ungültig bleibt im Popup), Schlagwörter, Zusammenfassung leeren, Status. Doku:
  `solr-cores/KNOWLEDGE.md`, Konzept, `konzept-navigation.md`. Gegen das echte Backend NICHT geprüft.
- Klarstellung des Nutzers (13:02), wörtlich: „ich sagte wortbeschreibungen lassen wir optional aber nicht für solche
  PILLEPALLE OPERATIONEN“ (auf meinen Satz „keine Wörter mehr“). Am Code nichts zu ändern: `notation` und
  `explanation` sind je Schritt freiwillig, Worte bleiben möglich. Nur meine Formulierung „nie ein Wort“ war falsch;
  korrigiert in `DerivationOperation.ts` (Kommentar), `solr-cores/KNOWLEDGE.md`, Konzept und der Regel
  `knowledge-base-module`. Dazwischen (12:57) seine Nachfrage zum Reverse Proxy mit dem Beispiel `/thesolradmin`:
  ist dasselbe, was unter `/solr/` läuft; der Pfad muss `/solr/` heißen, weil Solrs Oberfläche ihn fest aufruft.
- **Wartet auf den Nutzer (12:57): Commit + Push.** Danach: (1) Pi bauen (`git pull`, nur `frontend` hat sich geändert,
  Backend nicht); (2) die Seite auf dem Pi ändern: `PUT /api/admin/knowledge-page` mit dem neuen `content` aus
  `scratchpad/seiten/koordinatentransformation.json` (ohne „kürzen“, „Seiten tauschen“, „hebt sich auf“; ist das
  Scratchpad leer: Inhalt per `GET` holen, in allen `operation` die `notation` mit Wörtern entfernen); (3) im Firefox
  ansehen; (4) `setup.md`. Nicht gebaut und offen: neue Seite im Browser anlegen, Seite verschieben.

## 2026-11-27 11:10 – Rubrik „Mathe“ mit „Grundlagen“ anlegen und eine Seite „Koordinatentransformation“ erstellen

- Ansage, wörtlich: „ich hoffe du hast den 2fa so berechnet, dass der code zuvor auch noch gültig ist? dann lege mir
  doch nun die grundlagen rubrik in mathe an und erstelle eine koordinaten transformationsseite, ich will das prüfen“
- Zur 2FA-Frage, am Code belegt: Ich habe nichts neu eingerichtet (`secondFactor` war `TOTP_CODE`, kein Aufruf von
  `…/totp-setup`); gerechnet aus dem Schlüssel in der `.env` für den LAUFENDEN 30-Sekunden-Schritt. Seine App zeigt
  dieselben Codes weiter. Einzige Wirkung: Ein Schritt gilt nur einmal (`TotpService.findMatchingTimeStep`, Schritte
  bis `lastUsedTimeStep` zählen nicht). Meldet er sich in denselben 30 Sekunden mit demselben Code an, wird der einmal
  abgelehnt (zählt als ein falscher Code; Sperre erst nach 5 je Anmeldung bzw. 20 am Stück), der nächste Code geht.
- Lage: Die Gliederung (Rubrik, Kapitel, Unterkapitel) ist gebaut und auf dem Pi. Eine SEITE gibt es noch nirgends:
  Seiten sind Dokumente im Kern `KNOWLEDGE`, der ist nicht gebaut (Konzept 3c, Felder bestätigt).
- Plan, jedes Stück für sich:
  1. Auf dem Pi unter dem Konto des Nutzers über die echten Endpunkte anlegen: Rubrik `MATHE` („Mathe“), darin Kapitel
     `GRUNDLAGEN` („Grundlagen“). Kein Unterkapitel als Platzhalter für die Seite (Löschen ist nicht gebaut).
  2. Die Seite: Kern `KNOWLEDGE` und das Schreiben/Lesen einer Seite bauen (Stücke werden hier einzeln eingetragen),
     lokal prüfen. Auf den Pi kommt das erst nach Commit und Push des Nutzers; danach lege ich die Seite an.
- 11:23: erster Versuch von Stück 1 gescheitert, die Leitung war weg (TLS-Timeout beim ersten Lesen). Nichts angelegt.
- **Zweite Ansage (11:25), wörtlich:** „und dann bitte die bisherige demoseite aus einem solr dokument laden, wie wir es
  besprochen haben, dazu müssen wir meine ich alles geklärt haben, oder sind noch fragen offen? was mir noch
  eingefallen ist bei den animationen, füge da schritte ein! nicht alle in einer animation machen, zum beispiel erst
  wurzelziehen über beide seiten, und erst danach kürzen. und nicht ausformulieren. also wenn die äquivalenzumformung
  ist mit 1/r durchmultiplizieren ist das als anzeige genug. beim integrieren mit grenzen oder sonstigen
  komplizierteren dingen bedarf es dann wohl eher einer extra beschreibung“
- Damit steht fest: Der Kern wird gebaut, die Demoseite kommt aus einem Solr-Dokument. Offene Fragen, die den Bau
  aufhalten: keine (Felder, Status, Hierarchie, Schreiben unter seinem Konto sind entschieden; Inhalt = JSON aus den
  Bausteinen des Demos, Konzept 3c). Nicht geklärt, hält nicht auf: Sicherung des Kerns (Export gibt es, Einspielen
  nicht), der Editor für ihn im Browser.
- Meine Lesart der Rückmeldung zu den Animationen (im Bericht nennen): Heute steht in der Zeile NACH „√“ schon der
  Strich durch Wurzel und Quadrat; spielt man „√“ ab, sieht man Wurzelziehen und Kürzen auf einmal. Neu: Die Zeile
  entsteht ohne Strich, der Strich kommt erst mit dem Abspielen von „kürzen“. Und: keine Erklärsätze mehr unter
  einfachen Umformungen, die Notiz („| · r“) genügt; eine Beschreibung ist je Schritt freiwillig (für Integrale u. ä.).
- Stücke, jedes für sich (Typprüfung bzw. Kompilieren danach grün):
  1. Rubrik `MATHE` und Kapitel `GRUNDLAGEN` auf dem Pi anlegen (sobald die Leitung steht).
  2. Frontend: Umformungen in Schritten (Strich erst beim Kürzen), Erklärung je Schritt freiwillig, die Sätze der
     einfachen Umformungen entfernen.
  3. Frontend: Format des Inhalts (JSON aus Bausteinen) + Leser; die Demoseite entsteht aus einem JSON-Text.
  4. Backend: Kern `KNOWLEDGE`, Seite schreiben (ADMIN) und lesen (ohne Anmeldung), Key-Änderung zieht Dokumente nach.
  5. Frontend: `/wissen` lädt Gliederung und Seite vom Backend.
  6. Nach Commit + Push des Nutzers: Pi bauen, Kern anlegen, Seite unter seinem Konto anlegen.
- Stück 1 fertig (11:26): auf dem Pi unter dem Konto des Nutzers angelegt, `POST /api/admin/knowledge-section` je
  201: Rubrik `MATHE` „Mathe“ (id 5, Platz 1), Kapitel `GRUNDLAGEN` „Grundlagen“ (id 6, Platz 1). Derselbe Rubrik-Key
  noch einmal → 409. Abgemeldet 204, danach `GET /api/session` 401 (die Gegenprobe von 11:03 ist damit nachgeholt).
  Ohne Anmeldung gelesen: beide Zeilen da. Die ids 1–4 hat der zurückgerollte Wegwerf-Test verbraucht.
- Stück 2 fertig (11:30), nur lokal, nicht committet: neu `derivation/useDerivationCancellations.ts` (welche Zeile
  zeigt, was gekürzt wird; `flushSync` vor dem Abspielen); geändert `DerivationBox.tsx`, `DerivationStepRow.tsx`
  (Prop `cancellationShown`), `DerivationStep.ts` (`explanation` darf `null` sein), `DerivationOperation.ts`
  (Kommentar), die vier Rechnungen und die Texte der Demoseite (neun Erklärsätze gelöscht; geblieben: je Rechnung der
  Satz zum Ausgang und bei r der Hinweis „r ist nie negativ“). Typprüfung und Bau grün. Im Firefox ohne Fenster:
  frisch eingeblendet 0 Striche; nach „· r“ 0; nach „kürzen“ 2 in der Zeile davor; „· r“ noch einmal → wieder 0;
  r genauso mit „√“ und „hebt sich auf“; aus- und einblenden setzt zurück; keine Fehler.
- Gelesen bis 11:33 (Stück 4): Kerne stehen in `gebiter.solr.core-keys`, Felder in Postgres (`solr_field`, über
  `/api/admin/solr-field`), der Ordner eines Kerns entsteht in der Startkette des Solr-Containers aus `SOLR_CORES`
  der `.env` auf dem Pi. Rohe Schicht: `SolrDocumentService`; Filter als `{!term f=feld}wert`.
- Stück 4a fertig (11:39), nur lokal, nicht committet: neu in `de.gebiter.knowledge`: `KnowledgeSolrFieldNames`,
  `model/KnowledgePageStatus`, `dto/KnowledgePage`, `dto/KnowledgePageResolveRequest`,
  `service/KnowledgePageService` (anlegen, lesen, auflösen, ändern; ADMIN schreibt, veröffentlichte Seiten liest
  jeder), `service/KnowledgePageSectionKeyService` (Cursor), `controller/KnowledgePageAdminController`
  (`/api/admin/knowledge-page`), `controller/KnowledgePageShareController` (`/api/share/knowledge-page`); geändert
  `KnowledgeSectionService` (Key-Änderung zieht ZUERST die Seiten nach; neu `requireExistingKnowledgeSection`),
  `application.yaml` (`core-keys: FILE,KNOWLEDGE`, Block `gebiter.knowledge`). `clean compile` ohne Fehler. Noch
  nichts gegen Solr gelaufen.
- Stück 4b fertig (11:42): Kern `KNOWLEDGE` steht auf dem Pi. In `/gebiter9k/code/.env` dort stand `SOLR_CORES=` (leer,
  der Ordner von FILE stammt von früher); jetzt `SOLR_CORES=FILE,KNOWLEDGE` (Datei weiter 600, `docker-dummy`).
  Vorher im Image nachgelesen: `precreate-core` lässt einen vorhandenen Kern unberührt. `docker compose up -d --wait
  solr`: 8 s, nur der Container `solr` neu. Vorher/nachher 48 Dokumente in FILE, `KNOWLEDGE` leer, beide Kerne laut
  Solr geladen, 0 ERROR im Backend-Log, Startseite 200. `/tmp/gebieter-*` auf dem Pi gelöscht. Der erste Lauf des
  Skripts brach sauber ab (es erwartete `SOLR_CORES=FILE`), ohne etwas zu ändern. Noch in `docu/setup.md` eintragen.
- Stück 4c fertig (11:49): Kontextstart grün, der Runner hat die Referenz `wtf` für den neuen Kern angelegt. Eine
  Wegwerf-Klasse hat die 18 Felder in `solr_field` angelegt (ids 44–61, bleiben: `id`, `pageGuid`, `language`,
  `rubricKey`, `chapterKey`, `subChapterKey`, `pageKey`, `listingPosition`, `title` (TEXT_EDGE, Ngram, Gewicht 5),
  `summary` (TEXT_SUCHE, 3), `content` (STRING, nur gespeichert), `contentFormatVersion`, `tags` (mehrwertig,
  Suggest, 4), `status`, `relatedPageGuids`, `authorUsersGuid`, `createdAt`, `lastChangedAt`; alle „lesen ab USER“).
  Abgleich: 22 Felder in Solr (mit den Zwillingen), keine Konflikte. Wegwerf-Test `KnowledgePageThrowawayTests`
  grün gegen das echte Solr: anlegen (Entwurf als Vorgabe, Schlagwörter bereinigt, Autor, Zeitpunkte, Platz 1, 2, 3);
  abgelehnt: doppelter `pageKey` im Kapitel, kein JSON, JSON-Liste, fehlendes Kapitel/Unterkapitel, ungültiger Key,
  leerer Titel, Sprache `en`, Verweis ohne GUID, unbekannte id; Besucher sehen nur Veröffentlichtes, Listen ohne
  Inhalt; ändern (veröffentlichen, Felder herausnehmen, umbenennen, verschieben mit neuem Platz); Key eines Kapitels
  zieht 2 Seiten nach, des Unterkapitels 1, der Rubrik 3; weich gelöscht gibt den Key frei; ohne Anmeldung und mit
  Rolle USER kein Schreiben und kein Admin-Lesen. Beide Testklassen gelöscht; nachgezählt: `KNOWLEDGE` 0 Dokumente,
  FILE 48, Gliederung auf dem Pi nur die zwei echten Zeilen (5, 6). Im ersten Lauf war nur meine letzte Prüfzeile
  falsch (Platz 3, ich hatte `- 1` geschrieben).
- **Dritte Ansage (11:49), wörtlich:** „denk dran auch dieser solr kern sollte im solr manager die felder des dokuments
  verwalten! also benötigen wir da noch eine zusätzliche auswahl always oder any, sprich felder die keinen login
  erforderlich machen und dennoch mit werden zurückkommen. ich will keine extralösung wir arbeiten solid uns sauber!°“
- Heißt für das, was ich in 4a gebaut habe: Der `KnowledgePageService` liest und schreibt heute eine FESTE Feldliste
  (Record `KnowledgePage`). Das ist die Extralösung. Soll: wie beim Kern FILE über die Felddefinitionen
  (`SolrDocumentFieldService`): Was ein Leser bekommt, bestimmt „Wer liest“ je Feld; was der Admin setzen darf,
  bestimmt „vom Client“. Dazu eine neue Auswahl bei „Wer liest“: ohne Anmeldung (`ANY`).
- Stück 4d fertig (12:00), Backend nur lokal, nicht committet:
  - Solr-Schicht: neuer Wert für „Wer liest“: `gebiter.solr.reader-any-key: ANY` = jeder, auch ohne Anmeldung (kein
    Recht). `SolrConfig.readerAnyKey()`, `SolrFieldService` lässt ihn zu, `SolrDocumentFieldService
    .getReadableSolrFieldNames` gibt solche Felder jedem Leser (ohne Anmeldung: leere Rechteliste).
  - Wissensseiten ohne Sonderlösung: `KnowledgePageService` arbeitet mit Feld-Maps wie der Kern FILE. Lesen: Felder
    nach „Wer liest“; Schreiben: Felder mit „vom Client“ (`convertClientFieldValues`); ändern: nur genannte Felder,
    leer nimmt heraus; geprüft wird der Stand, der sich ergibt. Record `KnowledgePage` gelöscht; neu
    `dto/NewKnowledgePage`, `dto/KnowledgePageChangeRequest`, `dto/KnowledgeSolrFieldNameSet`; Endpunkt
    `GET /api/share/knowledge-page/field-name-set`.
  - Auf dem Pi (Datenbank, bleibt): „Wer liest“ der Felder des Kerns: `ANY` für alle außer `status` und
    `authorUsersGuid` (`ADMIN`); `wtf` unverändert leer. FILE: ohne Anmeldung weiter kein Feld lesbar.
  - Wegwerf-Test grün (2 Tests): alles aus 4c, dazu: Besucher ohne Anmeldung bekommt Titel und Inhalt, aber weder
    `status` noch `authorUsersGuid`; Backend-Felder (`id`, `pageGuid`, Autor, Platz) lassen sich vom Client nicht
    setzen; unbekannte Felder fallen weg; Teiländerung lässt den Rest stehen; ein Stand ohne Titel, mit kaputtem
    Inhalt oder fremdem Kapitel wird abgelehnt. Testklasse gelöscht, `KNOWLEDGE` wieder 0 Dokumente, FILE 48.
- Stück 4e fertig (12:02), nur lokal: Solr-Manager kennt bei „Wer liest“ die Auswahl „Alle, auch ohne Anmeldung“
  (`SOLR_FIELD_READER_ANY` in `solr/SolrField.ts`, in `SolrCoreFieldsTab.tsx` als erste Wahl; Hinweis der Spalte
  ergänzt). Typprüfung grün, im Browser noch NICHT gesehen. Doku des Backends steht noch aus (kommt nach dem Frontend).
- Stück 3 + 5 fertig (12:13), nur lokal, nicht committet. Neu unter `code/frontend/src/knowledge/`:
  `content/` (`KnowledgeContent.ts`, `KnowledgeSketch.ts`, `KnowledgeContentError.ts`, `KnowledgeContentReader.ts`,
  `knowledgeContentFormat.ts`, `KnowledgeContentView.tsx`, `KnowledgeBoxBlockView.tsx`, `KnowledgeSketchView.tsx`),
  `page/` (`KnowledgePageDocument.ts`, `useKnowledgePage.ts`), `sketch/SketchRightAngle.tsx`, `KnowledgeBase.ts`,
  `KnowledgeChapterBox.tsx`, `KnowledgeRubricPage.tsx`, `KnowledgePageView.tsx`; neu geschrieben `Knowledge.tsx`
  (Reiter je Rubrik, lädt Gliederung + Feldnamen + Seitenliste), `KnowledgeStartPage.tsx`, `KnowledgeChapterPage.tsx`,
  `knowledgePaths.ts`, `knowledgeTexts.ts`; `App.tsx` (Routen `/wissen/<rubrik>[/<kapitel>[/<seite>]]`); `base.css`
  (`.knowledge-parts`, Unterkapitel). Gelöscht: `knowledge/basics/` (die fest eingebaute Demoseite),
  `knowledgeChapters.ts`, `KnowledgeChapter.ts`, `KnowledgePage.ts`, `KnowledgePageContent.tsx`.
  `DerivationOperation.notation` und `DerivationStep.explanation` sind jetzt einfache Texte.
  Typprüfung und Bau grün. Im Firefox ohne Fenster gegen ein nachgestelltes Backend (`tools/serve_wissen.py`):
  `/wissen` → `/wissen/mathe`, Reiter Mathe und Physik, Kasten je Kapitel mit Seiten (Unterkapitel als
  Zwischenüberschrift), Klick öffnet `/wissen/mathe/grundlagen/koordinatentransformation`: 6 Kästen, 4 Rechnungen,
  Skizze mit 0, 1, 1, drei Punkten, Winkel und rechtem Winkel, Zusammenfassung mit 4 Gleichungen und Hinweis;
  Rechenweg einblenden, Strich erst beim Kürzen; leere Rubrik, unbekannte Rubrik/Seite und eine Seite mit kaputtem
  Inhalt zeigen ihren Hinweis (mit der Stelle im JSON). NICHT gesehen: der Link „Zurück zu …“ (im Kopf für Besucher
  nicht gefunden, am Kopf habe ich nichts geändert) und der Solr-Manager mit der neuen Auswahl.
  Der Inhalt der Seite: `scratchpad/seiten/koordinatentransformation.json` (Bauskript
  `tools/build_koordinatentransformation.py`, nimmt die Texte aus dem Commit `7453d7d`), 10 386 Zeichen.
- Stück 7 (Doku) fertig (12:20): neu `docu/solr-cores/KNOWLEDGE.md` (Felder, Regeln, Endpunkte, Format des Inhalts,
  Tests); nachgezogen `solr-cores/README.md` („Wer liest“/`ANY`, neuer Kern), `entities/SolrField.md`,
  `entities/KnowledgeSection.md`, `konzept-wissensdatenbank.md`, `konzept-navigation.md`, privat `setup.md` (Kern auf
  dem Pi). Backend `clean compile` und Frontend `tsc -b` grün.
- Bemerkt 12:20: Der Nutzer hat zwischendurch committet und gepusht: `8211754` (11:08, Doku) und `a8f5df2` (12:13,
  „wissensdatenbank doku solr“): 64 Dateien seit `7453d7d`, darin das ganze Backend (16 Dateien, auch
  `application.yaml`) und das Frontend bis zum grünen Bau von 12:12. Lokal noch NICHT committet: `App.tsx` (nur ein
  Kommentar) und die Doku aus Stück 7. Zugangsdaten im Commit: keine (11 Werte geprüft; ein Treffer ist der Name des
  Postgres-Users, zugleich das Wort in `gebieter.ddns.net`, kein Geheimnis und schon vorher öffentlich).
- Stück 6 fertig (12:24): (a) Pi von `7453d7d` auf `a8f5df2`: Bau `backend` 24 s, `frontend` 7 s, gestartet 12:21:28,
  „Started Gebiter9kApplication in 18.285 seconds“, 0 ERROR, 0 WARN, Abgleich FILE 39 / KNOWLEDGE 22 Felder ohne
  Konflikt; alte Images als `:vorher`; `/tmp` auf dem Pi leer, Tunnel zu. (b) Seite „Koordinatentransformation“ unter
  dem Konto des Nutzers angelegt: `POST /api/admin/knowledge-page` 201, id
  `01a21cbe-11d0-7889-ad8d-b0bb58994255_de`, veröffentlicht; noch einmal 409; ohne Anmeldung lesbar ohne `status` und
  Autor, Inhalt gleich; ändern ohne Anmeldung 401. (c) Im Firefox ohne Fenster von außen: Login-Seite → Kachel →
  `/wissen/mathe` → `/wissen/mathe/grundlagen/koordinatentransformation` aus dem Dokument, alles da, Strich erst beim
  Kürzen, keine Fehler; die alte Adresse `/wissen/grundlagen/…` zeigt „Diese Rubrik gibt es nicht.“ (d) `setup.md`
  (Bau-Eintrag 12:21), `solr-cores/KNOWLEDGE.md` (Tests), Konzept.
- **FERTIG 12:24.** Lokal noch NICHT committet (macht der Nutzer): `code/frontend/src/App.tsx` (nur ein Kommentar),
  `docu/arbeitsprotokoll.md`, `docu/entities/KnowledgeSection.md`, `docu/entities/SolrField.md`,
  `docu/konzept-navigation.md`, `docu/konzept-wissensdatenbank.md`, `docu/solr-cores/README.md`, neu
  `docu/solr-cores/KNOWLEDGE.md`. Der Pi braucht davon nichts. Offen, nichts angefangen: Wissensmanager und
  Solr-Manager auf dem Pi im Browser ansehen (der Nutzer); `PUT /api/admin/knowledge-page` über HTTP; Seiten im
  Wissensmanager (Liste, Editor); Sicherung der Seiten (liegen nur in Solr; Export gibt es, Einspielen nicht);
  `SOLR_CORES` in der `.env` auf dem Laptop ist leer, auf dem Pi `FILE,KNOWLEDGE`. Die Seite ändere ich später so:
  `GET /api/admin/knowledge-page/<id>` holen, `content` anpassen, `PUT` mit `{"id": …, "fieldValuesByFieldName":
  {"content": …}}` (Bauskript und JSON lagen nur im Scratchpad).

## 2026-11-27 10:47 – Push `7453d7d` auf den Pi bringen (Backend UND Frontend), danach Anmeldung unter dem Konto des Nutzers prüfen

- Ansage: „so es ist gepusht und ich habe in der env alles für dich eingetragen“
- Geprüft 10:47: lokal = `origin/main` = `7453d7d` („wissensdatenbank erste iteration“), Arbeitskopie sauber. Seit dem
  Stand des Pi (`0380fab`): 7 Dateien im Backend (alle `de.gebiter.knowledge`), 44 im Frontend, `compose.yaml` und
  YAML unverändert. `code/.env` ist nicht im Repo.
- Zugangsdaten: Zeile 81 der `code/.env`, Aufbau `… app: <Anmeldename> pw: <Passwort> 2fa: <acht Vierergruppen>`.
  Nur die Form gelesen, keine Werte ausgegeben. Auslesen: Wort hinter `app:`, Wort hinter `pw:`, alles hinter `2fa:`
  ohne Leerzeichen.
- Schritte, jeder für sich:
  1. Commit auf Zugangsdaten prüfen (jetzt auch die drei neuen Werte).
  2. Tunnel mit allen drei Ports; lokal sauber kompilieren; Kontextstart `Gebiter9kApplicationTests` (Hibernate legt
     dabei `knowledge_section` in der Pi-DB an); Wegwerf-Test der neuen Endpunkte mit Rollback, danach löschen.
  3. Pi: Lage, Images sichern, `git pull`, `backend` bauen, `frontend` bauen, erst dann beide starten, Log lesen.
  4. Aufräumen auf dem Pi, von außen prüfen.
  5. Anmeldung unter dem Konto des Nutzers (nur lesen: wer bin ich, Gliederung).
  6. `setup.md` 5.16, Entity-Doku (Tests), dieser Eintrag.
- Schritt 1 fertig (10:49): kein geheimer Wert aus `code/.env` im Commit (11 geprüft, dazu Zeile 81 als Ganzes).
- Schritt 2 fertig (10:58): `clean compile` ohne Fehler; Kontextstart `Gebiter9kApplicationTests` grün (36 s, kein
  ERROR, kein WARN). Wegwerf-Test `KnowledgeSectionThrowawayTests` grün (1 Test): anlegen auf allen drei Ebenen mit
  Platz 1, 2; doppelter Key, ungültiger Key, fehlendes Elternteil, leerer Name, unbekannte id werden abgelehnt;
  umbenennen lässt Keys und Platz stehen; Reihenfolge tauschen, unvollständige und fremde Liste abgelehnt; Key eines
  Kapitels zieht sein Unterkapitel nach, Key der Rubrik alle vier Zeilen; ohne Anmeldung geht lesen, schreiben nicht,
  mit Rolle USER schreiben nicht. Testklasse gelöscht. Auf dem Pi nachgesehen: Tabelle `knowledge_section` steht
  (`id`, `rubric_key`, `chapter_key`, `sub_chapter_key`, `display_name` jsonb, `listing_position`), 0 Zeilen.
  Ein Lauf dazwischen scheiterte sofort an „Pi nicht erreichbar“ (Aussetzer der Leitung), der nächste lief durch.
- Schritt 3 fertig (11:00): Pi von `0380fab` auf `7453d7d`; Bau `backend` 23 s, `frontend` 8 s, danach beide
  gestartet (10:59:56). Alte Images als `:vorher` gesichert (backend `792f8259063e`, frontend `c9ad7f080503`).
  Backend: „Started Gebiter9kApplication in 17.603 seconds“, 0 ERROR, 0 WARN. Über nginx auf dem Pi: Startseite 200,
  `/wissen` 200, `/api/session` ohne Anmeldung 401, `/api/share/knowledge-section` 200 mit `[]`,
  `/api/admin/knowledge-section/1` ohne Anmeldung 401. (Die Prüfung im Bauskript selbst kam eine Sekunde nach dem
  Start und sah 502, weil das Backend noch hochfuhr; `--wait` wartet beim Backend nicht, es hat keinen Healthcheck.)
- Schritt 4 fertig (11:02): auf dem Pi liegt nichts mehr in `/tmp`, Tunnel geschlossen. Von außen
  (`https://gebieter.ddns.net`): Bundle `index-BL1sA4np.js` mit „Rechenweg einblenden“, Wissensmanager und den
  Pfaden der Gliederung; Theme byte-gleich mit dem Repo; `/api/share/knowledge-section` 200 mit `[]`;
  GET, POST und PUT unter `/api/admin/knowledge-section` ohne Anmeldung 401. Im Firefox ohne Fenster gesehen:
  `/wissen/grundlagen/koordinatentransformation` ohne Login-Maske, Ausgang + Ergebnis, „Rechenweg einblenden“ zeigt
  4 Zeilen mit 3 Abspiel-Knöpfen (Adresse `?xCoordinatePath=shown`), Flug läuft und räumt auf, Skizze mit 0, 1, 1,
  drei Punkten und dem Winkel, keine Fehler.
- Schritt 5 fertig (11:03): Anmeldung unter dem Konto des Nutzers geht, ein Versuch, nichts angelegt. Ablauf:
  `POST /api/share/users-login-2fa` (Name + SHA-256-Hex des Passworts) → 201, `TOTP_CODE`; Code selbst gerechnet
  (HMAC-SHA1, 6 Stellen, 30 s) → `POST /api/share/session` 200, Cookies `gebiter_jwt` + `gebiter_refresh`. Konto
  `7777…`, ARC `ALLMAECHTIGER`, Rechte `ADMIN, USER, FILE_MANAGER, MODERATOR, FREIGABE`. `GET /api/session` 200,
  `GET /api/share/knowledge-section` 200 (0 Einträge), `GET /api/admin/knowledge-section/1` 404 (als ADMIN
  durchgelassen, Zeile gibt es nicht; ohne ADMIN wäre es 403). Abgemeldet: `DELETE /api/share/session` 204. Die
  Gegenprobe danach (`GET /api/session` → 401) fiel aus, die Leitung war in dem Moment weg (Namensauflösung).
  Das Skript liegt nur im Scratchpad (`tools/login_check.py`), liest Zeile 81 der `.env` selbst und gibt keine Werte aus.
- Schritt 6 fertig (11:07): `docu/setup.md` 5.16 (Bau-Eintrag 10:59, privat), `docu/entities/KnowledgeSection.md`
  (Abschnitt „Getestet“), `docu/konzept-wissensdatenbank.md` (eine Zeile zum Stand), Regeln
  `knowledge-base-module` (Stand auf dem Pi, Ablauf der Anmeldung) und `pi-access-self` (`pipefail` im Bauskript).
- **FERTIG 11:07.** Der Pi läuft auf `7453d7d`. Nicht committet (macht der Nutzer): `docu/arbeitsprotokoll.md`,
  `docu/entities/KnowledgeSection.md`, `docu/konzept-wissensdatenbank.md`. Offen, nichts davon angefangen: Auf dem
  Pi ist über die Endpunkte der Gliederung noch nichts angelegt; der Wissensmanager ist dort im Browser nicht
  gesehen; die Gegenprobe nach dem Abmelden fehlt. Als Nächstes laut Konzept: Kern `KNOWLEDGE` bauen, auf Ansage.

## 2026-11-27 10:33 – Gliederung: Keys sollen änderbar sein; Claude schreibt Seiten unter dem Konto des Nutzers

- Ansage, wörtlich: „na aber wir können doch keys ändern, wenn wir direkt nach einer änderung, also in der selben
  transaktion durch alle wissensdokumente cursoriterieren und den jeweiligen key ändern. du kommst doch auf die
  datenbank und ich lege sonst einen neuen 2fa key für meinen user in der .env an. dann postest du unter meinem user,
  das ist mir sowieso am liebsten“
- Damit entschieden (Nutzer):
  1. **Keys der Gliederung sind änderbar.** Eine Änderung zieht alle Wissensdokumente nach, die den Key tragen
     (Cursor durch den Kern). Meine Regel „Keys ändern sich nie“ ist damit falsch und kommt aus Code und Doku heraus.
  2. **Rückfrage 2 beantwortet:** Claude schreibt Seiten über die normalen Admin-Endpunkte, angemeldet als der Nutzer
     selbst (Passwort und 2FA-Schlüssel aus `code/.env`). Kein Einspielen aus Dateien im Repo.
- Plan, ein Stück: Key eines Punkts ändern. Backend: `changeKnowledgeSectionKey` (der Punkt und alles darunter
  bekommt den neuen Key, in EINER Postgres-Transaktion; eindeutig unter den Geschwistern), eigener Endpunkt, Spalten
  nicht mehr `updatable = false`. Frontend: Klick auf den Key öffnet das kleine Popup. Den Kern gibt es noch nicht,
  also auch noch keine Dokumente zum Nachziehen: Das Nachziehen kommt mit dem Kern in dieselbe Methode (nach der
  Regel der Plattform: erst Solr, Postgres zuletzt, neu startbar; eine gemeinsame Transaktion über Solr und Postgres
  gibt es nicht).
- Backend fertig (10:37), kompiliert sauber: `KnowledgeSection` (Keys nicht mehr `updatable = false`, Setter),
  `KnowledgeSectionService.changeKnowledgeSectionKey`, `dto/KnowledgeSectionKeyChange.java`,
  `PUT /api/admin/knowledge-section/key`.
- **Fertig (10:40), lokal, nicht committet; Backend kompiliert sauber, `npx tsc -b` und `npm run build` ohne Fehler:**
  - Frontend: `knowledge/section/useKnowledgeSection.ts` (`changeKnowledgeSectionKey`),
    `knowledgemanager/section/KnowledgeSectionLevelBox.tsx` (Klick auf den Key öffnet `EditTextPopup`),
    `KnowledgeSectionTab.tsx` (führt `?rubric=` bzw. `?chapter=` nach, wenn sich der Key des gewählten Punkts
    ändert), `knowledgeSectionTexts.ts` („Ändert sich nie“ ist überall heraus).
  - Im Firefox gegen das nachgestellte Backend geprüft: `MATHE` → `MATHEMATIK` (Adresse wird
    `?rubric=MATHEMATIK&chapter=GRUNDLAGEN`, beide Kapitel bleiben), `GRUNDLAGEN` → `BASICS`, `KOORDINATEN` →
    `KOORDINATENSYSTEME`, ein vergebener Key → Meldung bleibt im Popup. Keine Fehler der Seite.
  - Unterwegs: Ein Änderungsskript brach an einer Prüfung ab und ließ Box und Reiter unverändert; bemerkt am Zählen
    der Fundstellen, nachgeholt.
  - Doku: `entities/KnowledgeSection.md`, `konzept-wissensdatenbank.md` 3c, Regel `knowledge-base-module`.
- NICHT geprüft: der echte Endpunkt (kein Start gegen die Pi-DB). Das Nachziehen der Dokumente gibt es noch nicht,
  weil es den Kern noch nicht gibt; es ist Pflicht, sobald er steht (Konzept 3c).
- Zum Anmelden unter dem Konto des Nutzers gelesen: je User genau ein `UsersTotp` (Geheimnis AES-GCM-verschlüsselt,
  Schlüssel aus der `.env`); ein Code gilt je 30-Sekunden-Schritt nur einmal; Sperre nach falschen Codes. Dem Nutzer
  gesagt, was ich in der `.env` brauche (Passwort und 2FA-Schlüssel des Kontos), mit Vorschlag für die Zeile.
- **Nichts angefangen, nichts halb.** Als Nächstes: Push des Nutzers → Bau auf dem Pi (Backend UND Frontend, siehe
  Hinweis im Eintrag 10:18).

## 2026-11-27 10:18 – Gliederung der Wissensdatenbank: Keys → Anzeigetext in Postgres, Endpunkte, Wissensmanager

- Ansage, wörtlich: „ja das sieht gut aus. dann machen wir das mapping der ganzen keys zum anzeigetext in postgres,
  dazu bracuhen wir dann auch noch endpunkte und einen edit bereich im wissensmanager machen, das wir dann als
  stammdaten laden und im frontend verfügbar machen“
- Damit bestätigt (Nutzer): der Feldvorschlag für den Kern (Konzept 3c) und Rückfrage 1 (Namen in Postgres).
  Rückfrage 2 (wie Claude Seiten schreibt) ist NICHT beantwortet, bleibt offen.
- So verstanden: eine Tabelle, die jeden Key der Gliederung (Rubrik, Kapitel, Unterkapitel) auf seinen Anzeigetext
  und seinen Platz abbildet; lesen ohne Anmeldung (Besucher brauchen die Namen), schreiben nur ADMIN; ein neues
  Admin-Modul „Wissensmanager“ mit einem Bereich zum Anlegen und Ändern; im Frontend als Stammdaten verfügbar.
- Stücke, jedes für sich fertig:
  - **Stück 1, Backend:** Entity `KnowledgeSection` (ein Punkt der Gliederung: `rubricKey`, dazu bei einem Kapitel
    `chapterKey`, bei einem Unterkapitel auch `subChapterKey`; `displayName` mehrsprachig, `listingPosition`),
    Repository, Service, `KnowledgeSectionAdminController` (`/api/admin/…`), `KnowledgeSectionShareController`
    (`/api/share/…`, Liste ohne Token), Doku `entities/KnowledgeSection.md`. Nur kompilieren; KEIN Start gegen die
    Pi-DB (die Tabelle entsteht erst beim Bau auf dem Pi nach dem Push).
  - **Stück 2, Frontend:** Typ und Hook, als Stammdaten laden; Modul „Wissensmanager“ (Kachel nur ADMIN) mit dem
    Reiter „Gliederung“: Tabelle, Anlegen geführt im Popup, Ändern in der Zeile.
- Kein Löschen in diesem Schritt (Reihenfolge beim Löschen erst klären, sobald Seiten im Kern auf die Keys zeigen).
- **Stück 1 fertig (10:22), lokal, nicht committet; `./mvnw -q -o -DskipTests clean compile` ohne Fehler:**
  - Neu im Backend, Paket `de.gebiter.knowledge`: `model/KnowledgeSection.java` (Tabelle `knowledge_section`: `id`,
    `rubric_key` Pflicht, `chapter_key`, `sub_chapter_key`, `display_name` jsonb, `listing_position`),
    `repository/KnowledgeSectionRepository.java`, `service/KnowledgeSectionService.java`,
    `controller/KnowledgeSectionAdminController.java` (POST, GET `/{id}`, PUT, PUT `/listing-position` unter
    `/api/admin/knowledge-section`), `controller/KnowledgeSectionShareController.java` (GET
    `/api/share/knowledge-section`, ohne Token), `dto/KnowledgeSectionListingOrder.java`.
  - Eindeutigkeit der drei Keys prüft der Service (Postgres hält zwei NULL in einer Eindeutigkeitsregel für
    verschieden). Kein neuer YAML-Wert. Kein Löschen.
  - Doku: `entities/KnowledgeSection.md` (neu), `entities/README.md`.
  - NICHT gemacht: kein Start gegen die Pi-DB, kein Test der Endpunkte. Vor dem Bau auf dem Pi: Kontextstart
    (`Gebiter9kApplicationTests`), dabei legt Hibernate die Tabelle an.
- **Stück 2 fertig (10:29), lokal, nicht committet; `npx tsc -b` und `npm run build` ohne Fehler:**
  - Neu im Frontend: `knowledge/section/` (`KnowledgeSection.ts`, `useKnowledgeSection.ts`,
    `knowledgeSectionTree.ts`), `knowledgemanager/` (`KnowledgeManager.tsx`, `knowledgeManagerPaths.ts`,
    `knowledgeManagerTexts.ts`, `knowledgeManagerIcon.ts`, `section/KnowledgeSectionTab.tsx`,
    `section/KnowledgeSectionLevelBox.tsx`, `section/knowledgeSectionTexts.ts`). Geändert:
    `masterdata/MasterDataStore.ts` und `useMasterData.ts` (`knowledgeSections`), `home/homeTiles.ts` (Kachel
    „Wissensmanager“, nur ADMIN), `App.tsx` (Route `/knowledge-manager` hinter `RequireAdmin`), `base.css`, Theme.
  - Im Firefox gegen ein nachgestelltes Backend geprüft: Kachel, Reiter „Gliederung“, je Ebene anlegen, über „Darin“
    wählen (`?rubric=MATHE&chapter=GRUNDLAGEN`), doppelter Key → Meldung im Popup, umbenennen, andere Rubrik wählen,
    „Zurück“ im Browser, Reihenfolge am Griff tauschen. Keine Fehler der Seite.
  - Unterwegs geändert: die drei Boxen stehen untereinander statt nebeneinander (nebeneinander war zu eng, der Key fiel
    weg).
  - Doku: `entities/KnowledgeSection.md` (Frontend, Tests), `konzept-wissensdatenbank.md` 3c (bestätigt, Gliederung
    gebaut), `konzept-navigation.md` (Zeile Wissensmanager), Regel `knowledge-base-module`.
- **BEIDE STÜCKE FERTIG (10:29). Nichts angefangen, nichts halb.**
- **Achtung für den Bau auf dem Pi (nach dem Push des Nutzers):** Diesmal ist auch das Backend geändert. Reihenfolge:
  Tunnel mit allen drei Ports, lokal `./mvnw -o -DskipTests clean compile`, Kontextstart `Gebiter9kApplicationTests`
  (dabei legt Hibernate `knowledge_section` in der Pi-DB an), dann auf dem Pi `backend` UND `frontend` bauen, erst
  danach starten. Das neue Frontend braucht das neue Backend: Die Stammdaten laden jetzt auch
  `/api/share/knowledge-section`; fehlt der Endpunkt, scheitert das Laden aller Stammdaten.
- Offen beim Nutzer: Rückfrage 2 vom 10:10 (wie Claude Seiten schreibt). Noch nicht gebaut: der Kern `KNOWLEDGE`
  selbst, die Seiten, der Editor; das öffentliche Modul `/wissen` zeigt weiter das Demo mit fest eingebautem Kapitel.

## 2026-11-27 10:10 – Wissens-Kern: Vorschlag für die Felder (nur Vorschlag, kein Code)

- Ansage, wörtlich: „ja dann könen wir glaube ich schon loslegen, schlage mal einen solr kern vor, also alle felder
  die wir brauchen, ich würde auch ein feld language einfügen das vorerst nur de bietet, später will ich aber die
  architektur so haben, dass wir weitere sprachen ergänzen können. ich würde dann auch immer die ganze seite in einem
  langen string speichern, den würde ich dann bei einer suche nicht verwenden, sondern aufbereitetete schlagworte
  daraus, das könnenen wir aber auch in einem späteren gang machen, wichtig ist mir ersst mal dass die architektur
  solide ist und wir auch die einzelnen seiten gut bearbeiten können. in der regel wirst du die erst mal bearbeiten so
  wie ich es dir beschreibe ;) wir benötigen aber dann dennnoch einen editor wo ich auch selber seiten anlegen und
  editieren kann. so zu sagen wie ein mini wikipedia aber nur der admin schreibt und alle dürfen lesen“
- Stand davor (geprüft 10:10): Die drei Stücke von 09:40 liegen fertig in der Arbeitskopie, vom Nutzer noch nicht
  committet (`HEAD` = `0380fab`). Der Pi steht auf `0380fab`.
- Gelesen: `solr/model/SolrFieldType.java` (Typen STRING, BOOLEAN, LONG, DOUBLE, DATE, TEXT_EDGE, TEXT_SUCHE = Volltext
  deutsch), `solr/model/SolrField.java` („Wer liest“ = genau ein Recht, „vom Client“, Suchgewicht, Zwillinge).
- Der Vorschlag steht in `konzept-wissensdatenbank.md`, Abschnitt 3c (Feldtabelle, Beispiel-Dokument, Grundsätze).
- Dem Nutzer vorgelegt, zwei Rückfragen: 1. Namen und Reihenfolge von Rubriken und Kapiteln als Stammdaten in
  Postgres? 2. Wie schreibe ICH Seiten (Anmeldung geht wegen 2FA nicht): Dateien im Repo, die das Backend einspielt?
  **Wartet auf seine Antwort. Nichts gebaut, nichts angefangen.**

## 2026-11-27 09:49 – Nachricht während der Arbeit: Hierarchie und Architektur des Wissens-Kerns (nur festgehalten)

- Ansage, wörtlich (kam mitten in Stück B):
  „und bedenke, ich will später die wissensdatenbank in einem solr kern ablegen. sprich wir müssen uns noch überlegen
  wie wir da die hirarchieen abbilden ich will ja später rubrik = mathe, physik, ML, Code etc haben, je rubrik dann
  unterrubriken mit grundlagen sowas wir was ist metrik, was ist ein kreuzprodukt, koordinatentrafos, in mathe dann
  analysis 1 und 2 lin alg was es halt alles so gibt, ich hatte das alles mal an der uni und will es nicht komplett
  vergessen, das ist so mein antrieb, eben alles was man in einem psysik machelor studium so lernt und in einem
  softwaretechnikstudium, das würde ich step by step dann mit dir erarbeiten und digital verewigen, und in solr dass
  wir danach super suchen können. ich tendiere dazu dann kapitel und unterkapitel als solr doc felder zu nutzen und so
  eine verlinkung zu erzeugen. die struktur habe ich dir ja schon genannt, anfangen würde ich mit mathe grundlagen,
  und physik grundlagen,aber wir gesagt bevor es richtigen inhalt gibt, sollten wir die architektur des wissens
  datenbank kernes klären. denn ich will ja auch die seiten wieder finden können“
- Kein Auftrag zum Bauen. Festgehalten in `konzept-wissensdatenbank.md` (Abschnitt 3b) und in der Regel
  `knowledge-base-module`. Die Architektur des Kerns wird ein eigenes Gespräch, bevor echter Inhalt entsteht.
- Folge für das Demo, noch NICHT umgesetzt: Heute ist „Grundlagen“ ein Reiter. Nach dieser Ansage wäre die oberste
  Ebene die Rubrik (Mathe, Physik, ML, Code), darunter die Unterrubrik (Grundlagen, Analysis 1, Lin Alg), darunter
  die Seite.
- Ich mache mit Stück B weiter (siehe Eintrag 09:40).

## 2026-11-27 09:40 – Wissensdatenbank feilen: Rechenweg einblendbar, Umformungen mit Bedeutung, Skizzen mit Details

- Ansage, wörtlich: „ich stelle mir das so vor wenn wir einen mathematischen rechenweg oder generell eine umformung
  haben. wir haben immer den formelausgang und den formel endzustand angezeigt, und bei bedarf will ich dann den genauen
  rechenweg mit allen äquivalenzumformungen eiblenden können. ja mehr details für skizzen, jede skizze hat einen
  nullpunkt und eine 1 reinskaliert. jeder punkt soll als hoverlay mindestens seine koordinaten angezeigt haben. für
  einen winkel wäre es schön wenn man die beiden achsen des winkels als "hoverlay" dann highlighten würde, so dass ich
  weiss was das überhaupt für ein winkel ist.“
- Drei Stücke, jedes für sich fertig (Typprüfung, Bau, im Firefox ansehen, Protokoll), in dieser Reihenfolge:
  - **Stück A, Rechenweg einblendbar:** Jede Rechnung zeigt immer Ausgang und Ergebnis; ein Knopf blendet den ganzen
    Rechenweg mit allen Umformungen ein und wieder aus (Zustand in der Adresse). „Nächster Schritt“ und „Schritt
    zurück“ fallen weg. Jede Umformung lässt sich im eingeblendeten Rechenweg einzeln noch einmal abspielen.
  - **Stück B, Umformungen mit Bedeutung,** zuerst nur an der Rechnung „x aus r und φ“: „· r“ erscheint auf beiden
    Seiten, das Kürzen wird durchgestrichen und bleibt in der Zeile stehen, ein Seitenwechsel läuft auf einem Bogen.
  - **Stück C, Skizze:** Nullpunkt und die 1 an beiden Achsen, jeder Punkt mit Hoverlay (Koordinaten), der Winkel
    hebt beim Zeigen seine beiden Schenkel hervor.
- **Stück A fertig (09:45), lokal, nicht committet; Typprüfung und Bau grün:**
  - Neu: `components/PlayButton.tsx`, `derivation/useDerivationPathVisibility.ts`, `derivation/useDerivationFlight.ts`.
    Gelöscht: `derivation/useDerivationProgress.ts`, `derivation/useDerivationStepFlight.ts`. Geändert:
    `DerivationBox`, `DerivationStepRow`, `DerivationOperationNote`, `Derivation.ts` (Kommentar), `derivationTexts.ts`,
    `coordinateTransformationTexts.ts` (Einleitung), `base.css`, Theme.
  - Im Firefox geprüft: ausgeblendet 2 Zeilen („Ausgang“, „Ergebnis“) mit drei Punkten dazwischen und „2 Umformungen“;
    „Rechenweg einblenden“ zeigt 3 Zeilen mit Erklärungen und 2 Abspiel-Knöpfen, Adresse `?xCoordinatePath=shown`
    (REPLACE); Abspielen lässt 4 Kopien wandern, alle Zeilen bleiben stehen, auch bei mehrfachem Abspielen
    durcheinander; Neuladen mit der Adresse bleibt eingeblendet; „ausblenden“ nimmt den Parameter heraus.
  - Doku zu A noch offen (kommt nach Stück C in einem Zug): `konzept-wissensdatenbank.md` Abschnitt 3,
    `konzept-navigation.md` (Parameter heißt jetzt `<Kennung>Path=shown`), Regel `frontend-structure` (`PlayButton`).
- **Stück B fertig (09:53), lokal, nicht committet; Typprüfung und Bau grün:**
  - Neu: `math/TermRoles.ts`. Geändert: `math/MathTermReactRenderer.tsx` (Attribute `data-cancelled`,
    `data-flight-origin`), `math/MathTermView.tsx`, `derivation/DerivationOperation.ts` (bringt/kürzt),
    `derivation/TermFlightAnimator.ts` (neu geschrieben: Notiz leuchtet auf → durchstreichen → wandern; Träger +
    Kopie, Bogen beim Seitenwechsel), `DerivationStepRow`, `DerivationOperationNote`, alle vier Rechnungen der Seite,
    `coordinateTransformationTexts.ts`, `base.css` (`.math-cancelled`, `.math-flight-carrier`), Theme
    (`--math-cancel-color`).
  - Die vier Rechnungen jetzt: x und y je 3 Umformungen („· r“ auf beiden Seiten → „kürzen“ → „Seiten tauschen“),
    r und φ je 2 („√“ bzw. „arctan“ auf beiden Seiten → „hebt sich auf“).
  - Im Firefox geprüft: Zeile 2 von x ist `r · cos φ = r · x / r` mit den beiden gekürzten r durchgestrichen
    (bleibt stehen); „· r“ abspielen lässt zwei r aus der Notiz auf beide Seiten wandern; „kürzen“ zieht erst die
    Striche, dann entsteht die nächste Zeile; „Seiten tauschen“ läuft auf Bögen; ausgeblendet kein Strich; danach
    keine Kopien übrig, keine Fehler der Seite.
  - Doku zu B noch offen (kommt nach Stück C in einem Zug, zusammen mit A).
- **Stück C fertig (09:57), lokal, nicht committet; Typprüfung und Bau grün:**
  - Neu: `knowledge/sketch/` (`SketchCoordinateSystem.ts`, `SketchPosition.ts`, `formatSketchNumber.ts`, `Sketch.tsx`,
    `SketchAxes.tsx`, `SketchPoint.tsx`, `SketchSegment.tsx`, `SketchAngle.tsx`). Geändert:
    `CoordinateTransformationSketch.tsx` (aus den Bausteinen, P bei (4 | 3)), `coordinateTransformationTexts.ts`,
    `base.css` (Abschnitt Skizze neu), Theme (Skizze neu).
  - Im Firefox mit echter Maus geprüft: an den Achsen „0“, „1“, „1“, 9 Rasterlinien, 9 Teilstriche; Zeigen auf P →
    „P (4 | 3) / polar: r = 5, φ ≈ 36,87°“, auf den Ursprung → „Ursprung (0 | 0)“, auf den Fußpunkt → „Fußpunkt des
    Lots von P auf die x-Achse (4 | 0)“; Zeigen auf den Winkel → Hoverlay „Winkel φ zwischen der x-Achse und der
    Strecke r, hier etwa 36,87°“, beide Schenkel leuchten auf (Deckkraft 0,4), die Strecken treten zurück (0,35);
    Zeiger weg → alles wie vorher. Keine Fehler der Seite.
- **ALLE DREI STÜCKE FERTIG (09:57). Doku nachgezogen:** `konzept-wissensdatenbank.md` (Abschnitt 3 neu, 3a als
  umgesetzt), `konzept-navigation.md` (Parameter `<Kennung>Path=shown`), Regeln `frontend-structure` (`PlayButton`)
  und `knowledge-base-module`.
- Nichts angefangen, nichts halb. Als Nächstes: Der Nutzer committet und pusht, danach `git pull` und Bau des
  Frontends auf dem Pi. Danach, laut seiner Nachricht von 09:49: die Architektur des Wissens-Kerns klären (Konzept 3b),
  bevor echter Inhalt entsteht.

## 2026-11-27 09:33 – Rückmeldung zum Demo der Wissensdatenbank (nur festgehalten, kein Code)

- Ansage, wörtlich: „der viewer gefällt mir gut, also für die bilder in groß, dafür erhälst du ein offizielles lob ;)
  wissensdatenbank naja da müssen wir noch feilen. also ich möchte die äquivalenzumformungen besser und sauberer
  dargestellt haben, es geht primär nicht nur darum, dass sich einfach was nutzlos bewegt, aber es soll eben es besser
  einprägbar machen, wenn etwas die gleichungsseite wechselt, gekürzt wird oder vom zähler in den nenner wandert. das
  prägt sich für ein menschenhirn besser durch eine bewegung ein und auch wenn man sieht wo etwas gekürzt wird! auch die
  skizzen müssen wir überarbeiten! die sind mir eine nummer zu lieblos und haben zu wenige details. was ich auch eher
  weniger möchte ist: wenn wir eine umformung haben, und die einen nächster schritt button hast, dann ist ja das
  problem, dass man die umformung davor nicht mehr sieht, das ist ein problem, denn gerade bei einem etwas
  komplizierteren thema muss man als mensch ja oft noch mal 2 schritte zurück um was kurz nachzuschauen und dann wieder
  vorhüpfen wenn die unklarheiten beseitigt sind. verstehst du was ich da für einen ansatz habe?“
- Der große Bild-Viewer ist damit abgenommen (so lassen).
- Festgehalten in `konzept-wissensdatenbank.md` (neuer Abschnitt „Rückmeldung zum Demo“) und in der Regel
  `knowledge-base-module`. Am Code nichts geändert.
- Dem Nutzer geantwortet, wie ich es verstanden habe, mit dem ersten Stück, das ich bauen würde (die Rechnung „x aus r
  und φ“ neu: „· r“ erscheint auf beiden Seiten, rechts wird sichtbar gekürzt). **Wartet auf sein Ja oder seine
  Berichtigung. Nichts angefangen.**

## 2026-11-27 09:16 – Push `0380fab` auf den Pi bringen (pull, Frontend bauen, prüfen)

- Ansage: „aktueller stand in git soeben gepusht“
- Geprüft 09:16: lokal = `origin/main` = `0380fab` („doku update2 admin userfix“), Arbeitskopie sauber. Seit dem Stand
  des Pi (`a51c6ae`) 10 Dateien im Frontend, nichts im Backend, `compose.yaml` unverändert. Kein geheimer Wert aus
  `code/.env` in den neuen Commits (7 geprüft). SSH-Port 6969 offen.
- Schritte, jeder für sich: (1) Lage des Pi ansehen. (2) Bau als abgekoppeltes Skript: Images sichern, `git pull
  --ff-only`, `frontend` bauen, erst dann starten. (3) Hilfsdateien auf dem Pi löschen, Verbindung schließen.
  (4) Von außen prüfen. (5) `setup.md` 5.16 und dieser Eintrag.
- Schritt 1 fertig (09:18): Pi ruhig (Last 0,00, 12 GiB RAM verfügbar, Platte 12 %, 42,8 °C, nicht gedrosselt), keine
  Reste in `/tmp`.
- Schritt 2 fertig (09:19): Pull von `a51c6ae` auf `0380fab`, Klon sauber; Images als `:vorher` gesichert; Bau
  `frontend` 8 s, Start unter 2 s, alle 5 Container laufen, Backend unberührt; über nginx 200 / 200 / 401.
- Schritt 3 fertig (09:19): Hilfsdateien auf dem Pi gelöscht, Verbindung geschlossen.
- Schritt 4 fertig (09:22): Von außen `index-0X6XhiPm.js` und `index-DOv4EH20.css` mit den neuen Stellen, Theme
  bytegleich mit lokal. Die echte Login-Seite im Firefox: Kachel „Wissensdatenbank“ unter „Ohne Anmeldung ansehen“,
  Klick öffnet `/wissen/grundlagen` ohne Login-Maske, kein Fehler.
- Schritt 5 fertig (09:22): `setup.md` 5.16 nachgetragen.
- **FERTIG, alles auf dem Pi. Nichts angefangen, nichts offen.** NICHT gesehen auf dem Pi (Anmeldung nötig): Kachel
  auf der Startseite, Link im Reiter „User“. Nicht committet: nur dieses Protokoll.
- Nur noch zum Nachlesen, der Hinweis für einen Abriss in Schritt 2: Auf dem Pi nachsehen, ob `/tmp/gebieter-bau.log` existiert und was
  darin steht; steht dort „FERTIG“, nur noch Schritt 3 bis 5.

## 2026-11-27 09:12 – Arbeitsweise für die nächsten 6 Tage: Unterbrechungen (nur Regel und Protokoll, kein Code)

- Ansage: „das gild aber nur für die kommenden 6 tage, und zwar bin ich gerade auf einer insel bei der öfters strom
  unt unternet unterbrochen ist. arbeite also bitte in kleineren schritten und auch so, dass du jederzeit wieder
  weiternmachen kannst wenn du an irgendeiner stelle unterbrochen wurdest […]“
- Festgehalten: Regel `Vollidiot/interruptions-until-2026-12-03.md` (mit Zeile in `MEMORY.md`), Abschnitt oben in
  diesem Protokoll. Beides nach dem 2026-12-03 löschen.
- **Wo es weitergeht (Stand 09:12):** Kachel „Wissensdatenbank“ und der Link im Reiter „User“ sind fertig und
  geprüft, lokal, NICHT committet (siehe Eintrag 09:06). Nächster Schritt: Der Nutzer committet und pusht; danach
  `git pull` und Bau des Frontends auf dem Pi. Sonst ist nichts angefangen.

## 2026-11-27 09:06 – Kachel für die Wissensdatenbank; Admin, Reiter „User“: Username als Link aufs Profil

- Ansage: „ja du volldepp hast haber eine kachel für die wissensdatenbank vergessel lol! denk dran wissensdatenbank
  soll auch für anonym verfügbar sein zum ANSEHEN schreiben erst mal nur über admin endpunkte. schreiben machen wir aber
  erst wenn wir alle feinheiten am dummy test modul dafür geklärt haben! weiterer hotfix im adminmodul will ich bei dem
  usertab den username verlinkt haben auf das jeweilige userprofil“
- Damit entschieden (Nutzer): Ansehen der Wissensdatenbank auch ohne Anmeldung; Schreiben später, nur über
  Admin-Endpunkte (`/api/admin/…`), und erst, wenn am Demo-Modul alle Feinheiten geklärt sind. Jetzt also KEIN Schreiben.
- Plan: 1. Kachel „Wissensdatenbank“ auf der Startseite, ohne Recht (jeder Angemeldete). 2. Einstieg auch für
  Besucher ohne Konto: dieselbe Kachel auf der Login-Seite (sonst findet ein Anonymer die Wissensdatenbank nur über
  die Adresse). 3. Admin, Reiter „User“: Username über `UsersProfileLink` aufs Profil, mit „Zurück zu User“.
  4. Typprüfung, Bau, im Firefox ansehen, Doku. Kein Commit ohne Ansage.
- **Stand 09:11, fertig (lokal, nicht committet, nicht auf dem Pi):**
  - Neu: `home/homeTiles.ts` (die Liste der Kacheln, neu mit `visibleWithoutLogin`; kam aus `Home.tsx`),
    `home/VisitorTiles.tsx`, `home/visitorTilesTexts.ts`, `knowledge/knowledgeIcon.ts`. Geändert: `home/Home.tsx`,
    `App.tsx` (Login-Seite zeigt darunter `VisitorTiles`), `knowledge/Knowledge.tsx` (Symbol aus der Konstante),
    `admin/users/UsersTableRow.tsx` (`UsersProfileLink`), `styles/base.css` und `themes/default.css` (`.visitor-tiles`).
  - `npx tsc -b` und `npm run build` ohne Fehler.
  - Im Firefox ohne Fenster mit nachgestelltem Backend geprüft. Ohne Anmeldung: Login-Maske, darunter „Ohne
    Anmeldung ansehen“ mit der Kachel „Wissensdatenbank“, Klick → `/wissen/grundlagen` ohne Login-Maske. Als Admin:
    Startseite mit 8 Kacheln, „Wissensdatenbank“ an zweiter Stelle; Reiter „User“ mit alice und bob als Links auf
    `/profile/<guid>`; Klick auf bob öffnet sein Profil, im Header „Zurück zu User“, der führt zurück in den Reiter.
  - Doku: `konzept-wissensdatenbank.md` (Entscheidung Lesen/Schreiben, Einstieg, Fragen 5 und 7),
    `konzept-navigation.md` (Zeile Administration), `entities/Users.md`, Regel `knowledge-base-module`.
- Nicht angefasst, mir aufgefallen: Im Reiter „User“ steht der Status als roher Wert („ACTIVE“).
- Als Nächstes: Der Nutzer committet und pusht; danach baue ich auf dem Pi (nur Frontend).

## 2026-11-27 09:02 – Stand durchgeben (nur gelesen, nichts geändert)

- Ansage: „so gib mal den aktuellen stand durch, mit viewer wissensdatenbank und was auf dem pi released ist und was
  noch nicht“
- Geprüft um 09:02: lokal = `origin/main` = `407bbc6` („doku update“). Seit `a51c6ae` ist kein Code dazugekommen, weder
  committet noch in der Arbeitskopie; nicht committet sind nur Zeilen dieses Protokolls.
- Der Pi liefert von außen `index-B1dkbBCQ.js` und `index-DwJ73LE-.css` aus, also genau den Bau vom 2026-11-26 20:56
  (`a51c6ae`); Startseite 200, `/wissen/grundlagen/koordinatentransformation` 200, `/api/session` ohne Anmeldung 401.
  Per SSH war ich heute nicht auf dem Pi.
- Ergebnis: Aller Code ist auf dem Pi. Nicht dort ist nur der Doku-Commit `407bbc6` (ändert an der App nichts).
- Dem Nutzer genannt, was fertig ist, was ich nicht gesehen habe und was noch nicht gebaut ist. Wartet auf seine Ansage.

## 2026-11-26 20:55 – Push `a51c6ae` auf den Pi bringen (pull, Frontend bauen, prüfen)

- Der Nutzer hat um 20:53 selbst committet und gepusht: `a51c6ae` „viewer neu und demo wissensdatenbank“ (65 Dateien).
  Der Code darin ist der fertige Stand (Arbeitskopie = HEAD für alles unter `code/`). Nicht im Commit, weil danach
  geschrieben: `konzept-galerie.md` (Abschnitt „Das große Bild“), `entities/FileCheer.md`, `FileComment.md`,
  `Users.md`, die letzten Einträge dieses Protokolls.
- Plan (feste Regel: nach dem Push bauen, ohne zu fragen): Commit auf Zugangsdaten prüfen; Pi erreichen, Lage ansehen,
  Images sichern, `git pull --ff-only`, nur `frontend` bauen (im Commit ist kein Backend-Code), erst dann starten;
  von außen prüfen (Bundle, `/wissen/…` im Firefox).
- **Stand 20:58, fertig und auf dem Pi** (Einzelheiten in `setup.md` 5.16):
  - Im Commit kein geheimer Wert aus `code/.env` (7 geprüft). Kein Backend-Code, `compose.yaml` unverändert.
  - Pi vorher Last 0,00, 12 GiB RAM verfügbar, 44,4 °C; Images als `:vorher` gesichert; Pull von `7b0992f` auf
    `a51c6ae`, Klon sauber; Bau `frontend` 7 s, Start unter 2 s, alle 5 Container laufen, Backend unberührt.
  - Von außen: neues Bundle `index-B1dkbBCQ.js` mit den neuen Texten, das alte Popup ist weg. Die echte Seite
    `/wissen/grundlagen/koordinatentransformation` im Firefox: ohne Login, „Nächster Schritt“ lässt die Terme wandern,
    kein Fehler.
  - Hilfsdateien auf dem Pi gelöscht, Verbindung geschlossen, keine Hilfsprozesse auf dem Laptop.
- NICHT gesehen auf dem Pi: das große Bild der Galerie (Anmeldung oder Freigabelink nötig). Der Nutzer sieht es sich an.
- 20:56 hat der Nutzer auch die Doku committet und gepusht (`407bbc6` „doku update“: `konzept-galerie.md`, drei
  Entity-Dokus, Protokoll). Nur Doku, also kein weiterer Bau; der Klon auf dem Pi steht auf `a51c6ae` und holt
  `407bbc6` beim nächsten Bau mit. Nicht committet sind nur die letzten Zeilen dieses Protokolls; `setup.md` liegt
  ohnehin nicht im Repo.

## 2026-11-26 20:43 – Galerie: Bild nicht mehr im Popup, sondern unter dem Subheader, mit Lupe, Zoom und Ziehen

- Ansage (kam um 20:39 während der Arbeit an der Wissensdatenbank, „wenn du damit fertig bist“): „noch mal was zum
  viewer, hier will ich das nicht in einem popup, wenn ich ein bild ansehe, also wenn ich auf eine bildkachel klicke,
  will ich dass das bild unterhalb des subheders angezeigt wird. dass wir für große bilder die maximale breite der
  seite haben. sprich default das bild SKALIERT auf die volle seitenbreite, wenn es breiter sein solle als die
  bildschirmbreite. ansonsten einfach bild in voller breite. […] wenn ich nochmal auf das bild klicke mit einem lupen
  plus symbol! dann will cih das bild in nativer größ angezeigt mit scrollbalken und ich würde gerne auch mit
  gedrückter rechter maustaste das bild draggen also verschieben können - ich meine kompfortables scrollen. in der
  nativen ansicht will ich dann auch mit mausrad wieder raus und reinscrollen können, also zwischen der nativen
  bildgröße und der browser breiten skalierung in mehreren stufen teilweise rein und rauszoomen. also wie in jedem
  etwas besseren grafikprogramm“
- So verstanden: Klick auf eine Bildkachel öffnet das Bild nicht mehr im Popup (`GalleryImageViewerPopup`), sondern
  als Ansicht direkt unter dem Subheader, über die ganze Breite der Seite. Ist das Bild breiter als das Fenster, wird
  es auf die Fensterbreite verkleinert, sonst steht es in seiner eigenen Größe. Mauszeiger über dem Bild: Lupe mit
  Plus; ein Klick zeigt es in nativer Größe mit Scrollbalken. Dort: rechte Maustaste gedrückt halten verschiebt,
  Mausrad zoomt in mehreren Stufen zwischen „auf Fensterbreite“ und „nativ“.
- Plan: erst nur lesen (`GalleryImageViewerPopup`, `GalleryPage`, `GalleryShareVisitorPage`, `usePanScroll`), dann
  eintragen, was genau umgebaut wird.
- Gelesen (20:46). Umbau, nur Frontend:
  1. Global neu: `components/ZoomableImage.tsx` + `components/useImageZoom.ts`: Bild eingepasst auf die Breite seines
     Platzes (nie größer als nativ), Lupe mit Plus, Klick → native Größe in einem Bereich mit Scrollbalken, dort Mausrad
     = Zoom in Stufen (Faktor 1,25, zwischen „eingepasst“ und „nativ“, um den Mauszeiger herum), rechte Maustaste
     verschiebt (`usePanScroll`, wie in der Matrix), Klick passt wieder ein.
  2. `gallery/GalleryImageViewer.tsx` ersetzt `GalleryImageViewerPopup.tsx` (wird gelöscht): Leiste (zurück zu den
     Bildern, voriges, nächstes, Überschrift, Stimmen, Herunterladen) direkt unter dem Subheader, darunter das Bild über
     die ganze Breite der Seite, darunter die Kommentare. Die Adresse bleibt (`?image=…`).
  3. Umstellen: `GalleryPage`, `GalleryShareVisitorPage` (Besucherseite der Freigabe, dort ohne Subheader) und, weil
     es dieselbe Aufgabe ist (Regel „eine Komponente je Aufgabe“), die Bildanzeige in `file/document/FileDocumentViewerPage`.
  4. CSS: Main gibt dem großen Bild die ganze Breite (`.main-content:has(> .gallery-viewer)`), alte Regeln des Popups
     und `file-viewer-image-*` raus.
- **Stand 20:53, fertig (lokal, nicht committet, nicht auf dem Pi):**
  - Neu: `components/ZoomableImage.tsx`, `useImageZoom.ts`, `zoomableImageTexts.ts`, `gallery/GalleryImageViewer.tsx`.
    Gelöscht: `gallery/GalleryImageViewerPopup.tsx`. Geändert: `gallery/GalleryPage.tsx`,
    `gallery/GalleryShareVisitorPage.tsx`, `gallery/galleryTexts.ts`, `file/document/FileDocumentViewerPage.tsx`,
    `styles/base.css` (`--main-sticky-top` an `.main`, Abschnitt ZoomableImage, Regeln des Viewers neu,
    `file-viewer-image-*` raus), `public/themes/default.css` (Leiste des Viewers, Grund der Zoom-Ansicht).
  - `npx tsc -b` und `npm run build` ohne Fehler.
  - Im Firefox ohne Fenster geprüft, auf der nachgestellten Besucherseite einer Freigabe mit drei Testbildern (SVG mit
    Raster) und echter Maus: Klick auf die Kachel → `?image=breit`, kein Popup, Kacheln versteckt, Main ohne Rand;
    4000 × 2500 eingepasst auf 1388 × 868 (Fensterbreite), Zeiger `zoom-in`; Klick → 4000 breit, derselbe Bildpunkt
    unter dem Zeiger; Rad raus 3200, 2560, 2048, 1638, 1388, dann Ende, Seite rollt nicht; Rad rein bis 4000; rechte
    Taste ziehen 200|150 → Scroll 800|600 auf 1000|750; Klick → wieder eingepasst; 600 × 400 mittig, ohne Lupe; hohes
    Bild 3000 × 6000 eingepasst 1388 × 2776; „Zurück zu den Bildern“ zeigt die Kacheln wieder.
  - NICHT gesehen: die Galerie hinter der Anmeldung (mit Subheader; dort nur geprüft, dass `--main-sticky-top` mit
    Subheader Header + Subheader ergibt) und die Viewer-Seite einer Datei.
  - Klein, bewusst so gelassen: Ganz herausgezoomt in der Zoom-Ansicht ist das Bild um die Breite des Scrollbalkens
    breiter als der Bereich.
  - Doku: `konzept-galerie.md` (Abschnitt „Das große Bild“), `entities/FileCheer.md`, `FileComment.md`, `Users.md`
    (neuer Dateiname), Regel `frontend-structure` (ZoomableImage in der Liste der globalen Bausteine).

## 2026-11-26 20:15 – Wissensdatenbank: Modul mit Demokapitel bauen (Frontend, ohne Solr-Kern)

- Ansage: „ich hab keine lust das nun ein xtes mal im detail zu erklären und du bist erneut zu dumm, ich will dass du
  nun ein wissensdatenbank modul anlegst noch ohne solr kern einfach mit einem demokapitel und zwar grundlagen/
  koordinaten transformation“
- Keine Rückfragen mehr, bauen. Was offen war, lege ich selbst fest und nenne es im Bericht (alles leicht zu ändern):
  Ordner `src/knowledge/`, Bezeichner englisch wie im übrigen Code, Adresse deutsch
  (`/wissen/grundlagen/koordinatentransformation`), das Paket lädt der Browser erst beim Öffnen, kein neues npm-Paket.
- Plan: Modul ohne Login (Subheader, Reiter „Grundlagen“), Kapitel „Grundlagen“ mit der Seite
  „Koordinatentransformation“ (kartesisch ↔ polar): Skizze als SVG, die Herleitungen Schritt für Schritt, der bewegte
  Term gleich gefärbt und sichtbar von der alten an die neue Stelle geführt. Formeln als eigene Term-Klassen (je Klasse
  eine Datei), gezeichnet mit HTML und CSS. Inhalte stehen fürs Demo im Code; der Solr-Kern kommt später.
- Danach: Typprüfung, Bau, im Firefox ansehen, Konzept umschreiben (Überholtes raus), `konzept-navigation.md`.
  Kein Commit, kein Bau auf dem Pi ohne Ansage.
- Geändert gegenüber dem Plan: Das Paket ist fest in der App, kein Nachladen (mit den Inhalten später in Solr bleibt
  es klein, und so stehen die Routen wie bei jedem Modul in `App.tsx`).
- **Stand 20:40, fertig (lokal, nicht committet, nicht auf dem Pi):**
  - Neu: `code/frontend/src/knowledge/` (Modul, `math/`, `derivation/`, `basics/coordinatetransformation/`), 50 Dateien.
    Geändert: `src/App.tsx` (drei Routen vor der Prüfung der Sitzung), `src/styles/base.css` (Abschnitte Formeln,
    Herleitung, Wissensdatenbank, Skizze am Ende), `public/themes/default.css` (Abschnitt Wissensdatenbank am Ende).
  - `npx tsc -b` und `npm run build` ohne Fehler. Im Firefox ohne Fenster gegen den gebauten Stand geprüft: `/wissen`
    springt zu `/wissen/grundlagen`, Klick in der Liste öffnet die Seite, 4 Herleitungen, je Klick eine Zeile mehr,
    4 Kopien mitten im Flug, danach keine mehr, Adresse `?xCoordinateStep=3&…`, Neuladen mit Stand ohne Flug, „Schritt
    zurück“ nimmt die Zeile weg, unbekanntes Kapitel zeigt den Hinweis, schmale Breite geht, keine Fehler der Seite.
  - Doku: `konzept-wissensdatenbank.md` neu geschrieben (Überholtes raus), Zeile in `konzept-navigation.md` 4.
  - Hilfsskripte und Fotos nur im Scratchpad; Hilfsprozesse beendet.
- Als Nächstes an der Wissensdatenbank: Der Nutzer sieht sich das Demo an. Offene Fragen in Konzept, Abschnitt 5.

## 2026-11-26 20:08 – Wissensdatenbank: wie liegt eine Formel im Dokument? (nur Plan, kein Code)

- Ansage: „wir müssen noch überlegen wie wir es geau ablegen, ich glaube richtext format ist scheisse, da wir ja
  maximale freiheit benötigen für formeln oer maybe auch mini svg dass wir äquivalenzumformungen eindeutig animieren
  können wo welcher wert "hingeht"“
- Damit entschieden (Nutzer): kein Rich-Text als Format des Inhalts.
- Nachgesehen (nur gelesen, Dokus im Netz): KaTeX und MathJax können einem Teilstück einer Formel eine Kennung geben
  (KaTeX `\htmlId` hinter der Option `trust`, MathJax `\cssId{id}{math}`). Kein Paket gewählt, keine Version geprüft.
- Dem Nutzer vorgelegt, EINE Entscheidung: wie eine Formel abgelegt wird. (1) Formeltext (LaTeX) mit markierten
  Termen, (2) eigener Baum aus Termen als JSON, (3) fertige Zeichnung (SVG/MathML) je Schritt. Meine Empfehlung: (1),
  dazu SVG als eigener Baustein für Skizzen; Pfeil oder Gleiten rechnet das Frontend beim Anzeigen, abgelegt wird nur
  die Quelle. Wartet auf seine Entscheidung.
- Geparkt, weiter offen: die drei Rückfragen von 20:06 (Kern-Key und Feldnamen, Referenzen, Status).
- **20:12, Antwort des Nutzers:** „ne du nervst mich weil du schon wieder dumm bist“. Die drei Möglichkeiten sind also
  NICHT angenommen und gelten nicht als Plan. Meine Vermutung, nicht bestätigt: Er hatte gesagt „wir müssen noch
  überlegen“, und ich habe drei fertige Lösungen zum Auswählen hingelegt und seine SVG-Idee gleich abgeräumt.
  Zurückgefragt, wie er sich die Animation einer Umformung vorstellt. Nichts entschieden, kein Code.

## 2026-11-26 20:04 – Wissensdatenbank: neue Richtung, Inhalte in einem eigenen Solr-Kern (nur Plan, kein Code)

- Ansage: „ich glaube wir machen das aber als neuen solrkern. sprich ein solr wissens kern dokument pro seite. also
  eine seite, ob wir es dann je unterpunkt machen oder gröber oder feiner würde ich mich noch nicht festlegen wollen.
  ich stelle mit eine art richtext format vor das wir im solr dokument ablegen und dann im frontend rendern. zusätzlich
  brauchen wir noch eine paar hooks also referenzfelder statusfelder und auch schlagwortfelder“
- Das kippt zwei Punkte im Konzept vom 2026-11-24: „Inhalte stehen im Code des Pakets“ und „kein Backend“.
- Plan: nur lesen, wie ein Kern heute entsteht (YAML, `de.gebiter.solr`, `docu/solr-cores`, `SolrReference` = Hooks,
  `SolrField`, Export/Sicherung), dann dem Nutzer sagen, wie ich es verstanden habe, meine Zweifel, den neuen groben
  Plan und den ersten Schritt. Konzept erst umschreiben, wenn die Richtung bestätigt ist. Kein Code.
- **Stand 20:06, nur gelesen:** `docu/solr-cores/README.md` und `FILE.md`, `entities/SolrReference.md`,
  `application.yaml` (`gebiter.solr`, `gebiter.rich-text`), `SolrCoreExportService`, `SolrCoreAdminController`,
  `compose.yaml` (Startkette Solr), `components/richTextHtml.ts`. Befund: Kern = `core-keys` (YAML) + `SOLR_CORES`
  (`.env`) + Felder im Solr-Manager; Referenzen stehen automatisch in JEDEM Kern; der heutige Rich-Text kann keine
  Formel, keine Farbe, kein Bild; Export nur per Knopf (einziger Aufrufer `SolrCoreAdminController`), Einspielen fehlt.
- Geändert: `konzept-wissensdatenbank.md`, neuer Abschnitt 0 (neue Richtung, was damit überholt ist). Die Abschnitte
  1 bis 6 sind noch die alte Fassung.
- Dem Nutzer gesagt: zwei Zweifel (1. das Format: Rich-Text reicht für Formeln und „Schieben“ nicht, Vorschlag
  Bausteine als JSON, interaktive Elemente bleiben Code und werden per Key eingebunden; 2. der Text läge nur in Solr,
  Einspielen fehlt), neuer grober Plan in sechs Stücken, erster Schritt = Kern mit Grundfeldern.
- Rückfragen an den Nutzer, offen: 1. Kern-Key `KNOWLEDGE` und englische Feldnamen wie im Kern FILE? 2. Welche
  Referenzen (gelten in jedem Kern) und was davon ist eher ein normales Feld des Kerns? 3. Welche Status?
  Bis zu den Antworten kein Code.

## 2026-11-26 20:00 – Wissensdatenbank: Modul planen (nur Plan, kein Code)

- Ansage: „so“, dann: „wir wollten ein wissensdantenbank modul planen, dazu haben wir notizen angelegt“
- Vorgefunden (19:43): lokal = `origin/main` = `7b0992f`; nicht committet sind dieses Protokoll und
  `docu/konzept-wissensdatenbank.md`. Den Pi heute nicht angesehen.
- Plan: die Notizen lesen (`konzept-wissensdatenbank.md`, Regel `knowledge-base-module`), im Frontend nur lesen (Routen
  ohne Login, Subheader, Header ohne Sitzung). Dann dem Nutzer den groben Gesamtplan und den ersten Schritt nennen und
  darüber reden. Kein Code, bevor Name, Adresse und Sprache der Bezeichner feststehen.
- **Stand 20:02:** gelesen, nicht geändert: `App.tsx`, `layout/AppHeader.tsx`, `components/Subheader.tsx`,
  `gallery/GalleryShareVisitorPage.tsx`, `package.json`, `vite.config.ts`. Befund: Das Gerüst braucht keinen Umbau am
  Seitengerüst (Header ohne Sitzung zeigt nur die Marke, Route ohne Login steht vor der Prüfung der Sitzung).
  Geändert: `konzept-wissensdatenbank.md`, Abschnitt 6 (neue Frage 6 „Laden des Pakets“, Befund am Code).
- Dem Nutzer genannt: grober Gesamtplan in sechs Stücken, erster Schritt = Gerüst, drei Rückfragen (Adresse, Sprache
  der Bezeichner, Laden des Pakets). Wartet auf seine Antworten; bis dahin kein Code.

## 2026-11-24 09:45 – Wissensdatenbank: Plan als Konzept anlegen (nur Doku, kein Code)

- Ansage: „wir haben ja schon einen kleinen plan wie unsere wissensdatenbank ausehen soll, lege doch das in einem
  paket-plan im fullstack projekt an, dass wenn ich das projekt dann öffne, du weisst worum es geht und ich es dir
  nicht noch mal erklären muss“
- Herkunft: Sitzung im Ordner `~/Dokumente/coding/pythonpower`. Das interaktive Lernskript war dort am selben Tag als
  Python-Projekt begonnen worden; der Nutzer hat entschieden, dass es stattdessen ein eigenes großes Paket im Frontend
  von gebiter9k wird, ohne Login.
- Plan: `docu/konzept-wissensdatenbank.md` anlegen (was es werden soll, Entscheidungen, nächstes Stück, offene Fragen),
  dazu `Vollidiot/knowledge-base-module.md` mit Zeile in `Vollidiot/MEMORY.md`, damit es beim Öffnen des Projekts
  geladen wird. Am Code nichts ändern.
- **Stand 09:46:** angelegt sind `docu/konzept-wissensdatenbank.md`, `Vollidiot/knowledge-base-module.md` und die Zeile
  „Wissensdatenbank“ am Ende von `Vollidiot/MEMORY.md`. Am Code nichts geändert, nichts gebaut, nichts committet.
- Gelesen, nicht geändert: `code/frontend/src/App.tsx` (Routen, öffentliche Besucherseite in Zeile 121),
  `code/frontend/package.json`, die Regeln zu Frontend-Struktur, Naming, Security, Doku und Arbeitsweise.
- Als Nächstes: wartet auf die Antworten des Nutzers zu den offenen Fragen 1 und 2 im Konzept (Name und Adresse des
  Pakets, Sprache der Bezeichner). Danach das Gerüst (Konzept, Abschnitt 4, Punkt 1).

## 2026-11-23 22:57 – Zurück zum Pi (Stand feststellen, Auftrag noch offen)

- Ansage: „so nun arbeiten wir an unserem pi wieder weiter“
- Vorgefunden: lokal = `origin/main` = `7b0992f`, geändert ist nur dieses Protokoll (Einträge von heute zum
  Firmen-VPN, nicht committet). Firmen-VPN ist AUS. Laptop im fremden WLAN (`192.168.10.35`).
- Plan: nur lesend prüfen, ob der Pi von hier erreichbar ist (SSH-Port, https) und wie er dasteht (Last, RAM,
  Temperatur, Container, Stand des Klons). Dann dem Nutzer den Stand und die offenen Stücke nennen; was gebaut wird,
  sagt er.
- **Stand 22:59, nur gelesen, auf dem Pi nichts geändert:**
  - Von hier erreichbar: SSH-Port 6969 offen (direkt, ohne Tor), https 200, ausgeliefert wird `index-CDBQLgR3.js`
    (der Stand vom 2026-11-22).
  - Pi: läuft seit 12 Tagen, Last 0,00, 12 GiB RAM verfügbar, Platte 12 %, 46,6 °C. Alle 5 Container laufen (`backend`
    und `frontend` seit dem Bau gestern, 25 h), Backend-Log der letzten 26 h ohne ERROR und ohne WARN. Klon auf
    `7b0992f`, sauber bis auf die drei alten `._`-Dateien. Images `:vorher` sind noch der Stand von vor zwei Tagen.
  - `uptime` zählt 3 Sitzungen: Desktop-Autologin und `tty1`, beide seit dem Start am 2026-11-11, dazu meine eigene.
    Keine fremde Anmeldung.
  - Mein Fehler: Beim ersten Versuch liefen die Befehle, bevor die SSH-Verbindung stand (`setsid ssh -f` kehrt sofort
    zurück); auf dem Pi kam dabei nichts an. Seitdem ohne `setsid` und mit Warten auf `-O check`.
  - SSH wieder geschlossen, Hilfsskript auf dem Pi und im Scratchpad gelöscht.
- 23:02, Frage des Nutzers: „also wir haben den aktuellen stand schon gebuildet?“ Antwort: ja, belegt durch die
  Lage von 22:59 (Klon `7b0992f` = lokal = GitHub, Images und Container 25 h alt, also vom Bau am 2026-11-22 22:12,
  ausgeliefertes Bundle wie im Bau-Eintrag). Lokal ungebaut ist nichts: geändert ist nur dieses Protokoll.
- Als Nächstes: wartet auf die Ansage des Nutzers, welches Stück drankommt.

## 2026-11-23 15:57 – Firmen-Server `…16.120`: Bestandsaufnahme, warum das alte Compose nicht hochfährt (NUR LESEN)

- Ansage (gekürzt): Zugangsdaten im Chat bekommen. „Unser Compose läuft unter Opt Homepaling [Spracheingabe, also
  irgendwo unter `/opt`]. […] Das müsste mit intern und extern sein. Aber das externe haben wir nie ins Leben gerufen.
  […] die oberste Direktive ist, schreib keinen Scheiß rein. Und erstmal Bestandsaufnahme machen. Vor allem auch,
  warum es nicht hochfährt. Denn die Logs müssten voll sein.“
- Regel für diesen Server (Memory `pahling-live-system-read-only`): Live-Daten, nur lesen. Kein `up`/`down`/`restart`,
  nichts löschen, nichts bearbeiten, bevor der Nutzer zu genau dem Schritt Ja sagt. Befunde nur mit Beleg.
- Plan: 1. Zugangsdaten als Kommentarzeile unten in `code/.env` ablegen (dort liest das Askpass-Skript sie; nie
  ausgeben). 2. VPN aufbauen, EINE SSH-Anmeldung (Steuer-Socket, damit es bei einer bleibt). 3. Nur lesend:
  System (Platte, Inodes, Speicher, Laufzeit), `/opt` durchsehen (Ordner intern/extern, Compose-Dateien), Zustand von
  Docker und der Container, Logs der Container und des Docker-Dienstes. Werte aus `.env`-Dateien dort nicht ausgeben.
  4. Befund mit Befehl und Ausgabe melden, SSH und VPN wieder schließen.
- **Stand 16:04, Bestandsaufnahme fertig, auf dem Server NICHTS geändert** (Einzelheiten in `setup.md` 8.1):
  - Zugangsdaten liegen als Kommentarzeile `# srv120 …` unten in `code/.env` (von mir eingetragen). Eine Anmeldung per
    SSH, Host-Key beim ersten Mal in `known_hosts` übernommen.
  - Ursache: Das Backend ist nicht abgestürzt, es ist AUS. Der Rechner (virtuelle Maschine) wurde heute von seinem
    Wirt sauber heruntergefahren und gut eine Stunde später wieder gestartet. Vier Container kamen von selbst zurück
    (`restart: unless-stopped`), das Backend nicht: In der Compose-Datei steht bei ihm `restart: "no"`. Seitdem hat
    niemand versucht, es zu starten (Startzeit des Containers unverändert vom September, kein Log nach dem Herunterfahren).
  - Folge: Der Webserver davor antwortet auf jeden API-Aufruf mit 502, der Login geht nicht, auch die Meldungen des
    ERP-Systems laufen ins Leere.
  - Sonst unauffällig: Datenbank gesund, Suche und Webserver laufen, Platte 85 % (8,7 GB frei), Speicher frei, Logs
    je Container auf 5 × 20 MB begrenzt. Der „externe“ Teil hat Compose-Dateien, aber keine Container.
  - Mein Fehler dabei: eine unbegrenzte Suche im Systemjournal (viereinhalb Monate) lief über 80 s und brach ab;
    geprüft, kein Prozess blieb hängen. Seitdem nur begrenzte Abfragen (`-n`, `--since/--until`, `timeout`).
  - SSH und VPN wieder geschlossen, Hilfsdateien gelöscht.
- 16:06, nach dem Ja des Nutzers („ja, startet es mal bitte“): `docker start container_home_backend`. Start in 13,6 s,
  kein ERROR, kein WARN, der Webserver davor kommt wieder durch (401 statt 502). SSH und VPN geschlossen. Den Login
  selbst prüft der Nutzer. Offen: `restart: "no"` beim Backend (bleibt nach dem nächsten Neustart wieder aus).
- 16:11, nur gelesen: Die Neustart-Regel steht seit dem ersten Commit der Compose-Datei so, ein anderer Autostart
  fehlt. Datenbank sauber herunter- und hochgefahren, gesund. Von außen kommt 403, bevor die Anfrage den Server
  erreicht (durch das VPN direkt antwortet er mit 200); Ursache davor nicht geklärt, prüft jemand in der Firma.

## 2026-11-23 15:24 – OpenVPN (Zweck noch offen, nichts installiert, nichts geändert)

- Ansage: „so heute haben wir mal was anderes, wir brauchen open vpn“
- Nur nachgesehen, nichts geändert:
  - Laptop: im fremden WLAN (`192.168.10.35`, nicht das Heimnetz `192.168.1.x`). `openvpn`,
    `network-manager-openvpn(-gnome)` und `wireguard-tools` sind NICHT installiert; NetworkManager 1.52.1 ist da,
    `/dev/net/tun` gibt es. Installieren braucht sudo, das gibt der Nutzer ein.
  - Von hier aus offen: `gebieter.ddns.net:6969` (SSH zum Pi) und `:443` (https). Andere Freigaben an der FritzBox
    kenne ich nicht; ein eigener Port für OpenVPN (üblich 1194/UDP) ist dort bisher nicht freigegeben.
  - Auf dem Pi habe ich noch NICHT nachgesehen (erst, wenn feststeht, dass er beteiligt ist).
- Zu beachten, falls der Server auf den Pi soll: Regel „niemand kommt physisch an den Pi“ (nichts an Netz, Firewall,
  Paketen ohne Absprache), und die FritzBox lässt sich von unterwegs nur ändern, wenn der Fernzugang dort an ist.
- Antwort des Nutzers (15:25): Der Laptop soll sich als Client in ein Firmen-VPN einwählen (Adresse auf Port 443,
  Anmeldung mit Windows-Domäne und Benutzer). Der Pi ist NICHT beteiligt. Adresse und Benutzer stehen bewusst nicht
  hier (Protokoll liegt im öffentlichen Repo, fremde Firma); sie kommen nach `setup.md`, sobald es läuft.
- Stand 15:26, geprüft von außen, nichts geändert:
  - Die Gegenstelle ist eine WatchGuard-Firewall (Anmeldeseite „WatchGuard Access Portal“). Auf Port 443/TCP antwortet
    ein echter OpenVPN-Server (Handshake beantwortet). OpenVPN ist also richtig (bei WatchGuard heißt das „Mobile VPN
    with SSL“). Die Domäne wird in den Benutzernamen geschrieben (`domäne\benutzer`), eine Auswahl gibt es nicht.
  - Pakete aus Debian 13: `openvpn` 2.6.14-1+deb13u3, `network-manager-openvpn(-gnome)` 1.12.3-1~deb13u1.
- Plan: 1. Der Nutzer installiert die drei Pakete (sudo). 2. Er holt die Profildatei `client.ovpn` nach der Anmeldung
  von der Firewall (Seite `/sslvpn.html`) oder vom Admin der Firma; sie enthält Zertifikate und einen Schlüssel, also
  außerhalb des Projekts ablegen (`~/vpn/`), nie ins Repo. 3. Ich lese die Datei (ohne den Schlüssel auszugeben),
  richte die Verbindung ein, der Nutzer gibt das Kennwort selbst ein. 4. Prüfen (Adresse im Tunnel, Routen), dann
  `setup.md` nachziehen.
- Offen: Welche Schreibweise der Domäne stimmt (mit oder ohne `.de`), zeigt die Anmeldung an der Seite der Firewall;
  dort höchstens je ein Versuch, sonst sperrt das Windows-Konto womöglich.
- Stand 15:31: Der Nutzer hat von der Firma nur Adresse, Benutzer und Kennwort, keine Datei. Das ist bei WatchGuard
  üblich (der Windows-Client holt das Profil selbst); unter Linux holen wir es einmal von Hand. Die drei Pakete sind
  noch NICHT installiert. Die Abruf-Adresse des WatchGuard-Clients (`/?action=sslvpn_download&filename=client.wgssl`)
  antwortet ohne Anmeldedaten mit 502 (anders als die Portalseite); ob sie mit Anmeldedaten die Datei liefert, ist
  nicht geprüft.
- Als Nächstes (Nutzer): Pakete installieren; im Firefox an der Firewall anmelden, dann `/sslvpn.html` öffnen und
  sagen, ob dort das Profil zum Herunterladen steht. Sonst zweiter Weg: kleines Skript, das das Profil über die
  Abruf-Adresse holt und das Kennwort verdeckt abfragt (nicht im Chat, nicht in einer Datei).
- 15:40, Ansage des Nutzers: Ich soll mich selbst anmelden und das Profil holen; das Kennwort steht als
  Kommentarzeile ganz unten in `code/.env`. (Zu Recht verärgert: Ich hatte ihn durch Browser-Schritte geschickt.)
- **Stand 15:50, VPN eingerichtet und geprüft** (Einzelheiten mit echten Werten in `setup.md` Abschnitt 8):
  - Pakete hat der Nutzer installiert. Anmeldung am Portal klappt, dort gibt es aber keinen Profil-Download (die alte
    Download-Seite gibt es auf der Firewall nicht mehr). Profil über die Abruf-Adresse des WatchGuard-Programms geholt
    (Domäne im Benutzernamen), Prüfsummen stimmen, liegt in `~/vpn/pahling/` (außerhalb des Projekts, Rechte 600).
  - In den NetworkManager importiert, Verbindung `pahling`. Nachgetragen: Benutzer, `data-ciphers` mit `AES-256-CBC`
    (sonst „failed to negotiate cipher“), `ipv4.never-default yes` (sonst geht der ganze Internetverkehr in den Tunnel
    und das Internet ist weg), `ipv4.ignore-auto-dns yes` (die DNS-Server der Firma antworten von außen nicht).
  - Probe (aufbauen, ansehen, abbauen): Tunnel steht, die Firmennetze antworten, Internet läuft daneben. Der Server
    `…16.120` antwortet auf Ping und hat Port 22 offen. Die Verbindung ist danach wieder AUS.
  - Zwischendateien im Scratchpad (Sitzungs-Cookie, Archiv, Skripte) gelöscht.
- 15:49, Ansage des Nutzers: Über das VPN auf `…16.120`; dort fährt das alte Docker Compose nicht mehr hoch, Ursache
  prüfen. **Live-Daten: nur lesen, nichts ändern, nichts behaupten, was nicht belegt ist.** Die Zugangsdaten gibt er
  noch.
- Als Nächstes: wartet auf die Zugangsdaten für `…16.120`. Dann VPN aufbauen, nur lesend nachsehen (Zustand der
  Container, Logs, Platte, Speicher), Befund mit Beleg melden; jede Änderung erst nach seinem Ja.

## 2026-11-22 22:07 – Push `7b0992f` auf den Pi bringen (pull, bauen, prüfen)

- Ansage: „es ist in git gepusht“
- Geprüft: lokal = `origin/main` = `7b0992f` („pray beacoup6“).
- Plan (feste Regel: Code kommt nur über Git auf den Pi, nach dem Push bauen, ohne zu fragen): 1. Regeln und
  `setup.md` 5.16 nachlesen. 2. Commit auf Zugangsdaten prüfen. 3. Pi erreichen (SSH-Port testen), Lage ansehen,
  Images sichern. 4. `git pull`, bauen, erst dann starten, Log des Starts lesen (zwei neue `@Value`, neue Tabelle
  `gallery_uploader`, neue Spalte `users_detail.upload_frame_color`). 5. Von außen prüfen, was ohne Anmeldung geht.
- **Stand 22:12, fertig und auf dem Pi** (Einzelheiten in `setup.md` 5.16):
  - Im Commit kein Passwort und kein Schlüssel aus `code/.env`, nicht das Kennwort des Pi. Lokal
    `./mvnw -o -DskipTests clean compile` ohne Fehler.
  - Direkter Tunnel (Port 6969 offen); Kontextstart `Gebiter9kApplicationTests` grün (26,9 s). Er hat in der Pi-DB die
    Tabelle `gallery_uploader` (mit `uq_gallery_uploader`) und die Spalte `users_detail.upload_frame_color` angelegt.
  - Pi vorher Last 0,01, 12 GiB RAM frei, 44,4 °C; Images als `:vorher` gesichert; Pull von `5e334d3` auf `7b0992f`,
    Klon sauber; Bau `backend` 23 s, `frontend` 7 s; Start 17,3 s, kein ERROR, kein WARN; alle 5 Container laufen.
  - Die sechs neuen Endpunkte ohne Anmeldung 401. Von außen: neues Bundle `index-CDBQLgR3.js` mit den neuen Texten.
    Der echte Freigabelink zeigt im Firefox weiter 10 Kacheln, kein Fehler.
  - Hilfsdateien auf dem Pi gelöscht, Tunnel geschlossen.
- NICHT gesehen auf dem Pi: alles hinter der Anmeldung. Der Nutzer testet; dafür braucht er ein zweites Konto.

## 2026-11-22 21:33 – Galerie: Uploadberechtigte bauen (Antworten des Nutzers auf die fünf Fragen)

- Ansage (gekürzt, wörtlich): „ich würde galerien, die andere uploader freigegeben haben bei den jeweiligen uploadern
  in ihren galerien kursiv und farblich markiert anzeigen. […] man hat einen endpunkt eigene galerien und einen endpunkt
  für die ids bei denen man auch hochladen darf […] zu 2. ja 3. gute frage, ich würde das im userprofil noch auswählbar
  machen, für dich als info […] später im shop weitere border stylings, wie zum beispiel der rahmen des profilbildes
  […] kaufen und für sich immer eins aktivieren […] das machen wir im detail später. […] 4. ja stimmt […] das würde
  ich auch so lassen, aber wir müssen ja ohne probleme die findbar machen können bei denen es öffentlich ist oder wenn
  sie freunde sind und die einstellung auf freunde ist. den username würde ich aber immer findbar machen wollen 5. bob
  findet die galerie in SEINEM profil in galerien, hinter seinen eigenen will ich KURSIV also in der tabelle weiter
  unten dann die angezeigt haben bei denen er hinzugefügt wurde“.
- Entschieden (Nutzer):
  - 2: Der Besitzer löscht jedes Bild seiner Galerie, der Uploader nur seine eigenen; die Sichtbarkeit eines Bildes in
    einer fremden Galerie ändert der Uploader nicht.
  - 3: Die Rahmenfarbe wählt jeder User in seinem Profil. NUR ALS RICHTUNG, nicht jetzt: später Rahmen-Stylings im
    Markt (kaufen, eins aktivieren), dann ersetzt das Styling die Farbe.
  - 4: Die Liste zeigt nie die E-Mail-Adresse, die Adresse trifft nur vom Anfang her. Über den Usernamen ist JEDER
    findbar; über die E-Mail nur, wessen Profil der Suchende sehen darf (öffentlich, oder „Freunde“ und befreundet).
    So von mir verstanden.
  - 5: Im EIGENEN Profil unter „Galerien“: erst die eigenen, dahinter kursiv und farblich markiert die, bei denen man
    eingetragen ist. Zwei Endpunkte (eigene Galerien; Galerien, in die man hochladen darf).
  - 1 blieb ohne ausdrückliche Antwort; von mir nach dem Anwendungsfall „gemeinsame Ablage“ entschieden: Besitzer und
    Uploadberechtigte sehen immer die ganze Galerie.
- Plan: 1. Regeln und Code lesen (Sitzungsspeicher der Freunde, Rechte an Dateien, Reiter „Freigabe“, Liste der
  Galerien, Profil-Einstellungen). 2. Backend: Entity der Uploadberechtigten mit Service und Controller, Lesefilter,
  Rechte (bearbeiten, löschen), Upload, Vervollständigung von Usern, Rahmenfarbe im Profil. 3. Frontend: globale
  Vervollständigung, Box „Uploadberechtigte“ im Reiter „Freigabe“, Liste der Galerien, Rahmen und Legende an den
  Kacheln, Farbwahl im Profil. 4. Bauen (Backend, Frontend), Doku je Entity und Konzepte nachziehen.
- Stand etwa 21:45 (Uhrzeit nachträglich geschätzt), **Backend geschrieben und übersetzt (`./mvnw -o compile` ohne Fehler), nichts gestartet, nichts auf dem
  Pi, nicht committet**:
  - Neu: Entity `GalleryUploader` (Tabelle `gallery_uploader`: `id`, `galleryId`, `uploaderUsersGuid`, je Galerie und
    User einmal), `GalleryUploaderRepository`, `GalleryUploaderService`, `GalleryUploaderController`
    (`/api/gallery-uploader`: POST eintragen, GET eigene Einträge, POST `/resolve` die einer Galerie, DELETE
    austragen), DTOs `NewGalleryUploader`, `GalleryUploaderResolveRequest`, `GalleryUploaderDeleteRequest`.
  - Im Hauptspeicher wie die Freundesliste (geladen bei Login und Refresh im `SessionService`, nach jeder Änderung
    nachgezogen): die eigenen Galerien je User (`GalleryService`) und die fremden Galerien, in die er hochladen darf
    (`GalleryUploaderService`); der `CurrentUsersProvider` liefert beide (`currentUsersOwnGalleryIds`,
    `currentUsersUploaderGalleryIds`).
  - Lesefilter (`FileDocumentResolveService.createVisibilityFilterQuery`): zusätzlich „Bild liegt in einer eigenen
    Galerie oder in einer, in die ich hochladen darf“.
  - Rechte (`FileDocumentAccessService`): Besitzer der Galerie bearbeitet und löscht jedes Bild seiner Galerie; der
    Autor bestimmt über ein Bild in einer fremden Galerie nicht mehr (Sichtbarkeit, Bearbeiter).
  - `GalleryService`: Uploadberechtigte sehen die Galerie immer, `prepareOwnGalleryUpload` heißt jetzt
    `prepareGalleryUpload` (Besitzer oder Uploadberechtigter), neu `checkVisibleGalleryExists`.
  - Vervollständigung: `POST /api/users/search` (`UsersService.searchUsers`, `UsersForSearch`, `UsersSearchRequest`),
    YAML `gebiter.users.search-email-min-length: 4`, `search-max-results: 10`.
  - Rahmenfarbe: `UsersDetail.uploadFrameColor`, `PUT /api/users-detail/upload-frame-color`, steht auch in
    `UsersAvatarForClient`.
- Stand etwa 21:53 (Uhrzeit nachträglich geschätzt), **Frontend geschrieben, `npm run build` (tsc und Vite) ohne
  Fehler**:
  - Global neu in `components/`: `UsersSearchInput` (Vervollständigung von Usern), `UsersUploadFrameSwatch`
    (Farbfeld zur Rahmenfarbe), `UsersUploadFrameLegend` (Legende Farbe → User). Die Vorschlagsliste heißt jetzt
    allgemein `.suggestion-list`/`.suggestion-list-entry` (vorher `.values-input-suggestions`), `ValuesInput` und
    `UsersSearchInput` teilen sie. `Table` kann jetzt feste Zeilen (`isRowFixed`) und eine Klasse je Zeile
    (`rowClassName`).
  - `users/`: `UsersForSearch.ts`, `getUsersUploadFrameColor.ts`, `useUsers.searchUsers`,
    `useUsersDetail.changeOwnUsersDetailUploadFrameColor`, `forgetUsersAvatarForClient`.
  - `gallery/`: `GalleryUploader.ts`, `useGalleryUploader.ts`, `galleryUploaderTexts.ts`,
    `galleryUploaderColumns.tsx`, `GalleryUploaderBox.tsx`, `NewGalleryUploaderPopup.tsx`, `GallerySharedMark.tsx`;
    geändert `GallerySharePage` (zweite Box), `GalleryPage` (Knopf „neue Bilder“ auch für Uploadberechtigte, Stift
    für den Besitzer an jedem Bild, Rahmen und Legende), `GalleryImageTile` (`frameColor`), `GalleryListTab` und
    `GalleryTile` und `galleryColumns` (gemeinsame Galerien hinter den eigenen, kursiv, Marke „gemeinsam“).
  - Profil: `ProfileHeadSettingsPopup` und `ProfileHero` (Rahmenfarbe wählen und speichern).
  - CSS: `base.css` (Lage, Maße, kursiv) und `themes/default.css` (Farben, Rahmen).
- Stand 21:59, **im Firefox ohne Fenster gesehen, mit einem nachgestellten Backend im Scratchpad** (Bob als normaler
  User, Alice als Besitzerin der Galerie „Urlaub 2026“ auf „Nur ich“, Carla, dazu ein privates Profil), kein Fehler der
  Seite:
  - Bobs Liste der Galerien: 2 eigene Kacheln, dahinter die gemeinsame kursiv auf neongelbem Grund mit gestrichelter
    Kante, Marke „gemeinsam“, „von alice“; Fuß „2 Galerien, am Griff verschieben · 1 gemeinsame Galerie eines anderen
    Users“. Auf dem Handy als Tabelle, die gemeinsame Zeile kursiv, ihr Griff gesperrt (die Zeile mit Marke und
    Besitzer lag erst über dem Titel, behoben).
  - Alices Galerie als Bob: 5 Kacheln, jede in der Farbe ihres Uploaders umrandet, Legende mit 4 Usern (das private
    Profil als „Anonym“), Knopf „neue Bilder“ da, Stift nur an Bobs zwei Bildern.
  - Reiter „Freigabe“ einer eigenen Galerie: zwei Boxen; „neuer Uploadberechtigter“: „a“ findet alice und das private
    Profil über den Usernamen, „dora@“ (Adresse des privaten Profils) findet nichts, „alice@“ findet alice; wählen,
    speichern, Zeile und Rückmeldung erscheinen.
  - Profil, Zahnrad: Abschnitt „Rahmenfarbe deiner Bilder in gemeinsamen Galerien“ mit Farbfeld und Farbwähler.
  - NICHT gesehen: alles gegen das echte Backend (Hochladen als Uploadberechtigter, Lesefilter in Solr, Löschen
    durch den Besitzer, Speichern der Farbe).
- Stand 22:04, **Doku und Regeln nachgezogen, dem Nutzer berichtet**:
  - Kontextstart (`./start.sh test -Dtest=Gebiter9kApplicationTests`) NICHT gelaufen: Der Pi war weder über einen
    Tunnel noch im LAN erreichbar. Stattdessen am Code geprüft: kein Kreis in den Abhängigkeiten (nur Controller nutzen
    den `SessionService`), die neuen Abfragenamen der Repositories passen zu den Feldern. Offen bleibt der echte Start
    (zwei neue `@Value` im `UsersService`); er legt in der Pi-DB die Tabelle `gallery_uploader` und die Spalte
    `users_detail.upload_frame_color` an.
  - Doku: neu `entities/GalleryUploader.md` (von Hand, Grundgerüst aus dem Werkzeug, das in einer Kopie im Scratchpad
    lief); ergänzt `entities/Gallery.md`, `Users.md`, `UsersDetail.md`, `README.md`, `konzept-galerie.md` (Abschnitt
    10), `konzept-lesezugriff.md` (Lesefilter, Rechte), `konzept-file-kern.md`.
  - Regeln (`Vollidiot/`): neu `gallery-uploaders-shared-gallery.md`; ergänzt `platform-how-it-works.md`,
    `frontend-structure.md`, `log-current-work.md`, Index.
  - Nicht committet, nichts auf dem Pi. Der Nutzer pusht vom Laptop selbst; danach auf dem Pi pull, bauen, prüfen.
- Von mir entschieden und dem Nutzer zur Entscheidung genannt: Besitzer und Uploadberechtigte sehen die ganze Galerie;
  Austragen lässt die Bilder in der Galerie; der Besitzer ändert an fremden Uploads nicht die Sichtbarkeit je Bild;
  Rahmen und Legende nur, sobald außer dem Besitzer jemand beteiligt ist; kein Höchstwert für Uploadberechtigte.

## 2026-11-22 21:17 – Galerie: weitere User dürfen in eine fremde Galerie hochladen (Anforderungen prüfen)

- Ansage (gekürzt, wörtlich): „jeder galleriebesitzer soll user hinzufügen können die bilder in seine galerie hochladen
  dürfen. so soll es ermöglicht werden dann man eine gemeinsagme ablage für urlaubsbilder hat. das möchte ich dann auch
  mit dem bildkachel rahmen angezeigt haben wer der uploader ist, also eindeutige einfärbung für den uploader. dazu
  brauchen wir bei der freigabe auch eine separate user als uploadberechtiger interface. dazu kannst du gleich eine
  globale user vervollständigungskomponente machen. die soll die usernamen autovervollständigen oder nach 4 zeichen auch
  die useremail vervollständigen, in die liste will ich dann natürlich die jeweilige userguid einlocken.
  schreibbrechtigt ist dann IMMER der galeriebesetzer, bei allen uploads in seiner galerie auch für die uploads von
  anderen usern. und die anderen user dürfen auch ihre eigenen uploads in einer fremden galerie bearbeiten. ist die das
  als anforderungskatalog genau genug?“
- Plan: nur lesen, nichts bauen. 1. Den heutigen Stand der Galerie nachlesen (Entity `Gallery`, Upload
  `POST /api/gallery/upload`, Lesefilter, Bearbeiten-Regel `isFileDocumentChangeableByCurrentUsers`, Reiter „Freigabe“,
  Kachel) und was es zur Vervollständigung von Usern schon gibt. 2. Die Anforderungen dagegenhalten: was ist damit
  eindeutig, was ist offen. 3. Antworten, offene Punkte als nummerierte Fragen.
- Stand 21:30, nur gelesen, nichts gebaut. Gesehen:
  - Hochladen, Sortieren, Ändern der Galerie heute nur der Besitzer (`GalleryService.doGetOwnGallery`,
    `prepareOwnGalleryUpload`); eine fremde Galerie sieht man nur über Profil- und Galerie-Sichtbarkeit
    (`doGetVisibleGallery`).
  - Lesefilter (`FileDocumentResolveService.createVisibilityFilterQuery`): Autor ODER AUTHENTICATED/ANY ODER
    Bearbeiter ODER Freund des Besitzers. Einen Weg „Besitzer der Galerie“ oder „Uploadberechtigter“ gibt es nicht:
    In einer Galerie „Nur ich“ sähe der Besitzer (ohne ADMIN) fremde Uploads nicht, der Uploader nur seine eigenen.
  - Rechte an einer Datei (`FileDocumentAccessService`): bearbeiten (Autor, Bearbeiter), bestimmen (Autor), weich
    löschen (Autor, ADMIN). Der Besitzer der Galerie kommt darin nicht vor.
  - Eine Vervollständigung von Usern gibt es nicht (weder Endpunkt noch Komponente); `FileEditorsPopup` bietet nur
    die eigenen Freunde mit Haken an. Andere bekommen von einem User nie die E-Mail-Adresse (`UsersForProfile`).
  - Farben: Jeder User hat Avatar-Farben in `UsersDetail`, eindeutig sind die nicht.
- Antwort an den Nutzer: Kern ist genau genug; fünf Punkte offen, als nummerierte Fragen mit Empfehlung gestellt
  (1 wer sieht was, 2 darf der Besitzer fremde Uploads löschen, 3 woher die Farbe, 4 E-Mail in der Vervollständigung,
  5 wo findet der Uploader die Galerie). Gebaut wird nach seinen Antworten.

## 2026-11-21 21:02 – Frage: Jupyter-Notebooks in der App darstellen, sinnvoll?

- Ansage: „wenn ich jupyter notebooks darstellen möchte, könnten wir das in unsere app integrieren? oder wäre das nicht
  so sinnvoll“
- Nur gelesen, nichts gebaut. Gesehen: Der Viewer (`frontend/src/file/document/`) hat schon je Typ einen eigenen
  Baustein (`fileDocumentViewerKind.ts`: Bild, Video, Word mit docx-preview, Tabelle mit SheetJS, Text), die Bytes
  kommen über `/api/file-document/download/<id>`; fremdes HTML wird nirgends ausgeführt (`inline-mime-types`,
  `renderAltChunks: false`, `removeUnsafeLinks`).
- Antwort: Anzeigen passt als weiterer Viewer (`NOTEBOOK`), ohne neuen Endpunkt; Ausführen (Kernel) nicht auf dem Pi.
  Offen und nicht geprüft: welchen Typ Tika für `.ipynb` meldet, welche Markdown-Bibliothek, Volltext für die Suche
  (roh wäre es JSON samt Base64-Bildern). Die Vorlage `code/vorlage/gitfiles` liegt auf dem Laptop nicht, dort konnte
  ich nicht nachsehen.
- Zwei Rückfragen an den Nutzer gestellt (nur ansehen oder auch ausführen; über welchen Upload-Weg).
- Entschieden (Nutzer): „ok dann machen wir das nicht. machen wir dann eigenes github repo wenn wir dazu kommen“. Kein
  Notebook-Viewer in der App; die Notebooks bekommen später ein eigenes GitHub-Repo. Nichts gebaut, nichts offen.

## 2026-11-21 20:55 – Frage: Trägt jedes später hochgeladene Bild die Freigabe seiner Galerie?

- Ansage: „wenn eine galerie freigegeben ist, stellst du sicher, dass so lange dir freigabe existiert und aktiv ist,
  jedes weitere bild das in dieser galerie dann hochgeladen wird auch freigegeben ist“
- Plan: nur lesen. 1. Im Code den Upload in eine Galerie nachlesen (`FileUploadService.uploadFileIntoGallery`,
  `GalleryShareService.prepareGalleryShareUpload`) und jeden anderen Weg, auf dem ein Bild in eine Galerie kommt oder
  sein Dokument neu geschrieben wird. 2. Auf dem Pi an den echten Freigaben nachzählen (Postgres und Solr, nur lesend):
  aktive Bilder der Galerie gegen Bilder mit dem Hash der Freigabe, besonders die nach dem Anlegen hochgeladenen.
- Ansage mittendrin (gegen 20:58): „warum schreibst du ein prüfscript […]? schau dir den […] code an und verifiziere das“.
  Das Skript war da einmal gelaufen (nur lesend, vom Pi wieder gelöscht); danach nur noch Code gelesen.
- Stand 21:00, Antwort: ja, am Code belegt, nichts geändert.
  - Einziger Weg in eine Galerie: `POST /api/gallery/upload` → `FileUploadService.uploadFileIntoGallery`. Er holt vor
    den Bytes `GalleryShareService.prepareGalleryShareUpload` (Hashes ALLER Freigaben der Galerie, ohne Filter auf
    Ablauf oder verbrauchte Aufrufe) und schreibt sie in demselben Solr-Schreiben ins neue Dokument, das es anlegt
    (`doCheckInFile` → `createFileDocumentFromUpload`), Status sofort ACTIVE. `galleryIds` setzt sonst niemand.
  - Alle späteren Schreibzugriffe (Auswertung, Sortieren, Sichtbarkeit, Bearbeiten) sind Atomic Updates einzelner
    Felder; das Feld `galleryShareTokenHashes` ist im Kern gespeichert (stored, docValues), es bleibt also stehen.
  - Ob die Freigabe gilt, entscheidet bei jedem Aufruf Postgres (`getValidGalleryShare`); eine abgelaufene und später
    verlängerte Freigabe zeigt deshalb auch die Bilder, die dazwischen hochgeladen wurden.
  - Nicht belegt: Es gibt keinen automatischen Test für diesen Weg, und auf dem Pi ist seit dem Anlegen der Freigabe 15
    (2026-11-20 21:05 MEZ) kein Bild hochgeladen worden (Galerie 5 „test 1“: 10 aktive Bilder, 10 mit dem Hash, Zähler
    10; neuestes Bild von 16:51 MEZ).

## 2026-11-21 16:54 – Meldung: trotz Login erscheint wieder das Login-Modul

- Ansage: „hast du jetzt den login verkackt? also dass es nun trotz login, das login modul anzeigt?“
- Lage: Auf dem Pi habe ich seit gestern nichts gebaut und nichts gestartet. Was ich heute am Pi getan habe: zweimal
  `psql` nur lesend, und um 16:47 von hier über den Tunnel ein Kontextstart des Backends gegen die Pi-DB (zwei Tests).
- Plan: 1. Im Code nachsehen, was ein Start des Backends an den Sitzungen in der Datenbank ändert. 2. Log des Backends
  auf dem Pi und die Sitzungen in der Pi-DB ansehen. 3. Die Anmeldung von außen nachstellen, soweit es ohne 2FA geht.
- Stand 16:57, Ursache im Log des Pi gefunden, NICHT der Code von heute (der war da noch gar nicht auf dem Pi):
  - Mein Test-Start von 16:47 hat an der Pi-DB nichts geändert (Log: alle Grunddaten „vorhanden“, FORCE_ADMIN aus,
    Solr-Abgleich 0 neu). Auf dem Pi lief bis 16:58 der Stand von gestern, Container 19 Stunden ohne Neustart.
  - nginx-Log (Uhrzeiten hier in MEZ), alles vom iPhone, Konto `7777…`: 16:51:56 `POST /api/share/session/refresh` →
    **499** (das Handy hat die Anfrage abgebrochen, das Backend hatte den Refresh-Token da schon getauscht; die Antwort
    mit dem neuen Token kam nie an). 16:51:59 schickt das Handy deshalb den alten, schon verbrauchten Token noch
    einmal → Backend-Log WARN „Refresh-Token von User 7777… wiederverwendet (ein schon verbrauchter Token tauchte
    wieder auf): alle Sitzungen beendet“ (`UsersRefreshTokenService.consumeUsersRefreshToken`, Regel „Diebstahl“).
    Danach jede Erneuerung 401.
  - 16:52:35 bis 16:53:01 vier Mal `POST /api/share/users-login-2fa` (Schritt 1, E-Mail und Passwort) → 401 mit
    129 Byte, das ist genau die Meldung „E-Mail-Adresse oder Passwort ist falsch.“ (die Meldung „abgelaufen“ hätte
    153). Schritt 1 antwortet so nur bei unbekannter E-Mail-Adresse oder falschem Passwort. Kein Aufruf von Schritt 2.
  - 16:53:22 bis 16:53:30 drei Mal Startseite: `GET /api/session` 200 (das JWT der beendeten Sitzung gilt noch ein
    paar Minuten), direkt danach die Erneuerung 401 → die Oberfläche zeigt das Login-Modul.
  - Pi-DB um 17:00: Für das Konto `7777…` steht keine Zeile in `users_refresh_token` (keine Sitzung); seit dem
    Neustart 16:58 kam kein Login-Versuch mehr an.
  - Dem Nutzer als EIN Problem mit Vorschlag vorgelegt (Schonfrist für einen gerade verbrauchten Token); gebaut wird
    nichts vor seinem Ja.

## 2026-11-21 17:02 – Frage: warum ist der Refresh-Token weg, und welche E-Mail-Adresse hat das Admin-Konto?

- Ansage: „und warum ist mein refresh token ausgelaufen, schau mal bitte in die datenbank mein admin konto sollte doch
  [seine Gmail-Adresse] als email gehabt haben“ (Adresse hier ausgelassen, das Protokoll liegt im öffentlichen Repo).
- Plan: nur lesen. 1. In der Pi-DB die Konten ansehen (`users`: GUID, Name, E-Mail, Status, Position), dazu
  `users_credential`, `users_totp`, `users_refresh_token`. 2. Im Code und in der YAML nachsehen, was das Admin-Konto
  `7777…` ist und wer es anfasst (`gebiter.admin-users`, FORCE_ADMIN auf dem Pi). 3. Antworten, was belegt ist.
- Stand 17:04, nur gelesen, nichts geändert:
  - Der Refresh-Token ist NICHT abgelaufen (er gilt 14 Tage ab jeder Erneuerung): Alle Sitzungen des Kontos `7777…`
    hat um 16:51:59 die Regel „wiederverwendeter Token“ gelöscht (Eintrag oben). In `users_refresh_token` steht für
    das Konto keine Zeile mehr; seit dem Neustart 16:58 kam kein Login-Versuch beim Pi an.
  - Pi-DB, Tabelle `users`: 2 Konten, keins gelöscht. Das Admin-Konto `7777…` hat Username `alice` und als
    E-Mail-Adresse `alice` (Position ALLMAECHTIGER, Recht ADMIN, Passwort gesetzt, App bestätigt am 2026-11-08). Ein
    Konto mit seiner Gmail-Adresse gibt es nicht. Der Name vor dem `@` steht nur einmal in der Datenbank: als
    Kontaktangabe INSTAGRAM des Admin-Kontos (`users_contact`, ohne `@gmail.com`).
  - Woher `alice`: Der Start-Runner legt das Konto mit `gebiter.admin-users.email: alice` an (so seit dem ersten
    Commit vom 2026-11-11) und fasst die Adresse danach nie wieder an; FORCE_ADMIN steht auf dem Pi nicht in der
    `.env`. Eine Spur, dass die Adresse je anders war, gibt es nicht (keine Historie in der DB, nichts in Doku, Git
    oder den `.env`-Dateien).
  - Folge: Wer sich mit der Gmail-Adresse anmeldet, bekommt „E-Mail-Adresse oder Passwort ist falsch“. Das passt zu
    den vier abgelehnten Versuchen von 16:52 (welche Adresse getippt wurde, steht in keinem Log).
  - Dem Nutzer als EINE Frage vorgelegt: Soll die E-Mail-Adresse des Admin-Kontos auf seine Gmail-Adresse?
  - Antwort 17:08: „ah ok ne das ist dann ok hatte ich so nicht auf dem schirm“. **Entschieden: Die E-Mail des
    Admin-Kontos bleibt `alice`,** an der Datenbank wird nichts geändert. Nicht wieder fragen.
  - Zum Vorschlag „Schonfrist für einen gerade verbrauchten Refresh-Token“ kam keine Antwort: bleibt offen, gebaut
    wird daran nichts ohne sein Ja.
  - Seine Adresse steht absichtlich nicht in diesem Protokoll (öffentliches Repo).

## 2026-11-21 16:56 – Push `5e334d3` auf den Pi bringen (pull, bauen, prüfen)

- Ansage: „code ist Auf git, du kannst auf dem pi also pullen und bauen!“
- Geprüft: lokal = `origin/main` = `5e334d3` („pray beacoup5“, 28 Dateien: alles von heute), Arbeitsverzeichnis sauber;
  16 Werte aus `code/.env` und das Kennwort des Pi gegen den Commit geprüft, kein Treffer.
- **Stand 17:00, fertig und auf dem Pi** (Einzelheiten in `setup.md` 5.16): Pi vorher Last 0,0, 12 GiB RAM frei,
  45,8 °C; Images als `:vorher` gesichert; Pull von `d8c4e69` auf `5e334d3`, Klon sauber; Bau `backend` 23 s,
  `frontend` 7 s; Start 17,3 s, kein ERROR, kein WARN; alle 5 Container laufen. `GET`/`PUT`/`DELETE
  /api/admin/gallery-share` ohne Anmeldung 401. Von außen: neues Bundle `index-D17nU8za.js` mit den neuen Texten.
  **Der echte Freigabelink zeigt im Firefox die Galerie mit 10 Kacheln, kein Fehler** (vorher leere Seite).
  Hilfsdateien auf dem Pi gelöscht.
- NICHT gesehen auf dem Pi: Admin-Reiter (Ändern, Löschen, QR-Code), braucht die Anmeldung. Der Nutzer testet.
- Lokal nicht committet: dieses Protokoll, `setup.md` (privat), `Vollidiot/` (Regeln).

## 2026-11-21 16:28 – Weiße Seite beim Freigabelink; Admin-Reiter „Freigaben“: bearbeiten, löschen, QR-Code

- Ansage (gekürzt, wörtlich): „ich will im admin freigabemodul auch die freigabe bearbeiten können […] also löschen
  oder eben bearbeiten, limits ändern oder sonstiges! zusätzlich will ich dann einen qr code als popup bekommen können,
  dass freunde sich den freigabelink speichern können […] gerade habe ich aber auch dea problem, dass ich, wenn ich auf
  den einzigen freigabelink in der datenbank klicke, es zunächst was läd und dann aber nur eine weisse sweite kommt,
  bitte prüfe das und sieh es dir genau an“.
- Plan: 1. Zuerst der Fehler (weiße Seite): Besucherseite `/share/galerie/<token>` mit dem einen echten Link im
  Firefox (headless, Marionette) öffnen, Konsole und Antworten der API ansehen, Ursache im Code suchen, beheben.
  2. Admin-Reiter „Freigaben“: Bearbeiten in der Zeile (Mini-Popup wie jede Tabelle) und Löschen; dazu die
  Admin-Endpunkte. 3. QR-Code des Links als Popup (global, auch in der Box der eigenen Galerie). 4. Doku
  (`entities/GalleryShare.md`, Konzept) nachziehen.
- Stand 16:33, Schritt 1 (weiße Seite) **Ursache belegt und behoben, noch nicht auf dem Pi**:
  - Nachgestellt mit der einen echten Freigabe (id 15, „Für alle“, Galerie 5 „test 1“, 10 Bilder) im Firefox ohne
    Fenster gegen die Seite zu Hause: 4 s Ladeanzeige, ab Sekunde 5 ist `#root` leer. Fehler des Browsers: React 310
    („Rendered more hooks than during the previous render“) aus `index-Be0ndiTE.js`.
  - Ursache: `gallery/GalleryShareVisitorPage.tsx`, der `useCallback` für `loadSharedFileCommentThread` (gestern mit
    den Kommentaren eingebaut) stand HINTER dem vorzeitigen `return` der Ladeanzeige. Erster Durchlauf ohne ihn, der
    zweite (Galerie da) mit ihm: React bricht die ganze Seite ab. Die API war in Ordnung (200).
  - Behoben: Der Hook steht jetzt vor dem `return`. Alle `.ts`/`.tsx` nach demselben Muster durchsucht: sonst kein
    Treffer. `npm run build` ohne Fehler; den gebauten Stand lokal ausgeliefert (API von zu Hause) und angesehen:
    Titel „test 1“, 10 Kacheln, am Desktop (1300 px) und am Handy (400 px).
- Stand 16:36, Schritt 2 Backend gebaut (`./mvnw -q -DskipTests clean compile` rc=0, noch nicht gegen die Pi-DB):
  - `GalleryShareRepository.changeLabelAndLimits` (gezielte Anweisung, fasst die Zähler nicht an),
    `GalleryShareService.changeGalleryShare` und `deleteGalleryShare` (beide `@PreAuthorize ADMIN`; privater Kern
    `doGetGalleryShare`; `requireValidLimits` mit `expiresAtNewlySet`: ein unveränderter, vergangener Ablauf darf
    bleiben), neu `dto/GalleryShareChangeRequest`, `GalleryShareAdminController`: `PUT` und `DELETE
    /api/admin/gallery-share`.
- Nachricht 16:38 dazwischen: „Bau den QR-Code auch gefälligst so, dass ich ihn für alle anderen Links auch benutzen
  kann. Du tendierst ja zu Einzelscheiße.“ So gebaut: nichts am QR-Code hängt an der Galerie.
- Stand 16:41, Schritt 3 Frontend gebaut (`npm run build` ohne Fehler):
  - Global neu: `components/QrCode` (zeichnet jeden Wert; der QR-Code der Authenticator-App nutzt ihn jetzt,
    `auth/totp/TotpQrCode.tsx` gelöscht, Klassen `.qr-code`/`.qr-code-area` in `base.css`), `components/QrCodeButton`
    (Knopf samt Popup, Klasse `control-button-qr` im Theme), `components/EditTextPopup`. `CopyableLink` hat die Angabe
    `qrCode`: Damit steht der QR-Knopf neben „kopieren“, an jedem Link nutzbar.
  - Galerie-Paket neu: `galleryShareDurationInput.ts`, `GalleryShareDurationFields.tsx` (Eingaben der Laufzeit, beim
    Anlegen und Ändern dieselben), `EditGalleryShareDurationPopup.tsx`. Geändert: `galleryShareColumns.tsx` (Angabe
    `editing`: Bezeichnung und „Gilt“ anklickbar; QR-Code am Link in beiden Listen), `NewGallerySharePopup.tsx`
    (Schritt 2 über den gemeinsamen Baustein, am Ende der Link mit QR-Code), `useGalleryShare.ts`
    (`changeGalleryShare`, `deleteGalleryShare`), `GalleryShare.ts` (`GalleryShareChange`), `galleryShareTexts.ts`,
    `admin/galleryshare/GalleryShareTab.tsx` (Popups für Bezeichnung und Laufzeit, Mülleimer mit Sicherheitsabfrage).
- Geprüft (16:42 bis 16:48; Uhrzeiten dieses Eintrags nach den Zeitstempeln der Dateien):
  - Oberfläche im Firefox ohne Fenster mit einem nachgestellten Backend (Skript im Scratchpad: liefert `dist` aus,
    beantwortet `/api` aus dem Speicher, drei Beispiel-Freigaben; keine echten Daten): Admin-Reiter lädt; QR-Popup
    („QR-Code von „für Oma““, Hinweis, Adresse); Bezeichnung „für Oma“ → „für Oma und Opa“; Laufzeit „dauerhaft“ →
    ohne Zahl die Meldung „Bitte gib eine ganze Zahl ab 1 ein“, mit 500 → „für 500 Aufrufe“; ein Zeitpunkt ist
    vorbelegt und geht unverändert genau so zurück (`2026-12-31T22:59:00Z`); Löschen nach der Sicherheitsabfrage, die
    Zeile ist weg; am Handy (400 px) dasselbe Popup. Reiter „Freigabe“ der eigenen Galerie: drei QR-Knöpfe, nichts
    anklickbar zum Ändern; „neue Freigabe“ bis zum Link durchgeklickt (Fehlermeldungen ohne Zeitpunkt und in der
    Vergangenheit, dann 30.06.2027 18:00), QR-Code im letzten Schritt. Kein Fehler in der Seite.
  - QR-Bild gegengelesen: Die 41 × 41 Module des Bilds aus dem Popup sind genau der QR-Code des Links der Zeile
    (0 Abweichungen; Gegenprobe mit einem anderen Link: 244).
  - Backend über den Tunnel (direkt, Port 6969): `Gebiter9kApplicationTests` grün (Start 24,6 s, kein ERROR, kein
    WARN) und ein Wegwerf-Test `GalleryShareChangeThrowawayTest` (gelöscht) an der echten Freigabe 15 in einer
    Transaktion, die zurückrollt: ohne ADMIN abgelehnt (Ändern und Löschen); auf 500 Aufrufe, auf einen Zeitpunkt,
    wieder dauerhaft; derselbe Zeitpunkt noch einmal geht, ein neuer in der Vergangenheit nicht, beide Grenzen nicht,
    leere Bezeichnung nicht, 0 Aufrufe nicht; unbekannte id → „gibt es nicht“; Token und beide Zähler unverändert.
    Danach in der Pi-DB gegengelesen: `15 | Galerie 5 | Für alle | dauerhaft | 2 Aufrufe | 10 Bilder`, wie vorher.
    Tunnel geschlossen.
  - NICHT geprüft: das Löschen durch den Admin gegen den echten Solr (derselbe Kern wie das Löschen des Besitzers, am
    2026-11-20 getestet; die eine echte Freigabe lösche ich nicht zur Probe). Der QR-Code der Authenticator-App
    (derselbe Baustein, im Profil nur mit Anmeldung zu sehen).
- Doku nachgezogen: `entities/GalleryShare.md` (DTO, zwei Endpunkte, Methoden, neue Dateien), `entities/Gallery.md`
  (zwei Endpunkte), `konzept-galerie-freigabe.md` (Entscheidungen 18 und 19, 4.5, 4.7, Abschnitt 9). Regeln:
  `Vollidiot/gallery-share-key-link.md`, `frontend-structure.md`, `rechner-debian-laptop.md`, `MEMORY.md`.
- **Stand 16:51: fertig, lokal, NICHT committet, NICHT auf dem Pi.** Die weiße Seite beim Freigabelink besteht auf dem
  Pi, bis der Stand dort ist. Als Nächstes: Commit und Push durch den Nutzer, dann `git pull` und Bau auf dem Pi
  (erst `backend`, dann `frontend`; keine Änderung an der Datenbank nötig), danach den echten Link ansehen.
- Aufgefallen, dem Nutzer als EINE Frage vorgelegt: In der Spalte „Link“ bricht die Adresse mit ihren 64 Zeichen Token
  über etwa 15 Zeilen um (jede Zeile der Tabelle rund 330 px hoch, am Handy rutschen die Knöpfe aus dem Bild).

## 2026-11-20 21:50 – Push des Nutzers auf den Pi bringen (pull, bauen, prüfen)

- Ansage: „ja ist gepusht mach weiter“.
- Geprüft: lokal = `origin/main` = `d8c4e69` („pray beacoup3“, 109 Dateien: alles von heute Abend), Arbeitsverzeichnis
  sauber.
- Plan (Regel: Code nur über Git, niemand kommt an den Pi): 1. Geänderte Dateien auf Zugangsdaten prüfen. 2. Weil eine
  neue Entity (`FileComment`) und ein neuer YAML-Wert dabei sind: vor dem Bau den Kontextstart testen
  (`Gebiter9kApplicationTests` über den Tunnel; legt dabei die Tabelle `file_comment` in der Pi-DB an). 3. Auf dem Pi:
  Zustand ansehen, laufende Images als `:vorher` sichern, `git pull --ff-only`, erst `backend`, dann `frontend` bauen,
  erst danach starten. 4. Prüfen: Log, neue Endpunkte, Bundle, Tabelle.
- Zugangsdaten: 21 Werte aus `code/.env` gegen den Commit geprüft, kein Kennwort und kein Schlüssel darin (ein Treffer
  ist nur `POSTGRES_USER`, der wie das Projekt heißt).
- Kontextstart-Test über den Tunnel (direkt über Port 6969 geöffnet): grün, 26,5 s, kein ERROR, kein WARN.
- Stand 21:56, **fertig und auf dem Pi** (Einzelheiten in `setup.md` 5.16):
  - Pi vorher: Last 0,0, 12 GiB RAM frei, 44 °C. Pull von `179c751` auf `d8c4e69`, Klon sauber.
  - Bau `backend` 23 s, `frontend` 7 s; Backend gestartet in 17,0 s, kein ERROR, kein WARN. Alle 5 Container laufen.
  - Tabelle `file_comment` steht in der Pi-DB (5 Spalten, 0 Zeilen).
  - Besucherweg mit der einen echten Freigabe geprüft (zählt nicht als Aufruf): Standardansicht 200 mit 10 Bildern und
    dem Feld `commentCountsByFileDocumentId`, Kommentare des ersten Bildes 200 (leer), unbekannter Token 404.
  - Von außen: Startseite 200, im Bundle `index-Be0ndiTE.js` und im CSS stehen die neuen Texte, Pfade und Klassen.
  - Die Tags `:vorher` zeigen jetzt auf die Images von 18:02. Hilfsdateien auf dem Pi gelöscht, Tunnel geschlossen.
- NICHT gesehen: alles mit Anmeldung (2FA). Der Nutzer testet: Header und Galerien-Liste auf dem Handy, Sprechblase
  und Kommentieren (großes Bild, Seite einer Datei), Besucherseite, Admin-Reiter „Freigaben“, Gästebuch, Füße der Tabs.
- Lokal nicht committet: dieses Protokoll, `setup.md` (privat), `entities/FileComment.md` (Abschnitt „Getestet“).

## 2026-11-20 21:24 – Bauen: Header mobil, Galerien mobil als Tabelle, Kommentare an Bildern, Fuß-Baustein

- Ansage: „ja baue alle punkte so“ (Antwort auf die vier Fragen von 21:20).
- Uhrzeiten in diesem und im vorigen Eintrag nach der Systemuhr berichtigt (ich hatte sie zuerst geschätzt).
- Zu Frage 2 (Tabelle nur mobil oder überall) sagt das „so“ nichts Eigenes; es gilt seine Ansage von 21:08 („ich rede
  jetzt nur von der mobilen Ansicht“): mobil Tabelle, am Desktop bleiben die Kacheln. Nicht noch einmal fragen.
- Plan: 1. Header mobil (`OnlineUsersCount` nur Punkt und Zahl, Position als Medaille über `AccessRoleCollectionBadge`
  mit neuem Schalter). 2. Globaler Baustein für den Fuß „Fehler / lädt / Anzahl“, alle Tabs umstellen. 3. Galerien
  mobil über die zentrale `Table`; Backend: letztes Bild und Freigaben je Galerie. 4. Kommentare an Bildern: Entity
  `FileComment`, Endpunkte, Kommentar-Bausteine des Gästebuchs nach `components/`, Sprechblase neben den Smileys,
  Bereich am großen Bild und auf der Seite der Datei, Besucherseite lesend. 5. Je Schritt bauen, Doku nachziehen.
- Stand 21:27, Schritt 1 Header gebaut (`npm run build` ohne Fehler, nicht in der Oberfläche gesehen):
  `layout/OnlineUsersCount.tsx` (mobil nur Punkt und Zahl), `auth/access/AccessRoleCollectionBadge.tsx` (neuer Schalter
  `compact`: Medaillon, ohne Symbol zwei Buchstaben), `layout/OwnAccessRoleCollection.tsx` (mobil das Medaillon, im
  Popup weiter die Pille), `styles/base.css` (Maß des Medaillons im Header, engerer Abstand unter 768 px).
- Stand 21:31, Schritt 2 Fuß-Baustein gebaut (`npm run build` ohne Fehler): neu `components/LoadStatus.tsx` und
  `api/getFirstErrorDetail.ts`. Umgestellt 16 Stellen: Achievement-, ShopCategory-, PointActivity-, AccessRole-, Users-,
  FileClass-, Rank-, SolrCoreFields-, AccessRoleCollection-, GalleryShare-, FileExtension- (zwei Füße) und
  FileDocumentListTab (Fuß mit Blättern), dazu die Meldung über den vier Matrizen. Vom alten Muster ist nichts übrig.
- Stand 21:37, Schritt 3 Galerien mobil gebaut (Backend `clean compile` rc=0, `npm run build` ohne Fehler, nicht in
  der Oberfläche gesehen, nicht gegen Solr getestet):
  - Backend: `FileDocumentResolveService.resolveLastUploadedAtOfGallery`; `GalleryForClient.lastUploadedAt`;
    `GalleryService.resolveOwnGalleryIds`; `GalleryShareRepository.findByGalleryIdInOrderByIdAsc`;
    `GalleryShareService.getAllOwnGalleryShare`; `GalleryShareController`: `GET /api/gallery-share`.
  - Frontend neu: `components/InfoHint.tsx` (das „i“ mit Hoverlay, global; die Startseite nutzt es jetzt auch, die
    Klasse `.tile-corner-hint` heißt `.info-hint`), `gallery/galleryColumns.tsx`. Geändert: `gallery/GalleryListTab.tsx`
    (mobil die zentrale `Table`, am Desktop weiter `GalleryTile`; Fuß mit Anzahl über `LoadStatus`), `Gallery.ts`,
    `useGalleryShare.ts` (`getAllOwnGalleryShare`), `galleryTexts.ts`, `base.css` (`.gallery-table-title*`).
- Stand 21:47, Schritt 4 Kommentare an Bildern gebaut (Backend `clean compile` rc=0, `npm run build` ohne Fehler):
  - Backend neu: `file/model/FileComment` (Tabelle `file_comment`, legt Hibernate beim nächsten Start auf dem Pi an),
    `file/repository/FileCommentRepository`, `file/service/FileCommentService`, `file/controller/FileCommentController`
    (`POST`, `GET /{id}`, `GET /count/{id}`, `DELETE` unter `/api/file-comment`), DTOs `FileCommentCount`,
    `FileCommentDeleteRequest`, `FileCommentForClient`, `FileCommentThread`, `NewFileComment`; YAML
    `gebiter.file.comment-text-max-length: 2000`, `FileConfig.commentTextMaxLength`.
  - Backend geändert: `GalleryShareVisitorService` (`resolveSharedGallery` mit der Zahl der Kommentare je Bild, neu
    `getSharedFileCommentThread`), `SharedGalleryForClient.commentCountsByFileDocumentId`,
    `GalleryShareShareController`: `GET /api/share/token/{shareToken}/comment/{fileDocumentId}`.
  - Frontend, Bausteine aus dem Gästebuch nach `components/` gezogen: `AuthorHead` (vorher `GuestbookHead`),
    `CommentItem` (neu, `GuestbookCommentItem` nutzt ihn), `RichTextForm` (vorher `GuestbookTextForm`),
    `ConfirmDeleteButton` (vorher `GuestbookDeleteButton`); CSS-Klassen umbenannt (`author-head*`, `comment-thread`,
    `comment-item*`, `rich-text-form`). Das Gästebuch nutzt jetzt diese Bausteine; sein Aussehen sollte gleich sein,
    gesehen habe ich es nicht.
  - Frontend neu: `file/FileComment.ts`, `file/useFileComment.ts`, `file/comment/FileCommentBubble.tsx`,
    `FileCommentSection.tsx`, `fileCommentTexts.ts`. Eingehängt in `gallery/GalleryImageTile.tsx` (Sprechblase neben
    den Smileys), `GalleryImageViewerPopup.tsx` (Verlauf neben dem Bild), `GalleryPage.tsx`,
    `GalleryShareVisitorPage.tsx` (nur lesen, „Zum Kommentieren anmelden“), `file/document/FileDocumentDetailPage.tsx`.
  - Geprüft mit einem Wegwerf-Test `RepositoryQueriesThrowawayTest` (gelöscht): Die JPA-Schicht baut sich ohne
    Datenbankverbindung auf, also stimmen die Entities und alle Abfragen der Repositories (auch die neuen).
  - Von mir entschieden: Besucher bekommen die Zahl je Bild mit der Seite (eine Abfrage) statt je Kachel; löschen dürfen
    Autor des Kommentars und Autor der Datei, ein Admin-Endpunkt fehlt noch; keine Punkte fürs Kommentieren.
- Doku nachgezogen: neu `entities/FileComment.md`; `entities/README.md`, `Gallery.md`, `GalleryShare.md`,
  `Guestbook.md`, `GuestbookComment.md`, `Users.md`, `konzept-galerie-freigabe.md` (Abschnitt 7 gebaut, Adresse
  `…/comment/{fileId}`), `konzept-galerie.md` (neuer Abschnitt 9), `konzept-gaestebuch.md`, `konzept-navigation.md`.
- NICHT getestet: nichts davon gegen die Pi-DB und den Solr, nichts in der Oberfläche (der Tunnel ist zu, die Anmeldung
  braucht 2FA). Der Nutzer sieht an: Header auf dem Handy; Galerien-Liste auf dem Handy; Sprechblase an einer Bildkachel,
  Kommentieren am großen Bild und auf der Seite einer Datei; die Besucherseite einer Freigabe; das Gästebuch (soll
  aussehen wie vorher); die Füße der Admin-Tabs.
- Lokal nicht committet (im Index stehen nur die drei Umbenennungen der Gästebuch-Bausteine). Als Nächstes: sein Push,
  dann `git pull` und Bau auf dem Pi.

## 2026-11-20 21:08 – Sitzung merken, mobile Ansicht (Header, Galerien), eigenen Code prüfen, Kommentare an Bildern

- Ansage (gekürzt, wörtlich): 1. „warum kann ich verdammt nochmal nicht den VS Code hier den aktuellen Zustand […]
  abspeichern in unserem Projekt? Ich habe da extra einen Workspace angelegt. […] Jedes Mal, wenn ich einen Laptop neu
  starte, kann ich mit einem neuen Chatverlauf mit dir beginnen. Und du […] weiß nichts mehr.“ 2. Mobile Ansicht:
  „Online 1“ und die Gruppe (eigene ARC) im Header kompakter, „weil der Platz nicht ausreicht“; „Bevor du da aber
  irgendwas lospusht, bitte davor einen Ansatz vorschlagen und eine Skizze im Chat.“ 3. Mobil die Galerien nicht als
  Kachel wie ein Bild, sondern „mehr in einem Tabellendesign“: Überschrift, Beschreibung als Hoverlay, wie viele
  Bilder, wann das letzte, wann erstellt, wer Zugriff hat bzw. welche Freigaben laufen; „kannst du auch einen neuen
  Vorschlag machen“. 4. „Du machst hier […] schon wieder lauter Gallery-Komponenten […] Du sollst solid arbeiten. […]
  Tabellen sind allgemeingültige Komponenten. Entweder […] recyceln […] oder wir bauen eine neue […] globale
  Komponenten“; „die ganze Gülle, die du gerade hier zusammengepfuscht hast, nochmal überprüfen“. 5. „Die Kommentare
  möchte ich auch noch drin haben […] Da sollst du einen vernünftigen Vorschlag machen. Also ich hätte irgendwie so
  eine Sprechblase neben die Smileys“.
- Zur Frage von 21:05 (Lücke beim Upload während des Anlegens einer Freigabe) kam keine Antwort: bleibt liegen, nicht
  noch einmal fragen.
- Plan: 1. Nachsehen, warum eine neue Sitzung hier ohne Regeln beginnt (Einstellungen von Claude Code im Workspace,
  Speicherort `Vollidiot`), Ursache nennen, beheben oder ihm die Zeilen zum Einfügen geben. 2. Den Code von heute Abend
  (Admin-Reiter „Freigaben“) gegen die Regeln prüfen: Was davon ist allgemeingültig und gehört nach `components/`?
  Umbauen, bauen. 3. Für Header mobil, Galerieliste mobil und Kommentare an Bildern nur lesen und je einen Ansatz mit
  Skizze im Chat vorlegen; gebaut wird davon nichts vor seinem Ja.
- Nachricht 21:10 dazu: Die Lücke beim Upload ist ihm „komplett egal“, kein Code dafür („Sorg du lieber mal, dass die
  ganze Codestruktur vernünftig aussieht“). Eingetragen als entschieden: `Vollidiot/decided-leave-as-is.md`,
  `gallery-share-key-link.md`, Konzept 4.4 und 8.
- Stand 21:12, Punkt 1 (Sitzung): Ursache gefunden. Auf dem Laptop gab es keine Einstellung von Claude Code, die auf
  `Vollidiot` zeigt (kein `.claude/` im geöffneten Ordner `fullstackprojekt`, auch keins im Projekt); jede neue Sitzung
  nahm den leeren Standard-Ordner und kannte keine Regel. Behoben: `fullstackprojekt/.claude/settings.local.json` mit
  `autoMemoryDirectory` = `…/gebieter9k/Vollidiot` (liegt außerhalb des Git-Repos). Wirkt ab der nächsten Sitzung,
  hier nicht prüfbar. Die Chatverläufe selbst liegen auf dem Laptop (5 Sitzungen zu diesem Ordner) und lassen sich in
  der Erweiterung über den Verlauf wieder öffnen; in den Projektordner lassen sie sich nicht legen.
- Stand 21:17, Punkt 2 (eigener Code): geprüft und umgebaut (`npm run build` ohne Fehler, Backend unverändert rc=0).
  - Fund: Ich hatte drei kleine Galerie-Zellkomponenten angelegt (`GalleryShareLinkCell`, im Reiter
    `GalleryShareOwnerCell` und `GalleryShareGalleryCell`). Alle drei weg.
  - Neu und global: `components/CopyableLink.tsx` (Adresse zum Anklicken mit `CopyButton`). Nutzen jetzt: die Spalte
    „Link“ beider Listen (`galleryShareColumns.tsx`) und der letzte Schritt von `NewGallerySharePopup` (vorher ein
    Eingabefeld mit Kopierknopf, jetzt derselbe Baustein).
  - `admin/galleryshare/GalleryShareTab.tsx` besteht nur noch aus globalen Bausteinen (`ContentBox`, `Table`,
    `UsersGuidName`, `StatusMark`, `Link` mit Origin wie in `FileDocumentListTab`).
  - `galleryShareColumns.tsx`: keine Aufrufe mehr als Argumente (je Zelle erst die Freigabe in eine Variable).
  - Offen gelassen und ihm als eine Frage vorgelegt: Der Fuß „Fehler / Ladeanzeige / Anzahl“ steht in 16 Tabs von Hand.
- Stand 21:20, Punkt 3: gelesen `layout/AppHeader`, `OnlineUsersCount`, `OwnAccessRoleCollection`, `LookBadge`
  (Form `medal`), `gallery/GalleryListTab`, `GalleryTile`, `components/Table` (blendet unwichtige Spalten mobil aus,
  Tipp auf die Zeile zeigt alle), `guestbook/*`, `file/cheer/FileCheerBar`, `GalleryImageTile`. Drei Vorschläge mit
  Skizze im Chat vorgelegt, nichts davon gebaut. Wartet auf seine Antworten.
- Lokal nicht committet: alles von heute Abend.

## 2026-11-20 20:54 – Freigabe: neue Bilder einer freigegebenen Galerie; Admin-Modul „alle Freigaben“

- Ansage (gekürzt, wörtlich): „wenn ich eine Galerie schon freigegeben habe und dann noch Bilder hochlade, müssen wir
  sicherstellen, dass auch weitere Bilder, die in einer Galerie hochgeladen werden, dann auch freigegeben werden,
  solange diese Freigabe existiert. […] Und ich will auch nochmal eine allgemeine Freigabenübersicht haben. Wo wir dann
  ein Interface brauchen, um alle Freigaben anzuzeigen für einen Admin. Also rede ich jetzt von einem Admin-Modul.“
- Plan, in seiner Reihenfolge: 1. Prüfen, was der Code heute tut, wenn ein Bild in eine freigegebene Galerie kommt
  (`FileUploadService.uploadFileIntoGallery`, `GalleryShareService`; dazu jeder andere Weg, auf dem ein Bild in eine
  Galerie kommt oder sie verlässt). Lücken schließen. 2. Admin-Modul: `GalleryShareAdminController`
  (`/api/admin/gallery-share`), Service-Methode für alle Freigaben, Seite im Frontend nach dem Muster der vorhandenen
  Admin-Module. 3. Kompilieren, bauen, Doku (`GalleryShare.md`, `Gallery.md`, Konzept).
- BEFUND 21:00 zu Punkt 1 (nur gelesen, nichts geändert): Der Upload in eine freigegebene Galerie ist seit dem
  2026-11-19 gebaut: `FileUploadService.uploadFileIntoGallery` holt über `GalleryShareService.prepareGalleryShareUpload`
  die Hashes aller Freigaben der Galerie und schreibt sie ins neue Dokument, danach `fileCount` +1. Einen anderen Weg
  in eine Galerie gibt es nicht (`galleryIds` ist kein Feld „vom Client“, kein Verschieben, kein Wiederherstellen).
  LÜCKE: Die Freigaben werden gelesen, bevor die Bytes ankommen; eine Freigabe, die während eines laufenden Uploads
  angelegt wird, fehlt an den Dateien, die gerade unterwegs sind (höchstens 2 gleichzeitig). Steht im Konzept 4.4
  („Bekannte Lücke“). NICHT behoben: dem Nutzer als eine Frage vorgelegt (ja/nein), erst danach bauen.
- Stand 21:05, Punkt 2 gebaut (`./mvnw -q -o -DskipTests clean compile` rc=0, `npm run build` ohne Fehler):
  - Backend neu: `gallery/controller/GalleryShareAdminController` (`GET /api/admin/gallery-share`),
    `gallery/dto/GalleryShareForAdmin`; geändert: `GalleryShareService.getAllGalleryShare` (nur ADMIN),
    `GalleryService.resolveGalleriesForGalleryShares`, `GalleryShareRepository.findAllByOrderByIdDesc`, Javadoc in
    `GalleryShare` und `GalleryShareForClient` (den Token sieht auch der Admin).
  - Frontend neu: `admin/galleryshare/GalleryShareTab.tsx` und `gallerySharePaths.ts` (Reiter „Freigaben“ der
    Administration, `/admin/gallery-share`), `gallery/galleryShareColumns.tsx` (die Spalten einer Freigabe, jetzt für
    beide Listen), `gallery/GalleryShareLinkCell.tsx` (aus `GalleryShareBox` herausgezogen); geändert:
    `GalleryShareBox.tsx`, `GalleryShare.ts` (`GalleryShareForAdmin`), `useGalleryShare.ts` (`getAllGalleryShare`),
    `galleryShareTexts.ts`, `admin/Admin.tsx`, `App.tsx`.
  - Von mir entschieden, er kann es anders wollen: Reiter in der Administration (kein eigenes Modul mit Kachel); nur
    Ansicht (kein Löschen durch den Admin); der Admin sieht den Link jeder Freigabe; die neueste Freigabe oben.
  - Doku: `entities/GalleryShare.md`, `entities/Gallery.md`, `konzept-galerie-freigabe.md` (Entscheidungen 16 und 17,
    Abschnitt 4.4, neuer Abschnitt 9), `konzept-navigation.md` (Abschnitt 4).
- NICHT getestet: gegen die echten Daten (der Tunnel ist zu, geöffnet wird er nur auf Ansage) und in der Oberfläche
  (Anmeldung braucht 2FA). Geprüft ist nur: Backend kompiliert, Frontend baut mit Typprüfung.
- Lokal nicht committet. Als Nächstes: Antwort des Nutzers zur Lücke; nach seinem Push `git pull` und Bau auf dem Pi.

## 2026-11-20 18:06 – Frage: Sind alle Dokumentationen auf dem aktuellen Codestand?

- Ansage: „sind alle dokumentationen auf dem aktuellen codestand?“
- Plan (nur lesen, nichts am Projekt ändern, bis der Befund steht): 1. Das Doku-Werkzeug in einer KOPIE des Projekts
  im Scratchpad laufen lassen (im Projekt selbst überschreibt es von Hand Ergänztes, Vorfall vom 2026-11-19) und sein
  Ergebnis mit `docu/entities/` vergleichen. 2. Eigener Abgleich: jede Entity hat eine Doku, jedes Feld steht drin,
  jeder Endpunkt aus den Controllern steht in einer Doku und umgekehrt. 3. `solr-cores/FILE.md` gegen `solr_field` in
  der Pi-DB. 4. Rückverweise im Code („Doku: …“). 5. Die übrigen Dokus nach überholten Namen und Abläufen durchsuchen.
  Danach den Befund melden; was fehlt, ziehe ich nach.
- BEFUND 18:10: Nein, nicht alle.
  - Entity-Dokus: 41 Entities, 41 Dokus, kein Feld fehlt, kein dokumentierter Endpunkt ist überholt. Aber 58
    Abweichungen in 13 Dokus: Verwendungen und Methodennamen fehlten, die meisten aus dem Markt-Umbau vom 2026-11-11
    (`FileClass.md` allein 16), dazu von heute `resolveGalleryTags` in `Gallery.md`; ein überholter Name
    (`getAccessRolesWithAccessLevel` in `AccessRole.md`, heißt `getAccessRolesWithFileClassGrant`); in `Gallery.md`
    fehlten die fünf Endpunkte der Freigabe, die auch `Gallery` übertragen.
  - Endpunkte: 212 im Code. Nirgends beschrieben waren `GET` und `POST /api/admin/solr-sync` und
    `DELETE /api/share/session` (Logout).
  - `solr-cores/FILE.md`: alle 35 Felder stimmen mit `solr_field` in der Pi-DB überein (Typ, Platz, „Wer liest“,
    Suchgewicht), alle 19 Endpunkte der Datei-Controller stehen drin; es fehlte der neue `POST /api/gallery/tag/resolve`.
  - Rückverweise im Code: drei fehlten (`GalleryShareShareController` → `Gallery.md`, `ShopItemController` →
    `ShopOffer.md` und `UsersShopItem.md`, Typ `NewGalleryShare` in `GalleryShare.ts`).
  - Übrige Dokus: `neuer-rechner.md` (öffentlich) beschrieb den Bau auf dem Server noch per Archiv und `scp`.
    `konzept-galerie.md` Abschnitt 6 beschrieb die Oberfläche von 2026-11-09 ohne Hinweis auf Abschnitt 8. Was die
    Shop-Konzepte an Klassen und Endpunkten nennen, die es nicht gibt (Truhe, Handel, Saison, Admin-Controller), ist
    dort als Planung ausgewiesen, nicht überholt.
- NACHGEZOGEN 18:15 (nur Doku und drei Kommentare, kein Verhalten geändert; Backend kompiliert, Frontend baut):
  12 Entity-Dokus per Skript aus dem Ergebnis des Werkzeugs ergänzt (von Hand Geschriebenes bleibt), `ShopCategory.md`
  (DTO), `Users.md` (Logout), `solr-cores/FILE.md`, `solr-cores/README.md` (Abschnitt „Abgleich des Schemas“),
  `neuer-rechner.md`, `konzept-galerie.md`, die drei Rückverweise. Zweiter Abgleich: keine echte Abweichung mehr (6
  Meldungen sind Namen im Fließtext, die es an anderer Stelle im Code gibt); alle 212 Endpunkte stehen in einer Doku.
- Nicht maschinell prüfbar und nicht Satz für Satz gelesen: der Fließtext der 13 Konzepte.
- Lokal nicht committet: 17 Dokus und 3 Code-Dateien (nur Kommentare).

## 2026-11-20 18:02 – Push des Nutzers auf den Pi bringen (pull, bauen, prüfen)

- Ansage: „habe gepusht, mach du nun deinen job ;)“.
- Geprüft: lokal = `origin/main` = `179c751` („pray beacoup2“, 18:01, 30 Dateien: die Änderungen an der Galerie von
  17:05), Arbeitsverzeichnis sauber, kein Passwort und kein Schlüssel aus `code/.env` in den geänderten Dateien.
- Plan (Regel: Code nur über Git, niemand kommt an den Pi): Zustand ansehen, laufende Images als `:vorher` sichern,
  `git pull --ff-only`, erst `backend`, dann `frontend` bauen, erst danach starten, prüfen (Log, Endpunkte, Bundle).
- Stand 18:04, **fertig und auf dem Pi** (Einzelheiten in `setup.md` 5.16):
  - Pi vorher: Last 0,0, 13 GiB RAM frei, 45 °C. Pull von `c3299e8` auf `179c751`, Klon sauber.
  - Bau `backend` 23 s, `frontend` 8 s; beide Container neu angelegt, Backend gestartet in 17,3 s, kein ERROR, kein
    WARN. Alle 5 Container laufen.
  - Über nginx und von außen: Startseite 200; `POST /api/gallery/tag/resolve`, `…/file/resolve` und
    `/api/gallery-share/resolve` ohne Anmeldung 401 (die Endpunkte gibt es); unbekannter Token 404. Im Bundle
    `index-D1gPyc9K.js` stehen „neue Bilder“, „alle Bilder zeigen“, die Route `galleries/:galleryId/share` und der
    Pfad `/api/gallery/tag/resolve`; die Schalter stehen im CSS und im Theme.
  - Die Tags `:vorher` zeigen jetzt auf die Images von 16:13 (der Stand vor diesem Bau) und bleiben bis zum nächsten Bau.
  - Hilfsdateien auf dem Pi gelöscht. Der Tunnel ist offen. Lokal nicht committet: dieses Protokoll.
- NICHT gesehen: die Seiten mit Anmeldung (2FA). Der Nutzer testet: Galerie → Reiter „Freigabe“ → „neue Freigabe“ →
  Link kopieren → privates Fenster; Knopf „neue Bilder“; Hashtag-Schalter.
- Weiter offen: seine Antwort, ob die Schalter richtig herum sind (keiner an = alle Bilder).

## 2026-11-20 17:05 – Galerie: Upload hinter Knopf, Freigabe als eigener Reiter, Filter nach Hashtags

- Ansage (gekürzt, wörtlich): „in einer galerie will ich nicht immer den hässlichen upload angezeigt haben, das will ich
  mit dem new entity button ansteuern!!! auch will ich die freigabe als eigenen reiter haben und nich unter allen
  bildkacheln […] ich stelle mir auch vor, dass wir nach allen hashtags in einer galerie filtern können, also toggeln
  ob ich alle bilder mit dem jeweiligen hashtag angezeigt haben möchte oder nicht, kapierst du was ich meine? und ich
  will die freigabe haben und testen können“.
- Zur Frage von 16:50 (60-Sekunden-Grenzen anheben) kam keine Antwort: bleibt liegen, nicht noch einmal fragen.
- Plan, in seiner Reihenfolge: 1. Regeln lesen (`guided-creation-flow`, `upload-file-dropzone`, `ui-display-rules`,
  `navigation-origin-url-state`, `frontend-structure`, `css-base-and-theme`) und die Stellen (`GalleryPage`,
  `GalleryUploadBox`, Reiter im Subheader anderer Module, `NewEntityButton`). 2. Upload der Galerie hinter den
  `NewEntityButton` (Popup mit dem globalen `FileUploadForm`). 3. Galerie mit Reitern „Bilder“ und „Freigabe“, der
  Reiter steht in der Adresse. 4. Hashtags der Galerie als Schalter über den Kacheln (alle Hashtags der Galerie aus
  Solr, nicht nur die der Seite; die Auswahl in der Adresse). 5. Bauen, Doku. 6. Auf den Pi geht es erst nach dem Push
  des Nutzers (Regel: Code nur über Git); danach `git pull`, bauen, er testet die Freigabe.
- So verstanden (von mir, dem Nutzer zur Bestätigung genannt): Über den Kacheln steht jeder Hashtag der Galerie als
  Schalter mit der Zahl seiner Bilder. Kein Schalter an: alle Bilder. Schalter an: nur die Bilder mit diesem Hashtag;
  mehrere an: Bilder mit mindestens einem davon. Reiter: im Subheader des Profils, sobald eine Galerie offen ist
  („Bilder“, in der eigenen Galerie dazu „Freigabe“), wie alle Reiter als Route.
- Stand 17:11, Backend für den Filter gebaut (`./mvnw -q -o -DskipTests clean compile` rc=0, noch nicht gegen Solr
  getestet): `FileDocumentResolveService.resolveFileDocumentsOfGallery` mit `tags`, neu `resolveTagFileCountsOfGallery`
  (Facette), `createTagFilterQueryParams`, `createAnyOfReferencedFilterQuery` (jeder Tag in einem eigenen Parameter,
  weil ein Tag Komma und Hochkomma enthalten darf), `doResolveReadableFileDocuments` mit `referencedQueryParams`;
  `GalleryService.resolveGalleryFiles(galleryId, tags, page)`, neu `resolveGalleryTags`, `createFilterTags`;
  `GalleryController`: `POST /api/gallery/file/resolve` nimmt `tags`, neu `POST /api/gallery/tag/resolve`; DTOs
  `GalleryTagCount`, `GalleryTagResolveRequest`, `GalleryFileResolveRequest` mit `tags`; YAML
  `gebiter.gallery.tag-filter-max-tags: 200`.
- Stand 17:20, Filter gegen das echte Solr getestet (Wegwerf-Test `GalleryTagFilterThrowawayTest` über den Tunnel,
  gelöscht): Galerie 5 „test 1“ hat 10 Bilder und 6 Hashtags (`sky` 2, `ancient`, `beach`, `mountain`, `nature`,
  `water` je 1); je Hashtag liefert der Filter genau so viele Bilder, wie die Facette zählt, und jedes trägt ihn; zwei
  Hashtags zusammen 3 Bilder; ein Tag mit Komma, Hochkomma und Solr-Syntax 0 Bilder und kein Fehler; nur leere Tags wie
  ohne Filter. Mit nur dem Recht ADMIN kam die Liste der Hashtags leer: Das Feld `tags` liest das Recht `USER`
  (`solr_field` id 14), echte Sitzungen des Admins tragen es.
- VORFALL 17:16 bis 17:21: Für den Treffer-Fall hat der Test zwei Probe-Hashtags an drei Bilder von „test 1“
  geschrieben; mittendrin riss die Internetverbindung (Tunnel weg), das Aufräumen im `finally` lief ins Leere. Die
  Probe-Hashtags standen etwa 5 Minuten in je 2 Dokumenten. Bereinigt direkt auf dem Pi mit einem Skript gegen Solr
  (atomares `remove`, wie der `FileDocumentWriteService`), nachgeprüft: im Kern stehen wieder genau die 6 echten
  Hashtags. Lehre: keine Probe-Daten an echte Dokumente über den Tunnel vom Laptop (Regel in
  `Vollidiot/ask-before-heavy-tests.md`).
- Stand 17:28, Oberfläche gebaut (`npm run build` ohne Fehler, Backend `clean compile` rc=0):
  - Upload: `GalleryPage` zeigt in der eigenen Galerie rechts im Kopf den `NewEntityButton` „neue Bilder“; er öffnet
    `GalleryUploadPopup` (neu) mit `GalleryUploadBox` (dem globalen `FileUploadForm`). `FileUploadForm` meldet über das
    neue `onUploadingChange`, ob etwas hochlädt; das Popup fragt dann vor dem Schließen nach.
  - Reiter: `Profile.tsx` zeigt bei offener Galerie „Bilder“ und im eigenen Profil „Freigabe“; neue Route
    `galleries/:galleryId/share` (`App.tsx`) mit `GallerySharePage` (neu); `galleryPaths.ts`
    (`getGalleryShareTabPath`, `OPEN_GALLERY_PATH_PATTERN`); `GalleryShareBox` mit dem Titel der Galerie, nicht mehr
    unter den Kacheln und ohne das Ausblenden ohne Recht.
  - Hashtags: `GalleryTagFilter` (neu), `galleryTagUrlParam.ts` (neu, `?tags=sky+beach`), `useGallery`
    (`resolveGalleryFiles` mit `tags`, `resolveGalleryTags`), `Gallery.ts` (`GalleryTagCount`), `galleryTexts.ts`
    (neu); CSS: Lage in `base.css` (`.gallery-tag-*`), Rahmen des gewählten Schalters im Theme.
  - Angesehen: eine statische Vorschau der neuen Elemente mit dem gebauten CSS und dem Theme (firefox-esr ohne
    Fenster): Reiter, Plus-Knopf, Schalter ohne Wahl und mit Wahl. NICHT gesehen: die echte Seite mit Anmeldung.
  - Doku: `konzept-galerie.md` Abschnitt 8, `konzept-galerie-freigabe.md` 4.7, `konzept-navigation.md` Abschnitt 4,
    `entities/Gallery.md` und `entities/GalleryShare.md` von Hand.
- Nicht auf dem Pi: Der Code kommt nur über Git dorthin. WARTET auf den Push des Nutzers, danach `git pull` und Bau.

## 2026-11-20 16:50 – Langsames Internet unterwegs: wo kann etwas in ein Zeitlimit laufen?

- Ansage: „ich habe hier echt mistig langsames internet, prüfe mal bitte, dass da so schnell nichts timeoutet, bzw, sag
  mir wo die kritischen stellen sind“.
- Plan (nur lesen und messen, nichts ändern): 1. Leitung messen (Laufzeit, Durchsatz hoch und runter, kleine Mengen).
  2. Zeitlimits auf dem Weg lesen: nginx auf dem Pi (`default.conf`), Backend (`application.yaml`: Tomcat, Upload,
  Token, Anmeldeschein, Freigabe), Frontend (Anfragen, Upload, Abfragen im Takt). 3. Je Stelle ausrechnen, ab wann sie
  bei dieser Leitung reißt, und dem Nutzer die kritischen nennen.
- Stand 17:00, fertig, nichts geändert:
  - Gemessen (je 1 MB, eine Messung): hoch 121 KB/s, runter 216 KB/s, Verbindungsaufbau 0,21 bis 0,35 s, eine
    https-Anfrage 0,65 bis 1,1 s.
  - Hält auch langsam: Das Frontend setzt nirgends ein Zeitlimit für Anfragen (`ApiClient`: `fetch` und
    `XMLHttpRequest` ohne Timeout). nginx: `proxy_read_timeout` und `proxy_send_timeout` 1 h, ungepuffert in beide
    Richtungen. Kein Limit für die Dauer eines Uploads. 2FA-Anmeldung 10 min. JWT 31 min, geprüft nur am Anfang einer
    Anfrage; Erneuerung nach 15 min, bei Netzfehler neuer Versuch alle 30 s. Die Abfrage der Auswertung (alle 3 s)
    überlappt nicht (`isPollingRef`).
  - KRITISCH 1, Aussetzer: Fließt 60 s lang kein Byte, trennt nginx (`client_body_timeout` und `send_timeout`, beide
    nicht gesetzt, also Standard 60 s; mit `nginx -T` im Container geprüft) bzw. Tomcat (kein `server.tomcat.*`
    gesetzt, Standard 60 s). Ein Upload ist EINE Anfrage je Datei, ohne Fortsetzen und ohne automatischen neuen
    Versuch (Zeile wird FAILED, derselbe Knopf lädt von vorn).
  - KRITISCH 2, Menge: Bilder der Galerie „test 1“ im Schnitt 32 MB = 4,5 min je Bild; 1 GB = 2,4 h; 100 GB = rund
    10 Tage.
  - KRITISCH 3, Sitzung: Geht die Antwort auf eine Erneuerung verloren, schickt das Frontend nach 30 s den alten
    Refresh-Token; `UsersRefreshTokenService` wertet „schon verbraucht“ als Diebstahl und löscht ALLE Sitzungen des
    Users. Danach neu anmelden mit 2FA, laufende Uploads brechen ab (die Upload-Seite wird abgebaut). Selten (das
    Fenster ist etwa eine Sekunde je Viertelstunde), aber mit großer Wirkung.
  - KRITISCH 4, Freigabe mit begrenzten Aufrufen: Jede Anfrage nach einem Bild zählt, auch ein Byte-Bereich; setzt
    der Browser eines Besuchers nach einem Aussetzer neu an, zählt dasselbe Bild mehrfach.
  - Nur langsam: nginx liefert ohne Komprimierung (`gzip` aus): JS und CSS 1,5 MB statt rund 0,4 MB; kein
    `Cache-Control`. Kachelseiten tragen die Vorschaubilder als Base64 im JSON.
  - Nicht geprüft: ein Upload über mehr als eine Stunde (kein großer Test ohne Rückfrage).
- OFFEN, den Nutzer gefragt: die 60-Sekunden-Grenzen für Upload und Download anheben?

## 2026-11-20 16:44 – Auf dem Pi pullen und bauen, Stand melden

- Ansage: „du kommst doch auf den pi bitte pulle und builde und teile mir dann den aktuellen stand mit“.
- Vorgefunden: GitHub steht weiter auf `c3299e8` (16:21), seitdem ist nichts Neues gepusht; der Pi steht schon auf
  diesem Commit und ist damit gebaut (16:34). Tunnel steht.
- Plan: wie um 16:34 nach der Regel (Zustand ansehen, laufende Images als `:vorher` sichern, `git pull --ff-only`,
  erst `backend`, dann `frontend` bauen, dann starten, prüfen), danach den Stand berichten.
- Stand 16:45, fertig:
  - Pi vorher: Last 0,0, 13 GiB RAM frei, 787 GB Platte frei, 44 °C.
  - `git pull --ff-only`: „Already up to date“, der Pi steht auf `c3299e8`, Klon sauber (0 abweichende Dateien).
  - Bau `backend` (10 Schritte aus dem Cache), dann `frontend` (6 aus dem Cache), zusammen 3 s. Start: kein Container
    neu angelegt, beide liefen durch; sie laufen mit dem Inhalt des frisch gebauten Images.
  - Danach: alle 5 Container laufen (Backend und Frontend seit 16:13, die anderen seit 9 Tagen), Backend ohne ERROR
    und ohne WARN. Über nginx: Startseite 200, Freigaben ohne Anmeldung 401, unbekannter Token 404; im Bundle
    `index-c4nAG9SA.js` stehen die Spalte „Link“ und der neue Hinweis, der alte Text nicht mehr. Von außen dasselbe.
  - Pi-DB: 2 User, 2 Galerien (5 „test 1“, 6 „Bla“), 0 Freigaben. Neu vorgefunden: Das Recht `FREIGABE` gibt es jetzt
    in `access_role` (der Nutzer hat es angelegt).
  - Hilfsdateien in `/tmp` gelöscht; die Tags `:vorher` zeigen auf die laufenden Images und bleiben bis zum nächsten Bau.
  - Lokal nicht committet und damit nicht auf dem Pi: nur dieses Protokoll (Einträge ab 16:19, bereinigter Eintrag vom
    2026-11-11).

## 2026-11-20 16:29 – Push des Nutzers prüfen, dann auf dem Pi pullen und bauen

- Ansage: „in git gepusht habe ich gerade. den lokalen codestand, du kannst das nochmal prüfen und dann auf dem pi
  pullen UND builden, bedenke aber, dass falls der pi crasht oder sonst irgendwie hängt wir keine möglichkeit haben
  physisch zu restarten! wir haben nur den ssh zugang und dann ebend das https mapping“.
- Plan: 1. Push prüfen (lokal gegen `origin/main`, Inhalt des Commits). 2. Pi ansehen, nur lesen: Git vorhanden?,
  Ordner und Besitzer, Last, RAM, Platte, Temperatur, Watchdog, Neustart-Regeln der Container. 3. `/gebiter9k` auf dem
  Pi zum Klon machen, ohne eine Datei anzufassen (Index auf `origin/main`, dann vergleichen). 4. Bauen: erst bauen,
  dann starten, nacheinander, mit Sicherung der Images; nichts an SSH, Netz, Docker-Dienst oder Paketen ändern, kein
  Neustart des Pi. 5. Prüfen, Doku und Regeln nachziehen (der Bau lief bisher über tar und scp).
- Stand 16:30, Schritt 1: Der Push ist da, lokal = `origin/main` = `c3299e8` („pray beacoup“, 16:21, 54 Dateien). Der
  Code darin ist der Stand, der seit 16:13 auf dem Pi läuft (lokal seither nur dieses Protokoll geändert). Keine
  `.env`, keine `setup.md`, kein Schlüssel im Stand.
  FUND: Der Commit enthält dieses Protokoll noch mit der Adresse von zu Hause (dreimal) und dem SSH-Port (Eintrag vom
  2026-11-11 23:55); die Bereinigung von 16:20 kam nach dem Commit. Dem Nutzer gemeldet, Frage folgt.
- Stand 16:36, **Schritte 2 bis 5 fertig** (Einzelheiten in `setup.md` 5.16):
  - Der Tunnel war nach der Pause weg (Steuer-Socket fehlte, der Pi lief normal); neu geöffnet, direkt, diesmal ohne
    Bindeadresse (IPv4 und IPv6).
  - Pi vorher: Last 0,0, 12 GiB RAM frei, 787 GB Platte frei, 44 °C; Git ist dort schon installiert.
  - `/gebiter9k` auf dem Pi ist jetzt ein Klon auf `c3299e8` (`git init`, `fetch`, `reset --mixed`: keine Datei
    angefasst). Vergleich: keine geänderte Datei; 64 fehlende (`docu/`, `.gitignore`, `code/.gitignore`,
    `code/.env.example`) mit `git restore .` geholt. `.env` des Pi unverändert.
  - Pull „Already up to date“; Bau `backend`, dann `frontend` in 3 s aus dem Cache; `up -d --wait`: kein Neustart,
    keine Unterbrechung. Frisch gebautes Image und laufender Container haben je dieselben Schichten und dieselbe
    Konfiguration. Von außen: Startseite 200, Freigaben ohne Anmeldung 401, unbekannter Token 404.
  - Bleibt auf dem Pi: die Tags `:vorher` an beiden Images (hängen an den laufenden Containern, nur mit Zwang
    löschbar, kosten keinen Platz; der nächste Bau setzt sie neu). Hilfsdateien in `/tmp` gelöscht.
  - Rückhalt bei einem Hänger: Watchdog von systemd (60 s), Docker startet beim Booten, alle Container
    `unless-stopped`.
  - Doku und Regeln: `setup.md` 5.16 (neuer Weg über Git), `Vollidiot/github-repo.md`, `pi-access-self.md`,
    `rechner-debian-laptop.md`, `MEMORY.md`.
  - Der Tunnel ist OFFEN. Lokal nicht committet: nur dieses Protokoll (bereinigt, mit den Einträgen ab 16:19).
- OFFEN, den Nutzer gefragt: 1. Adresse und Port aus der Historie nehmen (Commit umschreiben, er pusht mit Zwang)?
  2. Gilt ab jetzt: auf den Pi kommt nur, was gepusht ist?
- 16:40 ENTSCHIEDEN zu 1: „so lange keine zugangsdaten davon in git sind ist mir das egal“. Die Historie bleibt, wie
  sie ist. Gemeint waren der DynDNS-Name des Anschlusses und der SSH-Port, nicht seine Postadresse (so hatte er
  „Adresse von zu Hause“ verstanden). Nachgeprüft über alle 5 Commits: kein Passwort aus `code/.env`, kein Kennwort des
  Pi; es stehen nur Namen drin (Datenbank und ihr Benutzer, Benutzer von Solr und SFTP, LAN-IP, Pfad der Mounts) und
  Platzhalter wie `change-me`. Regel dazu in `Vollidiot/github-repo.md`.
- 16:42 ENTSCHIEDEN zu 2, feste Regel: „wir halten aber fest dass sämtlicher code auf dem pi ausschliesslich über git
  geht“. Kein tar und kein scp mehr für Code, auf dem Pi wird kein Code bearbeitet; gebaut wird nach dem Push. Weiter
  per `scp` geht nur, was nicht im Repo liegt: Konfiguration unter `mounts/` (nginx) und `code/.env`. Eingetragen in
  `Vollidiot/pi-access-self.md`, `github-repo.md`, `rechner-debian-laptop.md`, `MEMORY.md` und `setup.md` 5.16 (der
  alte Weg steht dort als abgelöst).
- 16:45 abgegrenzt vom Nutzer: „also direkte datenbank fixes schon noch weiterhin direkt, aber code für die
  fullstackapp in git und dann auf den pi und dann wird gebaut“. Korrekturen an den Daten (SQL gegen die Pi-DB, Felder
  in Solr) also weiter direkt; die Regel gilt für den Code der App. In `Vollidiot/pi-access-self.md` nachgetragen.
- Stand: nichts mehr offen aus diesem Auftrag. Lokal nicht committet ist nur dieses Protokoll.

## 2026-11-20 16:19 – Frage: jetzt nach GitHub pushen, oder fehlt noch etwas?

- Ansage: „dann sollte ich das nun erst mal aus unserem projekt auf git pushen?“, dazu „oder brauchen wir jetzt noch
  was dass alles so funktioniert wie ich mir das vorstelle“. Eine Frage, kein Auftrag: nichts committet, nichts gepusht.
- Geprüft (nur gelesen): Ein Commit nähme 54 Dateien auf (`code/`, `docu/`, `.gitignore`). Kein Kennwort aus
  `code/.env` steht in einer davon (Treffer nur der Projektname als Datenbank-Benutzer und der Pfad der Mounts). Die
  zwei 64-Zeichen-Hexwerte in `solr-cores/FILE.md` sind die Datei-id des Beispieldokuments, kein Token.
- Bereinigt: Der Eintrag vom 2026-11-11 23:55 nannte dreimal die Adresse von zu Hause und einmal den SSH-Port; jetzt
  steht dort nur noch der Verweis auf `setup.md` 5.8. Im Repo auf GitHub standen beide bisher nicht.
- Hindernis für den Push von diesem Laptop: Für GitHub ist hier nichts angemeldet (`gh` fehlt, kein Helfer), der
  Probelauf `git push --dry-run` scheitert an der Anmeldung. Weg wie auf dem Mac: `gh` ohne sudo ins Home-Verzeichnis,
  Anmeldung über den Browser mit Einmal-Code.
- Was zum Wunsch des Nutzers noch fehlt: Kommentare an Bildern (eigenes Stück, in der Kachelansicht asynchron
  nachladen). Und: Der Link nimmt die Adresse, unter der der Besitzer die Seite gerade offen hat
  (`window.location.origin`); öffnet er sie zu Hause über die IP im LAN, taugt der kopierte Link nicht für Freunde.
- WARTET auf die Antwort des Nutzers (committen und pushen ja oder nein).

## 2026-11-20 16:03 – Galerie-Freigabe: Link wird gespeichert und bleibt abrufbar

- Ansage: „warum willst du den link nicht speichern? […] das "token" im link ist einfach ein zugangslink den ich
  anderen schicken werde“. Also ENTSCHIEDEN: Der Link wird gespeichert und ist in der eigenen Galerie jederzeit wieder
  zu sehen und zu kopieren. „Nur einmal sichtbar“ war meine Entscheidung aus der Nacht, nicht seine, und ist falsch.
- Plan: 1. Regeln (`code-style`, `entity-docs-rule`, `naming-rules`, `pi-access-self`) und die Stellen lesen
  (`GalleryShare`, `GalleryShareService`, DTOs, `GalleryShareBox`, `NewGallerySharePopup`). 2. `gallery_share` bekommt
  das Token im Klartext (Spalte `share_token`), `GalleryShareForClient` liefert es mit; Solr behält nur den Hash.
  3. Box in der eigenen Galerie zeigt je Freigabe den Link mit „kopieren“. 4. Kompilieren, `npm run build`. 5. Konzept,
  `entities/GalleryShare.md`, Regel `gallery-share-key-link` nachziehen. 6. Auf den Pi.
- Ansage zwischendurch (ca. 16:06), für das Stück „Kommentare an Bildern“ (noch nicht dran): „kommentare würde ich auch
  schon in der kachelansicht asychron nachladen, die brauch ich noch nicht instantan“. Also: Die Kacheln kommen sofort,
  die Kommentare je Bild lädt die Kachelansicht danach nach. Im Konzept bei den offenen Punkten festgehalten.
- Stand Backend (kompiliert, `./mvnw -q -o -DskipTests clean compile` rc=0): `GalleryShare.shareToken` (Spalte
  `share_token`, Pflicht, eindeutig), Konstruktor mit Token; `GalleryShareForClient` mit `shareToken`;
  `GalleryShareService.createOwnGalleryShare` liefert jetzt `GalleryShareForClient`; DTO `CreatedGalleryShare` gelöscht
  (wäre doppelt); `GalleryShareController` und Javadoc in `Helper.createRandomHexToken` nachgezogen. Solr unverändert
  (dort weiter nur der Hash).
- Stand Frontend (`npm run build` ohne Fehler): `GalleryShare.ts` (Typ mit `shareToken`, `CreatedGalleryShare` weg),
  `useGalleryShare.ts`, `GalleryShareBox.tsx` (neue Spalte „Link“: Link zum Anklicken und Knopf zum Kopieren,
  `GalleryShareLinkCell`), `NewGallerySharePopup.tsx` (Hinweis „Den Link findest du jederzeit wieder“ statt „nur dieses
  eine Mal“), `galleryShareTexts.ts`.
- Ansage zwischendurch (ca. 16:09): „wenn du dann mal zeit hast, versuch mal direkt den ssh tunnel nach hause auf“.
  Gemacht: Der SSH-Port von zu Hause ist aus diesem Netz offen, Tunnel direkt ohne Tor, alle drei Ports, Steuer-Socket
  `$XDG_RUNTIME_DIR/gebieter-tunnel.sock`. Fund: `localhost` zeigt auf dem Laptop zuerst auf `::1`; die Weiterleitungen
  müssen ohne Bindeadresse stehen, sonst findet `start.sh` den Pi nicht (nachträglich mit `-O forward` ergänzt).
- Stand 16:17, **fertig und auf dem Pi** (Bau 16:13, Einzelheiten in `setup.md` 5.16):
  - Vorher: `gallery_share` auf dem Pi war leer (0 Zeilen), also keine Migration nötig. Kontexttest vom Laptop grün
    (Start 26 s), dabei hat Hibernate die Spalte `share_token` angelegt. Stand Laptop gegen Pi per SHA-256 verglichen:
    genau die 10 geänderten Dateien und das gelöschte DTO.
  - Pi: Bau 26 s, Start 17,0 s, kein ERROR, kein WARN; im Bundle steht der neue Text, der alte nicht mehr.
  - Wegwerf-Test `GalleryShareLinkThrowawayTest` (gelöscht), als Besitzer der Galerie 5: Probe-Freigabe angelegt, die
    Liste liefert denselben Token wieder, Postgres hat Token und passenden Hash, der Link antwortet auf dem Pi mit 200,
    nach dem Löschen 404. Endstand Pi: `gallery_share` 0 Zeilen (die Identität steht bei 15), kein Token im Log.
    Sicherungen und Hilfsdateien auf dem Pi gelöscht.
  - Doku: Konzept (Entscheidungen 14 und 15, Abschnitte 3, 4.1, 4.3, 4.7, 7, 8), `entities/GalleryShare.md` von Hand,
    `setup.md` 5.16; Regeln `Vollidiot/gallery-share-key-link.md`, `rechner-debian-laptop.md`, `MEMORY.md`.
  - **Der Tunnel ist OFFEN** (vom Nutzer so gewollt). Schließen: `ssh -S "$XDG_RUNTIME_DIR/gebieter-tunnel.sock" -O exit x`.
  - Nichts committet.
- NICHT gesehen: die Box in der eigenen Galerie mit der Spalte „Link“ (braucht die Anmeldung mit 2FA).
- Offen für den Nutzer: ausprobieren; sonst wie im Eintrag vom 2026-11-19 22:40, Punkte 2, 3, 5, 6, 7.

## 2026-11-20 16:00 – Neue Sitzung: Stand einlesen (Debian-Laptop)

- Ansage: „hast du noch den kontext vom letzten post?“, danach „dann bring dich auf den aktuellen stand“.
- Vorgefunden: Die Sitzung lief im Oberordner `fullstackprojekt` an, ohne die Regeln aus `Vollidiot/` (hier gibt es
  kein `.claude/settings.local.json`, also zeigt nichts auf `Vollidiot`). Der Verlauf der letzten Sitzung ist nicht da.
  Bevor ich die Regel `memory-location` kannte, habe ich den Ordner `~/.claude/projects/…/memory` aufgelistet (leer,
  nichts gelesen, nichts geschrieben); seither nicht mehr angefasst.
- Gelesen: `Vollidiot/MEMORY.md`, `memory-location`, `gallery-share-key-link`, `rechner-debian-laptop`,
  `log-current-work`, dieses Protokoll ab dem 2026-11-19.
- Stand am Rechner geprüft (nur gelesen): seit 2026-11-19 23:46 keine Datei geändert; 27 geänderte und 28 neue Dateien,
  nichts committet, Branch `main` gleich `origin/main`; Tunnel zu; `node_modules` und `dist` im Frontend vorhanden.
- WARTET auf die Ansage des Nutzers. Offen bleibt die Liste am Ende des Eintrags von 22:40.

## 2026-11-19 22:40 – Galerie-Freigabe fertig bauen und auf den Pi bringen (Nutzer schläft, ohne Rückfragen)

- Ansage: „bekommst du das nun ohne weitere rückfragen lauffähig also so wie wir es besprochen haben? ich gehe nun
  nämlich schlafen, wäre aber schön wenn du es fertig bekommst“.
- Plan: 1. Stück 2 Backend (Besucher-Endpunkte), 2. Stück 3 (ZIP gestreamt), 3. Frontend (Box in der eigenen Galerie,
  Besucherseite), 4. nginx (Adressen mit Token in kein Log), 5. auf den Pi bringen und dort prüfen, 6. Doku. Kein
  Commit. Was ich selbst entscheide, kommt in den Bericht.
- Selbst entschieden (alles im Konzept `docu/konzept-galerie-freigabe.md` nachlesbar):
  - Link nur einmal sichtbar (so gebaut, die Frage blieb ohne Antwort).
  - Felder für Besucher ohne Anmeldung: Liste in `gebiter.gallery-share.visitor-field-names`, ohne GPS; ein
    angemeldeter Betrachter bekommt, was er nach seinen Rechten ohnehin liest.
  - Jede Anfrage nach einem Bild zählt als Aufruf, auch Range; ein ZIP zählt je Bild; die Kacheln zählen nicht.
  - Weitere Seiten der Besucheransicht über `POST /api/share/token/{token}/resolve` (Body `{page}`).
  - Die Auswahl kommt als Formular (POST, Feld `fileIds`), damit der Browser das ZIP direkt auf die Platte schreibt.
  - Besucher-Deckel: 4 Abrufe gleichzeitig, davon 2 ZIP; Auswahl höchstens 2000 Bilder.
  - Für Besucher nur aktive Bilder; die Galerie-id aus Postgres ist zusätzliche Bedingung im Filter.
  - Kommentare an Bildern gibt es auf der Plattform noch nicht: nicht gebaut, steht als offen im Konzept.
- Stand 23:15:
  - Backend: `GalleryShareService.getValidGalleryShare`, `countGalleryShareAccesses`;
    `GalleryShareRepository.findByShareTokenHash`, `increaseAccessCountIfValid` (eine SQL-Anweisung prüft und zählt);
    `GalleryService.getGalleryForGalleryShare`; `FileDocumentResolveService.resolveFileDocumentsOfGalleryShare`,
    `resolveFileDocumentBackendFactsOfGalleryShare`, `resolveFileDocumentZipSourcesOfGalleryShare`, die eine Lesegrenze
    `createGalleryShareFilterQueries`; `FileDownloadService.streamFileDocumentWithBackendFacts`,
    `streamFileDocumentsAsZip` (gemeinsamer Kern `doStreamFileDocument`); neu `GalleryShareVisitorService`,
    `GalleryShareShareController` (`/api/share/token`), `GalleryShareBusyException` (429), DTOs
    `SharedGalleryForClient`, `SharedGalleryPageRequest`, `FileDocumentZipSource`; `Helper.isLowerCaseHex`,
    `Helper.createSafeFileName`; YAML `gebiter.gallery-share.*`. Kompiliert.
  - Frontend: `gallery/GalleryShare.ts`, `useGalleryShare.ts`, `galleryShareUrls.ts`, `galleryShareTexts.ts`,
    `GalleryShareBox.tsx` (in `GalleryPage` für die eigene Galerie), `NewGallerySharePopup.tsx`,
    `GalleryShareVisitorPage.tsx` (Route `/share/galerie/:shareToken` in `App.tsx`, vor der Anmelde-Weiche),
    `GalleryShareCheerCounts.tsx`; `GalleryImageTile` und `GalleryImageViewerPopup` mit optionalen Teilen des
    Aufrufers; `file/cheer/fileCheerLooks.ts` (Smileys an einer Stelle); `auth/access/galleryShareAccessRoleKey.ts`,
    `VITE_GALLERY_SHARE_ACCESS_ROLE_KEY` in beiden `.env.*`; zwei Klassen in `base.css`. `npm ci` (Node 26.13.1),
    `npm run build` ohne Fehler.
  - Test über den Tunnel (Wegwerf-Test, räumt selbst auf), grün: Ansicht (9 Bilder, nur erlaubte Felder), 7 falsche
    Tokens abgewiesen, Viewer mit Byte-Bereich (206, JPEG, `nosniff`, `sandbox`), Download als Anhang, fremdes Bild
    und falsche ids abgewiesen und nicht gezählt, Grenze von 2 Aufrufen (dritter Abruf und Ansicht zu), ZIP-Prüfungen
    vor dem ersten Byte. Noch im Lauf (Tor ist sehr langsam): Admin-Ansicht, Ablauf, Galerie löschen.
  - nginx: geänderte `default.conf` liegt im Scratchpad bereit (`nginx/default.conf`, vorher `default.conf.vorher`).
- Stand 23:46, **fertig und auf dem Pi** (Bau 23:24, Einzelheiten in `setup.md` 5.16):
  - Nachgebessert nach dem Gegenprüfen: Auswahl wird aus allen Bildern der Freigabe herausgesucht (keine lange
    id-Liste als Filter an Solr); Seitenzahl gegen Überlauf gesichert; ein ZIP, bei dem bei uns etwas scheitert,
    bricht hart ab (Fehler, den kein Handler abfängt), ein Abbruch des Browsers ist kein Fehler; das Formularfeld der
    Auswahl liest der Controller direkt aus der Anfrage.
  - Auf dem Pi: Start 16,9 s, kein ERROR, kein WARN. nginx mit zwei neuen Blöcken (Token-Adressen in kein Log,
    `Referrer-Policy: no-referrer`), vorher mit `nginx -t` geprüft.
  - Ende-zu-Ende auf dem Pi über nginx mit zwei Probe-Freigaben an Galerie 5 „test 1“ (9 Bilder, 293 MB): Ansicht mit
    genau den erlaubten Feldern; Seite 2 leer; Viewer mit Byte-Bereich 206; ganzer Download bitgenau (SHA-256 = id);
    fremdes Bild, Auswahl mit fremdem Bild 404; leere und kaputte Auswahl 400; Auswahl-ZIP (2 Bilder, 47 MB, 0,9 s) und
    alle als ZIP (9 Bilder, 293 MB, 3,0 s): je Eintrag CRC, Größe, SHA-256 richtig; Speicher des Backends (RSS) 586 MB
    davor, 596 MB danach; Token weder im nginx- noch im Backend-Log. Freigabe mit Ablauf: vorher 200, 16 s nach dem
    Zeitpunkt Ansicht, Bild und ZIP 404. Aufrufe gezählt: 14 (1 Byte-Bereich, 1 Download, 2 + 9 im ZIP, 1 Viewer im
    Browser), abgewiesene nicht.
  - Besucherseite im echten Browser angesehen (firefox-esr ohne Fenster, per Marionette gesteuert, direkt per https):
    9 Kacheln, Titel, Beschreibung, Fuß „9 Bilder“, Ankreuzen („Auswahl herunterladen (2)“), Hinweis zur Anmeldung,
    Viewer mit den Adressen unter dem Token. Fotos im Scratchpad unter `shot/`.
  - Wegwerf-Tests über den Tunnel: Galerie löschen nimmt ihre Freigabe mit (leere Galerie 7, wieder weg); alle
    Probe-Freigaben gelöscht. Endstand Pi: `gallery_share` 0 Zeilen (Identität steht bei 14), Galerien 5 und 6, kein
    Dokument mit einem Wert in `galleryShareTokenHashes`. Wegwerf-Tests, Token-Dateien, Hilfsdateien auf dem Pi und die
    Sicherungen (`:vorher`-Images, Quellen, alte `default.conf`) sind gelöscht.
  - Doku: Konzept (Abschnitte 4.7 bis 8), `entities/GalleryShare.md`, `entities/Gallery.md`, `solr-cores/FILE.md`
    (Feld von Hand nachgetragen), `setup.md` 5.16, Regeln in `Vollidiot/`.
  - Tunnel geschlossen (23:45). Nichts committet.
- NICHT gesehen: die Box in der eigenen Galerie und „neue Freigabe“ (brauchen Anmeldung mit 2FA). Geprüft sind dafür
  Typen, Bau und die Services dahinter (anlegen, auflisten, löschen).
- Offen für den Nutzer: 1. ausprobieren (eigene Galerie → „Freigaben über einen Link“ → neue Freigabe → Link in einem
  privaten Fenster öffnen); 2. Kommentare an Bildern (gibt es auf der Plattform noch nicht); 3. Felder für Besucher;
  4. Link später wieder abrufbar?; 5. Recht `FREIGABE` anlegen, wenn andere freigeben sollen; 6. Fuß `gebiter9k`;
  7. Commit auf Ansage (vorher den Eintrag vom 11.11. 23:55 um Adresse und Port bereinigen).

## 2026-11-19 22:27 – Galerie-Freigabe: Adress-Schema des Nutzers, Tabelle und Solr-Feld anlegen

- Ansage: „nein ich dachte an /api/share/token/{token} dann kommt die default ansicht. und danach gibt es dann ein
  /view/{file.id} oder ein /download/{file.id} oder ein /selection oder ein /download/all und ja ich denke wir müssen
  da eine ausnahme machen, dass wir 2 parameter erlauben“.
- Also die Adressen der Besucherseite (Stück 2 und 3):
  - `GET /api/share/token/{token}`: die Standardansicht (Galerie und ihre Bilder)
  - `GET /api/share/token/{token}/view/{fileId}`: ein Bild für den Viewer
  - `GET /api/share/token/{token}/download/{fileId}`: ein Bild herunterladen
  - `/api/share/token/{token}/selection`: eine Auswahl herunterladen
  - `GET /api/share/token/{token}/download/all`: alle herunterladen
  - Ausnahme von „GET nur ein Wert“: hier zwei Werte (Token und Datei-id) erlaubt.
- Zur Frage „Link später wieder sehen oder nur einmal“ kam keine Antwort: Es bleibt wie gebaut (einmal beim Anlegen,
  gespeichert nur der Hash). Nicht noch einmal fragen; will er es anders, kommt eine Spalte dazu.
- Plan:
  1. Im Code heißt der Schlüssel ab jetzt wie beim Nutzer „Token“ (`shareToken`, `shareTokenHash`, Feld
     `galleryShareTokenHashes`): „key“ ist im Projekt für Keys wie `FOTO_ART` belegt (Key-Regel). Noch ist nichts in
     Postgres oder Solr angelegt, die Umbenennung kostet jetzt nichts.
  2. Konzept und Regel `controller-rules` nachziehen.
  3. Tunnel über Tor öffnen, Kontextstart (legt `gallery_share` an), Feld im Solr-Manager und in Solr anlegen.
- Stand 22:36, Plan 1 bis 3 erledigt:
  - Umbenannt (Code, YAML, Konzept, Entity-Doku): `shareToken`, `shareTokenHash`, `galleryShareTokenHashes`,
    `gebiter.gallery-share.token-bytes`, `gebiter.file.field.gallery-share-token-hashes`,
    `Helper.createRandomHexToken`. Kompiliert (rc=0).
  - Konzept Abschnitt 5 mit der Tabelle der Adressen; Regel `Vollidiot/controller-rules.md` mit der Ausnahme.
  - Tunnel über Tor offen (22:28, Steuer-Socket `$XDG_RUNTIME_DIR/gebieter-tunnel.sock`). Hilfsskript im Scratchpad
    `pi-sql.sh` (SQL-Datei per scp auf den Pi, dort mit sudo im Postgres-Container ausführen).
  - **Pi-DB:** Tabelle `gallery_share` angelegt (Hibernate, 9 Spalten, 0 Zeilen; die Identität steht nach dem Test bei 2).
    **Solr-Manager:** Zeile `solr_field` id 42 `galleryShareTokenHashes` (STRING, mehrwertig, indexiert, gespeichert,
    docValues, Suchgewicht -1, „Wer liest“ ADMIN, „vom Client“ aus, Platz 36). **Solr:** Feld im Schema von `FILE`
    (`string`, `multiValued`), geprüft über die Schema-API; kein Dokument trägt einen Wert.
  - Wegwerf-Test `GalleryShareThrowawayTest` (gelöscht) grün, als Admin-Konto an dessen Galerie 5 „test 1“ (9 Bilder):
    anlegen (Token 64 Zeichen, Bezeichnung ohne Leerzeichen außen, `fileCount` 9 = `sharedFileCount` 9), auflisten (1),
    löschen (danach 0 Dokumente mit Hash, 0 Freigaben); beide Grenzen zugleich, leere Bezeichnung und fremde Galerie 6
    werden abgewiesen. Start des Kontexts über Tor: 31 s.
  - Das laufende Backend auf dem Pi kennt das neue Feld erst nach dem nächsten Neubau (Kopie im Speicher).
  - Das Recht `FREIGABE` gibt es in `access_role` noch nicht; anlegen kann es der Admin im Rechte-Manager.
- Als Nächstes: Stück 2 Backend (Besucher-Endpunkte nach der Tabelle der Adressen), dann `npm ci` und die Oberflächen.

## 2026-11-19 21:27 – Galerie-Freigabe: Antworten des Nutzers einbauen (Bezeichnung, Löschen, Node)

- Ansage (Antworten auf die vier Fragen, wörtlich gekürzt):
  1. „da wir die verwaltung sämtlicher freigaben in postgres haben, sollte die galerie id ja unnötig sein, denn wir
     holen ja alle file docs per token AUFLÖSUNG!“ Also: keine Galerie-id im Link, der Schlüssel löst alles auf.
  2. „ja der link soll den schlüssel einfach drin haben“. Freunde bekommen einen Link und sehen die Bilder „ohne weitere
     passwörter“. Die ältere Freigabe mit Abholtoken ist ein anderer Anwendungsfall: „trenne das sauber in zukunft“.
  3. Bezeichnung je Freigabe: ja.
  4. Löschen: „wir löschen erst die freigabetoken aus den solr dokumenten, denn wenn da was schief geht können wir den
     prozess neu starten so lange wir die freigabedaten noch in postgres haben“.
  5. Nachgeschoben: „du kannst doch die neue node 26 lts auch übers terminal installieren, bestätige“.
- Plan:
  1. `GalleryShare` bekommt `label` (Bezeichnung, Pflicht, Höchstlänge aus `application.yaml`).
  2. Freigabe löschen: Hash aus allen Dokumenten nehmen (alle, die ihn tragen, auch gelöschte), nachzählen, erst dann
     die Zeile löschen. Scheitert Solr, bleibt die Zeile und der Vorgang lässt sich wiederholen.
  3. Galerie löschen: Meldung `GalleryDeletedEvent` vor dem Löschen (Muster `FileExtensionDeletedEvent`), der
     `GalleryShareService` räumt die Freigaben in derselben Reihenfolge weg; danach wie bisher.
  4. Konzept, Entity-Doku, Regeln in `Vollidiot/` nachziehen. Kompilieren.
  5. Node 26 LTS ohne sudo ins Home-Verzeichnis (nodejs.org, Prüfsumme und Signatur prüfen).
- Weiter offen: a) Link später wieder abrufbar oder nur einmal sichtbar (Antwort 2 sagt das nicht eindeutig);
  b) Ausnahme „GET nur ein Wert“ für Schlüssel + Datei-id beim einzelnen Bild.
- Stand 22:17, Plan 1 bis 5 erledigt:
  - Code: `GalleryShare.label` (Pflicht, Spalte 500, Höchstlänge `gebiter.gallery-share.label-max-length: 100`);
    `NewGalleryShare` und `GalleryShareForClient` mit `label`; neu `GalleryShareDeleteRequest`, `GalleryDeletedEvent`
    (beide `gallery/dto`); `FileDocumentResolveService.resolveFileDocumentIdsWithGalleryShareKeyHash` (alle Status);
    `GalleryShareService.deleteOwnGalleryShare`, Listener `deleteGallerySharesOfDeletedGallery`, Kern
    `doDeleteGalleryShare` (Hash heraus, nachlesen, dann Zeile löschen), `doGetOwnGalleryShare`, `requireLabel`;
    `GalleryShareController` `DELETE /api/gallery-share`; `GalleryService.deleteOwnGallery` schickt zuerst die Meldung.
  - `./mvnw -q -o -DskipTests clean compile` rc=0. Kein Kontextstart, kein Test: `gallery_share` gibt es in der Pi-DB
    noch nicht, das Feld `galleryShareKeyHashes` weder in `solr_field` noch in Solr.
  - Doku: `docu/konzept-galerie-freigabe.md` (Link ohne Galerie-id, Entscheidungen 12 und 13, Abschnitt 4.6 Löschen),
    `docu/entities/GalleryShare.md` von Hand nachgezogen (das Werkzeug überschreibt fremde Dokus).
  - Regeln: `Vollidiot/delete-order-dependents-first.md`, `Vollidiot/gallery-share-key-link.md`, Notiz zum Laptop.
  - Node v26.13.1 (LTS „Lithium“) installiert: `~/.local/lib/nodejs/`, Links in `~/.local/bin`, npm 11.20.0. Geprüft:
    Signatur der Prüfsummen-Liste (Schlüssel `5BE8 A3F6 … B168 D356`, Antoine du Hamel, an zwei Stellen gleich) und
    SHA-256 des Pakets. Nebenwirkung: `gpg --show-keys` hat ein leeres `~/.gnupg` angelegt. `npm ci` im Frontend steht
    noch aus (`node_modules` fehlt).
  - Der Tor Browser läuft noch (Port 9150 offen), der Tunnel ist zu.
- Als Nächstes: Antwort auf a) abwarten (entscheidet über eine Spalte), dann Tunnel öffnen, Kontextstart (legt
  `gallery_share` an), Feld in Solr anlegen, `npm ci`, Oberfläche „Freigabe“ in der eigenen Galerie.

## 2026-11-19 15:48 – Bestandsaufnahme vor einer größeren Erweiterung (unterwegs, Debian-Laptop)

- Ansage: „mach mal bestandsaufnahme, ich bin gerade nicht zuhause, sprich wir müssen per ssh auf den pi connecten. ich
  habe ne grössere erweiterung vor“.
- Plan (nur lesen, nichts ändern, keine großen Tests): 1. Laptop: Git-Stand gegen GitHub, Werkzeuge, `node_modules`.
  2. Pi über DynDNS (Adresse und Port: `setup.md` 5.8; Passwort-Login): System, Container, Logs, Tabellen in Postgres,
  Solr-Kern, SFTP-Speicher, Zertifikat, Code-Stand auf dem Pi gegen den Klon. 3. Code: Pakete im Backend, Module im
  Frontend, offene Punkte aus Protokoll und Konzepten. Danach kurzer Bericht, dann sagt der Nutzer die Erweiterung an.
- Vorgefunden: Die Kennwort-Notiz in `code/.env` beginnt hier mit `# pw: ` (nicht mehr `# geben: `).
- Ansagen 15:55: 1. SSH-Tunnel, Ports für Solr und Datenbank auf jeden Fall mit. 2. Im Head `gebiter` → `gebieter`.
  3. Unsicheres Netz (öffentliches WLAN in Tansania): nur auf sicherem Weg nach Hause. Kein Dev-Server hier.
- Ansage 16:37: das Tor-Tunnel-Vorgehen als eigene Todo, Schritt für Schritt und erklärt, zum Selbermachen.
- Stand 16:45, ERLEDIGT:
  - `gebieter9k` in `code/frontend/index.html` (`<title>`) und `code/frontend/src/layout/AppHeader.tsx` (Marke). Nur
    lokal: noch nicht auf dem Pi, nicht committet. OFFEN: Fuß (`AppFooter.tsx`) zeigt noch `gebiter9k`, Frage gestellt.
  - Zugang: Das WLAN sperrt ausgehend den SSH-Port nach Hause (Timeout auch zu einem fremden Testserver; 443, 8080,
    2222 gehen), die FritzBox kann der Nutzer von hier nicht ändern. Lösung: Tor Browser 16.0.1 (Signatur geprüft, in
    `~/tor-browser`), SSH über dessen Eingang `127.0.0.1:9150` mit `socat`, streng gegen den hinterlegten Host-Key.
  - TUNNEL LÄUFT seit 16:35 (von mir geöffnet, Steuer-Socket `$XDG_RUNTIME_DIR/gebieter-tunnel.sock`): 9005, 9009,
    9022 nur an `127.0.0.1`; SFTP-Host-Key, Postgres und Solr darüber geprüft. Schließen: `ssh -S <socket> -O exit x`.
  - Anleitung `docu/todo-tunnel-ueber-tor.md` geschrieben. Privat: steht in der `.gitignore`, weil Adresse und SSH-Port
    von zu Hause drinstehen (beides war bisher nicht im öffentlichen Repo).
  - Bestandsaufnahme Pi (nur gelesen, Hilfsdateien in `/tmp` wieder gelöscht): läuft seit 2026-11-11 16:18, 45,8 °C,
    RAM 2,8 von 15 GiB, NVMe 101 von 938 GB. Alle 5 Container laufen, Backend seit 2026-11-11 21:01 ohne ERROR.
    Postgres 18.6: 40 Tabellen, 12 MB, 2 User. Solr-Kern `FILE`: 26 Dokumente; SFTP: 26 Dateien, 56 GB. SSH in 8 Tagen:
    kein falsches Kennwort, von außen nur die eigenen Anmeldungen (12.11. Laptop, heute Tor).
  - Code: Pi und Klon sind gleich (817 von 825 Dateien identisch; Rest: zwei Kommentare in `UsersPointBooking.java`,
    Zeilenenden `mvnw.cmd`, Kommentar `vite.config.ts`, die zwei Änderungen von heute). Umfang: 371 Java-Klassen,
    69 Controller, 202 Endpunkte, 40 Entities; 418 TS/TSX-Dateien.
- FUNDE, dem Nutzer berichtet, nichts davon angefasst:
  1. Zertifikat läuft am 2027-01-24 ab, auf dem Pi gibt es keine Erneuerung (`/etc/letsencrypt/renewal` leer, kein
     `live`), und Port 80 ist von außen zu.
  2. `code/backend/start.sh` wartet 2 s auf den SFTP-Host-Key, über den Tor-Tunnel dauert er gut 3 s.
  3. Docker-Build-Cache auf dem Pi 36 GB (35 GB frei räumbar). 4. Drei `._`-Dateien in `/gebiter9k/code`.
  5. 65 Pakete mit Update auf dem Pi. 6. Laptop: Node/npm, `gh`, Tesseract, libheif fehlen weiter.
- NÄCHSTES: Der Nutzer sagt die Erweiterung an.
- 16:50 Ansage: „nun zu meinem eigentlichen vorhaben […] jeder user eine eigene galerie aufmacht und da bilder
  hochlädt, soweit korrekt?“ Plan: Galerie am Code prüfen (`de.gebiter.gallery`, Frontend `gallery/`,
  `konzept-galerie.md`, `entities/Gallery.md`), dann kurz bestätigen oder korrigieren. Nur lesen.
  Stand 16:55: bestätigt (Konzept, `GalleryController`, YAML gelesen). WARTET auf das Vorhaben des Nutzers.

## 2026-11-19 16:55 – Vorhaben: Galerie per Freigabeschlüssel teilen (Stück 1 Backend gebaut, Uhrzeiten ca.)

- Ansage (gekürzt): Als Admin unbegrenzt hochladen. Neu: eigener Endpunkt und eigenes Frontend-Modul, um eine Galerie
  optional über einen Token bzw. einfachen Freigabeschlüssel zu teilen. Besucher kommen ohne Anmeldung nur über den
  „Tokenlink“ auf die Galerieseite: Kachelansicht, Download einzelner, aller oder ausgewählter Bilder. Wollen sie
  bewerten: Hinweis „melde dich kostenlos an, dann kannst du bewerten und kommentieren“. Idee: das Dokument im Kern
  `FILE` bekommt ein Feld mit den Freigabe-Tokens, MULTIVALUED, mehrere Freigaben parallel. Das Feld im Solr-Manager
  („Wer liest“) auf ADMIN. Beispiel: Urlaubsbilder hochladen, verschlagworten, beschreiben, dann teilen.
  „kannst du mir soweit folgen?“
- Plan: 1. Regeln und Stellen lesen, die das berührt (`Vollidiot/platform-how-it-works`, `security-concept`,
  `controller-rules`, `file-access-rework`, `konzept-lesezugriff.md`, Share-Pfade in der Security, Lesefilter in
  `FileDocumentResolveService`, Kern `FILE`). 2. In eigenen Worten bestätigen, offene Punkte nummeriert fragen. Nur lesen.
- Stand 17:00, gelesen und dem Nutzer bestätigt:
  - Upload-Grenze gilt schon heute nicht für ADMIN und FILE_MANAGER (`FileUploadService`, Zeile 641).
  - Passt zum Prinzip: Lesegrenze im Solr-Dokument, eine Stelle (`FileDocumentResolveService
    .createReadFilterQueriesForCurrentUsers`); für Besucher ohne Anmeldung gibt es dort noch keinen Weg. Ohne Token sind
    nur `/api/share/**` offen (bisher Session, Registrierung, Login-2FA).
  - „Wer liest“ ist genau ein Recht je Feld (`SolrDocumentFieldService.getReadableSolrFieldNames`); ein Besucher hat
    kein Recht und bekäme heute kein einziges Feld.
  - Bewerten gibt es (`FileCheer`, `/api/file-cheer`), Kommentare an Dateien gibt es noch nicht.
- OFFEN, dem Nutzer nummeriert gestellt: 1. wer freigeben darf (nur ADMIN oder Recht `FREIGABE`), 2. Ablauf einer
  Freigabe, 3. welche Felder ein Besucher sieht und wo das eingestellt wird, 4. Download als Original mit EXIF/GPS,
  5. Kommentare an Bildern jetzt oder später. Noch nichts gebaut.
- 17:05 ENTSCHIEDEN vom Nutzer:
  - Das Modul löst nach dem Schlüssel auf, lädt die Dateien aus Solr und zeigt sie; Viewer und Download müssen mit dem
    Schlüssel ebenfalls gehen.
  - Freigabe eintragen: „admin und ar freigabe soll erforderlich sein“ (und/oder nachgefragt).
  - Laufzeit einstellbar in der eigenen Galerie unter „Freigabe“: dauerhaft, zeitlich begrenzt oder Aufrufe begrenzt.
    Steht in Postgres und wird getrennt geprüft (nicht über den Solr-Filter).
  - Beim Erteilen über alle Dateien der Galerie in Solr gehen und den Schlüssel hineinschreiben; die Dateianzahl in
    Postgres mitführen, als Fehlerkontrolle.
  - Felder: erst dem Admin alle zeigen; was ein Besucher sieht, sagt der Nutzer, wenn das Modul steht.
  - EXIF darf der Besucher sehen und bleibt in der Datei (Download = Original).
  - Kommentare und Bewertungen werden allen angezeigt; eintragen nur ein bekannter (angemeldeter) User.
- OFFEN, nummeriert gefragt: 1. ADMIN oder `FREIGABE` (oder beides nötig), 2. was als Aufruf zählt. Dazu Reihenfolge der
  Stücke vorgeschlagen. Noch nichts gebaut.
- 17:12 ENTSCHIEDEN vom Nutzer: 1. Freigeben darf, wer ADMIN ist ODER das Recht `FREIGABE` hat. 2. Ein Aufruf ist: ein
  Bild wird heruntergeladen oder der Viewer lädt es. Dazu: alle Bilder einer Galerie herunterladen UND eine Auswahl
  (beliebig viele Kacheln anwählen). 3. AUFTRAG: Code zuerst lokal im Projekt; dann testen über die gemappten Ports
  (Solr und Postgres auf dem Pi werden dabei erweitert); wenn alles läuft, auf den Pi schieben und neu bauen.
- Reihenfolge der Stücke (von mir vorgeschlagen, nicht widersprochen): 1. Freigabe anlegen (Tabelle, Feld im Kern
  `FILE`, Schlüssel in alle Bilder schreiben mit Zählkontrolle, „Freigabe“ in der eigenen Galerie). 2. Besucherseite
  (auflösen, Kacheln, Viewer, Download einzeln). 3. Download Auswahl und alle. 4. Bewertungen/Kommentare anzeigen,
  Hinweis zur Anmeldung, Kommentare an Bildern neu.
- LÄUFT, Stück 1, Backend: zuerst Regeln (`Vollidiot/`: Code-Stil, Naming, Schichten, YAML, Entity-Doku) und die
  Vorbilder lesen (`gallery/`, `FileUploadService.uploadFileIntoGallery`, Felder im Solr-Manager, `FileConfig`).
- 17:20 Ansage: „sag mir dann noch wie wir es mit dem downloader machen […] sicherheitstechnisch höllisch aufpassen
  […] prüfe da die logik bitte öfters auch gegen“.
  - Entwurf dem Nutzer vorgelegt (Stück 2/3, noch nicht gebaut): Abholschein je Zugriff. POST mit Schlüssel + id(s) im
    Body → Prüfung Form, Freigabe in Postgres, Dokument trägt die Freigabe in Solr, Aufruf zählen in EINER
    SQL-Anweisung mit Grenze und Ablauf → Abholschein (32 Byte Zufall, ~60 s, nur im Speicher) → GET mit dem Schein als
    einzigem Wert, Solr-Prüfung erneut, Stream mit den heutigen Schutz-Headern. Auswahl/alle: ein Schein für eine Liste,
    ZIP wird durchgestreamt, Dateinamen bereinigt.
  - Im Code geprüft: `SftpConnectionPool.borrowSftpChannel` zählt Aufrufer ohne Anmeldung nur gegen die Gesamtgrenze
    (10) → eigener Deckel für Besucher nötig. `CurrentUsersProvider.currentUsersAccessRoleKeys/Guid` werfen ohne
    Anmeldung → Besucherwege dürfen sie nie rufen (`isAuthenticated` ist sicher). `generate_entity_docs.py` schreibt das
    erste Dokument des Exports nach `docu/solr-cores/FILE.md` (öffentlich) → in Solr nur der SHA-256 des Schlüssels.
    Link mit dem Schlüssel hinter `#`. Galerie löschen muss die Freigaben mit entfernen.
  - Gefragt: 1. Schlüssel auch in Postgres nur als Hash (Link nur einmal sichtbar)? 2. Bezeichnung je Freigabe?
    Bis zur Antwort gebaut wird: Hash in Solr und Postgres, ohne Bezeichnung.
- 17:30 KORREKTUR des Nutzers: KEINE Abholscheine. Der Schlüssel ist ein dauerhaftes Access-Token, Link etwa
  `<host>/share/galerie/<id>/<token>`; mit genau diesem Token holt man auch die Dateien, solange es gültig ist und im
  mehrwertigen Feld des Dokuments steht. Das Feature läuft parallel zur anderen Freigabe.
  - Entwurf angepasst (Stück 2/3): Viewer/Download direkt mit Schlüssel + Datei-id; je Abruf Solr-Prüfung (Dokument
    trägt den Hash, nicht gelöscht), dann Aufruf zählen in EINER SQL-Anweisung (Ablauf, Grenze), dann Stream. „Alle“:
    Abruf nur mit dem Schlüssel, ZIP wird gestreamt. nginx-Log für diese Adressen aus (Schlüssel steht in der Adresse).
  - Gefragt: 1. Ausnahme von der Regel „GET nur ein Wert“ (Schlüssel + Datei-id, beide Hex)? 2. weiter offen: Link
    wieder abrufbar (Klartext in Postgres) oder nur einmal sichtbar (Hash)?
- 17:36 VORGABE des Nutzers für Stück 3: Die Urlaubsgalerie wird 50 bis 100 GB groß; der Download muss auf dem Pi
  speicherschonend laufen, „bilderbuchmäßig“. Also: ZIP nie als Ganzes (kein RAM, kein `/tmp`, das ist tmpfs), Bild für
  Bild vom SFTP mit festem Puffer in die Antwort, ohne Kompression, ZIP64, nginx ungepuffert.
- Stand 17:47, Stück 1 BACKEND GEBAUT (lokal, `./mvnw -o -DskipTests clean compile` ok; nichts getestet, nichts auf
  dem Pi, Postgres und Solr unberührt):
  - Neu: `gallery/model/GalleryShare` (Tabelle `gallery_share`), `gallery/repository/GalleryShareRepository`,
    `gallery/service/GalleryShareService`, `gallery/controller/GalleryShareController` (`/api/gallery-share`: POST
    anlegen, POST `/resolve`), DTOs `NewGalleryShare`, `GalleryShareResolveRequest`, `GalleryShareForClient`,
    `CreatedGalleryShare`.
  - Geändert: `Helper.createRandomHexKey`; `application.yaml` (`gebiter.gallery-share.key-bytes`,
    `gebiter.file.field.gallery-share-key-hashes`); `FileSolrFieldNames.galleryShareKeyHashes`;
    `SolrDocumentService.addFieldValueToSolrDocuments`/`removeFieldValueFromSolrDocuments` (Atomic Update
    `add-distinct`/`remove`); `FileDocumentWriteService.addBackendFieldValueToFileDocuments`/`remove…`;
    `FileDocumentResolveService.countActiveFileDocumentsWithGalleryShareKeyHash`;
    `GalleryService.checkOwnGalleryExists`; `FileUploadService.uploadFileIntoGallery` (Hashes der Freigaben ins neue
    Dokument, danach `fileCount` +1).
  - Doku: `docu/konzept-galerie-freigabe.md` (Entscheidungen, zwei Schlösser, Stück 1, offene Punkte),
    `docu/entities/GalleryShare.md`, Zeile in `docu/entities/README.md`.
  - VORFALL 1: `python3 docu/tools/generate_entity_docs.py` (ohne `--solr-export`) hat 15 von Hand ergänzte
    Entity-Dokus überschrieben und in drei Controllern den Verweis auf `docu/solr-cores/FILE.md` entfernt. Alle 18
    Dateien sofort mit `git checkout` auf den Stand davor zurückgesetzt (sie waren vorher unverändert); behalten nur die
    neue `GalleryShare.md` und die Verweise in den zwei neuen Klassen. Das Werkzeug nicht blind laufen lassen.
  - VORFALL 2 (17:50): Ein eigenes Python-Skript zum Nachziehen dieses Protokolls hat die Datei zerstört (falsche
    Endmarke, leerer Suchtext, der neue Absatz stand zwischen jedem Zeichen, 133 MB). Zurückgerechnet auf den Stand
    davor und per Gegenprobe Zeichen für Zeichen bestätigt (52593 Zeichen, 562 Zeilen). Lehre: dieses Protokoll nur
    mit dem Edit-Werkzeug ändern, nie per Skript mit berechneten Grenzen.
  - Tunnel: Der Steuer-Socket ist weg (17:47), der Tunnel über Tor ist abgerissen. Vor dem Testen neu öffnen.
- OFFEN vor dem Testen, den Nutzer gefragt: 1. Ausnahme „GET nur ein Wert“ für Schlüssel + Datei-id. 2. Link wieder
  abrufbar oder nur einmal sichtbar (bestimmt die Spalte `share_key_hash`; deshalb die Tabelle noch nicht angelegt).
  3. Bezeichnung je Freigabe. 4. Löschvorgänge (Freigabe löschen, Galerie löschen) so bauen wie vorgeschlagen.
- NÄCHSTES nach den Antworten: Löschvorgänge, dann Test über den Tunnel (legt `gallery_share` in Postgres und das Feld
  `galleryShareKeyHashes` im Solr-Manager und in Solr an), dann die Oberfläche „Freigabe“. Für das Frontend fehlt Node
  auf dem Laptop.

## 2026-11-11 23:55 – Zweiter Rechner (Debian-Laptop) einrichten

- Ansage: „ich würde gern hier jetzt mein Repo klonen und einrichten, dass wir es hier auch pushen können, wenn wir
  unterwegs an was dran arbeiten. […] Schau mal das Ding durch, ob du damit was anfangen kannst und ob da noch weitere
  Dinge holen müssen. […] npm-dev und Spring […] Datenbank auf dem Pi […] SSH-Tunnel […] Ports von Solr und Postgres
  […] DynDNS [Adresse]“. Regeln gelten aus `Vollidiot/`.
- Rechner: Debian 13 (`microslop`), Projekt unter `~/Dokumente/coding/fullstackprojekt/gebieter9k` (Ordner mit „ie“).
- Vorgefunden: Klon sauber auf `origin/main`. `.env` und `gebiter9k.env` (gleich) und `setup.md` liegen im
  Projektordner statt in `code/.env` und `docu/setup.md`; `Vollidiot/` ist da, `.claude/` fehlt. Werkzeuge: Git und
  Java 25 da; es fehlen `gh`, nvm/Node, Tesseract, libheif, `~/.ssh`.
- Plan: 1. Abschnitte 4.3, 5.8, 5.15 der `setup.md`, `start.sh`, `vite.config.ts` lesen. 2. Dateien an ihren Platz
  (`code/.env`, `docu/setup.md`, chmod 600). 3. `.claude/settings.local.json` (Memory-Ordner `Vollidiot`). 4. Werkzeuge.
  5. SSH zum Pi über DynDNS (Adresse und Port: `setup.md` 5.8; Tunnel für Postgres, Solr, SFTP). 6. Git-Autor und `gh`-Anmeldung.
- Stand 2026-11-12 00:05:
  - ERLEDIGT: `code/.env` und `docu/setup.md` an ihrem Platz (600, von Git ignoriert), Duplikat `gebiter9k.env` gelöscht
    (war identisch). Git-Autor `codergod1337` + noreply nur für dieses Repo. Pi (LAN und DynDNS, Adresse und Port: `setup.md` 5.8) in
    `~/.ssh/known_hosts`, Fingerprint wie in `setup.md` 5.1; `~/.ssh/config` nicht angelegt (Regel). Dev-Zertifikat in
    `code/frontend/.cert`. `./mvnw clean compile` ok. Kontext-Test gegen den Pi ok (Profil `LAN`, SFTP-Host-Key geprüft).
    Tunnel über DynDNS mit Passwort getestet (Ports 19005/19009/19022, Solr 200, SFTP-Host-Key richtig), wieder zu.
    `docu/neuer-rechner.md`: nvm und `gh` für Debian ergänzt.
  - BLOCKIERT durch die Rechteprüfung von Claude Code, macht der Nutzer: `.claude/settings.local.json` (Memory-Ordner
    `Vollidiot`), nvm-Installation (Skript aus dem Netz). Braucht sudo, macht der Nutzer: `gh`, Tesseract, libheif.
  - OFFEN: danach `npm ci`, `gh auth login` + `gh auth setup-git`. Nichts committet; Nutzer (00:10): die
    Doku-Änderungen nicht pushen. Er testet den Tunnel selbst von zu Hause aus.
  - Vorfall: Beim Auflisten der `.env`-Schlüssel stand die Kommentarzeile mit dem Kennwort von `thomas` in der
    Tool-Ausgabe (der `sed` hat nur Werte nach `=` maskiert). Dem Nutzer gemeldet.

## 2026-11-11 23:35 – Anleitung für einen neuen Rechner ins Repo (fertig, auf GitHub)

- Ansage: „ist jetzt der Stand endlich auf Git? So komplett, dass wir loslegen können auf einem anderen Rechner. Also
  Doku hat ja hoffentlich alle Anleitungen drin, wie man das Ding initialisiert. Ja, nein, vielleicht.“
- Antwort: Nein. Der Code ist vollständig auf GitHub, aber die Anleitung (`docu/setup.md`, privat, mit echten
  Zugangsdaten) und `code/.env` sind bewusst nicht im öffentlichen Repo; ein frischer Klon hat keine Anleitung.
- Plan: `docu/neuer-rechner.md` schreiben, ohne Geheimes: was man installiert, was man von Hand mitnimmt (`code/.env`,
  `docu/setup.md`, `Vollidiot/`), Zertifikat des Dev-Servers, Backend und Frontend starten, Git und Push. Den Verweis
  in `code/frontend/vite.config.ts` darauf umstellen. Commit und Push.
- Stand 23:50: FERTIG. `docu/neuer-rechner.md` geschrieben (aus `setup.md` Abschnitt 4, `start.sh`, `vite.config.ts`,
  `.env.example`; ohne Zugangsdaten), `vite.config.ts` verweist darauf (nur Kommentar und Fehlermeldung des Dev-Servers,
  kein Bau auf dem Pi nötig). Die Schritte selbst habe ich auf keinem zweiten Rechner ausprobiert.
- OFFEN: Der Nutzer muss `code/.env`, `docu/setup.md` und `Vollidiot/` selbst auf den anderen Rechner bringen.

## 2026-11-11 23:00 – GitHub-Anmeldung über den Browser (fertig)

- Ansage: „Wir brauchen kein Access-Token […] Wir können uns ganz normal im Browser anmelden […] Mach das.“
- Plan: GitHub CLI (`gh`) über Homebrew installieren, `gh auth login --web` (Anmeldung im Browser mit Einmal-Code),
  `gh auth setup-git` (git nimmt für github.com den Zugang von `gh`), danach Push mit dem normalen `git` prüfen.
- Stand 23:25: FERTIG. `gh` 2.103.3 installiert (`brew install gh`), angemeldet als `codergod1337` über den Browser
  (Einmal-Code auf github.com/login/device; der erste Versuch scheiterte, weil der Nutzer den Code nicht sah und den Tab
  schloss, beim zweiten stand der Code vorher im Chat). `gh auth setup-git` hat in `~/.gitconfig` für github.com den
  Helfer `gh auth git-credential` eingetragen. Ab jetzt: einfach `git push`, ohne Schlüsselbund-Fenster.

## 2026-11-11 22:16 – Projekt nach GitHub (fertig, auf GitHub)

- Ansage: „ich habe jetzt auf GitHub ein Repo erstellt, da müssten wir jetzt unseren geistigen Erguss noch hinpushen.
  Kannst du die Git-Ignore vernünftig setzen, dass nur das an Code hochkommt, was wir brauchen. Also tendenziell würde
  ich gerne den Ordner Code und den Ordner Doku in Git pushen. Würde das Sinn machen?
  https://github.com/codergod1337/gebieter9k“
- Plan: 1. ansehen, was in `code/` und `docu/` liegt (Größen, fremde Vorlage, Bau-Ergebnisse). 2. Nach Geheimem suchen
  (`.env`, Zugänge in `setup.md`, Schlüssel, Zertifikate, persönliche Daten), nichts davon darf hoch. 3. `.gitignore`
  im Projektordner: nur `code/` und `docu/`, ohne Bau-Ergebnisse und Geheimes. 4. `git init`, Liste der Dateien prüfen,
  Commit, Remote, Push.
- Stand 22:40: Repository im Projektordner angelegt (`git init`, Zweig `main`), `.gitignore` im Projektordner, ein Commit
  mit 883 Dateien (4,9 MB), Remote `origin` = `https://github.com/codergod1337/gebieter9k.git`.
  - Im Repository: `code/` (Backend, Frontend, `compose.yaml`, `.env.example`, Solr-Configset) und `docu/`.
  - Draußen: `code/.env`, `docu/setup.md` (echte Passwörter und Schlüssel), `code/vorlage/` (eigenes Repository,
    3,5 GB), `node_modules`, `target`, `dist`, `.cert`, dazu alles außerhalb von `code/` und `docu/` (`mounts/`,
    `Vollidiot/`, `.claude/`).
  - Geprüft über genau die Dateien im Commit: kein Wert aus `code/.env` (Passwörter, Host-Key, TOTP-Schlüssel) und
    nicht das Kennwort des Servers; keine Schlüssel- oder Zertifikatsdateien; keine echte Mail-Adresse.
  - Autor des Commits: `codergod1337` mit der noreply-Adresse von GitHub, nur für dieses Repository gesetzt.
  - Das GitHub-Repo ist ÖFFENTLICH und war beim Prüfen leer.
  - PUSH NICHT ERFOLGT: `git push` blieb am macOS-Schlüsselbund hängen (wartet auf Freigabe bzw. Anmeldung am
    Bildschirm), ich habe ihn beendet; auf GitHub ist nichts angekommen. Der Nutzer schiebt selbst:
    `cd /Users/rottenapple69/dev/gebiter9k && git push -u origin main`.
- Stand 22:45: GEPUSHT. Ansage des Nutzers: Ich soll selbst pushen. Der Weg: `/usr/bin/git push` (das Git von Apple)
  mit Zeitgrenze. Der GitHub-Zugang liegt im macOS-Schlüsselbund; bei jedem Push fragt der Schlüsselbund am Bildschirm,
  bis der Nutzer „Immer erlauben“ klickt. Beim ersten Push wurde erlaubt: `main` auf GitHub steht auf dem ersten Commit
  (883 Dateien). Der zweite Push (nur dieser Protokoll-Stand) wurde im Dialog abgebrochen (Fehler -128); der Commit
  liegt lokal und geht mit dem nächsten Push mit.
- Stand 22:55: Auch der Protokoll-Commit ist gepusht, lokal und GitHub sind gleich. Geklärt: Der GitHub-Zugang liegt
  seit dem 2026-08-31 im Schlüsselbund (`github.com`, Account `codergod1337`); der Dialog beim Push will das
  Anmeldepasswort des Mac und „Immer erlauben“, nicht das GitHub-Passwort.
- OFFEN: seine Entscheidung, ob das Repo öffentlich bleibt; ob
  `mounts/nginx/conf/default.conf` mit hinein soll.

## 2026-11-11 20:52 – Markt: Kaufen (fertig, auf dem Pi; der Nutzer testet)

- Ansage (2026-11-11, steht seit dem Nachmittag als nächstes Stück): „Ich würde aber auch erst dafür sorgen, dass wir
  erstmal Memes hochladen können. Und auch kaufen können.“ Entschieden: Ein Kauf läuft nie ab; 90 % an den Verkäufer,
  10 % Marktgebühr verschwinden.
- Plan (nur dieses Stück; Nutzen, also Zähler herunter, kommt danach):
  1. Backend: `POST /api/shop-order` mit `{shopOfferId}` → `ShopOrderService.createShopOrder`, alles in einer
     Transaktion: Angebot läuft und zählt in EINER Anweisung hoch (`ShopOfferService`), Beleg `ShopOrder`, Punkte des
     Käufers ab und Anteil an den Verkäufer über `UsersPointBookingService` (neue Gründe `SHOP_PURCHASE`, `SHOP_SALE`),
     Besitz `UsersShopItem` in einer Anweisung (anlegen oder aufstocken). Abgelehnt (409): Angebot läuft nicht mehr,
     Punkte reichen nicht, eigener Artikel, schon dauerhaft im Besitz. Gebühr in der YAML
     (`gebiter.shop.market-fee-percent`).
  2. Die Artikel einer Rubrik kommen mit dem, was der Betrachter davon hat (`ShopItemForClient.ownUsersShopItem`).
  3. Frontend: an der Kachel je Angebot der Knopf „Kaufen“ → Popup zur Bestätigung (was, Preis, Punktestand vorher
     und nachher) → „Für x Punkte kaufen“; danach steht an der Kachel, was man hat. Kontobuch im Profil: Texte für die
     neuen Gründe.
  4. Pi-DB vor dem Start: Prüfregel `users_point_booking_booking_reason_check` mit den neuen Gründen neu anlegen.
  5. Doku: `entities/ShopOrder.md`, `UsersShopItem.md`, `ShopOffer.md`, `ShopItem.md`, `UsersPointBooking.md`,
     `konzept-shop.md`, `setup.md`; Notiz `shop-requirements`.
- Stand 21:05: FERTIG und auf dem Pi (Bau 21:00, Start 17,0 s, kein ERROR).
  - Backend neu: `shop/service/ShopOrderService`, `UsersShopItemService`, `shop/controller/ShopOrderController`,
    `shop/repository/ShopOrderRepository`, `UsersShopItemRepository`, `shop/dto/NewShopOrder`,
    `shop/ShopOrderRejectedException` (409). Geändert: `ShopOfferService` (`getShopOffer`,
    `increaseShopOfferPurchaseCount`), `ShopOfferRepository`, `ShopItemService` (`getShopItem`, Besitz in
    `resolveShopItems`), `ShopItemForClient`, `UsersPointBookingService` (`createShopPurchaseBooking`,
    `createShopSaleBooking`), `UsersPointBookingReason`, `GlobalExceptionHandler`, `application.yaml`.
  - Frontend neu: `shop/ShopOrder.ts`, `shop/useShopOrder.ts`, `shop/UsersShopItem.ts`, `market/BuyShopOfferPopup.tsx`.
    Geändert: `market/MarketCategoryTab.tsx`, `market/marketTexts.ts`, `shop/ShopItem.ts`, `users/UsersPointBooking.ts`.
  - Pi-DB: Prüfregel der Buchungsgründe erneuert.
  - Getestet per Wegwerf-Test gegen die Pi-DB (Rollback, Test gelöscht), siehe `entities/ShopOrder.md`. NICHT geprüft:
    Oberfläche im Browser, zwei wirklich gleichzeitige Käufe.
  - Nach dem Bau nur noch ein Kommentar geändert (`users/model/UsersPointBooking.java`, Javadoc): Mac und Pi
    unterscheiden sich in dieser einen Datei, geht mit dem nächsten Bau mit.
  - Beobachtung aus der Pi-DB: Es gibt genau einen User (332 Punkte), einen echten Artikel und ein echtes Angebot
    (50 Punkte, dauerhaft). Zum Kaufen im Browser braucht es einen zweiten User mit Punkten.
- OFFEN, als Nächstes: Nutzen (Zähler herunter). Davor steht laut Reihenfolge des Nutzers: Regel fürs Bearbeiten je
  FileClass festlegen, sobald Memes hochgeladen und gekauft werden können.

## 2026-11-11 20:38 – Markt: jede Rubrik hat genau eine FileClass, der Upload wählt sie nicht mehr (fertig, auf dem Pi; der Nutzer testet)

- Ansage: „ich würde in einer Rubrik, also eine Rubrik für den Markt, würde ich immer eine File-Class voraussetzen. Und
  dann kannst du dir nämlich auch schenken, dass man beim Upload diese File-Class nochmal extra wählen soll oder kann.
  Weil dann kann man das nämlich hart reincoden. Also wie gesagt, pro Rubrik im Markt erstmal das [eintragen]. Und dann
  kannst du das ans Upload-Skript quasi mitgeben, dass es immer drin ist.“
- Plan:
  1. Backend: `ShopCategory` bekommt das Pflichtfeld `fileClassKey` (anlegen und ändern prüfen, dass es die FileClass
     gibt). Der Upload in eine Rubrik setzt die FileClass im Backend aus der Rubrik, der Client schickt keine mehr.
  2. Die Zuordnungstabelle `ShopCategoryFileClass` (mehrere FileClasses je Rubrik) fällt damit weg: Entity, Repository,
     Service, beide Controller, Frontend-Typ und Hook, die Spalten „Markt: …“ im Tab „FileClass-Ziel“.
  3. Frontend: Rubrik anlegen mit Pflicht-Auswahl der FileClass, in der Tabelle der Rubriken änderbar; im Ablauf „neues
     Angebot“ keine Auswahl der FileClass mehr.
  4. Pi-DB im Bau-Skript: Spalte `shop_category.file_class_key` anlegen, aus `shop_category_file_class` füllen (`MEMES`
     → `MEME`, `PROFILE_BANNER` → `PROFILE_BANNER`), Pflicht setzen, Tabelle `shop_category_file_class` löschen.
  5. Doku: `entities/ShopCategory.md`, `entities/ShopCategoryFileClass.md` löschen, `ShopItem.md`, `README.md`,
     `konzept-shop.md`, `konzept-file-kern.md`, `setup.md`; Notizen `shop-requirements`, `upload-paths-per-purpose`.
- Stand 20:50: FERTIG und auf dem Pi (Bau 20:47, Start 16,3 s, kein ERROR).
  - Backend: `ShopCategory.fileClassKey` (Pflicht), `ShopCategoryService` (`createShopCategory` mit FileClass,
    `changeShopCategory` ändert Name und FileClass, neu `getFileClassKeyOfShopCategory`),
    `FileUploadService.uploadFileIntoShopCategory` setzt die FileClass der Rubrik in die Felder (was der Client schickt,
    zählt nicht). Gelöscht: `ShopCategoryFileClass` samt Repository, Service, zwei Controllern.
  - Frontend: Tab „Rubriken“ mit Spalte „FileClass“ (Klick ändert, `EditShopCategoryFileClassPopup`), „neue Rubrik“ mit
    FileClass als Pflicht (`NewKeyDisplayNamePopup` bekam `extraFields`); `FileUploadForm` kennt `fixedFileClass` (nur
    gezeigt, keine Auswahl); Markt nutzt es; Spalten „Markt: …“ im Tab „FileClass-Ziel“ entfernt. Gelöscht:
    `shop/ShopCategoryFileClass.ts`, `shop/useShopCategoryFileClass.ts`, `admin/fileclass/fileClassShopCategoryTexts.ts`.
  - Pi-DB: Spalte `shop_category.file_class_key` (Pflicht; `MEMES` → `MEME`, `PROFILE_BANNER` → `PROFILE_BANNER`),
    Tabelle `shop_category_file_class` gelöscht.
  - Getestet per Wegwerf-Test gegen die Pi-DB (Rollback, Test gelöscht): 15 Fälle, siehe `entities/ShopCategory.md`.
    NICHT geprüft: Oberfläche im Browser, ganzer Upload mit echter Datei.
  - Doku: `entities/ShopCategory.md`, `ShopItem.md`, `README.md`, `ShopCategoryFileClass.md` gelöscht, `konzept-shop.md`
    (Abschnitt 11), `konzept-file-kern.md` (Upload-Wege), `setup.md`.
- OFFEN, als Nächstes: Kaufen.

## 2026-11-11 18:12 – FileClass „Profile-Banner“ und Rubrik dazu im Markt (fertig, in der Pi-DB)

- Ansage: „Dann kannst du gleich nochmal eine neue File-Class anlegen. Die würde ich Profile-Banner nennen. Passend dazu
  kannst du auch direkt eine Rubrik dazu anlegen im Market.“
- Plan: FileClass `PROFILE_BANNER`, Anzeigename „Profile-Banner“, Badge, Endungen png, jpg, jpeg. Rechte: `USER` lesen;
  `MODERATOR` und `ADMIN` lesen + hochladen (Ansage vom selben Tag: Moderator oder Admin sollen im Markt hochladen
  können; wer sonst darf, hat der Nutzer nicht gesagt, er ändert es in der Matrix „FileClass-AR“). Rubrik
  `PROFILE_BANNER` „Profile-Banner“ und der Haken Rubrik × FileClass, damit „neues Angebot“ dort sofort geht. Alles über
  die Services (Wegwerf-Test mit Commit), kein Code, kein Bau.
- Nur FileClass und Rubrik: Das Banner im Profil selbst (Seitenverhältnis, Anlegen im Profil) ist nicht Teil davon.
- Stand 18:13: ANGELEGT in der Pi-DB (Wegwerf-Test mit Commit, danach gelöscht): FileClass `PROFILE_BANNER` (Platz 8,
  Badge Bordeaux/Neongelb mit Streifen, Symbol `card-image`, png/jpg/jpeg; `USER` L, `MODERATOR` LH, `ADMIN` LH),
  Rubrik `PROFILE_BANNER` „Profile-Banner“ (Platz 2), Haken `PROFILE_BANNER` × `PROFILE_BANNER`. Kein Code geändert,
  kein Bau nötig (keine Kopien im Speicher). Doku: `konzept-file-kern.md` („Erste FileClasses“),
  `entities/ShopCategoryFileClass.md`, `setup.md`.
- OFFEN, als Nächstes: Kaufen.

## 2026-11-11 18:01 – Markt: „neues Angebot“ als geführter Ablauf statt Felder pauschal im Tab (fertig, auf dem Pi; der Nutzer testet)

- Ansage (gekürzt): „Du kannst doch nicht dieses […] Angebot Hochlade-Interface pauschal in den Market Store packen […]
  Du musst doch das auf einen extra Knopf legen mit neues Angebot erstellen oder sowas. Du musst es geführt sein. Ich
  will als allererstes mal die Datei hochladen. Gucken, ob das überhaupt funktioniert. Wenn die Datei oben ist, dann
  sage ich ob es dauerhaft oder befristet ist. Bei befristet kann ich dann sagen, wann, ansonsten blendest du das erst
  gar nicht ein. Und dann, ob ich das so verkaufe, dass der User das dauerhaft nutzen kann, also unbegrenzt. Oder ob
  ich nur eine Anzahl an Nutzungen verkaufe. Da kannst du selber ein Wording überlegen […] entweder setze ich dann
  einen Haken bei unbegrenzt oder wenn nicht, dann kommt die Eingabe mit, wie oft darf es benutzen.“
- Umbau: Die Angebots-Box und die Upload-Maske verschwinden aus dem Tab der Rubrik. Dort steht oben rechts der Knopf
  „neues Angebot“ (wer in die Rubrik hochladen darf). Er öffnet ein Popup mit Schritten: (1) Datei hochladen (der
  globale Upload-Ablauf), (2) Laufzeit: dauerhaft oder befristet, „bis wann“ nur bei befristet, (3) Nutzung: Haken
  „unbegrenzt“, ohne Haken „wie oft“, (4) Preis, dazu nur ohne „unbegrenzt“ wahlweise eine Stückzahl; dann „Angebot
  erstellen“.
- Backend dazu: Der Upload in eine Rubrik legt wieder NUR den Artikel an (ohne Angebot). Neu `POST /api/shop-offer`:
  Angebot zu einem eigenen Artikel (Verkäufer oder ADMIN). Artikel ohne Angebot zeigen an der Kachel „noch kein
  Angebot“, der Verkäufer kann es von dort nachholen.
- Stand 18:09: fertig und auf dem Pi (Start 17,0 s, kein ERROR). Backend: `shop/ShopAccessDeniedException` (403 im
  `GlobalExceptionHandler`), `NewShopOffer` mit `fileDocumentId`, `ShopItemService.createShopOfferOfOwnShopItem`,
  `ShopOfferService.createShopOffer`, `ShopOfferController` (`POST /api/shop-offer`); Upload-Daten und
  `FileUploadFacts` wieder ohne Angebot. Frontend: `market/NewShopOfferPopup.tsx` (neu), `market/shopOfferInput.ts`
  (Prüfung je Schritt), `shop/useShopOffer.ts` (neu), `market/MarketUploadBox.tsx` (nur noch der Upload-Schritt),
  `market/MarketCategoryTab.tsx` (Knopf, Kachel-Fuß); `market/MarketOfferFields.tsx` gelöscht. Wegwerf-Test grün und
  gelöscht. Doku: `entities/ShopOffer.md` neu geschrieben, `ShopItem.md`, `konzept-shop.md` 11, `setup.md`. Notiz
  `guided-creation-flow` angelegt.
- NICHT geprüft: die Oberfläche (Popup, Schritte) und ein ganzer Upload mit echter Datei.
- OFFEN, als Nächstes: Kaufen.

## 2026-11-11 17:48 – Markt: Angebot gleich beim Hochladen, Rubrik nicht mehr „leer“ (fertig, auf dem Pi; der Nutzer testet den echten Upload)

- Ansage: „Aber jetzt fehlt doch noch das neue Entity, oder nicht? Ich muss ja jetzt den Market Angebote machen können.
  Sprich, ein Moderator oder ein Admin soll auf jeden Fall eine Datei hochladen können. Und zusätzlich gleich sagen
  können, was das Offer ist, also ob es temporär ist, ob es nur eine bestimmte Frist gibt, bestimmte Anzahl an
  Downloads, was der Preis ist, ob unbegrenzt oder irgendein anderes Limit. Das sehe ich jetzt noch nicht. […] ich finde
  es relativ leer und finde nichts, wie man was hinzufügen kann.“
- Damit ist meine alte Frage beantwortet: Das Hochladen im Markt legt das Angebot gleich mit an.
- Ursache für „leer“: Der Haken „Markt: Memes“ an `MEME` fehlte, ohne ihn zeigt der Tab der Rubrik keine Upload-Maske.
  Ich setze ihn selbst und zeige im Tab künftig einen klaren Hinweis, wenn in einer Rubrik nichts hochgeladen werden
  kann.
- Plan: (1) Backend: `NewShopOffer` im Teil `data` des Markt-Uploads, vor dem ersten Byte geprüft; nach dem Einchecken
  entstehen Artikel UND Angebot in einer Transaktion; `ShopOfferService`, `ShopOfferRepository`; die laufenden Angebote
  kommen mit den Artikeln einer Rubrik zum Client. (2) Frontend: über der Upload-Maske im Markt die Felder des Angebots
  (Preis, dauerhaft oder Anzahl Nutzungen, Frist, Stückzahl), an jeder Kachel das Angebot. (3) Haken setzen, Test, Pi.
- Kaufen kommt danach.
- Stand 17:51: Backend fertig und kompiliert: `shop/dto/NewShopOffer`, `shop/repository/ShopOfferRepository`,
  `shop/service/ShopOfferService` (`requireValidNewShopOffer`, `createShopOfferOfUploadedShopItem`,
  `getRunningShopOffersByShopItemId`); `FileUploadIntoShopCategoryData` und `FileUploadFacts` tragen das Angebot;
  `ShopItemService.prepareShopCategoryUpload` prüft es vor dem ersten Byte, `createShopItemOfUploadedFile` legt Artikel
  und Angebot in einer Transaktion an; `ShopItemForClient` hat `runningShopOffers`. Regel aus der Ansage vom 2026-11-10:
  mit Stückzahl kein dauerhafter Kauf. Als Nächstes das Frontend (Angebotsfelder über der Upload-Maske, Angebot an der
  Kachel, Hinweis statt leerer Rubrik), dann Haken `MEMES` × `MEME` setzen, Test, Pi.
- Stand 17:55: Frontend fertig (`shop/ShopOffer.ts`, `market/MarketOfferFields.tsx`, `market/shopOfferInput.ts`,
  `market/shopOfferSummary.ts`; `MarketUploadBox`, `MarketCategoryTab`, `useShopItem`, `ShopItem.ts` angepasst;
  `gallery/GalleryImageTile.tsx` hat neu den optionalen Fuß `footer`). Wegwerf-Test grün und gelöscht. Haken `MEMES` ×
  `MEME` in der Pi-DB GESETZT. Auf dem Pi gebaut (Start 17,1 s, kein ERROR). Doku nachgezogen: `entities/ShopOffer.md`,
  `ShopItem.md`, `ShopCategoryFileClass.md`, `konzept-shop.md` 11, `setup.md`.
- NICHT geprüft: ein ganzer Upload mit echter Datei und die Oberfläche (ich kann mich nicht anmelden).
- OFFEN, als Nächstes: Kaufen (Plan steht im Eintrag „Markt Stück 3“ weiter unten).

## 2026-11-11 17:09 – Markt Stück 3: Memes in eine Rubrik hochladen (fertig, auf dem Pi; der Nutzer testet den echten Upload)

- Ansage: „Ich würde aber auch erst dafür sorgen, dass wir erstmal Memes hochladen können. Und auch kaufen können.“
- Plan (wie der Galerie-Upload gebaut ist): neuer Upload-Weg `FileUploadService.uploadFileIntoShopCategory` über dem
  gemeinsamen Kern; `data` nennt die Rubrik und die Felder; geprüft: Rubrik gibt es, FileClass ist in der Rubrik erlaubt
  (`ShopCategoryFileClass`), Schalter „Hochladen“. Nach dem Einchecken entsteht der Artikel (`ShopItem`). Endpunkt
  `POST /api/shop-item/upload`; der Pfad muss in die Upload-Liste der nginx-`default.conf`. Frontend: Hochladen im Tab
  der Rubrik über den globalen Upload-Ablauf, darunter die Artikel der Rubrik als Kacheln mit Vorschau.
- Kaufen (Stück 4) kommt danach als eigener Eintrag.
- Stand 17:12: Backend fertig und kompiliert: `FileUploadService.uploadFileIntoShopCategory` (Kern bekommt
  `shopCategoryKey`, `FileUploadFacts.shopCategoryKey`), `file/dto/FileUploadIntoShopCategoryData`,
  `shop/service/ShopItemService` (`prepareShopCategoryUpload`, `createShopItemOfUploadedFile`, `resolveShopItems`),
  `shop/repository/ShopItemRepository`, `shop/controller/ShopItemController` (`POST /api/shop-item/upload`,
  `POST /api/shop-item/resolve`), `shop/dto/ShopItemForClient`, `ShopItemResolveRequest`; `ShopItem` hat neu
  `sellerUsersGuid` (Spalte `seller_users_guid`, darf NULL sein, Hibernate legt sie an). nginx: `shop-item/upload` steht
  in der Upload-Liste von `mounts/nginx/conf/default.conf` (muss mit auf den Pi, vorher `nginx -t`).
  Dateien im Markt sind für jeden Angemeldeten sichtbar (`visibility` AUTHENTICATED).
- Als Nächstes das Frontend: `shop/ShopItem.ts`, `shop/useShopItem.ts`, `market/MarketUploadBox.tsx`, Artikel als
  Kacheln im Tab der Rubrik. Dann Test, Bau auf dem Pi (mit nginx), Doku.
- Stand 17:18: Frontend fertig (`shop/ShopItem.ts`, `shop/useShopItem.ts`, `shop/shopItemViewCacheScope.ts`,
  `market/MarketUploadBox.tsx`, `market/MarketCategoryTab.tsx` neu geschrieben). Wegwerf-Test grün und gelöscht (ohne
  echte Datei: 404/400/403, Artikel anlegen, auflösen). Auf dem Pi gebaut mit neuer nginx-Datei (`nginx -t` ok), Start
  16,8 s, kein ERROR, 22 MB an den neuen Upload-Pfad kommen durch. Doku nachgezogen: `entities/ShopItem.md`,
  `konzept-shop.md` 11, `konzept-file-kern.md` 9.6, `konzept-navigation.md` 4, `setup.md`.
- NICHT geprüft: ein ganzer Upload mit echter Datei bis zur Kachel (ich kann mich nicht anmelden). Der Nutzer muss
  vorher im Tab „FileClass-Ziel“ den Haken „Markt: Memes“ an `MEME` setzen.
- OFFEN, als Nächstes (noch nicht begonnen): Stück 4 Kaufen. Geplant: Angebot je Artikel anlegen (Verkäufer, im
  kleinen Popup an der Kachel: Preis, dauerhaft oder Anzahl Nutzungen, bis wann, Stückzahl), Kaufen in einer
  Transaktion (Angebot läuft, Stückzahl in einer Anweisung hochzählen, Punkte des Käufers ab, 90 % an den Verkäufer,
  10 % Marktgebühr verschwinden, Beleg `ShopOrder`, Besitz `UsersShopItem`). Achtung: neue Buchungsgründe im
  Kontobuch brauchen vor dem Deploy die neue Prüfregel an `users_point_booking.booking_reason` in der Pi-DB.

## 2026-11-11 16:56 – FileClass-Rechte: Lesen, Bearbeiten, Hochladen; FileClass MEME (fertig, auf dem Pi)

- Ansage (gekürzt): „du solltest die File Class überarbeiten, dass wir da lesen, editieren und hochladen haben als
  Felder […] dann ist es von der File Class abhängig, ob das jeder User darf, also per se hochladen oder nicht. […] Und
  du kannst auch noch die File Class Meme hochladen oder erstellen. Da ein nettes Badge und da dann auch die Rechte,
  also Memes sollte jeder hochladen dürfen. […] bei editieren würde ich beides reinschreiben. Entweder ist es dann ein
  Access Role Key oder aber […] wenn wir halt einen Autor haben, dann ist der der Einzige, der da editieren soll und
  darf. […] das gilt eigentlich bei allen File Classes, die User hochladen dürfen. […] Ich würde aber auch erst dafür
  sorgen, dass wir erstmal Memes hochladen können. Und auch kaufen können. Und dann gucken wir immer noch, wer an
  welcher Stelle dann sinnvollerweise das standardmäßig editieren darf und wer nicht.“
- Reihenfolge daraus: (1) Stufen der FileClass-Rechte trennen: Lesen, Bearbeiten, Hochladen (heute nur Lesen und
  Schreiben), (2) FileClass `MEME` mit Badge, hochladen darf jeder User, (3) Memes im Markt hochladen, (4) kaufen,
  (5) erst danach festlegen, wer wo standardmäßig bearbeiten darf. Meine frühere Frage 1 (Angebot gleich beim
  Hochladen) ist damit nicht beantwortet, ich entscheide beim Bauen und sage es.
- So gebaut: `FileClassAccessRole` hat statt `accessLevel` (READER/WRITER) drei Schalter `readGranted`, `editGranted`,
  `uploadGranted`; das Enum `FileClassAccessLevel` ist gelöscht. Bearbeiten und Hochladen schließen Lesen ein (Service).
  Hochladen prüft `uploadGranted`. `editGranted` wird gespeichert, aber noch NICHT ausgewertet (Ansage: erst hochladen
  und kaufen, dann die Regel fürs Bearbeiten); bis dahin bearbeitet der Autor wie bisher. Im Solr-Dokument bleiben die
  Schreibrollen (`writerAccessRoleKeys`) die Rechte mit „Hochladen“.
- ACHTUNG Pi-DB, noch NICHT gemacht: Tabelle `file_class_access_role` braucht die drei neuen Spalten; die alte Spalte
  `access_level` muss weg. Plan in zwei Schritten, damit das laufende Backend nicht bricht: (A) vor dem Test die drei
  Spalten anlegen und aus `access_level` füllen (READER → lesen; WRITER → lesen + hochladen), `access_level` darf NULL
  sein; (B) direkt vor dem Start des neuen Backends noch einmal füllen, dann `access_level` löschen.
- Stand 16:59: Backend umgestellt und kompiliert (`file/model/FileClassAccessRole.java`,
  `file/service/FileClassAccessRoleService.java`, `file/controller/FileClassAccessRoleAdminController.java`,
  `file/service/FileUploadService.java`). Als Nächstes das Frontend: `file/FileClassAccessRole.ts`,
  `file/useFileClassAccessRole.ts`, `admin/fileclass/FileClassAccessRoleMatrixTab.tsx`, `admin/fileclass/FileClassTab.tsx`,
  `gallery/GalleryUploadBox.tsx`, `filemanager/upload/FileUploadTab.tsx`, `filemanager/files/FileDocumentListTab.tsx`.
- Stand 17:04: Frontend umgestellt, Typprüfung ohne Fehler (Matrix „FileClass-AR“ mit Pinseln ·, L, LH, LB, LBH; Tab
  „FileClass“ mit Spalten Lesen, Bearbeiten, Hochladen; Texte in `admin/fileclass/fileClassAccessTexts.ts`).
- Pi-DB Schritt A ERLEDIGT: `file_class_access_role` hat `read_granted`, `edit_granted`, `upload_granted`; die 24
  vorhandenen Zeilen sind gefüllt (READER → lesen; WRITER → lesen + hochladen; bearbeiten überall aus). `access_level`
  steht noch und darf NULL sein. Schritt B (Spalte löschen, Vorgaben der neuen Spalten entfernen) läuft im Bau-Skript
  zwischen Bauen und Starten.
- FileClass `MEME` ANGELEGT (über die Services, Wegwerf-Test mit Commit, danach gelöscht): Platz 7, Anzeigename „Meme“,
  Badge diagonal Gelb → Orange mit Punkten, Glanz, lachendes Smiley; Endungen png, jpg, jpeg; USER, MODERATOR,
  FILE_MANAGER, ADMIN: lesen + hochladen, bearbeiten aus. Die Rubrik des Nutzers heißt `MEMES` („Memes“); den Haken
  „Markt: Memes“ an `MEME` setzt der Nutzer selbst im Tab „FileClass-Ziel“ (nicht von mir gesetzt).
- Stand 17:07: Auf dem Pi gebaut, Schritt B gelaufen (`access_level` gelöscht; 28 Zeilen: 28 lesen, 0 bearbeiten, 27
  hochladen), Start 16,6 s, kein ERROR, neuer Stand im Bundle. Doku nachgezogen: `entities/FileClassAccessRole.md`,
  `entities/README.md`, `konzept-file-kern.md` (9.4, 9.5, 9.6, „Erste FileClasses“), `konzept-shop.md`,
  `entities/ShopCategoryFileClass.md`, `setup.md`. Nicht angefasst: die Beschreibungen der Solr-Felder
  (`writerAccessRoleKeys` heißt dort weiter „Schreibrollen“), ältere Konzepte mit dem Wort „Schreibrolle“.
- OFFEN, als Nächstes (Ansage: „erstmal Memes hochladen können. Und auch kaufen können“): Stück 3 Hochladen in eine
  Rubrik des Markts, Stück 4 Angebot und Kaufen. Danach erst die Regel fürs Bearbeiten (mein Vorschlag steht im
  Bericht an den Nutzer: Schalter „Bearbeiten“ je Recht = jede Datei der FileClass; dazu an der FileClass ein
  Schalter „Autor bearbeitet seine Datei“).

## 2026-11-11 16:40 – Markt: Kachel, Rubriken als Ziel einer FileClass, Hochladen (Stück 1 und 2 fertig, auf dem Pi; Stück 3 offen)

- Ansage: „Weil es dann auch eine Kachel machen mit Marketplace oder Market Store oder irgendwie sowas. Wo wir dann die
  Rubriken schon mal anzeigen können. Und eventuell auch Dinge dazu hochladen können. Weil pro Rubrik würde ich auch
  noch festlegen, welche File-Classes da hochgeladen werden dürfen. Sprich, wir brauchen eine Verknüpfung zwischen
  File-Class-Destination und Rubrik. Dass ich in der File-Class die Rubriken als Destination hinzufügen kann. Und dann
  würde ich quasi dort mit einem schönen Interface Dinge oder Angebote hochladen wollen oder erstellen wollen, dass die
  andere User dann kaufen können.“
- Damit ist Frage 1 beantwortet: Die Datei eines Artikels kommt über einen eigenen Upload-Weg im Markt herein, je
  Rubrik mit eigenen FileClasses.
- Stücke in dieser Reihenfolge: (1) Kachel und Modul „Gebietermarkt“ mit den Rubriken, (2) Rubrik als Ziel einer
  FileClass (Verknüpfung, Admin-Matrix), (3) Hochladen in eine Rubrik (eigener Endpunkt, Datei + Artikel),
  (4) Angebot zu einem Artikel, (5) Kaufen.
- Entschieden beim Lesen (meine Wahl, dem Nutzer zu sagen): Die Zuordnung steht in einer eigenen Tabelle
  `shop_category_file_class` (`ShopCategoryFileClass`: Rubrik + FileClass), nicht als neue Spalte an
  `file_class_destination_assignment`. Grund: Das Ziel dort ist ein festes Enum mit eindeutigem Paar; eine Rubrik als
  dritte, meist leere Spalte bräuchte zwei Handgriffe an der Pi-DB (Eindeutigkeit, Prüfregel des Enums). In der
  Oberfläche stehen die Rubriken trotzdem als weitere Spalten im Tab „FileClass-Ziel“ neben „Galerie“.
- Stand 16:42: Backend für Stück 2 fertig und kompiliert: `shop/model/ShopCategoryFileClass`, Repository, Service
  (`ShopCategoryFileClassService`), `ShopCategoryFileClassController` (GET Liste) und `…AdminController` (POST, GET je
  id, DELETE), dazu `ShopCategoryService.existsShopCategory`. Als Nächstes das Frontend: Typ und Hook in `src/shop/`,
  Spalten je Rubrik in `admin/fileclass/FileClassDestinationTab.tsx`, neues Modul `src/market/` mit Kachel und Route.
- Stand 16:45: Frontend fertig, Typprüfung ohne Fehler: `shop/ShopCategoryFileClass.ts`, `useShopCategoryFileClass.ts`;
  Rubrik-Spalten in `admin/fileclass/FileClassDestinationTab.tsx` (Texte `fileClassShopCategoryTexts.ts`); Modul
  `market/` (`Market.tsx`, `MarketStartTab.tsx`, `MarketCategoryTab.tsx`, `marketPaths.ts`, `marketTexts.ts`), Kachel
  in `home/Home.tsx`, Routen `/market` und `/market/category/<Key>` in `App.tsx`. Wegwerf-Test gegen die Pi-DB grün und
  gelöscht; Hibernate hat `shop_category_file_class` angelegt (leer). In `shop_category` steht eine Rubrik des Nutzers.
- Als Nächstes: sauber bauen, auf den Pi, prüfen, Doku (`entities/ShopCategoryFileClass.md`, `ShopCategory.md`,
  `konzept-shop.md` 11, `konzept-navigation.md` 4, `setup.md`).
- Stand 16:47: Stück 1 (Kachel und Modul „Gebietermarkt“) und Stück 2 (Rubrik als Ziel einer FileClass) sind auf dem Pi
  gebaut und geprüft (Start 16,9 s, kein ERROR, neue Endpunkte ohne Anmeldung 401, neuer Stand im Bundle). Doku
  nachgezogen: `entities/ShopCategoryFileClass.md` (neu), `entities/ShopCategory.md`, `entities/README.md`,
  `konzept-shop.md` 11, `konzept-navigation.md` 4, `konzept-file-kern.md` 9.6, `setup.md` 5.16.
- NICHT begonnen: Stück 3, Hochladen in eine Rubrik. Plan steht in `konzept-shop.md` 11 unter „Nächste Stücke“. Der
  Nutzer soll erst Kachel und Spalten ansehen (ich sehe die Oberfläche nicht).

## 2026-11-11 16:20 – Administration: User anlegen (fertig, auf dem Pi)

- Ansage: „Wo soll das vielleicht im Admin-Modul auch noch ein User hinzufügen […] da will ich den New Entity-Button
  für einen User und dann legen wir auch gleich ganz akkurat wie beim Registrieren auch mit ID Passwort ist aber
  optional, Standard ist ansonsten das gehashte 123 und noch keine 2FA, das muss dann der User selber machen.“
- So verstanden: im Tab „User“ der Administration oben rechts „neuer User“, kleines Popup mit denselben Angaben wie die
  Registrierung, dazu die GUID („ID“) als Kann-Feld. Passwort leer → Standard `123` (gehasht wie im Frontend, dann
  BCrypt), der Wert steht in der YAML. Keine 2FA: Der User richtet die Authenticator-App bei der ersten Anmeldung ein.
- Der Markt wartet solange: Frage 1 (wie kommt die Datei eines Artikels herein) ist noch offen.
- Stand 16:24: Code fertig, kompiliert, Typprüfung ohne Fehler. Backend: `users/dto/NewUsers.java` (neu),
  `UsersService.createUsersWithPassword` (neu, ADMIN, eine Transaktion), `UsersAdminController.createUsers` nimmt jetzt
  `NewUsers`, YAML `gebiter.users.start-password`. Frontend: `admin/users/NewUsersPopup.tsx`, `newUsersTexts.ts` (neu),
  Knopf in `admin/users/UsersTab.tsx`, Typ `NewUsers` in `users/Users.ts`. Als Nächstes: Wegwerf-Test gegen die Pi-DB,
  Doku (`entities/Users.md`, `UsersCredential.md`), Bau auf dem Pi.
- Stand 16:26: Wegwerf-Test gegen die Pi-DB grün und gelöscht (Rollback, kein Test-User übrig). `entities/Users.md`
  nachgezogen. Lokal sauber gebaut. Jetzt Bau auf dem Pi (Backend und Frontend, wie setup.md 5.16).
- Stand 16:28: Auf dem Pi gebaut und geprüft (Start 16,3 s, kein ERROR, `/api/admin/users` ohne Anmeldung 401, neuer
  Stand im Bundle). `setup.md` nachgezogen (Tabelle der Zugänge, Eintrag in 5.16). Nichts mehr offen an diesem Schritt.
  Im Browser hat es noch niemand gesehen: Der Nutzer schaut selbst (ich kann mich wegen der Authenticator-App nicht
  anmelden).
- Als Nächstes: zurück zum Markt, Frage 1 ist offen (wie kommt die Datei eines Artikels herein).

## 2026-11-11 14:41 – Markt: Rubriken im Shop-Manager (fertig, auf dem Pi)

- Ansage: „Nein, Kauf soll nicht ablaufen. Was man hat, hat man, bis man es benutzt hat. Nur die Shop-Einträge, also die
  Angebote im Shop“ (laufen ab). Zu den Feldern der fünf Klassen kam kein Einwand.
- Plan: `ShopCategory` von vorn bis hinten: Repository, Service, Admin-Controller `/api/admin/shop-category`, Tab
  „Rubriken“ im Modul „Achievements & Markt“, Doku, dann Bau auf dem Pi (dabei legt Hibernate die fünf Tabellen an).
  Kein Löschen einer Rubrik: Das gehen wir vorher gemeinsam durch.
- Stand 14:44: Backend fertig und kompiliert: `shop/repository/ShopCategoryRepository`, `shop/service/ShopCategoryService`,
  `shop/controller/ShopCategoryAdminController` (POST, GET je Key, PUT, PUT `/listing-position`) und
  `ShopCategoryController` (GET Liste). Als Nächstes das Frontend: `src/shop/` (Typ, Hook),
  `src/achievementmanager/shopcategory/` (Tab wie der Tab „AR“: Bearbeiten in der Zeile, Anlegen im Popup), Tab und
  Route eintragen. Danach Test, Doku, Bau auf dem Pi.
- Stand 14:48: Frontend fertig (`src/shop/ShopCategory.ts`, `useShopCategory.ts`,
  `src/achievementmanager/shopcategory/ShopCategoryTab.tsx`, `shopCategoryTexts.ts`, `shopCategoryPaths.ts`; Tab in
  `AchievementManager.tsx`, Route in `App.tsx`), `npx tsc -b` ohne Fehler. Wegwerf-Test gegen die Pi-DB grün und
  gelöscht (mit Rollback). Dabei hat Hibernate die fünf Tabellen in der Pi-DB angelegt (`shop_category`, `shop_item`,
  `shop_offer`, `shop_order`, `users_shop_item`), alle leer. Achtung: Maven gegen den Pi nur ohne Sandbox starten,
  sonst bekommt Java „No route to host“.
- Stand 14:51: Auf dem Pi gebaut und geprüft (Start 17,1 s, kein ERROR, neue Endpunkte ohne Anmeldung 401, neuer Stand
  im Bundle). Doku nachgezogen: `docu/entities/ShopCategory.md` (Endpunkte, Verwendung, Test), Stand in den vier
  anderen Entity-Dokus, `konzept-shop.md` Abschnitt 11, `setup.md` 5.16. Nichts mehr offen an diesem Schritt.
- Als Nächstes (noch nicht begonnen, wartet auf die Ansage des Nutzers): Artikel anlegen, also eine Datei aus dem Kern
  FILE in eine Rubrik stellen. Dafür fehlt die Entscheidung, über welchen Weg die Datei hereinkommt (eigene FileClass
  und eigenes Ziel für Markt-Artikel, `upload-paths-per-purpose`).

## 2026-11-11 14:21 – Markt: Klassen anlegen (fertig)

- Ansage: „Dann würde ich sagen, bauen wir jetzt einfach mal die Dinge, die jetzt zu bauen sind. […] Dass wir erstmal
  den Shop machen. Die File-Class-Rechte updaten. Und uns dann die ganze Geschichte angucken.“
- Davor die Frage: Reichen `ShopCategory`, `ShopItem`, `ShopOffer`? Der Artikel ist immer eine Datei im Kern FILE (id).
  Ein Kauf gilt dauerhaft oder für eine Anzahl Nutzungen. Ein Angebot steht dauerhaft, bis zu einem Datum oder nur in
  einer Stückzahl im Markt. Das Angebot verschwindet irgendwann; was der User hat, bleibt mit seinen Nutzungen
  (losgelöst). Eine Entity verwaltet alles, was ein User zur Verfügung hat.
- Plan: fünf Klassen im Paket `de.gebiter.shop`: `ShopCategory`, `ShopItem`, `ShopOffer`, `UsersShopItem` (je User und
  Datei: dauerhaft ja/nein, restliche Nutzungen; zeigt auf die Datei, nicht aufs Angebot), `ShopOrder` (Beleg des Kaufs).
  Erst nur die Klassen und kompilieren, kein Start gegen die Pi-DB, damit keine Tabellen entstehen, bevor die Felder
  besprochen sind.
- Stand 14:27: Die fünf Klassen liegen in `code/backend/src/main/java/de/gebiter/shop/model/`
  (`ShopCategory`, `ShopItem`, `ShopOffer`, `UsersShopItem`, `ShopOrder`). `./mvnw -q -o -DskipTests clean compile`
  läuft ohne Fehler. Sonst ist im Code nichts geändert.
- Doku dazu: `docu/entities/ShopCategory.md`, `ShopItem.md`, `ShopOffer.md`, `UsersShopItem.md`, `ShopOrder.md`,
  Einträge in `docu/entities/README.md`, Abschnitt 11 in `docu/konzept-shop.md` (Tabellen und Beispiel mit Bob).
- NICHT gemacht: kein Start des Backends, kein Bau auf dem Pi. In der Pi-DB gibt es die fünf Tabellen noch nicht; sie
  entstehen beim ersten Start (Hibernate). Erst die Felder besprechen, sonst bleiben Spalten als Leichen zurück.
- Bewusst weggelassen, kommt später: Verkäufer am Artikel (Verkauf durch User, 10 % Gebühr), Protokoll je Nutzung.
- Rückfrage 1 beantwortet (Nutzer): Ein Kauf läuft nie ab, nur die Angebote im Markt.
- Als Nächstes, nach dem Ja des Nutzers zu den Feldern: Rubriken im Shop-Manager (Repository, Service,
  Admin-Controller, Tab im Modul „Achievements & Markt“), dann Artikel, Angebote, Kaufen.

## 2026-11-11 14:07 – Absturz von VS Code, Stand geprüft (fertig)

- Der Mac lief durch, nur VS Code wurde kurz vor 14:06 beendet. Sitzung davor:
  `36c37ac6-9f8f-4819-b7d2-72cb8d8fdd0d`.
- Letzter Bau auf dem Pi um 03:37 (Admin-Konto nur mit `FORCE_ADMIN`, `FOTO_ART`, Texte der Stimmen). Um 07:00 die
  Liste für die Suche notiert.
- Danach wurde nichts geschrieben. Welcher Umbau lief, ist unbekannt; der Nutzer weiß es auch nicht mehr.
- Geprüft: Frontend (`npx tsc -b`) und Backend (`./mvnw -q -o compile`) ohne Fehler. Mac und Pi gleich (745
  Quelldateien, SHA-256). Der Pi antwortet (Startseite 200, `/api/file-cheer` ohne Anmeldung 401).
