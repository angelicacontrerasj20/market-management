Query-runner Docker

Descripción:
Esta imagen sirve como cliente ligero para ejecutar scripts SQL contra una base de datos Postgres o MySQL. Se usa montando un directorio con scripts y pasando variables de entorno con credenciales.

Archivos:
- Dockerfile: construye la imagen con psql y mysql clientes.
- entrypoint.sh: ejecuta el script montado.
- secrets.env.example: plantilla para tus credenciales (no comites credenciales reales).
- docker-compose.yml: ejemplo que levanta Postgres y ejecuta el runner.

Ejemplos (Windows cmd.exe):

1) Preparar archivos
- Copia la plantilla y edita tus credenciales (no comites `secrets.env`):

  copy secrets.env.example secrets.env
  rem edit secrets.env con tu editor y reemplaza PGPASSWORD

- Crea un directorio `scripts` y un archivo `queries.sql` con las consultas a ejecutar.

2) Construir la imagen (desde la carpeta query-runner)

```bat
cd src\main\docker\query-runner
docker build -t query-runner .
```

3) Ejecutar usando `docker-compose` (levanta Postgres y ejecuta runner)

```bat
cd src\main\docker\query-runner
rem Asegúrate de haber copiado y editado secrets.env
docker-compose up --build
```

El servicio `runner` esperará a que `db` esté listo (healthcheck) y ejecutará `/scripts/queries.sql` montado desde tu carpeta local.

4) Ejecutar manualmente con `docker run` y `--env-file`

```bat
cd src\main\docker\query-runner
rem Asegúrate de haber copiado y editado secrets.env
docker run --rm -v "%cd%/scripts:/scripts" --network mynetwork --env-file "%cd%/secrets.env" query-runner /scripts/queries.sql
```

Notas:
- No incluyas credenciales en el repo; usa `secrets.env` local y añádelo a `.gitignore`.
- Si tu DB está en Windows host, usa `host.docker.internal` en lugar de `postgres`.
- Para entornos productivos, usa Docker secrets o un secret manager.
