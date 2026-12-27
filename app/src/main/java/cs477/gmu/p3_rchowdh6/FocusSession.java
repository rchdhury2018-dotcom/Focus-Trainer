package cs477.gmu.p3_rchowdh6;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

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
import com.google.firebase.database.ValueEventListener;

public class FocusSession extends AppCompatActivity {

    boolean default_config_check = false;

    boolean set_bg = false;
    int first_check_value = 0;
    float focus_multi_value = 0;
    float penalty_value = 0;
    int min_check_value = 0;

    long currentInterval = 0;
    long currentTime = 0;

    static final String DEFAULT_CONFIG_CHECK = "DEFAULT_CONFIG_CHECK";
    static final String FIRST_CHECK_OUTCOME = "FIRST_CHECK_OUTCOME";
    static final String MULTI_TIME_OUTCOME = "MULTI_TIME_OUTCOME";
    static final String PENALTY_OUTCOME = "PENALTY_OUTCOME";
    static final String MIN_CHECK_OUTCOME = "MIN_CHECK_OUTCOME";

    static final String BACKGROUND_CONFIG = "BACKGROUND_CONFIG";
    private DatabaseOpenHelper firebaseHelper;

    CheckBox toggle;
    RadioGroup radioGroupFirstCheck;
    RadioGroup radioGroupMultiTime;
    RadioGroup radioGroupPenalties;
    RadioGroup radioGroupMinCheck;

    TextView sample_schedule;

    Button start_session;

