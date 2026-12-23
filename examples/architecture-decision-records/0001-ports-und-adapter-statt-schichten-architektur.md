---
status: "angenommen"
date: 2026-12-23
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

* Ports und Adapter (Hexagonale Architektur)
* klassische Schichtenarchitektur

## Getroffene Entscheidung

Gewählte Option: **„Ports und Adapters (Hexagonale Architektur)“**, weil sie den fachlichen Kern des `CampusBike`-Modells vollständig von Web- und Persistenz-Frameworks entkoppelt, schnelle isolierte Domänentests ermöglicht und eindeutige Abhängigkeitsregeln definiert, die sich automatisiert gegen Architekturerosion prüfen lassen.

### Konsequenzen
* Gut, weil externe Systeme über Ports austauschbar sind.
* Gut, weil sich innen gerichtete Abhängigkeiten leicht durch Architekturtests überprüfen lassen.
* Schlecht, weil viel Boilerplate Code entsteht.

### Bestätigung

Die Einhaltung dieser Entscheidung wird bei jedem Build sowie nach Codegenerierung durch automatisierte Architekturtests überprüft.

## Vor- und Nachteile der Optionen

### Klasische Schichtenarchitektur

Die Anwendung wird horizontal in `controller`, `service` und `repository`/`entity` unterteilt. Jede Schicht ruft die direkt darunterliegende Schicht auf. Die Geschäftslogik hängt somit unmittelbar von der Datenzugriffsschicht ab.

* Gut, weil geringer initialer Implementierungsaufwand.
* Gut, weil weit verbreitet und es daher eine große Datengrundlage für LLM gibt.
* Schlecht, weil Änderungen häufig in allen Schichten notwendig sind.
* Schlecht, weil sich Interaktionen zwischen Schichten schlecht Testen lassen.
