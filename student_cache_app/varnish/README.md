# Configuration Varnish

Ce répertoire contient les fichiers nécessaires pour configurer Varnish comme proxy inverse et couche de cache pour le backend Spring Boot.

## Fichiers Clés

-   `default.vcl`: Le fichier de configuration Varnish (VCL - Varnish Configuration Language).
-   `Dockerfile`: Un Dockerfile pour construire une image Varnish avec la configuration `default.vcl`.

## Logique de Cache dans `default.vcl`

1.  **Backend** : Le backend Spring Boot est défini pour écouter sur le port `8080`.
    ```vcl
    backend default {
        .host = "127.0.0.1"; // L'adresse où Spring Boot est lancé
        .port = "8080";
    }
    ```
2.  **Mise en Cache** : L'endpoint `/api/etudiants` est mis en cache.
    -   Varnish retire les cookies de la requête entrante (`unset req.http.Cookie;`) pour permettre un cache partagé.
    -   Il respecte l'en-tête `Cache-Control: max-age=180` envoyé par le backend Spring Boot.
3.  **Indicateur de Cache** : L'en-tête `X-Cache` est ajouté à la réponse pour indiquer si c'est un `HIT` ou un `MISS`.
    ```vcl
    if (obj.hits > 0) {
        set resp.http.X-Cache = "HIT from Varnish";
    } else {
        set resp.http.X-Cache = "MISS from Varnish";
    }
    ```

## Lancement (avec Docker)

La manière la plus simple de lancer Varnish est d'utiliser Docker.

1.  **Construire l'image Docker :**
    ```bash
    docker build -t varnish-cache-demo .
    ```
2.  **Lancer le conteneur :**
    ```bash
    # Assurez-vous que le backend Spring Boot est déjà lancé sur le port 8080
    docker run -d --name varnish-demo -p 80:80 -p 6082:6082 --link springboot-backend:backend varnish-cache-demo
    ```
    *Note :* Si vous lancez Varnish et Spring Boot sur la même machine sans Docker, vous pouvez simplement lancer Varnish avec la commande appropriée (ex: `varnishd -a :80 -T :6082 -f /etc/varnish/default.vcl`).
