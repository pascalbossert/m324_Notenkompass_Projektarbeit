# HTML-Regel prüfen

Eigenes SonarQube-Projekt: `grade-compass-html-rule`.

Regel: `Web:ImgWithoutAltCheck` – Image, area and button with image elements should have an "alt" attribute.

- `src/missing-alt.html:5` enthält absichtlich ein Bild ohne Alternativtext und löst genau einen Befund aus.
- `src/with-alt.html:5` enthält dasselbe Bild mit sinnvollem Alternativtext und löst keinen Befund aus.
- Im Standardprofil core ist diese Regel nicht aktiv: erster Scan 0 Befunde. Mit Sonar way comprehensive für Web/HTML: 1 Befund. Der Profilwechsel wurde tatsächlich geprüft.

In diesem Verzeichnis ausführen (PowerShell; Token vorher wie im Hauptprojekt setzen):

```powershell
docker run --rm -e SONAR_HOST_URL=http://sonarqube:9000 -e SONAR_TOKEN --network sonar-net -v "${PWD}:/usr/src" sonarsource/sonar-scanner-cli
```

Dashboard: http://localhost:9000/dashboard?id=grade-compass-html-rule

Das absichtlich fehlerhafte HTML gehört ausschliesslich zu diesem Lernbeispiel und wird von der Analyse des Hauptprojekts nicht erfasst.
