package com.example.system_leveling;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.system_leveling.network.UserManager;
import com.google.android.material.button.MaterialButton;

public class TermsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms);

        CheckBox cbAcceptTerms = findViewById(R.id.cb_accept_terms);
        MaterialButton btnContinue = findViewById(R.id.btn_continue);

        btnContinue.setOnClickListener(v -> {
            if (cbAcceptTerms != null && cbAcceptTerms.isChecked()) {
                UserManager.setTermsAccepted(this, true);
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Debes aceptar los términos para continuar", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
