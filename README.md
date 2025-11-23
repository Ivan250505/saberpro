# Sistema de Gestión y Seguimiento de Exámenes SABER PRO - UTS

## Descripción del Proyecto

Sistema web desarrollado con Spring Boot para gestionar y consultar los resultados de las Pruebas SABER PRO y aplicar automáticamente los incentivos del **Acuerdo No. 01-009** a los estudiantes de las Unidades Tecnológicas de Santander (UTS).

## Tecnologías Utilizadas

- **Backend:** Spring Boot 3.5.7
- **Base de Datos:** MySQL 8.0
- **Frontend:** Thymeleaf + Bootstrap 5
- **ORM:** JPA/Hibernate
- **Java:** 21
- **Maven:** Gestión de dependencias

## Requisitos Previos

1. **JDK 21** instalado
2. **MySQL 8.0** instalado y corriendo
3. **Maven** (incluido con Spring Boot)
4. **IDE** (recomendado: IntelliJ IDEA, Eclipse o VS Code)

## Instalación y Configuración

### 1. Configurar la Base de Datos

#### Opción A: Usar el script SQL completo (RECOMENDADO)

```bash
# 1. Abrir MySQL Workbench o la consola de MySQL
mysql -u root -p

# 2. Copiar y pegar TODO el contenido del archivo sql.txt
# El script creará:
#    - La base de datos 'saber_pro_uts'
#    - Todas las tablas
#    - Datos iniciales (admin, configuración, usuarios de prueba)
```

#### Opción B: Dejar que Hibernate cree las tablas automáticamente

El proyecto está configurado con `spring.jpa.hibernate.ddl-auto=update`, por lo que Hibernate creará las tablas automáticamente al iniciar la aplicación. Sin embargo, **NO** creará los datos iniciales.

### 2. Configurar application.properties

Editar el archivo `src/main/resources/application.properties`:

```properties
# Configurar usuario y contraseña de MySQL
spring.datasource.username=root
spring.datasource.password=TU_PASSWORD_AQUI

# Si tu MySQL está en otro puerto, cambiar 3306
spring.datasource.url=jdbc:mysql://localhost:3306/saber_pro_uts?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=America/Bogota
```

### 3. Compilar y Ejecutar el Proyecto

#### Usando Maven (Consola)

```bash
# Compilar el proyecto
mvn clean install

# Ejecutar la aplicación
mvn spring-boot:run
```

#### Usando IDE

1. Importar el proyecto como **Maven Project**
2. Ejecutar la clase principal: `SgsEspApplication.java`

### 4. Acceder a la Aplicación

Una vez iniciada la aplicación, abrir el navegador en:

```
http://localhost:8080
```

## Usuarios de Prueba

El sistema viene con usuarios pre-configurados para pruebas:

### Administrador
- **Correo:** `admin@uts.edu.co`
- **Contraseña:** `admin123`

### Coordinador
- **Correo:** `coordinador1@uts.edu.co`
- **Contraseña:** `12345678`

### Estudiantes (5 estudiantes de prueba)

**Estudiante 1** (Puntaje Superior - 255 pts)
- **Correo:** `juan.perez@correo.uts.edu.co`
- **Contraseña:** `1098765432`
- **Beneficios:** Nota 5.0 + Beca 100%

**Estudiante 2** (Puntaje Intermedio - 225 pts)
- **Correo:** `maria.garcia@correo.uts.edu.co`
- **Contraseña:** `1098765433`
- **Beneficios:** Nota 4.7 + Beca 50%

**Estudiante 3** (Puntaje Básico - 195 pts)
- **Correo:** `carlos.rodriguez@correo.uts.edu.co`
- **Contraseña:** `1098765434`
- **Beneficios:** Nota 4.5 + Sin Beca

**Estudiante 4** (Puntaje Insuficiente - 75 pts)
- **Correo:** `ana.martinez@correo.uts.edu.co`
- **Contraseña:** `1098765435`
- **Estado:** NO puede graduarse (< 80 puntos)

**Estudiante 5** (Puntaje Medio - 150 pts)
- **Correo:** `luis.lopez@correo.uts.edu.co`
- **Contraseña:** `1098765436`
- **Beneficios:** Sin incentivos pero SÍ puede graduarse

## Funcionalidades por Rol

### Administrador
- ✅ Crear/editar cuentas de Coordinadores
- ✅ Configurar rangos de puntaje y beneficios (Acuerdo 01-009)
- ✅ Administrar parámetros del sistema

### Coordinador
- ✅ **CRUD de Estudiantes:** Crear, leer, actualizar y eliminar estudiantes
- ✅ **CRUD de Resultados:** Cargar resultados SABER PRO (individuales o masivos)
- ✅ **Informes Generales:** Estadísticas y resúmenes de todos los estudiantes
- ✅ **Informes por Estudiante:** Detalle completo de cada estudiante
- ✅ **Informe de Beneficios:** Listado de estudiantes con incentivos

### Estudiante
- ✅ **Consultar Resultados Individuales:** Ver puntajes por competencia
- ✅ **Consultar Beneficios:** Ver exoneración y beca asignada
- ✅ **Estado de Graduación:** Verificar si cumple requisitos mínimos

## Reglas de Negocio (Acuerdo No. 01-009)

### Incentivos según Puntaje Global

