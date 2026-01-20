package ui;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;

import data.DataBase;
import helpers.DatabaseHelper;
import model.Contact;

public class UpdateActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();
        int position = intent.getIntExtra("position", -1);

        if (position == -1 || position >= DataBase.contactList.size()) {
            Toast.makeText(this, "Contact introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Contact contact = DataBase.contactList.get(position);

        EditText name = findViewById(R.id.etName);
        EditText phone = findViewById(R.id.etPhone);
        name.setText(contact.getName());
        phone.setText(contact.getPhone());

        Button btnUpdate = findViewById(R.id.btnSaveUpdate);
        btnUpdate.setOnClickListener(v -> {
            String newName = name.getText().toString().trim();
            String newPhone = phone.getText().toString().trim();

            if (newName.isEmpty() || newPhone.isEmpty()) {
                Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            // UPDATE SQLite
            SQLiteDatabase db = DatabaseHelper.getInstance(this).getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("nom", newName);
            values.put("phone", newPhone);

            // On utilise nom+phone anciens pour identifier la ligne
            db.update(
                    "contacts",
                    values,
                    "nom = ? AND phone = ?",
                    new String[]{contact.getName(), contact.getPhone()}
            );

            // UPDATE mémoire
            contact.setName(newName);
            contact.setPhone(newPhone);
            DataBase.contactList.set(position, contact);

            Toast.makeText(this, "Contact mis à jour", Toast.LENGTH_SHORT).show();

            // Retour à la liste
            Intent back = new Intent(this, ContactListActivity.class);
            startActivity(back);
            finish();
        });
    }
}