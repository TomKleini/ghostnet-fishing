# Ghost Net Fishing

Prototyp einer Web-Anwendung zum Melden und Bergen von Geisternetzen, entwickelt als Fallstudie im IU-Modul IPWA02 (Aufgabenstellung 3).

Geisternetze sind herrenlose Fischernetze, die im Meer treiben. Mit der Anwendung können Personen gesichtete Netze melden, die Bergung übernehmen und Netze als geborgen oder verschollen kennzeichnen.

## Umgesetzte User Stories (Sprint 1)

| Nr. | Priorität | User Story |
|---|---|---|
| 1 | MUST | Als meldende Person möchte ich Geisternetze (anonym) erfassen können. |
| 2 | MUST | Als bergende Person will ich mich für die Bergung eines Geisternetzes eintragen können. |
| 3 | MUST | Als bergende Person möchte ich sehen, welche Geisternetze noch zu bergen sind. |
| 4 | MUST | Als bergende Person möchte ich Geisternetze als geborgen melden können. |
| 7 | COULD | Als beliebige Person möchte ich Geisternetze als verschollen melden können. |

## Technologien

- Java 21
- Spring Boot 4 (Spring Web MVC, Spring Data JPA, Bean Validation)
- Hibernate als JPA-Provider
- Thymeleaf für die HTML-Seiten
- H2 als relationale Datenbank (dateibasiert)
- Maven (über den mitgelieferten Maven Wrapper)

## Voraussetzungen

- Java Development Kit (JDK) 21
- Git

Maven muss nicht installiert sein.

## Starten

```bash
git clone https://github.com/TomKleini/ghostnet-fishing.git
cd ghostnet-fishing
```

Windows:

```bash
.\mvnw spring-boot:run
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

Danach ist die Anwendung unter http://localhost:8080 erreichbar.

Beim ersten Start legt die Anwendung vier Beispielnetze an, damit die Übersicht nicht leer ist.

## Seiten

| Adresse | Seite |
|---|---|
| `/` | Übersicht der offenen Geisternetze |
| `/netze/neu` | Netz melden |
| `/netze/{id}/bergen` | Bergung übernehmen |
| `/netze/{id}/geborgen` | Als geborgen melden |
| `/netze/{id}/verschollen` | Als verschollen melden |

## Datenbank

Die Daten werden in der Datei `data/ghostnet.mv.db` gespeichert und bleiben nach einem Neustart erhalten. Die Tabellen legt Hibernate beim Start automatisch an.

Zum Ansehen der Tabellen: http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:file:./data/ghostnet`
- User Name: `sa`
- Password: leer lassen

## Tests

```bash
.\mvnw test
```

Die Tests prüfen die Geschäftsregeln im Service, zum Beispiel dass ein Netz höchstens eine bergende Person haben kann. Sie laufen mit einer eigenen Datenbank im Arbeitsspeicher.

## Projektstruktur

```
src/main/java/de/ghostnet
├── controller   GeisternetzController (Seitenaufrufe und Formulare)
├── service      GeisternetzService, PersonService (Geschäftsregeln)
├── repository   GeisternetzRepository, PersonRepository (Datenbankzugriff)
├── model        Geisternetz, Person, NetzStatus (Entities)
├── form         NetzMeldenForm, PersonForm (Formulardaten und Validierung)
└── config       TestdatenLoader (Beispieldaten beim Start)

src/main/resources
├── templates    HTML-Seiten (Thymeleaf)
└── static/css   Stylesheet

docs             ER-Diagramm, Wireframes, UML-Klassendiagramm (draw.io)
```