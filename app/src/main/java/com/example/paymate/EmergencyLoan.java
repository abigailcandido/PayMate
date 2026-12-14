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
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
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
import com.example.paymate.models.EmergencyLoanModel;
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
import java.text.SimpleDateFormat;
import java.util.Currency;
import java.util.Date;

public class EmergencyLoan extends AppCompatActivity {

    ImageView open_menu;
    Spinner spinnerMode;
    EditText edit_loan,edit_months;
    Button btnCalculate,btnHome;
    Vibrator vibrator;


    String employeeID,fullName,selectedMode,loanAmt;
    FirebaseDatabase db;
    Dialog dialog,loadingDialog,msgDialog,dialog2;
    DatabaseReference userDatabase,loanDatabase2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this,R.color.white));
        setContentView(R.layout.emergency_loan_layout);


        edit_loan =  (EditText) findViewById(R.id.edit_loan);
        edit_months = (EditText) findViewById(R.id.edit_months);
        spinnerMode = (Spinner) findViewById(R.id.spinnerMode);
        open_menu = (ImageView) findViewById(R.id.open_menu);
        btnCalculate = (Button) findViewById(R.id.btnCalculate);
        btnHome = (Button) findViewById(R.id.btnHome);

        dialog = new Dialog(this);
        loadingDialog = new Dialog(this);
        msgDialog = new Dialog(this);
        dialog2 = new Dialog(this);

        db = FirebaseDatabase.getInstance();
        userDatabase = db.getReference("UserAccount");
        loanDatabase2 = db.getReference("AdminEmergencyLoan");

        vibrator = (Vibrator)getSystemService(VIBRATOR_SERVICE);


        employeeID = getIntent().getStringExtra("employeeID");

        getUserData(employeeID);

        String[] data = {"Select Payment Mode", "Payable in 6 Months", "Cash Payment after 6 Months"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.custom_spinner_item, data);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMode.setAdapter(adapter);

        spinnerMode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedMode = spinnerMode.getSelectedItem().toString();
                if(selectedMode.equals("Select Payment Mode")){
                    edit_months.setText("");
                    edit_months.setEnabled(true);
                }else if(selectedMode.equals("Payable in 6 Months")){
                    edit_months.setText("");
                    edit_months.setEnabled(true);
                }else if(selectedMode.equals("Cash Payment after 6 Months")){
                    edit_months.setText("--");
                    edit_months.setEnabled(false);
                }else{

                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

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
                loanAmt = edit_loan.getText().toString();
                if(loanAmt.isEmpty()){
                    showToast("Please input loan amount");
                }else{
                    if(selectedMode.equals("Select Payment Mode")){
                        showToast("Please select payment method");
                    }else if(selectedMode.equals("Payable in 6 Months")){
                        String months = edit_months.getText().toString();
                        if(months.isEmpty()){
                            showToast("Please input number of months");
                        }else{
                            int mt = Integer.parseInt(months);
                            if (mt > 6) {
                                showToast("Maximum number of months is 6");
                            }else {
                                double a= Double.parseDouble(loanAmt);
                                double serviceCharge = a*0.01;
                                double LoanInterest = a*0.006;
                                double totalLoan = a + serviceCharge + LoanInterest;
                                double monthlyAmortization = totalLoan/mt;

                                DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
                                String formattedLoanAmount = decimalFormat.format(a);
                                String formattedLoanInterest = decimalFormat.format(LoanInterest);
                                String formattedServiceCharge = decimalFormat.format(serviceCharge);
                                String formattedTotalLoan= decimalFormat.format(totalLoan);
                                String aa = decimalFormat.format(monthlyAmortization);
                                String formattedMonthlyAmortization = "₱ " + aa;

                                showDetails(formattedLoanAmount,selectedMode,months+" months",formattedLoanInterest,formattedServiceCharge,formattedTotalLoan,formattedMonthlyAmortization);
                            }

                        }

                    }else if(selectedMode.equals("Cash Payment after 6 Months")){


                        double a= Double.parseDouble(loanAmt);
                        double serviceCharge = a*0.01;
                        double LoanInterest = a*0.006;
                        double totalLoan = a + serviceCharge;

                        DecimalFormat decimalFormat = new DecimalFormat("#,##0.00");
                        String formattedLoanAmount = decimalFormat.format(a);
                        String formattedLoanInterest = decimalFormat.format(LoanInterest);
                        String formattedServiceCharge = decimalFormat.format(serviceCharge);
                        String formattedTotalLoan= decimalFormat.format(totalLoan);

                        showDetails(formattedLoanAmount,selectedMode,"--",formattedLoanInterest,formattedServiceCharge,formattedTotalLoan,"--");
                    }

                }

            }
        });
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(EmergencyLoan.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeRight(EmergencyLoan.this);
            }
        });




    }

    private void showDetails(String formattedLoanAmt,String paymentMode,String monthsData,String formattedLoanInterest,String formattedServiceCharge,String formattedTotalLoan,String formattedMonthlyAmortization) {
        dialog.setContentView(R.layout.emergency_loan_details_dialog);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);
        TextView txt_mode = dialog.findViewById(R.id.txt_mode);
        TextView loan_amount = dialog.findViewById(R.id.loan_amount);
        TextView txt_months = dialog.findViewById(R.id.txt_months);
        TextView interest_rate = dialog.findViewById(R.id.interest_rate);
        TextView loan_interest = dialog.findViewById(R.id.loan_interest);
        TextView service_charge = dialog.findViewById(R.id.service_charge);
        TextView take_home_loan = dialog.findViewById(R.id.take_home_loan);
        TextView monthly_amortization = dialog.findViewById(R.id.monthly_amortization);

        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnSubmit = dialog.findViewById(R.id.btnSubmit);

        loan_amount.setText("₱ " + formattedLoanAmt);
        txt_mode.setText(paymentMode);
        txt_months.setText(monthsData);
        interest_rate.setText("0.60%");
        loan_interest.setText("₱ " + formattedLoanInterest);
        service_charge.setText("₱ " + formattedServiceCharge);
        take_home_loan.setText("₱ " + formattedTotalLoan);
        monthly_amortization.setText(formattedMonthlyAmortization);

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
                                EmergencyLoanModel loan = snapshot.getValue(EmergencyLoanModel.class);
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

                        // Create the emergency loan model with the relevant details
                        EmergencyLoanModel emergencyLoanModel = new EmergencyLoanModel(
                                fullName,
                                employeeID,
                                loan_amount.getText().toString(),
                                txt_mode.getText().toString(),
                                txt_months.getText().toString(),
                                interest_rate.getText().toString(),
                                loan_interest.getText().toString(),
                                service_charge.getText().toString(),
                                take_home_loan.getText().toString(),
                                monthly_amortization.getText().toString(),
                                "Emergency Loan",  // Loan type
                                "Pending", // Initial status
                                timeStamp,
                                dateNow + " | " + timeNow  // Timestamp with formatted date and time
                        );

                        // Save the loan application in both loanDatabase and loanDatabase2 using the timestamp as the key
                        loanDatabase2.child(timeStamp).setValue(emergencyLoanModel);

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
        txt_msg.setText("Emergency Loan Application has been submitted. Please wait for the approvals. Thank you!");

        btn_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                msgDialog.dismiss();
                Intent intent = new Intent(EmergencyLoan.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeRight(EmergencyLoan.this);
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
        dialog.setContentView(R.layout.user_menu_emergency_dialog);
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
                Intent intent = new Intent(EmergencyLoan.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(EmergencyLoan.this);
                finish();
            }
        });
        nav_regular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(EmergencyLoan.this, RegularLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(EmergencyLoan.this);
                finish();
            }
        });
        nav_emergency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();

            }
        });
        nav_special.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(EmergencyLoan.this, SpecialLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(EmergencyLoan.this);
                finish();
            }
        });
        nav_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(EmergencyLoan.this, LoanStatus.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(EmergencyLoan.this);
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
        Intent intent = new Intent(EmergencyLoan.this, Login.class);
        startActivity(intent);
        Animatoo.animateSwipeRight(EmergencyLoan.this);
        finish();
    }
    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(EmergencyLoan.this, UserDashboard.class);
        intent.putExtra("employeeID", employeeID);
        startActivity(intent);
        Animatoo.animateSwipeRight(EmergencyLoan.this);
    }

}
