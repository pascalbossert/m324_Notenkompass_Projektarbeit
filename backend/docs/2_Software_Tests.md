# 2 Software Tests

## Aufgabe 1: Tests ausführen

### Ausgangszustand und Ergebnis

Das ZIP wurde bereits entpackt. Das Makefile im Hauptverzeichnis enthält
die Targets `test` und `clean`. Diese waren bereits im initialen Commit enthalten.

Am 19.11.2026 wurde im Hauptverzeichnis `make test` ausgeführt. Das Target
führt `mvn -f backend/pom.xml test` aus; dies entspricht `mvn test` im Verzeichnis
`backend`.

Ergebnis: **44 Tests, 0 Failures, 0 Errors, 0 Skipped; BUILD SUCCESS**.
Parametrisierte Testfälle werden dabei einzeln gezählt.

| Testklasse | Ausgeführte Tests | Testart | Erkennungsmerkmal im Code |
| --- | ---: | --- | --- |
| `SubjectServiceTest` | 6 | Unit Test | `@ExtendWith(MockitoExtension.class)`, Repository mit `@Mock`, Service mit `@InjectMocks`; kein Spring-Kontext und keine Datenbank. |
| `GradeServiceTest` | 4 | Unit Test | `@ExtendWith(MockitoExtension.class)`, gemocktes Repository und direkt getesteter Service. |
| `CreateSubjectRequestTest` | 9 | Unit Test | Direkte Prüfung des Request-Objekts mit einem Jakarta-Validator; kein Spring-Kontext und keine Datenbank. |
| `SubjectControllerTest` | 9 | Controller Test | `@WebMvcTest(SubjectController.class)`, HTTP-Anfragen mit `MockMvc`, Service durch `@MockitoBean` ersetzt. |
| `SubjectRepositoryTest` | 8 | Repository Test | `@DataJpaTest`, echtes Repository und In-Memory-Datenbank H2. |
| `SubjectIntegrationTest` | 7 | Integration Test | `@SpringBootTest` und `@AutoConfigureMockMvc`; Controller, Service und Repository arbeiten zusammen mit H2. |
| `GradeCompassApplicationTests` | 1 | Integration Test (Kontext-Smoke-Test) | `@SpringBootTest` lädt den gesamten Anwendungskontext und prüft, dass er startet. |

### Makefile

```makefile
.PHONY: test clean

test:
	mvn -f backend/pom.xml test

clean:
	mvn -f backend/pom.xml clean
```

`-f` wählt das Backend-POM aus, sodass beide Befehle vom Hauptverzeichnis aus
funktionieren. `make clean` entfernt das von Maven erzeugte Verzeichnis
`backend/target`, einschliesslich der Test- und Coverage-Reports.
Die Befehlszeilen im Makefile beginnen jeweils mit einem Tab.

`make test` wurde erfolgreich ausgeführt. `make -n clean` wurde zur Prüfung des
Clean-Targets verwendet: Es gibt `mvn -f backend/pom.xml clean` aus, ohne die
für die nächste Aufgabe benötigten Reports zu löschen.

Die Tests verwenden laut `src/test/resources/application.properties` H2 mit
`create-drop`. Docker und eine externe PostgreSQL-Datenbank werden dafür nicht benötigt.

## Aufgabe 2: Test Coverage

### JaCoCo-Konfiguration

Das Plugin `org.jacoco:jacoco-maven-plugin:0.8.14` ist bereits im initialen
Commit in `backend/pom.xml` unter `build/plugins` eingebunden.
`prepare-agent` zeichnet die Ausführung auf; das Ziel `report` ist an die
Maven-Phase `test` gebunden und erstellt den Report beim Testlauf.
Der erfolgreiche Lauf aus Aufgabe 1 hat beide Ziele ausgeführt.

HTML-Report: `backend/target/site/jacoco/index.html`.
Maschinenlesbarer Report: `backend/target/site/jacoco/jacoco.xml`.
Diese generierten Dateien bleiben durch `backend/.gitignore` unversioniert.

### Baseline vor den neuen Tests

Quelle: LINE- und BRANCH-Zähler des XML-Reports aus dem Testlauf vom
19.11.2026 mit 44 erfolgreichen Tests, vor den Ergänzungen ab Aufgabe 3.
Coverage = abgedeckt / (abgedeckt + nicht abgedeckt) × 100.

| Package | Line Coverage | Branch Coverage |
| --- | ---: | ---: |
| `subject` | 22 / 37 = **59,46 %** | 2 / 6 = **33,33 %** |
| `grade` | 33 / 36 = **91,67 %** | 5 / 6 = **83,33 %** |

