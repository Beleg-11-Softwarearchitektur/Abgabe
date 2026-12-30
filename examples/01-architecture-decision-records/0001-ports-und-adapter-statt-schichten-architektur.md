---
status: "angenommen"
date: 2026-12-24
decision-makers: Philip Breske, Julian Uhlich, Finn Wulfert
---

# Einsatz von Ports und Adapters anstatt von klassischer Schichtenarchitektur für Campusbike

## Kontext und Problemstellung

Wir wollen den Fahrradverleih `Campusbike` aus [campusbike.use](campusbike.use) als lauffähige Backendanwendung implementieren. Spätere Erweiterungen werden erwartet.

Welches Architekturmuster soll für die Implementierung gewählt werden?

## Entscheidungstreiber

* Anforderungen sind isoliert testbar
* Änderbarkeit bei zukünftigen Erweiterungen
* Schutz vor Architekturerosion

## Betrachtete Optionen

* Klassische Schichtenarchitektur
* Ports und Adapter (Hexagonale Architektur)

## Getroffene Entscheidung

Gewählte Option: **„Ports und Adapters (Hexagonale Architektur)“**, weil sie den fachlichen Kern des `CampusBike`-Modells vollständig von Web- und Persistenz-Frameworks entkoppelt, schnelle isolierte Domänentests ermöglicht und eindeutige Abhängigkeitsregeln definiert, die sich automatisiert gegen Architekturerosion prüfen lassen.

### Konsequenzen

* Gut, weil externe Systeme über Ports austauschbar sind.
* Gut, weil sich innen gerichtete Abhängigkeiten leicht durch Architekturtests überprüfen lassen.
* Schlecht, weil viel Boilerplate Code entsteht.

### Bestätigung

Die Einhaltung dieser Entscheidung wird bei jedem Build sowie nach Codegenerierung durch automatisierte Architekturtests überprüft.

## Vor- und Nachteile der Optionen

### Klassische Schichtenarchitektur

Die Anwendung wird horizontal in `controller`, `service` und `repository`/`entity` unterteilt. Jede Schicht ruft die direkt darunterliegende Schicht auf.

* Gut, weil geringer initialer Implementierungsaufwand.
* Gut, weil weit verbreitet und es daher eine große Datengrundlage für LLM gibt.
* Schlecht, weil Änderungen häufig in allen Schichten notwendig sind.
* Schlecht, weil sich Interaktionen zwischen Schichten schlecht Testen lassen.

### Ports und Adapter (Hexagonale Architektur)

Die Anwendung wird in einen inneren Domänenkern (`domain`), eine koordinierende Anwendungsschicht mit expliziten Ein- und Ausgangsports (`application.port.in`, `application.port.out`, `application.service`) sowie äußere technische Adapter (`adapter.in.web`, `adapter.out.persistence`) gegliedert.

* Gut, weil sich Ports für Unittests einfach simulieren lassen.
* Gut, weil sich einzelne Komponenten leicht austauschen lassen.
* Schlecht, weil Daten an den Außengrenzen zwischen Web-DTOs, Port-DTOs Domänenobjekten und JPA-Entities konvertiert werden müssen.

## Weitere Informationen

Die technische Umsetzung von Architekturtests folgt in ADR-0002