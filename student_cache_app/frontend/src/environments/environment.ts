export const environment = {
  production: false,
  // Configuration pour le développement local
  // Utilisez apiUrl pour pointer vers le backend Spring Boot directement
  apiUrl: 'http://192.168.56.1:8080', // Adresse IP de l'hôte pour le test direct
  
  // Pour tester avec Varnish, changez vers :
  // apiUrl: 'http://localhost:6081',
  // ou
  // apiUrl: 'http://localhost:80',
};
