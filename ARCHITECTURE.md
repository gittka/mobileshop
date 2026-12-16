# Marketplace E-Commerce - Architecture Document

## 1. Vision Globale

Une marketplace multi-boutiques moderne, évolutive et performante permettant à des particuliers et professionnels de créer leurs propres boutiques en ligne et de commercialiser leurs articles.

## 2. Architecture Microservices

### 2.1 Vue d'ensemble des services

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              API GATEWAY (Port 8080)                        │
│                         Spring Cloud Gateway                                │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
        ┌─────────────────────────────┼─────────────────────────────┐
        │                             │                             │
        ▼                             ▼                             ▼
┌───────────────┐           ┌─────────────────┐           ┌─────────────────┐
│  IDENTITY     │           │     USER        │           │     STORE       │
│  SERVICE      │           │    SERVICE      │           │    SERVICE      │
│  (Port 8081)  │           │   (Port 8082)   │           │   (Port 8083)   │
│  PostgreSQL   │           │   PostgreSQL    │           │   PostgreSQL    │
└───────────────┘           └─────────────────┘           └─────────────────┘
        │                             │                             │
        ▼                             ▼                             ▼
┌───────────────┐           ┌─────────────────┐           ┌─────────────────┐
│  CATALOG      │           │     ORDER       │           │    PAYMENT      │
│  SERVICE      │           │    SERVICE      │           │    SERVICE      │
│  (Port 8084)  │           │   (Port 8085)   │           │   (Port 8086)   │
│  PostgreSQL   │           │   PostgreSQL    │           │   PostgreSQL    │
└───────────────┘           └─────────────────┘           └─────────────────┘
        │                             │                             │
        ▼                             ▼                             ▼
┌───────────────┐           ┌─────────────────┐           ┌─────────────────┐
│  MESSAGING    │           │    REVIEW       │           │  NOTIFICATION   │
│  SERVICE      │           │    SERVICE      │           │    SERVICE      │
│  (Port 8087)  │           │   (Port 8088)   │           │   (Port 8089)   │
│  PostgreSQL   │           │   PostgreSQL    │           │   PostgreSQL    │
└───────────────┘           └─────────────────┘           └─────────────────┘
        │                             │                             │
        ▼                             ▼                             ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            ADMIN SERVICE (Port 8090)                        │
│                            PostgreSQL                                       │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 2.2 Description des microservices

| Service | Port | Responsabilité | Base de données |
|---------|------|----------------|-----------------|
| API Gateway | 8080 | Point d'entrée unique, routage, authentification | - |
| Identity Service | 8081 | Authentification, autorisation, JWT, rôles | PostgreSQL (identity_db) |
| User Service | 8082 | Profils utilisateurs, adresses, préférences | PostgreSQL (user_db) |
| Store Service | 8083 | Gestion des boutiques, configurations | PostgreSQL (store_db) |
| Catalog Service | 8084 | Produits, catégories, variantes, stocks | PostgreSQL (catalog_db) |
| Order Service | 8085 | Commandes, panier, lignes de commande | PostgreSQL (order_db) |
| Payment Service | 8086 | Paiements simulés, transactions, remboursements | PostgreSQL (payment_db) |
| Messaging Service | 8087 | Conversations, messages, WebSocket | PostgreSQL (messaging_db) |
| Review Service | 8088 | Avis produits/boutiques, modération | PostgreSQL (review_db) |
| Notification Service | 8089 | Notifications email, in-app, temps réel | PostgreSQL (notification_db) |
| Admin Service | 8090 | Supervision, modération, statistiques | PostgreSQL (admin_db) |

### 2.3 Infrastructure partagée

| Composant | Port | Usage |
|-----------|------|-------|
| PostgreSQL | 5432 | Bases de données principales |
| Redis | 6379 | Cache, sessions, rate limiting |
| Kafka | 9092 | Événements métier asynchrones |
| MinIO | 9000/9001 | Stockage fichiers/images |
| MailHog | 1025/8025 | Test emails local |
| Nginx | 80/443 | Reverse proxy frontend |

## 3. Modèle de Données Principal

### 3.1 Entités Core

