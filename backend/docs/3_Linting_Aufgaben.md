# 3 Linting – Aufgaben

## 1 Code Analyse durchführen

SonarQube läuft über `local/compose.yaml`. `make linting` führt die Tests aus, kopiert die Java-Libraries und startet SonarScanner. Der Token wird ausschliesslich über die Umgebungsvariable `SONAR_TOKEN` übergeben. Anleitung: `3_Linting.md`.

| Kennzahl | Standardprofil (core) | Comprehensive |
| --- | ---: | ---: |
| Backend: Bugs / Vulnerabilities / Code Smells | 0 / 0 / 0 | 0 / 0 / 18 |
| Frontend: Bugs / Vulnerabilities / Code Smells | 0 / 0 / 2 | 0 / 0 / 7 |
| Line Coverage (Backend insgesamt) | 96,4 % | 96,4 % |
| Branch Coverage | 100 % | 100 % |
| Kombinierte Coverage-Anzeige | 96,8 % | 96,8 % |

Die beiden Standardbefunde liegen in `frontend/src/app/grades/grade.service.ts:15` und `frontend/src/app/subjects/subject.service.ts:10`: ineffiziente reguläre Ausdrücke (typescript:S8786).

Für alle analysierten Sprachen (Java, TypeScript, Web/HTML, CSS) wurde Sonar way comprehensive zugewiesen. Die 18 Backendbefunde umfassen auch die Java-Tests. Tests und beide Analysen wurden erneut ausgeführt; 71 Tests erfolgreich, serverseitige Verarbeitung SUCCESS.

## 2 Backendbefunde korrigieren

Alle 18 Ausgangsbefunde werden korrigiert; keiner wird unterdrückt oder als akzeptiert markiert.

| Regel / Anzahl | Betroffene Stellen | Entscheidung und Begründung |
| --- | --- | --- |
| S116 / 3 | Grade.Id, Grade.Comment, Subject.Id | Java-Namenskonvention: id und comment. Kommentar über Getter/Setter kapseln; Datenbankspalten bleiben gleich. |
| S1135 / 2 | Grade: Datum und Gewicht als TODO | Auskommentierte Feature-Pläne entfernen. Datum und Gewicht sind nicht implementiert und werden in dieser Aufgabe bewusst nicht ergänzt. |
| S1128 / 2 | GradeController: IOException; GradeService: Map | Ungenutzte Imports entfernen. |
| S9438 / 3 | GradeController.service; GradeService.repository, unusedCounter | Benötigte Abhängigkeiten final machen; unusedCounter vollständig entfernen. |
| S1068 / 1 | GradeService.unusedCounter | Kein produktiver Zweck: entfernen. |
| S106 / 1 | GradeService.create | Parametrisierten SLF4J-Debug-Logger einsetzen. |
| S1481 und S1854 / je 1 | GradeService.unusedVariable | Ungenutzte Variable und Zuweisung entfernen. |
| S125 / 1 | GradeService.average (auskommentiert) | Toten Code entfernen; Git bewahrt die Historie. |
| S5778 / 3 | SubjectRepositoryTest: Duplikat und null; SubjectPostgresTest: Duplikat | Testobjekt vor der Assertion erstellen. Nur der Repository-Aufruf darf die erwartete Exception auslösen. |

Zusätzlich wurde die rohe List in GradeService.findAll durch eine typisierte Stream-Abbildung ersetzt und DEFAULT_COMMENT als Konstante deklariert. Nach der Kapselung des Kommentars meldete die Zwischenanalyse zwei neue Hinweise (S1068/S1450); der passende Getter beseitigt diese. Der bestehende Integrationstest prüft nach flush/clear, dass der Standardkommentar tatsächlich gespeichert und wieder gelesen wird.

Der bereits in Software Tests, Aufgabe 4, entdeckte Fehler war der **leere catch-Block in GradeService.create** (S108). Er verschluckte Repository-Exceptions und meldete dem Aufrufer scheinbar Erfolg. Der Block wurde damals entfernt; Exceptions werden weitergegeben.

Ergebnis der abschliessenden Comprehensive-Analyse: **0 Backendbefunde**, weiterhin 7 Frontendbefunde. Alle 71 Tests erfolgreich. Line Coverage 96,3 %, Branch Coverage 100 %, Quality Gate OK.

## 3 Tests oder Code Analyse?

- **Test findet den konkreten Verhaltensfehler:** Wenn repository.save eine Exception auslöst, muss GradeService sie an den Aufrufer weitergeben. Ein Exception-Test belegt diese Eigenschaft. SonarQube erkennt zwar einen leeren catch-Block; würde derselbe Fehler etwa durch einen kommentierten catch mit Rückgabe eines scheinbaren Erfolgs verdeckt, müsste eine passende statische Regel den fachlichen Vertrag erst kennen. Ein weiterer Beispielvertrag ist die erwartete Rundung von 4.236 auf 4.24 statt Abschneiden auf 4.23.
- **Statische Analyse findet den Wartbarkeitshinweis:** Ein ungenutzter Import (GradeController: IOException) ändert kein Laufzeitverhalten. Ein Verhaltenstest bemerkt ihn deshalb nicht; SonarQube meldet S1128.

