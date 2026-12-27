package cs477.gmu.p3_rchowdh6;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FocusScreen extends AppCompatActivity {


    static final String FIRST_CHECK_KEY = "first_check_key";
    static final String FOCUS_MULTI_KEY = "focus_multi_key";
    static final String PENALTY_KEY = "penalty_key";
    static final String MIN_CHECK_KEY = "min_check_key";

    // This is for saveInstanceState
    static final String FOCUS_MULTI_VAL = "focus_multi_val";
    static final String PENALTY_VAL = "penalty_val";
    static final String MIN_CHECK_VAL = "min_check_val";

    static final String FIRST_CHECK_VALUE = "FIRST_CHECK_VALUE";
    static final String CURRENT_INTERVAL_VAL = "CURRENT_INTERVAL_VAL";
    static final String CURRENT_TIME_VAL = "CURRENT_TIME_VAL";
    static final String UNSUCCESSFUL_CHECKINS = "UNSUCCESSFUL_CHECKINS";
    static final String SUCCESSFUL_CHECKINS = "SUCCESSFUL_CHECKINS";
    static final String IS_SESSION_RUNNING = "IS_SESSION_RUNNING";
    static final String NEXT_CHECK_TIME = "NEXT_CHECK_TIME";
    long currentInterval = 0;
    long nextCheckTime = 0;
    int first_check_value;
    boolean sessionRunning;
    boolean timerScheduled = false;
    boolean focus = true;
    float multiplier;
    float penalty;

    // For DB initialization
    private DatabaseOpenHelper firebaseHelper;

    int min_check_value = 0;
    boolean blue = false;
    int unsuccessful_checkins = 0;
    int successful_checkins = 0;
    long currentTime = 0;
    ExecutorService executor = Executors.newSingleThreadExecutor();
    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_focus_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });





        Intent intent = getIntent();


        first_check_value = intent.getIntExtra(FIRST_CHECK_KEY, 0);
        penalty = intent.getFloatExtra(PENALTY_KEY, 0.5f);
        min_check_value = intent.getIntExtra(MIN_CHECK_KEY, 0);
        multiplier = intent.getFloatExtra(FOCUS_MULTI_KEY, 1f);

        currentInterval = first_check_value;
        currentTime = first_check_value;
        getOnBackPressedDispatcher().addCallback(this, callback);
        View screen = findViewById(R.id.main);

        blue = intent.getBooleanExtra("blue_background", false);


        if (savedInstanceState != null) {
            currentInterval = savedInstanceState.getLong(CURRENT_INTERVAL_VAL);

            currentTime = savedInstanceState.getLong(CURRENT_TIME_VAL);

            successful_checkins = savedInstanceState.getInt(SUCCESSFUL_CHECKINS);

            unsuccessful_checkins = savedInstanceState.getInt(UNSUCCESSFUL_CHECKINS);

            sessionRunning = savedInstanceState.getBoolean(IS_SESSION_RUNNING);

            nextCheckTime = savedInstanceState.getLong(NEXT_CHECK_TIME);

            first_check_value = savedInstanceState.getInt(FIRST_CHECK_VALUE);

            multiplier = savedInstanceState.getFloat(FOCUS_MULTI_VAL);

            penalty = savedInstanceState.getFloat(PENALTY_VAL);

            min_check_value = savedInstanceState.getInt(MIN_CHECK_VAL);

            if (sessionRunning) {
                session();
            }
        } else {

            session();
        }

        if (blue) {
            screen.setBackgroundColor(Color.BLUE);
        } else {
            screen.setBackgroundColor(Color.WHITE);
        }



        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );
    }

    @Override
    public void onSaveInstanceState(Bundle saveInstanceState) {
        saveInstanceState.putLong(CURRENT_INTERVAL_VAL, currentInterval);
        saveInstanceState.putLong(CURRENT_TIME_VAL, currentTime);
        saveInstanceState.putInt(SUCCESSFUL_CHECKINS, successful_checkins);
        saveInstanceState.putInt(UNSUCCESSFUL_CHECKINS, unsuccessful_checkins);
        saveInstanceState.putBoolean(IS_SESSION_RUNNING, sessionRunning);
        saveInstanceState.putLong(NEXT_CHECK_TIME, nextCheckTime);
        saveInstanceState.putInt(FIRST_CHECK_VALUE, first_check_value);
        saveInstanceState.putFloat(FOCUS_MULTI_VAL, multiplier);
        saveInstanceState.putFloat(PENALTY_VAL, penalty);
        saveInstanceState.putInt(MIN_CHECK_VAL, min_check_value);

        super.onSaveInstanceState(saveInstanceState);
    }
    public void sessionFocus() {

        MediaPlayer mediaPlayer = MediaPlayer.create(getApplicationContext(), R.raw.sound);
        mediaPlayer.start();

        View view = ((LayoutInflater)getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.custom_dialog, null);
        AlertDialog dialog = new AlertDialog.Builder(FocusScreen.this)
                .setView(view)
                .create();

        ImageButton img1 = view.findViewById(R.id.focus_choice);

        ImageButton img2 = view.findViewById(R.id.unfocus_choice);


        img1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                focus = true;
                if (focus) {
                    currentInterval = (int) (currentInterval * multiplier);
                    successful_checkins++;

                }

                if (currentInterval < min_check_value) {
                    currentInterval = min_check_value;
                }
                nextCheckTime = 0;
                dialog.dismiss();
                session();


            }
        });

        img2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                focus = false;
                if (!focus) {
                    if (penalty == 1f) {
                        currentInterval = first_check_value;
                    } else {
                        currentInterval = (int) (currentInterval * penalty);
                    }
                    unsuccessful_checkins++;
                }

                if (currentInterval < min_check_value) {
                    currentInterval = min_check_value;
                }
                nextCheckTime = 0;
                dialog.dismiss();
                session();
            }
        });

        dialog.show();






    }


    private void session() {

        sessionRunning = true;

        executor.execute(new Runnable() {
            @Override
            public void run() {
                // Background Thread works here

                if (nextCheckTime == 0) {
                    nextCheckTime = System.currentTimeMillis() + 1000 * currentInterval;
                }


                long length = nextCheckTime - System.currentTimeMillis();

                long startTime = System.currentTimeMillis();
                long timeSince = 0;
                while (timeSince < length) {
                    try { Thread.sleep(length - timeSince);
                    } catch (Exception e) {
                        return;
                    }
                    timeSince = System.currentTimeMillis() - startTime;
                }


                handler.post(new Runnable() {
                    @Override
                    public void run() {

                        sessionFocus();
                        // UI Thread works here. Post execute
                    }
                });
            }
        });
    }
    // Put thread flow here


    public void finish_session(View view) {
        sessionRunning = false;

        LocalDateTime now = LocalDateTime.now();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        String formattedDateTime = now.format(formatter);

        String firstCheckMinutes = String.format("%d seconds",first_check_value);

        String multi = String.format("%.2fx", multiplier);

        String pen = "Reset";
        if (first_check_value == 60) {
            firstCheckMinutes = String.format("%d minute",first_check_value / 60);
        }

        if (first_check_value == 120 || first_check_value == 180 || first_check_value == 240) {
            firstCheckMinutes = String.format("%d minutes",first_check_value / 60);
        }
        String minCheckMinutes = String.format("%d seconds", min_check_value);

        if (min_check_value == 60) {
            minCheckMinutes = String.format("%d minute", min_check_value / 60);
        }

        if (first_check_value == 120 || min_check_value == 180 || min_check_value == 240) {
            minCheckMinutes = String.format("%d minutes", min_check_value / 60);
        }

        if (penalty == 0.25f || penalty == 0.5f) {
            pen = String.format("%.2fx", penalty);
        }

        final String savedDateTime = formattedDateTime;
        final String savedFirstCheck = firstCheckMinutes;
        final String savedMulti = multi;
        final String savedPen = pen;
        final String savedMinCheck = minCheckMinutes;

        MediaPlayer mediaPlayer = MediaPlayer.create(getApplicationContext(), R.raw.congrats);
        mediaPlayer.start();

        AlertDialog.Builder dialog = new AlertDialog.Builder(FocusScreen.this);
        dialog.setTitle("")
                .setMessage("Congrats!")
                .setPositiveButton("Continue", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialoginterface, int i) {
                        firebaseHelper.insertRecord(savedDateTime, savedFirstCheck, savedMulti, savedPen, savedMinCheck, successful_checkins, unsuccessful_checkins);

                        // Insert into firebase
                        Intent intent = new Intent(FocusScreen.this, Records.class);

                        startActivity(intent);
                        finish();
                    }
                })

                .show();



    }



    OnBackPressedCallback callback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            AlertDialog.Builder dialog =
                    new AlertDialog.Builder(FocusScreen.this);

            dialog.setTitle("Message")
                    .setIcon(R.drawable.ic_launcher_background)
                    .setMessage("Are you sure you want to leave focus screen?")
                    .setNegativeButton("Cancel",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialoginterface, int i) {
                                    dialoginterface.cancel();
                                }
                            })
                    .setPositiveButton("Configuration Session",
                            new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialoginterface, int i) {
                                    finish();
                                }
                            }).show();
        }
    };


    @Override
    protected void onStart() {
        super.onStart();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();


        firebaseHelper = new DatabaseOpenHelper(user.getUid());

    }


    @Override
    protected void onDestroy() {
        executor.shutdownNow();

        super.onDestroy();


    }
}