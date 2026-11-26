# 4 Abhängigkeiten – Aufgaben

## 1 Abhängigkeiten verstehen

1. Fehlt beim Start eine benötigte Bibliothek, kann Java zum Beispiel mit einem `NoClassDefFoundError` abbrechen. Wird die Bibliothek erst beim Aufruf einer Funktion geladen, scheitert erst diese Funktion. Eine inkompatible Version kann etwa einen `NoSuchMethodError` auslösen.
2. Das ursprüngliche `backend/pom.xml` deklariert **10 direkte Abhängigkeiten**. `mvn -f backend/pom.xml dependency:tree` ergibt **131 aufgelöste Abhängigkeiten** einschliesslich Testabhängigkeiten. Das Projekt selbst ist die Wurzel und wurde beim Zählen ausgelassen. Damit sind 121 Abhängigkeiten transitiv.
3. Der Parent `spring-boot-starter-parent:4.1.2` erbt die Versionsverwaltung von `spring-boot-dependencies`. Maven übernimmt daraus verwaltete Versionen. Mit `mvn -f backend/pom.xml help:effective-pom` sieht man die zusammengeführte Konfiguration.
4. `runtime` stellt eine Abhängigkeit zur Laufzeit und beim Testen bereit. Der Anwendungscode kompiliert gegen JDBC und JPA, der PostgreSQL-Treiber stellt zur Laufzeit die Verbindung her. `test` gilt beim Kompilieren und Ausführen der Tests. Die eingebettete H2-Datenbank wird von den Tests verwendet und gehört daher in den Test-Scope.
5. `dependencies` enthält Pakete für die Anwendung, zum Beispiel Angular und RxJS. `devDependencies` enthält Werkzeuge für Build, Tests und Linting, zum Beispiel Angular CLI und Vitest. `package-lock.json` hält den aufgelösten Paketbaum mit exakten Versionen fest und liegt im Git-Repo. `npm install` kann den Lockfile aktualisieren. `npm ci` entfernt ein vorhandenes `node_modules`, installiert aus dem Lockfile und bricht bei einem Widerspruch zu `package.json` ab.
