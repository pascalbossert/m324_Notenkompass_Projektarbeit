# 4 Abhängigkeiten – Aufgaben

## 1 Abhängigkeiten verstehen

1. Fehlt beim Start eine benötigte Bibliothek, kann Java zum Beispiel mit einem `NoClassDefFoundError` abbrechen. Wird die Bibliothek erst beim Aufruf einer Funktion geladen, scheitert erst diese Funktion. Eine inkompatible Version kann etwa einen `NoSuchMethodError` auslösen.
2. Das ursprüngliche `backend/pom.xml` deklariert **10 direkte Abhängigkeiten**. `mvn -f backend/pom.xml dependency:tree` ergibt **131 aufgelöste Abhängigkeiten** einschliesslich Testabhängigkeiten. Das Projekt selbst ist die Wurzel und wurde beim Zählen ausgelassen. Damit sind 121 Abhängigkeiten transitiv.
3. Der Parent `spring-boot-starter-parent:4.1.2` erbt die Versionsverwaltung von `spring-boot-dependencies`. Maven übernimmt daraus verwaltete Versionen. Mit `mvn -f backend/pom.xml help:effective-pom` sieht man die zusammengeführte Konfiguration.
4. `runtime` stellt eine Abhängigkeit zur Laufzeit und beim Testen bereit. Der Anwendungscode kompiliert gegen JDBC und JPA, der PostgreSQL-Treiber stellt zur Laufzeit die Verbindung her. `test` gilt beim Kompilieren und Ausführen der Tests. Die eingebettete H2-Datenbank wird von den Tests verwendet und gehört daher in den Test-Scope.
5. `dependencies` enthält Pakete für die Anwendung, zum Beispiel Angular und RxJS. `devDependencies` enthält Werkzeuge für Build, Tests und Linting, zum Beispiel Angular CLI und Vitest. `package-lock.json` hält den aufgelösten Paketbaum mit exakten Versionen fest und liegt im Git-Repo. `npm install` kann den Lockfile aktualisieren. `npm ci` entfernt ein vorhandenes `node_modules`, installiert aus dem Lockfile und bricht bei einem Widerspruch zu `package.json` ab.

## 2 Backend als Container

Das `Dockerfile` baut das JAR mit Maven und JDK 25. Das Laufzeitimage übernimmt nur das fertige JAR und verwendet Java 25 JRE. Dadurch braucht der ausgelieferte Container weder Maven noch Compiler, Quellcode oder Maven-Cache. `backend/.dockerignore` hält das lokal erzeugte `target` aus dem Build-Kontext.

`docker build --target build -t grade-compass-backend:build backend` exportiert die Build-Stufe für den Vergleich. `docker images --filter reference=grade-compass-backend` zeigte beim ersten Build:

| Image | Platzbedarf | Content Size |
| --- | ---: | ---: |
| Build-Stufe | 1,15 GB | 371 MB |
| Laufzeitimage | 599 MB | 171 MB |

```sh
make docker
docker compose -f backend/compose.yaml up -d
docker run -d --name grade-compass-backend --label ch.bbzw.m324.exercise=dependencies --network backend_default -p 8080:8080 -e DB_URL=jdbc:postgresql://postgres:5432/gcdb grade-compass-backend:latest
curl http://localhost:8080/api/subjects
```

Der GET-Aufruf ergab **HTTP 200** mit `[]`. Compose richtet `backend_default` ein. `postgres` ist darin der DNS-Name des Datenbankdienstes. `localhost` in der JDBC-URL würde auf den Backend-Container selbst zeigen.

| Änderung | Dauer | Beobachtung mit `BUILDKIT_PROGRESS=plain` |
| --- | ---: | --- |
| Erster Build | 47,3 s | Basisimages heruntergeladen und alle Build-Schritte ausgeführt |
| Java-Kommentar | 10,3 s | Arbeitsverzeichnisse, `COPY pom.xml` und `dependency:go-offline` waren `CACHED`. Quellcode und JAR wurden neu kopiert, Maven paketierte erneut. |
| Actuator im POM ergänzt | 52,9 s | Ab `COPY pom.xml` wurden alle Maven-Build-Schritte neu ausgeführt. Das Arbeitsverzeichnis im Laufzeitimage blieb im Cache, das JAR wurde neu kopiert. |

