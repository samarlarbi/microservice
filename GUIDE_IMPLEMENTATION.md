# Guide d'Implémentation - Application de Gestion de Bibliothèque Intelligente

## 📋 Vue d'Ensemble

Ce projet est une application complète de gestion de bibliothèque basée sur une **architecture microservices** utilisant Spring Boot. L'application permet de gérer un catalogue de livres et les emprunts, avec des notifications automatiques.

---

## 🏗️ Architecture Créée

### Structure du Projet

```
library-microservices/
├── pom.xml                          # POM parent (gestion des modules)
├── eureka-discovery/                # Service Discovery (Netflix Eureka)
├── api-gateway/                     # API Gateway (Spring Cloud Gateway)
├── auth-service/                   # Service d'authentification (JWT)
├── catalog-service/                 # Service de gestion du catalogue
├── borrowing-service/               # Service de gestion des emprunts
├── notification-service/           # Service de notifications (WebFlux)
└── contract-tests/                  # Tests de contrat
```

---

## 🔧 Ce qui a été Implémenté

### 1. **Eureka Discovery Server** (Port 8761)

**Rôle** : Service de découverte centralisé qui permet aux microservices de se trouver et communiquer entre eux.

**Fichiers créés** :
- `eureka-discovery/pom.xml` - Dépendances Spring Cloud Eureka Server
- `eureka-discovery/src/main/java/.../EurekaDiscoveryApplication.java` - Classe principale avec `@EnableEurekaServer`
- `eureka-discovery/src/main/resources/application.yml` - Configuration (port 8761)

**Technologies** :
- Spring Cloud Netflix Eureka Server

---

### 2. **API Gateway** (Port 8080)

**Rôle** : Point d'entrée unique pour toutes les requêtes. Route les requêtes vers les services appropriés.

**Fichiers créés** :
- `api-gateway/pom.xml` - Dépendances Spring Cloud Gateway + Eureka Client
- `api-gateway/src/main/java/.../ApiGatewayApplication.java` - Classe principale
- `api-gateway/src/main/resources/application.yml` - Configuration des routes :
  - `/api/auth/**` → auth-service
  - `/api/catalog/**` → catalog-service
  - `/api/borrowing/**` → borrowing-service
  - `/api/notifications/**` → notification-service

**Technologies** :
- Spring Cloud Gateway
- Service Discovery (Eureka Client)

---

### 3. **Auth Service** (Port 8081)

**Rôle** : Gère l'authentification et l'autorisation avec JWT.

**Fichiers créés** :
- **Modèles** :
  - `User.java` - Entité utilisateur avec rôles (USER, ADMIN)
  - `Role.java` - Enum des rôles
- **Repository** :
  - `UserRepository.java` - Interface JPA pour les utilisateurs
- **Configuration** :
  - `SecurityConfig.java` - Configuration Spring Security (désactive CSRF, stateless)
  - `JwtUtil.java` - Utilitaire pour générer et valider les tokens JWT
- **DTOs** :
  - `LoginRequest.java`, `RegisterRequest.java`, `AuthResponse.java`
- **Service** :
  - `AuthService.java` - Logique métier (inscription, connexion, génération JWT)
- **Controller** :
  - `AuthController.java` - Endpoints REST (`/auth/register`, `/auth/login`)
- **Données** :
  - `data.sql` - Utilisateurs de test préchargés

**Technologies** :
- Spring Security
- JWT (io.jsonwebtoken)
- Spring Data JPA
- H2 Database

**Fonctionnalités** :
- Inscription d'utilisateurs avec hashage de mot de passe (BCrypt)
- Connexion et génération de token JWT
- Validation des tokens

---

### 4. **Catalog Service** (Port 8082)

**Rôle** : Gère le catalogue de livres (CRUD, recherche, gestion des copies disponibles).

**Fichiers créés** :
- **Modèles** :
  - `Book.java` - Entité livre avec copies disponibles
  - `BookStatus.java` - Enum (AVAILABLE, UNAVAILABLE)
- **Repository** :
  - `BookRepository.java` - Recherches par ISBN, titre, auteur, statut
- **DTO** :
  - `BookDTO.java` - Objet de transfert
- **Service** :
  - `BookService.java` - Logique métier :
    - CRUD des livres
    - Recherche par titre/auteur
    - Gestion des copies disponibles (incrément/décrément)
