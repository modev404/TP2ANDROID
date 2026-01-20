package ui;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;

import data.DataBase;
import helpers.DatabaseHelper;
import model.Contact;

public class DetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent detail = getIntent();
        int position = detail.getIntExtra("position", -1);

        Contact contact = DataBase.contactList.get(position);

        EditText name = findViewById(R.id.tname);
        EditText phone = findViewById(R.id.tphone);

        name.setText(contact.getName());
        phone.setText(contact.getPhone());

        Button btnUpdateDetail = findViewById(R.id.btnupdate);
        btnUpdateDetail.setOnClickListener(v -> {
            Intent updateIntent = new Intent(DetailActivity.this, UpdateActivity.class);
            updateIntent.putExtra("position", position);
            startActivity(updateIntent);
        });

        Button deleteItem = findViewById(R.id.btndelete);
        deleteItem.setOnClickListener( v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Title")
                    .setMessage("vous voulez supprimer")
                    .setPositiveButton("Delete", (d,w) -> {
                        SQLiteDatabase db = DatabaseHelper.getInstance(this).getWritableDatabase();
                        db.delete("contacts", "nom = ? AND phone = ?", new String[]{contact.getName(), contact.getPhone()});

                        DataBase.contactList.remove(position);
                        Intent back = new Intent(this, ContactListActivity.class);
                        startActivity(back);
                        finish();
                    })
                    .setNegativeButton("Cancel",null)
                    .show();

        });
    }
}