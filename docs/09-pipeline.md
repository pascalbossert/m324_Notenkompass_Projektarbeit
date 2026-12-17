# 9. Gesamte Pipeline

## Aufgabe

Ein Push soll zuerst den Code prüfen und anschliessend die freigegebenen Änderungen veröffentlichen.

## Umsetzung

`pipeline.yml` startet die wiederverwendbaren Workflows für Tests und Linting parallel. `needs` gibt den Image-Workflow erst nach erfolgreichen Prüfungen auf `main` frei. Der Image-Workflow publiziert das Backend und kann es auf der VM starten. Danach kann der Pages-Workflow das Frontend ausliefern. Der SSH-Test bleibt separat, damit sich der Zugang ohne Image-Build prüfen lässt.

Die zwei Veröffentlichungen werden über `BACKEND_DEPLOY_ENABLED` und `BACKEND_API_URL` freigegeben. Bestehende Backend- oder Pages-Deployments werden beim Prüfen eines Pull Requests nicht verändert.
