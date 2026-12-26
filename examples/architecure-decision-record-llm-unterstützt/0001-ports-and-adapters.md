# ADR 0001: Ports-and-Adapters-Architektur für CampusBike

* Status: Angenommen
* Datum: 2026-12-26

## Kontext und Problemstellung

CampusBike verwaltet Stationen, Fahrräder, Kunden und Ausleihen. Zum Fachmodell gehören unter anderem Fahrrad- und Ausleihzustände, die Zuordnung von Fahrrädern zu Stationen sowie das Guthaben eines Kunden. Die Modellbeschreibung in [campusbike.use](./campusbike.use) legt diese Konzepte fest, aber noch keine konkreten technischen Anbieter oder Schnittstellen für Speicherung, Zahlung oder Fahrräder vor Ort.

Für die Anwendung ist zwischen einer klassischen Schichtenarchitektur und einer Ports-and-Adapters-Architektur zu wählen. Die Entscheidung soll Testbarkeit, Wartbarkeit und Erweiterbarkeit berücksichtigen, ohne die derzeit nicht spezifizierte Infrastruktur vorwegzunehmen.

## Entscheidungstreiber

* Fachliche Regeln für Ausleihe, Rückgabe, Verfügbarkeit und Guthaben sollen unabhängig von technischen Details überprüfbar sein.
* Die Kernlogik soll isoliert und ohne reale Datenbank oder externe Dienste testbar sein.
* Technische Komponenten wie Persistenz oder externe Schnittstellen sollen austauschbar bleiben.
* Die Architektur soll für den aktuellen Umfang verständlich bleiben und keine nicht benötigten Abstraktionen erzwingen.

## Betrachtete Optionen

### Klassische Schichtenarchitektur

Präsentation, Geschäftslogik und Datenzugriff werden in getrennte Schichten aufgeteilt. Die Geschäftslogik kann dabei unmittelbar von der Datenzugriffsschicht abhängen.

### Ports-and-Adapters-Architektur

Die Fachlogik bildet den Kern und definiert Ports für benötigte Ein- und Ausgaben. Adapter implementieren diese Ports für konkrete Technologien oder externe Systeme. Abhängigkeiten zeigen vom technischen Rand zum fachlichen Kern.

## Entscheidung

Wir verwenden eine **Ports-and-Adapters-Architektur**. Das Domänenmodell und die Anwendungsfälle für Ausleihe, Rückgabe, Stationen und Guthaben liegen im Kern. Dieser Kern definiert nur die Ports, die für seine Anwendungsfälle tatsächlich benötigt werden. Adapter am Rand stellen beispielsweise eine Bedienoberfläche, eine Persistenzlösung oder – falls später erforderlich – eine Zahlungs- oder Stationsanbindung bereit.

Die Ports werden nicht vorsorglich für hypothetische Dienste angelegt. Insbesondere führt das aktuelle Modell keine bestimmte Datenbank, Zahlungsintegration oder Hardware-Schnittstelle ein. Solche Adapter und Ports werden ergänzt, sobald ein konkreter Anwendungsfall sie benötigt.

## Konsequenzen

### Vorteile

* Fachliche Regeln lassen sich mit einfachen In-Memory-Adaptern isoliert testen; Tests müssen keine Datenbank oder externe Dienste starten.
* Änderungen an Persistenz, Benutzeroberfläche oder Integrationen können auf die jeweiligen Adapter begrenzt werden, solange die fachlichen Ports stabil bleiben.
* Neue Ein- und Ausgabekanäle können ergänzt werden, ohne die Fachlogik an eine konkrete Technologie zu koppeln.
* Die Abhängigkeitsrichtung macht technische und fachliche Zuständigkeiten sichtbar und unterstützt die Wartbarkeit.

### Nachteile und Risiken

* Ports, Adapter und zusätzliche Struktur erzeugen anfänglichen Implementierungsaufwand und können für ein sehr kleines System umfangreicher wirken als direkte Schichten.
* Werden Ports ohne konkreten fachlichen Bedarf eingeführt, entsteht vermeidbare Abstraktion. Ports sollen daher an Anwendungsfällen ausgerichtet und nicht für jede Klasse automatisch angelegt werden.
* Das Team muss die Abhängigkeitsregel konsequent einhalten: Der Kern darf keine Infrastrukturdetails oder konkreten Adapter importieren.

## Bestätigung

Die Entscheidung ist umgesetzt, wenn die fachlichen Anwendungsfälle ohne konkrete Infrastruktur testbar sind und der Domänenkern nicht von Datenbank-, UI- oder Integrationsbibliotheken abhängt. Bei einer konkreten technischen Integration wird deren Adapter separat getestet; die fachlichen Regeln bleiben in Tests des Kerns abgedeckt.