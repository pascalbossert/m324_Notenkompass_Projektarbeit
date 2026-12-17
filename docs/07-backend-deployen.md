# 7. Backend deployen

## Aufgabe

Ein erfolgreich gebautes Backend-Image soll auf der VM gestartet und über die API geprüft werden.

## Umsetzung

Der Deploy-Job in `image.yml` wartet auf den erfolgreichen Image-Job und verwendet den Image-Tag des auslösenden Commits. `make deploy` kopiert die Compose-Datei per SCP und meldet Docker auf der VM mit dem kurzlebigen Workflow-Token bei GHCR an. Der Token wird per Standardeingabe weitergereicht. Die temporäre Docker-Konfiguration wird beim Beenden entfernt. Docker aktualisiert die Container, und der Job prüft `/api/subjects` auf der VM.

Das Environment `cloud-castle` zeigt die Deployments in GitHub. Eine frühere Version kann aus der Registry über ihren Commit-Tag erneut ausgewählt werden. Dieses einfache Deployment meldet einen fehlgeschlagenen API-Test. Es löst keinen automatischen Rollback aus.

Nach der einmaligen Servervorbereitung und dem erfolgreichen SSH-Workflow aktiviert die Repository-Variable `BACKEND_DEPLOY_ENABLED=true` den Job auf `main`. Die VM muss beim Deploy laufen. Die API kann zusätzlich lokal geprüft werden, indem ein SSH-Tunnel zu Port 8080 der VM geöffnet wird.

Der Frontend-Start auf GitHub Pages braucht die endgültige HTTPS-Adresse der API. Die CORS-Freigabe für den Pages-Origin steht bereits in der Compose-Datei.
