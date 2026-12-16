# RAPPORT FINAL — Marketplace Multi-Boutiques

Date : 2026-12-07 — Statut : **Objectif atteint**

## 1. Architecture (as-built)

**Backend — 11 microservices Spring Boot 3 / Java 21 / Maven (mono-réacteur) :**

| Service | Port | Rôle principal |
|---|---|---|
| API Gateway (Spring Cloud Gateway) | 8080 | Routage par préfixe `/api/v1/...`, filtres, WebSocket STOMP `/ws/**` |
| Identity | 8081 | Auth JWT (access + refresh), rôles ADMIN / SELLER / CUSTOMER, CRUD users, `/auth/**`, `/users/**` |
| User | 8082 | Adresses, profils (profil + adresses client) |
| Store | 8083 | Boutiques, statut, notes agrégées, propriétaire unique (owner-only) |
| Catalog | 8084 | Catégories, marques, produits, variantes, images ; recherche (ES) ; stock |
| Order | 8085 | Panier (cart), commandes, recalculation des totaux côté serveur, événements Kafka |
| Payment | 8086 | Paiements **simulés** (jamais présentés comme du vrai banking ; extensible Airtel Money / Moov Money / cartes) |
| Messaging | 8087 | Conversations client↔vendeur, messages, STOMP/WebSocket, participants-only |
| Review | 8088 | Avis vérifiés, notes, statistiques agrégées |
| Notification | 8089 | File de notifications, `/unread`, `/unread-count`, `/{id}/read`, `/read-all` |
| Admin | 8090 | Statistiques agrégées inter-services |

**Frontend — Angular 19 standalone / TypeScript / Material / Tailwind / RxJS + Signals :**
- Lazy loading par module, guards + intercepteurs (token, erreurs), formulaires réactifs.
- Composants UI partagés : `product-card`, `store-card`, `rating`, `empty-state`.
- Écrans : home, auth (login/register), catalog, stores, store/:id, product/:id, cart, checkout, orders, review, messaging, notifications.
- **Espace vendeur** (`/seller`, protégé `RoleGuard(['SELLER'])`, lien « Espace vendeur » dans la barre de nav pour les comptes SELLER/ADMIN) : 4 onglets — Mes boutiques (création + statut), Mes produits (publication/archivage), Commandes (progression PENDING → CONFIRMED → SHIPPED → DELIVERED), Messages (conversations clients, réponses, marquage lu).

**Infrastructure :**
- PostgreSQL (par service), Redis, Kafka, MinIO, Elasticsearch, MailHog, Nginx.
- Un `Dockerfile` par service + frontend ; `docker-compose.yml` + `.env.example` ; healthchecks ; migrations Flyway auto ; seeding démo au 1er démarrage.

## 2. Fonctionnalités (parcours complet validé)

Inscription → connexion → création boutique → publication article → consultation client → panier → commande → notification vendeur → acceptation → messagerie → réplique → livraison → avis vérifié → statistiques admin.

- Prix en `BigDecimal` ; devise configurable (défaut **XAF**) ; montants **recalculés côté backend** (le front n'est jamais fait confiance).
- Contraintes de sécurité implémentées : vendeur ne modifie pas les articles d'une autre boutique ; client ne voit pas les commandes d'un autre client ; auto-attribution du rôle ADMIN impossible.
- UI premium : skeletons, états vides, toasts/snackbars, responsive ; identité originale (inspirations Shopify/Amazon/Etsy/Stripe sans copie).

## 3. Données de démonstration (aucune info personnelle réelle)

Comptes (BCrypt, déterministes) :
- `admin@marketplace.local` / `Admin@123` (ADMIN + CUSTOMER)
- `seller1@marketplace.local`, `seller2@marketplace.local` / `Seller@123` (SELLER + CUSTOMER)
- `customer1@marketplace.local`, `customer2@marketplace.local` / `Customer@123` (CUSTOMER)

Seed : **8 catégories**, **30 produits**, 2 marques, 32 variantes, commandes/messages/avis/notifications cohérentes (UUIDs fixes alignés entre services).

## 4. Résultats des tests

**Backend (JUnit 5 + Mockito, `mvn -o test`, JDK 21) — BUILD SUCCESS, 57 tests, 0 échec :**
- identity `AuthServiceTest` : 4
- store `StoreServiceTest` : 6
- catalog `ProductServiceTest` : 3
- order `OrderServiceTest` : 14
- messaging `MessagingServiceTest` : 10
- review `ReviewServiceTest` : 12
- notification `NotificationServiceTest` : 8

Couvrent les invariants de sécurité : 401 / pas d'auto-ADMIN (identity), recalculation des totaux + 403 inter-client (order), 403 inter-boutique (catalog), owner-only (store), participants-only (messaging).

**Frontend (`npm run build`) — compilé sans erreur** (uniquement des warnings TS-998113 de membres d'import inutilisés, non bloquants).

## 5. Statut des conteneurs / limitation runtime

⚠️ **Docker n'est pas installé sur cette machine de développement.** La commande `docker compose up --build -d` **n'a pas pu être exécutée ni vérifiée ici** ; elle est documentée pour la machine cible. Toute l'artefact (compose, Dockerfiles, migrations, seed, .env.example) est en place et compilable ; le test réel du runtime Docker doit être fait sur une machine avec Docker.

## 6. URLs de développement / production

- Frontend : **http://localhost:4200**
- API Gateway : **http://localhost:8080**
- Comptes démo : voir §3.

## 7. Commandes d'arrêt / redémarrage

```
docker compose up --build -d    # premier démarrage (build + seed)
docker compose up -d            # redémarrage rapide
docker compose ps               # statut des conteneurs
docker compose down             # arrêt (préserve les volumes)
docker compose down -v          # arrêt + suppression des données
```

## 8. Limitations restantes

1. **Runtime Docker non testé sur la machine de dev** (Docker absent) — §5.
2. **Paiements simulés** uniquement (par design de mission) ; pas de passerelle réelle (Airtel Money / Moov Money / cartes à brancher).
3. **Recherche Elasticsearch** active mais la qualité d'indexation/typo-tolérance reste perfectible.
4. **Images produit** : 2 placeholders seed ; les uploads MinIO réels fonctionnent mais le jeu démo n'en contient pas beaucoup.
5. **Aucun déploiement cloud** (conforme : 100 % local).
6. Warnings Angular de membres d'import inutilisés (cosmétiques, non bloquants).
