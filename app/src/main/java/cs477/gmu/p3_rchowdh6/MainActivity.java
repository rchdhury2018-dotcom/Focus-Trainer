package cs477.gmu.p3_rchowdh6;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    static final String OPEN_DEFAULT_SCREEN = "OPEN_DEFAULT_SCREEN";
    static final String EMAIL_STR = "EMAIL_STR";

    static final String PASSWORD_STR = "PASSWORD_STR";
    boolean open_default_screen = false;
    private AlertDialog login_dialog;

    private FirebaseAuth auth;
    private DatabaseOpenHelper dbHelper;
    Button start_default_btn;
    private Bundle savedLoginState;
    private DatabaseReference dbFeedback;

    private ValueEventListener feedbackListener;

    String email_str;
    String password_str;
    EditText email;

    Button leaderboard_btn;

    Button advice_btn;

    Button logout_btn;

    EditText password;
    Button records_btn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        savedLoginState = savedInstanceState;

        // Check if firebase account exists or if user needs to make an account



        records_btn = findViewById(R.id.records_btn);
        start_default_btn = findViewById(R.id.start_default_btn);
        logout_btn = findViewById(R.id.logout_btn);
        leaderboard_btn = findViewById(R.id.leaderboard_btn);
        advice_btn = findViewById(R.id.top_contender_advice_btn);
        auth = FirebaseAuth.getInstance();


        leaderboard_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), LeaderBoard.class);
                startActivity(intent);
            }
        });



        logout_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auth.signOut();
                Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                showLoginDialog(null);
            }
        });

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                AlertDialog.Builder dialog = new AlertDialog.Builder(MainActivity.this);

                dialog.setTitle("Message")
                        .setIcon(R.drawable.ic_launcher_background)
                        .setMessage("You cannot leave the home screen.")
                        .setNegativeButton("Cancel",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialoginterface, int i) {
                                        dialoginterface.cancel();
                                    }
                                })
                        .setPositiveButton("Home Screen",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialoginterface, int i) {
                                        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                                        startActivity(intent);
                                    }
                                })
                        .show();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);





        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);


    }



    @Override
    public void onSaveInstanceState(Bundle savedInstanceState) {
        if (email != null) {
            savedInstanceState.putString(EMAIL_STR, email.getText().toString());
        }

        if (password != null) {
            savedInstanceState.putString(PASSWORD_STR, password.getText().toString());
        }

        super.onSaveInstanceState(savedInstanceState);


    }

    public void top_contender_btn(View v) {
        Intent intent = new Intent(getApplicationContext(), advice_screen.class);
        startActivity(intent);
    }





    public void start_default(View view) {
        open_default_screen = true;
        Intent intent = new Intent(this, FocusSession.class);
        intent.putExtra(OPEN_DEFAULT_SCREEN, open_default_screen);

        startActivity(intent);

    }

    private void showLoginDialog(Bundle savedInstanceState) {

        LayoutInflater mInflator = (LayoutInflater)getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View login_view = mInflator.inflate(R.layout.login, null);

        email = login_view.findViewById(R.id.email_login);

        password = login_view.findViewById(R.id.password_login);
        if (savedLoginState != null) {
            email.setText(savedLoginState.getString(EMAIL_STR, ""));
            password.setText(savedLoginState.getString(PASSWORD_STR, ""));
            savedLoginState = null;
        }
        AlertDialog.Builder dialog = new AlertDialog.Builder(MainActivity.this);

        dialog.setTitle("Login")
                .setView(login_view)
                .setPositiveButton("Submit", null)
                .setNeutralButton("Create Account", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialoginterface, int i) {

                        Intent intent = new Intent(MainActivity.this, create_acct.class);
                        startActivity(intent);
                    }
                });


        login_dialog = dialog.setCancelable(false).create();

        login_dialog.show();

        login_dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // Put your existing Submit button code here
                        email_str = email.getText().toString().trim();

                        password_str = password.getText().toString().trim();

                        if (email_str.isEmpty() || password_str.isEmpty()) {
                            Toast.makeText(MainActivity.this, "Enter both email and password", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!email_str.contains("@") || email_str.startsWith("@") || email_str.endsWith(".") || !email_str.substring(email_str.indexOf("@")).contains(".")){
                            Toast.makeText(getApplicationContext(), "Please enter a valid email address.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        auth.signInWithEmailAndPassword(email_str, password_str)
                                .addOnCompleteListener(MainActivity.this, new OnCompleteListener<AuthResult>() {
                                    @Override
                                    public void onComplete(@NonNull Task<AuthResult> task) {

                                        if (task.isSuccessful()) {
                                            // Sign in success, update UI with the signed-in user's information

                                            Toast.makeText(MainActivity.this, "Login Success", Toast.LENGTH_SHORT).show();
                                            login_dialog.dismiss();
                                            onStart();
                                        } else {

                                            // If sign in fails, display a message to the user.
                                            Toast.makeText(MainActivity.this, "Authentication failed.", Toast.LENGTH_SHORT).show();

                                        }
                                    }
                                });
                    }
                });








    }





    public void custom_session_btn(View view) {
        Intent intent = new Intent(getApplicationContext(), FocusSession.class);
        open_default_screen = false;
        intent.putExtra(OPEN_DEFAULT_SCREEN, open_default_screen);
        startActivity(intent);
    }

    public void records_btn(View view) {
        Intent intent = new Intent(getApplicationContext(), Records.class);
        startActivity(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();



        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {

            showLoginDialog(null);
            logout_btn.setVisibility(View.GONE);
            start_default_btn.setVisibility(View.GONE);
            records_btn.setVisibility(View.GONE);
            return;
        } else {

            logout_btn.setVisibility(View.VISIBLE);
        }

        dbHelper = new DatabaseOpenHelper(currentUser.getUid());

        dbHelper.hasDefaultConfig(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {

                    start_default_btn.setVisibility(View.VISIBLE);
                } else {
                    start_default_btn.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                start_default_btn.setVisibility(View.GONE);
            }
        });

        dbHelper.hasRecords(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {

                    records_btn.setVisibility(View.VISIBLE);
                    leaderboard_btn.setVisibility(View.VISIBLE);
                } else {
                    records_btn.setVisibility(View.GONE);
                    leaderboard_btn.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                records_btn.setVisibility(View.GONE);
            }
        });

        dbFeedback = FirebaseDatabase.getInstance().getReference("feedback");

        dbFeedback.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {

                    advice_btn.setVisibility(View.VISIBLE);

                } else {
                    advice_btn.setVisibility(View.GONE);

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });









    }



    @Override
    protected void onStop() {
        super.onStop();

        if (dbFeedback != null && feedbackListener != null) {
            dbFeedback.removeEventListener(feedbackListener);
        }

        if (login_dialog != null && login_dialog.isShowing()) {
            login_dialog.dismiss();
        }
    }




}