    CheckBox saving_config;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_focus_session);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        toggle = findViewById(R.id.background_toggle);

        radioGroupFirstCheck = findViewById(R.id.first_check_options);
        radioGroupPenalties = findViewById(R.id.unfocused_penalty_options);
        radioGroupMultiTime = findViewById(R.id.focus_multiplier_options);
        radioGroupMinCheck = findViewById(R.id.minimum_check_options);



        start_session = findViewById(R.id.start_session_btn);

        saving_config = findViewById(R.id.save_default);

        saving_config.setChecked(false);

        saving_config.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                default_config_check = isChecked;
            }
        });

        toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                set_bg = isChecked;

            }
        });

        getOnBackPressedDispatcher().addCallback(this, callback);




        if (savedInstanceState != null) {
            radioGroupFirstCheck.check(savedInstanceState.getInt(FIRST_CHECK_OUTCOME));
            int selected;
            selected = radioGroupFirstCheck.getCheckedRadioButtonId();

            if (selected == R.id.fifteen_sec_btn) {
                first_check_value = 15;
            } else if (selected == R.id.one_min_btn) {
                first_check_value = 60;
            } else if (selected == R.id.two_min_btn) {
                first_check_value = 120;
            } else if (selected == R.id.three_min_btn) {
                first_check_value = 180;
            }

            radioGroupMultiTime.check(savedInstanceState.getInt(MULTI_TIME_OUTCOME));

            selected = radioGroupMultiTime.getCheckedRadioButtonId();

            if (selected == R.id.one_times) {
                focus_multi_value = 1.0f;
            } else if (selected == R.id.one_point_five_times) {
                focus_multi_value = 1.5f;
            } else if (selected == R.id.two_times) {
                focus_multi_value = 2.0f;
            } else if (selected == R.id.four_times) {
                focus_multi_value = 4.0f;
            }


            radioGroupPenalties.check(savedInstanceState.getInt(PENALTY_OUTCOME));
            selected = radioGroupPenalties.getCheckedRadioButtonId();

            if (selected == R.id.reset_penalty) {
                penalty_value = 1.0f;
            } else if (selected == R.id.zero_point_twenty_five_penalty) {
                penalty_value = 0.25f;
            } else if (selected == R.id.zero_point_five_penalty) {
                penalty_value = 0.5f;
            }

            radioGroupMinCheck.check(savedInstanceState.getInt(MIN_CHECK_OUTCOME));
            selected = radioGroupMinCheck.getCheckedRadioButtonId();

            if (selected == R.id.minimum_fifteen_seconds) {
                min_check_value = 15;
            } else if (selected == R.id.minimum_thirty_seconds) {
                min_check_value = 30;
            } else if (selected == R.id.minimum_one_minute) {
                min_check_value = 60;
            } else if (selected == R.id.minimum_first_check) {
                min_check_value = first_check_value;
            }

            default_config_check = savedInstanceState.getBoolean(DEFAULT_CONFIG_CHECK);
            toggle.setChecked(savedInstanceState.getBoolean(BACKGROUND_CONFIG));
            saving_config.setChecked(default_config_check);

        }
        sample_schedule = findViewById(R.id.sample_schedule);
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );
    }
    @Override
    public void onSaveInstanceState(Bundle savedInstanceState) {

        savedInstanceState.putInt(FIRST_CHECK_OUTCOME, radioGroupFirstCheck.getCheckedRadioButtonId());
        savedInstanceState.putInt(MIN_CHECK_OUTCOME, radioGroupMinCheck.getCheckedRadioButtonId());
        savedInstanceState.putInt(PENALTY_OUTCOME, radioGroupPenalties.getCheckedRadioButtonId());
        savedInstanceState.putInt(MULTI_TIME_OUTCOME, radioGroupMultiTime.getCheckedRadioButtonId());
        savedInstanceState.putBoolean(DEFAULT_CONFIG_CHECK, default_config_check);
        savedInstanceState.putBoolean(BACKGROUND_CONFIG, set_bg);
        super.onSaveInstanceState(savedInstanceState);
    }

    public void first_check_options(View view) {

        boolean checked = ((RadioButton)view).isChecked();
        int button = view.getId();

        if(button == R.id.fifteen_sec_btn && checked) {
            first_check_value = 15;
        }
        else if(button == R.id.one_min_btn && checked)
        {
            first_check_value = 60;
        }
        else if(button == R.id.two_min_btn && checked)
        {
            first_check_value = 120;
        }
        else if(button == R.id.three_min_btn && checked)
        {
            first_check_value = 180;
        }
        update_directly();
    }
    public void focus_mult_options(View view) {

        boolean checked = ((RadioButton)view).isChecked();
        int button = view.getId();

        if(button == R.id.one_times && checked) {
            focus_multi_value = 1f;
        }
        else if(button == R.id.one_point_five_times && checked)
        {
            focus_multi_value = 1.5f;
        }
        else if(button == R.id.two_times && checked)
        {
            focus_multi_value = 2f;
        }
        else if(button == R.id.four_times && checked)
        {
            focus_multi_value = 4f;
        }
        update_directly();

    }
    public void unfocused_penalty_options(View view) {

        boolean checked = ((RadioButton)view).isChecked();
        int button = view.getId();

        if(button == R.id.reset_penalty && checked) {

            if (radioGroupFirstCheck.getCheckedRadioButtonId() == -1) {
                Toast.makeText(getApplicationContext(), "Enter First Check-in value", Toast.LENGTH_SHORT).show();
                return;
            }
            penalty_value = 1;

            currentInterval = first_check_value;

        }
        else if(button == R.id.zero_point_twenty_five_penalty && checked) {
            penalty_value = 0.25f;
        }
        else if(button == R.id.zero_point_five_penalty && checked) {
            penalty_value = 0.5f;
        }
        update_directly();

    }



    public void minimum_check_options(View view) {

        boolean checked = ((RadioButton)view).isChecked();
        int button = view.getId();

        if(button == R.id.minimum_fifteen_seconds && checked)
        {
            min_check_value = 15;
        }
        else if(button == R.id.minimum_thirty_seconds && checked)
        {
            min_check_value = 30;
        }
        else if(button == R.id.minimum_one_minute && checked)
        {
            min_check_value = 60;
        }
        else if(button == R.id.minimum_first_check && checked)
        {
            if (first_check_value == 0) {
                Toast.makeText(getApplicationContext(), "Enter First Check-in value", Toast.LENGTH_SHORT).show();
                return;
            }
            min_check_value = first_check_value;
        }
        update_directly();

    }

    public void start_session(View view) {


        if (default_config_check) {
            firebaseHelper.insertConfiguration(first_check_value, focus_multi_value, penalty_value, min_check_value);
        }
        if (radioGroupFirstCheck.getCheckedRadioButtonId() == -1) {
            Toast.makeText(getApplicationContext(), "Select First Check", Toast.LENGTH_SHORT).show();
            return;
        }
        if (radioGroupMultiTime.getCheckedRadioButtonId() == -1) {
            Toast.makeText(getApplicationContext(), "Select Focus Multiplier", Toast.LENGTH_SHORT).show();
            return;
        }
        if (radioGroupMinCheck.getCheckedRadioButtonId() == -1) {
            Toast.makeText(getApplicationContext(), "Select Minimum Check-in", Toast.LENGTH_SHORT).show();
            return;
        }
        if (radioGroupPenalties.getCheckedRadioButtonId() == -1) {
            Toast.makeText(getApplicationContext(), "Select Unfocussed Penalty", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(getApplicationContext(), FocusScreen.class);
        intent.putExtra(FocusScreen.FIRST_CHECK_KEY, first_check_value);
        intent.putExtra(FocusScreen.FOCUS_MULTI_KEY, focus_multi_value);
        intent.putExtra(FocusScreen.MIN_CHECK_KEY, min_check_value);
        intent.putExtra(FocusScreen.PENALTY_KEY, penalty_value);
        intent.putExtra("blue_background", toggle.isChecked());

        startActivity(intent);

    }

    private void update_directly() {
        if (radioGroupFirstCheck.getCheckedRadioButtonId() == -1) {
            return;
        }
        if (radioGroupMultiTime.getCheckedRadioButtonId() == -1) {
            return;
        }
        if (radioGroupMinCheck.getCheckedRadioButtonId() == -1) {
            return;
        }
        if (radioGroupPenalties.getCheckedRadioButtonId() == -1) {
            return;
        }

        currentInterval = first_check_value;
        currentTime = first_check_value;

        String schedule = "------Sample Schedule------\n";


        schedule += "Check 1\t";
        schedule += "Time: " + formatTime(currentTime) + "\t";
        schedule += "Result: Focused\t";

        currentInterval = (int)(currentInterval * focus_multi_value);
        if (currentInterval < min_check_value) {
            currentInterval = min_check_value;
        }


        schedule += "Next interval: " + formatTime(currentInterval) + "\n";


        currentTime += currentInterval;

        schedule += "Check 2\t";
        schedule += "Time: " + formatTime(currentTime) + "\t";
        schedule += "Result: Focused\t";

        currentInterval = (int)(currentInterval * focus_multi_value);
        if (currentInterval < min_check_value) {
            currentInterval = min_check_value;
        }

        schedule += "Next interval: " + formatTime(currentInterval) + "\n";


        currentTime += currentInterval;

        schedule += "Check 3\t";
        schedule += "Time: " + formatTime(currentTime) + "\t";
        schedule += "Result: Not Focused\t";

        currentInterval = (int)(currentInterval * penalty_value);
        if (currentInterval < min_check_value) {
            currentInterval = min_check_value;
        }

        schedule += "Next interval: " + formatTime(currentInterval) + "\n";








        sample_schedule.setText(schedule);
    }

    private String formatTime(long seconds) {
        long minute = seconds / 60;
        long sec = seconds % 60;

        return String.format("%d min %ds", minute, sec);
    }

    OnBackPressedCallback callback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            AlertDialog.Builder dialog =
                    new AlertDialog.Builder(FocusSession.this);

            dialog.setTitle("Message")
                    .setIcon(R.drawable.ic_launcher_background)
                    .setMessage("Are you sure you want to leave focus screen?")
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
                            }).show();
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        Intent intent = getIntent();
        boolean screen = intent.getBooleanExtra(MainActivity.OPEN_DEFAULT_SCREEN, false);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {
            firebaseHelper = new DatabaseOpenHelper(user.getUid());
        }
        if (firebaseHelper != null && screen) {

            firebaseHelper.hasDefaultConfig(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    if (snapshot.exists()) {
                        first_check_value = snapshot.child("first_check_value").getValue(Integer.class);

                        focus_multi_value = snapshot.child("multiplier").getValue(Float.class);

                        penalty_value = snapshot.child("penalty").getValue(Float.class);

                        min_check_value = snapshot.child("min_check_value").getValue(Integer.class);

                        if (first_check_value == 15) {
                            radioGroupFirstCheck.check(R.id.fifteen_sec_btn);
                        } else if (first_check_value == 60) {
                            radioGroupFirstCheck.check(R.id.one_min_btn);
                        } else if (first_check_value == 120) {
                            radioGroupFirstCheck.check(R.id.two_min_btn);
                        } else if (first_check_value == 180) {
                            radioGroupFirstCheck.check(R.id.three_min_btn);
                        }



                        if (focus_multi_value == 1f) {
                            radioGroupMultiTime.check(R.id.one_times);
                        } else if (focus_multi_value == 1.5f) {
                            radioGroupMultiTime.check(R.id.one_point_five_times);
                        } else if (focus_multi_value == 2f) {
                            radioGroupMultiTime.check(R.id.two_times);
                        } else if (focus_multi_value == 4f) {
                            radioGroupMultiTime.check(R.id.four_times);
                        }


                        if (penalty_value == 1.0f) {
                            radioGroupPenalties.check(R.id.reset_penalty);
                        } else if (penalty_value == 0.25f) {
                            radioGroupPenalties.check(R.id.zero_point_twenty_five_penalty);
                        } else if (penalty_value == 0.5f) {
                            radioGroupPenalties.check(R.id.zero_point_five_penalty);
                        }



                        if (min_check_value == 15) {
                            radioGroupMinCheck.check(R.id.minimum_fifteen_seconds);
                        } else if (min_check_value == 30) {
                            radioGroupMinCheck.check(R.id.minimum_thirty_seconds);
                        } else if (min_check_value == 60) {
                            radioGroupMinCheck.check(R.id.minimum_one_minute);
                        } else if (min_check_value == first_check_value) {
                            radioGroupMinCheck.check(R.id.minimum_first_check);
                        }

                    }


                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(getApplicationContext(), "Configuration could not load", Toast.LENGTH_SHORT).show();
                }
            });







        }

    }




}