# DOCUMENTACIÓN DEL SISTEMA - System Leveling

## 1. Visión General
**System Leveling** es una aplicación de fitness gamificada para Android, inspirada en la estética y narrativa de los RPG coreanos (estilo Solo Leveling). La aplicación transforma el ejercicio físico real en una experiencia de "Subida de Nivel", donde cada acción del usuario mejora sus estadísticas virtuales y su rango en el Sistema.

## 2. Arquitectura del Proyecto
El proyecto está desarrollado en **Java Nativo** para Android, utilizando un patrón de arquitectura modular para separar la lógica de negocio, los datos y la interfaz de usuario.

### Estructura de Paquetes
- `com.example.system_leveling`: Actividades principales y controladores de flujo.
- `com.example.system_leveling.data`: Modelos de datos y POJOs.
- `com.example.system_leveling.fragments`: Fragmentos para la navegación principal por tabs.
- `com.example.system_leveling.logic`: Motor de reglas y cálculos del sistema.
- `com.example.system_leveling.network`: Gestión de comunicación con Supabase y persistencia local.

## 3. Clases Principales y Funciones

### Lógica Core
- **LevelingEngine.java**: 
  - Contiene la fórmula exponencial: `EXP = 100 * (1.15 ^ (Level-1))`.
  - Gestiona la subida de nivel, incremento de atributos y asignación de rangos.
- **PlayerStats.java**: 
  - Modelo de datos que almacena: Nivel, EXP, Rango, Fuerza, Agilidad, Inteligencia, Sentido y Vitalidad.

### Gestión de Datos
- **SupabaseManager.java**: 
  - Comunicación REST con Supabase utilizando **OkHttp** y **Gson**.
  - Funciones: `signup`, `login`, `createProfile`, `loadPlayerStats`, `savePlayerStats`.
- **UserManager.java**: 
  - Persistencia local mediante **SharedPreferences**.
  - Gestiona la sesión del usuario (ID, Email) y el estado del onboarding.

## 4. Flujo de Navegación (The Hunter's Journey)
1. **SplashScreenActivity**: Punto de entrada que verifica el estado del usuario (logueado, onboarding completo).
2. **TermsActivity**: Aceptación obligatoria de los términos del Sistema.
3. **LoginActivity / RegisterActivity**: Autenticación segura con Supabase.
4. **WelcomeActivity**: Introducción narrativa a la aplicación.
5. **LevelSelectionActivity**: Selección del punto de partida (Rango E, C o A).
6. **InitialTestActivity**: Evaluación física mediante ejercicios calisténicos.
7. **PostTestQuestionnaireActivity**: Recopilación de feedback sobre el desempeño.
8. **RankRevealActivity**: Animación épica de revelación del rango inicial.
9. **MainActivity**: Contenedor principal con `BottomNavigationView`.

## 5. Fragmentos del Dashboard
- **DashboardFragment**: Muestra el nivel actual, barra de progreso de EXP y el grid de atributos (Stats). Incluye el botón de entrenamiento.
- **LessonsFragment**: Lista de misiones diarias (Daily Quests) y entrenamientos disponibles.
- **ProgressFragment**: Historial de eventos y evolución del Hunter.
- **ProfileFragment**: Información del usuario, gestión de cuenta y cierre de sesión.

## 6. APIs e Integraciones
- **Supabase Auth**: Gestión de usuarios y sesiones.
- **Supabase Postgrest (REST API)**: Almacenamiento y sincronización de perfiles de usuario en tiempo real.
- **Material Design 3**: Componentes visuales modernos y estilizados.

## 7. Estilo Visual
- **Colores**: Negro Carbón (#050505), Azul Neón (#00D1FF), Cian Eléctrico (#6EFFF0).
- **Animaciones**: Glow de subida de nivel, transiciones suaves y efectos de escalado.

---
*Documentación generada automáticamente por el Asistente de Desarrollo.*
