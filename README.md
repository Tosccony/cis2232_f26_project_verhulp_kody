# Project: Aircraft Weight and Balance Sheet #

![The Aircraft Loading History report: search form, summary tiles and the total weight chart](docs/aircraft-loading-history.png)

---
## Development Team ##
Business Client:  Ben Proulx
<br/>
Lead Developer:  Kody Verhulp
<br/>
Quality Control:  Nick Brown
<br/>

---
## Description ##
This project will be used to record and check the weight and balance of a small aircraft before each flight.

Every flight in a light aircraft begins with a weight and balance calculation. The pilot has to prove two things: that the loaded aircraft is under its maximum takeoff weight, and that its centre of gravity falls inside the envelope the manufacturer approved. An aircraft over gross weight will not climb as certified. One loaded outside its centre of gravity range can be unrecoverable in a stall even when it is under weight. The check is required before every flight and is normally done by hand on a paper form at the flight school desk.

The system serves a flying club operating a single aircraft type, the Cessna 172S. One record is created per flight. The pilot enters the date, the tail number, their own name, the aircraft's empty weight and empty arm taken from its current weight and balance record, the weight in the front seats, the weight in the rear seats, the baggage weight, and the fuel loaded in US gallons.

From those entries the system works out the loaded weight and the centre of gravity, compares both against the aircraft's limits, and returns a pass or fail with the reason for any failure. It also reports how much useful load is left and how much more fuel could be carried without going over gross weight, which is the question a pilot actually asks when a fourth passenger turns up at the hangar.

Stored sheets give the club a history: which aircraft are habitually loaded near their limits, which flights were refused and why, and a record that the check was performed. Members can copy a previous sheet forward rather than re-entering the same aircraft data every time.

---
## Color ##
Base Color:  #1B3A5C (aviation navy)<br/>
Secondary Color:  #8FB8DE (light blue)<br/>

---
## Required Fields ##

| Field | Type | Description |
|---|---|---|
| loadSheetId | int | Unique id for the load sheet, not user entered |
| flightDate | String | Date of the flight (yyyy-MM-dd) |
| tailNumber | String | Aircraft registration, e.g. CGABC |
| pilotName | String | Name of the pilot in command |
| emptyWeight | double | Empty weight of the aircraft in lb |
| emptyArm | double | Empty CG arm in inches aft of the datum |
| frontSeatWeight | double | Combined weight of pilot and front passenger in lb |
| rearSeatWeight | double | Combined weight of the rear passengers in lb |
| baggageWeight | double | Weight in the baggage area in lb |
| fuelLoaded | double | Usable fuel at takeoff in US gallons |
| totalWeight | double | Loaded weight of the aircraft in lb (calculated) |
| centreOfGravity | double | Loaded CG in inches aft of the datum (calculated) |
| loadStatus | String | PASS or FAIL against the aircraft limits (calculated) |

---
## Calculation ##
From the pilot's entries the system works out the loaded weight and the centre of gravity, compares both against the Cessna 172S limits, and returns a pass or fail. The full calculation and a worked example are in the topic document in Project/Documentation.
<br/><br/>
Constants: station arms front seats 37.0, rear seats 73.0, baggage 95.0, fuel 48.0 (inches aft of datum); avgas 6.0 lb per US gallon; maximum gross weight 2550 lb; maximum baggage 120 lb<br/>
<br/>
totalWeight = emptyWeight + frontSeatWeight + rearSeatWeight + baggageWeight + fuelLoaded * 6.0<br/>
centreOfGravity = (emptyWeight * emptyArm + frontSeatWeight * 37.0 + rearSeatWeight * 73.0 + baggageWeight * 95.0 + fuelLoaded * 6.0 * 48.0) / totalWeight<br/>
loadStatus = PASS when totalWeight is 2550 or less, baggageWeight is 120 or less, and centreOfGravity is between the forward limit (35.0 in at or below 1950 lb, sloping to 41.0 in at 2550 lb) and 47.3 in; otherwise FAIL<br/>

