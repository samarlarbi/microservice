# Application de Gestion de Bibliothèque Intelligente - Architecture Microservices

Application complète de gestion de bibliothèque basée sur une architecture microservices utilisant Spring Boot.

## Architecture

L'application est composée de :

1. **Eureka Discovery Server** (Port 8761) - Service de découverte
2. **API Gateway** (Port 8080) - Point d'entrée unique avec Spring Cloud Gateway
3. **Auth Service** (Port 8081) - Service d'authentification avec JWT
4. **Catalog Service** (Port 8082) - Service de gestion du catalogue de livres
5. **Borrowing Service** (Port 8083) - Service de gestion des emprunts
6. **Notification Service** (Port 8084) - Service de notifications réactif (WebFlux)

## Technologies Utilisées

- **Spring Boot 3.2.0**
- **Spring Cloud 2023.0.0**
- **Spring Cloud Gateway** - API Gateway
- **Netflix Eureka** - Service Discovery
- **Spring Security + JWT** - Authentification
- **RabbitMQ** - Communication asynchrone
- **Spring WebFlux** - Programmation réactive
- **Spring Cloud Contract** - Tests de contrat
- **H2 Database** - Base de données en mémoire
- **R2DBC** - Accès réactif aux bases de données

## Prérequis

- Java 17 ou supérieur
- Maven 3.6+
- RabbitMQ (voir section Installation)

## Installation et Démarrage

### 1. Démarrer RabbitMQ

```bash
docker-compose up -d
```

Ou installer RabbitMQ localement et le démarrer.

### 2. Démarrer les Services

Démarrez les services dans l'ordre suivant :

#### 1. Eureka Discovery Server
```bash
cd eureka-discovery
mvn spring-boot:run
```
Accédez à : http://localhost:8761

#### 2. API Gateway
```bash
cd api-gateway
mvn spring-boot:run
```

#### 3. Auth Service
```bash
cd auth-service
mvn spring-boot:run
```

#### 4. Catalog Service
```bash
cd catalog-service
mvn spring-boot:run
```

#### 5. Borrowing Service
```bash
cd borrowing-service
mvn spring-boot:run
```

#### 6. Notification Service
```bash
cd notification-service
mvn spring-boot:run
```

### Alternative : Build et Run depuis la racine

```bash
# Build tous les modules
mvn clean install -DskipTests

# Démarrer chaque service dans un terminal séparé
mvn -pl eureka-discovery spring-boot:run
mvn -pl api-gateway spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl catalog-service spring-boot:run
mvn -pl borrowing-service spring-boot:run
mvn -pl notification-service spring-boot:run
```

## Utilisation de l'API

Toutes les requêtes passent par l'API Gateway sur le port 8080.

### 1. Authentification

#### Inscription
```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "user1",
  "password": "password123",
  "email": "user1@example.com",
  "roles": ["USER"]
}
```

#### Connexion
```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "user1",
  "password": "password123"
}
```

### 2. Gestion du Catalogue

#### Créer un livre
```bash
POST http://localhost:8080/api/catalog/books
Content-Type: application/json

{
  "title": "Spring Boot in Action",
  "author": "Craig Walls",
  "isbn": "9781617292545",
  "totalCopies": 10,
  "publicationDate": "2020-01-15"
}
```

#### Lister tous les livres
```bash
GET http://localhost:8080/api/catalog/books
```

### 3. Gestion des Emprunts

#### Emprunter un livre
```bash
POST http://localhost:8080/api/borrowing/borrow
Content-Type: application/json

{
  "bookId": 1,
  "username": "user1"
}
```

#### Retourner un livre
```bash
POST http://localhost:8080/api/borrowing/return/1
```

### 4. Notifications

#### Consulter les notifications d'un utilisateur
```bash
GET http://localhost:8080/api/notifications/user/user1
```

## Flux de Communication

1. **Emprunt de livre** :
   - L'utilisateur fait une demande d'emprunt via l'API Gateway
   - Le Borrowing Service vérifie la disponibilité via le Catalog Service (Feign Client)
   - Si disponible, l'emprunt est créé
   - Un message est envoyé à RabbitMQ
   - Le Notification Service (WebFlux) consomme le message et envoie une notification

2. **Retour de livre** :
   - L'utilisateur retourne un livre
   - Le Borrowing Service met à jour le statut
   - Une notification de retour est envoyée via RabbitMQ

## Tests de Contrat

Les tests de contrat sont définis dans le module `contract-tests` :

```bash
cd contract-tests
mvn clean test
```

## Structure du Projet

```
library-microservices/
├── eureka-discovery/          # Service Discovery
├── api-gateway/               # API Gateway
├── auth-service/              # Service d'authentification JWT
├── catalog-service/           # Service de catalogue
├── borrowing-service/         # Service d'emprunt (RabbitMQ)
├── notification-service/      # Service de notifications (WebFlux)
└── contract-tests/            # Tests de contrat
```

## Points Importants

- **JWT** : Les tokens JWT sont générés par l'Auth Service
- **RabbitMQ** : Utilisé pour la communication asynchrone entre Borrowing Service et Notification Service
- **WebFlux** : Le Notification Service utilise Spring WebFlux pour une programmation réactive
- **Service Discovery** : Tous les services s'enregistrent auprès d'Eureka
- **API Gateway** : Route toutes les requêtes vers les services appropriés

## Configuration

Les fichiers de configuration se trouvent dans `src/main/resources/application.yml` de chaque service.

### Ports des Services

- Eureka Discovery: 8761
- API Gateway: 8080
- Auth Service: 8081
- Catalog Service: 8082
- Borrowing Service: 8083
- Notification Service: 8084

## Données de Test

- **Utilisateurs** :
  - admin / password123 (ADMIN, USER)
  - user1 / password123 (USER)

- **Livres** : 5 livres sont préchargés dans le catalogue

