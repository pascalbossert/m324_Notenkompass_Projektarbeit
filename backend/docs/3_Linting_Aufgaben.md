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
