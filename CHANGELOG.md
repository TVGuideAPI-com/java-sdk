# Changelog

## 1.0.1 (26 December 2026)

- The README and the sport example asked for what the API does not take: events and premieres by `days`, upcoming events by `sport`, and a show's history without its dates. All are right now. The client itself is unchanged.

## 1.0.0 (22 December 2026)

- First release: a method for every endpoint of the [TV Guide API](https://tvguideapi.com/documentation), `paginate()` for every list, typed exceptions for every error code, retries on 429 and server errors with `Retry-After`, webhook signature checks, and a swappable transport. Java 11 or later, no dependencies.
- API changes are listed in the [API changelog](https://tvguideapi.com/documentation/changelog).
