# Release Notes

## v0.3.0 — Complete Population Reporting

Implements 32 of 32 coursework report requirements (100%). See the [implemented reports table](../README.md#implemented-reports) for commands and output evidence.

### Reports added since v0.2.1

- PB-02 to PB-06: country reports by continent or region, plus top-N country reports worldwide, by continent, and by region.
- PB-07 to PB-12: city reports worldwide, by continent, region, country, and district, plus the worldwide top-N cities report.
- PB-28 and PB-29: population totals for a selected region and country.

### Testing, deployment, and documentation

- Expanded the MySQL integration suite with city and country report checks and an empty-result case (#97).
- Restored TCP connections for MySQL service health checks and fixture loading in CI (#107).
- Added tag-triggered GitHub Release publishing with the executable JAR (#108).
- Added package-level Java documentation and improved Javadoc for application classes (#109).

## v0.2.1 — Metadata and Documentation Correction

- Corrected the Maven project version for the patch release.
- Updated the README report-completion summary to include all 19 implemented reports.
- Added release notes and verification evidence for the preceding v0.2.0 release.

This patch follows the published `v0.2.0` release. The existing `v0.2.0` tag remains unchanged.

## v0.2.0 — Population Reports and DevOps Improvements

19 of 32 report requirements implemented (59.375%).

### Reports

- PB-01: countries in the world by population.
- PB-13 to PB-16: Top N cities by continent, region, country and district.
- PB-17 to PB-19: capital cities by population in the world, a continent and a region.
- PB-20 to PB-22: Top N capital cities in the world, a continent and a region.
- PB-23 to PB-25: population distribution by continent, region and country.
- PB-26: world population.
- PB-27: selected continent population.
- PB-30: selected district population.
- PB-31: selected city population.
- PB-32: five-language population report.

### Process and quality

- MySQL integration tests and coverage reporting (#77).
- GitHub bug-reporting workflow (#75).
- Permanent release route `develop → release → master → develop` (#66, #81).
- Updated use case diagram (#45).

### Verification (2026-10-13)

- `docker build` ran `mvn clean verify` with Java 17: 146 tests, 0 failures.
- Docker Compose with MySQL 8.4.11 and the team's `world.sql` fixture from PB-01
  commit `554f835` (239 countries, 4,079 cities):

```text
PB-01                      CHN | China | Asia | Eastern Asia | 1,277,558,000 | Peking
PB-26                      World | 6,078,749,450
PB-27 Europe               Europe | 730,074,600
PB-30 Scotland             Scotland | 1,429,620
PB-31 Edinburgh            Edinburgh | 450,180
PB-32                      Chinese | 1,191,843,539 | 19.61% (first of 5 rows)
--top-capitals-world 3     Seoul, Jakarta, Ciudad de México
PB-13 Asia 3               Mumbai (Bombay), Seoul, Shanghai
```

## v0.1.0 — Project Foundation

Java 17 Maven application, executable JAR, multi-stage Docker image, Docker Compose environment, GitHub Actions CI, GitFlow branches, team documentation and the product backlog.
