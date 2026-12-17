# 6. Server einrichten

## Aufgabe

Die VM soll Docker Compose für das Backend und PostgreSQL verwenden. Die Daten sollen über App-Updates hinweg erhalten bleiben.

## Umsetzung

`make server-setup` prüft Docker und das Compose-Plugin auf der VM. Es erstellt den Ordner `~/grade-compass` und generiert das Datenbankpasswort einmal auf der VM. Ein zweiter Lauf erhält die vorhandene `.env`. Docker und die Zugriffsrechte des VM-Benutzers sind Voraussetzungen.

`deploy/compose.yaml` startet PostgreSQL 18 mit einem Volume. Die Datenbank hat nur einen internen Port. Das Backend wartet auf die Datenbank und erhält die Verbindung über Umgebungsvariablen. Die API bindet am Anfang an `127.0.0.1:8080` auf der VM. Ein HTTPS-Reverse-Proxy kann später darüber den Browserzugriff bereitstellen. Die API bietet im vorhandenen Schulprojekt schreibende Endpunkte ohne Anmeldung. Für eine öffentliche Demo gehören deshalb nur Beispieldaten hinein.

Bei der Vorbereitung werden noch keine Container gestartet. Die Image-Version wird im nächsten Schritt durch das Deployment gewählt.