Die Zeiten sind lokale Einzelmessungen und enthalten Download- und Exportzeiten. `make docker-clean` wurde ausgeführt und entfernt die markierten Übungscontainer, den Compose-Stack und die Backend-Image-Tags. Das PostgreSQL-Volume bleibt für eine spätere Verwendung erhalten.

## 3 Versionen nebeneinander betreiben

`make docker` erzeugt vor der Regeländerung das Image für Version 1.0. Aus dem Stand von Aufgabe 2 lässt sich dieses Image später erneut bauen. Anschliessend begrenzt `@Size(max = 50)` in `CreateSubjectRequest` die Namen beim Erstellen und Umbenennen. Die Datenbankspalte wurde für diese Übung nicht geändert.

Nach der Annotation schlug von 78 Tests nur `CreateSubjectRequestTest.nameWithExactly100Characters_isAccepted` fehl. Die Grenzwerttests prüfen nun 50 akzeptierte und 51 abgelehnte Zeichen. Der Controller-Test sendet 51 Zeichen und erwartet HTTP 400. Nach der Anpassung bestand `mvn -f backend/pom.xml test` alle **78 Tests**.

```sh
# Vor der Regeländerung
make docker
docker tag grade-compass-backend:latest grade-compass-backend:1.0

# Nach der Regeländerung
docker build -t grade-compass-backend:2.0 backend
docker compose -f backend/compose.yaml up -d
docker run -d --name grade-compass-backend-v1 --label ch.bbzw.m324.exercise=dependencies --network backend_default -p 8080:8080 -e DB_URL=jdbc:postgresql://postgres:5432/gcdb grade-compass-backend:1.0
docker run -d --name grade-compass-backend-v2 --label ch.bbzw.m324.exercise=dependencies --network backend_default -p 8081:8080 -e DB_URL=jdbc:postgresql://postgres:5432/gcdb grade-compass-backend:2.0
```

| `POST /api/subjects` mit identischem Namen aus 60 Zeichen | Ergebnis |
| --- | --- |
| 1.0 auf Port 8080 | HTTP 201. Das Fach wurde gespeichert. |
| 2.0 auf Port 8081 | HTTP 400. Der Name überschreitet die neue Grenze. |

Beide GET-Aufrufe lieferten das in 1.0 gespeicherte Fach. Das zeigt, dass die neue Schreibvalidierung vorhandene Datensätze nicht entfernt und beide Container dieselbe Datenbank nutzen.

Für den Rollback werden die Aufrufe wieder an 1.0 auf Port 8080 geleitet. Wenn 2.0 den bisherigen Port übernommen hat, muss dort wieder ein Container mit dem Tag `1.0` und derselben Datenbankkonfiguration laufen. Beide Versionen blieben für den Vergleich gestartet.

Bei einer direkten Spaltenumbenennung kann 1.0 weiterhin SQL mit dem alten Spaltennamen ausführen und beim Lesen oder Schreiben scheitern. Ein Image-Rollback setzt das Datenbankschema nicht zurück. Eine kompatible Migration legt zuerst die neue Spalte an, hält beide Spalten während der Übergangszeit konsistent und entfernt die alte Spalte erst nach Ende des Rollback-Fensters.

## 4 Zusatzaufgabe: Frontend als Container

Node 26 installiert die Pakete mit `npm ci` und baut Angular mit `npm run build`. Die zweite Stufe kopiert `dist/frontend/browser` in das nginx-Image. Der laufende Container liefert die gebauten Dateien aus.

Bei einem Direktaufruf von `/subjects` oder `/grades` gibt es keine gleichnamige Datei. `try_files $uri $uri/ /index.html` liefert dann die Startdatei aus, und Angular übernimmt das Routing.

```sh
make docker-frontend
docker run -d --name grade-compass-frontend --label ch.bbzw.m324.exercise=dependencies -p 4200:80 grade-compass-frontend:latest
```

`nginx -t` war erfolgreich. `/`, `/subjects` und `/grades` lieferten HTTP 200. Die beiden Unterseiten wurden im Browser direkt geöffnet und zeigten ihre jeweilige Ansicht samt Daten aus dem Backend auf Port 8080. In der Vergleichsumgebung ist das Version 1.0. `make docker-clean` berücksichtigt auch den markierten Frontend-Container und das Frontend-Image.
