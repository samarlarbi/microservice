# 📚 Résumé du Projet - Application de Gestion de Bibliothèque Intelligente

## 🎯 Objectif

Développer une application complète de gestion de bibliothèque basée sur une **architecture microservices** avec :
- ✅ Minimum 3 microservices
- ✅ 1 Gateway + 1 Discovery
- ✅ JWT obligatoire
- ✅ RabbitMQ obligatoire
- ✅ 1 service en WebFlux
- ✅ 1 test de contrat
- ✅ Sans frontend

---

## 🏗️ Ce qui a été Créé

### Architecture Complète (6 Services + 1 Gateway + 1 Discovery)

1. **Eureka Discovery Server** (8761)
    - Service de découverte centralisé
    - Tous les services s'y enregistrent

2. **API Gateway** (8080)
    - Point d'entrée unique
    - Route toutes les requêtes

3. **Auth Service** (8081) - **JWT**
    - Authentification et autorisation
    - Génération de tokens JWT
    - Inscription/Connexion

4. **Catalog Service** (8082)
    - Gestion du catalogue de livres
    - CRUD, recherche, gestion des copies

5. **Borrowing Service** (8083) - **RabbitMQ**
    - Gestion des emprunts
    - Communication avec Catalog via Feign
    - Envoi de messages RabbitMQ

6. **Notification Service** (8084) - **WebFlux**
    - Service réactif
    - Consomme les messages RabbitMQ
    - Traitement asynchrone non-bloquant

7. **Contract Tests**
    - Tests de contrat pour valider les API

---

## 🔄 Flux Fonctionnel

### Scénario : Emprunt d'un Livre

```
1. Client → API Gateway
   POST /api/borrowing/borrow
   { "bookId": 1, "username": "user1" }

2. API Gateway → Borrowing Service
   (via Service Discovery)

3. Borrowing Service → Catalog Service
   Feign Client : Vérifie disponibilité

4. Borrowing Service
   ✓ Crée l'emprunt
   ✓ Décrémente les copies disponibles

5. Borrowing Service → RabbitMQ
   Envoie message de notification

6. Notification Service (WebFlux)
   ✓ Consomme le message
   ✓ Traite de manière réactive
   ✓ Sauvegarde la notification

7. Client peut consulter
   GET /api/notifications/user/user1
```

---

## 📁 Structure des Fichiers Créés

### Par Service

Chaque service contient :
- `pom.xml` - Dépendances Maven
- `src/main/java/.../Application.java` - Classe principale
- `src/main/resources/application.yml` - Configuration
- Modèles (entities)
- Repositories (JPA ou R2DBC)
- Services (logique métier)
- Controllers (endpoints REST)
- DTOs (objets de transfert)

### Fichiers Spéciaux

- **Auth Service** : `JwtUtil.java`, `SecurityConfig.java`, `data.sql`
- **Borrowing Service** : `CatalogClient.java` (Feign), `RabbitMQConfig.java`
- **Notification Service** : `NotificationConsumer.java`, `DatabaseConfig.java` (R2DBC)
- **Contract Tests** : `catalog-service-contract.groovy`

---

## 🚀 Comment Démarrer

### Prérequis
1. Java 17+ ✓
2. Maven 3.6+ ✓
3. RabbitMQ (à installer)

### Étapes

1. **Démarrer RabbitMQ**
   ```bash
   docker-compose up -d
   # OU installer RabbitMQ manuellement
   ```

2. **Démarrer les services dans l'ordre** (6 terminaux) :
   ```bash
   # Terminal 1
   cd eureka-discovery
   mvn spring-boot:run
   
   # Terminal 2 (attendre que Eureka démarre)
   cd api-gateway
   mvn spring-boot:run
   
   # Terminal 3
   cd auth-service
   mvn spring-boot:run
   
   # Terminal 4
   cd catalog-service
   mvn spring-boot:run
   
   # Terminal 5
   cd borrowing-service
   mvn spring-boot:run
   
   # Terminal 6
   cd notification-service
   mvn spring-boot:run
   ```

3. **Vérifier** :
    - Eureka : http://localhost:8761
    - API Gateway : http://localhost:8080

---

## 🧪 Tests

### Test d'Authentification
```powershell
$body = @{username="user1"; password="password123"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method POST -ContentType "application/json" -Body $body
```

### Test de Liste des Livres
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/catalog/books" -Method GET
```

### Test d'Emprunt
```powershell
$body = @{bookId=1; username="user1"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/borrowing/borrow" -Method POST -ContentType "application/json" -Body $body
```

### Test de Notifications
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/notifications/user/user1" -Method GET
```

---

## 📊 Technologies Utilisées

| Technologie | Service | Usage |
|------------|---------|-------|
| Spring Boot 3.2.0 | Tous | Framework |
| Netflix Eureka | Eureka Discovery | Service Discovery |
| Spring Cloud Gateway | API Gateway | Routing |
| Spring Security + JWT | Auth Service | Authentification |
| RabbitMQ | Borrowing, Notification | Messaging |
| Spring WebFlux | Notification Service | Réactivité |
| R2DBC | Notification Service | Base réactive |
| Spring Cloud OpenFeign | Borrowing Service | Communication |
| Spring Cloud Contract | Contract Tests | Tests |
| H2 Database | Tous | Base de données |

---

## ✅ Exigences Remplies

- ✅ **Minimum 3 microservices** : 4 services métier (Auth, Catalog, Borrowing, Notification)
- ✅ **1 Gateway** : API Gateway (Spring Cloud Gateway)
- ✅ **1 Discovery** : Eureka Discovery Server
- ✅ **JWT obligatoire** : Implémenté dans Auth Service
- ✅ **RabbitMQ obligatoire** : Utilisé entre Borrowing et Notification
- ✅ **1 service en WebFlux** : Notification Service
- ✅ **1 test de contrat** : Contract Tests module
- ✅ **Sans frontend** : API REST uniquement

---

## 📝 Documentation Créée

1. **README.md** - Documentation principale
2. **GUIDE_IMPLEMENTATION.md** - Guide détaillé d'implémentation
3. **DEMARRAGE_MANUEL.md** - Instructions de démarrage
4. **start-services.ps1** - Script PowerShell pour démarrer tous les services

---

## 🎓 Concepts Appris

1. **Architecture Microservices** : Services indépendants et déployables séparément
2. **Service Discovery** : Eureka pour la découverte automatique
3. **API Gateway** : Point d'entrée unique avec routing
4. **JWT** : Authentification stateless avec tokens
5. **Messaging Asynchrone** : RabbitMQ pour la communication découplée
6. **Programmation Réactive** : WebFlux pour le traitement non-bloquant
7. **Tests de Contrat** : Validation des contrats entre services

---

Le projet est **complet et prêt à être exécuté** ! 🚀


