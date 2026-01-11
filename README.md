# Application de Gestion d'Emprunts - Architecture Microservices

## Auteur
**Nom:** [Votre Nom]  
**Prénom:** [Votre Prénom]

## Description du Projet

Application de gestion d'emprunts basée sur une architecture microservices utilisant Spring Boot, Spring Cloud, MySQL, et Apache Kafka. Le projet implémente le pattern "Database per Service" avec une communication asynchrone via Kafka pour les notifications.

## Architecture

### Microservices

1. **Eureka Server** (`eurika/`)
   - Service de découverte des microservices
   - Port: 8761
   - Interface Web: http://localhost:8761

2. **Gateway Service** (`gateway/`)
   - Point d'entrée unique de l'application
   - Routage dynamique vers les microservices
   - Port: 9999

3. **User Service** (`user/`)
   - Gestion des utilisateurs
   - Base de données: MySQL (db_user)
   - Port: 8082

4. **Book Service** (`book/`)
   - Gestion des livres
   - Base de données: MySQL (db_book)
   - Port: 8081

5. **Emprunter Service** (`emprunter/`)
   - Gestion des emprunts
   - Base de données: MySQL (db_emprunter)
   - Port: 8085
   - Producer Kafka (topic: emprunt-created)

6. **Notification Service** (`notification/`)
   - Service de notification asynchrone
   - Consumer Kafka (topic: emprunt-created)
   - Port: 8086
   - Aucun endpoint REST (consommation Kafka uniquement)

## Technologies Utilisées

- **Spring Boot 3.4.1**
- **Spring Cloud 2024.0.0**
- **Spring Cloud Netflix Eureka** (Service Discovery)
- **Spring Cloud Gateway** (API Gateway)
- **Spring Kafka** (Messaging asynchrone)
- **MySQL 8.0** (Persistance des données)
- **Apache Kafka** (Message Broker)
- **Zookeeper** (Coordination pour Kafka)
- **Docker & Docker Compose** (Orchestration)

## Base de Données MySQL

Chaque microservice possède sa propre base de données (Database per Service) :

- **user-service** → `db_user` (MySQL - Port 3307)
- **book-service** → `db_book` (MySQL - Port 3308)
- **emprunter-service** → `db_emprunter` (MySQL - Port 3309)

### Configuration des bases de données
- Utilisateur: `root`
- Mot de passe: `root`
- Les schémas sont créés automatiquement par Hibernate (ddl-auto=update)

## Kafka - Communication Asynchrone

### Topic
- **emprunt-created**: Topic pour les événements de création d'emprunts

### Producteur
- **emprunter-service**: Publie les événements lors de la création d'un emprunt

### Consommateur
- **notification-service**: Consomme les événements et génère des notifications

### Format du message Kafka

```json
{
  "empruntId": 1,
  "userId": 3,
  "bookId": 5,
  "eventType": "EMPRUNT_CREATED",
  "timestamp": "2025-01-01T14:00:00"
}
```

## Installation et Démarrage

### Prérequis
- Docker et Docker Compose installés
- Java 23 (pour le développement local)
- Maven (pour le développement local)

### Démarrage avec Docker Compose

1. Cloner le projet :
```bash
git clone [URL_DU_REPO]
cd microservicesapp
```

2. Lancer tous les services :
```bash
docker-compose up --build
```

Cette commande va :
- Démarrer Eureka Server
- Démarrer les bases de données MySQL
- Démarrer Zookeeper et Kafka
- Construire et démarrer tous les microservices

3. Vérifier le statut des services :
   - Eureka Dashboard: http://localhost:8761
   - Gateway: http://localhost:9999

### Arrêt des services

```bash
docker-compose down
```

Pour supprimer également les volumes (bases de données) :
```bash
docker-compose down -v
```

## API Endpoints

### Via Gateway (Port 9999)

- **User Service**
  - GET `/api/users/{id}` - Obtenir un utilisateur
  - POST `/api/users` - Créer un utilisateur
  - GET `/api/users` - Lister tous les utilisateurs

- **Book Service**
  - GET `/api/books/{id}` - Obtenir un livre
  - POST `/api/books` - Créer un livre
  - GET `/api/books` - Lister tous les livres

- **Emprunt Service**
  - POST `/api/emprunts/{userId}/{bookId}` - Créer un emprunt
  - GET `/api/emprunts` - Lister tous les emprunts

### Endpoints directs (pour tests)

- User Service: http://localhost:8082
- Book Service: http://localhost:8081
- Emprunt Service: http://localhost:8085
- Notification Service: Aucun endpoint REST (service Kafka uniquement)

## Fonctionnement du Notification Service

Le service de notification :
- Consomme les événements depuis le topic Kafka `emprunt-created`
- Affiche les notifications dans les logs et la console
- S'exécute de manière asynchrone et découplée
- Ne possède aucun endpoint REST entrant

### Exemple de notification

Lorsqu'un emprunt est créé, le notification-service affiche :
```
═══════════════════════════════════════════════════════
NOTIFICATION D'EMPRUNT CRÉÉ
═══════════════════════════════════════════════════════
Emprunt ID: 1
User ID: 3
Book ID: 5
Type d'événement: EMPRUNT_CREATED
Date: 2025-01-01T14:00:00
═══════════════════════════════════════════════════════
```

## Structure du Projet

```
microservicesapp/
├── eurika/              # Eureka Server
├── gateway/             # API Gateway
├── user/                # User Service
├── book/                # Book Service
├── emprunter/           # Emprunt Service
├── notification/        # Notification Service (nouveau)
├── docker-compose.yaml  # Configuration Docker Compose
└── README.md           # Ce fichier
```

## Services Docker

Les services suivants sont définis dans `docker-compose.yaml` :

- eureka-server
- gateway-service
- mysql-user, mysql-book, mysql-emprunter
- zookeeper
- kafka
- user-service
- book-service
- emprunt-service
- notification-service

## Développement Local

Pour développer localement (sans Docker) :

1. Démarrer MySQL localement ou utiliser Docker pour MySQL uniquement
2. Démarrer Zookeeper et Kafka localement
3. Démarrer Eureka Server
4. Démarrer les microservices dans l'ordre :
   - Eureka Server
   - Gateway
   - User Service
   - Book Service
   - Emprunt Service
   - Notification Service

## Notes Importantes

- Les services sont configurés pour utiliser les noms de conteneurs Docker pour la communication interne
- Pour le développement local, modifier les URLs dans `application.properties` (remplacer les noms de conteneurs par `localhost`)
- Les bases de données MySQL utilisent des ports différents pour éviter les conflits (3307, 3308, 3309)
- Kafka nécessite Zookeeper pour fonctionner

## Améliorations Futures Possibles

- Ajouter des tests unitaires et d'intégration
- Implémenter la gestion d'erreurs robuste
- Ajouter la configuration centralisée avec Spring Cloud Config
- Implémenter la résilience avec Circuit Breaker (Resilience4j)
- Ajouter la traçabilité distribuée (Spring Cloud Sleuth/Zipkin)
- Sécuriser les APIs avec Spring Security et OAuth2

## Licence

[Spécifier la licence si applicable]
