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
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.blogspot.atifsoftwares.animatoolib.Animatoo;
import com.example.paymate.models.RegularLoanModel;
import com.example.paymate.models.UserModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import org.w3c.dom.Text;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Currency;
import java.util.Date;

public class RegularLoan extends AppCompatActivity {

    ImageView open_menu;
    TextView txt_loan;
    EditText edit_loan;
    Button btnCalculate,btnHome;
    Vibrator vibrator;


    String employeeID,fullName,fixLoan,salary,interest_rate_result;
    FirebaseDatabase db;
    Dialog dialog,loadingDialog,msgDialog,dialog2;
    DatabaseReference userDatabase,loanDatabase2;

    double loanFix;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this,R.color.white));
        setContentView(R.layout.regular_loan_layout);


        txt_loan =  (TextView) findViewById(R.id.txt_loan);
        edit_loan = (EditText) findViewById(R.id.edit_loan);
        open_menu = (ImageView) findViewById(R.id.open_menu);
        btnCalculate = (Button) findViewById(R.id.btnCalculate);
        btnHome = (Button) findViewById(R.id.btnHome);

        dialog = new Dialog(this);
        loadingDialog = new Dialog(this);
        msgDialog = new Dialog(this);
        dialog2 = new Dialog(this);

        db = FirebaseDatabase.getInstance();
        userDatabase = db.getReference("UserAccount");
        loanDatabase2 = db.getReference("AdminRegularLoan");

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

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);

                String monthsInput = edit_loan.getText().toString();

                // Validate input
                if (monthsInput.isEmpty()) {
                    showToast("Please enter a number of months");
                }else{
                    int months = Integer.parseInt(monthsInput);

                    try {
                        double interestRate = getInterestRate(months);
                       // showToast("Interest Rate: " + (interestRate * 100) + "%");
                        DecimalFormat df = new DecimalFormat("#.00");
                      //  String formattedRate = df.format(interestRate * 100);
                        interest_rate_result = "0"+df.format(interestRate * 100) + "%";

                        double LoanInterest = loanFix * months * interestRate;
                        DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
                        String formattedLoan = decimalFormat.format(LoanInterest);

                        double serviceCharge = loanFix * 0.02;
                        String formattedServiceCharge = decimalFormat.format(serviceCharge);

                        double takeHomeLoan = loanFix - (LoanInterest + serviceCharge);
                        String formattedTakeHomeLoan = decimalFormat.format(takeHomeLoan);

                        double monthlyAmortization = takeHomeLoan/months;
                        String formattedMonthlyAmortization = decimalFormat.format(monthlyAmortization);
                        showDetails(formattedLoan,formattedServiceCharge,formattedTakeHomeLoan,formattedMonthlyAmortization);


                    } catch (IllegalArgumentException e) {

                        showToast(e.getMessage());
                    }

                   // showDetails();
                }





            }
        });
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(RegularLoan.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeRight(RegularLoan.this);
            }
        });




    }


    private double getInterestRate(int months) {
        if (months >= 1 && months <= 5) {
            return 0.0062; // 0.62%
        } else if (months >= 6 && months <= 10) {
            return 0.0065; // 0.65%
        } else if (months >= 11 && months <= 15) {
            return 0.0068; // 0.68%
        } else if (months >= 16 && months <= 20) {
            return 0.0075; // 0.75%
        } else if (months >= 21 && months <= 24) {
            return 0.0080; // 0.80%
        } else {
            throw new IllegalArgumentException("Invalid number of months. Must be between 1 and 24.");
        }
    }

    private void getUserData(String data){
        Query checkUser = userDatabase.orderByChild("employeeID").equalTo(data);
        checkUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {

                    fullName = dataSnapshot.child(data).child("name").getValue(String.class);
                    salary = dataSnapshot.child(data).child("basicSalary").getValue(String.class);

                    double a = Double.parseDouble(salary);
                    double b = a * 2.5;
                    loanFix = b;
                    DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
                    String formattedLoan = decimalFormat.format(b);

                    txt_loan.setText("₱ " + formattedLoan);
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
        dialog.setContentView(R.layout.user_menu_regular);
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

        txt_user.setText(fullName);
        txt_id.setText(employeeID);

        nav_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(RegularLoan.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(RegularLoan.this);
                finish();
            }
        });
        nav_regular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();

            }
        });
        nav_emergency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(RegularLoan.this, EmergencyLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(RegularLoan.this);
                finish();
            }
        });
        nav_special.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(RegularLoan.this, SpecialLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(RegularLoan.this);
                finish();
            }
        });
        nav_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(RegularLoan.this, LoanStatus.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(RegularLoan.this);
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
        Intent intent = new Intent(RegularLoan.this, Login.class);
        startActivity(intent);
        Animatoo.animateSwipeRight(RegularLoan.this);
        finish();
    }

    private void showDetails(String formattedLoan,String formattedServiceCharge,String formattedTakeHomeLoan,String formattedMonthlyAmortization) {
        dialog.setContentView(R.layout.regular_loan_details_dialog);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);
        TextView loan_amount = dialog.findViewById(R.id.loan_amount);
        TextView txt_months = dialog.findViewById(R.id.txt_months);
        TextView interest_rate = dialog.findViewById(R.id.interest_rate);
        TextView loan_interest = dialog.findViewById(R.id.loan_interest);
        TextView service_charge = dialog.findViewById(R.id.service_charge);
        TextView take_home_loan = dialog.findViewById(R.id.take_home_loan);
        TextView monthly_amortization = dialog.findViewById(R.id.monthly_amortization);

        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnSubmit = dialog.findViewById(R.id.btnSubmit);

        loan_amount.setText(txt_loan.getText().toString());
        txt_months.setText(edit_loan.getText().toString()+" months");
        interest_rate.setText(interest_rate_result);
        loan_interest.setText("₱ " + formattedLoan);
        service_charge.setText("₱ " + formattedServiceCharge);
        take_home_loan.setText("₱ " + formattedTakeHomeLoan);
        monthly_amortization.setText("₱ " + formattedMonthlyAmortization);


        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);


                Query checkUser = loanDatabase2.orderByChild("employeeID").equalTo(employeeID);
                checkUser.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            boolean canApply = true;

                            for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                RegularLoanModel loan = snapshot.getValue(RegularLoanModel.class);
                                if (loan != null) {
                                    String status = loan.getStatus();
                                    if ("Pending".equalsIgnoreCase(status) || "Approved".equalsIgnoreCase(status)) {
                                        showToast("You cannot apply for a loan. A pending or approved loan already exists.");
                                        canApply = false;
                                        break; // Exit the loop as no further checks are needed
                                    }
                                }
                            }

                            if (canApply) {
                                applyForLoan(); // Call a separate method to handle loan application
                            }
                        } else {
                            applyForLoan(); // Call a separate method to handle loan application
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getApplicationContext(), "Something went wrong.", Toast.LENGTH_LONG).show();
                    }

                    // Separate method to handle loan application logic
                    private void applyForLoan() {
                        @SuppressLint("SimpleDateFormat")
                        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d, yyyy");
                        @SuppressLint("SimpleDateFormat")
                        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");

                        String dateNow = dateFormat.format(new Date());
                        String timeNow = timeFormat.format(new Date());
                        String timeStamp = String.valueOf(System.currentTimeMillis());

                        RegularLoanModel regularLoanModel = new RegularLoanModel(
                                fullName,
                                employeeID,
                                loan_amount.getText().toString(),
                                txt_months.getText().toString(),
                                interest_rate.getText().toString(),
                                loan_interest.getText().toString(),
                                service_charge.getText().toString(),
                                take_home_loan.getText().toString(),
                                monthly_amortization.getText().toString(),
                                "Regular Loan",
                                "Pending",
                                timeStamp,
                                dateNow + " | " + timeNow
                        );

                        loanDatabase2.child(timeStamp).setValue(regularLoanModel);
                        dialog.dismiss();
                        showMessageDialog();
                    }
                });




            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
            }
        });
        dialog.show();
    }
    private void showMessageDialog() {
        msgDialog.setContentView(R.layout.message_dialog);
        msgDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        msgDialog.setCancelable(false);
        TextView txt_msg = msgDialog.findViewById(R.id.txt_msg);
        Button btn_close = msgDialog.findViewById(R.id.btn_close);
        txt_msg.setText("Loan Application has been submitted. Please wait for the approvals. Thank you!");

        btn_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                msgDialog.dismiss();
                Intent intent = new Intent(RegularLoan.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeRight(RegularLoan.this);
                finish();
            }
        });
        msgDialog.show();
    }
    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(RegularLoan.this, UserDashboard.class);
        intent.putExtra("employeeID", employeeID);
        startActivity(intent);
        Animatoo.animateSwipeRight(RegularLoan.this);
    }

}