---
## Report Details ##

**Aircraft Loading History**<br/>
Searches the load sheets so the club can see which aircraft are loaded near their limits and which flights were refused. Every input is optional: leave them all blank to list every load sheet.

| Input | Format | Example |
|---|---|---|
| tailNumber | Chosen from the aircraft that have load sheets, or All aircraft | CGKDV |
| pilotName | Any part of the pilot's name (not case sensitive) | alex |
| loadStatus | Any, PASS or FAIL | FAIL |
| startDate | yyyy-MM-dd; flights on or after this date | 2026-09-01 |
| endDate | yyyy-MM-dd; flights on or before this date | 2026-09-30 |

Displayed for each matching load sheet, oldest flight first: flightDate, tailNumber, pilotName, frontSeatWeight, rearSeatWeight, baggageWeight, fuelLoaded, totalWeight, centreOfGravity, loadStatus<br/>
Summary: the criteria used, the number of flights, and how many PASS and FAIL<br/>
Chart: totalWeight for each flight as a bar (PASS navy, FAIL red), with a dashed line at the 2550 lb maximum gross weight<br/>
No data: "No load sheets match those criteria"<br/>
From after To: "From must be on or before To." and the search isn't run<br/>
File: the results are also saved to `c:\cis2232\` as `AircraftLoadingHistory_yyyyMMddHHmmss.txt`: the criteria on the first line, then one load sheet per line. A pop-up in the bottom-right corner shows the file name and folder, with a Copy path button; after a few seconds it tucks into a small "Report saved" tab that opens it again<br/>
Print: the results page has a Print button (landscape; the summary, chart and table without the menu or search form)<br/>
<br/>
Examples with the sample data:

| Criteria | Result |
|---|---|
| CGKDV, 2026-09-01 to 2026-09-30 | 3 flights (2 PASS, 1 FAIL) |
| All aircraft, FAIL | 4 flights (0 PASS, 4 FAIL) |
| All aircraft, pilot "alex" | 2 flights (1 PASS, 1 FAIL) |
| Everything blank | all 7 load sheets |
| From 2026-09-30, To 2026-09-01 | "From must be on or before To." |

---
## Load Sheets (add, update, delete) ##

The **Load Sheets** menu link lists every load sheet, most recent flight first, and is where the sheets are kept up to date.

| Function | How |
|---|---|
| List | All load sheets in a table: flight date, aircraft, pilot, front seats, rear seats, baggage, fuel, total weight, CG and a PASS/FAIL badge |
| Search | **Search by aircraft or pilot** above the table lists only the load sheets whose tail number or pilot name contains the text, in any case (e.g. `kdv` finds CGKDV, `alex` finds Alex Martin), with how many were found. **Show all** clears it. The search runs in the database through `LoadSheetRepository.findByTailNumberContainingIgnoreCaseOrPilotNameContainingIgnoreCaseOrderByFlightDateDescLoadSheetIdDesc` |
| Add | **Add load sheet** opens a form for the 8 entries: flightDate, tailNumber, pilotName, emptyWeight, emptyArm, frontSeatWeight, rearSeatWeight, baggageWeight, fuelLoaded |
| Update | **Edit** on a row opens the same form filled in; **Save changes** updates that load sheet |
| Delete | **Delete** on a row, after a confirmation, removes that load sheet |

totalWeight, centreOfGravity and loadStatus are never typed in: they are calculated each time a load sheet is added or updated, and the confirmation message shows them (for example "Load sheet added: CGKDV on 2026-09-01. Total weight 2,495.0 lb, CG 43.26 in, PASS").

Validation on add and update (the form is shown again with a message under each field that needs fixing, and nothing is saved):

| Field | Rule |
|---|---|
| flightDate | Required; yyyy-MM-dd; a real date; not in the future |
| tailNumber | Required; at most 10 characters |
| pilotName | Required; at most 100 characters |
| emptyWeight, emptyArm | A number greater than 0 |
| frontSeatWeight, rearSeatWeight, baggageWeight | A number, 0 or more |
| fuelLoaded | A number, 0 or more; **business rule:** not more than the 53 US gallons the Cessna 172S tanks hold ("can not be more than the 53 US gal the tanks hold") |

Built with Spring MVC (`LoadSheetController`), Spring Data JPA (`LoadSheet` entity and `LoadSheetRepository`) and Spring Validation (annotations on the entity). The business rules the annotations can't check (a real flight date that isn't in the future, and fuel within the tank capacity) are in `LoadSheetValidationBO.validate`, which the form, the REST services and GraphQL all use.

---
## Live Flights (Assignment 4) ##

The **Live Flights** menu link shows the planes in the air near an airport right now, using two free apis (no key needed):

| API | Called with | Gives |
|---|---|---|
| [adsb.fi](https://github.com/adsbfi/opendata) | The airport's position and a distance, or one plane's hex code | Every plane there: flight, plane, registration, owner, altitude, speed, heading, position, distance |
| [adsbdb.com](https://www.adsbdb.com) | The hex code and flight number from adsb.fi | The plane's owner and photo, and the flight's route: the airline, and the airports it goes from and to |

1. Choose an airport and a distance, then **Find flights**: the planes are shown on a live map and listed, closest first. The map asks for new positions every 10 seconds, and in between moves each plane along its heading at its own speed.
2. **View** on a row shows that plane's photo, where it is now, its airline and its route.

Everything shown on the pages is also displayed to the console. Anything an api doesn't have is shown as Unknown, and a message is shown if an api can't be reached.

Built with `FlightController`, `FlightBO` (calls the apis and reads the json with Gson), `CisUtilityNetwork` (the http request), `flightMap.js` (the map, using Leaflet and OpenStreetMap) and the `Flight`, `FlightDetails` and `SearchAirport` entities. The copy handed in is `Assignments/cis2232_a4_verhulp_kody`.

---
## REST API (Sprint 4) ##

The load sheets can be used by other programs through a REST API. The path follows the class standard, `/api/[Entity]Service/v1/[entities]`:

`http://localhost:8080/api/LoadSheetService/v1/loadSheets`

