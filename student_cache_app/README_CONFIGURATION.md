# Configuration de la Base de Données MySQL

## Prérequis

- MySQL Server installé (version 5.7 ou supérieure)
- phpMyAdmin ou MySQL Workbench (optionnel mais recommandé)
- Java 17
- Maven 3.6+
- Node.js 16+

## Étapes de Configuration

### 1. Créer la Base de Données

Vous avez deux options pour créer et initialiser la base de données :

#### Option A : Utiliser le script SQL fourni (Recommandé)

1. Ouvrez **phpMyAdmin** dans votre navigateur (généralement `http://localhost/phpmyadmin`)
2. Connectez-vous avec vos identifiants MySQL
3. Cliquez sur l'onglet **SQL** en haut
4. Copiez et collez le contenu du fichier `backend/init_database.sql`
5. Cliquez sur **Exécuter**

Le script va :
- Créer la base de données `student_db`
- Créer la table `etudiants` avec les bonnes colonnes
- Insérer 1000 étudiants de test automatiquement

#### Option B : Laisser Spring Boot créer la structure

Si vous préférez que Spring Boot crée automatiquement la structure :

1. Créez uniquement la base de données vide dans phpMyAdmin :
```sql
CREATE DATABASE student_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Spring Boot créera automatiquement la table `etudiants` au démarrage grâce à la configuration `spring.jpa.hibernate.ddl-auto=update`

3. Pour insérer des données de test, vous pouvez utiliser l'API REST ou créer un script d'initialisation

### 2. Configurer les Identifiants MySQL

Ouvrez le fichier `backend/src/main/resources/application.properties` et modifiez les paramètres selon votre configuration :

```properties
# Configuration de la base de données MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/student_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=votre_mot_de_passe_mysql
```

**Important :** Remplacez `votre_mot_de_passe_mysql` par votre mot de passe MySQL réel. Si vous utilisez XAMPP/WAMP par défaut, le mot de passe est souvent vide.

### 3. Vérifier les Dépendances Maven

Le fichier `pom.xml` a été mis à jour avec les dépendances nécessaires :
- `spring-boot-starter-data-jpa` : pour JPA/Hibernate
- `mysql-connector-j` : driver MySQL

Exécutez Maven pour télécharger les dépendances :
```bash
cd backend
mvn clean install
```

### 4. Démarrer l'Application Backend

```bash
cd backend
mvn spring-boot:run
```

L'application démarrera sur `http://localhost:8080`

### 5. Vérifier la Connexion

Vous pouvez vérifier que la connexion fonctionne en consultant les logs Spring Boot. Vous devriez voir :
```
Hibernate: select ... from etudiants ...
```

### 6. Démarrer l'Application Frontend

```bash
cd frontend/student-app
npm install
ng serve
```

L'application Angular démarrera sur `http://localhost:4200`

## Structure de la Base de Données

### Table : etudiants

| Colonne | Type | Description |
|---------|------|-------------|
| id | BIGINT | Clé primaire auto-incrémentée |
| nom | VARCHAR(100) | Nom de l'étudiant |
| prenom | VARCHAR(100) | Prénom de l'étudiant |
| email | VARCHAR(150) | Email unique de l'étudiant |
| mot_de_passe_hache | VARCHAR(255) | Mot de passe haché (simulé) |

## Modifications Apportées

### Backend

1. **Etudiant.java** : Transformé en entité JPA avec annotations `@Entity`, `@Table`, `@Id`, etc.
2. **EtudiantRepository.java** : Nouveau repository JPA pour les opérations CRUD
3. **EtudiantService.java** : Mis à jour pour utiliser le repository au lieu d'une liste en mémoire
4. **pom.xml** : Ajout des dépendances JPA et MySQL
5. **application.properties** : Configuration complète de la connexion MySQL

### Frontend

1. **app.component.css** : Design moderne avec :
   - Dégradés de couleurs attractifs
   - Effets de survol et transitions
   - Design responsive pour mobile
   - Ombres et bordures arrondies
   - Animations subtiles

2. **app.component.html** : Utilisation des classes CSS pour un rendu professionnel

## Dépannage

### Erreur : "Access denied for user 'root'@'localhost'"
- Vérifiez votre mot de passe MySQL dans `application.properties`
- Assurez-vous que MySQL est démarré

### Erreur : "Unknown database 'student_db'"
- Exécutez le script SQL pour créer la base de données
- Ou créez-la manuellement dans phpMyAdmin

### Erreur : "Communications link failure"
- Vérifiez que MySQL est en cours d'exécution
- Vérifiez le port (par défaut 3306)
- Vérifiez que le firewall n'est pas bloqué

### La table est vide
- Exécutez le script `init_database.sql` pour insérer les 1000 étudiants de test
- Ou utilisez l'API POST pour ajouter des étudiants manuellement

## Tests

Pour tester que tout fonctionne :

1. Accédez à `http://localhost:4200`
2. Vous devriez voir la liste des étudiants
3. Le premier chargement sera lent (MISS Varnish)
4. Les chargements suivants seront rapides (HIT Varnish)
5. Cliquez sur "Simuler Modification" pour invalider le cache

## Support

Pour toute question ou problème, consultez :
- Documentation Spring Boot : https://spring.io/projects/spring-boot
- Documentation Spring Data JPA : https://spring.io/projects/spring-data-jpa
- Documentation MySQL : https://dev.mysql.com/doc/
