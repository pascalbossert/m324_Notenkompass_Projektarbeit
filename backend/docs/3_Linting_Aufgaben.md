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