```
User
├── id (UUID)
├── email (unique)
├── passwordHash
├── firstName
├── lastName
├── phone
├── avatarUrl
├── roles: Set<Role> [CUSTOMER, SELLER, ADMIN]
├── isActive
├── emailVerified
├── createdAt
├── updatedAt
└── lastLoginAt

Role
├── id
├── name (ADMIN, SELLER, CUSTOMER)
└── permissions: Set<Permission>

Store
├── id (UUID)
├── ownerId (FK User)
├── name
├── slug (unique, URL-friendly)
├── description
├── logoUrl
├── bannerUrl
├── address
├── phone
├── email
├── mainCategory
├── socialLinks (JSON)
├── openingHours (JSON)
├── status (PENDING, ACTIVE, SUSPENDED, CLOSED)
├── rating (average)
├── totalSales
├── createdAt
├── updatedAt

Category
├── id (UUID)
├── name
├── slug
├── description
├── imageUrl
├── parentId (self-referencing)
├── level
├── sortOrder
├── isActive

Product
├── id (UUID)
├── storeId (FK Store)
├── categoryId (FK Category)
├── name
├── slug
├── description
├── shortDescription
├── basePrice (BigDecimal)
├── promotionalPrice (BigDecimal nullable)
├── currency (default XAF)
├── sku
├── stockQuantity
├── minStockAlert
├── weight
├── dimensions (JSON)
├── status (DRAFT, PUBLISHED, ARCHIVED, OUT_OF_STOCK)
├── isFeatured
├── viewCount
├── saleCount
├── averageRating
├── reviewCount
├── createdAt
├── updatedAt

ProductImage
├── id (UUID)
├── productId (FK Product)
├── imageUrl
├── altText
├── sortOrder
├── isPrimary

ProductVariant
├── id (UUID)
├── productId (FK Product)
├── name (ex: "Couleur", "Taille")
├── value (ex: "Rouge", "XL")
├── additionalPrice (BigDecimal)
├── stockQuantity
├── sku
├── isActive

Cart
├── id (UUID)
├── userId (FK User)
├── createdAt
├── updatedAt

CartItem
├── id (UUID)
├── cartId (FK Cart)
├── productId (FK Product)
├── variantId (FK ProductVariant nullable)
├── quantity
├── unitPrice (BigDecimal - price at time of adding)
├── addedAt

Order
├── id (UUID)
├── orderNumber (unique, human-readable)
├── customerId (FK User)
├── totalAmount (BigDecimal)
├── currency (XAF)
├── status (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED, REFUNDED)
├── shippingAddress (JSON)
├── billingAddress (JSON)
├── shippingMethod
├── shippingCost (BigDecimal)
├── taxAmount (BigDecimal)
├── discountAmount (BigDecimal)
├── notes
├── createdAt
├── updatedAt
├── confirmedAt
├── shippedAt
├── deliveredAt

OrderItem
├── id (UUID)
├── orderId (FK Order)
├── storeId (FK Store) - for seller-level order splitting
├── productId (FK Product)
├── variantId (FK ProductVariant nullable)
├── productName (snapshot)
├── productSku (snapshot)
├── variantName (snapshot)
├── variantValue (snapshot)
├── quantity
├── unitPrice (BigDecimal - price at order time)
├── totalPrice (BigDecimal)
├── status (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED, REFUNDED)

Payment
├── id (UUID)
├── orderId (FK Order)
├── amount (BigDecimal)
├── currency (XAF)
├── method (SIMULATED_CARD, SIMULATED_MOBILE_MONEY, SIMULATED_BANK_TRANSFER)
├── status (PENDING, PROCESSING, COMPLETED, FAILED, REFUNDED)
├── transactionId (external reference)
├── paidAt
├── refundedAt
├── failureReason

Conversation
├── id (UUID)
├── customerId (FK User)
├── storeId (FK Store)
├── sellerId (FK User - store owner)
├── subject
├── status (OPEN, CLOSED, ARCHIVED)
├── lastMessageAt
├── createdAt

Message
├── id (UUID)
├── conversationId (FK Conversation)
├── senderId (FK User)
├── content
├── messageType (TEXT, IMAGE, FILE, SYSTEM)
├── attachmentUrl
├── isRead
├── readAt
├── createdAt

ProductReview
├── id (UUID)
├── productId (FK Product)
├── customerId (FK User)
├── orderId (FK Order - verified purchase)
├── rating (1-5)
├── title
├── comment
├── isVerifiedPurchase
├── status (PENDING, APPROVED, REJECTED)
├── sellerResponse
├── sellerResponseAt
├── createdAt
├── updatedAt

StoreReview
├── id (UUID)
├── storeId (FK Store)
├── customerId (FK User)
├── orderId (FK Order - verified purchase)
├── rating (1-5)
├── title
├── comment
├── isVerifiedPurchase
├── status (PENDING, APPROVED, REJECTED)
├── sellerResponse
├── sellerResponseAt
├── createdAt
├── updatedAt

Notification
├── id (UUID)
├── userId (FK User)
├── type (ORDER_CREATED, ORDER_STATUS_CHANGED, MESSAGE_RECEIVED, PAYMENT_RECEIVED, REVIEW_RECEIVED, SYSTEM)
├── title
├── content
├── referenceId (orderId, conversationId, etc.)
├── referenceType
├── isRead
├── readAt
├── createdAt
```

