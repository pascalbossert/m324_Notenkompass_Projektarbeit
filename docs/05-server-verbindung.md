# 5. Server-Verbindung

## Aufgabe

Der GitHub-Runner soll sich per SSH auf der Cloud-Castle-VM anmelden und seine Verbindung mit `hostname` und `whoami` prüfen.

## Umsetzung

Der bereits erfolgreiche Windows-SSH-Test bestätigt den persönlichen Zugang. Für GitHub Actions braucht es einen eigenen ED25519-Schlüssel. Nur der öffentliche Teil wird zu `~/.ssh/authorized_keys` auf der VM hinzugefügt. Der private Teil gehört ins Actions-Secret. So lässt sich der CI-Zugang einzeln widerrufen.

Die Known-Hosts-Zeile wird erst nach Vergleich ihres Fingerprints mit dem bestätigten VM-Fingerprint gespeichert. `make ssh-check` verwendet strikte Hostprüfung und löscht seine temporären Schlüsseldateien beim Beenden. Der Workflow **SSH Connection** wird bei laufender VM manuell gestartet.

Cloud Castle schaltet gemäss Schulinfo die VM nach rund 30 Minuten ohne Nutzung aus. Bei einem Timeout zuerst in Cloud Castle nachsehen, ob sie noch läuft.
