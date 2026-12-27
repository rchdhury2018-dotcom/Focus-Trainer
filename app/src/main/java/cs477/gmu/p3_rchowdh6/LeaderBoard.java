package cs477.gmu.p3_rchowdh6;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import java.util.Collections;

import java.util.List;


public class LeaderBoard extends AppCompatActivity {

    private DatabaseReference db;

    private FirebaseAuth auth;

    private FirebaseUser user_id;

    private Integer first_check_val;

    private Integer min_check_val;

    private Float multiplier;

    private Float penalty;

    TextView rank_number;

    TextView total_user_label;

    Button home_screen_btn;

    Button feedBackBtn;

    List<PlayerScore> list;
    private boolean wasEligible = false;

    static final String ELIGIBLE = "ELIGIBLE";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leader_board);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });



        auth = FirebaseAuth.getInstance();

        user_id = auth.getCurrentUser();

        db = FirebaseDatabase.getInstance().getReference();

        rank_number = findViewById(R.id.rank_number_label);
        total_user_label = findViewById(R.id.total_user_label);
        home_screen_btn = findViewById(R.id.home_screen_btn);
        feedBackBtn = findViewById(R.id.advice_btn);

        list = new ArrayList<>();

        feedBackBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), advice_input_screen.class);
                startActivity(intent);
            }
        });

        home_screen_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder dialog = new AlertDialog.Builder(LeaderBoard.this);

                dialog.setTitle("Message")
                        .setIcon(R.drawable.ic_launcher_background)
                        .setMessage("Are you sure you want to leave?\n\nYou are eligible to give advice if you are currently ranked in the top 3 or have previously held a top-3 rank.")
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
        });
        db.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();

                if (snapshot.exists()) {

                    for (DataSnapshot snap : snapshot.getChildren()) {
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                        DataSnapshot records = snap.child("records");

                        DataSnapshot latest_record = null;
                        LocalDateTime latest_time = null;
                        for (DataSnapshot record: records.getChildren()) {

                            String dateTime = record.child("date_time").getValue(String.class);

                            if (dateTime != null) {
                                LocalDateTime time = LocalDateTime.parse(dateTime, formatter);

                                if (latest_time == null || time.isAfter(latest_time)) {
                                    latest_time = time;
                                    latest_record = record;

                                }
                            }
                        }

                        if (latest_record != null) {

                            String firstCheckStr = latest_record.child("first_check_value").getValue(String.class);
                            if (firstCheckStr.contains("minutes")) {
                                first_check_val = Integer.parseInt(firstCheckStr.replace(" minutes", "")) * 60;
                            } else if (firstCheckStr.contains("minute")) {
                                first_check_val = Integer.parseInt(firstCheckStr.replace(" minute", "")) * 60;
                            } else if (firstCheckStr.contains("seconds")){
                                first_check_val = Integer.parseInt(firstCheckStr.replace(" seconds", ""));

                            }

                            String minStr =  latest_record.child("min_check_value").getValue(String.class);


                            if (minStr.contains("seconds")) {
                                min_check_val = Integer.parseInt(minStr.replace(" seconds", ""));
                            } else if (minStr.contains("minutes")) {
                                min_check_val = Integer.parseInt(minStr.replace(" minutes", "")) * 60;
                            } else if (minStr.contains("minute")){
                                min_check_val = Integer.parseInt(minStr.replace(" minute", "")) * 60;

                            }
                            String penaltyStr = latest_record.child("penalty").getValue(String.class).replace("x", "");


                            if (penaltyStr.equals("Reset")) {
                                penalty = (float)first_check_val;
                            } else {
                                penalty = Float.parseFloat(penaltyStr);
                            }


                            multiplier = Float.parseFloat(latest_record.child("multiplier").getValue(String.class).replace("x", ""));

                            String user_id = snap.getKey();

                            Integer successful = latest_record.child("successful_checkins").getValue(Integer.class);
                            Integer unsuccessful = latest_record.child("unsuccessful_checkins").getValue(Integer.class);

                            if (successful != null && unsuccessful != null) {

                                double difficulty = Math.sqrt((double) first_check_val / 60) * Math.sqrt(1.0 / penalty) * Math.sqrt(multiplier) * Math.sqrt((double) first_check_val / min_check_val);
                                double score = (successful - 2 * unsuccessful) * difficulty;
                                list.add(new PlayerScore(user_id, score));

                            }

                        }




                    }
                }

                Collections.sort(list);


                int count = 1;
                for (int i = 0; i < list.size(); i++) {
                    if (list.get(i).user_id.equals(user_id.getUid())) {
                        break;
                    }
                    count++;
                }


                rank_number.setText("#" + count);

                total_user_label.setText("out of " + list.size());

                if (count >= 1 && count <= 3) {
                    wasEligible = true;
                }

                if (wasEligible) {
                    feedBackBtn.setVisibility(View.VISIBLE);
                } else {
                    feedBackBtn.setVisibility(View.GONE);
                }



            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {


            }
        });

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                AlertDialog.Builder dialog = new AlertDialog.Builder(LeaderBoard.this);

                dialog.setTitle("Message")
                        .setIcon(R.drawable.ic_launcher_background)
                        .setMessage("Are you sure you want to leave?\n\nYou are eligible to give advice if you are currently ranked in the top 3 or have previously held a top-3 rank.")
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
            wasEligible = savedInstanceState.getBoolean(ELIGIBLE);
        }

    }

    @Override
    public void onSaveInstanceState(Bundle savedInstanceState) {
        savedInstanceState.putBoolean(ELIGIBLE, wasEligible);
        super.onSaveInstanceState(savedInstanceState);
    }




}