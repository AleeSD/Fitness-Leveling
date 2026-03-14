Aquí tienes el flujo de trabajo detallado de las funciones fitness para el System Leveling, estructurado paso a paso para que puedas visualizar la lógica antes de programarla.

1. Módulo de Entrenamiento Diario (Daily Quest)
Este es el "Contrato" que el sistema impone al Hunter cada día al abrir la aplicación.

Detección de Inicio: Al detectar el primer inicio del día, el sistema lanza una ventana emergente (estilo "System Message") notificando la misión diaria.

Lista de Objetivos: Se presentan 4 ejercicios base obligatorios (ej. 100 Flexiones, 100 Sentadillas, 100 Abdominales, 10km Correr).

Contador en Tiempo Real: El usuario puede registrar sus series manualmente o mediante sensores. La barra de progreso de la misión se llena gradualmente.

Validación de Recompensa: Al completar el 100% de la lista, el botón "Reclamar Recompensa" se habilita, otorgando EXP, puntos de atributo y cajas de botín aleatorias.

2. Categorización por Grupos Musculares (Series)
Para que la aplicación sea un asistente fitness real, los ejercicios se dividen por categorías de impacto.

Categoría: Fuerza (Brazo/Pecho): Enfocada en subir el stat de Strength. Incluye ejercicios como Press de banca, Flexiones y Dominadas.

Categoría: Agilidad (Pierna/Cardio): Enfocada en subir el stat de Agility. Incluye Sprints, Saltos de cuerda y Burpees.

Categoría: Vitalidad (Abdomen/Core): Enfocada en subir el stat de Vitality. Incluye Planchas, Elevación de piernas y Crunches.

Categoría: Percepción (Meditación/Reflejos): Enfocada en subir el stat de Sense. Incluye ejercicios de respiración o reacción rápida.

3. Sistema de Planes y Rutinas (Path Selection)
El usuario no solo hace ejercicios sueltos, sino que sigue un camino de especialización.

Selección de Clase: El usuario elige si quiere ser de tipo "Tanque" (enfocado en Vitalidad/Fuerza) o "Asesino" (enfocado en Agilidad).

Dificultad Escalonada: Los planes se dividen en niveles de dificultad (E, D, C, B, A, S). No puedes acceder a un plan de Rango A si tu nivel de personaje es inferior a 40.

Rutinas Semanales: El sistema organiza los días de entrenamiento y los días de "Recuperación de Fatiga".

4. Sistema de Castigo (The Penalty Quest)
Esta es la mecánica única que diferencia a esta app de cualquier otra de fitness.

El Cronómetro de Medianoche: El sistema tiene un contador regresivo que termina a las 00:00.

Activación del Castigo: Si el usuario no marcó la "Misión Diaria" como completada antes de que el reloj llegue a cero, la interfaz cambia a un color rojo intenso (Modo Alerta).

La Misión de Penalización: El usuario es "transportado" a una misión de emergencia.

Ejemplo: Debe correr 5km en menos de 30 minutos inmediatamente o realizar un número masivo de repeticiones en ese momento.

Consecuencias de Fallo: Si no se completa el castigo, el sistema resta puntos de experiencia (degradación de nivel) o disminuye temporalmente los puntos de los atributos principales.

5. Flujo de Datos y Sincronización (Supabase Sync)
Cómo interactúa la información con la nube en segundo plano.

Registro de Actividad: El usuario completa una serie de ejercicios.

Cálculo Local: La app calcula cuánta EXP y qué Stats suben según el tipo de ejercicio.

Petición a Supabase: Se envía una señal a la tabla user_quests para marcar la misión como completada con la fecha actual.

Actualización de Perfil: Se actualiza la tabla profiles con los nuevos valores de Fuerza, Agilidad, etc.

Historial: Se genera un registro en system_logs para que el usuario pueda ver su progreso histórico.

6. Interfaz y Experiencia de Usuario (UX)
Feedback Inmediato: Cada repetición confirmada genera un sonido de "Click" metálico.

Notificaciones de Sistema: Mensajes tipo: "Has entrenado tus piernas con intensidad. El atributo Agilidad ha subido +1".

Visualización de Stats: Gráficos de araña (Pentagon Chart) que muestran qué tan equilibrado está el Hunter en sus categorías fitness.