| Puntaje Global | Exoneración Seminario IV | Beca Derechos de Grado |
|----------------|--------------------------|------------------------|
| 180 - 210 pts  | Nota 4.5                 | 0%                     |
| 211 - 240 pts  | Nota 4.7                 | 50%                    |
| > 241 pts      | Nota 5.0                 | 100%                   |

### Requisito Mínimo de Graduación

⚠️ **IMPORTANTE:** Los estudiantes con puntaje **inferior a 80 puntos NO pueden graduarse**.

### Cálculo Automático

Los incentivos se calculan **automáticamente** cuando:
1. El coordinador carga un resultado nuevo
2. El coordinador actualiza un resultado existente

El sistema usa el **Service Layer** (`IncentivoService`) para aplicar la lógica de negocio.

## Estructura del Proyecto

```
sgsESP/
├── src/
│   ├── main/
│   │   ├── java/com/sgsESP/app/
│   │   │   ├── model/              # Entidades JPA
│   │   │   │   ├── Usuario.java
│   │   │   │   ├── Estudiante.java
│   │   │   │   ├── ResultadoSaberPro.java
│   │   │   │   ├── IncentivoUTS.java
│   │   │   │   └── ConfiguracionIncentivo.java
│   │   │   ├── repository/         # Interfaces JPA Repository
│   │   │   ├── service/            # Lógica de negocio
│   │   │   │   ├── AutenticacionService.java
│   │   │   │   ├── EstudianteService.java
│   │   │   │   ├── ResultadoSaberProService.java
│   │   │   │   ├── IncentivoService.java
│   │   │   │   └── ConfiguracionIncentivoService.java
│   │   │   ├── controller/         # Controladores MVC
│   │   │   │   ├── LoginController.java
│   │   │   │   ├── AdminController.java
│   │   │   │   ├── CoordinadorController.java
│   │   │   │   └── EstudianteController.java
│   │   │   └── SgsEspApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── templates/          # Vistas Thymeleaf
│   │           ├── login.html
│   │           ├── admin/
│   │           ├── coordinador/
│   │           └── estudiante/
│   └── test/
├── sql.txt                         # Script SQL completo
├── pom.xml                         # Dependencias Maven
└── README.md                       # Este archivo
```

## Base de Datos

### Tablas Principales

1. **usuario** - Credenciales de acceso (Admin, Coordinador, Estudiante)
2. **estudiante** - Información personal de estudiantes
3. **resultado_saber_pro** - Puntajes y niveles de todas las competencias
4. **incentivo_uts** - Beneficios calculados automáticamente
5. **configuracion_incentivo** - Parámetros de incentivos (Acuerdo 01-009)

### Vistas SQL

- **vista_estudiantes_completo** - Información completa de estudiantes con resultados e incentivos
- **vista_estadisticas_generales** - Estadísticas agregadas del sistema
- **vista_estudiantes_beneficios** - Listado de estudiantes con beneficios

### Procedimientos Almacenados

- **sp_calcular_incentivo** - Calcula incentivos según puntaje (también usado por triggers)

### Triggers

- **trg_calcular_incentivo_insert** - Calcula incentivos al insertar resultados
- **trg_calcular_incentivo_update** - Recalcula incentivos al actualizar resultados

## Flujo de Trabajo Típico

### 1. Pre-Registro (Fase Inicial)

1. El **Coordinador** ingresa al sistema
2. Crea nuevos estudiantes (individual o carga masiva)
3. Sistema crea automáticamente usuarios para cada estudiante

### 2. Carga de Resultados (Post-Aplicación)

1. El **Coordinador** carga los resultados SABER PRO
2. Sistema guarda los puntajes en `resultado_saber_pro`
3. Sistema **calcula automáticamente** los incentivos
4. Sistema guarda los beneficios en `incentivo_uts`

### 3. Consulta de Estudiantes

1. El **Estudiante** ingresa con su correo y documento
2. Consulta sus puntajes por competencia
3. Consulta sus beneficios asignados
4. Verifica si puede graduarse

### 4. Generación de Informes

1. El **Coordinador** genera informes generales
2. Consulta beneficios por estudiante
3. Exporta estadísticas del sistema

## Solución de Problemas

### Error de Conexión a MySQL

```
Error: Communications link failure
Solución: Verificar que MySQL está corriendo y las credenciales son correctas
```

### Puerto 8080 en uso

```bash
# Cambiar puerto en application.properties
server.port=8081
```

### Error al cargar datos iniciales

Si usas Hibernate para crear las tablas, debes insertar manualmente el usuario admin:

```sql
INSERT INTO usuario (correo_electronico, password, rol, activo)
VALUES ('admin@uts.edu.co', 'admin123', 'ADMIN', TRUE);
```

## Desarrollador

**Proyecto Parcial - Sistema de Información**
- **Institución:** Unidades Tecnológicas de Santander (UTS)
- **Asignatura:** Programación Java / Sistemas de Información
- **Framework:** Spring Boot 3.5.7
- **Año:** 2025

## Licencia

Este proyecto es de uso académico para el parcial de Sistemas de Información de la UTS.

---

## Contacto y Soporte

Para cualquier duda o problema:
1. Revisar este README
2. Verificar los archivos `prom.txt` y `hi.txt` para detalles adicionales
3. Consultar con el profesor del curso

---

**¡Listo para usar! 🚀**
