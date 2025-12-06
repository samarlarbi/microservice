# Guide de Démarrage Manuel - Pas à Pas

## ⚠️ IMPORTANT : Prérequis

1. **RabbitMQ doit être démarré** avant tous les services
   - Si Docker est installé : `docker-compose up -d`
   - Sinon : Installer RabbitMQ manuellement et le démarrer
   - Vérifier : http://localhost:15672 (guest/guest)

2. **Ouvrir 6 terminaux PowerShell séparés** (un par service)

---

## 📋 Étape 1 : Démarrer RabbitMQ

### Si Docker est installé :
```powershell
docker-compose up -d
```

### Si Docker n'est pas installé :
1. Télécharger RabbitMQ depuis https://www.rabbitmq.com/download.html
2. Installer et démarrer le service
3. Vérifier : http://localhost:15672

---

## 📋 Étape 2 : Démarrer Eureka Discovery Server

**Terminal 1** :
```powershell
cd "D:\Projet SpringBoot\eureka-discovery"
mvn spring-boot:run
```

**Attendre** : Voir le message "Started EurekaDiscoveryApplication"
**Vérifier** : Ouvrir http://localhost:8761 dans le navigateur

---

## 📋 Étape 3 : Démarrer API Gateway

**Terminal 2** (attendre que Eureka soit démarré) :
```powershell
cd "D:\Projet SpringBoot\api-gateway"
mvn spring-boot:run
```

**Attendre** : Voir le message "Started ApiGatewayApplication"

---

## 📋 Étape 4 : Démarrer Auth Service

**Terminal 3** :
```powershell
cd "D:\Projet SpringBoot\auth-service"
mvn spring-boot:run
```

**Attendre** : Voir le message "Started AuthServiceApplication"

---

## 📋 Étape 5 : Démarrer Catalog Service

**Terminal 4** :
```powershell
cd "D:\Projet SpringBoot\catalog-service"
mvn spring-boot:run
```

**Attendre** : Voir le message "Started CatalogServiceApplication"

---

## 📋 Étape 6 : Démarrer Borrowing Service

**Terminal 5** :
```powershell
cd "D:\Projet SpringBoot\borrowing-service"
mvn spring-boot:run
```

**Attendre** : Voir le message "Started BorrowingServiceApplication"

---

## 📋 Étape 7 : Démarrer Notification Service

**Terminal 6** :
```powershell
cd "D:\Projet SpringBoot\notification-service"
mvn spring-boot:run
```

**Attendre** : Voir le message "Started NotificationServiceApplication"

---

## ✅ Vérification

### 1. Vérifier Eureka Dashboard
Ouvrir : http://localhost:8761
- Vous devriez voir 5 services enregistrés :
  - API-GATEWAY
  - AUTH-SERVICE
  - CATALOG-SERVICE
  - BORROWING-SERVICE
  - NOTIFICATION-SERVICE

### 2. Tester l'API

#### Test d'authentification :
```powershell
$body = @{
    username = "user1"
    password = "password123"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method POST -ContentType "application/json" -Body $body
```

#### Test de liste des livres :
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/catalog/books" -Method GET
```

#### Test d'emprunt :
```powershell
$body = @{
    bookId = 1
    username = "user1"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/borrowing/borrow" -Method POST -ContentType "application/json" -Body $body
```

---

## 🔧 Dépannage

### Service ne démarre pas
- Vérifier que le port n'est pas déjà utilisé
- Vérifier que Eureka est démarré (pour les services clients)
- Vérifier que RabbitMQ est démarré (pour borrowing et notification)

### Erreur de connexion RabbitMQ
- Vérifier que RabbitMQ est démarré : `Test-NetConnection localhost -Port 5672`
- Vérifier les credentials dans application.yml

### Service non visible dans Eureka
- Attendre 30-60 secondes après le démarrage
- Vérifier les logs du service
- Vérifier la configuration Eureka dans application.yml

---

## 📊 Ports des Services

| Service | Port | URL |
|---------|------|-----|
| Eureka Discovery | 8761 | http://localhost:8761 |
| API Gateway | 8080 | http://localhost:8080 |
| Auth Service | 8081 | http://localhost:8081 |
| Catalog Service | 8082 | http://localhost:8082 |
| Borrowing Service | 8083 | http://localhost:8083 |
| Notification Service | 8084 | http://localhost:8084 |
| RabbitMQ AMQP | 5672 | - |
| RabbitMQ Management | 15672 | http://localhost:15672 |

---

## 🎯 Ordre de Démarrage Résumé

1. ✅ **RabbitMQ** (doit être démarré en premier)
2. ✅ **Eureka Discovery** (port 8761)
3. ✅ **API Gateway** (port 8080)
4. ✅ **Auth Service** (port 8081)
5. ✅ **Catalog Service** (port 8082)
6. ✅ **Borrowing Service** (port 8083)
7. ✅ **Notification Service** (port 8084)

---

## 💡 Astuce

Pour démarrer tous les services automatiquement, utilisez le script :
```powershell
.\start-services.ps1
```

Ce script ouvrira 6 fenêtres PowerShell, une pour chaque service.



