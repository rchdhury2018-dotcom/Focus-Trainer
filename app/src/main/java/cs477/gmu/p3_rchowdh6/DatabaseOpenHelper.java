package cs477.gmu.p3_rchowdh6;


import android.app.Activity;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class DatabaseOpenHelper {

    private final DatabaseReference userRef;
    private final DatabaseReference recordsRef;
    private final DatabaseReference configRef;


    public DatabaseOpenHelper(String user_id) {
        userRef = FirebaseDatabase.getInstance().getReference(user_id);

        recordsRef = userRef.child("records");
        configRef = userRef.child("configurations");
    }




    public void hasDefaultConfig(ValueEventListener listener) {
        configRef.child("default").addValueEventListener(listener);

    }

    public void hasRecords(ValueEventListener listener) {
        recordsRef.addValueEventListener(listener);
    }




    public void insertConfiguration(int first_check_value, float multiplier, float penalty, int min_check_value) {

        Map<String, Object> map = new HashMap<>();

        map.put("first_check_value", first_check_value);
        map.put("multiplier", multiplier);
        map.put("penalty", penalty);
        map.put("min_check_value", min_check_value);

        configRef.child("default").setValue(map);

    }



    public String insertRecord(String date_time, String first_check_value, String multiplier, String penalty, String min_check_value, int successful_checkins, int unsuccessful_checkins) {

        String recordId = recordsRef.push().getKey();

        if (recordId == null) {
            return null;
        }

        Map<String, Object> values = new HashMap<>();

        values.put("date_time", date_time);
        values.put("first_check_value", first_check_value);
        values.put("multiplier", multiplier);
        values.put("penalty", penalty);
        values.put("min_check_value", min_check_value);
        values.put("successful_checkins", successful_checkins);
        values.put("unsuccessful_checkins", unsuccessful_checkins);

        recordsRef.child(recordId).setValue(values);

        return recordId;
    }

    public void insertAdvice(String uid, String val) {

        DatabaseReference feedbackRef = FirebaseDatabase.getInstance().getReference().child("feedback");

        String adviceId = feedbackRef.push().getKey();

        userRef.child("name").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.getValue(String.class);
                Map<String, Object> values = new HashMap<>();

                values.put("name", name);
                values.put("advice", val);
                values.put("timestamp", System.currentTimeMillis());

                feedbackRef.child(adviceId).setValue(values).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {

                        } else {

                        }
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


    }

    public void hasFeedback(ValueEventListener listener) {
        DatabaseReference feedbackRef = FirebaseDatabase.getInstance().getReference().child("feedback");

        feedbackRef.addValueEventListener(listener);
    }

    public void deleteRecord(String recordId) {
        recordsRef.child(recordId).removeValue();
    }

    public void readAllRecord(ValueEventListener listener) {
        recordsRef.addValueEventListener(listener);
    }



    public void updateRecord(String recordId, String date_time, String first_check_value, float multiplier, float penalty, int min_check_value, int successful_checkins, int unsuccessful_checkins) {
        Map<String, Object> values = new HashMap<>();

        values.put("date_time", date_time);
        values.put("first_check_value", first_check_value);
        values.put("multiplier", multiplier);
        values.put("penalty", penalty);
        values.put("min_check_value", min_check_value);
        values.put("successful_checkins", successful_checkins);
        values.put("unsuccessful_checkins", unsuccessful_checkins);

        recordsRef.child(recordId).updateChildren(values);

    }

    public void clearAll() {
        recordsRef.removeValue();
    }

    public void removeAllRecordsListener(ValueEventListener listener) {
        recordsRef.removeEventListener(listener);
    }


}

