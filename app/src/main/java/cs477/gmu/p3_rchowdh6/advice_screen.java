package cs477.gmu.p3_rchowdh6;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class advice_screen extends AppCompatActivity {



    final static String SENDER_NAME = "name";
    final static String MESSAGE = "advice";
    static final String DATE_TIME = "timestamp";

    final static String[] displayColumns = { // Put in order for displaying
            SENDER_NAME,
            DATE_TIME,
            MESSAGE
    };

    ListView list;

    private DatabaseReference feedbackRef;
    private ValueEventListener feedbackListener;
    private List<Map<String, String>> feedbackList;
    public SimpleAdapter itemAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        setContentView(R.layout.activity_advice_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        feedbackRef = FirebaseDatabase.getInstance().getReference("feedback");

        feedbackList = new ArrayList<>();

        list = findViewById(R.id.advice_list);

        itemAdapter = new SimpleAdapter(this,
                feedbackList,
                R.layout.advice_layout,
                displayColumns,
                new int[]{R.id.user_name_label,
                        R.id.time_stamp_label,
                        R.id.advice
                }

        );

        list.setAdapter(itemAdapter);

        feedbackListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {


                if (snapshot.exists()) {
                    feedbackList.clear();


                    for (DataSnapshot snap : snapshot.getChildren()) {

                        Map<String, String> map = new HashMap<>();
                        map.put("adviceId", snap.getKey());
                        map.put(SENDER_NAME, getStringValue(snap, SENDER_NAME));
                        map.put(DATE_TIME, getTimestamp(snap, DATE_TIME));
                        map.put(MESSAGE, getStringValue(snap, MESSAGE));


                        feedbackList.add(map);
                    }
                    Collections.reverse(feedbackList);

                    itemAdapter.notifyDataSetChanged();


                    Collections.sort(feedbackList, new Comparator<Map<String, String>>() {
                        @Override
                        public int compare(Map<String, String> a, Map<String, String> b) {

                            String id_a = a.get("adviceId");
                            String id_b = b.get("adviceId");

                            long likes_a = snapshot.child(id_a).child("likes").getChildrenCount();
                            long dislikes_a = snapshot.child(id_a).child("dislikes").getChildrenCount();

                            long likes_b = snapshot.child(id_b).child("likes").getChildrenCount();
                            long dislikes_b = snapshot.child(id_b).child("dislikes").getChildrenCount();

                            long score_a = likes_a - dislikes_a;
                            long score_b = likes_b - dislikes_b;

                            return Long.compare(score_b, score_a);
                        }
                    });

                    itemAdapter.notifyDataSetChanged();

                }


            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }



        };

        feedbackRef.addValueEventListener(feedbackListener);

        list.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {

                Map<String, String> selectedAdvice = feedbackList.get(position);

                final String adviceId = selectedAdvice.get("adviceId");
                final String advice = selectedAdvice.get("advice");

                AlertDialog.Builder dialog = new AlertDialog.Builder(advice_screen.this);
                        dialog.setMessage("Did this advice help?\nAdvice: " + advice + "\n\nNote: advice that is most popular will move up the list")
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {

                                DatabaseReference adviceRef = feedbackRef.child(adviceId);

                                adviceRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                                        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

                                        if (snapshot.child("likes").hasChild(uid) || snapshot.child("dislikes").hasChild(uid)) {

                                            Toast.makeText(getApplicationContext(), "You have already rated this advice!", Toast.LENGTH_SHORT).show();

                                        } else {
                                            adviceRef.child("likes").child(uid).setValue(true);

                                            Toast.makeText(getApplicationContext(), "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                    }
                                });
                            }
                        })
                        .setNegativeButton("No", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                DatabaseReference adviceRef = feedbackRef.child(adviceId);

                                adviceRef.addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                                        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

                                        if (snapshot.child("likes").hasChild(uid) || snapshot.child("dislikes").hasChild(uid)) {

                                            Toast.makeText(getApplicationContext(), "You have already rated this advice!", Toast.LENGTH_SHORT).show();

                                        } else {
                                            adviceRef.child("dislikes").child(uid).setValue(true);

                                            Toast.makeText(getApplicationContext(), "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                    }
                                });
                            }
                        })
                        .show();

                return true;
            }
        });





        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                AlertDialog.Builder dialog = new AlertDialog.Builder(advice_screen.this);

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


    }

    private String getStringValue(DataSnapshot snap, String column) {

        Object value = snap.child(column).getValue();

        if (value == null) {
            return "";
        }

        return String.valueOf(value);
    }

    private String getTimestamp(DataSnapshot snap, String column) {
        Long time = snap.child(column).getValue(Long.class);

        SimpleDateFormat df = new SimpleDateFormat("MM/dd/yyyy hh:mm a", Locale.getDefault());
        Date date = new Date(time);

        return df.format(date);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (feedbackListener != null) {
            feedbackRef.removeEventListener(feedbackListener);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (feedbackListener != null) {
            feedbackRef.addValueEventListener(feedbackListener);
        }
    }

}

