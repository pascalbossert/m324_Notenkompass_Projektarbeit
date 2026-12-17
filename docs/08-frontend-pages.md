# 8. Frontend auf GitHub Pages

## Aufgabe

Das vorhandene Angular-Frontend soll als statische Website ausgeliefert werden und die HTTPS-API der VM ansprechen.

## Umsetzung

`make pages-build` setzt den Angular-Basispfad auf den Namen des Repositorys und baut das Frontend. Anschliessend schreibt ein kleines Node-Skript die öffentliche API-Adresse in die gebaute Datei `api-config.js`. Das Entwicklungs-Frontend behält seine lokale Adresse. Die Kopie `404.html` erlaubt Angular, beim direkten Öffnen einer Unterseite die Route zu übernehmen. GitHub Pages kann dabei weiterhin den HTTP-Status 404 liefern.

`pages.yml` veröffentlicht den Build als Pages-Artefakt und führt die Veröffentlichung nur auf `main` aus. Vor dem ersten Lauf wird in GitHub unter **Settings → Pages** die Quelle **GitHub Actions** ausgewählt. Die Actions-Variable `BACKEND_API_URL` enthält die echte HTTPS-Basisadresse ohne `/api` am Ende. Die Angular-Services ergänzen ihre API-Pfade selbst.

Solange die HTTPS-Adresse fehlt, bleibt der Pages-Job deaktiviert. Das Backend erlaubt in Compose bereits den Origin `https://pascalbossert.github.io`.
