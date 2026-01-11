# Guide de Vérification - Étape par Étape

## 📋 Prérequis

1. **Docker et Docker Compose installés**
   ```bash
   docker --version
   docker-compose --version
   ```

2. **Ports disponibles :**
   - 8761 (Eureka)
   - 9999 (Gateway)
   - 3307, 3308, 3309 (MySQL)
   - 9092 (Kafka)
   - 8081, 8082, 8085, 8086 (Services)

---

## 🚀 Étape 1 : Démarrer tous les services

### 1.1 Ouvrir un terminal dans le répertoire du projet

```bash
cd C:\Users\Latitude\Documents\projet_microservices\microservicesapp
```

### 1.2 Arrêter les conteneurs existants (si nécessaire)

```bash
docker-compose down
```

### 1.3 Démarrer tous les services avec build

```bash
docker-compose up --build
```

**⏳ Attendre que tous les services démarrent (peut prendre 2-5 minutes)**

**✅ Signes que tout démarre correctement :**
- Les logs montrent "Started EurekaApplication"
- Les logs montrent "Started UserApplication", "Started BookApplication", etc.
- Pas d'erreurs en rouge

**⚠️ Si erreurs :**
- Vérifier que les ports ne sont pas déjà utilisés
- Vérifier que Docker a assez de mémoire (minimum 4GB recommandé)
- Attendre quelques minutes de plus (MySQL et Kafka prennent du temps)

---

## 🔍 Étape 2 : Vérifier Eureka Server

### 2.1 Ouvrir le navigateur

Aller à : **http://localhost:8761**

### 2.2 Vérifier dans Eureka Dashboard

**✅ Ce qui doit apparaître :**

Dans la section **"Instances currently registered with Eureka"**, vous devez voir :

1. ✅ **GATEWAY-SERVICE** (1 instance)
2. ✅ **USER-SERVICE** (1 instance) 
3. ✅ **BOOK-SERVICE** (1 instance)
4. ✅ **EMPRUNT-SERVICE** (1 instance)
5. ✅ **NOTIFICATION-SERVICE** (1 instance)

