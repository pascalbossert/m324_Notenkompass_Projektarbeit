# 3. Backend-Image

## Aufgabe

GitHub Actions soll das Spring-Boot-Backend als Linux-Container bauen und in GHCR veröffentlichen.

## Umsetzung

`make native` verwendet das Spring-Boot-Profil `native` und GraalVM. Die ausführbare Datei heisst immer `grade-compass`. Der Build zielt auf Linux x86-64. `make image` kopiert sie in ein kleines Distroless-Image, das ohne JVM und als unprivilegierter Benutzer läuft. Für lokale JVM-Übungen bleibt `make docker` verfügbar.

Die Pipeline ruft `image.yml` nach erfolgreichen Prüfungen auf `main` auf. Dort veröffentlicht `make push` das fertige Image unter Commit-SHA und `latest`. Das Deployment verwendet den Commit-Tag, damit der ausgelieferte Stand später eindeutig ist. Die Registry-Anmeldung verwendet das kurzlebige Workflow-Token. Datenbankwerte kommen zur Laufzeit über Compose.
