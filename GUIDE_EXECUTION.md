# Guide d'Exécution Pas à Pas

## Étape 1 : Installer RabbitMQ (si pas déjà installé)

### Option A : Avec Docker (recommandé)
```bash
docker-compose up -d
```

### Option B : Installation manuelle
1. Télécharger RabbitMQ depuis https://www.rabbitmq.com/download.html
2. Installer et démarrer le service RabbitMQ
3. Interface de gestion : http://localhost:15672 (guest/guest)

## Étape 2 : Démarrer les Services dans l'Ordre

**IMPORTANT** : Ouvrir 6 terminaux PowerShell séparés, un pour chaque service.

### Terminal 1 : Eureka Discovery Server
```powershell
cd "D:\Projet SpringBoot\eureka-discovery"
mvn spring-boot:run
```
Attendre que le message "Started EurekaDiscoveryApplication" apparaisse.
Vérifier : http://localhost:8761

### Terminal 2 : API Gateway
```powershell
cd "D:\Projet SpringBoot\api-gateway"
mvn spring-boot:run
```
Attendre que le service démarre complètement.

### Terminal 3 : Auth Service
```powershell
cd "D:\Projet SpringBoot\auth-service"
mvn spring-boot:run
```

### Terminal 4 : Catalog Service
```powershell
cd "D:\Projet SpringBoot\catalog-service"
mvn spring-boot:run
```

### Terminal 5 : Borrowing Service
```powershell
cd "D:\Projet SpringBoot\borrowing-service"
mvn spring-boot:run
```

### Terminal 6 : Notification Service
```powershell
cd "D:\Projet SpringBoot\notification-service"
mvn spring-boot:run
```

## Étape 3 : Vérification

1. **Eureka Dashboard** : http://localhost:8761
   - Vérifier que tous les services sont enregistrés (5 services)

2. **Test d'authentification** :
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method POST -ContentType "application/json" -Body '{"username":"user1","password":"password123"}'
```

3. **Test de liste des livres** :
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/catalog/books" -Method GET
```

## Ordre de Démarrage Résumé

1. ✅ RabbitMQ (doit être démarré en premier)
2. ✅ Eureka Discovery (port 8761)
3. ✅ API Gateway (port 8080)
4. ✅ Auth Service (port 8081)
5. ✅ Catalog Service (port 8082)
6. ✅ Borrowing Service (port 8083)
7. ✅ Notification Service (port 8084)

## Ports des Services

- Eureka Discovery: 8761
- API Gateway: 8080
- Auth Service: 8081
- Catalog Service: 8082
- Borrowing Service: 8083
- Notification Service: 8084
- RabbitMQ: 5672 (AMQP), 15672 (Management UI)



