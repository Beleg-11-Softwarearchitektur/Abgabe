
# Automatisierte Überprüfung der Architekturregeln mit Archunit

## Kontext und Problemstellung

Die in ADR-001 festgelegte Ports und Adapter Architektur behält ihre Vorteile für Testbarkeit und Erweiterbarkeit nur solange die Architekturregeln eingehalten werden.

Wie kann sichergestellt werden, dass diese Regeln auch nach nächtlicher Neugenerierung und Erweiterungen des Codes durch LLMs bestehen bleiben?

## Betrachtete Optionen

* Unittests mit ArchUnit
* Überprüfung mit CheckStyle
* Überprüfung in Code Reviews und durch Prompt-Richtlinien

## Getroffene Entscheidung

Gewählte Option: **„Unittests mit ArchUnit“**, weil ArchUnit Architekturregeln direkt automatisch durch normale JUnit-Unittests überprüft und dabei aussagekräftige Berichte als Ergebnis liefert.
