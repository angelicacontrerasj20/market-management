# Imagen mínima con clientes PostgreSQL y MySQL
FROM debian:bookworm-slim
ENV DEBIAN_FRONTEND=noninteractive

# Instala clientes para Postgres y MySQL y bash
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
       ca-certificates \
       postgresql-client \
       default-mysql-client \
       bash \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /scripts

# Copia el entrypoint que ejecuta el script montado
COPY entrypoint.sh /usr/local/bin/entrypoint.sh
RUN chmod +x /usr/local/bin/entrypoint.sh

# Directorio donde se montan los scripts
VOLUME ["/scripts"]

ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
CMD ["/scripts/queries.sql"]

