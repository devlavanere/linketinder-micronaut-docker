# Estágio 1: Build TypeScript + Vite (Node 24 glibc para suporte ao Rolldown)
FROM node:24-slim AS builder
WORKDIR /app

COPY package.json ./
RUN npm install

COPY . .
RUN npm run build

# Estágio 2: Servidor estático Nginx
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist /usr/share/nginx/html

EXPOSE 80