## 4. Contrats API (OpenAPI/Swagger)

### 4.1 Identity Service API

```
POST   /api/v1/auth/register           - Inscription
POST   /api/v1/auth/login              - Connexion
POST   /api/v1/auth/refresh            - Renouvellement token
POST   /api/v1/auth/logout             - Déconnexion
POST   /api/v1/auth/forgot-password    - Demande reset mot de passe
POST   /api/v1/auth/reset-password     - Reset mot de passe
GET    /api/v1/users/me                - Profil utilisateur connecté
PUT    /api/v1/users/me                - Mise à jour profil
GET    /api/v1/users/{id}              - Détail utilisateur (admin)
GET    /api/v1/users                   - Liste utilisateurs (admin)
PUT    /api/v1/users/{id}/roles        - Gestion rôles (admin)
```

### 4.2 User Service API

```
GET    /api/v1/users/me/addresses      - Mes adresses
POST   /api/v1/users/me/addresses      - Ajouter adresse
PUT    /api/v1/users/me/addresses/{id} - Modifier adresse
DELETE /api/v1/users/me/addresses/{id} - Supprimer adresse
PUT    /api/v1/users/me/addresses/{id}/default - Définir par défaut
GET    /api/v1/users/me/preferences    - Mes préférences
PUT    /api/v1/users/me/preferences    - Mettre à jour préférences
```

### 4.3 Store Service API

```
POST   /api/v1/stores                  - Créer boutique (SELLER)
GET    /api/v1/stores/me               - Ma boutique (SELLER)
PUT    /api/v1/stores/me               - Modifier ma boutique (SELLER)
GET    /api/v1/stores/{slug}           - Boutique publique par slug
GET    /api/v1/stores                  - Lister boutiques (avec filtres)
PUT    /api/v1/stores/me/status        - Changer statut (SELLER)
POST   /api/v1/stores/me/logo          - Upload logo
POST   /api/v1/stores/me/banner        - Upload bannière
GET    /api/v1/stores/{id}/stats       - Statistiques boutique (SELLER/ADMIN)
```

### 4.4 Catalog Service API

```
GET    /api/v1/categories              - Lister catégories
GET    /api/v1/categories/{id}         - Détail catégorie
GET    /api/v1/categories/{id}/children - Sous-catégories
POST   /api/v1/categories              - Créer catégorie (ADMIN)
PUT    /api/v1/categories/{id}         - Modifier catégorie (ADMIN)

GET    /api/v1/products                - Lister produits (filtres, pagination)
GET    /api/v1/products/{id}           - Détail produit
GET    /api/v1/products/{slug}         - Détail produit par slug
POST   /api/v1/products                - Créer produit (SELLER)
PUT    /api/v1/products/{id}           - Modifier produit (SELLER)
DELETE /api/v1/products/{id}           - Supprimer produit (SELLER)
PUT    /api/v1/products/{id}/publish   - Publier/Dépublier (SELLER)
POST   /api/v1/products/{id}/images    - Ajouter images (SELLER)
DELETE /api/v1/products/{id}/images/{imageId} - Supprimer image (SELLER)
POST   /api/v1/products/{id}/variants  - Ajouter variante (SELLER)
PUT    /api/v1/products/{id}/variants/{variantId} - Modifier variante (SELLER)
GET    /api/v1/stores/{storeId}/products - Produits d'une boutique
GET    /api/v1/products/search         - Recherche produits
GET    /api/v1/products/featured       - Produits mis en avant
GET    /api/v1/products/best-sellers   - Meilleures ventes
GET    /api/v1/products/new-arrivals   - Nouveautés
GET    /api/v1/products/on-sale        - Promotions
```

### 4.5 Order Service API

```
POST   /api/v1/cart/items              - Ajouter au panier
GET    /api/v1/cart                    - Voir panier
PUT    /api/v1/cart/items/{itemId}     - Modifier quantité
DELETE /api/v1/cart/items/{itemId}     - Supprimer du panier
DELETE /api/v1/cart                    - Vider panier

POST   /api/v1/orders                  - Créer commande (checkout)
GET    /api/v1/orders                  - Mes commandes (client)
GET    /api/v1/orders/{id}             - Détail commande
PUT    /api/v1/orders/{id}/cancel      - Annuler commande (client)

GET    /api/v1/seller/orders           - Commandes reçues (SELLER)
GET    /api/v1/seller/orders/{id}      - Détail commande vendeur
PUT    /api/v1/seller/orders/{id}/accept    - Accepter commande
PUT    /api/v1/seller/orders/{id}/reject    - Refuser commande
PUT    /api/v1/seller/orders/{id}/prepare   - Préparer commande
PUT    /api/v1/seller/orders/{id}/ship      - Expédier commande
PUT    /api/v1/seller/orders/{id}/deliver   - Marquer livrée
```