- **Controller** :
  - `BookController.java` - Endpoints REST :
    - `GET /catalog/books` - Liste tous les livres
    - `GET /catalog/books/{id}` - Détails d'un livre
    - `POST /catalog/books` - Créer un livre
    - `GET /catalog/books/search/title?title=...` - Recherche par titre
    - `POST /catalog/books/{id}/decrement` - Décrémenter copies
    - `POST /catalog/books/{id}/increment` - Incrémenter copies
- **Données** :
  - `data.sql` - 5 livres préchargés

**Technologies** :
- Spring Data JPA
- H2 Database

---

### 5. **Borrowing Service** (Port 8083)

**Rôle** : Gère les emprunts de livres. Communique avec Catalog Service et envoie des notifications via RabbitMQ.

**Fichiers créés** :
- **Modèles** :
  - `Borrowing.java` - Entité emprunt (bookId, username, dates, statut)
  - `BorrowingStatus.java` - Enum (ACTIVE, RETURNED, OVERDUE)
- **Repository** :
  - `BorrowingRepository.java` - Recherches par utilisateur, livre, statut
- **DTOs** :
  - `BorrowingDTO.java`, `BorrowingRequest.java`, `NotificationMessage.java`, `BookDTO.java`
- **Client Feign** :
  - `CatalogClient.java` - Interface Feign pour appeler Catalog Service :
    - `getBookById()`, `isBookAvailable()`, `decrementAvailableCopies()`, `incrementAvailableCopies()`
- **Configuration** :
  - `RabbitMQConfig.java` - Configuration de la queue RabbitMQ
- **Service** :
  - `BorrowingService.java` - Logique métier :
    - `borrowBook()` - Emprunter un livre (vérifie disponibilité, crée emprunt, décrémente copies, envoie notification)
    - `returnBook()` - Retourner un livre (met à jour statut, incrémente copies, envoie notification)
- **Controller** :
  - `BorrowingController.java` - Endpoints REST :
    - `POST /borrowing/borrow` - Emprunter
    - `POST /borrowing/return/{id}` - Retourner
    - `GET /borrowing/user/{username}` - Emprunts d'un utilisateur

**Technologies** :
- Spring Cloud OpenFeign (communication inter-services)
- RabbitMQ (messages asynchrones)
- Spring Data JPA

**Flux** :
1. Utilisateur emprunte un livre
2. Vérifie disponibilité via Catalog Service (Feign)
3. Crée l'emprunt
4. Décrémente les copies disponibles
5. Envoie message RabbitMQ pour notification

---

### 6. **Notification Service** (Port 8084)

**Rôle** : Service réactif qui consomme les messages RabbitMQ et envoie des notifications.

**Fichiers créés** :
- **Modèles** :
  - `Notification.java` - Entité notification (R2DBC)
- **Repository** :
  - `NotificationRepository.java` - Interface R2DBC réactive
- **DTOs** :
  - `NotificationDTO.java`, `NotificationMessage.java`
- **Configuration** :
  - `DatabaseConfig.java` - Initialisation de la base R2DBC
  - `RabbitMQConfig.java` - Configuration de la queue
- **Consumer** :
  - `NotificationConsumer.java` - `@RabbitListener` qui consomme les messages
- **Service** :
  - `NotificationService.java` - Service réactif (WebFlux) :
    - `processNotification()` - Traite et sauvegarde les notifications
    - `getNotificationsByUser()` - Flux réactif de notifications
- **Controller** :
  - `NotificationController.java` - Endpoints REST réactifs :
    - `GET /notifications/user/{username}` - Notifications d'un utilisateur (Flux)
    - `GET /notifications/all` - Toutes les notifications (Flux)

**Technologies** :
- **Spring WebFlux** (programmation réactive)
- **R2DBC** (accès réactif à la base de données)
- RabbitMQ (consommation de messages)

**Flux Réactif** :
- Utilise `Mono` et `Flux` de Project Reactor
- Traitement asynchrone et non-bloquant

---

### 7. **Contract Tests**

**Rôle** : Tests de contrat pour valider les API entre services.

**Fichiers créés** :
- `contract-tests/pom.xml` - Dépendances Spring Cloud Contract
- `contract-tests/src/test/java/.../BaseTestClass.java` - Classe de base pour les tests
- `contract-tests/src/test/resources/contracts/catalog-service-contract.groovy` - Contrat Groovy définissant le comportement attendu

**Technologies** :
- Spring Cloud Contract

---

## 🔄 Flux de Communication

### Exemple : Emprunt d'un Livre