**Si un service n'apparaît pas :**
- Regarder les logs de ce service dans le terminal
- Vérifier qu'il n'y a pas d'erreur de connexion à MySQL/Kafka
- Attendre 30-60 secondes de plus (l'enregistrement prend du temps)

---

## 🗄️ Étape 3 : Vérifier les bases de données MySQL

### 3.1 Vérifier que les conteneurs MySQL sont actifs

Dans un **nouveau terminal**, exécuter :

```bash
docker ps
```

**✅ Vous devez voir :**
- `mysql-user` (STATUS: Up)
- `mysql-book` (STATUS: Up)
- `mysql-emprunter` (STATUS: Up)

### 3.2 Tester la connexion à une base de données (optionnel)

```bash
docker exec -it mysql-user mysql -uroot -proot -e "SHOW DATABASES;"
```

**✅ Vous devez voir :**
- `db_user` dans la liste

---

## 📚 Étape 4 : Créer des données de test (User et Book)

### 4.1 Créer un utilisateur

**Méthode 1 : Via Gateway (recommandé)**

Ouvrir un **nouveau terminal** (ou utiliser Postman/curl) :

```bash
curl -X POST http://localhost:9999/api/users -H "Content-Type: application/json" -d "{\"name\":\"Jean Dupont\",\"email\":\"jean@example.com\"}"
```

**Méthode 2 : Via Service directement**

```bash
curl -X POST http://localhost:8082/users -H "Content-Type: application/json" -d "{\"name\":\"Jean Dupont\",\"email\":\"jean@example.com\"}"
```

**✅ Réponse attendue :**
```json
{
  "id": 1,
  "name": "Jean Dupont",
  "email": "jean@example.com"
}
```

**💾 Noter l'ID de l'utilisateur créé** (ex: `1`)

### 4.2 Vérifier que l'utilisateur existe

```bash
curl http://localhost:9999/api/users/1
```

### 4.3 Créer un livre

```bash
curl -X POST http://localhost:9999/api/books -H "Content-Type: application/json" -d "{\"titre\":\"Le Seigneur des Anneaux\"}"
```

**✅ Réponse attendue :**
```json
{
  "id": 1,
  "titre": "Le Seigneur des Anneaux"
}
```

**💾 Noter l'ID du livre créé** (ex: `1`)

### 4.4 Vérifier que le livre existe

```bash
curl http://localhost:9999/api/books/1
```

---

## 📖 Étape 5 : Tester la création d'un emprunt (TEST PRINCIPAL KAFKA)

### 5.1 Créer un emprunt

**Utiliser les IDs notés précédemment** (ex: userId=1, bookId=1)

```bash
curl -X POST http://localhost:9999/api/emprunts/1/1
```

**✅ Réponse attendue :**
```json
{
  "id": 1,
  "userId": 1,
  "bookId": 1,
  "empruntDate": "2025-01-11"
}
```

### 5.2 Vérifier que l'emprunt est créé

```bash
curl http://localhost:9999/api/emprunts
```

**✅ Réponse attendue :**
```json
[
  {
    "id": 1,
    "userName": "Jean Dupont",
    "title": "Le Seigneur des Anneaux",
    "empruntDate": "2025-01-11"
  }
]
```

---

## 🔔 Étape 6 : VÉRIFIER QUE KAFKA FONCTIONNE (Notification Service)

### 6.1 Regarder les logs du notification-service

Dans le terminal où `docker-compose up` tourne, chercher les logs de **notification-service**.

**🔍 Comment identifier les logs :**
- Chercher les lignes qui commencent par `notification-service`
- Ou filtrer : `docker-compose logs -f notification-service`

### 6.2 Après avoir créé un emprunt (Étape 5.1), vous DEVEZ voir :

**✅ Dans les logs du notification-service :**

```
=== NOTIFICATION ===
Event reçu: EmpruntEvent{empruntId=1, userId=1, bookId=1, eventType='EMPRUNT_CREATED', timestamp=2025-01-11T...}
Emprunt créé - ID: 1, User ID: 1, Book ID: 1, Type: EMPRUNT_CREATED, Timestamp: 2025-01-11T...
Notification envoyée avec succès pour l'emprunt ID: 1
===================
═══════════════════════════════════════════════════════
NOTIFICATION D'EMPRUNT CRÉÉ
═══════════════════════════════════════════════════════
Emprunt ID: 1
User ID: 1
Book ID: 1
Type d'événement: EMPRUNT_CREATED
Date: 2025-01-11T...
═══════════════════════════════════════════════════════
```

**❌ Si vous ne voyez PAS ces logs :**
- Vérifier que Kafka est démarré : `docker ps | findstr kafka`
- Vérifier que Zookeeper est démarré : `docker ps | findstr zookeeper`
- Regarder les logs de Kafka : `docker-compose logs kafka`
- Regarder les logs de emprunt-service : `docker-compose logs emprunt-service`

---

## 🧪 Étape 7 : Tests supplémentaires (optionnels)

### 7.1 Vérifier Kafka directement

```bash
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list
```

**✅ Vous devez voir :**
- `emprunt-created` dans la liste

### 7.2 Vérifier tous les services via Eureka

Retourner sur http://localhost:8761 et vérifier que tous les services sont "UP"

### 7.3 Créer plusieurs emprunts

```bash
curl -X POST http://localhost:9999/api/emprunts/1/1
curl -X POST http://localhost:9999/api/emprunts/1/1
```

**✅ Vérifier que chaque création génère une notification**

---

## 📊 Récapitulatif : Checklist de vérification

Cocher chaque élément :

- [ ] Eureka Server accessible sur http://localhost:8761
- [ ] 5 services enregistrés dans Eureka (gateway, user, book, emprunt, notification)
- [ ] 3 conteneurs MySQL actifs (mysql-user, mysql-book, mysql-emprunter)
- [ ] Kafka et Zookeeper actifs
- [ ] Création d'utilisateur fonctionne
- [ ] Création de livre fonctionne
- [ ] Création d'emprunt fonctionne
- [ ] **Notification apparaît dans les logs du notification-service** ⭐ CRITIQUE
- [ ] Topic "emprunt-created" existe dans Kafka

---

## 🐛 Dépannage (Troubleshooting)

### Problème : Un service ne démarre pas

**Solution :**
```bash
docker-compose logs [nom-du-service]
```
Exemple : `docker-compose logs emprunt-service`

### Problème : "Connection refused" ou "Cannot connect to MySQL"

**Cause :** Les services démarrent avant MySQL

**Solution :** Attendre 30-60 secondes de plus. Les healthchecks devraient gérer ça, mais parfois il faut attendre.

### Problème : Notification Service ne reçoit pas d'événements

**Vérifications :**
1. Kafka est-il démarré ? `docker ps | findstr kafka`
2. Zookeeper est-il démarré ? `docker ps | findstr zookeeper`
3. Les logs de emprunt-service montrent-ils des erreurs Kafka ?
4. Le topic existe-t-il ? `docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list`

### Problème : Port déjà utilisé

**Solution :** Arrêter l'application qui utilise le port, ou changer le port dans docker-compose.yaml

### Problème : Services ne s'enregistrent pas dans Eureka

**Solution :** 
- Vérifier que Eureka est démarré en premier
- Attendre 1-2 minutes
- Vérifier les logs : `docker-compose logs eureka-server`

---

## 🛑 Arrêter les services

Quand vous avez fini de tester :

```bash
docker-compose down
```

Pour supprimer aussi les volumes (effacer les données) :

```bash
docker-compose down -v
```

---

## 📝 Notes importantes

1. **Premier démarrage** : Peut prendre 3-5 minutes (téléchargement des images, compilation, etc.)
2. **Démarrages suivants** : Plus rapides (1-2 minutes)
3. **Notifications** : Apparaissent uniquement APRÈS la création d'un emprunt
4. **Kafka** : Le topic "emprunt-created" est créé automatiquement au premier envoi
5. **MySQL** : Les tables sont créées automatiquement par Hibernate au premier démarrage

---

## ✅ Test réussi = 

Si vous voyez la notification dans les logs du notification-service après avoir créé un emprunt, **TOUT FONCTIONNE CORRECTEMENT** ! 🎉
