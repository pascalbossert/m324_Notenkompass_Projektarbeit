# 1. Software Tests

## Aufgabe

Die vorhandenen Java-Tests sollen bei Änderungen auf GitHub laufen. Die Testresultate und die Abdeckung sollen im Workflow heruntergeladen werden können.

## Umsetzung

`unittest.yml` startet Java 25 und ruft `make test` auf. Maven führt die vorhandenen JUnit-Tests aus. Das bestehende JaCoCo-Plugin erzeugt den Coverage-Report. Die Pipeline lädt ihn zusammen mit den Surefire-Berichten als `test-reports` hoch, auch wenn ein Test fehlschlägt.

Das Projekt enthält zusätzlich einen PostgreSQL-Test mit Testcontainers. `make test` behält diesen Test bei und braucht Docker. `make test-fast` ist der lokale Lauf ohne diesen Test. Die CI verwendet den vollständigen Lauf.

Mockito wird beim Teststart als Java-Agent geladen. Surefire übernimmt dabei weiterhin den von JaCoCo gesetzten Agenten. So sind die Tests weder auf das nachträgliche Anhängen von Mockito an die JVM noch auf erhöhte Rechte dafür angewiesen.

Der Workflow führt zusätzlich die Angular-Tests aus. In Windows kann Vitest bei runden Klammern im Checkout-Pfad die Testdateien verfehlen. In einer Arbeitskopie ohne Klammern wurden alle vier Testdateien gefunden und alle sechs Tests bestanden.