| Service | Method and path | Success | When it can't be done |
|---|---|---|---|
| Get all | `GET /api/LoadSheetService/v1/loadSheets` | 200 OK, most recent flight first | 204 No Content when there are no load sheets |
| Get one | `GET /api/LoadSheetService/v1/loadSheets/{id}` | 200 OK | 404 Not Found |
| Add | `POST /api/LoadSheetService/v1/loadSheets` | 201 Created, with the new load sheet's url in the Location header | 400 Bad Request when the data isn't valid |
| Update | `PUT /api/LoadSheetService/v1/loadSheets/{id}` | 200 OK | 400 Bad Request, 404 Not Found |
| Delete | `DELETE /api/LoadSheetService/v1/loadSheets/{id}` | 200 OK | 404 Not Found |

Add and update use the same rules as the Load Sheets form (see the validation table above). Invalid data is not saved, and the 400 response has a message for each field:

```json
{
  "title": "Invalid load sheet",
  "status": 400,
  "detail": "The load sheet was not saved: 3 field(s) are not valid.",
  "errors": {
    "flightDate": "can not be in the future",
    "fuelLoaded": "can not be negative",
    "pilotName": "is required"
  }
}
```

- totalWeight, centreOfGravity and loadStatus are always calculated by the service; values sent for them are ignored.
- A post always adds a new load sheet (any loadSheetId sent is ignored); an update uses the id in the path.
- A body that isn't JSON, or a number sent as text (`"fuelLoaded": "full"`), also gets 400 Bad Request with a message.

Example body for an add (the worked example; the response has totalWeight 2495.0, centreOfGravity 43.26 and loadStatus PASS):

```json
{"flightDate": "2026-09-01", "tailNumber": "CGKDV", "pilotName": "Alex Martin", "emptyWeight": 1680, "emptyArm": 39.1,
 "frontSeatWeight": 340, "rearSeatWeight": 190, "baggageWeight": 45, "fuelLoaded": 40}
```

