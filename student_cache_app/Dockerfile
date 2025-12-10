# Étape 1: Build de l'application Angular
FROM node:20-alpine as builder
WORKDIR /app
COPY student-app/package.json student-app/package-lock.json ./
RUN npm install
COPY student-app .
RUN npm run build --configuration production

# Étape 2: Serveur Nginx pour servir l'application
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist/student-app /usr/share/nginx/html

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
