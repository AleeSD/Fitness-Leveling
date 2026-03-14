package com.example.system_leveling.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.system_leveling.R;
import com.example.system_leveling.WorkoutActivity;
import com.example.system_leveling.WorkoutPreviewActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LessonsFragment extends Fragment {

    // ─── Modelo ───────────────────────────────────────────────────────────────
    static class Exercise {
        String name, reps, attribute, description;
        int xp;
        Exercise(String n, String r, String a, int x, String desc) {
            name=n; reps=r; attribute=a; xp=x; description=desc;
        }
    }

    static class Workout {
        String name, description, duration, category, statBonuses;
        int xp;
        List<String[]> exercises; // [name, reps, description]
        Workout(String n, String d, String dur, String cat, int x, String stats, List<String[]> ex) {
            name=n; description=d; duration=dur; category=cat; xp=x; statBonuses=stats; exercises=ex;
        }
    }

    // ─── Datos ────────────────────────────────────────────────────────────────
    private List<Exercise> brazos, piernas, core, cardio, meditacion;
    private List<Workout> workouts;

    private LinearLayout layoutContent;
    private TabLayout tabLayout;
    private LayoutInflater li;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_lessons, container, false);
        li = inflater;
        layoutContent = view.findViewById(R.id.layout_quests);
        tabLayout     = view.findViewById(R.id.tab_layout);

        buildData();

        tabLayout.addTab(tabLayout.newTab().setText("Brazos"));
        tabLayout.addTab(tabLayout.newTab().setText("Piernas"));
        tabLayout.addTab(tabLayout.newTab().setText("Core"));
        tabLayout.addTab(tabLayout.newTab().setText("Cardio"));
        tabLayout.addTab(tabLayout.newTab().setText("Mente"));
        tabLayout.addTab(tabLayout.newTab().setText("Rutinas"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { renderTab(tab.getPosition()); }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        renderTab(0);
        return view;
    }

    // ─── Render ───────────────────────────────────────────────────────────────
    private void renderTab(int pos) {
        layoutContent.removeAllViews();
        switch (pos) {
            case 0: renderExercises("💪 BRAZOS / PECHO", brazos, "#FF4444", "+STR"); break;
            case 1: renderExercises("🦵 PIERNAS / GLÚTEOS", piernas, "#00FF85", "+AGI"); break;
            case 2: renderExercises("🔥 CORE / ABDOMEN", core, "#00D1FF", "+VIT"); break;
            case 3: renderExercises("⚡ CARDIO", cardio, "#FFD700", "+AGI +VIT"); break;
            case 4: renderExercises("🧘 MEDITACIÓN / MENTE", meditacion, "#9D50BB", "+SENSE +INT"); break;
            case 5: renderWorkouts(); break;
        }
    }

    private void renderExercises(String title, List<Exercise> list, String color, String statLabel) {
        // Section header
        View header = li.inflate(R.layout.item_section_header, layoutContent, false);
        ((TextView) header.findViewById(R.id.tv_section_title)).setText(title);
        layoutContent.addView(header);

        for (Exercise ex : list) {
            View card = li.inflate(R.layout.item_exercise_card, layoutContent, false);
            ((TextView) card.findViewById(R.id.tv_ex_name)).setText(ex.name);
            ((TextView) card.findViewById(R.id.tv_ex_reps)).setText(ex.reps);
            ((TextView) card.findViewById(R.id.tv_ex_attr)).setText(ex.attribute);
            ((TextView) card.findViewById(R.id.tv_ex_xp)).setText("+" + ex.xp + " XP");

            MaterialButton btn = card.findViewById(R.id.btn_ex_start);
            btn.setOnClickListener(v -> launchSingleExercise(ex));
            layoutContent.addView(card);
        }
    }

    private void renderWorkouts() {
        View header = li.inflate(R.layout.item_section_header, layoutContent, false);
        ((TextView) header.findViewById(R.id.tv_section_title)).setText("🏋️ RUTINAS DE ENTRENAMIENTO");
        layoutContent.addView(header);

        for (Workout w : workouts) {
            View card = li.inflate(R.layout.item_workout_card, layoutContent, false);
            ((TextView) card.findViewById(R.id.tv_workout_title)).setText(w.name);
            ((TextView) card.findViewById(R.id.tv_workout_desc)).setText(w.description);
            ((TextView) card.findViewById(R.id.tv_workout_duration)).setText("⏱ " + w.duration);
            ((TextView) card.findViewById(R.id.tv_workout_xp)).setText("+" + w.xp + " XP");
            ((TextView) card.findViewById(R.id.tv_workout_exercises)).setText(w.exercises.size() + " ejercicios");

            MaterialButton btn = card.findViewById(R.id.btn_workout_start);
            btn.setOnClickListener(v -> showWorkoutPreview(w));
            layoutContent.addView(card);
        }
    }

    // ─── Lanzar pantalla de ejercicios ────────────────────────────────────────
    private void launchSingleExercise(Exercise ex) {
        ArrayList<String> list = new ArrayList<>();
        list.add(ex.name + "|" + ex.reps + "|" + ex.description);
        Intent intent = new Intent(getActivity(), WorkoutActivity.class);
        intent.putExtra(WorkoutActivity.EXTRA_WORKOUT_NAME, ex.name);
        intent.putExtra(WorkoutActivity.EXTRA_WORKOUT_XP, ex.xp);
        intent.putStringArrayListExtra(WorkoutActivity.EXTRA_EXERCISES, list);
        startActivity(intent);
    }

    private void launchWorkout(Workout w) {
        ArrayList<String> list = new ArrayList<>();
        for (String[] e : w.exercises) {
            String desc = e.length > 2 ? e[2] : "";
            list.add(e[0] + "|" + e[1] + "|" + desc);
        }
        Intent intent = new Intent(getActivity(), WorkoutActivity.class);
        intent.putExtra(WorkoutActivity.EXTRA_WORKOUT_NAME, w.name);
        intent.putExtra(WorkoutActivity.EXTRA_WORKOUT_XP, w.xp);
        intent.putStringArrayListExtra(WorkoutActivity.EXTRA_EXERCISES, list);
        startActivity(intent);
    }

    private void showWorkoutPreview(Workout w) {
        ArrayList<String> list = new ArrayList<>();
        for (String[] e : w.exercises) {
            String desc = e.length > 2 ? e[2] : "";
            list.add(e[0] + "|" + e[1] + "|" + desc);
        }
        Intent intent = new Intent(getActivity(), WorkoutPreviewActivity.class);
        intent.putExtra(WorkoutPreviewActivity.EXTRA_NAME, w.name);
        intent.putExtra(WorkoutPreviewActivity.EXTRA_DESC, w.description);
        intent.putExtra(WorkoutPreviewActivity.EXTRA_DURATION, w.duration);
        intent.putExtra(WorkoutPreviewActivity.EXTRA_XP, w.xp);
        intent.putExtra(WorkoutPreviewActivity.EXTRA_STATS, w.statBonuses);
        intent.putExtra(WorkoutPreviewActivity.EXTRA_TOTAL_EX, w.exercises.size());
        intent.putStringArrayListExtra(WorkoutPreviewActivity.EXTRA_EXERCISES, list);
        startActivity(intent);
    }

    // ─── Datos de ejercicios ──────────────────────────────────────────────────
    private void buildData() {
        // BRAZOS
        brazos = Arrays.asList(
            new Exercise("Flexiones", "3 series × 15 reps", "+2 STR", 50,
                "Posición de plancha alta. Baja el pecho hasta casi tocar el suelo manteniendo el cuerpo recto. Empuja hacia arriba. Mantén el core apretado durante todo el movimiento."),
            new Exercise("Flexiones Diamante", "3 series × 12 reps", "+3 STR", 60,
                "Junta las manos formando un diamante bajo el pecho. Este movimiento aísla el tríceps y la parte interna del pecho. Baja lentamente para mayor efectividad."),
            new Exercise("Flexiones Declinadas", "3 series × 10 reps", "+2 STR", 55,
                "Coloca los pies elevados en una silla o escalón. Esto enfoca el trabajo en la parte superior del pecho y los hombros. Mantén la espalda recta."),
            new Exercise("Fondos en Silla", "3 series × 15 reps", "+2 STR", 50,
                "Apoya las manos en el borde de una silla con los pies al frente. Baja el cuerpo doblando los codos a 90°. Trabaja principalmente el tríceps."),
            new Exercise("Dominadas", "3 series × 8 reps", "+4 STR", 80,
                "Agarra la barra con las palmas hacia afuera. Tira del cuerpo hacia arriba hasta que la barbilla supere la barra. Es uno de los mejores ejercicios para la espalda y bíceps."),
            new Exercise("Remo Invertido", "3 series × 12 reps", "+3 STR", 65,
                "Colócate bajo una mesa resistente. Agarra el borde y tira del pecho hacia arriba. Excelente alternativa a las dominadas para trabajar la espalda media."),
            new Exercise("Flexiones Arqueras", "3 series × 8 reps c/lado", "+3 STR", 70,
                "Abre los brazos más que en una flexión normal. Al bajar, desplaza el peso hacia un lado mientras el otro brazo se extiende. Trabaja cada lado de forma independiente.")
        );

        // PIERNAS
        piernas = Arrays.asList(
            new Exercise("Sentadillas", "4 series × 20 reps", "+3 AGI", 60,
                "Pies al ancho de los hombros, punta de los pies ligeramente hacia afuera. Baja como si fueras a sentarte, rodillas alineadas con los pies. Mantén la espalda recta y el pecho arriba."),
            new Exercise("Zancadas", "3 series × 12 reps c/pierna", "+2 AGI", 55,
                "Da un paso largo hacia adelante y baja la rodilla trasera casi hasta el suelo. La rodilla delantera no debe sobrepasar la punta del pie. Alterna piernas de forma controlada."),
            new Exercise("Sentadilla Búlgara", "3 series × 10 reps c/pierna", "+3 AGI", 70,
                "Apoya el pie trasero en una silla. Baja el cuerpo con la pierna delantera hasta que el muslo quede paralelo al suelo. Excelente para trabajar cada pierna de forma aislada."),
            new Exercise("Puente de Glúteos", "4 series × 20 reps", "+2 AGI", 50,
                "Tumbado boca arriba con rodillas dobladas. Eleva las caderas apretando los glúteos hasta formar una línea recta desde hombros hasta rodillas. Mantén 1 segundo arriba."),
            new Exercise("Sentadilla Sumo", "3 series × 15 reps", "+3 AGI", 60,
                "Abre los pies más que el ancho de hombros con las puntas hacia afuera. Baja manteniendo la espalda recta. Trabaja el interior de los muslos y glúteos más que la sentadilla normal."),
            new Exercise("Saltos de Sentadilla", "3 series × 12 reps", "+4 AGI", 75,
                "Realiza una sentadilla normal y al subir explota hacia arriba saltando. Aterriza suavemente con las rodillas ligeramente dobladas. Aumenta la potencia y el cardio."),
            new Exercise("Elevación de Talones", "4 series × 25 reps", "+2 AGI", 45,
                "De pie, eleva los talones del suelo apoyándote en las puntas de los pies. Mantén 1 segundo arriba y baja lentamente. Trabaja los gemelos. Puedes hacerlo en un escalón para mayor rango.")
        );

        // CORE
        core = Arrays.asList(
            new Exercise("Plancha", "3 series × 45 seg", "+3 VIT", 55,
                "Apoya los antebrazos y las puntas de los pies. Mantén el cuerpo recto como una tabla. No dejes caer las caderas ni las eleves. Respira de forma constante durante todo el tiempo."),
            new Exercise("Crunches", "4 series × 20 reps", "+2 VIT", 45,
                "Tumbado boca arriba, rodillas dobladas. Eleva los hombros del suelo contrayendo el abdomen. No jales del cuello. El movimiento es pequeño y controlado, no un sit-up completo."),
            new Exercise("Elevación de Piernas", "3 series × 15 reps", "+3 VIT", 60,
                "Tumbado boca arriba con las manos bajo los glúteos. Eleva las piernas juntas hasta 90° y bájalas lentamente sin tocar el suelo. Trabaja el abdomen inferior intensamente."),
            new Exercise("Plancha Lateral", "3 series × 30 seg c/lado", "+2 VIT", 50,
                "Apoya un antebrazo y el borde del pie. Eleva las caderas formando una línea recta. Trabaja los oblicuos y la estabilidad lateral. Mantén la cadera arriba sin dejarla caer."),
            new Exercise("Mountain Climbers", "3 series × 20 reps", "+3 VIT", 65,
                "En posición de plancha alta, lleva las rodillas alternadamente hacia el pecho de forma rápida. Mantén las caderas bajas y el core apretado. Combina trabajo abdominal con cardio."),
            new Exercise("Bicicleta Abdominal", "3 series × 20 reps", "+2 VIT", 50,
                "Tumbado, manos detrás de la cabeza. Lleva el codo derecho hacia la rodilla izquierda mientras extiendes la pierna derecha. Alterna de forma fluida. Trabaja oblicuos y recto abdominal."),
            new Exercise("Superman", "3 series × 15 reps", "+2 VIT", 45,
                "Tumbado boca abajo, extiende brazos y piernas. Eleva simultáneamente brazos y piernas del suelo contrayendo la espalda baja y glúteos. Mantén 2 segundos arriba. Fortalece la cadena posterior.")
        );

        // CARDIO
        cardio = Arrays.asList(
            new Exercise("Burpees", "3 series × 10 reps", "+3 AGI +2 VIT", 80,
                "Desde de pie, baja las manos al suelo, salta los pies atrás a plancha, haz una flexión, salta los pies hacia las manos y salta hacia arriba con los brazos extendidos. Ejercicio completo de alta intensidad."),
            new Exercise("Saltos de Tijera", "3 series × 30 reps", "+2 AGI", 50,
                "De pie, salta abriendo piernas y brazos simultáneamente y vuelve a la posición inicial. Mantén un ritmo constante. Excelente para calentar y elevar la frecuencia cardíaca rápidamente."),
            new Exercise("High Knees", "3 series × 30 seg", "+3 AGI", 55,
                "Corre en el sitio levantando las rodillas hasta la altura de la cadera. Mantén los brazos en movimiento como al correr. Aumenta la velocidad progresivamente para mayor intensidad."),
            new Exercise("Salto a la Comba", "3 series × 2 min", "+4 AGI", 70,
                "Salta la cuerda manteniendo un ritmo constante. Si no tienes cuerda, simula el movimiento. Trabaja coordinación, agilidad y resistencia cardiovascular de forma muy efectiva."),
            new Exercise("Sprint en Sitio", "5 series × 20 seg", "+3 AGI", 65,
                "Corre en el sitio a máxima velocidad durante 20 segundos. Descansa 10 segundos entre series. Eleva los pies del suelo lo más rápido posible. Excelente para quemar calorías."),
            new Exercise("Box Jumps", "3 series × 10 reps", "+4 AGI", 75,
                "Frente a una superficie elevada (escalón, caja), dobla las rodillas y salta aterrizando con ambos pies encima. Baja con cuidado. Desarrolla potencia explosiva en las piernas."),
            new Exercise("Escaladores", "3 series × 20 reps", "+3 AGI +2 VIT", 70,
                "En posición de plancha alta, lleva las rodillas al pecho de forma alternada y rápida. Mantén las caderas bajas. Combina trabajo de core, cardio y coordinación en un solo movimiento.")
        );

        // MEDITACIÓN
        meditacion = Arrays.asList(
            new Exercise("Respiración 4-7-8", "5 ciclos completos", "+3 SENSE", 40,
                "Inhala por la nariz durante 4 segundos, retén el aire 7 segundos, exhala por la boca durante 8 segundos. Activa el sistema nervioso parasimpático. Ideal para reducir el estrés y mejorar el enfoque."),
            new Exercise("Meditación Guiada", "15 minutos", "+4 SENSE +2 INT", 60,
                "Siéntate en posición cómoda, cierra los ojos y enfoca tu atención en la respiración. Cuando la mente divague, vuelve suavemente al foco. Mejora la concentración y reduce la ansiedad."),
            new Exercise("Visualización", "10 minutos", "+3 INT", 50,
                "Cierra los ojos y visualiza con detalle tus objetivos de entrenamiento. Imagina cada movimiento, cada logro. La visualización activa los mismos circuitos neuronales que el ejercicio real."),
            new Exercise("Escaneo Corporal", "10 minutos", "+3 SENSE", 45,
                "Tumbado, lleva la atención progresivamente desde los pies hasta la cabeza. Observa las sensaciones sin juzgarlas. Mejora la conciencia corporal y ayuda a detectar tensiones musculares."),
            new Exercise("Respiración de Caja", "5 series × 4 ciclos", "+2 SENSE", 35,
                "Inhala 4 segundos, retén 4 segundos, exhala 4 segundos, retén 4 segundos. Técnica usada por fuerzas especiales para mantener la calma bajo presión. Equilibra el sistema nervioso."),
            new Exercise("Lectura Enfocada", "30 minutos", "+4 INT", 70,
                "Lee sin distracciones durante 30 minutos. Apaga el teléfono. Toma notas de los puntos clave. La lectura regular mejora la concentración, el vocabulario y la capacidad de análisis."),
            new Exercise("Journaling", "15 minutos", "+2 INT +2 SENSE", 50,
                "Escribe libremente sobre tus pensamientos, emociones y objetivos del día. No hay reglas. El journaling mejora la claridad mental, procesa emociones y refuerza el compromiso con tus metas.")
        );

        // RUTINAS
        workouts = new ArrayList<>();

        workouts.add(new Workout(
            "Tren Superior Completo",
            "Rutina enfocada en pecho, espalda y brazos. Desarrolla la fuerza funcional del tren superior mediante ejercicios de empuje y jalón progresivos.",
            "45 min", "STR", 350,
            "+6 STR  |  +2 VIT  |  +1 AGI",
            Arrays.asList(
                new String[]{"Calentamiento: Rotación de hombros", "2 min", "Realiza círculos amplios con los brazos hacia adelante y atrás para activar los hombros y prevenir lesiones."},
                new String[]{"Flexiones", "15 reps", "Posición de plancha alta. Baja el pecho al suelo manteniendo el cuerpo recto. Empuja hacia arriba de forma controlada."},
                new String[]{"Flexiones Diamante", "12 reps", "Junta las manos formando un diamante bajo el pecho. Aísla el tríceps y la parte interna del pecho."},
                new String[]{"Fondos en Silla", "15 reps", "Manos en el borde de una silla, pies al frente. Baja doblando los codos a 90°. Trabaja principalmente el tríceps."},
                new String[]{"Dominadas", "8 reps", "Agarra la barra con palmas hacia afuera. Tira del cuerpo hasta que la barbilla supere la barra. Uno de los mejores ejercicios para espalda y bíceps."},
                new String[]{"Remo Invertido", "12 reps", "Bajo una mesa resistente, agarra el borde y tira del pecho hacia arriba. Trabaja la espalda media y bíceps."},
                new String[]{"Flexiones Declinadas", "10 reps", "Pies elevados en una silla. Enfoca el trabajo en la parte superior del pecho y los hombros."},
                new String[]{"Flexiones Inclinadas", "12 reps", "Manos en una superficie elevada. Trabaja la parte inferior del pecho. Más fácil que las flexiones normales."},
                new String[]{"Fondos entre Sillas", "12 reps", "Con dos sillas a los lados, baja el cuerpo entre ellas. Mayor rango de movimiento que los fondos normales."},
                new String[]{"Flexiones Arqueras (izq)", "8 reps", "Abre los brazos y desplaza el peso hacia el lado izquierdo mientras el brazo derecho se extiende. Trabaja cada lado de forma independiente."},
                new String[]{"Flexiones Arqueras (der)", "8 reps", "Mismo movimiento hacia el lado derecho. Mantén el core apretado y el movimiento controlado."},
                new String[]{"Plancha con Toque de Hombro", "10 reps c/lado", "En plancha alta, toca el hombro opuesto con una mano alternando. Trabaja la estabilidad del core y los hombros."},
                new String[]{"Flexiones Explosivas", "8 reps", "Baja lentamente y empuja con fuerza para despegar las manos del suelo. Desarrolla potencia en el tren superior."},
                new String[]{"Remo con Mochila", "12 reps", "Con una mochila cargada, realiza el remo invertido. Aumenta la resistencia para mayor desarrollo muscular."},
                new String[]{"Extensión de Tríceps en Suelo", "15 reps", "Tumbado, dobla los codos llevando las manos hacia la cabeza y extiende. Aísla el tríceps de forma efectiva."},
                new String[]{"Curl de Bíceps con Mochila", "12 reps", "De pie con mochila en manos, dobla los codos llevando las manos hacia los hombros. Trabaja el bíceps."},
                new String[]{"Flexiones Lentas (4 seg bajada)", "8 reps", "Baja durante 4 segundos y sube normal. El tiempo bajo tensión aumenta el estímulo muscular significativamente."},
                new String[]{"Dominadas Negativas", "6 reps", "Sube con ayuda y baja muy lentamente durante 5-8 segundos. Excelente para ganar fuerza en dominadas."},
                new String[]{"Plancha", "45 seg", "Posición de plancha en antebrazos. Mantén el cuerpo recto, core apretado y respira de forma constante."},
                new String[]{"Enfriamiento: Estiramiento de pecho", "2 min", "Abre los brazos hacia atrás y mantén el estiramiento. Luego cruza un brazo sobre el pecho para estirar el hombro."}
            )
        ));

        workouts.add(new Workout(
            "Tren Inferior Explosivo",
            "Rutina de piernas y glúteos de alta intensidad. Desarrolla fuerza, potencia y resistencia en el tren inferior con ejercicios progresivos.",
            "40 min", "AGI", 320,
            "+5 AGI  |  +3 VIT  |  +1 STR",
            Arrays.asList(
                new String[]{"Calentamiento: Círculos de cadera", "2 min", "Realiza círculos amplios con las caderas en ambas direcciones para activar la articulación coxofemoral."},
                new String[]{"Sentadillas", "20 reps", "Pies al ancho de hombros. Baja como si fueras a sentarte, rodillas alineadas con los pies. Espalda recta y pecho arriba."},
                new String[]{"Zancadas (izq)", "12 reps", "Paso largo hacia adelante con la pierna izquierda. Baja la rodilla trasera casi al suelo. Rodilla delantera no sobrepasa la punta del pie."},
                new String[]{"Zancadas (der)", "12 reps", "Mismo movimiento con la pierna derecha. Mantén el torso erguido y el core activo durante todo el movimiento."},
                new String[]{"Sentadilla Sumo", "15 reps", "Pies más abiertos que el ancho de hombros, puntas hacia afuera. Trabaja el interior de los muslos y glúteos."},
                new String[]{"Puente de Glúteos", "20 reps", "Tumbado, rodillas dobladas. Eleva las caderas apretando los glúteos. Mantén 1 segundo arriba antes de bajar."},
                new String[]{"Sentadilla Búlgara (izq)", "10 reps", "Pie trasero izquierdo en una silla. Baja con la pierna delantera hasta que el muslo quede paralelo al suelo."},
                new String[]{"Sentadilla Búlgara (der)", "10 reps", "Mismo movimiento con el pie trasero derecho. Excelente para trabajar cada pierna de forma aislada."},
                new String[]{"Saltos de Sentadilla", "12 reps", "Realiza una sentadilla y al subir explota hacia arriba saltando. Aterriza suavemente con rodillas dobladas."},
                new String[]{"Elevación de Talones", "25 reps", "De pie, eleva los talones apoyándote en las puntas. Mantén 1 segundo arriba. Trabaja los gemelos."},
                new String[]{"Sentadilla Isométrica", "45 seg", "Baja a posición de sentadilla y mantén. Las rodillas a 90°. Desarrolla resistencia muscular y fuerza estática."},
                new String[]{"Patada de Glúteo (izq)", "15 reps", "En cuadrupedia, extiende la pierna izquierda hacia atrás y arriba apretando el glúteo. Movimiento controlado."},
                new String[]{"Patada de Glúteo (der)", "15 reps", "Mismo movimiento con la pierna derecha. Mantén la espalda recta y el core activo."},
                new String[]{"Zancadas Laterales", "12 reps c/lado", "Da un paso lateral amplio y baja el cuerpo sobre esa pierna. La otra pierna permanece extendida. Trabaja el interior del muslo."},
                new String[]{"Sentadilla con Salto", "10 reps", "Sentadilla profunda seguida de salto explosivo. Aterriza suave. Combina fuerza y potencia."},
                new String[]{"Puente de Glúteo a Una Pierna (izq)", "12 reps", "Igual que el puente normal pero con la pierna derecha extendida. Mayor intensidad en el glúteo izquierdo."},
                new String[]{"Puente de Glúteo a Una Pierna (der)", "12 reps", "Mismo movimiento con la pierna izquierda extendida. Trabaja la estabilidad y el glúteo de forma unilateral."},
                new String[]{"Step-ups (izq)", "15 reps", "Sube a un escalón con la pierna izquierda y baja. Trabaja cuádriceps y glúteos de forma funcional."},
                new String[]{"Step-ups (der)", "15 reps", "Mismo movimiento con la pierna derecha. Mantén el torso erguido y el movimiento controlado."},
                new String[]{"Enfriamiento: Estiramiento de cuádriceps", "2 min", "De pie, dobla una rodilla llevando el talón al glúteo. Mantén 30 segundos por pierna. Luego estira los isquiotibiales."}
            )
        ));

        workouts.add(new Workout(
            "Core Absoluto",
            "Rutina completa de abdomen y zona media. Fortalece el núcleo del cuerpo para mejorar la postura, prevenir lesiones y aumentar el rendimiento en todos los ejercicios.",
            "35 min", "VIT", 280,
            "+6 VIT  |  +2 STR  |  +1 SENSE",
            Arrays.asList(
                new String[]{"Calentamiento: Cat-Cow", "1 min", "En cuadrupedia, alterna entre arquear y redondear la espalda. Activa la columna vertebral y los músculos del core."},
                new String[]{"Plancha", "45 seg", "Antebrazos y puntas de pies. Cuerpo recto como una tabla. No dejes caer las caderas. Respira de forma constante."},
                new String[]{"Crunches", "20 reps", "Eleva los hombros del suelo contrayendo el abdomen. Movimiento pequeño y controlado. No jales del cuello."},
                new String[]{"Elevación de Piernas", "15 reps", "Manos bajo los glúteos. Eleva las piernas juntas a 90° y bájalas lentamente sin tocar el suelo. Trabaja el abdomen inferior."},
                new String[]{"Mountain Climbers", "20 reps", "En plancha alta, lleva las rodillas al pecho de forma alternada. Caderas bajas y core apretado."},
                new String[]{"Plancha Lateral (izq)", "30 seg", "Apoya el antebrazo izquierdo y el borde del pie. Eleva las caderas formando una línea recta. Trabaja los oblicuos."},
                new String[]{"Plancha Lateral (der)", "30 seg", "Mismo movimiento hacia el lado derecho. Mantén la cadera arriba sin dejarla caer."},
                new String[]{"Bicicleta Abdominal", "20 reps", "Manos detrás de la cabeza. Lleva el codo derecho a la rodilla izquierda alternando. Trabaja oblicuos y recto abdominal."},
                new String[]{"Superman", "15 reps", "Boca abajo, eleva brazos y piernas simultáneamente. Mantén 2 segundos arriba. Fortalece la cadena posterior."},
                new String[]{"Crunches Oblicuos (izq)", "15 reps", "Tumbado, lleva el hombro derecho hacia la rodilla izquierda. Trabaja el oblicuo izquierdo de forma aislada."},
                new String[]{"Crunches Oblicuos (der)", "15 reps", "Lleva el hombro izquierdo hacia la rodilla derecha. Trabaja el oblicuo derecho."},
                new String[]{"Plancha con Elevación de Pierna", "10 reps c/lado", "En plancha de antebrazos, eleva una pierna manteniendo la posición. Trabaja la estabilidad y los glúteos."},
                new String[]{"Hollow Body Hold", "30 seg", "Tumbado, eleva ligeramente hombros y piernas del suelo. Espalda baja pegada al suelo. Posición fundamental de calistenia."},
                new String[]{"Tijeras", "20 reps", "Piernas elevadas, cruza una sobre la otra alternando. Mantén la espalda baja pegada al suelo. Trabaja el abdomen inferior."},
                new String[]{"Plancha con Toque de Rodilla", "10 reps c/lado", "En plancha alta, lleva la rodilla al codo del mismo lado. Trabaja oblicuos y estabilidad."},
                new String[]{"V-Ups", "12 reps", "Tumbado, eleva simultáneamente piernas y torso intentando tocar los pies con las manos. Ejercicio avanzado de core."},
                new String[]{"Plancha Dinámica", "10 reps", "Alterna entre plancha de antebrazos y plancha alta. Trabaja la fuerza y la coordinación del core."},
                new String[]{"Dead Bug", "10 reps c/lado", "Tumbado, extiende el brazo derecho y la pierna izquierda simultáneamente sin tocar el suelo. Trabaja la estabilidad lumbar."},
                new String[]{"Plancha Final", "60 seg", "Plancha de antebrazos durante 60 segundos. Desafío final para el core. Mantén la respiración constante."},
                new String[]{"Enfriamiento: Estiramiento lumbar", "2 min", "Abraza las rodillas al pecho y rueda suavemente. Luego estira en posición de niño (yoga). Relaja la zona lumbar."}
            )
        ));

        workouts.add(new Workout(
            "HIIT Total Body",
            "Entrenamiento de alta intensidad para todo el cuerpo. Quema máximas calorías, mejora la resistencia cardiovascular y trabaja todos los grupos musculares en poco tiempo.",
            "30 min", "AGI+VIT", 400,
            "+4 AGI  |  +4 VIT  |  +2 STR  |  +1 SENSE",
            Arrays.asList(
                new String[]{"Calentamiento: Jumping Jacks", "1 min", "Salta abriendo piernas y brazos simultáneamente. Activa el sistema cardiovascular y calienta todo el cuerpo."},
                new String[]{"Burpees", "10 reps", "Baja al suelo, plancha, flexión, salta hacia arriba. Ejercicio completo de alta intensidad que trabaja todo el cuerpo."},
                new String[]{"High Knees", "30 seg", "Corre en el sitio levantando las rodillas a la altura de la cadera. Mantén los brazos en movimiento."},
                new String[]{"Flexiones", "15 reps", "Posición de plancha alta. Baja el pecho al suelo y empuja hacia arriba. Mantén el core apretado."},
                new String[]{"Saltos de Sentadilla", "12 reps", "Sentadilla seguida de salto explosivo. Aterriza suavemente con rodillas dobladas para proteger las articulaciones."},
                new String[]{"Mountain Climbers", "20 reps", "En plancha alta, lleva las rodillas al pecho alternando rápidamente. Combina core y cardio."},
                new String[]{"Fondos en Silla", "15 reps", "Manos en silla, pies al frente. Baja doblando los codos. Trabaja el tríceps y los hombros."},
                new String[]{"Sprint en Sitio", "20 seg", "Corre en el sitio a máxima velocidad. Eleva los pies lo más rápido posible. Máxima intensidad cardiovascular."},
                new String[]{"Zancadas con Salto", "10 reps c/pierna", "Zancada normal seguida de salto cambiando de pierna en el aire. Desarrolla potencia y coordinación."},
                new String[]{"Plancha", "30 seg", "Plancha de antebrazos. Cuerpo recto, core apretado. Recupera la respiración mientras mantienes la posición."},
                new String[]{"Burpees con Salto", "8 reps", "Burpee normal pero con salto más alto al final. Mayor intensidad y trabajo cardiovascular."},
                new String[]{"Sentadillas Rápidas", "20 reps", "Sentadillas a ritmo rápido manteniendo la técnica correcta. Aumenta la resistencia muscular de las piernas."},
                new String[]{"Flexiones Explosivas", "8 reps", "Baja lentamente y empuja con fuerza para despegar las manos. Desarrolla potencia en el tren superior."},
                new String[]{"Box Jumps", "10 reps", "Salta a una superficie elevada aterrizando con ambos pies. Baja con cuidado. Desarrolla potencia explosiva."},
                new String[]{"Escaladores Rápidos", "20 reps", "Mountain climbers a máxima velocidad. Mantén las caderas bajas y el core activo."},
                new String[]{"Saltos de Tijera", "30 reps", "Jumping jacks a ritmo rápido. Mantén los brazos activos y la respiración constante."},
                new String[]{"Dominadas", "6 reps", "Agarra la barra y tira del cuerpo hacia arriba. Si no tienes barra, realiza remo invertido bajo una mesa."},
                new String[]{"Burpees Finales", "10 reps", "Último set de burpees. Da todo lo que tienes. Este es el momento de superar tus límites."},
                new String[]{"Plancha Final", "45 seg", "Plancha de antebrazos durante 45 segundos. Cierra el entrenamiento con fuerza. Respira profundo."},
                new String[]{"Enfriamiento: Respiración profunda", "2 min", "Inhala profundo por la nariz durante 4 segundos y exhala lentamente por la boca durante 6 segundos. Repite 10 veces."}
            )
        ));

        workouts.add(new Workout(
            "Cuerpo Completo del Hunter",
            "La rutina definitiva que trabaja todos los grupos musculares. Diseñada para el Hunter que quiere un desarrollo físico equilibrado y completo en una sola sesión.",
            "60 min", "ALL", 500,
            "+4 STR  |  +4 AGI  |  +4 VIT  |  +2 SENSE  |  +2 INT",
            Arrays.asList(
                new String[]{"Calentamiento: Movilidad articular", "3 min", "Realiza círculos con tobillos, rodillas, caderas, hombros y cuello. Activa todas las articulaciones antes del entrenamiento."},
                new String[]{"Flexiones", "15 reps", "Posición de plancha alta. Baja el pecho al suelo manteniendo el cuerpo recto. Empuja hacia arriba de forma controlada."},
                new String[]{"Sentadillas", "20 reps", "Pies al ancho de hombros. Baja como si fueras a sentarte. Rodillas alineadas con los pies. Espalda recta."},
                new String[]{"Dominadas", "8 reps", "Agarra la barra con palmas hacia afuera. Tira del cuerpo hasta que la barbilla supere la barra."},
                new String[]{"Zancadas (izq)", "12 reps", "Paso largo hacia adelante con la pierna izquierda. Baja la rodilla trasera casi al suelo."},
                new String[]{"Zancadas (der)", "12 reps", "Mismo movimiento con la pierna derecha. Mantén el torso erguido y el core activo."},
                new String[]{"Fondos en Silla", "15 reps", "Manos en el borde de una silla. Baja doblando los codos a 90°. Trabaja el tríceps."},
                new String[]{"Puente de Glúteos", "20 reps", "Tumbado, rodillas dobladas. Eleva las caderas apretando los glúteos. Mantén 1 segundo arriba."},
                new String[]{"Plancha", "45 seg", "Antebrazos y puntas de pies. Cuerpo recto. Core apretado. Respira de forma constante."},
                new String[]{"Burpees", "10 reps", "Baja al suelo, plancha, flexión, salta hacia arriba. Ejercicio completo de alta intensidad."},
                new String[]{"Flexiones Diamante", "12 reps", "Manos formando un diamante bajo el pecho. Aísla el tríceps y la parte interna del pecho."},
                new String[]{"Sentadilla Búlgara (izq)", "10 reps", "Pie trasero en una silla. Baja con la pierna delantera hasta que el muslo quede paralelo al suelo."},
                new String[]{"Sentadilla Búlgara (der)", "10 reps", "Mismo movimiento con el pie trasero derecho. Trabaja cada pierna de forma aislada."},
                new String[]{"Remo Invertido", "12 reps", "Bajo una mesa, agarra el borde y tira del pecho hacia arriba. Trabaja la espalda media."},
                new String[]{"Mountain Climbers", "20 reps", "En plancha alta, lleva las rodillas al pecho alternando. Combina core y cardio."},
                new String[]{"Elevación de Piernas", "15 reps", "Manos bajo los glúteos. Eleva las piernas a 90° y bájalas lentamente. Trabaja el abdomen inferior."},
                new String[]{"Saltos de Sentadilla", "12 reps", "Sentadilla seguida de salto explosivo. Aterriza suavemente con rodillas dobladas."},
                new String[]{"Flexiones Declinadas", "10 reps", "Pies elevados en una silla. Trabaja la parte superior del pecho y los hombros."},
                new String[]{"Plancha Lateral (izq)", "30 seg", "Antebrazo izquierdo y borde del pie. Eleva las caderas. Trabaja los oblicuos."},
                new String[]{"Plancha Lateral (der)", "30 seg", "Mismo movimiento hacia el lado derecho. Mantén la cadera arriba."},
                new String[]{"High Knees", "30 seg", "Corre en el sitio levantando las rodillas a la altura de la cadera. Máxima intensidad cardiovascular."},
                new String[]{"Crunches", "20 reps", "Eleva los hombros del suelo contrayendo el abdomen. Movimiento pequeño y controlado."},
                new String[]{"Enfriamiento: Estiramiento completo", "3 min", "Estira pecho, espalda, cuádriceps, isquiotibiales y hombros. 30 segundos por grupo muscular."}
            )
        ));
    }
}
