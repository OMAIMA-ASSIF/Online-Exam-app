package com.example.onlineexammobileapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialisation des vues
        EditText emailField = findViewById(R.id.email);
        EditText passwordField = findViewById(R.id.password);
        Button loginBtn = findViewById(R.id.login);
        TextView signupBtn = findViewById(R.id.signup);

        auth = FirebaseAuth.getInstance();

        // Vérification si l'utilisateur est déjà connecté
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            goToHome(currentUser.getUid());
        }

        loginBtn.setOnClickListener(view -> {
            String email = emailField.getText().toString().trim();
            String password = passwordField.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            ProgressDialog progressDialog = new ProgressDialog(MainActivity.this);
            progressDialog.setMessage("Connexion en cours...");
            progressDialog.setCancelable(false);
            progressDialog.show();

            // Firebase gère déjà l'asynchronisme, pas besoin de "new Thread"
            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        progressDialog.dismiss(); // On ferme le dialogue dès que la tâche finit

                        if (task.isSuccessful()) {
                            FirebaseUser user = auth.getCurrentUser();
                            if (user != null) {
                                goToHome(user.getUid());
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "Échec de l'authentification : " +
                                    task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });

        signupBtn.setOnClickListener(view -> {
            Intent i = new Intent(MainActivity.this, Signup.class);
            startActivity(i);
        });
    }

    // Méthode utilitaire pour la navigation
    private void goToHome(String uid) {
        Intent i = new Intent(MainActivity.this, Home.class);
        i.putExtra("User UID", uid);
        startActivity(i);
        finish();
    }
}