Die Spalte `Cov.` neben `Missed Instructions` im HTML-Report zeigt
Instruction Coverage, nicht Line Coverage. Für die obigen Werte wurden
ausdrücklich die LINE-Zähler ausgewertet.

### Nicht abgedeckte Stellen

Die folgenden Methoden haben im Baseline-Report keine abgedeckten Zeilen:

| Klasse | Methode | Nicht getestetes Verhalten |
| --- | --- | --- |
| `SubjectService` | `update` | Fach umbenennen, Leerzeichen entfernen, unbekannte ID und Namenskonflikt behandeln. |
| `SubjectService` | `delete` | Bestehendes Fach löschen oder unbekannte ID ablehnen. |
| `SubjectController` | `update` | PUT-Anfrage an den Service weitergeben. |
| `SubjectController` | `delete` | DELETE-Anfrage verarbeiten und Status 204 liefern. |
| `GradeController` | `create` | POST-Anfrage zum Erstellen einer Note verarbeiten. |
| `GradeController` | `list` | GET-Anfrage zum Auflisten der Noten verarbeiten. |
| `Subject` | `setName` | Den gespeicherten Namen ändern. |
| `Grade` | `setValue` | Den Notenwert ändern. |

Es gibt somit vollständig ungetestete Methoden in mehreren Klassen; dies
bedeutet nicht, dass jede dieser Klassen insgesamt ungetestet ist.
Hohe Coverage allein beweist nicht die Qualität der Assertions.

## Aufgabe 3: Unit Tests für SubjectService

`SubjectServiceTest` wurde um fünf Tests erweitert:

- `update_changesNameAndTrimsWhitespace`: Ein bestehendes Fach wird von
  `Mathe` auf `Physik` geändert. Die Eingabe `  Physik  ` wird vor der
  Duplikatprüfung und dem Speichern getrimmt. Gespeichertes Objekt und Antwort
  enthalten den bereinigten Namen.
- `update_unknownId_throwsNotFoundAndDoesNotSave`: Eine unbekannte ID löst
  HTTP 404 aus. Es wird nichts gespeichert und keine weitere Repository-Operation ausgeführt.
- `update_nameUsedByAnotherSubject_throwsConflictAndDoesNotSave`: Ein bereits
  bei einem anderen Fach verwendeter Name löst HTTP 409 aus. Es wird nichts
  gespeichert; auch der bisherige Name des geladenen Objekts bleibt erhalten.
- `delete_existingId_deletesSubject`: Bei einer vorhandenen ID wird genau
  dieses Fach über `deleteById` gelöscht.
- `delete_unknownId_throwsNotFoundAndDoesNotDelete`: Eine unbekannte ID löst
  HTTP 404 aus. Es wird keine Löschoperation ausgeführt.

JUnit führt die Tests aus; Mockito ersetzt das Repository. Es wird keine
echte Datenbank verändert. Der Produktionscode musste nicht geändert werden.

Verifikation am 19.11.2026:

