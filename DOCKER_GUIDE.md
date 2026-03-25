# Guide d'utilisation Docker pour ms_product

## 🚀 Démarrage rapide

### Prérequis
- Docker Desktop installé sur votre machine
- Docker Compose installé (inclus avec Docker Desktop)

### 1. Lancer l'application avec Docker Compose

Pour démarrer l'application Spring Boot avec la base de données MySQL :

```powershell
docker-compose up -d
```

Cette commande va :
- Créer et démarrer un conteneur MySQL avec une base de données `ms_product_db`
- Builder votre application Spring Boot
- Démarrer l'application qui se connecte automatiquement à MySQL

### 2. Vérifier que les conteneurs sont lancés

```powershell
docker-compose ps
```

Vous devriez voir 2 conteneurs en cours d'exécution :
- `ms-product-mysql` (base de données)
- `ms-product-app` (application Spring Boot)

### 3. Voir les logs

Pour voir les logs de l'application :

```powershell
docker-compose logs -f app
```

Pour voir les logs de MySQL :

```powershell
docker-compose logs -f mysql
```

### 4. Accéder à l'application

- Application Spring Boot : http://localhost:8080
- Swagger UI : http://localhost:8080/swagger-ui.html
- Base de données MySQL : `localhost:3307` (port externe)

### 5. Arrêter l'application

```powershell
docker-compose down
```

Pour arrêter ET supprimer les volumes (base de données) :

```powershell
docker-compose down -v
```

## 🔧 Commandes utiles

### Rebuild l'application après modification du code

```powershell
docker-compose up -d --build
```

### Redémarrer seulement l'application (sans MySQL)

```powershell
docker-compose restart app
```

### Se connecter à la base de données MySQL

```powershell
docker exec -it ms-product-mysql mysql -u productuser -p
```

Mot de passe : `productpassword`

### Voir les logs en temps réel

```powershell
docker-compose logs -f
```

## 📝 Configuration

### Variables d'environnement

Les variables d'environnement configurées dans `docker-compose.yml` :

**MySQL :**
- `MYSQL_ROOT_PASSWORD`: rootpassword
- `MYSQL_DATABASE`: ms_product_db
- `MYSQL_USER`: productuser
- `MYSQL_PASSWORD`: productpassword

**Spring Boot :**
- `SPRING_DATASOURCE_URL`: jdbc:mysql://mysql:3306/ms_product_db?createDatabaseIfNotExist=true
- `SPRING_DATASOURCE_USERNAME`: productuser
- `SPRING_DATASOURCE_PASSWORD`: productpassword

### Ports exposés

- **8080** : Application Spring Boot
- **3307** : Base de données MySQL (mappé sur 3306 dans le conteneur)

## 🛠️ Structure des fichiers Docker

- **Dockerfile** : Configuration pour builder l'image Docker de l'application
- **docker-compose.yml** : Orchestration des services (MySQL + Spring Boot)
- **.dockerignore** : Fichiers à ignorer lors du build Docker

## 🐛 Dépannage

### L'application ne démarre pas

1. Vérifiez que les ports 8080 et 3307 ne sont pas déjà utilisés
2. Consultez les logs : `docker-compose logs app`
3. Vérifiez que MySQL est bien démarré : `docker-compose ps`

### Erreur de connexion à MySQL

Attendez quelques secondes que MySQL soit complètement démarré. Le healthcheck s'assure que l'application attend que MySQL soit prêt.

### Reconstruire complètement

```powershell
docker-compose down -v
docker-compose build --no-cache
docker-compose up -d
```

## 🔄 Développement

Pour le développement local sans Docker, modifiez les valeurs par défaut dans `application.properties` ou lancez MySQL séparément :

```powershell
docker run -d -p 3307:3306 --name mysql-dev -e MYSQL_ROOT_PASSWORD=rootpassword -e MYSQL_DATABASE=ms_product_db mysql:8.0
```

Puis lancez Spring Boot depuis votre IDE ou avec :

```powershell
.\mvnw.cmd spring-boot:run
```

