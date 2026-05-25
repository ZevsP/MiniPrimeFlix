# MiniPrimeFlix

**Autor:** Sergei Markov

Una plataforma multimedia mini con arquitectura cliente-servidor desarrollada en Java. El proyecto utiliza TCP para la comunicacion de comandos y UDP para el streaming de video.

---

## Descripcion del Proyecto

MiniPrimeFlix es una aplicacion de consola que simula una plataforma de streaming de peliculas. Permite a los usuarios registrarse, iniciar sesion, explorar el catalogo de peliculas, buscar titulos, ver peliculas en streaming (simulado mediante UDP) y consultar su historial de visualizacion.

### Caracteristicas Principales

- Registro e inicio de sesion de usuarios
- Catalogo de peliculas con busqueda por titulo o genero
- Streaming de video simulado mediante UDP
- Historial de visualizacion
- Notificaciones por correo electronico (simuladas)
- Soporte para multiples clientes simultaneos (multihilo)

---

## Arquitectura

```
Cliente --------TCP (puerto 5000)--------> Servidor
  |                                          |
  |                                          |
UDP (puerto 5002)                    UDP (puerto 5001)
(Receptor de                            (Emisor de
 streaming)                             streaming)
```

### Protocolos Utilizados

| Funcion | Protocolo | Razon |
|---------|-----------|-------|
| Registro de usuario | TCP | Los datos del usuario no deben perderse |
| Inicio de sesion | TCP | La autenticacion requiere fiabilidad |
| Catalogo de peliculas | TCP | La lista debe ser completa y ordenada |
| Streaming (ver pelicula) | UDP | La velocidad es prioritaria |

---

## Estructura del Proyecto

```
MiniPrimeFlix/
|-- src/
|   |-- com/miniprimeflix/
|   |   |-- model/
|   |   |   |-- Movie.java          # Modelo de pelicula
|   |   |   |-- User.java           # Modelo de usuario
|   |   |-- service/
|   |   |   |-- UserService.java    # Gestion de usuarios
|   |   |   |-- MovieService.java   # Gestion de peliculas
|   |   |   |-- HistoryService.java # Historial de visualizacion
|   |   |   |-- EmailService.java   # Notificaciones por correo
|   |   |-- server/
|   |   |   |-- Server.java              # Servidor principal
|   |   |   |-- ClientHandler.java       # Manejador de clientes
|   |   |   |-- UdpStreamingService.java # Servicio de streaming
|   |   |-- client/
|   |   |   |-- Client.java       # Cliente principal
|   |   |   |-- UdpReceiver.java  # Receptor UDP
|-- data/
|   |-- users.txt                 # Base de datos de usuarios
|   |-- movies.txt                # Catalogo de peliculas
|   |-- history.txt               # Historial de visualizacion
|-- bin/                          # Archivos compilados
|-- README.md                     # Archivo de Descripcion
```

---

## Requisitos

- Java JDK 11 o superior

---

## Compilacion

```bash
# Navegar al directorio del proyecto
cd MiniPrimeFlix

# Compilar todas las clases
javac -d bin src/com/miniprimeflix/model/*.java \
           src/com/miniprimeflix/service/*.java \
           src/com/miniprimeflix/server/*.java \
           src/com/miniprimeflix/client/*.java
```

---

## Ejecucion

### 1. Iniciar el Servidor

En una terminal, ejecutar:

```bash
cd MiniPrimeFlix
java -cp bin com.miniprimeflix.server.Server
```

Deberia ver:

```
=========================================
     MiniPrimeFlix - Servidor
=========================================
[Servidor] Escuchando en el puerto TCP: 5000
[Servidor] Puerto UDP de streaming: 5001
[Servidor] Esperando conexiones de clientes...
-----------------------------------------
```

### 2. Iniciar el Cliente

En otra terminal, ejecutar:

```bash
cd MiniPrimeFlix
java -cp bin com.miniprimeflix.client.Client
```

### 3. Menu del Cliente

```
------------- MENU -------------
1. Registrarse
2. Iniciar sesion
3. Ver catalogo de peliculas
4. Buscar pelicula
5. Ver pelicula (streaming)
6. Ver historial
7. Salir
--------------------------------
```

---

## Comandos del Protocolo

Los comandos se envian del cliente al servidor en formato de texto plano:

| Comando | Formato | Descripcion |
|---------|---------|-------------|
| REGISTER | `REGISTER;usuario;correo;contrasena` | Crear una nueva cuenta |
| LOGIN | `LOGIN;usuario;contrasena` | Iniciar sesion |
| LIST_MOVIES | `LIST_MOVIES` | Obtener el catalogo completo |
| SEARCH_MOVIE | `SEARCH_MOVIE;busqueda` | Buscar peliculas |
| WATCH | `WATCH;usuario;idPelicula;puertoUDP` | Iniciar streaming |
| HISTORY | `HISTORY;usuario` | Ver historial |
| EXIT | `EXIT` | Desconectar |

---

## Funcionamiento del Streaming UDP

1. El cliente envia el comando `WATCH` por TCP con el puerto UDP donde escuchara
2. El servidor confirma e inicia el streaming en un hilo separado
3. El servidor envia paquetes UDP:
   - `META;titulo;duracion;totalChunks` - Metadatos de la pelicula
   - `CHUNK;numero;total;progreso` - Segmentos del video (20 en total)
   - `DONE;mensaje` - Senal de finalizacion
4. El cliente muestra una barra de progreso durante la reproduccion

---

## Catalogo de Peliculas

El proyecto incluye 10 peliculas de ejemplo:

| ID | Titulo | Genero | Duracion | Ano |
|----|--------|--------|----------|-----|
| 1 | El Padrino | Crimen | 175 min | 1972 |
| 2 | Inception | Ciencia Ficcion | 148 min | 2010 |
| 3 | El Caballero de la Noche | Accion | 152 min | 2008 |
| 4 | Pulp Fiction | Crimen | 154 min | 1994 |
| 5 | Forrest Gump | Drama | 142 min | 1994 |
| 6 | Matrix | Ciencia Ficcion | 136 min | 1999 |
| 7 | Titanic | Romance | 194 min | 1997 |
| 8 | Gladiador | Accion | 155 min | 2000 |
| 9 | Parasitos | Drama | 132 min | 2019 |
| 10 | Interstellar | Ciencia Ficcion | 169 min | 2014 |

---

## Detalles Técnicos

### Multihilo
- Cada cliente se atiende en un hilo separado (`ClientHandler`)
- El streaming UDP se ejecuta en un hilo independiente
- El receptor UDP del cliente tambien funciona en un hilo separado

### Persistencia
- Los usuarios se almacenan en `data/users.txt`
- El catalogo de peliculas se carga desde `data/movies.txt`
- El historial de visualizacion se guarda en `data/history.txt`

### Sincronizacion
- Los servicios utilizan `synchronized` para garantizar la seguridad en entornos multihilo
- Las operaciones de escritura en archivos estan protegidas

---

## Solucion de Problemas

### "Connection refused"
- Asegurese de que el servidor este ejecutandose primero
- Verifique que el puerto 5000 no este ocupado
- Compruebe que el host sea correcto: `localhost` o `127.0.0.1`

### "Port already in use"
```bash
# Linux/Mac
lsof -i :5000
kill -9 <PID>

# Windows
netstat -ano | findstr 5000
taskkill /PID <PID> /F
```

---

## Licencia

Proyecto educativo para aprender programacion en red con Java.

**Autor:** Sergei Markov DAM
