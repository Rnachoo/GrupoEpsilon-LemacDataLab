# *Lemac DataLab - Portal de Autorregistro*

## Integrantes (Grupo Epsilon)
* Facundo Benitez
* Ignacio Paredes
* Ariel Rojo

# **PROBLEMATICA**
En el ámbito del acompañamiento clínico y psicológico, el autorregistro diario es una herramienta fundamental para medir el progreso. Sin embargo, los usuarios actuales se enfrentan a dos grandes barreras: la fragmentación de la información (al usar distintas herramientas o formatos para diferentes terapias) y el temor a la vulneración de su privacidad al registrar datos altamente sensibles, como crisis emocionales, uso de habilidades de tolerancia al malestar o manejo de adicciones. Esta falta de unificación y privacidad provoca abandono en el seguimiento, pérdida de información valiosa y dificultad para que la persona visualice su propio avance a lo largo del tiempo.

# OBJETIVO GENERAL
Desarrollar una aplicación móvil unificada, intuitiva y segura que permita a los usuarios realizar un autorregistro estructurado a través de cuatro módulos principales: Neurodesarrollo (rutinas y autorregulación), Diario DBT (habilidades y emociones), Estado de Ánimo (escala de intensidad y contexto detonante) y Adicciones (impulsos y metas). 

La solución se fundamenta estrictamente en la "privacidad desde el diseño", utilizando identificadores sintéticos (ej. AX-7B99) en lugar de datos personales reales y garantizando que la información médica y psicológica resida exclusivamente en una persistencia local segura dentro del dispositivo. De esta forma, se busca fomentar la adherencia al registro, empoderando al usuario en su proceso de monitoreo personal.

## Tecnologías
* **Entorno y Lenguaje:** Android Studio utilizando Kotlin.
* **Interfaz de Usuario (UI):** Jetpack Compose para la creación de vistas mediante un paradigma declarativo.
* **Arquitectura:** Patrón MVVM (Model-View-ViewModel) para separar la lógica de negocio, la validación de formularios y la gestión de estados de la interfaz gráfica.
* **Persistencia de Datos:** Room Database para el almacenamiento local estructurado en el dispositivo del usuario.
* **Navegación y Flujo:** Jetpack Navigation Compose para el enrutamiento y paso de parámetros entre pantallas.
* **Control de Versiones:** Git y GitHub para la integración continua y el trabajo colaborativo.

## Estructura del proyecto

```text
app/src/main/java/com/example/lemacdatalab/
├── data/               # Base de datos Room, migraciones y sesión de usuario
│   ├── dao/            # Consultas SQL de acceso a datos con Room
│   ├── remote/         # Cliente Retrofit, DTOs, mapeo, resolución de conflictos y backend simulado
│   ├── repository/     # Repositorios que coordinan la fuente local y remota
│   └── seguridad/      # Almacenamiento seguro de claves y cifrado SQLCipher
├── domain/             # Reglas de negocio puras, validaciones, catálogos, racha, carta de ánimo, exportación CSV y modelos de dominio
├── model/              # Entidades Room (@Entity) persistidas en la base de datos local
├── native/             # Integraciones nativas de Android (notificaciones, recordatorios, vibración, compartir CSV y llamada de emergencia)
├── navigation/         # Grafo de navegación Jetpack Navigation Compose
├── ui/
│   ├── components/     # Componentes Compose reutilizables entre pantallas
│   ├── screens/        # Pantallas de la aplicación en Jetpack Compose
│   └── theme/          # Paleta de colores, tipografía y tema Material 3
├── viewmodel/          # ViewModels y estados de interfaz (UiState / EstadoUi)
├── LemacApp.kt         # Clase Application para inicialización global de la app
└── MainActivity.kt     # Actividad principal y punto de entrada de la interfaz Compose
```

Las pruebas unitarias en `app/src/test/java/com/example/lemacdatalab/` espejan la estructura de paquetes de producción (`data/remote`, `data/repository`, `domain` y `viewmodel`), mientras que `app/src/androidTest/java/com/example/lemacdatalab/` agrupa las pruebas instrumentadas de persistencia y seguridad.
