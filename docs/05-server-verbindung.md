# 5. Server-Verbindung

## Aufgabe

Der GitHub-Runner soll sich per SSH auf der Cloud-Castle-VM anmelden und seine Verbindung mit `hostname` und `whoami` prüfen.

## Umsetzung

Der bereits erfolgreiche Windows-SSH-Test bestätigt den persönlichen Zugang. Für GitHub Actions braucht es einen eigenen ED25519-Schlüssel. Nur der öffentliche Teil wird zu `~/.ssh/authorized_keys` auf der VM hinzugefügt. Der private Teil gehört ins Actions-Secret. So lässt sich der CI-Zugang einzeln widerrufen.

Die Known-Hosts-Zeile wird erst nach Vergleich ihres Fingerprints mit dem bestätigten VM-Fingerprint gespeichert. `make ssh-check` verwendet strikte Hostprüfung und löscht seine temporären Schlüsseldateien beim Beenden. Der Workflow **SSH Connection** wird bei laufender VM manuell gestartet.

Cloud Castle schaltet gemäss Schulinfo die VM nach rund 30 Minuten ohne Nutzung aus. Bei einem Timeout zuerst in Cloud Castle nachsehen, ob sie noch läuft.

### Einmalig in Windows

In PowerShell mit laufender VM ein eigenes Schlüsselpaar erstellen. Beim Passwortdialog für diesen CI-Schlüssel zweimal Enter drücken. Falls eine Datei mit diesem Namen bereits existiert, den Dialog abbrechen und zuerst prüfen, wofür sie verwendet wird.

```powershell
$key = Join-Path $env:USERPROFILE '.ssh\m324_ci_deploy'
ssh-keygen -t ed25519 -f $key -C 'm324-ci-deploy'
Get-Content "${key}.pub" | ssh pascal_bossert@159.100.247.32 'umask 077; mkdir -p ~/.ssh; tr -d ''\015'' >> ~/.ssh/authorized_keys'
ssh -i $key -o IdentitiesOnly=yes -o BatchMode=yes pascal_bossert@159.100.247.32 'hostname && whoami'
```

Für `SSH_KNOWN_HOSTS` die Host-Key-Zeile mit `ssh-keygen -F 159.100.247.32` aus der lokalen Known-Hosts-Datei nachschlagen und ihren Fingerprint mit dem bestätigten Fingerprint der VM vergleichen. Anschliessend die vier Werte in GitHubs Secrets-Oberfläche hinterlegen. Den privaten Schlüssel nur direkt dort einfügen.

Sobald der Workflow auf `main` verfügbar ist, in GitHub unter **Actions → SSH Connection → Run workflow** erst `check` und dann `setup` wählen. `setup` ruft das gleiche Make-Target wie der lokale Weg auf und prüft auch Docker.
