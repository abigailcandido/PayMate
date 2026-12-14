package com.example.paymate;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Vibrator;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.blogspot.atifsoftwares.animatoolib.Animatoo;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;


public class Login extends AppCompatActivity {
    TextView txtSignUp;
    Button btnSignIn;
    EditText editUsername,editPassword;
    private long backPressedTime;
    private Toast backToast;
    Vibrator vibrator;
    Dialog loadingDialog,msgDialog,dialog;
    FirebaseDatabase db;
    DatabaseReference userDatabase;





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this,R.color.white));
        setContentView(R.layout.login_layout);

        txtSignUp = (TextView) findViewById(R.id.txtSignUp);


        btnSignIn = (Button) findViewById(R.id.btnSignIn);
        editUsername = (EditText) findViewById(R.id.editUsername);
        editPassword = (EditText) findViewById(R.id.editPassword);

        vibrator = (Vibrator)getSystemService(VIBRATOR_SERVICE);





        db = FirebaseDatabase.getInstance();
        userDatabase = db.getReference("UserAccount");
        FirebaseApp.initializeApp(this);



        loadingDialog = new Dialog(this);
        msgDialog = new Dialog(this);
        dialog = new Dialog(this);

        txtSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);

                Intent intent = new Intent(Login.this, Register.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(Login.this);
                finish();

            }
        });

        btnSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                if (!validateUsername() | !validatePassword()) {
                    return;
                } else {
                    if(!isConnected(Login.this)){
                        showToast("Please check your Internet connection.");
                    }
                    else{
                        loginAccount();                    }
                }


            }
        });



    }








    private void loginAccount(){
        String userEnteredUsername = editUsername.getText().toString().trim();
        String userEnteredPassword = editPassword.getText().toString().trim();
        String Admin = "admin";
        showLoadingDialog();

        if(userEnteredUsername.equals(Admin) && userEnteredPassword.equals(Admin)){
            loadingDialog.dismiss();
            Intent intent = new Intent(Login.this, AdminDashboard.class);
            startActivity(intent);
            finish();
        }else {
            DatabaseReference reference = FirebaseDatabase.getInstance().getReference("UserAccount");
            Query checkUser = reference.orderByChild("employeeID").equalTo(userEnteredUsername);
            checkUser.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if(dataSnapshot.exists()){

                        String passwordFromDB = dataSnapshot.child(userEnteredUsername).child("password").getValue(String.class);

                        if(passwordFromDB.equals(userEnteredPassword)){

                            loadingDialog.dismiss();
                            showToast("Loading user data");
                            Intent intent = new Intent(Login.this, UserDashboard.class);
                            intent.putExtra("employeeID", userEnteredUsername);
                            startActivity(intent);
                            finish();
                            editUsername.setText("");
                            editPassword.setText("");
                        }
                        else{
                            loadingDialog.dismiss();
                            editPassword.setError("Wrong password");
                            editPassword.requestFocus();
                        }

                    } else{
                        loadingDialog.dismiss();
                        editUsername.setError("No User Found");
                        editUsername.requestFocus();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    loadingDialog.dismiss();
                    showToast("Something went wrong.");

                }
            });
        }


    }

    private Boolean validateUsername(){
        String val = editUsername.getText().toString().trim();
        if (val.isEmpty()){
            editUsername.setError("Field cannot be empty");
            return false;
        } else {
            editUsername.setError(null);
            return true;
        }
    }
    private Boolean validatePassword(){
        String val = editPassword.getText().toString().trim();
        if (val.isEmpty()){
            editPassword.setError("Field cannot be empty");
            return false;
        } else {
            editPassword.setError(null);
            return true;
        }
    }
    private boolean isConnected(Login login) {
        ConnectivityManager connectivityManager = (ConnectivityManager) login.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo wifiConn = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        NetworkInfo mobileConn = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);

        if((wifiConn != null && wifiConn.isConnected()) || (mobileConn != null && mobileConn.isConnected())){
            return true;
        }
        else{
            return false;
        }
    }
    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }
    private void showLoadingDialog() {
        loadingDialog.setContentView(R.layout.loading_dialog);
        loadingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        loadingDialog.setCancelable(false);
        TextView progress_text = loadingDialog.findViewById(R.id.progress_text);
        progress_text.setText("Signing In");

        loadingDialog.show();
    }




    @Override
    public void onBackPressed() {
        if (backPressedTime + 2000 > System.currentTimeMillis()){
            backToast.cancel();
            super.onBackPressed();
            return;
        }else {
            backToast = Toast.makeText(getBaseContext(),"Press back again to exit the app.",Toast.LENGTH_SHORT);
            backToast.show();
        }
        backPressedTime = System.currentTimeMillis();
    }
}