```text
mvn -f backend/pom.xml test -Dtest=SubjectServiceTest
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Damit bestehen sowohl die sechs bisherigen als auch die fünf neuen Tests
dieser Klasse. Für diese Aufgabe wurde gezielt diese Testklasse ausgeführt.

## Aufgabe 4: Unit Tests für GradeService

`GradeServiceTest` enthält nun zusätzlich:

- Einen `@ParameterizedTest` mit `@ValueSource` für die gültigen Grenzwerte
  1.0 und 6.0. Gespeicherter Wert und Antwort werden geprüft.
- Einen `@ParameterizedTest` für 0.99 und 6.01: Beide Werte lösen HTTP 400
  aus und es wird nichts gespeichert.
- Einen `@ParameterizedTest` mit `@CsvSource` für die Rundung: 4.234 wird zu
  4.23, 4.236 wird zu 4.24. Geprüft werden sowohl das an das Repository
  übergebene Objekt als auch die Antwort.
- Einen Test, bei dem `repository.save` eine Exception wirft. Der Aufrufer
  muss genau diese Exception erhalten.

### Beobachtung und Korrektur

Der erste Lauf von `mvn -f backend/pom.xml test -Dtest=GradeServiceTest`
ergab 11 Tests mit einem Fehler in der Assertion des neuen Exception-Tests
(1 Failure, 0 Errors). Der Service warf keine Exception, obwohl das Repository
das Speichern abgelehnt hatte. Alle Grenzwert- und Rundungsfälle bestanden.

Ursache war ein leerer `catch (Exception e)`-Block in `GradeService.create`.
Er verschluckte den Speicherfehler. Anschliessend wurde aus dem ungespeicherten
Objekt eine Antwort erstellt, wodurch ein Erfolg vorgetäuscht werden konnte.

Der unnötige `try/catch` wurde entfernt. `repository.save` wird direkt
aufgerufen; Fehler werden unverändert an den Aufrufer weitergegeben.
Andere Teile des Services wurden nicht geändert.

Verifikation nach der Korrektur am 19.11.2026: `make test` erfolgreich,
**56 Tests, 0 Failures, 0 Errors, 0 Skipped**. Davon entfallen 11 auf
`GradeServiceTest` (vier bisherige und sieben neue Testausführungen).

## Aufgabe 5: Controller Tests

Die neue Klasse `GradeControllerTest` verwendet `@WebMvcTest(GradeController.class)`.
`MockMvc` führt Anfragen durch die Spring-Web-Schicht aus; `@MockitoBean`
ersetzt den Service. Die Datenbank und die echte Geschäftslogik werden dabei
nicht gestartet.

Geprüft werden:

- `POST /api/grades` mit gültigem Body: HTTP 201 und die erstellte Note mit
  ID, Fach-ID und Wert. Auch die an den Service übergebene Anfrage wird geprüft.
- Fehlende `subjectId` beziehungsweise fehlender `value`: jeweils HTTP 400
  und keinerlei Service-Aufruf. Beide Fälle laufen als parametrisierter Test.
- `GET /api/grades`: HTTP 200 und alle Felder beider vom Service gelieferten Noten.

`SubjectControllerTest` wurde um fünf Tests erweitert:

- Gültiges `PUT /api/subjects/1`: HTTP 200, ID und neuer Name in der Antwort
  sowie korrekte Übergabe an den Service.
- PUT mit unbekannter ID: Die vom gemockten Service ausgelöste Exception wird
  als HTTP 404 ausgegeben.
- PUT mit einem Namen aus Leerzeichen: HTTP 400 ohne Service-Aufruf.
- Erfolgreiches DELETE: HTTP 204, leerer Antwort-Body und korrekte ID beim Service-Aufruf.
- DELETE mit unbekannter ID: HTTP 404.

Der Produktionscode musste nicht geändert werden. Die bestehenden drei
POST-Tests für ungültige Namen bleiben für die Optimierung in Aufgabe 7 erhalten.

Verifikation am 19.11.2026:

```text
mvn -f backend/pom.xml test "-Dtest=GradeControllerTest,SubjectControllerTest"
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Davon entfallen vier Testausführungen auf `GradeControllerTest` und 14 auf
`SubjectControllerTest`. Für diese Aufgabe wurden gezielt beide Controller-Testklassen ausgeführt.

## Aufgabe 6: Integration Test

Die neue Klasse `GradeIntegrationTest` verwendet `@SpringBootTest` und
`@AutoConfigureMockMvc`. Die HTTP-Anfragen durchlaufen Controller, Service
und echtes Repository mit der H2-Testdatenbank. Es werden keine Services oder
Repositories gemockt. `@Transactional` rollt die Änderungen nach jedem Test
zurück; vor jedem Test werden die Tabellen innerhalb dieser Transaktion geleert.

Vier Fälle werden geprüft:

1. Für ein tatsächlich vorhandenes Fach wird eine Note erstellt (HTTP 201).
   Repository und anschliessendes GET liefern die erstellte Note.
2. Der Wert 7 wird mit HTTP 400 abgelehnt. Die Notentabelle bleibt leer.
3. Der Wert 4.236 wird als 4.24 gespeichert. Nach `flush` und Leeren des
   Persistence-Kontexts wird der Wert erneut aus der Datenbank gelesen,
   damit die Prüfung nicht nur das bereits geladene Java-Objekt betrachtet.
4. Eine nachweislich nicht vorhandene Fach-ID wird aktuell akzeptiert:
   HTTP 201 und eine gespeicherte Note mit dieser Fach-ID. Auch hier wird
   nach `flush` und Leeren des Persistence-Kontexts erneut gelesen.

### Note für ein nicht vorhandenes Fach

Dieses Verhalten ist für Notenkompass nicht sinnvoll: Eine Note soll einem
existierenden Fach zugeordnet sein. Andernfalls entstehen verwaiste Datensätze,
die keinem Fach zugeordnet und dort angezeigt oder ausgewertet werden können.

