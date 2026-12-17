# 2. Linting

## Aufgabe

Der Workflow soll Java und Angular automatisch prüfen. Die Prüfungen sollen auch lokal per Make aufrufbar sein.

## Umsetzung

Checkstyle prüft die Java-Konventionen. PMD sucht verdächtige Muster im Quellcode. SpotBugs prüft die kompilierten Klassen zusätzlich mit Find Security Bugs. Die Kurskonfiguration liegt unter `backend/config`. Der im Kurs beschriebene fehlerhafte CORS-Detektor ist deaktiviert. Die Ausnahme für veränderbare Referenzen ist auf injizierte Controller und Services begrenzt.

ESLint verwendet die vorhandenen Angular-Regeln. Make speichert nach einem erfolgreichen `npm ci` eine Markierung unter `node_modules`. Ändert sich eine Paketdatei oder fehlt die Markierung, installiert Make neu.

`make -k linting` führt lokal alle Prüfungen aus. CI verwendet pro Java-Tool einen Step und speichert die Berichte. Der ESLint-Job läuft parallel. SonarQube gehört nicht zur neuen Pipeline.

## Befunde beim ersten Lauf

Checkstyle meldete vier Stern-Imports. Die Dateien importieren jetzt die tatsächlich verwendeten Klassen. PMD meldete einen ungeschützten Debug-Aufruf. Die Log-Zeile liest die Argumente jetzt erst bei aktivem Debug-Level aus. SpotBugs meldete das veränderbare Array in der CORS-Konfiguration. Der Konstruktor speichert eine Kopie, damit der Aufrufer die erlaubten Origins nachträglich nicht über das übergebene Array ändern kann.

ESLint meldete elf Warnungen im Ausgangsstand. Unbenutzter Demo-Code wurde entfernt, die Auswahl eines Fachs wird mit einem strikten Null-Check geprüft, und Fehler beim Angular-Start gehen an die Fehlerbehandlung des Browsers.