### 4.6 Payment Service API

```
POST   /api/v1/payments/initiate       - Initier paiement
GET    /api/v1/payments/{id}           - Détail paiement
POST   /api/v1/payments/{id}/simulate  - Simuler paiement (dev only)
POST   /api/v1/payments/{id}/refund    - Rembourser (ADMIN/SELLER)
GET    /api/v1/payments/order/{orderId} - Paiements d'une commande
```

### 4.7 Messaging Service API

```
GET    /api/v1/conversations           - Mes conversations
POST   /api/v1/conversations           - Créer conversation (client → store)
GET    /api/v1/conversations/{id}      - Détail conversation
GET    /api/v1/conversations/{id}/messages - Messages d'une conversation
POST   /api/v1/conversations/{id}/messages - Envoyer message
PUT    /api/v1/conversations/{id}/read - Marquer comme lue
GET    /api/v1/seller/conversations    - Conversations vendeur
```

### 4.8 Review Service API

```
POST   /api/v1/products/{id}/reviews   - Ajouter avis produit
GET    /api/v1/products/{id}/reviews   - Avis d'un produit
PUT    /api/v1/reviews/{id}            - Modifier mon avis
DELETE /api/v1/reviews/{id}            - Supprimer mon avis
POST   /api/v1/reviews/{id}/response   - Réponse vendeur (SELLER)
POST   /api/v1/stores/{id}/reviews     - Ajouter avis boutique
GET    /api/v1/stores/{id}/reviews     - Avis d'une boutique
```

### 4.9 Notification Service API

```
GET    /api/v1/notifications           - Mes notifications
PUT    /api/v1/notifications/{id}/read - Marquer comme lue
PUT    /api/v1/notifications/read-all  - Tout marquer comme lu
GET    /api/v1/notifications/unread-count - Nombre non lues
```

### 4.10 Admin Service API

```
GET    /api/v1/admin/dashboard         - Statistiques globales
GET    /api/v1/admin/users             - Gestion utilisateurs
PUT    /api/v1/admin/users/{id}/status - Activer/Désactiver utilisateur
GET    /api/v1/admin/stores            - Gestion boutiques
PUT    /api/v1/admin/stores/{id}/status - Valider/Suspendre boutique
GET    /api/v1/admin/categories        - Gestion catégories
POST   /api/v1/admin/categories        - Créer catégorie
PUT    /api/v1/admin/categories/{id}   - Modifier catégorie
GET    /api/v1/admin/products          - Modération produits
PUT    /api/v1/admin/products/{id}/status - Modérer produit
GET    /api/v1/admin/reviews           - Modération avis
PUT    /api/v1/admin/reviews/{id}/status - Modérer avis
GET    /api/v1/admin/orders            - Toutes les commandes
GET    /api/v1/admin/payments          - Transactions
GET    /api/v1/admin/reports           - Signalements
```

## 5. Événements Métier (Kafka)

### 5.1 Topics Principaux

| Topic | Producteur | Consommateurs | Description |
|-------|------------|---------------|-------------|
| user.created | Identity | User, Store, Notification | Nouvel utilisateur |
| user.role.changed | Identity | Store, Admin | Changement de rôle |
| store.created | Store | Catalog, Notification, Admin | Nouvelle boutique |
| store.status.changed | Store | Catalog, Admin, Notification | Changement statut boutique |
| product.created | Catalog | Search, Notification, Admin | Nouveau produit |
| product.published | Catalog | Search, Notification | Produit publié |
| product.stock.changed | Catalog | Order, Notification | Changement stock |
| order.created | Order | Payment, Store, Notification, Messaging | Nouvelle commande |
| order.status.changed | Order | Payment, Store, Notification, Messaging | Changement statut commande |
| payment.completed | Payment | Order, Store, Notification | Paiement confirmé |
| payment.failed | Payment | Order, Notification | Paiement échoué |
| message.sent | Messaging | Notification | Nouveau message |
| review.created | Review | Store, Notification, Admin | Nouvel avis |
| review.approved | Review | Store, Notification | Avis approuvé |

### 5.2 Format des Événements

```json
{
  "eventId": "uuid",
  "eventType": "order.created",
  "timestamp": "2024-01-15T10:30:00Z",
  "version": "1.0",
  "source": "order-service",
  "data": {
    "orderId": "uuid",
    "customerId": "uuid",
    "storeId": "uuid",
    "totalAmount": 15000,
    "currency": "XAF",
    "items": [...]
  },
  "metadata": {
    "correlationId": "uuid",
    "causationId": "uuid"
  }
}
```

