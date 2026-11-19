# 3 Linting mit SonarQube

## Einrichtung

- Bestehender Service: `docker compose -f local/compose.yaml up -d sonarqube`.
- Oberfläche: http://localhost:9000. Beim ersten Login (`admin` / `admin`) ein eigenes Passwort wählen.
- Scanner-Image: `docker pull sonarsource/sonar-scanner-cli`.
- `sonar-project.properties` analysiert Backend und Frontend. Die Coverage berücksichtigt nur das Backend und importiert den JaCoCo-XML-Report.
- `.scannerwork/` und `.sonar/` werden nicht eingecheckt.

## Ausführen (PowerShell, Projekt-Hauptverzeichnis)

```powershell
make coverage
$env:SONAR_TOKEN = Read-Host 'SonarQube-Token' -MaskInput
make linting
Remove-Item Env:SONAR_TOKEN
```

Den Token in SonarQube unter Administration > Security > Users erzeugen. Er gehört weder in Git noch in diese Dokumentation.

`make linting` führt zuerst die Tests aus, erstellt den Coverage-Report und kopiert die Java-Abhängigkeiten. Danach startet der Scanner im Docker-Netzwerk `sonar-net`. Dort ist SonarQube unter `http://sonarqube:9000` erreichbar. Die Windows-Konfiguration benötigt kein Linux-`id`-Kommando.

Die vollständigen Tests benötigen Docker, da `SubjectPostgresTest` einen PostgreSQL-Container startet.

## Prüfung

- Backend: 71 Tests, keine Fehler, keine fehlgeschlagenen oder übersprungenen Tests.
- `make coverage` erfolgreich ausgeführt; JaCoCo-XML und 131 Dependency-JARs vorhanden.
- SonarQube 26.11.0.134175 meldet `UP`; Scanner-Image geladen und DNS-Auflösung im Netzwerk geprüft.
- Beide Analysen mit `make linting` erfolgreich ausgeführt und serverseitig mit Status SUCCESS verarbeitet.

## Ergebnisse und Regeln

Nach erfolgreicher Analyse das Projekt Notenkompass öffnen und Issues, Coverage und Duplikationen prüfen. Anschliessend unter Project Settings > Quality Profiles für Java, TypeScript, Web und CSS das umfassendste verfügbare Profil wählen und `make linting` erneut ausführen. Die tatsächlich verfügbaren Profile hängen von der installierten SonarQube-Version ab.

Der im Aufgabenblatt erwähnte leere catch-Block in GradeService wurde bereits bei Software Tests, Aufgabe 4, korrigiert.

## Besonderheit auf diesem Windows-Rechner

Der Docker-Desktop-VM-Wert `vm.max_map_count` lag bei 262144 und wurde auf 524288 erhöht:

```powershell
wsl -d docker-desktop -u root -- sysctl -w vm.max_map_count=524288
```

Danach im Container geprüft: 524288. Weitere Werte: `fs.file-max=1394878`, File-Descriptor-Limit 1048576, Prozesslimit unbegrenzt. Die sysctl-Änderung ist eine Laufzeiteinstellung; nach einem Neustart von Docker Desktop erneut prüfen.

## Analyse-Ergebnisse (19.11.2026)

| Kennzahl | Sonar way core | Sonar way comprehensive |
| --- | ---: | ---: |
| Line Coverage (Backend insgesamt) | 96,4 % | 96,4 % |
| Branch Coverage | 100 % | 100 % |
| SonarQube Coverage (kombinierte Kennzahl) | 96,8 % | 96,8 % |
| Bugs | 0 | 0 |
| Vulnerabilities | 0 | 0 |
| Security Hotspots | 0 | 0 |
| Code Smells | 2 | 25 |
| Duplications | 0 % | 0 % |

Für Java, TypeScript, Web und CSS wurde dem Projekt Sonar way comprehensive zugewiesen. Die Profile aktivieren 608, 440, 61 bzw. 49 Regeln. Diese Einstellungen liegen in der lokalen SonarQube-Datenbank, nicht in Git.

Beispiele aus den Befunden:

- `GradeService.java`: ungenutztes Feld und lokale Variable, System.out statt Logger, auskommentierter Code.
- `Grade.java` und `Subject.java`: Feldnamen entsprechen nicht der Namenskonvention.
- `GradeController.java`: ungenutzter Import.
- `SubjectPostgresTest.java`: mehrere möglicherweise auslösende Aufrufe innerhalb einer Exception-Assertion.
- Frontend: ungenutzte Imports/Zuweisungen, ineffiziente reguläre Ausdrücke und Hinweise zur Barrierefreiheit.

Das umfassendere Profil findet 23 zusätzliche Code Smells. Es wurden in diesem Schritt keine Befunde korrigiert. Das Quality Gate meldet OK; diese Aussage bezieht sich auf seine konfigurierten Bedingungen für neuen Code und bedeutet nicht, dass keine Befunde existieren.

Dashboard: http://localhost:9000/dashboard?id=grade-compass

Die Scanner-Ausgabe enthält Hinweise zu nicht aufgelösten Imports/Typen und Preview-Features; die Analyse wurde trotzdem erfolgreich abgeschlossen. Die Libraries und der JaCoCo-Report wurden eingebunden. Die Befunde sind statische Hinweise, kein Beweis für vollständige Fehlerfreiheit.

Für die Einrichtung wurde ein temporärer Analyse-Token verwendet und anschliessend widerrufen. Für spätere Aufrufe von `make linting` einen eigenen Token erzeugen und über die Umgebungsvariable setzen.
