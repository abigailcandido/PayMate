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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import org.w3c.dom.Text;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Currency;
import java.util.Date;
import java.util.Locale;

public class SpecialLoan extends AppCompatActivity {

    ImageView open_menu;
    EditText edit_loan,edit_months;
    Button btnCalculate,btnHome;
    Vibrator vibrator;


    String employeeID,fullName,interest_rate_result,dateHired;
    FirebaseDatabase db;
    Dialog dialog,loadingDialog,msgDialog,dialog2;
    DatabaseReference userDatabase,loanDatabase2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this,R.color.white));
        setContentView(R.layout.special_loan_layout);


        edit_loan =  (EditText) findViewById(R.id.edit_loan);
        edit_months = (EditText) findViewById(R.id.edit_months);
        open_menu = (ImageView) findViewById(R.id.open_menu);
        btnCalculate = (Button) findViewById(R.id.btnCalculate);
        btnHome = (Button) findViewById(R.id.btnHome);

        dialog = new Dialog(this);
        loadingDialog = new Dialog(this);
        msgDialog = new Dialog(this);
        dialog2 = new Dialog(this);

        db = FirebaseDatabase.getInstance();
        userDatabase = db.getReference("UserAccount");
        loanDatabase2 = db.getReference("AdminSpecialLoan");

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

                String daTe = dateHired;
                String dateToday = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(new Date());

                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.getDefault());

                try {
                    Date hiredDate = sdf.parse(daTe);
                    Date todayDate = sdf.parse(dateToday);

                    // Add 5 years to the hired date
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(hiredDate);
                    calendar.add(Calendar.YEAR, 5);
                    Date fiveYearsLater = calendar.getTime();
                    // Check if today's date is before the 5-year mark
                    if (todayDate.before(fiveYearsLater)) {
                        showToast("You must be 5 years in service to apply for special loan.");
                        return;
                    }
                    // Proceed if condition is met
                    calculateData();

                } catch (ParseException e) {
                    e.printStackTrace();
                    Toast.makeText(v.getContext(), "Invalid date format", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(SpecialLoan.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeRight(SpecialLoan.this);
            }
        });




    }

    private void calculateData(){
        String loanInput = edit_loan.getText().toString();
        String monthsInput = edit_months.getText().toString();

        double loanFix = Double.parseDouble(loanInput);

        // Validate input
        if (loanInput.isEmpty()) {
            showToast("Please input loan amount");
        }
        else if (monthsInput.isEmpty()) {
            showToast("Please enter a number of months");
        }else{

            if (loanFix >= 50000 && loanFix <= 100000) {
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

                    double takeHomeLoan = loanFix + LoanInterest;
                    String formattedTakeHomeLoan = decimalFormat.format(takeHomeLoan);

                    double monthlyAmortization = takeHomeLoan/months;
                    String formattedMonthlyAmortization = decimalFormat.format(monthlyAmortization);
                    String formattedLoanAmount = decimalFormat.format(loanFix);
                    showDetails(formattedLoanAmount,formattedLoan,formattedTakeHomeLoan,formattedMonthlyAmortization);


                } catch (IllegalArgumentException e) {

                    showToast(e.getMessage());
                }
            } else {
                showToast("Loan amount must be between 50,000 and 100,000");
            }


            // showDetails();
        }
    }

    private double getInterestRate(int months) {
        if (months >= 1 && months <= 6) {
            return 0.0060; // 0.60%
        } else if (months >= 7 && months <= 12) {
            return 0.0062; // 0.62%
        } else if (months >= 13 && months <= 18) {
            return 0.0065; // 0.65%
        } else {
            throw new IllegalArgumentException("Invalid number of months. Must be between 1 and 18.");
        }
    }

    private void showDetails(String formattedLoanAmount,String formattedLoan,String formattedTakeHomeLoan,String formattedMonthlyAmortization) {
        dialog.setContentView(R.layout.special_loan_details_dialog);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);
        TextView loan_amount = dialog.findViewById(R.id.loan_amount);
        TextView txt_months = dialog.findViewById(R.id.txt_months);
        TextView interest_rate = dialog.findViewById(R.id.interest_rate);
        TextView loan_interest = dialog.findViewById(R.id.loan_interest);
        TextView take_home_loan = dialog.findViewById(R.id.take_home_loan);
        TextView monthly_amortization = dialog.findViewById(R.id.monthly_amortization);



        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnSubmit = dialog.findViewById(R.id.btnSubmit);

        loan_amount.setText("₱ " + formattedLoanAmount);
        txt_months.setText(edit_months.getText().toString()+" months");
        interest_rate.setText(interest_rate_result);
        loan_interest.setText("₱ " + formattedLoan);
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

                            // Loop through all loans associated with the employeeID
                            for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                RegularLoanModel loan = snapshot.getValue(RegularLoanModel.class);
                                if (loan != null) {
                                    String status = loan.getStatus();

                                    // Check if the loan status is "Pending" or "Approved"
                                    if ("Pending".equalsIgnoreCase(status) || "Approved".equalsIgnoreCase(status)) {
                                        showToast("You cannot apply for a loan. A pending or approved loan already exists.");
                                        canApply = false;
                                        break; // Exit the loop as no further checks are needed
                                    }
                                }
                            }

                            // Proceed with the loan application only if no pending or approved loan exists
                            if (canApply) {
                                applyForLoan(); // Method to handle loan application logic
                            }
                        } else {
                            applyForLoan(); // No loan application found, proceed with applying for a new loan
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getApplicationContext(), "Something went wrong.", Toast.LENGTH_LONG).show();
                    }

                    // Separate method to handle the loan application logic
                    private void applyForLoan() {
                        @SuppressLint("SimpleDateFormat")
                        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, MMM d, yyyy");
                        @SuppressLint("SimpleDateFormat")
                        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");

                        String dateNow = dateFormat.format(new Date()); // Get current date
                        String timeNow = timeFormat.format(new Date()); // Get current time
                        String timeStamp = String.valueOf(System.currentTimeMillis()); // Unique timestamp for loan application

                        // Create the loan model with the relevant details
                        RegularLoanModel regularLoanModel = new RegularLoanModel(
                                fullName,
                                employeeID,
                                loan_amount.getText().toString(),
                                txt_months.getText().toString(),
                                interest_rate.getText().toString(),
                                loan_interest.getText().toString(),
                                "--",  // Assuming no service charge for this loan application
                                take_home_loan.getText().toString(),
                                monthly_amortization.getText().toString(),
                                "Special Loan",  // Loan type
                                "Pending", // Initial status
                                timeStamp,
                                dateNow + " | " + timeNow  // Timestamp with formatted date and time
                        );

                        // Save the loan application in the database using the timestamp as the key
                        loanDatabase2.child(timeStamp).setValue(regularLoanModel);

                        dialog.dismiss();  // Dismiss the application dialog
                        showMessageDialog();  // Show a success message dialog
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
        txt_msg.setText("Special Loan Application has been submitted. Please wait for the approvals. Thank you!");

        btn_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                msgDialog.dismiss();
                Intent intent = new Intent(SpecialLoan.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeRight(SpecialLoan.this);
                finish();
            }
        });
        msgDialog.show();
    }

    private void getUserData(String data){
        Query checkUser = userDatabase.orderByChild("employeeID").equalTo(data);
        checkUser.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {

                    fullName = dataSnapshot.child(data).child("name").getValue(String.class);
                    dateHired = dataSnapshot.child(data).child("dateHired").getValue(String.class);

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
        dialog.setContentView(R.layout.user_menu_special_dialog);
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
                Intent intent = new Intent(SpecialLoan.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(SpecialLoan.this);
                finish();
            }
        });
        nav_regular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(SpecialLoan.this, RegularLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(SpecialLoan.this);
                finish();
            }
        });
        nav_emergency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(SpecialLoan.this, EmergencyLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(SpecialLoan.this);
                finish();
            }
        });
        nav_special.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();

            }
        });
        nav_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(SpecialLoan.this, LoanStatus.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(SpecialLoan.this);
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
        Intent intent = new Intent(SpecialLoan.this, Login.class);
        startActivity(intent);
        Animatoo.animateSwipeRight(SpecialLoan.this);
        finish();
    }
    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(SpecialLoan.this, UserDashboard.class);
        intent.putExtra("employeeID", employeeID);
        startActivity(intent);
        Animatoo.animateSwipeRight(SpecialLoan.this);
    }

}
