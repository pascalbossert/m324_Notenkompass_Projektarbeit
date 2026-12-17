# Notenkompass: Hosting und Zusammenarbeit

## Hosting

GitHub speichert den Code und führt die GitHub-Actions-Workflows aus. GitHub Pages liefert die kompilierte Angular-App unter `https://pascalbossert.github.io/m324_Notenkompass_Projektarbeit/` aus. Die Adresse ist das Ziel für die spätere Einrichtung.

Das Spring-Boot-Backend läuft mit PostgreSQL auf der Cloud-Castle-VM. Der Runner legt das Backend-Image unter `ghcr.io/pascalbossert/m324_notenkompass_projektarbeit/backend` ab. Docker auf der VM lädt es aus dieser Registry. JaCoCo und Testberichte sind herunterladbare Actions-Artefakte.

Der Browser braucht für das veröffentlichte Frontend eine HTTPS-API. Das Backend muss den Origin `https://pascalbossert.github.io` per CORS erlauben. Die endgültige HTTPS-Adresse der API ist noch offen.

## Aufteilung im Team

Die Arbeitspakete folgen der Kursreihenfolge. Tests und Backend-Image sowie Linting und Servervorbereitung sind mögliche Teamaufteilungen. Namen, Zuteilung und gegenseitige Reviews vereinbart das Team.

## Zusammenarbeit

Der Ausgangsstand liegt auf `main`. Die CI-Änderungen entstehen auf dem Branch `ci/notenkompass`. Kleine Commits machen die Arbeitspakete einzeln nachvollziehbar. Ein Teammitglied kann die Änderungen vor dem Merge im Pull Request prüfen.

Die gemeinsame Schnittstelle ist das Makefile. Workflow-Dateien sind `unittest.yml`, `lint.yml`, `image.yml` und später `pages.yml`. Die Namen für den Serverzugang sind `SSH_PRIVATE_KEY`, `SSH_KNOWN_HOSTS`, `SSH_HOST` und `SSH_USER`. Zugangsdaten und lokale Build-Dateien bleiben ausserhalb der Versionsverwaltung.
