package cs477.gmu.p3_rchowdh6;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class create_acct extends AppCompatActivity {

    static final String EMAIL_STRING = "EMAIL_STRING";

    static final String PASS_STRING = "PASS_STRING";

    static final String NAME = "NAME";
    String email_string = "";
    String pass_string = "";

    String name_string = "";

    FirebaseAuth mAuth;

    EditText email_val;

    EditText pass_val;

    EditText name_val;

    Button create_act_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_acct);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        email_val = findViewById(R.id.email_input_val);
        pass_val = findViewById(R.id.password_input_val);
        name_val = findViewById(R.id.name_input_val);
        create_act_btn = findViewById(R.id.create_acct_btn);




        create_act_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = email_val.getText().toString().trim();
                String password = pass_val.getText().toString().trim();
                String name = name_val.getText().toString().trim();

                if (email.isEmpty() || password.isEmpty() || name.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Enter email, password, and name", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!email.contains("@") || email.startsWith("@") || email.endsWith(".") || !email.substring(email.indexOf("@")).contains(".")){
                    Toast.makeText(getApplicationContext(), "Please enter a valid email address.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!(password.length() >= 6)) {
                    Toast.makeText(getApplicationContext(), "Please enter a valid password with 6 or more characters.", Toast.LENGTH_SHORT).show();
                    return;
                }

                mAuth = FirebaseAuth.getInstance();
                mAuth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(create_acct.this, new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    // Sign in success, update UI with the signed-in user's information

                                    FirebaseUser user = mAuth.getCurrentUser();

                                    DatabaseReference ref = FirebaseDatabase.getInstance().getReference().child(user.getUid());

                                    ref.child("name").setValue(name).addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            if (task.isSuccessful()) {
                                                Toast.makeText(getApplicationContext(), "Account created successfully!", Toast.LENGTH_SHORT).show();
                                                Intent intent = new Intent(getApplicationContext(), MainActivity.class);

                                                startActivity(intent);

                                            } else {
                                                // If sign in fails, display a message to the user.
                                                Toast.makeText(getApplicationContext(), "Account creation failed: ", Toast.LENGTH_LONG).show();
                                            }
                                        }
                                    });

                                }

                            }
                        });
            }
        });

        if (savedInstanceState != null) {
            email_val.setText(savedInstanceState.getString(EMAIL_STRING));
            pass_val.setText(savedInstanceState.getString(PASS_STRING));
            name_val.setText(savedInstanceState.getString(NAME));
        }

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Leaving empty
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);


    }

    @Override
    public void onSaveInstanceState(Bundle savedInstanceState) {

        savedInstanceState.putString(EMAIL_STRING, email_val.getText().toString());
        savedInstanceState.putString(PASS_STRING, pass_val.getText().toString());
        savedInstanceState.putString(NAME, name_val.getText().toString());
        super.onSaveInstanceState(savedInstanceState);

    }
}