Tests führen ausgewählte Eingaben und Fehlerfälle aus und prüfen den erwarteten Vertrag. Statische Analyse betrachtet Quellcodestrukturen ohne diese Ausführung und findet unter anderem Konventions- und Wartbarkeitsprobleme. Beide haben Grenzen: Tests decken nicht jede Eingabe ab, und ein regelkonformer Code kann fachlich falsch sein. «Nur» beschreibt hier die konkreten Beispiele, keine grundsätzliche Unmöglichkeit für jedes denkbare Werkzeug.

## 4 Zugangsdaten im Code

Die vorgegebene AdminConfig wurde vorübergehend exakt mit dem Beispielpasswort ergänzt und analysiert. SonarQube meldete **zwei Vulnerabilities nach java:S2068 – Credentials should not be hard-coded**: an der PASSWORD-Deklaration (Zeile 8) und beim Passwortvergleich (Zeile 11). Meldung: «'PASSWORD' detected in this expression, review this potentially hard-coded password.» bzw. dieselbe Meldung mit «password».

Das Quality Gate war **ERROR**, weil `new_violations=2` bei erlaubten 0 lag. Der Scanner selbst lief erfolgreich: Ein erfolgreicher Scan bedeutet nicht automatisch ein bestandenes Quality Gate.

Der Korrekturvorschlag der Regel: Zugangsdaten aus einer nicht eingecheckten Konfiguration, einer Datenbank oder einem Secret Manager beziehen. Bereits veröffentlichte echte Zugangsdaten müssen ersetzt werden.

Umsetzung: AdminConfig erhält das Passwort durch Spring aus `ADMIN_PASSWORD`. Ohne gesetztes oder bei leerem Passwort wird jede Anmeldung abgelehnt. Der Benutzername bleibt wie vorgegeben admin. Das Beispielpasswort wird nicht in den fertigen Anwendungscode übernommen. Das ist eine Übungsklasse, keine vollständige Authentifizierungslösung. Ein Unit-Test prüft korrekte, falsche und fehlende Zugangsdaten sowie das Verhalten ohne konfigurierte Zugangsdaten.

Nach Korrektur: **0 Vulnerabilities, 0 Backendbefunde, Quality Gate OK**. Alle **78 Tests** erfolgreich; Line Coverage 96,5 %, Branch Coverage 100 %.

## 5 HTML-Regel in neuem Projekt prüfen

Eigenständiges Beispiel unter `examples/linting-html`, SonarQube-Projekt `grade-compass-html-rule`. Geprüft wurde **Web:ImgWithoutAltCheck**: Bilder benötigen einen zugänglichen Namen, typischerweise durch ein alt-Attribut.

Der erste Scan mit core ergab 0 Befunde, da die Regel dort nicht aktiv ist. Nach Zuweisung von Sonar way comprehensive für Web ergab der Scan genau **1 Befund in src/missing-alt.html:5**. Die Vergleichsdatei with-alt.html mit Alternativtext ergibt 0 Befunde. Beide Varianten und die Startanleitung sind eingecheckt; das absichtlich fehlerhafte Beispiel liegt ausserhalb der Sources des Hauptprojekts.

## 6 Dokumentation prüfen

Erstellt wurde **M324 core with Javadoc** für Java, mit **Extend / Sonar way core** als Elternprofil. Die Vererbung wurde über die SonarQube-API bestätigt. Das Profil enthält die 263 core-Regeln plus **java:S1176 – Public types, methods and fields (API) should be documented with Javadoc** und ist dem Hauptprojekt zugewiesen. Die anderen Sprachen behalten comprehensive.

| Einstellung / Stand | Javadoc-Befunde im Backend | Sonstige Befunde (Frontend) | Gesamt |
| --- | ---: | ---: | ---: |
| S1176 mit Standardparametern | 0 | 7 | 7 |
| forClasses auf ** erweitert | 39 | 7 | 46 |
| SubjectService vollständig dokumentiert | 33 | 7 | 40 |

Der Standardparameter `forClasses=**.api.**` berücksichtigt nur passende API-Packages. Unsere Klassen liegen nicht in solchen Packages; deshalb entstehen zunächst keine Javadoc-Befunde. Für die aussagekräftige Prüfung wurde `forClasses=**` gesetzt. Der Ausschluss `exclusion=**.internal.**` bleibt unverändert.

SubjectService hat jetzt Beschreibungen für die Klasse, das Repository-Feld, den Konstruktor und alle vier öffentlichen Methoden. Die Dokumentation enthält Parameter, Rückgabewerte sowie die Fehlerfälle 404/409. Alle sechs S1176-Befunde dieser Klasse sind beseitigt. Die übrigen 33 beziehen sich auf andere öffentliche APIs und bleiben entsprechend dem Aufgabenumfang bestehen.

Abschluss: **78 Tests erfolgreich**, Line Coverage **96,5 %**, Branch Coverage **100 %**. Keine Bugs oder Vulnerabilities. Quality Gate **ERROR** aufgrund der verbliebenen neuen Javadoc-Befunde; der Scan selbst wurde erfolgreich verarbeitet. Die zusätzliche Dokumentationsregel erklärt den Unterschied zum bestandenen Gate nach Aufgabe 4.

Zum Wiederherstellen der lokalen Profileinstellung: Quality Profiles > Java > neues Profil «M324 core with Javadoc» erstellen, «Sonar way core» als Parent wählen, S1176 aktivieren, forClasses auf ** setzen und dem Projekt Notenkompass zuweisen. Profile und Projektzuweisungen liegen im persistenten SonarQube-Volume, nicht im Git-Repository.