## 6. Sécurité

### 6.1 Authentification JWT

- **Access Token** : 15 minutes, RS256, claims: sub, email, roles, permissions, storeId (si SELLER)
- **Refresh Token** : 7 jours, rotation, stocké en DB hashé
- **Token Revocation** : Liste de blocage Redis pour logout immédiat

### 6.2 Autorisations (RBAC)

| Permission | ADMIN | SELLER | CUSTOMER |
|------------|-------|--------|----------|
| user:read | ✓ | - | own |
| user:write | ✓ | - | own |
| store:create | ✓ | ✓ | - |
| store:read | ✓ | own | public |
| store:write | ✓ | own | - |
| store:moderate | ✓ | - | - |
| product:create | ✓ | own store | - |
| product:read | ✓ | own store | public |
| product:write | ✓ | own store | - |
| product:moderate | ✓ | - | - |
| order:read | ✓ | own store | own |
| order:write | ✓ | own store | own (create) |
| payment:read | ✓ | own store | own |
| payment:refund | ✓ | own store | - |
| message:read | ✓ | own store | own |
| message:write | ✓ | own store | own |
| review:read | ✓ | own store | public |
| review:write | ✓ | response only | own |
| review:moderate | ✓ | - | - |
| admin:dashboard | ✓ | - | - |

### 6.3 Protection des Données

- Mots de passe : BCrypt (cost 12)
- Données sensibles : Chiffrement AES-256 au repos
- TLS 1.3 en production
- CORS : Origines explicites uniquement
- Rate Limiting : 100 req/min par IP, 1000 req/min par user authentifié

## 7. Frontend Architecture (Angular)

### 7.1 Structure des Dossiers

```
src/app/
├── core/
│   ├── auth/
│   │   ├── guards/
│   │   ├── interceptors/
│   │   ├── services/
│   │   └── models/
│   ├── config/
│   ├── services/
│   │   ├── api/
│   │   ├── notification/
│   │   ├── websocket/
│   │   └── storage/
│   ├── utils/
│   └── validators/
├── shared/
│   ├── components/
│   │   ├── ui/
│   │   ├── forms/
│   │   ├── layout/
│   │   └── feedback/
│   ├── directives/
│   ├── pipes/
│   └── models/
├── features/
│   ├── auth/
│   │   ├── login/
│   │   ├── register/
│   │   ├── forgot-password/
│   │   └── reset-password/
│   ├── home/
│   │   ├── hero/
│   │   ├── featured-stores/
│   │   ├── featured-products/
│   │   ├── categories/
│   │   └── promotions/
│   ├── catalog/
│   │   ├── product-list/
│   │   ├── product-detail/
│   │   ├── product-card/
│   │   ├── filters/
│   │   └── search/
│   ├── stores/
│   │   ├── store-list/
│   │   ├── store-detail/
│   │   └── store-card/
│   ├── cart/
│   │   ├── cart-page/
│   │   ├── cart-sidebar/
│   │   └── cart-item/
│   ├── checkout/
│   │   ├── shipping/
│   │   ├── payment/
│   │   └── confirmation/
│   ├── orders/
│   │   ├── order-list/
│   │   ├── order-detail/
│   │   └── order-tracking/
│   ├── messaging/
│   │   ├── conversation-list/
│   │   ├── conversation-detail/
│   │   └── message-input/
│   ├── reviews/
│   │   ├── review-list/
│   │   ├── review-form/
│   │   └── rating-display/
│   ├── customer/
│   │   ├── profile/
│   │   ├── addresses/
│   │   ├── preferences/
│   │   └── notifications/
│   ├── seller/
│   │   ├── dashboard/
│   │   ├── store-setup/
│   │   ├── products/
│   │   ├── orders/
│   │   ├── messages/
│   │   ├── reviews/
│   │   └── settings/
│   └── admin/
│       ├── dashboard/
│       ├── users/
│       ├── stores/
│       ├── categories/
│       ├── products/
│       ├── orders/
│       ├── reviews/
│       └── reports/
├── layout/
│   ├── header/
│   ├── footer/
│   ├── sidebar/
│   └── main-layout/
└── app.routes.ts
```

### 7.2 Design System

#### Palette de Couleurs

