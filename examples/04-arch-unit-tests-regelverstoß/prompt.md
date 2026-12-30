## Verwendeter Prompt

Als Software Developer ist es deine Aufgabe die Anwendung Campusbike zu erweitern. Erweitere CampusBike um eine Reservierungsfunktion für verfügbare Räder (`RadZustand.reserviert`) über einen neuen REST-Endpoint. Stelle sicher, dass zwei Kunden nicht gleichzeitig dasselbe Rad reservieren oder ausleihen können und die Zustandsänderung sowie die Buchung atomar in einer Transaktion erfolgen. Außerdem soll eine nicht abgerufene Reservierung nach 15 Minuten automatisch verfallen, sodass das Rad wieder auf `verfuegbar` steht. Validierungsfehler (z. B. fehlende IDs oder ungültige Werte) sollen saubere HTTP-400-Antworten liefern

## Modell-Kontext

Zeitpunkt: 30.12.2026 12:31

Modell: gpt-6-luna