```
1. Client → API Gateway (port 8080)
   POST /api/borrowing/borrow

2. API Gateway → Borrowing Service (port 8083)
   Route la requête via Service Discovery

3. Borrowing Service → Catalog Service (port 8082)
   Feign Client : vérifie disponibilité et récupère détails du livre

4. Borrowing Service
   - Crée l'emprunt en base
   - Décrémente les copies disponibles (via Feign)

5. Borrowing Service → RabbitMQ
   Envoie message NotificationMessage dans la queue

6. Notification Service (port 8084)
   - Consomme le message RabbitMQ
   - Traite de manière réactive (WebFlux)
   - Sauvegarde la notification
   - Génère le message de notification

7. Client peut consulter les notifications
   GET /api/notifications/user/{username}
```

---

## 📝 Comment Implémenter ce Projet - Pas à Pas

### Phase 1 : Préparation de l'Environnement

1. **Installer les prérequis** :
   - Java 17+ (vérifié : Java 23 installé ✓)
   - Maven 3.6+ (vérifié : Maven 3.9.11 installé ✓)
   - RabbitMQ (à installer ou utiliser Docker)

2. **Créer la structure du projet** :
   ```bash
   mkdir library-microservices
   cd library-microservices
   ```

3. **Créer le POM parent** :
   - Définir les versions (Spring Boot 3.2.0, Spring Cloud 2023.0.0)
   - Déclarer les modules

### Phase 2 : Implémentation des Services de Base

#### Étape 1 : Eureka Discovery Server
1. Créer le module `eureka-discovery`
2. Ajouter dépendance `spring-cloud-starter-netflix-eureka-server`
3. Créer la classe principale avec `@EnableEurekaServer`
4. Configurer `application.yml` (port 8761, désactiver auto-enregistrement)

#### Étape 2 : API Gateway
1. Créer le module `api-gateway`
2. Ajouter dépendances Gateway + Eureka Client
3. Configurer les routes dans `application.yml`
4. Créer la classe principale avec `@EnableDiscoveryClient`

### Phase 3 : Services Métier

#### Étape 3 : Auth Service (JWT)
1. Créer le module `auth-service`
2. Ajouter dépendances : Web, Security, JPA, JWT, Eureka Client
3. Créer l'entité `User` avec rôles
4. Implémenter `JwtUtil` pour générer/valider les tokens
5. Configurer Spring Security (désactiver CSRF, stateless)
6. Créer `AuthService` (inscription, connexion)
7. Créer `AuthController` avec endpoints `/auth/register` et `/auth/login`

#### Étape 4 : Catalog Service
1. Créer le module `catalog-service`
2. Créer l'entité `Book` avec gestion des copies
3. Implémenter `BookService` (CRUD, recherche, gestion copies)
4. Créer `BookController` avec tous les endpoints
5. Ajouter données de test dans `data.sql`

#### Étape 5 : Borrowing Service (RabbitMQ)
1. Créer le module `borrowing-service`
2. Ajouter dépendances : Web, JPA, AMQP, Feign, Eureka Client
3. Créer l'entité `Borrowing`
4. Créer `CatalogClient` (Feign) pour communiquer avec Catalog Service
5. Configurer RabbitMQ (queue, template)
6. Implémenter `BorrowingService` :
   - `borrowBook()` : vérifie disponibilité, crée emprunt, envoie message RabbitMQ
   - `returnBook()` : met à jour statut, incrémente copies, envoie notification
7. Créer `BorrowingController`

#### Étape 6 : Notification Service (WebFlux)
1. Créer le module `notification-service`
2. Ajouter dépendances : **WebFlux**, AMQP, **R2DBC**, Eureka Client
3. Créer l'entité `Notification` (pour R2DBC)
4. Créer `NotificationRepository` (interface R2DBC réactive)
5. Configurer R2DBC et RabbitMQ
6. Créer `NotificationConsumer` avec `@RabbitListener`
7. Implémenter `NotificationService` réactif (Mono/Flux)
8. Créer `NotificationController` avec endpoints réactifs

### Phase 4 : Tests et Documentation

#### Étape 7 : Contract Tests
1. Créer le module `contract-tests`
2. Ajouter dépendances Spring Cloud Contract
3. Créer les contrats Groovy
4. Configurer la classe de base pour les tests

#### Étape 8 : Documentation
1. Créer `README.md` avec architecture et utilisation
2. Créer `DEMARRAGE_MANUEL.md` avec instructions détaillées
3. Créer `docker-compose.yml` pour RabbitMQ

---

## 🚀 Démarrage du Projet

### Option 1 : Démarrage Automatique (Script PowerShell)

```powershell
.\start-services.ps1
```

### Option 2 : Démarrage Manuel (6 Terminaux)

