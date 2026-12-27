package cs477.gmu.p3_rchowdh6;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class advice_input_screen extends AppCompatActivity {

    static final String ADVICE = "ADVICE";

    private EditText adviceInput;
    private Button submitButton;


    String advice;

    String name;

    private DatabaseOpenHelper firebaseHelper;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_advice_input_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            finish();
            return;
        }
        createNotificationChannel();

        firebaseHelper = new DatabaseOpenHelper(user.getUid());

        adviceInput = findViewById(R.id.give_advice_input);
        submitButton = findViewById(R.id.submit_advice_btn);
        name = "";
        DatabaseReference db = FirebaseDatabase.getInstance().getReference().child(user.getUid());

        db.child("name").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    name = snapshot.getValue(String.class);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                advice = adviceInput.getText().toString().trim();

                if (advice.isEmpty()) {
                    return;
                }

                firebaseHelper.insertAdvice(user.getUid(), advice);


                addNotification(advice_input_screen.this, "advice_channel", name, advice);
                adviceInput.setText("");

                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
            }
        });

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                AlertDialog.Builder dialog = new AlertDialog.Builder(advice_input_screen.this);

                dialog.setTitle("Message")
                        .setIcon(R.drawable.ic_launcher_background)
                        .setMessage("Are you sure you want to leave?")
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



        if (savedInstanceState != null) {
            adviceInput.setText(savedInstanceState.getString(ADVICE));
        }


    }

    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is not in the Support Library.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Advice Channel";
            String description = "This is the advice channel";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("advice_channel", name, importance);
            channel.setDescription(description);

            channel.setSound(
                    Uri.parse("android.resource://" + getPackageName()
                            + "/" + R.raw.advice),
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
            );
            // Register the channel with the system. You can't change the importance
            // or other notification behaviors after this.
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void addNotification(Context context, String channelID, String name, String advice) {
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, channelID)
                        .setSmallIcon(R.drawable.thumbs_up)
                        .setContentTitle("Notification")
                        .setContentText("Thank you, " + name + "! Your advice was submitted.")
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText("Thank you, " + name +
                                        "! Your advice was submitted.\nCurrent advice: " + advice))
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

// Add as notification
        NotificationManager manager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify(0, builder.build());
    }

    @Override
    public void onSaveInstanceState(Bundle savedInstanceState) {

        savedInstanceState.putString(ADVICE, adviceInput.getText().toString());
        super.onSaveInstanceState(savedInstanceState);
    }
}