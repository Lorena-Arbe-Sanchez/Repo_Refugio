# 🐾 Refugio Huellas Felices

Aplicación de gestión de un refugio de animales desarrollada en Java, con MongoDB como sistema de almacenamiento y
JavaFX como interfaz gráfica.

## Documentación y manual de usuario

La aplicación dispone de un manual de usuario con explicaciones detalladas, instrucciones de uso, capturas de pantalla y
enlaces de apoyo.

Puedes consultarlo aquí:

📖 [Manual de usuario – Refugio Huellas Felices](https://docs.google.com/document/d/1JoxFKS42o_OjMPziltVG6c0jtBKs5WoRDkAGepk-8Vk/edit?usp=sharing)

## 1. Requisitos previos

Para ejecutar el proyecto es necesario disponer de:

- **Windows** con PowerShell.
- **Java JDK 20 o superior**.
- **MongoDB Server** instalado y funcionando.
- Conexión local a MongoDB mediante `mongodb://localhost:27017`.

**No es necesario tener instalado IntelliJ IDEA ni Maven**, ya que el proyecto incluye Maven Wrapper y permite gestionar
las dependencias automáticamente.

Tampoco es necesario crear previamente la base de datos ni las colecciones en MongoDB.

## 2. Puesta en marcha automática

El proyecto incluye el script `iniciar.ps1`, que automatiza la preparación y el arranque de la aplicación.

El script realiza las siguientes operaciones:

1. Comprueba que Java está instalado y que su versión es compatible.
2. Localiza Maven mediante Maven Wrapper o mediante otras instalaciones disponibles.
3. Comprueba que MongoDB está funcionando e intenta iniciar su servicio si está detenido.
4. Inicializa la base de datos `bd_refugio`.
5. Crea las colecciones y los índices necesarios.
6. Inserta los datos iniciales definidos en el proyecto.
7. Arranca la aplicación con su interfaz gráfica JavaFX.

### 3. Cómo ejecutar el proyecto

1. Clonar el repositorio en el ordenador.
2. Instalar y arrancar MongoDB Server.
3. Abrir PowerShell en la carpeta raíz del proyecto.
4. Ejecutar los siguientes comandos:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
.\iniciar.ps1
```

5. Si PowerShell solicita confirmación para cambiar la directiva de ejecución, escribir `S` y pulsar Enter.
6. Esperar a que finalice la inicialización y se abra la aplicación.

### 4. Inicialización de MongoDB

**No es necesario crear manualmente la base de datos ni las colecciones.**

Únicamente es necesario tener MongoDB instalado y funcionando, con acceso local a través del puerto `27017`.

Durante la primera ejecución, el proyecto crea automáticamente:

- Base de datos: `bd_refugio`.
- Colecciones: `animales`, `adoptantes`, `adopciones` y `refugio`.
- Índices necesarios para las consultas.

También inserta los datos de prueba definidos en la clase `InsertarDatosIniciales`:

| Colección  | Documentos iniciales |
|------------|---------------------:|
| refugio    |                    1 |
| animales   |                   15 |
| adoptantes |                   10 |
| adopciones |                   10 |

**Importante:** los datos iniciales solo se insertan cuando todas las colecciones están vacías. Si alguna ya contiene
documentos, el proceso no vuelve a insertar los datos para evitar duplicados o inconsistencias.

## 5. Estructura del proyecto

```text
Proyecto/
├── .mvn/                  # Configuración de Maven Wrapper
├── mvnw
├── mvnw.cmd
├── pom.xml                # Dependencias y configuración Maven
├── iniciar.ps1            # Script de despliegue
└── src/
    ├── main/
    │   ├── java/
    │   │   └── org/egibide/
    │   │       ├── gui/       # Interfaz gráfica y controladores
    │   │       ├── models/    # Modelos
    │   │       ├── dao/       # Acceso a datos
    │   │       ├── services/  # Lógica de negocio
    │   │       └── utils/     # Conexión y utilidades
    │   └── resources/
    │       └── gui/           # FXML y estilos CSS
    └── test/
        └── java/              # Pruebas unitarias
```

## 6. Tecnologías utilizadas

- Java 20.
- JavaFX 20.
- MongoDB.
- MongoDB Java Driver.
- Maven y Maven Wrapper.
- JUnit 5.