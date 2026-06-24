Aufgabe 3: Reflexion



Generics



Generics helfen im Zoo-Szenario dabei, falsche Tier-Gehege-Kombinationen bereits zur Compile-Zeit zu verhindern. Die generische Klasse Enclosure<T extends Animal> stellt sicher, dass nur Animal-Typen oder davon abgeleitete Typen als Bewohner eines Geheges verwendet werden können. Dadurch kann zum Beispiel kein Gehege für String, Integer oder andere fachlich unpassende Typen angelegt werden.



Ein konkretes Beispiel aus der Implementierung ist Aquarium<T extends Fish>. Dieses Gehege kann nur Fische oder Untertypen von Fish aufnehmen. Ein Aquarium<Salmon> akzeptiert also Salmon-Objekte, aber keinen Lion, weil Lion kein Untertyp von Fish ist. Der Compiler verhindert diese falsche Kombination bereits vor der Programmausführung. Ähnlich funktioniert CatHouse<T extends Cat>. Ein CatHouse<Lion> akzeptiert nur Lion-Objekte und keine Tiger, obwohl Lion und Tiger beide zur Katzenfamilie gehören.



Logging



Systematisches Logging mit java.util.logging.Logger und Log-Leveln ist für ein Zoo-Management-System sinnvoller als einfache Ausgaben mit IO.println oder System.out.println, weil Logeinträge nach Wichtigkeit gesteuert und gefiltert werden können. Außerdem kann Logging zentral konfiguriert werden. Man kann also zum Beispiel festlegen, ob nur wichtige Meldungen oder auch detaillierte Zustandsinformationen ausgegeben werden sollen. Später könnten Logeinträge außerdem in Dateien geschrieben oder für Fehlersuche und Überwachung genutzt werden, ohne die eigentliche Programmlogik stark zu verändern.



Das Log-Level INFO verwende ich für normale Aufrufe öffentlicher Zoo-Methoden, zum Beispiel wenn ein Gehege hinzugefügt wird, alle Tiere abgefragt werden oder eine Zusammenfassung des Zoos erzeugt wird. Das Log-Level WARNING verwende ich, wenn eine angeforderte Ressource nicht gefunden wird oder eine Aktion nicht wie erwartet ausgeführt werden kann, zum Beispiel wenn ein Gehege mit einem bestimmten Namen nicht existiert oder ein Gehegename bereits vergeben ist. Das Log-Level SEVERE verwende ich für schwerwiegende Fehler oder Inkonsistenzen im System, zum Beispiel wenn der interne Zustand des Zoos widersprüchlich ist oder ungültige Werte verarbeitet werden sollen.



Streams



Streams waren besonders hilfreich beim Formulieren von Abfragen über alle Gehege hinweg. Mit flatMap konnte aus den einzelnen Bewohnerlisten der Gehege eine gemeinsame Liste aller Tiere erzeugt werden. Mit filter konnten bestimmte Tiergruppen ausgewählt werden, zum Beispiel alle Säugetiere. Mit Collectors.groupingBy und Collectors.counting konnte außerdem kompakt berechnet werden, wie viele Tiere jedes konkreten Typs im Zoo vorhanden sind.



Im Vergleich zu klassischen Schleifen ist der Code bei einfachen Filter-, Sammel- und Zähloperationen kürzer und näher an der fachlichen Fragestellung. Man beschreibt eher, was berechnet werden soll, und weniger, wie die Iteration technisch abläuft. Unübersichtlich wurde es dort, wo mehrere Stream-Operationen mit Wildcards und generischen Typen kombiniert werden mussten, zum Beispiel bei Enclosure<? extends Animal> und beim Umwandeln der Bewohner in einen gemeinsamen Stream<Animal>. Für einfache Abfragen sind Streams sehr gut lesbar. Bei komplexerer Logik oder vielen Zwischenschritten können klassische Schleifen aber teilweise leichter zu verstehen und zu debuggen sein.

