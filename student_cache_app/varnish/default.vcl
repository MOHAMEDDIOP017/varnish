vcl 4.1;

backend default {
    .host = "192.168.56.1"; // Adresse IP de l'hôte pour joindre Spring Boot depuis Docker
    .port = "8080";
}

// ACL pour autoriser les requêtes de purge (BAN) uniquement depuis le réseau local
acl purge {
    "localhost";
    "1192.168.56.1";
    "172.17.0.0"/16; // Plage par défaut de Docker (pour le cas où on utiliserait Docker)
}

sub vcl_recv {
    // 1. Gestion des requêtes de purge (BAN)
    if (req.method == "BAN") {
        // Vérifie si l'IP du client est autorisée à purger
        if (!client.ip ~ purge) {
            return(synth(405, "Not allowed."));
        }

        // Purge le cache pour l'URL spécifiée
        ban("req.url == " + req.url);

        // Réponse immédiate
        return(synth(200, "Ban added."));
    }

    // 2. Gestion des requêtes GET pour le cache
    if (req.method == "GET" || req.method == "HEAD") {
        // Mise en cache des requêtes paginées d'étudiants
        if (req.url ~ "^/api/etudiants") {
            // Retirer les cookies pour s'assurer que le cache est partagé
            unset req.http.Cookie;

            return(hash); // Passe à vcl_hash
        }
    }

    // Ne pas mettre en cache les autres méthodes (POST, PUT, DELETE, etc.)
    return(pass);
}

sub vcl_backend_response {
    // Si le backend (Spring Boot) a défini un Cache-Control, on le respecte.
    // Spring Boot définit max-age=180s (3 minutes) pour /api/etudiants.
    if (beresp.ttl > 0s && beresp.http.Cache-Control ~ "max-age") {
        return(deliver);
    }

    // Si le backend n'a pas défini de TTL, on peut en forcer un pour les étudiants
    // On utilise bereq.url pour connaître l'URL de la requête originale
    if (bereq.url ~ "^/api/etudiants") {
        // TTL forcé de 3 minutes (180 secondes) si le backend l'a oublié
        set beresp.ttl = 180s;
        // Grace period: permet de servir une version expirée pendant 60s pendant la revalidation
        set beresp.grace = 60s;
        return(deliver);
    }

    // Ne pas mettre en cache par défaut si le backend ne le demande pas
    return(deliver);
}

sub vcl_deliver {
    // Ajout d'un en-tête pour indiquer si la réponse vient du cache (HIT) ou du backend (MISS)
    if (obj.hits > 0) {
        set resp.http.X-Cache = "HIT from Varnish";
    } else {
        set resp.http.X-Cache = "MISS from Varnish";
    }

    // Supprimer les en-têtes internes de Varnish avant de livrer au client
    unset resp.http.Via;
    unset resp.http.X-Varnish;

    return(deliver);
}