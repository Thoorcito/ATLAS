# syntax=docker/dockerfile:1
# Contenedor atlas-frontend: HTML + CSS (Bootstrap 5.3 local) + JavaScript, servido por nginx.
# Imagen sin root (usuario 101) y con los parches del sistema operativo aplicados al construir.
FROM nginxinc/nginx-unprivileged:stable-alpine

USER root
RUN apk upgrade --no-cache
COPY nginx/default.conf /etc/nginx/conf.d/default.conf
COPY nginx/cabeceras-seguridad.conf /etc/nginx/snippets/cabeceras-seguridad.conf
COPY public/ /usr/share/nginx/html/
USER 101

EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=10s --retries=6 \
  CMD wget -qO- http://localhost:8080/index.html > /dev/null || exit 1
