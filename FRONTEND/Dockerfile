# syntax=docker/dockerfile:1
# Contenedor atlas-frontend: HTML + CSS (Bootstrap 5.3 local) + JavaScript, servido por nginx.
#
# Base: imagen oficial nginx 1.30.8. Trivy reportó en nginx 1.30.6 (base nginx-unprivileged) 4 CVE
# CRITICAL y 2 HIGH (CVE-2026-113425, -121810, -123007, -123633, -118899, -123634), corregidos desde
# 1.30.7. La imagen nginx-unprivileged aún no publica 1.30.7+, por eso se usa la oficial y se replica
# aquí su configuración sin root: sin directiva user, PID y temporales en /tmp, usuario 101.
FROM nginx:1.30.8-alpine

RUN apk upgrade --no-cache \
    && sed -i '/^user /d' /etc/nginx/nginx.conf \
    && sed -i 's,^pid .*,pid /tmp/nginx.pid;,' /etc/nginx/nginx.conf \
    && sed -i "/^http {/a \    proxy_temp_path /tmp/proxy_temp;\n    client_body_temp_path /tmp/client_temp;\n    fastcgi_temp_path /tmp/fastcgi_temp;\n    uwsgi_temp_path /tmp/uwsgi_temp;\n    scgi_temp_path /tmp/scgi_temp;\n" /etc/nginx/nginx.conf \
    && chown -R 101:0 /var/cache/nginx /etc/nginx \
    && chmod -R g+w /var/cache/nginx /etc/nginx

COPY nginx/default.conf /etc/nginx/conf.d/default.conf
COPY nginx/cabeceras-seguridad.conf /etc/nginx/snippets/cabeceras-seguridad.conf
COPY public/ /usr/share/nginx/html/
USER 101

EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=10s --retries=6 \
  CMD wget -qO- http://127.0.0.1:8080/index.html > /dev/null || exit 1
