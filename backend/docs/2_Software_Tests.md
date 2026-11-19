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
