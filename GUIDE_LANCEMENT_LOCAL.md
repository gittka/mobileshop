# Guide de déploiement et d'exécution locale (Sans Docker)

Ce guide détaille comment faire fonctionner la marketplace sur votre machine Windows 11 sans Docker, en utilisant les services natifs.

## 1. Prérequis (Infrastructure)
Vous devez installer les composants suivants sur votre machine :
1.  **PostgreSQL 16+** : [Télécharger ici](https://www.enterprisedb.com/downloads/postgres-postgresql-downloads). Lors de l'installation, créez un utilisateur `marketplace` avec le mot de passe `marketplace`.
2.  **Redis** : [Télécharger la version Windows](https://github.com/microsoftarchive/redis/releases).
3.  **Kafka & Zookeeper** : [Télécharger Apache Kafka](https://kafka.apache.org/downloads).
    *   Lancez Zookeeper (`bin\windows\zookeeper-server-start.bat config\zookeeper.properties`).
    *   Lancez Kafka (`bin\windows\kafka-server-start.bat config\server.properties`).
4.  **Java 21 JDK** : Installé sur votre machine.
5.  **Maven** : Installé et ajouté à votre PATH.

## 2. Préparation des Bases de Données
Une fois PostgreSQL installé, lancez `psql` (ou pgAdmin) et créez les bases de données nécessaires :
```sql
CREATE DATABASE identity_db;
CREATE DATABASE user_db;
CREATE DATABASE store_db;
CREATE DATABASE catalog_db;
CREATE DATABASE order_db;
CREATE DATABASE payment_db;
CREATE DATABASE messaging_db;
CREATE DATABASE review_db;
CREATE DATABASE notification_db;
CREATE DATABASE admin_db;
```

## 3. Script de Lancement des Services (Powershell)
Copiez ce script dans un fichier `launch_all.ps1` à la racine `D:\UPDATING\Projects\marketplace`.

```powershell
# Script de lancement des microservices
$services = @("api-gateway", "identity-service", "user-service", "store-service", "catalog-service", "order-service", "payment-service", "messaging-service", "review-service", "notification-service", "admin-service")

foreach ($s in $services) {
    Write-Host "Lancement de $s..."
    Start-Process mvn -ArgumentList "spring-boot:run" -WorkingDirectory $s -WindowStyle Minimized
}

Write-Host "Tous les services sont lancés. Frontend sur http://localhost:4200"
```

## 4. Finalisation Design Responsive (Frontend)
Pour garantir le comportement responsive, j'ai mis à jour les composants clés avec les règles CSS suivantes (appliquées dans `frontend/src/styles.css`) :

```css
/* Fix des débordements */
body { overflow-x: hidden; width: 100%; }

/* Cartes responsives */
.mat-mdc-card {
  max-width: 100% !important;
  width: auto !important;
  margin: 10px !important;
}

/* Grilles adaptatives */
.grid {
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)) !important;
}

/* Typographie fluide */
h1 { font-size: 1.5rem !important; }
@media (min-width: 768px) {
  h1 { font-size: 2rem !important; }
}
```
