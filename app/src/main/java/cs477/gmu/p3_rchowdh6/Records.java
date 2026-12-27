package cs477.gmu.p3_rchowdh6;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.SimpleCursorAdapter;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;


import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Records extends AppCompatActivity {

    final static String DATE_TIME = "date_time";
    final static String FIRST_CHECK_VALUE = "first_check_value";
    final static String MULTIPLIER = "multiplier";
    final static String PENALTY = "penalty";
    final static String MIN_CHECK_VALUE = "min_check_value";
    final static String SUCCESSFUL_CHECKINS = "successful_checkins";
    final static String UNSUCCESSFUL_CHECKINS = "unsuccessful_checkins";

    final static String[] displayColumns = {
            DATE_TIME,
            FIRST_CHECK_VALUE,
            MULTIPLIER,
            PENALTY,
            MIN_CHECK_VALUE,
            SUCCESSFUL_CHECKINS,
            UNSUCCESSFUL_CHECKINS
    };
    public ListView list;
    Button clear;

    private DatabaseOpenHelper firebaseHelper;
    private ValueEventListener recordsListener;

    private List<Map<String, String>> recordsList;
    public SimpleAdapter itemAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_records);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;


        });

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            finish();
            return;
        }



        firebaseHelper = new DatabaseOpenHelper(user.getUid());


        list = findViewById(R.id.record_list);
        clear = findViewById(R.id.clear_btn);

        recordsList = new ArrayList<>();

        itemAdapter = new SimpleAdapter(this,
                recordsList,
                R.layout.record_layout,
                displayColumns,
                new int[]{R.id.date_time_label,
                        R.id.first_check_value_label,
                        R.id.multiplier_label, R.id.penalty_label,
                        R.id.minimum_check_value_label,
                        R.id.successful_checkins_label,
                        R.id.unsuccessful_checkins_label
                }

        );

        list.setAdapter(itemAdapter);

        recordsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                recordsList.clear(); // Always clears so no duplicates exist

                for (DataSnapshot snap : snapshot.getChildren()) {

                    Map<String, String> map = new HashMap<>();
                    // Getting and adding records to the list for adapter
                    map.put("recordId", snap.getKey());
                    map.put(DATE_TIME, getStringValue(snap, DATE_TIME));
                    map.put(FIRST_CHECK_VALUE, getStringValue(snap, FIRST_CHECK_VALUE));
                    map.put(MULTIPLIER, getStringValue(snap, MULTIPLIER));
                    map.put(PENALTY, getStringValue(snap, PENALTY));
                    map.put(MIN_CHECK_VALUE, getStringValue(snap, MIN_CHECK_VALUE));
                    map.put(SUCCESSFUL_CHECKINS, getStringValue(snap, SUCCESSFUL_CHECKINS));
                    map.put(UNSUCCESSFUL_CHECKINS, getStringValue(snap, UNSUCCESSFUL_CHECKINS));

                    recordsList.add(map);
                }


                itemAdapter.notifyDataSetChanged();


            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        };

        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                AlertDialog.Builder dialog = new AlertDialog.Builder(Records.this);
                dialog.setTitle("Delete Record")

                        .setMessage("Are you sure you want to do this?")
                        .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialoginterface, int i) {
                                dialoginterface.cancel();
                            }
                        })
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialoginterface, int i) {
                                String recordId = recordsList.get(position).get("recordId");
                                firebaseHelper.deleteRecord(recordId);

                            }
                        })
                        .show();


                return true;
            }
        });

        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                firebaseHelper.clearAll();

            }
        });

        getOnBackPressedDispatcher().addCallback(this, callback);



        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );




    }

    private String getStringValue(DataSnapshot snap, String column) {

        Object value = snap.child(column).getValue();

        if (value == null) {
            return "";
        }

        return String.valueOf(value);
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (firebaseHelper != null && recordsListener != null) {

            firebaseHelper.readAllRecord(recordsListener);
        }





    }

    OnBackPressedCallback callback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            AlertDialog.Builder dialog =
                    new AlertDialog.Builder(Records.this);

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


    @Override
    protected void onStop() {
        super.onStop();

        if (firebaseHelper != null && recordsListener != null) {
            firebaseHelper.removeAllRecordsListener(recordsListener);
        }
    }
}