Ursache: `GradeService.create` prüft nur den Wertebereich, nicht die Existenz
des Fachs. `Grade.subjectId` ist lediglich eine Spalte mit `nullable = false`;
es gibt keine JPA-Beziehung und im von JPA erzeugten Schema keinen Fremdschlüssel
auf `subject`. Eine beliebige, nicht leere ID erfüllt deshalb die vorhandenen
Prüfungen.

Eine sinnvolle Verbesserung wäre eine Existenzprüfung mit HTTP 404 bei
unbekanntem Fach und zusätzlich ein Datenbank-Fremdschlüssel zur Sicherung der
referenziellen Integrität. Aufgabe 6 verlangt die Dokumentation des aktuellen
Verhaltens; deshalb wurde dieses Verhalten hier nicht geändert.

Verifikation am 19.11.2026: Zunächst bestanden alle vier Tests der neuen Klasse.
Nach Ergänzung der erneuten Datenbankabfragen bestand auch `make test` mit
**69 Tests, 0 Failures, 0 Errors, 0 Skipped; BUILD SUCCESS**.

## Aufgabe 7: Tests optimieren

### Parametrisierte Controller-Tests

Die drei separaten POST-Tests für leeren Namen, Leerzeichen und fehlenden
Namen wurden durch `post_invalidName_returns400AndDoesNotCallService` ersetzt.
`@ParameterizedTest` mit `@ValueSource` liefert die drei JSON-Bodies.
Alle drei Fälle prüfen HTTP 400 und `verifyNoInteractions(service)`.
Die Anzahl der Testausführungen bleibt dadurch unverändert.

### Laufzeiten

Quelle: Surefire-XML-Reports des vollständigen Laufs vom 19.11.2026 nach
`make clean` und `make test`.

| Testklasse | Zeit in Sekunden |
| --- | ---: |
| `GradeControllerTest` | 4.159 |
| `GradeIntegrationTest` | 3.869 |
| `GradeCompassApplicationTests` | 0.464 |
| `SubjectRepositoryTest` | 0.378 |
| `SubjectControllerTest` | 0.359 |
| `SubjectIntegrationTest` | 0.242 |
| `GradeServiceTest` | 0.222 |
| `SubjectServiceTest` | 0.101 |
| `CreateSubjectRequestTest` | 0.032 |

In diesem Lauf ist `GradeControllerTest` am langsamsten. Er läuft als erste
Testklasse und trägt die initialen Kosten für Spring-Web-Kontext und
Mockito-Initialisierung. `GradeIntegrationTest` startet anschliessend einen
vollständigen Anwendungskontext mit JPA und H2 und ist ebenfalls deutlich
langsamer als die Unit Tests. `SubjectIntegrationTest` kann den kompatiblen
Spring-Kontext wiederverwenden. Die gemessenen Klassenzeiten hängen deshalb
von Reihenfolge, Initialisierung und Kontext-Cache ab; sie sind kein Beweis,
dass Controller-Tests grundsätzlich langsamer als Integrationstests sind.

Optimierungsmöglichkeiten: Geschäftslogik überwiegend mit schnellen Unit
Tests prüfen, Web-Verhalten mit `@WebMvcTest` abdecken und vollständige
Integrationstests auf das Zusammenspiel der Komponenten konzentrieren.
Gleiche Kontextkonfigurationen und das Vermeiden unnötiger `@DirtiesContext`
ermöglichen Kontext-Wiederverwendung. Die vorhandenen Integrationstests
prüfen bewusst echte Datenbankinteraktionen und wurden deshalb beibehalten.

### Coverage nach den Ergänzungen

Vor der Messung wurde `make clean` erfolgreich ausgeführt, um alte Klassen
und angesammelte JaCoCo-Ausführungsdaten zu entfernen. Danach wurde
`make test` erfolgreich ausgeführt: **69 Tests, 0 Failures, 0 Errors, 0 Skipped**.
Die folgenden Werte stammen aus den LINE- und BRANCH-Zählern des frisch
erzeugten `backend/target/site/jacoco/jacoco.xml`.

| Package | Line Coverage | Branch Coverage |
| --- | ---: | ---: |
| `subject` | 37 / 37 = **100 %** | 6 / 6 = **100 %** |
| `grade` | 35 / 36 = **97,22 %** | 6 / 6 = **100 %** |

Beide Packages erfüllen damit das Ziel von mindestens 90 % Line Coverage
und 100 % Branch Coverage. Die verbleibende nicht ausgeführte Zeile in
`grade` ist `Grade.setValue`. Für das Erreichen des Ziels sind keine weiteren
Tests oder Änderungen am Produktionscode nötig.

## Aufgabe 8: Integration Test mit PostgreSQL im Container

### Dependencies und Aufbau

