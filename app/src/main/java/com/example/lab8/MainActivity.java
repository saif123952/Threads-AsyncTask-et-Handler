package com.example.lab8;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.lang.ref.WeakReference;

public class MainActivity extends AppCompatActivity {

    // Éléments de l'interface
    private TextView legendeInfo;
    private ProgressBar jaugeProgression;
    private ImageView cadreAffichage;

    // Handler rattaché au thread principal (UI)
    private final Handler gestionnairePrincipal = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Liaison des vues XML au code Java
        legendeInfo = findViewById(R.id.lbl_status);
        jaugeProgression = findViewById(R.id.progress_indicator);
        cadreAffichage = findViewById(R.id.img_preview);

        Button declencherThread = findViewById(R.id.btn_thread_load);
        Button declencherAsync = findViewById(R.id.btn_async_calc);
        Button declencherAlerte = findViewById(R.id.btn_toast_test);

        // 1. Bouton Toast : vérifie que l'UI reste fluide
        declencherAlerte.setOnClickListener(v -> 
            Toast.makeText(this, "L'interface est toujours réactive !", Toast.LENGTH_SHORT).show()
        );

        // 2. Bouton Thread : charger une icône en tâche de fond
        declencherThread.setOnClickListener(v -> demarrerFluxChargement());

        // 3. Bouton AsyncTask : effectuer un calcul numérique intensif
        declencherAsync.setOnClickListener(v -> new MoteurCalculAsynchrone(this).execute());
    }

    /**
     * Méthode lançant un Thread classique pour simuler un chargement d'image.
     */
    private void demarrerFluxChargement() {
        jaugeProgression.setVisibility(View.VISIBLE);
        jaugeProgression.setProgress(0);
        legendeInfo.setText("Statut : Récupération de l'image...");

        new Thread(() -> {
            try {
                // Simulation d'une attente
                Thread.sleep(1200);
            } catch (InterruptedException error) {
                error.printStackTrace();
            }

            // Décodage de la ressource en dehors du fil d'exécution principal
            final Bitmap imageRecuperee = BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher);

            // Revenir sur le Main Thread pour injecter l'image dans l'UI
            gestionnairePrincipal.post(() -> {
                cadreAffichage.setImageBitmap(imageRecuperee);
                jaugeProgression.setVisibility(View.GONE);
                legendeInfo.setText("Statut : Image injectée (via Thread)");
            });
        }).start();
    }

    /**
     * Classe statique pour gérer le calcul asynchrone sans bloquer l'interface.
     * L'utilisation de WeakReference permet d'éviter les fuites de mémoire.
     */
    private static class MoteurCalculAsynchrone extends AsyncTask<Void, Integer, Long> {
        
        private final WeakReference<MainActivity> activityReference;

        MoteurCalculAsynchrone(MainActivity activity) {
            this.activityReference = new WeakReference<>(activity);
        }

        @Override
        protected void onPreExecute() {
            MainActivity mainActivity = activityReference.get();
            if (mainActivity != null) {
                mainActivity.jaugeProgression.setVisibility(View.VISIBLE);
                mainActivity.jaugeProgression.setProgress(0);
                mainActivity.legendeInfo.setText("Statut : Calcul complexe en cours...");
            }
        }

        @Override
        protected Long doInBackground(Void... params) {
            long total = 0;
            for (int etape = 1; etape <= 100; etape++) {
                // Simulation d'un traitement mathématique long
                for (int j = 0; j < 250000; j++) {
                    total += (etape + j) % 13;
                }
                
                // Envoi de l'avancement vers onProgressUpdate
                publishProgress(etape);

                try {
                    // Délai pour simuler une charge réelle et voir l'animation
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            return total;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            MainActivity mainActivity = activityReference.get();
            if (mainActivity != null) {
                mainActivity.jaugeProgression.setProgress(values[0]);
            }
        }

        @Override
        protected void onPostExecute(Long result) {
            MainActivity mainActivity = activityReference.get();
            if (mainActivity != null) {
                mainActivity.jaugeProgression.setVisibility(View.GONE);
                mainActivity.legendeInfo.setText("Succès : Calcul terminé. Résultat = " + result);
            }
        }
    }
}
