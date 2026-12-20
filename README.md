# Marketplace E-Commerce - Multi-Boutique Marketplace

> **Plateforme de marketplace multi-boutiques** — Architecture microservices Spring Boot 3 + Angular 19

[![CI](https://github.com/gittka/mobileshop/actions/workflows/ci.yml/badge.svg)](https://github.com/gittka/mobileshop/actions/workflows/ci.yml)
[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=oracle&logoColor=white)](https://jdk.java.net/21)
[![Spring Boot 3.2.5](https://img.shields.io/badge/Spring%20Boot-3.2.5-6F7B25?logo=spring&logoColor=white)](https://spring.io/projects/spring-boot)
[![Angular 19](https://img.shields.io/badge/Angular-19-DD0031?logo=angular&logoColor=white)](https://angular.dev/)
[![License: Private](https://img.shields.io/badge/License-Private-red.svg)](LICENSE.md)

> **Repository** : [`gittka/mobileshop`](https://github.com/gittka/mobileshop) ·
> **Guide de contribution** : [CONTRIBUTING.md](CONTRIBUTING.md) ·
> **Architecture détaillée** : [ARCHITECTURE.md](ARCHITECTURE.md) ·
> **Lancement local** : [GUIDE_LANCEMENT_LOCAL.md](GUIDE_LANCEMENT_LOCAL.md) ·
> **Rapport de fin de projet** : [RAPPORT_FINAL.md](RAPPORT_FINAL.md)

---

## 📋 Vue d'ensemble du projet

Marketplace est une plateforme e-commerce complète permettant à des **particuliers et professionnels** de créer leurs propres boutiques en ligne et de commercialiser leurs articles. L'architecture suit un modèle **microservices** avec 11 services Spring Boot indépendants, communiquant via **REST synchrone** et **événements Kafka asynchrones**, le tout orchestré par un **API Gateway** et exposé via un **frontend Angular 19** servi par Nginx.

### ✨ Fonctionnalités clés

| Domaine | Fonctionnalités |
|---------|----------------|
| **Authentification & Utilisateurs** | Inscription, connexion JWT (access/refresh tokens), rôles (ADMIN, SELLER, CUSTOMER), profils, adresses, préférences |
| **Boutiques (Stores)** | Création/gestion de boutiques, statuts (PENDING/ACTIVE/SUSPENDED), logos/bannières (MinIO), commission configurable |
| **Catalogue & Produits** | Catégories arborescentes, produits avec variants (taille, couleur), stocks, images, recherche, filtres, produits vedettes/promotions |
| **Commandes & Panier** | Panier persistant, checkout, gestion statuts commande (PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED), annulation |
| **Paiements (SIMULÉS)** | **⚠️ Mode démo uniquement** — Simulation carte, mobile money (Airtel Money / Moov Money), virement bancaire. Architecture prête pour intégration prestataires réels. Devise par défaut : **XAF (FCFA)** |
| **Messagerie temps réel** | Conversations client↔vendeur, WebSocket, notifications push |
| **Avis & Modération** | Avis produits/boutiques (achat vérifié), réponses vendeurs, modération admin |
| **Notifications** | Email (via MailHog en dev), in-app, temps réel (WebSocket) |
| **Administration** | Dashboard global, gestion utilisateurs/boutiques/catégories/produits/avis/commandes, signalements |

---

## 🏗️ Architecture

```
┌──────────────────────────────────────────────────────────────────────────────┐
│                              CLIENT (Navigateur)                              │
│                           http://localhost:4200                               │
└──────────────────────────────────┬───────────────────────────────────────────┘
                                   │
                                   ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                            NGINX REVERSE PROXY                                │
│                         Ports 80/443 (TLS optionnel)                         │
│                    / → Frontend  |  /api/* → Gateway  |  /ws → Gateway       │
└──────────────────────────────────┬───────────────────────────────────────────┘
                                   │
               ┌───────────────────┼───────────────────┐
               ▼                   ▼                   ▼
┌──────────────────────┐ ┌──────────────────┐ ┌──────────────────────┐
│   FRONTEND (Angular) │ │  API GATEWAY     │ │   WEBSOCKET (/ws)    │
│   Port 4200 (80)     │ │  Port 8080       │ │   via Gateway        │
│   Nginx statique     │ │  Spring Cloud    │ │   (Messaging,        │
└──────────────────────┘ │  Gateway         │ │    Notifications)    │
                         └────────┬─────────┘ └──────────────────────┘
                                  │
        ┌─────────────────────────┼─────────────────────────┐
        │                         │                         │
        ▼                         ▼                         ▼
┌───────────────┐       ┌─────────────────┐       ┌─────────────────┐
│  IDENTITY     │       │     USER        │       │     STORE       │
│  SERVICE      │       │    SERVICE      │       │    SERVICE      │
│  :8081        │       │   :8082         │       │   :8083         │
│  identity_db  │       │   user_db       │       │   store_db      │
└───────┬───────┘       └────────┬────────┘       └────────┬────────┘
        │                        │                        │
        ▼                        ▼                        ▼
┌───────────────┐       ┌─────────────────┐       ┌─────────────────┐
│  CATALOG      │       │     ORDER       │       │    PAYMENT      │
│  SERVICE      │       │    SERVICE      │       │    SERVICE      │
│  :8084        │       │   :8085         │       │   :8086         │
│  catalog_db   │       │   order_db      │       │   payment_db    │
│  + Elasticsearch      └────────┬────────┘       └────────┬────────┘
└───────┬───────┘                │                         │
        │                        ▼                         ▼
        ▼               ┌─────────────────┐       ┌─────────────────┐
┌───────────────┐       │  MESSAGING      │       │    REVIEW       │
│  ELASTICSEARCH│       │  SERVICE        │       │  SERVICE        │
│  :9200        │       │  :8087          │       │  :8088          │
│  (Recherche)  │       │  messaging_db   │       │  review_db      │
└───────────────┘       └────────┬────────┘       └────────┬────────┘
                                 │                         │
                                 ▼                         ▼
                       ┌─────────────────┐       ┌─────────────────┐
                       │  NOTIFICATION   │       │   ADMIN         │
                       │  SERVICE        │       │  SERVICE        │
                       │  :8089          │       │  :8090          │
                       │  notification_db│       │  admin_db       │
                       └────────┬────────┘       └─────────────────┘
                                │
                                ▼
                    ┌───────────────────────┐
                    │   INFRASTRUCTURE      │
                    │  PostgreSQL :5432     │
                    │  Redis :6379          │
                    │  Kafka :9092          │
                    │  MinIO :9000/9001     │
                    │  MailHog :1025/8025   │
                    │  Zookeeper :2181      │
                    └───────────────────────┘
```

### Mermaid Diagram

```mermaid
graph TB
    Client[Client Navigateur<br/>localhost:4200]
    Nginx[Nginx Reverse Proxy<br/>Ports 80/443]
    Frontend[Frontend Angular<br/>Nginx Statique :80]
    Gateway[API Gateway<br/>Spring Cloud Gateway :8080]
    WS[WebSocket<br/>via Gateway :8080]

    Identity[Identity Service<br/>:8081<br/>identity_db]
    User[User Service<br/>:8082<br/>user_db]
    Store[Store Service<br/>:8083<br/>store_db + MinIO]
    Catalog[Catalog Service<br/>:8084<br/>catalog_db + Elasticsearch]
    Order[Order Service<br/>:8085<br/>order_db]
    Payment[Payment Service<br/>:8086<br/>payment_db]
    Messaging[Messaging Service<br/>:8087<br/>messaging_db]
    Review[Review Service<br/>:8088<br/>review_db]
    Notification[Notification Service<br/>:8089<br/>notification_db]
    Admin[Admin Service<br/>:8090<br/>admin_db]

    PG[(PostgreSQL<br/>:5432<br/>10 DBs)]
    Redis[(Redis<br/>:6379)]
    Kafka[(Kafka<br/>:9092)]
    MinIO[(MinIO<br/>:9000/9001)]
    MailHog[(MailHog<br/>:1025/8025)]
    ZK[(Zookeeper<br/>:2181)]
    ES[(Elasticsearch<br/>:9200)]

    Client --> Nginx
    Nginx --> Frontend
    Nginx --> Gateway
    Nginx --> WS

    Gateway --> Identity
    Gateway --> User
    Gateway --> Store
    Gateway --> Catalog
    Gateway --> Order
    Gateway --> Payment
    Gateway --> Messaging
    Gateway --> Review
    Gateway --> Notification
    Gateway --> Admin

    Identity --> PG
    User --> PG
    Store --> PG
    Store --> MinIO
    Catalog --> PG
    Catalog --> ES
    Order --> PG
    Payment --> PG
    Messaging --> PG
    Review --> PG
    Notification --> PG
    Admin --> PG

    Identity --> Kafka
    User --> Kafka
    Store --> Kafka
    Catalog --> Kafka
    Order --> Kafka
    Payment --> Kafka
    Messaging --> Kafka
    Review --> Kafka
    Notification --> Kafka
    Admin --> Kafka

    Identity --> Redis
    User --> Redis
    Store --> Redis
    Catalog --> Redis
    Order --> Redis
    Payment --> Redis
    Messaging --> Redis
    Review --> Redis
    Notification --> Redis
    Admin --> Redis

    Notification --> MailHog
    Identity --> MailHog

    Kafka --> ZK
```

---

## 🔧 Prérequis

| Outil | Version | Notes |
|-------|---------|-------|
| **Windows 11** | 22H2+ | Recommandé avec WSL2 |
| **Docker Desktop** | 4.x+ | Inclut Docker Compose v2 |
| **WSL2** | Dernière | Backend Docker recommandé |
| **RAM** | 8 Go min, 16 Go recommandé | 11 services + infrastructure |
| **Espace disque** | 20 Go+ | Images, volumes, build artifacts |

> ℹ️ **Recommandation** : les 11 services + l'infrastructure consomment ~6–8 Go de RAM.
> Sur WSL2 / Docker Desktop, réservez au moins 8 Go au runtime.
> Les correctifs de `docker-compose.yml`, des Dockerfiles et des health checks ont fait
> l'objet d'une revue statique du code et de l'arborescence ; la validation
> d'exécution (`docker compose up --build`) s'effectue sur la machine cible
> équipée de Docker (voir § Limitations connues, #1).

---

## 🚀 Démarrage rapide

### 1. Configuration de l'environnement

```bash
# À la racine du projet
cd marketplace

# Copier le fichier d'exemple d'environnement
cp .env.example .env

# Éditer .env avec vos valeurs (surtout JWT_SECRET en production !)
# Les valeurs par défaut dans .env.example fonctionnent pour le développement local
```

### 2. Construction et démarrage

```bash
# Construire toutes les images et démarrer en arrière-plan
docker compose up --build -d

# Vérifier l'état des services
docker compose ps

# Suivre les logs du gateway (point d'entrée principal)
docker compose logs -f api-gateway

# Logs d'un service spécifique
docker compose logs -f identity-service
docker compose logs -f catalog-service
```

### 3. Arrêt et nettoyage

```bash
# Arrêt simple (garde les volumes = données persistées)
docker compose down

# Arrêt + suppression des volumes (EFFACE TOUTES LES DONNÉES)
docker compose down -v

# Redémarrage rapide (sans rebuild)
docker compose up -d

# Rebuild d'un service spécifique
docker compose build api-gateway
docker compose up -d api-gateway
```

---

## 🌐 URLs d'accès

### Applications principales

| Service | URL | Description |
|---------|-----|-------------|
| **Frontend** | http://localhost:4200 | Application Angular (via Nginx) |
| **API Gateway** | http://localhost:8080 | Point d'entrée REST unique |
| **Nginx Proxy** | http://localhost:80 / https://localhost:443 | Reverse proxy unifié |

### Interfaces d'administration & monitoring

| Service | URL | Description |
|---------|-----|-------------|
| **MinIO Console** | http://localhost:9001 | Gestion buckets/fichiers (minioadmin / minioadmin123) |
| **MailHog UI** | http://localhost:8025 | Emails de test capturés |
| **Kafka (externe)** | localhost:29092 | Accès hôte pour outils externes |

### Swagger UI / OpenAPI (par service)

| Service | Port | Swagger URL | Note |
|---------|------|-------------|------|
| **Identity Service** | 8081 | ❌ Non configuré | SpringDoc absent |
| **User Service** | 8082 | http://localhost:8082/swagger-ui.html | ✅ |
| **Store Service** | 8083 | http://localhost:8083/swagger-ui.html | ✅ |
| **Catalog Service** | 8084 | http://localhost:8084/swagger-ui.html | ✅ |
| **Order Service** | 8085 | http://localhost:8085/swagger-ui.html | ✅ |
| **Payment Service** | 8086 | http://localhost:8086/swagger-ui.html | ✅ |
| **Messaging Service** | 8087 | http://localhost:8087/swagger-ui.html | ✅ |
| **Review Service** | 8088 | http://localhost:8088/swagger-ui.html | ✅ |
| **Notification Service** | 8089 | http://localhost:8089/swagger-ui.html | ✅ |
| **Admin Service** | 8090 | http://localhost:8090/swagger-ui.html | ✅ |
| **API Gateway** | 8080 | ❌ Non configuré | SpringDoc absent |

> 💡 **Note** : Identity Service et API Gateway n'ont pas la dépendance `springdoc-openapi-starter-webmvc-ui` dans leur `pom.xml`. Les autres services exposent Swagger sur `/swagger-ui.html` et l'OpenAPI spec sur `/v3/api-docs`.

### Health Checks (Actuator)

Tous les services exposent `/actuator/health` (ex: `http://localhost:8081/actuator/health`). Le `docker-compose.yml` configure des health checks Docker natifs pointant vers cet endpoint.

---

## 👤 Comptes de démonstration

Ces comptes sont **créés automatiquement** au premier démarrage (seed data Flyway).

| Rôle | Email | Mot de passe |
|------|-------|--------------|
| **Admin** | admin@marketplace.local | Admin@123 |
| **Vendeur 1** | seller1@marketplace.local | Seller@123 |
| **Vendeur 2** | seller2@marketplace.local | Seller@123 |
| **Client 1** | customer1@marketplace.local | Customer@123 |
| **Client 2** | customer2@marketplace.local | Customer@123 |

> ⚠️ **Avertissement** : Ces comptes sont **destinés au développement/démo uniquement**. En production, changez **tous** les mots de passe et le `JWT_SECRET` (voir `.env.example`).

---

## ⚠️ Limitations connues

| # | Limitation | Impact | Contournement / Statut |
|---|------------|--------|------------------------|
| **1** | **Validation d'exécution à faire sur la machine cible** | La revue du compose / Dockerfiles / health checks a été faite statiquement ; `docker compose up --build` doit être exécuté sur une machine équipée de Docker pour valider le cluster complet | Documentation fournie ; Docker (v29) disponible sur l'environnement de travail ; runtime complet **à valider** par `docker compose up --build` sur la machine cible. Le chemin de sortie du frontend a été vérifié contre un artefact de build local (`dist/marketplace-frontend/browser/`). |
| **2** | **Elasticsearch requis par `catalog-service`** | Le service catalogue ne démarre pas sans Elasticsearch | ✅ **Ajouté dans `docker-compose.yml`** (service `elasticsearch`) |
| **3** | **Identity Service & API Gateway sans Swagger** | Pas d'UI Swagger pour ces 2 services | Ajouter `springdoc-openapi-starter-webmvc-ui` dans leurs `pom.xml` |
| **4** | **Paiements SIMULÉS uniquement** | Aucune transaction réelle possible | Architecture extensible pour Airtel Money / Moov Money / Cartes |
| **5** | **Pas de TLS par défaut** | HTTP simple sur tous les ports | Certificats à déposer dans `nginx/ssl/` et décommenter bloc TLS dans `nginx/nginx.conf` |
| **6** | **Frontend build output imbriqué** | `dist/marketplace-frontend/browser/browser/` | ✅ **Corrigé** : Dockerfile mis à jour pour copier le bon répertoire vers `/usr/share/nginx/html` |
| **7** | **`INTERNAL_SERVICE_TOKEN` de service-à-service** | Communication sécurisée identity/notification | ✅ **Configuré** : Défini via variables d'environnement dans le compose |
| **8** | **Pas de service Discovery (Eureka/Consul)** | URLs services en dur dans config | Utilise noms DNS Docker Compose (ex: `catalog-service:8084`) |

> **Note (validation du runtime)** : les correctifs de `docker-compose.yml`,
> des Dockerfiles et des health checks sont le fruit d'une revue statique du
> code et de l'arborescence. Docker (v29) est disponible sur l'environnement de
> travail ; le cluster complet reste **à valider** par `docker compose up
> --build` sur la machine cible. Le chemin de sortie du frontend a en revanche
> été vérifié contre un artefact de build local
> (`dist/marketplace-frontend/browser/`). Le fallback « Lancer sans Docker
> (dev) » (§ Développement) permet de travailler sans Docker, à condition
> d'avoir l'infrastructure locale (PostgreSQL/Redis/Kafka/MinIO).

---

## 🗂️ Structure du projet

```
marketplace/
├── .env.example                 # Variables d'environnement (template, commité)
├── .env                        # Valeurs locales (créé par l'utilisateur, gitignoré)
├── .gitignore                  # Exclut .env, target/, dist/, node_modules/, IDE
├── .github/                    # CI, CODEOWNERS, Dependabot, templates issue/PR
│   ├── workflows/ci.yml        #  Backend (mvn verify) + Frontend (ng build)
│   ├── CODEOWNERS              # Reviewers par domaine
│   ├── dependabot.yml          # Audit Maven + npm + GitHub Actions
│   ├── ISSUE_TEMPLATE/         # Bug report, feature request
│   └── pull_request_template.md
├── docker-compose.yml          # Orchestration complète (20 services)
├── README.md                   # Ce fichier
├── CONTRIBUTING.md             # Workflow de contribution
├── ARCHITECTURE.md             # Documentation architecture détaillée
├── GUIDE_LANCEMENT_LOCAL.md    # Lancement local sans Docker
├── RAPPORT_FINAL.md            # Rapport de fin de projet
├── init-scripts/
│   └── 01-create-databases.sh  # Crée les 10 DBs PostgreSQL au 1er démarrage
├── nginx/
│   ├── nginx.conf              # Reverse proxy principal (ports 80/443)
│   └── ssl/                    # Certificats TLS (optionnel, gitignoré)
├── frontend/                   # Application Angular 19
│   ├── Dockerfile              # Build multi-stage + Nginx
│   ├── nginx.conf             # Config Nginx pour SPA + proxy /api/
│   └── src/                   # Code source Angular
├── api-gateway/                # Spring Cloud Gateway (port 8080)
├── identity-service/           # Auth/JWT/Rôles (port 8081)
├── user-service/               # Profils/Adresses (port 8082)
├── store-service/              # Boutiques/MinIO (port 8083)
├── catalog-service/            # Produits/Recherche/ES (port 8084)
├── order-service/              # Commandes/Panier (port 8085)
├── payment-service/            # Paiements simulés (port 8086)
├── messaging-service/          # Chat/WebSocket (port 8087)
├── review-service/             # Avis/Modération (port 8088)
├── notification-service/       # Notifs Email/WS (port 8089)
├── admin-service/              # Admin/Modération (port 8090)
└── common/                     # Module partagé (DTOs, exceptions, events, utils)
```

---

## 🔐 Sécurité & Configuration

### JWT & Authentification

- **Algorithme** : HS256 (secret partagé fleet-wide via `JWT_SECRET`)
- **Access Token** : 15 min, claims: `sub`, `email`, `roles`, `permissions`, `storeId` (si SELLER)
- **Refresh Token** : 7 jours, rotation, stocké en DB (hashé)
- **Révocation** : Liste de blocage Redis pour logout immédiat

### Variables critiques (voir `.env.example`)

| Variable | Description | Défaut | **À changer en prod** |
|----------|-------------|--------|----------------------|
| `JWT_SECRET` | Clé de signature HS256 (base64, 256+ bits) | `bXktc2VjcmV0...` | **OBLIGATOIRE** |
| `POSTGRES_PASSWORD` | Mot de passe DB superuser | `marketplace` | Oui |
| `MINIO_ROOT_USER` / `MINIO_ROOT_PASSWORD` | Accès MinIO (S3) | `minioadmin` / `minioadmin123` | Oui |
| `INTERNAL_SERVICE_TOKEN` | Token service-à-service (identity↔notification) | *(vide)* | Oui, valeur partagée |

### Variables réellement consommées par `docker compose`

`docker-compose.yml` ne lit que **5** variables d'environnement, toutes avec une
valeur par défaut (syntaxe `${VAR:-défaut}`) : `POSTGRES_PASSWORD`, `JWT_SECRET`,
`MINIO_ROOT_USER`, `MINIO_ROOT_PASSWORD`, `INTERNAL_SERVICE_TOKEN`. Autrement dit,
`docker compose up` démarre tel quel **sans fichier `.env`** (les défauts de
développement s'appliquent). Le reste de `.env.example` (hosts/port des services,
`*_SERVICE_URL`, `SPRING_*`, `DB_*`, `APP_*`) ne concerne que les exécutions
locales **Spring Boot / Maven** (profil `default`), pas le compose.

> Choix retenu : documenter les variables requises plutôt qu'ajouter
> `env_file: .env` (il n'existe pas de `.env` par défaut ; un `env_file` non
> optionnel ferait échouer `docker compose` si le fichier est absent). Pour
> surcharger les valeurs, soit copier `.env.example` → `.env` (compose lit
> `./.env` automatiquement), soit exporter les variables dans l'environnement.

---

## 📦 Événements Kafka (extrait)

| Topic | Producteur | Consommateurs | Description |
|-------|------------|---------------|-------------|
| `user.created` | Identity | User, Store, Notification | Nouvel utilisateur |
| `store.created` | Store | Catalog, Notification, Admin | Nouvelle boutique |
| `product.published` | Catalog | Search, Notification | Produit publié |
| `order.created` | Order | Payment, Store, Notification, Messaging | Nouvelle commande |
| `payment.completed` | Payment | Order, Store, Notification | Paiement confirmé |
| `message.sent` | Messaging | Notification | Nouveau message |
| `review.created` | Review | Store, Notification, Admin | Nouvel avis |

Format événement : JSON avec `eventId`, `eventType`, `timestamp`, `version`, `source`, `data`, `metadata` (correlationId, causationId).

---

## 🛠️ Développement

### Build local (sans Docker)

```bash
# Backend - à la racine (nécessite Java 21, Maven 3.9+)
mvn clean install -DskipTests

# Frontend
cd frontend
npm ci
npm run build -- --configuration production
# Sortie: dist/marketplace-frontend/browser/browser/
```

### Lancer sans Docker (dev)

Mode alternatif pour développer sur la machine locale **sans** `docker compose`
(nécessite un PostgreSQL, Redis, Kafka et MinIO déjà disponibles en local,
par ex. via WSL2 ou des conteneurs séparés). Le profil Spring `default` pointe
tout vers `localhost` (`localhost:5432`, `localhost:6379`, `localhost:9092`,
`mailhog:1025` → `localhost:1025`).

```bash
# 1. Infrastructure locale (PostgreSQL, Redis, Kafka, MinIO)
#    - Le script init-scripts/01-create-databases.sh n'est pas exécuté
#      hors Docker : créer manuellement les 10 bases (identity_db ... admin_db).
#    - Déposer les certificats si TLS requis, etc.

# 2. Résoudre les dépendances Maven hors-ligne (une seule fois)
mvn dependency:go-offline -B

# 3. Lancer chaque service avec son port et sa base (extrait)
#    Chaque service gère sa propre migration Flyway au démarrage.
mvn -pl identity-service   spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8081"
mvn -pl user-service       spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8082"
mvn -pl store-service      spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8083"
# ... et ainsi de suite pour catalog (8084), order (8085), payment (8086),
#     messaging (8087), review (8088), notification (8089), admin (8090).
# L'API Gateway (8080) et les services peuvent aussi être lancés via
# `java -jar <svc>/target/*.jar` une fois les JAR produits par `mvn install`.

# 4. Frontend (développement, proxy /api et /ws vers localhost:8080)
cd frontend
npm start        # sert sur http://localhost:4200 (proxy.conf.json)
```

> Le profil `docker` (utilisé par `docker compose`) est inutile ici : c'est le
> profil `default` (valeur par défaut) qui s'applique et qui cible `localhost`.
> La production d'un `npm run build` sert le SPA statique ; la base API est
> alors à exposer via un serveur web (ou le proxy dev `npm start`).

### Profils Spring

- `docker` : Activé par `SPRING_PROFILES_ACTIVE=docker` dans compose (utilise noms DNS Docker)
- `default` : Config locale (localhost pour DB, Kafka, Redis, MinIO)

### Migrations Flyway

Chaque service gère ses propres migrations dans `src/main/resources/db/migration/`. Elles s'exécutent **automatiquement** au démarrage du service (profil `docker` inclus).

### Logs structurés

Format : `%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n`

Niveaux par défaut : `INFO` pour infrastructure, `DEBUG` pour code métier (`com.marketplace.*`).

---

## 🧪 Tests frontend (E2E / Playwright)

Le frontend Angular 19 est couvert par une suite de tests E2E Playwright (Chromium + Chromium mobile) qui s'exécutent contre le **build de production** servi statiquement, avec le backend API mocké (réponses CORS, enveloppes `ApiResponse` Spring-style, fixtures réalistes).

### Fichiers E2E (`frontend/e2e/`)

| Fichier | Rôle |
|---------|------|
| `playwright.config.ts` | Projets Chromium + Chromium-mobile, `baseURL http://localhost:4300`, `webServer` servant `dist/marketplace-frontend/browser/browser` via `serve-dist.mjs`. |
| `serve-dist.mjs` | Serveur SPA statique sans dépendance (port 4300, surchargeable via `E2E_PORT`). Fallback SPA vers `index.html` pour le routage Angular. Ne proxie pas `/api` (le mock gère les appels API). |
| `api-mock.ts` | Mock de `http://localhost:8080/api/**` avec CORS headers et réponses `OPTIONS`. Scénarios paramétrables (roles, erreurs 404/500, pages vides, latence). |
| `smoke.spec.ts` | 5 tests smoke : page d'accueil, navigation catalogue, découverte boutiques, panier/checkout, accès espace vendeur. |

### Lancer les tests E2E

```bash
cd frontend

# 1. Construire le frontend en production (requis une fois)
npm run build

# 2. Lancer la suite E2E (Chromium)
npx playwright test --project=chromium

# 3. Tous les projets (Chromium + mobile)
npx playwright test
```

Résultat attendu : **5/5 tests passent** (home, catalog navigation, store discovery, cart/checkout flow, seller workspace).

> ⚠️ Le rapport HTML et les traces s'écrivent dans `playwright-report/` et `test-results/` — ces répertoires sont **gitignorés** et ne doivent pas être commités.

## 📚 Documentation complémentaire

- **ARCHITECTURE.md** : Architecture détaillée, modèles de données, contrats API, événements Kafka, sécurité, ADR
- **GUIDE_LANCEMENT_LOCAL.md** : Lancement local pas-à-pas sans Docker
- **RAPPORT_FINAL.md** : Rapport de fin de projet (statut, tests, données démo, limitations)
- **CONTRIBUTING.md** : Workflow git, conventions, cycle de développement

---

## ⚙️ CI/CD & Repository GitHub

Le dépôt [`gittka/mobileshop`](https://github.com/gittka/mobileshop) suit les bonnes
pratiques de **gestion de version** et de **system design** :

### Pipeline CI (`.github/workflows/ci.yml`)

| Job | Déclencheur | Ce qu'il vérifie |
|-----|-------------|------------------|
| `backend` | push / PR sur `main` | `mvn clean verify` — compilation + **57 tests** des 11 services (Java 21, cache Maven) |
| `frontend` | push / PR sur `main` | `npm ci` + build production Angular (Node 20, cache npm) |

- Les deux jobs tournent **en parallèle** et échouent indépendamment.
- Les rapports surefire (`*.xml`) et le `dist/` du frontend sont archivés
  comme artefacts pour inspection post-PR.
- La CI **ne démarre pas** le cluster Docker : l'action `docker compose up`
  est réservée à la machine cible (design : CI = preuve de compilation & de
  tests ; runtime = infrastructure).

### Sécurité & ownership

- **`.gitignore`** exclut `.env`, les build outputs (`target/`, `dist/`,
  `node_modules/`), l'état IDE, et les secrets. Seuls source, config et docs
  sont suivis.
- **`CODEOWNERS`** désigne les reviewers par domaine (infra, `common/`, chaque
  service, frontend, CI).
- **Dependabot** (`dependabot.yml`) audite chaque semaine : Maven, npm et
  GitHub Actions.
- **Templates d'issues & de PR** : signalements de bugs / features structurés,
  checklist PR (tests, secrets, contrats, Flyway, docs).

### Branching & flux

```
main  ──(branch protection : CI verte obligatoire)──►  production
  │
  └─ feature/* / fix/* ──► PR ──► revue CODEOWNERS ──► merge
```

Recommandé (à activer dans Settings → Branches) :

- Protection de `main` : require status checks `backend` + `frontend`.
- PR obligatoires, revue par 1 owner, suppression des branches de fusion.
- Tags sémantiques à chaque livraison (`v1.0.0`, …) + `CHANGELOG`.

---

## 🤝 Contribution

Voir [CONTRIBUTING.md](CONTRIBUTING.md) pour le workflow détaillé. En bref :

1. Clonez / fork le projet
2. Créez une branche (`git checkout -b feature/amazing-feature`)
3. Committez (`git commit -m 'feat(scope): …'`)
4. Push (`git push origin feature/amazing-feature`)
5. Ouvrez une Pull Request (template pré-rempli)

> Règle du dépôt : aucun commit ni description de PR ne doit contenir de
> ligne de co-auteur, de signature robot, ou de marqueur d'outillage IA.

---

## 📄 Licence

Projet privé — Tous droits réservés.

---

> **Dernière mise à jour** : 2026-12-20  
> **Version** : 1.0.0-SNAPSHOT  
> **Auteur** : Équipe DevOps / Documentation Marketplace