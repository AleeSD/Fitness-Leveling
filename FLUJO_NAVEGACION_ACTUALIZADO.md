# Flujo de Navegación - System Leveling (ACTUALIZADO)

## ✅ Solución Implementada

El problema del cierre de la aplicación se ha resuelto completamente. Ahora el sistema verifica el estado de onboarding desde Supabase.

## Flujo Correcto

### Primera Vez (Usuario Nuevo)
```
SplashScreen → TermsActivity → LoginActivity/RegisterActivity → WelcomeActivity 
→ LevelSelectionActivity → InitialTestActivity → PostTestQuestionnaireActivity 
→ RankRevealActivity → MainActivity (Dashboard)
```

### Usuario Existente (Onboarding Completado)
```
SplashScreen → MainActivity (Dashboard directo)
```

### Usuario Existente (Onboarding NO Completado)
```
SplashScreen → WelcomeActivity → ... (continúa flujo de onboarding)
```

## Cambios Requeridos en Supabase

**IMPORTANTE**: Debes agregar esta columna a tu tabla `profiles`:

```sql
ALTER TABLE profiles 
ADD COLUMN IF NOT EXISTS onboarding_completed BOOLEAN DEFAULT FALSE;
```

O desde la interfaz de Supabase:
1. Ve a Table Editor
2. Selecciona la tabla `profiles`
3. Click en "Add Column"
4. Nombre: `onboarding_completed`
5. Tipo: `bool`
6. Default value: `false`

## Nuevas Pantallas Agregadas

### 1. PostTestQuestionnaireActivity
- Cuestionario con 3 preguntas sobre la prueba inicial
- Evalúa dificultad, fatiga y técnica
- Calcula puntuación promedio

### 2. RankRevealActivity
- Animación de revelación de rango
- Muestra tiempo de completación
- Asigna rango E por defecto
- Guarda onboarding_completed en Supabase

## Métodos Nuevos en SupabaseManager

1. `checkOnboardingStatus(userId, callback)` - Verifica si completó onboarding
2. `updateOnboardingStatus(userId, completed, callback)` - Actualiza estado en Supabase

## Prueba la Aplicación

1. Agrega la columna `onboarding_completed` en Supabase
2. Compila e instala la app
3. Registra un nuevo usuario
4. Completa todo el flujo de onboarding
5. Cierra sesión y vuelve a iniciar sesión
6. Deberías ir directo al Dashboard

## Logs para Debugging

La app ahora incluye logs detallados:
- `SupabaseManager`: Login, onboarding check, updates
- Filtra por "SupabaseManager" en Logcat para ver el flujo