**Terminal 1 - Eureka** :
```powershell
cd "D:\Projet SpringBoot\eureka-discovery"
mvn spring-boot:run
```

**Terminal 2 - API Gateway** :
```powershell
cd "D:\Projet SpringBoot\api-gateway"
mvn spring-boot:run
```

**Terminal 3 - Auth Service** :
```powershell
cd "D:\Projet SpringBoot\auth-service"
mvn spring-boot:run
```

**Terminal 4 - Catalog Service** :
```powershell
cd "D:\Projet SpringBoot\catalog-service"
mvn spring-boot:run
```

**Terminal 5 - Borrowing Service** :
```powershell
cd "D:\Projet SpringBoot\borrowing-service"
mvn spring-boot:run
```

**Terminal 6 - Notification Service** :
```powershell
cd "D:\Projet SpringBoot\notification-service"
mvn spring-boot:run
```

---

## ✅ Vérification

### 1. Eureka Dashboard
Ouvrir : http://localhost:8761
- Vérifier que 5 services sont enregistrés

### 2. Test API
```powershell
# Test de connexion
$body = @{username="user1"; password="password123"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method POST -ContentType "application/json" -Body $body

# Test liste des livres
Invoke-RestMethod -Uri "http://localhost:8080/api/catalog/books" -Method GET

# Test emprunt
$body = @{bookId=1; username="user1"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/borrowing/borrow" -Method POST -ContentType "application/json" -Body $body
```

---

## 🎯 Points Clés de l'Implémentation

### 1. **Service Discovery (Eureka)**
- Tous les services s'enregistrent auprès d'Eureka
- Les services communiquent via les noms de service (pas les ports)

### 2. **API Gateway**
- Point d'entrée unique
- Route les requêtes vers les services appropriés
- Utilise le load balancing d'Eureka

### 3. **JWT Authentication**
- Tokens générés par Auth Service
- Validation côté serveur
- Stateless (pas de session)

### 4. **Communication Inter-Services**
- **Feign Client** : Communication synchrone (Borrowing → Catalog)
- **RabbitMQ** : Communication asynchrone (Borrowing → Notification)

### 5. **Programmation Réactive (WebFlux)**
- Notification Service utilise WebFlux
- Traitement non-bloquant avec Mono/Flux
- Base de données réactive avec R2DBC

### 6. **Tests de Contrat**
- Définit les contrats entre services
- Garantit la compatibilité des API

---

## 📚 Technologies Utilisées

| Technologie | Usage |
|------------|-------|
| Spring Boot 3.2.0 | Framework principal |
| Spring Cloud Gateway | API Gateway |
| Netflix Eureka | Service Discovery |
| Spring Security + JWT | Authentification |
| RabbitMQ | Messaging asynchrone |
| Spring WebFlux | Programmation réactive |
| R2DBC | Accès réactif à la base |
| Spring Cloud OpenFeign | Communication inter-services |
| Spring Cloud Contract | Tests de contrat |
| H2 Database | Base de données en mémoire |

---

## 🔍 Architecture de Communication

```
Client
  ↓
API Gateway (8080)
  ↓
  ├─→ Auth Service (8081) [JWT]
  ├─→ Catalog Service (8082) [CRUD Livres]
  ├─→ Borrowing Service (8083)
  │     ├─→ Feign → Catalog Service
  │     └─→ RabbitMQ → Notification Service
  └─→ Notification Service (8084) [WebFlux]
        └─→ Consomme RabbitMQ
```

---

## 💡 Conseils d'Implémentation

1. **Commencez par Eureka** : C'est la base de la communication
2. **Testez chaque service individuellement** avant d'ajouter les dépendances
3. **Vérifiez RabbitMQ** avant de démarrer Borrowing et Notification
4. **Utilisez les logs** pour déboguer les problèmes de communication
5. **Vérifiez Eureka Dashboard** régulièrement pour voir l'état des services

---

## 🐛 Dépannage

### Service ne démarre pas
- Vérifier que le port n'est pas utilisé
- Vérifier les dépendances Maven
- Vérifier les logs d'erreur

### Service non visible dans Eureka
- Attendre 30-60 secondes
- Vérifier la configuration Eureka dans `application.yml`
- Vérifier que Eureka est démarré

### Erreur RabbitMQ
- Vérifier que RabbitMQ est démarré
- Vérifier les credentials dans `application.yml`
- Vérifier que la queue est créée

---

Ce guide explique l'architecture complète et comment chaque composant a été implémenté. Le projet est prêt à être exécuté !


