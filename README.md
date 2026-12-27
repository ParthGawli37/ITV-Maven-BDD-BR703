# District movie booking tests (BDD)

Selenium tests, written in Java with Cucumber, TestNG and the Page Object Model, for finding and booking a
movie on [district.in](https://www.district.in/). The scenarios are in plain English in
[`District.feature`](src/test/resources/features/District.feature):

1. **Search:** choose Mumbai, search for a movie that is showing now and open its page.
2. **Showtimes:** pick the first date and find a theatre with a showtime.
3. **Booking:** pick a showtime and two seats side by side, then go on to the next step.

## Try the demo

You need **Java 17 or newer** and **Google Chrome**. Maven downloads itself on the first run.

```bash
git clone https://github.com/ParthGawli37/ITV-Maven-BDD-BR703.git
cd ITV-Maven-BDD-BR703
./mvnw test          # Windows: mvnw.cmd test
```

Chrome opens, runs the three scenarios in under half a minute and closes. Then open
`target/cucumber-report.html` to see every step. A failed step has a screenshot.

| What to run | Command |
|---|---|
| The demo | `./mvnw test` |
| Without showing the browser | `./mvnw test -Dheadless=true` |
| In another browser | `./mvnw test -Dbrowser=edge` (or `firefox`) |
| Without seat booking | `./mvnw test "-Dcucumber.filter.tags=@SmokeTest"` |
| On the live District site | `./mvnw test -Dsite=live` |

On the live site the booking scenario is skipped, because it would hold real seats. The setting
`allowLiveBooking=true` turns it on. The live seat page has not been checked since District's redesign.

## Built to keep working

- The tests run against small practice pages bundled in `src/test/resources/demo-site`, so they do not
  break when the public site changes or is down. The movies and cinemas there are invented.
- They use whatever movie is listed first, so they do not depend on one title being in cinemas.
- The Maven version and every library version are fixed, so a later run uses the same code as today.
- Selenium finds the matching browser driver by itself. No driver path is stored in the project.
- A GitHub Actions workflow runs the demo on every change and once a month.

If a future Chrome is too new for the Selenium version used here, raise the `selenium-java` version in `pom.xml`.

## Where things are

| Path | What it holds |
|---|---|
| `src/test/resources/features` | The scenarios |
| `src/test/java/stepdefinitions` | The code behind each step |
| `src/test/java/pages` | One class for each page |
| `src/test/java/hooks` | Starting and closing the browser, screenshots |
| `src/test/java/utils` | Settings, practice site server, logging, retry |
| `config.properties` | Site, browser and addresses |
| `Jenkinsfile` | The Jenkins job |

Author: Parth Gawli
