# Contribuer au Marketplace

Bienvenue ! Ce dépôt regroupe **11 microservices Spring Boot 3 (Java 21)** + un
frontend **Angular 19**, orchestrés par Docker Compose. Voici comment travailler
propresment dessus.

## 1. Règles du jeu

- **Sécurité d'abord.** Ne committez **jamais** de secret, `.env`, ou PII réelle.
  Tous les secrets vivent dans `.env` (gitignoring) et `.env.example` est le
  template. Voir `.github/CODEOWNERS` pour les reviewers par domaine.
- **Isolation des microservices.** Un service ne compile **jamais** contre les
  binaries d'un autre : chaque module déclare ses propres Feign clients et
  miroirs DTO dans `client.dto.*`. Les exports passent par REST / événements
  Kafka uniquement.
- **Conventions de code** (nommage, packages, événements, DB) : voir
  `.claude/git-config.md`. C'est le contrat immuable du repo.

## 2. Workflow Git

```bash
# 1. Puller main
git pull origin main

# 2. Créer une branche feature
git checkout -b feature/nom-de-la-feature

# 3. Commit atomiques, message formaté
git commit -m "feat(order): add shipment tracking endpoint"

# 4. Push + PR
git push origin feature/nom-de-la-feature
```

### Format des commits (Conventional Commits recommandé)

```
type(scope): message
```

Types : `feat`, `fix`, `refactor`, `docs`, `test`, `chore`, `build`, `ci`.
Scope = nom du module touché (`order`, `catalog`, `frontend`, …).

**Règle du dépôt** : aucun message de commit ne doit contenir de ligne de
co-auteur, de signature robot, de marqueur d'outillage IA, ou de mention
d'assistant. Les messages de commit se limitent à la description du
changement. Même règle pour les descriptions de pull request.

## 3. Cycle de développement local

Sans Docker (développement service par service) :

```bash
# 1. Backend — installer les modules (Java 21 + Maven 3.9+)
mvn clean install -DskipTests

# 2. Lancer un service (extrait)
mvn -pl order-service spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8085"

# 3. Frontend
cd frontend
npm ci
npm start      # http://localhost:4200, proxy /api + /ws vers :8080
```

Avec Docker (orchestration complète) :

```bash
cp .env.example .env        # éditer JWT_SECRET, POSTGRES_PASSWORD, …
docker compose up --build -d
docker compose ps           # vérifier les health checks
```

## 4. Tester

- **Backend** : `mvn verify` (JUnit 5 + Mockito, 57 tests / 0 failures).
- **Frontend** : `npm run build` doit réussir en production.
- La CI (`.github/workflows/ci.yml`) exécute les deux sur chaque PR. Ne mergez
  pas une PR dont la CI est rouge.

## 5. Migrations Flyway

Chaque service possède ses propres migrations dans
`src/main/resources/db/migration/V{n}__description.sql`.

- **Ne renumérez jamais** une migration existante une fois appliquée.
- Nouvelle migration = nouveau `V{n+1}` (n = dernier numéro présent).
- Les migrations s'exécutent au démarrage du service ; testez `docker compose
  up` sur un volume propre pour valider l'ordre d'application.

## 6. Pull Request

La PR doit :

1. Résumer le changement et son impact (module, API, événements).
2. Lister les étapes de vérification (URL, compte démo, commande curl).
3. Passer la CI verte (build backend + build frontend).
4. Être revue par au moins un owner (`CODEOWNERS`).

Template de PR pré-rempli dans `.github/pull_request_template.md`.

## 7. Où poser les questions

- **Bug / limitation** : ouvrez une issue (`.github/ISSUE_TEMPLATE/bug_report.yml`).
- **Nouvelle fonctionnalité** : `.github/ISSUE_TEMPLATE/feature_request.yml`.
- **Documentation** : `ARCHITECTURE.md` pour les décisions de design,
  `GUIDE_LANCEMENT_LOCAL.md` pour le lancement local, `RAPPORT_FINAL.md` pour
  l'état du projet.

Merci !
