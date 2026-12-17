# 4. Secrets

## Aufgabe

GitHub Actions braucht Zugang zur VM. Die Zugangsdaten sollen getrennt vom Quellcode verwaltet werden.

## Umsetzung

Im Repository unter **Settings → Secrets and variables → Actions → New repository secret** werden diese Namen verwendet:

| Name | Wert und Zweck |
|---|---|
| `SSH_PRIVATE_KEY` | Privater Schlüssel eines eigenen Deployment-Schlüsselpaars. Damit meldet sich der Runner an. |
| `SSH_KNOWN_HOSTS` | Verifizierte Known-Hosts-Zeile der VM. Sie bestätigt die Identität des Servers. |
| `SSH_HOST` | Adresse der VM, aktuell `159.100.247.32`. |
| `SSH_USER` | Linux-Benutzer, aktuell `pascal_bossert`. |

`GITHUB_TOKEN` stellt Actions pro Job bereit. Das Datenbankpasswort wird einmal direkt in der geschützten `.env` auf der VM gesetzt. Lokal ignoriert Git die Datei.

Die Tabelle beschreibt die vorgesehenen Einstellungen. Schlüssel und Secret-Einträge müssen für die echte Verbindung noch eingerichtet werden.