```scss
// Primary - Bleu professionnel distinctif
$primary-50: #eff6ff;
$primary-100: #dbeafe;
$primary-200: #bfdbfe;
$primary-300: #93c5fd;
$primary-400: #60a5fa;
$primary-500: #3b82f6;  // Main
$primary-600: #2563eb;
$primary-700: #1d4ed8;
$primary-800: #1e40af;
$primary-900: #1e3a8a;

// Secondary - Vert émeraude pour actions positives
$secondary-500: #10b981;

// Accent - Orange pour alertes/promotions
$accent-500: #f59e0b;

// Neutral
$neutral-50: #fafafa;
$neutral-100: #f5f5f5;
$neutral-200: #e5e5e5;
$neutral-300: #d4d4d4;
$neutral-400: #a3a3a3;
$neutral-500: #737373;
$neutral-600: #525252;
$neutral-700: #404040;
$neutral-800: #262626;
$neutral-900: #171717;

// Semantic
$success: #10b981;
$warning: #f59e0b;
$error: #ef4444;
$info: #3b82f6;
```

#### Typographie

```scss
// Font families
$font-family-sans: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
$font-family-mono: 'JetBrains Mono', 'Fira Code', monospace;

// Font sizes (rem-based)
$text-xs: 0.75rem;    // 12px
$text-sm: 0.875rem;   // 14px
$text-base: 1rem;     // 16px
$text-lg: 1.125rem;   // 18px
$text-xl: 1.25rem;    // 20px
$text-2xl: 1.5rem;    // 24px
$text-3xl: 1.875rem;  // 30px
$text-4xl: 2.25rem;   // 36px

// Font weights
$font-light: 300;
$font-normal: 400;
$font-medium: 500;
$font-semibold: 600;
$font-bold: 700;
```

#### Espacement (8px base)

```scss
$space-1: 0.25rem;  // 4px
$space-2: 0.5rem;   // 8px
$space-3: 0.75rem;  // 12px
$space-4: 1rem;     // 16px
$space-5: 1.25rem;  // 20px
$space-6: 1.5rem;   // 24px
$space-8: 2rem;     // 32px
$space-10: 2.5rem;  // 40px
$space-12: 3rem;    // 48px
$space-16: 4rem;    // 64px
$space-20: 5rem;    // 80px
```

#### Border Radius

```scss
$radius-none: 0;
$radius-sm: 0.25rem;   // 4px
$radius-md: 0.375rem;  // 6px
$radius-lg: 0.5rem;    // 8px
$radius-xl: 0.75rem;   // 12px
$radius-2xl: 1rem;     // 16px
$radius-full: 9999px;
```

#### Shadows

```scss
$shadow-sm: 0 1px 2px 0 rgb(0 0 0 / 0.05);
$shadow-md: 0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1);
$shadow-lg: 0 10px 15px -3px rgb(0 0 0 / 0.1), 0 4px 6px -4px rgb(0 0 0 / 0.1);
$shadow-xl: 0 20px 25px -5px rgb(0 0 0 / 0.1), 0 8px 10px -6px rgb(0 0 0 / 0.1);
```

### 7.3 Composants UI Core

- **Button** : Variants (primary, secondary, outline, ghost, danger), sizes, loading state
- **Input** : Label, error, hint, prefix/suffix icons, validation states
- **Select** : Searchable, multi-select, grouped options
- **Card** : Elevation variants, interactive states
- **Modal/Dialog** : Sizes, animations, focus trap
- **Toast/Notification** : Types, positions, auto-dismiss
- **Dropdown/Menu** : Keyboard navigation, positioning
- **Tabs** : Animated indicator, lazy panels
- **Table** : Sortable, filterable, pagination, row selection
- **Pagination** : Page numbers, page size selector
- **Breadcrumb** : Separators, current page
- **Avatar** : Image, fallback initials, sizes, status indicator
- **Badge** : Variants, dot, count
- **Progress** : Linear, circular, indeterminate
- **Skeleton** : Text, card, avatar, table row
- **Rating** : Stars, half-star, read-only, interactive
- **Image Gallery** : Thumbnails, zoom, fullscreen
- **File Upload** : Drag & drop, preview, validation, progress
- **Date Picker** : Single, range, presets
- **Data Visualization** : Charts (recharts), stat cards, sparklines

## 8. Configuration Docker

### 8.1 Services Docker Compose

> Extrait **abrégé et simplifié** du `docker-compose.yml` réel (extrait pour
> lisibilité). Le fichier de référence complet est à la racine du projet :
> `docker-compose.yml` (20 services, 7 volumes). Les points saillants ci-dessous
> y sont fidèles ; se référer au fichier pour la liste exhaustive des
> variables d'environnement par service.

