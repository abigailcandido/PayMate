package com.example.paymate;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.blogspot.atifsoftwares.animatoolib.Animatoo;
import com.example.paymate.models.UserModel;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

public class Register extends AppCompatActivity {
    TextView txtSignIn,txtEmployeeID;
    Button btnSignUp,btnGenerate;
    String full_name,first,initial,last,employeeID="none",salary,hired,password,confirm_pass;
    EditText editFirst,editInitial,editLast,editSalary,editHired,editPassword,editConfirmPassword;
    Vibrator vibrator;
    Dialog loadingDialog,msgDialog;
    FirebaseDatabase db;
    DatabaseReference userDatabase;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this,R.color.white));
        setContentView(R.layout.register_layout);


        txtSignIn = (TextView) findViewById(R.id.txtSignIn);

        btnSignUp = (Button) findViewById(R.id.btnSignUp);
        btnGenerate = (Button) findViewById(R.id.btnGenerate);

        editFirst = (EditText) findViewById(R.id.editFirst);
        txtEmployeeID = (TextView) findViewById(R.id.txtEmployeeID);
        editInitial= (EditText) findViewById(R.id.editInitial);
        editLast = (EditText) findViewById(R.id.editLast);
        editSalary = (EditText) findViewById(R.id.editSalary);
        editHired = (EditText) findViewById(R.id.editHired);
        editPassword = (EditText) findViewById(R.id.editPassword);
        editConfirmPassword = (EditText) findViewById(R.id.editConfirm);


        db = FirebaseDatabase.getInstance();
        userDatabase = db.getReference("UserAccount");


        FirebaseApp.initializeApp(this);

        vibrator = (Vibrator)getSystemService(VIBRATOR_SERVICE);


        loadingDialog = new Dialog(this);
        msgDialog = new Dialog(this);

        txtSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(Register.this, Login.class);
                startActivity(intent);
                Animatoo.animateSwipeRight(Register.this);
                finish();
            }
        });

        btnSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                if(isValidSignUpDetails()){
                    signUp();
                }
            }
        });
        btnGenerate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                last = editLast.getText().toString().trim();
                first = editFirst.getText().toString().trim();
                initial = editInitial.getText().toString().trim();
                if (first.isEmpty()) {
                    showToast("Please input your first name");
                } else if (initial.isEmpty()) {
                    showToast("Please input your middle initial");
                }else if (last.isEmpty()) {
                    showToast("Please input your last name");
                }else{
                    // Generate the unique ID
                    String uniqueID = generateUniqueID(first, initial, last);
                    txtEmployeeID.setText("ID: "+uniqueID);
                    employeeID = uniqueID;
                }

            }
        });


    }

    private String generateUniqueID(String first, String initial, String last) {
        // Get the first letter of the first name, middle initial, and first letter of the last name
        String prefix = (first.substring(0, 1) + initial.substring(0, 1) + last.substring(0, 1)).toUpperCase();

        // Generate a random 5-digit number
        int randomNumber = (int) (Math.random() * 90000) + 10000; // Ensures a 5-digit number

        // Combine prefix and random number to form the unique ID
        return prefix + randomNumber;
    }

    private void signUp(){
        showLoadingDialog();

        Query checkUser = userDatabase.orderByChild("name").equalTo(full_name);
        checkUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    loadingDialog.dismiss();
                    showToast("Employee already existed, please try another.");
                }
                else {
                    @SuppressLint("SimpleDateFormat") SimpleDateFormat dateFormat1 = new SimpleDateFormat("EEE, MMM d, yyyy");
                    @SuppressLint("SimpleDateFormat") SimpleDateFormat timeFormat1 = new SimpleDateFormat("hh:mm a");
                    String date_now = dateFormat1.format(new Date());
                    String time_now = timeFormat1.format(new Date());
                    String timeStamp = String.valueOf(System.currentTimeMillis());

                    String finalInitial = initial.substring(0, 1).toUpperCase();

                    UserModel userModel = new UserModel(full_name,first,finalInitial,last,employeeID,salary,hired,password,"user",date_now+" | "+time_now,timeStamp);
                    userDatabase.child(employeeID).setValue(userModel);
                    loadingDialog.dismiss();
                    showMessageDialog();

                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showToast("Something went wrong.");
                loadingDialog.dismiss();
            }
        });

    }
    private void showMessageDialog() {
        msgDialog.setContentView(R.layout.message_dialog);
        msgDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        msgDialog.setCancelable(false);
        TextView txt_msg = msgDialog.findViewById(R.id.txt_msg);
        Button btn_close = msgDialog.findViewById(R.id.btn_close);
        txt_msg.setText("Account created successfully");

        btn_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(Register.this, Login.class);
                startActivity(intent);
                Animatoo.animateSwipeRight(Register.this);
                finish();
            }
        });
        msgDialog.show();
    }

    private void showLoadingDialog() {
        loadingDialog.setContentView(R.layout.loading_dialog);
        loadingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        loadingDialog.setCancelable(false);
        TextView progress_text = loadingDialog.findViewById(R.id.progress_text);
        progress_text.setText("Creating account");
        progress_text.setTextSize(21);

        loadingDialog.show();
    }


    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }
    private Boolean isValidSignUpDetails() {
        last = editLast.getText().toString().trim();
        first = editFirst.getText().toString().trim();
        initial = editInitial.getText().toString().trim();
        full_name = first + " " + initial + ". " + last;
        salary = editSalary.getText().toString().trim();
        hired = editHired.getText().toString().trim();
        password = editPassword.getText().toString().trim();
        confirm_pass = editConfirmPassword.getText().toString().trim();

        if (first.isEmpty()) {
            showToast("Please input your first name");
            return false;
        } else if (initial.isEmpty()) {
            showToast("Please input your middle initial");
            return false;
        }else if (last.isEmpty()) {
            showToast("Please input your last name");
            return false;
        }else if (employeeID.equals("none")) {
            showToast("Please generate your employee ID");
            return false;
        }else if (salary.isEmpty()) {
            showToast("Please input your basic salary");
            return false;
        }
        else if (hired.isEmpty()) {
            showToast("Please input date hired");
            return false;
        }else if (!isValidDateFormat(hired)) {
            showToast("Invalid date format. Please use MM/DD/YYYY.");
            return false;
        }else if (password.isEmpty()) {
            showToast("Please input your password");
            return false;
        } else if (password.length() < 8) {
            showToast("Password must be at least 8 characters long");
            return false;
        } else if (confirm_pass.isEmpty()) {
            showToast("Please confirm your password");
            return false;
        } else if (!confirm_pass.equals(password)) {
            showToast("Passwords do not match");
            return false;
        } else {
            return true;
        }
    }

    private boolean isValidDateFormat(String date) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
        dateFormat.setLenient(false); // Ensures strict parsing
        try {
            dateFormat.parse(date);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        vibrator.vibrate(80);
        Intent intent = new Intent(Register.this, Login.class);
        startActivity(intent);
        Animatoo.animateSwipeRight(Register.this);
        finish();
    }
}