Im POM wurden `org.testcontainers:testcontainers-postgresql` und
`org.testcontainers:testcontainers-junit-jupiter` mit Scope `test` ergänzt.
Die Version 2.0.5 wird vom vorhandenen Spring-Boot-Parent verwaltet.
Der PostgreSQL-JDBC-Treiber war bereits vorhanden.

`SubjectPostgresTest` verwendet `@SpringBootTest`, `@Testcontainers` und einen
statischen `@Container` mit dem geforderten Image `postgres:18`.
Der Container startet einmal für die Klasse und wird danach beendet und entfernt.
`@DynamicPropertySource` setzt URL, Benutzer und Passwort aus dem Container
und überschreibt damit ausschliesslich für diese Klasse die H2-Verbindung.
Docker Compose ist für diese Testklasse deaktiviert, da Testcontainers die
Datenbank verwaltet. Die vorhandene Anwendungsdatenbank wird nicht verwendet.

`@Transactional` isoliert die Testfälle durch Rollback.
`@DirtiesContext(AFTER_CLASS)` schliesst den Kontext nach der Klasse, damit
keine Verbindung zum bereits beendeten Container im Kontext-Cache verbleibt.

Die zwei Tests prüfen:

1. Ein Fach wird mit `saveAndFlush` in PostgreSQL gespeichert. Nach Leeren
   des Persistence-Kontexts wird es anhand seiner erzeugten ID erneut gelesen.
   ID und Name stimmen mit dem gespeicherten Fach überein.
2. Zwei Fächer mit exakt gleichem Namen werden gespeichert. PostgreSQL lehnt
   das zweite INSERT durch den UNIQUE-Constraint ab; der Test erwartet
   `DataIntegrityViolationException`. Dies prüft die Datenbankregel direkt,
   ohne eine vorgeschaltete Service-Prüfung.

### Ausführen

Voraussetzung ist ein laufendes Docker mit Linux-Containern. Beim ersten Lauf
müssen die Container-Images heruntergeladen werden können.

```powershell
# Nur die PostgreSQL-Tests, vom Hauptverzeichnis aus
mvn -f backend/pom.xml test -Dtest=SubjectPostgresTest

# Gesamte Suite einschliesslich PostgreSQL
make test

# Falls Docker nicht verfügbar ist: nur die bisherigen Tests
mvn -f backend/pom.xml test "-Dtest=!SubjectPostgresTest"
```

`make test` benötigt ab Aufgabe 8 Docker. Die PostgreSQL-Tests werden bei
fehlendem Docker nicht stillschweigend übersprungen.

### Warum langsamer, und wann sinnvoll?

Gegenüber H2 entstehen zusätzliche Kosten für Docker-Erkennung, gegebenenfalls
Image-Download, Containerstart, PostgreSQL-Initialisierung und Verbindungen
über TCP. Ausserdem startet dieser Test einen eigenen Spring-Kontext.
Ein statischer Container vermeidet einen erneuten Start für jede Testmethode.

Der Aufwand lohnt sich, wenn das Verhalten der Produktionsdatenbank relevant
ist, etwa bei PostgreSQL-spezifischem SQL, Datentypen, Constraints, Migrationen
oder Transaktionen. H2 kann trotz erfolgreicher Tests Unterschiede zu PostgreSQL
verdecken. Schnelle Unit Tests bleiben für isolierte Geschäftslogik sinnvoll.

Der erste gezielte Lauf am 19.11.2026 bestand mit **2 Tests, 0 Failures,
0 Errors, 0 Skipped**. Die Testklasse benötigte dabei 25.07 Sekunden,
einschliesslich des erstmaligen Image-Downloads.

Abschliessende Verifikation: `make clean`, danach `make test`: **71 Tests,
0 Failures, 0 Errors, 0 Skipped; BUILD SUCCESS**. Ohne erneuten Image-Download
benötigte `SubjectPostgresTest` in diesem Gesamtlauf 4.784 Sekunden.
Nach Ende des Laufs zeigte `docker ps -a --filter ancestor=postgres:18`
keinen verbliebenen Container dieses Images.
Coverage nach dem sauberen Gesamtlauf: `subject` 37/37 Zeilen und 6/6
Branches (je 100 %), `grade` 35/36 Zeilen (97,22 %) und 6/6 Branches (100 %).

Referenzen: [PostgreSQL-Modul](https://java.testcontainers.org/modules/databases/postgres/),
[JUnit-Integration und Container-Lebenszyklus](https://java.testcontainers.org/test_framework_integration/junit_5/),
[Spring Boot und dynamische Verbindungseigenschaften](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html).