```yaml
version: '3.8'

services:
  # ---------- Infrastructure ----------
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_USER: marketplace
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD:-marketplace}
    volumes:
      - postgres_data:/var/lib/postgresql/data
      # Les 10 bases par service sont créées au 1er démarrage par le script
      # 01-create-databases.sh, exécuté par le conteneur postgres lui-même.
      - ./init-scripts:/docker-entrypoint-initdb.d
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U marketplace"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:7-alpine
    command: redis-server --appendonly yes --maxmemory 256mb --maxmemory-policy allkeys-lru
    volumes:
      - redis_data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  # "ruok" n'est pas dans la liste blanche 4lw par défaut de ZooKeeper 3.5+ :
  # on probe donc avec "stat" (autorisé par défaut) et on cherche la ligne "Mode".
  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
      ZOOKEEPER_TICK_TIME: 2000
    volumes:
      - zookeeper_data:/var/lib/zookeeper/data
      - zookeeper_log:/var/lib/zookeeper/log
    healthcheck:
      test: ["CMD-SHELL", "zookeeper-shell localhost:2181 'stat' 2>/dev/null | grep -q 'Mode' || exit 1"]
      interval: 10s
      timeout: 10s
      retries: 5
      start_period: 20s

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    depends_on:
      zookeeper:
        condition: service_healthy   # Kafka ne démarre qu'après ZooKeeper prêt
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092,PLAINTEXT_HOST://localhost:29092
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT
      KAFKA_INTER_BROKER_LISTENER_NAME: PLAINTEXT
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
    volumes:
      - kafka_data:/var/lib/kafka/data
    healthcheck:
      test: ["CMD", "kafka-broker-api-versions", "--bootstrap-server", "localhost:9092"]
      interval: 10s
      timeout: 10s
      retries: 5

  minio:
    image: minio/minio:latest
    command: server /data --console-address ":9001"
    environment:
      MINIO_ROOT_USER: ${MINIO_ROOT_USER:-minioadmin}
      MINIO_ROOT_PASSWORD: ${MINIO_ROOT_PASSWORD:-minioadmin123}
    volumes:
      - minio_data:/data
    ports:
      - "9000:9000"
      - "9001:9001"
    healthcheck:
      # Les images minio récentes n'embarquent pas curl ; on utilise le client
      # "mc" embarqué dans l'image.
      test: ["CMD", "mc", "ready", "local"]
      interval: 30s
      timeout: 20s
      retries: 3

  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.13.0
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
      - "ES_JAVA_OPTS=-Xms512m -Xmx512m"
    volumes:
      - elasticsearch_data:/usr/share/elasticsearch/data
    ports:
      - "9200:9200"
      - "9300:9300"
    healthcheck:
      test: ["CMD-SHELL", "curl -f http://localhost:9200/_cluster/health || exit 1"]
      interval: 30s
      timeout: 10s
      retries: 5
      start_period: 60s

  mailhog:
    image: mailhog/mailhog:latest
    ports:
      - "1025:1025"
      - "8025:8025"

  # ---------- Backend microservices ----------
  # Tous les services backend utilisent le contexte de build à la racine
  # (context: .) pour accéder au pom parent et au module "common".
  api-gateway:
    build:
      context: .
      dockerfile: api-gateway/Dockerfile
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      JWT_SECRET: ${JWT_SECRET}
    # Pas de service discovery (Eureka/Consul) : le routage est programmatique
    # avec les noms DNS Docker Compose (ex: http://catalog-service:8084).
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
      kafka:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s

  identity-service:
    build:
      context: .
      dockerfile: identity-service/Dockerfile
    ports:
      - "8081:8081"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/identity_db
      SPRING_DATASOURCE_USERNAME: marketplace
      SPRING_DATASOURCE_PASSWORD: ${POSTGRES_PASSWORD:-marketplace}
      JWT_SECRET: ${JWT_SECRET}
      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:9092
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PORT: 6379
      SPRING_MAIL_HOST: mailhog
      SPRING_MAIL_PORT: 1025
      INTERNAL_SERVICE_TOKEN: ${INTERNAL_SERVICE_TOKEN}
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
      kafka:
        condition: service_healthy
      mailhog:
        condition: service_started
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8081/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s

  # ... les 9 autres services backend (user, store, catalog, order, payment,
  #     messaging, review, notification, admin) suivent le même schéma :
  #     context: . / dockerfile, SPRING_DATASOURCE_* (base dédiée),
  #     depends_on postgres/redis/kafka (service_healthy), healthcheck curl
  #     sur /actuator/health, ports 8082-8090.

  # ---------- Frontend ----------
  frontend:
    build:
      context: .
      dockerfile: frontend/Dockerfile
    ports:
      - "4200:80"
    depends_on:
      - api-gateway
    healthcheck:
      # Le stage final est nginx:alpine qui n'a pas de curl — on utilise busybox wget.
      test: ["CMD", "wget", "-q", "--spider", "http://localhost:80/"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 30s

  # ---------- Reverse proxy ----------
  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf:ro
      - ./nginx/ssl:/etc/nginx/ssl:ro   # répertoire optionnel (TLS) ; auto-créé
    depends_on:
      - frontend
      - api-gateway

volumes:
  postgres_data:
  redis_data:
  zookeeper_data:
  zookeeper_log:
  kafka_data:
  minio_data:
  elasticsearch_data:

networks:
  marketplace-network:
    driver: bridge
```

