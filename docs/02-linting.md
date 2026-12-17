# 2. Linting

## Aufgabe

Der Workflow soll Java und Angular automatisch prüfen. Die Prüfungen sollen auch lokal per Make aufrufbar sein.

## Umsetzung

Checkstyle prüft die Java-Konventionen. PMD sucht verdächtige Muster im Quellcode. SpotBugs prüft die kompilierten Klassen zusätzlich mit Find Security Bugs. Die Kurskonfiguration liegt unter `backend/config`. Der im Kurs beschriebene fehlerhafte CORS-Detektor ist deaktiviert. Die Ausnahme für veränderbare Referenzen ist auf injizierte Controller und Services begrenzt.

ESLint verwendet die vorhandenen Angular-Regeln. Make speichert nach einem erfolgreichen `npm ci` eine Markierung unter `node_modules`. Ändert sich eine Paketdatei oder fehlt die Markierung, installiert Make neu.

`make -k linting` führt lokal alle Prüfungen aus. CI verwendet pro Java-Tool einen Step und speichert die Berichte. Der ESLint-Job läuft parallel. SonarQube gehört nicht zur neuen Pipeline.