### Secured service (OAuth) ###

`GET /apisecure/LoadSheetService/v1/loadSheets` returns the load sheets only with a valid Google ID token (a JWT) in the header `Authorization: Bearer <token>`.

| Request | Result |
|---|---|
| Valid Google ID token | 200 OK with the load sheets |
| No token | 401 Unauthorized |
| Made-up, changed or expired token | 401 Unauthorized; the `WWW-Authenticate` header says why (`invalid_token`) |

`SecurityConfig` checks the token's signature against Google's published keys, that it was issued by Google (`accounts.google.com`), and that it hasn't expired.

To get a Google ID token (it lasts one hour):
1. Open the Google OAuth 2.0 Playground: https://developers.google.com/oauthplayground
2. In Step 1, type `openid email profile` in the "Input your own scopes" box, click **Authorize APIs**, and sign in with a Google account.
3. In Step 2, click **Exchange authorization code for tokens**.
4. Copy the `id_token` value from the response on the right (not the `access_token`).

### Swagger ###

http://localhost:8080/swagger-ui.html lists every REST service with its response codes, ready to try (**Try it out** → **Execute**). The add and update bodies start filled in with the worked example. For the secured service, click **Authorize**, paste the Google ID token, then try it; without the token it answers 401.

### GraphQL ###

http://localhost:8080/graphiql views and adds load sheets (schema: `src/main/resources/graphql/loadSheet.graphqls`).

```graphql
{ loadSheets { loadSheetId flightDate tailNumber pilotName totalWeight centreOfGravity loadStatus } }

{ loadSheetById(id: 1) { pilotName totalWeight centreOfGravity loadStatus } }

mutation {
  createLoadSheet(input: {flightDate: "2026-09-01", tailNumber: "CGKDV", pilotName: "Alex Martin",
    emptyWeight: 1680, emptyArm: 39.1, frontSeatWeight: 340, rearSeatWeight: 190, baggageWeight: 45, fuelLoaded: 40}) {
    loadSheetId totalWeight centreOfGravity loadStatus
  }
}
```

createLoadSheet uses the same rules as the form: invalid entries return an error with a message for each field (under `extensions.errors`), and nothing is saved.

### Client application ###

`Project/clients_that_use_web_services/aircraft_weight_balance_rest_client` is a console app for testing the REST services: **V** view all (a table), **O** view one, **A** add, **U** update (press Enter to keep a value), **D** delete. Every call shows the method, url and response code, and the service's messages for a 400 or 404.

Start the web app first, then run `LoadSheetRestClient` in IntelliJ, or from that folder: `mvn -q compile exec:java`. To call a different url, pass it as the program argument, e.g. `-Dexec.args="http://localhost:8081/api/LoadSheetService/v1/loadSheets"`.

### Postman ###

Import `Project/postman/aircraft_weight_balance.postman_collection.json` into Postman. It has 11 requests, each with a check of the response code (add, update and delete use the id of the load sheet the add created). **Run collection** runs them in order. Set the collection variable `googleIdToken` first for the valid-token request; `baseUrl` is `http://localhost:8080`.

### Unit tests ###

`LoadSheetServiceTest` calls the REST services through Spring MVC with a mocked repository (no database): a valid add returns 201 with the calculated values, invalid data returns 400 with the messages and isn't saved, a body that isn't JSON returns 400, and a missing id returns 404. `LoadSheetBOTest` has the two tests of the calculation: the topic document's worked example (2495 lb, CG 43.26 in, PASS) and the same load with full tanks (2573 lb, over the 2550 lb maximum, FAIL). Run them all with `mvn test`.

Built with Spring Web (`LoadSheetService`, `LoadSheetSecureService`), Spring Security OAuth2 Resource Server (`SecurityConfig`), springdoc-openapi (Swagger) and Spring for GraphQL (`LoadSheetGraphQLController`).
