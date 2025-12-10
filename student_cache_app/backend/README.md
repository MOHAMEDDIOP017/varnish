# Backend Spring Boot (Demo Cache Varnish)

Ce projet Spring Boot simule un service de gestion d'étudiants avec une latence artificielle de 500ms sur l'endpoint de récupération des données (`/api/etudiants`) pour mieux démontrer l'efficacité du cache Varnish.

## Configuration du Cache

L'endpoint `/api/etudiants` est configuré pour le cache via l'en-tête HTTP `Cache-Control`:
```java
CacheControl cacheControl = CacheControl.maxAge(180, TimeUnit.SECONDS).cachePublic();
return ResponseEntity.ok()
        .cacheControl(cacheControl)
        // ...
```
Ceci indique à Varnish de mettre en cache la réponse pendant 180 secondes (3 minutes).

## Lancement

Pour lancer le backend, vous devez avoir Java 17+ et Maven installés.

1.  **Compiler le projet :**
    ```bash
    ./mvnw clean package
    ```
2.  **Lancer l'application :**
    ```bash
    java -jar target/demo-0.0.1-SNAPSHOT.jar
    ```
L'application écoutera sur le port `8080` (configuré dans `application.properties`).

## Fichiers Clés

-   `EtudiantController.java`: Définit l'endpoint `/api/etudiants` avec l'en-tête `Cache-Control`.
-   `EtudiantService.java`: Contient la logique métier et la simulation de latence (`Thread.sleep(500)`).
-   `application.properties`: Définit le port du serveur.
-   `pom.xml`: Liste les dépendances Spring Boot.