## 9. Plan de Déploiement Local

### 9.1 Prérequis

- Docker Desktop 4.x+
- 8 Go RAM minimum (16 Go recommandé)
- 20 Go espace disque
- Ports disponibles : 80, 443, 8080-8090, 5432, 6379, 9092, 9000, 9001, 1025, 8025

### 9.2 Commandes de Lancement

```bash
# 1. Cloner et configurer
cd marketplace
cp .env.example .env
# Éditer .env avec vos valeurs

# 2. Construire et démarrer
docker compose up --build -d

# 3. Vérifier les services
docker compose ps

# 4. Voir les logs
docker compose logs -f api-gateway
docker compose logs -f identity-service

# 5. Accéder à l'application
# Frontend: http://localhost:4200
# API Gateway: http://localhost:8080
# Swagger Identity: http://localhost:8081/swagger-ui.html
# MailHog: http://localhost:8025
# MinIO Console: http://localhost:9001
```

### 9.3 Comptes de Démonstration

| Rôle | Email | Mot de passe |
|------|-------|--------------|
| Admin | admin@marketplace.local | Admin@123 |
| Vendeur 1 | seller1@marketplace.local | Seller@123 |
| Vendeur 2 | seller2@marketplace.local | Seller@123 |
| Client 1 | customer1@marketplace.local | Customer@123 |
| Client 2 | customer2@marketplace.local | Customer@123 |

## 10. Décisions Architecturales Majeures (ADR)

### ADR-001: Architecture Microservices vs Modulaire
**Décision**: Microservices avec bases de données isolées
**Justification**: Indépendance des équipes, déploiement indépendant, scalabilité sélective, isolation des pannes

### ADR-002: Communication Synchrone vs Asynchrone
**Décision**: Hybride - REST pour requêtes/réponses, Kafka pour événements métier
**Justification**: Cohérence forte pour opérations critiques, découplage pour effets de bord

### ADR-003: API Gateway Pattern
**Décision**: Spring Cloud Gateway
**Justification**: Intégration Spring ecosystem, WebFlux non-blocking, filtres riches, rate limiting natif

### ADR-004: Base de Données par Service
**Décision**: Une base PostgreSQL par service (schémas isolés acceptable pour dev)
**Justification**: Autonomie totale, pas de couplage par schéma, migrations indépendantes

### ADR-005: Authentification Stateless JWT
**Décision**: JWT avec refresh tokens rotatifs stockés en DB
**Justification**: Scalabilité horizontale, pas de session server-side, révocation possible via Redis

### ADR-006: Stockage Fichiers MinIO
**Décision**: MinIO compatible S3 en local
**Justification**: API standard, migration facile vers S3 cloud, gratuit et open source

### ADR-007: Paiement Simulé pour Dev
**Décision**: Service de paiement avec modes simulés explicites
**Justification**: Tests complets sans dépendances externes, architecture prête pour vrais prestataires

### ADR-008: Angular Standalone Components
**Décision**: Architecture 100% standalone, signals pour état réactif
**Justification**: Moderne, tree-shaking optimal, pas de NgModules, DX améliorée

## 11. Checklist de Validation

### Backend
- [ ] Tous les services démarrent sans erreur
- [ ] Health checks passent (actuator/health)
- [ ] Migrations Flyway s'exécutent
- [ ] Swagger UI accessible par service
- [ ] JWT émis et validé correctement
- [ ] Rôles et permissions appliqués
- [ ] Événements Kafka publiés/consommés
- [ ] Tests unitaires > 80% couverture
- [ ] Tests d'intégration passent

### Frontend
- [ ] Build production réussi
- [ ] Application accessible sur localhost:4200
- [ ] Routes protégées fonctionnent
- [ ] Intercepteurs HTTP gèrent erreurs/tokens
- [ ] WebSocket connexion établie
- [ ] Responsive design validé (mobile, tablette, desktop)
- [ ] Composants UI cohérents
- [ ] Tests composants passent

### Intégration
- [ ] Parcours complet : inscription → boutique → produit → commande → paiement → message → avis
- [ ] Données de démo chargées
- [ ] Emails visibles dans MailHog
- [ ] Images uploadées dans MinIO
- [ ] Notifications temps réel fonctionnent

### Infrastructure
- [ ] docker compose up --build -d fonctionne du premier coup
- [ ] Tous les health checks verts
- [ ] Redémarrage propre (docker compose restart)
- [ ] Logs structurés et lisibles
- [ ] Pas de conflits de ports