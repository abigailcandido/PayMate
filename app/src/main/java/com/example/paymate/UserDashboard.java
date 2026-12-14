package com.example.paymate;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.blogspot.atifsoftwares.animatoolib.Animatoo;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import org.w3c.dom.Text;

import java.text.NumberFormat;
import java.util.Currency;

public class UserDashboard extends AppCompatActivity {

    ImageView open_menu;
    CardView card1,card2,card3,card11,card22,card33;
    Vibrator vibrator;
    TextView user_fullName,user_id,user_salary,user_hired;

    String employeeID;
    FirebaseDatabase db;
    Dialog dialog,loadingDialog,dialog2;
    DatabaseReference userDatabase,regularLoanDatabase,specialLoanDatabase,emergencyLoanDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this,R.color.white));
        setContentView(R.layout.user_dashboard_layout);

        user_fullName = (TextView) findViewById(R.id.user_fullName);
        user_id = (TextView) findViewById(R.id.user_id);
        user_salary = (TextView) findViewById(R.id.user_salary);
        user_hired = (TextView) findViewById(R.id.user_hired);
        open_menu = (ImageView) findViewById(R.id.open_menu);
        card1 = (CardView) findViewById(R.id.card1);
        card2 = (CardView) findViewById(R.id.card2);
        card3 = (CardView) findViewById(R.id.card3);
        card11 = (CardView) findViewById(R.id.card11);
        card22 = (CardView) findViewById(R.id.card22);
        card33 = (CardView) findViewById(R.id.card33);
        dialog = new Dialog(this);
        dialog2 = new Dialog(this);
        loadingDialog = new Dialog(this);

        db = FirebaseDatabase.getInstance();
        userDatabase = db.getReference("UserAccount");
        regularLoanDatabase = db.getReference("AdminRegularLoan");
        specialLoanDatabase = db.getReference("AdminSpecialLoan");
        emergencyLoanDatabase = db.getReference("AdminEmergencyLoan");

        vibrator = (Vibrator)getSystemService(VIBRATOR_SERVICE);


        employeeID = getIntent().getStringExtra("employeeID");


        getUserData(employeeID);



        open_menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                showMenu();
            }
        });
        card1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(UserDashboard.this, RegularLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(UserDashboard.this);
                finish();
            }
        });
        card2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(UserDashboard.this, EmergencyLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(UserDashboard.this);
                finish();
            }
        });
        card3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(UserDashboard.this, SpecialLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(UserDashboard.this);
                finish();
            }
        });
        card11.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
            }
        });
        card22.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
            }
        });
        card33.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);

            }
        });




    }

    private void getLoanData(String employeeID, DatabaseReference loanDatabase, View loanCard) {
        Query checkUser = loanDatabase.orderByChild("employeeID").equalTo(employeeID);
        checkUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    boolean hasApprovedLoan = false;

                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String status = snapshot.child("status").getValue(String.class);
                        if ("Approved".equalsIgnoreCase(status)) {
                            hasApprovedLoan = true;
                            break; // No need to check further if an approved loan exists
                        }
                    }

                    if (hasApprovedLoan) {

                        loanCard.setVisibility(View.VISIBLE);
                    } else {

                        loanCard.setVisibility(View.GONE);
                    }
                } else {
                    // No loans found
                    loanCard.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getApplicationContext(), "Something went wrong.", Toast.LENGTH_LONG).show();
            }
        });
    }



    private void getUserData(String data){
        Query checkUser = userDatabase.orderByChild("employeeID").equalTo(data);
        checkUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {

                    String fullName = dataSnapshot.child(data).child("name").getValue(String.class);
                    String salary = dataSnapshot.child(data).child("basicSalary").getValue(String.class);
                    String hired = dataSnapshot.child(data).child("dateHired").getValue(String.class);
                    user_hired.setText(hired);
                    user_fullName.setText(fullName);
                    user_id.setText("Employee ID : "+data);


                    getLoanData(employeeID, regularLoanDatabase, card11);
                    getLoanData(employeeID, emergencyLoanDatabase, card22);
                    getLoanData(employeeID, specialLoanDatabase, card33);



                    if (salary != null && !salary.isEmpty()) {
                        try {
                            // Parse the salary to a double
                            double salaryValue = Double.parseDouble(salary);

                            // Format the salary with the peso sign and commas
                            NumberFormat formatter = NumberFormat.getCurrencyInstance();
                            formatter.setCurrency(Currency.getInstance("PHP")); // Set the currency to PHP
                            String formattedSalary = formatter.format(salaryValue);

                            // Set the formatted salary to the TextView
                            user_salary.setText(formattedSalary);
                        } catch (NumberFormatException e) {
                            user_salary.setText("Invalid salary value");
                        }
                    } else {
                        user_salary.setText("Salary not available");
                    }
                }
                else {
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getApplicationContext(),"Something went wrong.",Toast.LENGTH_LONG).show();
            }
        });

    }

    private void showMenu(){
        dialog.setContentView(R.layout.user_menu_dialog);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        Window window = dialog.getWindow();
        WindowManager.LayoutParams layoutParams = window.getAttributes();
        layoutParams.gravity = Gravity.TOP | Gravity.START;

        LinearLayout nav_home = dialog.findViewById(R.id.nav_home);
        LinearLayout nav_regular = dialog.findViewById(R.id.nav_regular);
        LinearLayout nav_emergency = dialog.findViewById(R.id.nav_emergency);
        LinearLayout nav_special = dialog.findViewById(R.id.nav_special);
        LinearLayout nav_status = dialog.findViewById(R.id.nav_status);
        LinearLayout nav_out = dialog.findViewById(R.id.nav_out);

        TextView txt_user = dialog.findViewById(R.id.txt_user);
        TextView txt_id = dialog.findViewById(R.id.txt_id);

        txt_user.setText(user_fullName.getText().toString());
        txt_id.setText(employeeID);

        nav_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
            }
        });
        nav_regular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(UserDashboard.this, RegularLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(UserDashboard.this);
                finish();
            }
        });
        nav_emergency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(UserDashboard.this, EmergencyLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(UserDashboard.this);
                finish();
            }
        });
        nav_special.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(UserDashboard.this, SpecialLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(UserDashboard.this);
                finish();
            }
        });
        nav_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(UserDashboard.this, LoanStatus.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(UserDashboard.this);
                finish();
            }
        });
        nav_out.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                showLogOut();
            }
        });
        dialog.show();
    }
    private void showLogOut(){
        dialog2.setContentView(R.layout.confirm_logout_dialog);
        dialog2.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog2.setCancelable(false);
        Button btnYes = dialog2.findViewById(R.id.btnYes);
        Button btnNo = dialog2.findViewById(R.id.btnNo);
        btnYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog2.dismiss();
                signOut();
            }
        });
        btnNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog2.dismiss();
            }
        });
        dialog2.show();
    }
    private void signOut(){
        Intent intent = new Intent(UserDashboard.this, Login.class);
        startActivity(intent);
        Animatoo.animateSwipeRight(UserDashboard.this);
        finish();
    }
    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        showToast("Please press logout button");
    }

}
