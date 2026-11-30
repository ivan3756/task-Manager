# Architecture

The application is divided into layers:

- `model`: JavaFX-independent domain entities and enums.
- `repository`: SQLite persistence, schema initialization and JSON backup support.
- `algo`: graph algorithms and dependency analysis.
- `scheduler`: scheduling strategies, time slots and workload analysis.
- `validation`: validation results and domain validators.
- `service`: application-level orchestration.
- `Main`: JavaFX presentation and user interaction.

The UI talks to repository interfaces rather than embedding SQL. Core model and algorithm code does not depend on JavaFX. SQLite is initialized on startup and stores data in the user's home directory.

## Dependency direction

`ui/Main -> service/repository -> model`

`algo`, `scheduler` and `validation` depend on `model`, not on JavaFX.
