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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blogspot.atifsoftwares.animatoolib.Animatoo;
import com.example.paymate.adapters.EmergencyLoanAdapter;
import com.example.paymate.adapters.RegularLoanAdapter;
import com.example.paymate.adapters.SpecialLoanAdapter;
import com.example.paymate.adapters.UserAdapter;
import com.example.paymate.models.EmergencyLoanModel;
import com.example.paymate.models.RegularLoanModel;
import com.example.paymate.models.UserModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Currency;

public class AdminAllLoans extends AppCompatActivity {

    ImageView open_menu;
    Vibrator vibrator;
    Button btnRegular,btnEmergency,btnSpecial;

    RecyclerView viewRegularLoans,viewEmergencyLoans,viewSpecialLoans;

    LinearLayout linearRegularLoans,linearEmergencyLoans,linearSpecialLoans;
    FirebaseDatabase db;
    Dialog dialog,loadingDialog,dialog2;
    DatabaseReference userDatabase,regularLoanDatabase,specialLoanDatabase,emergencyLoanDatabase;
    ArrayList<RegularLoanModel> list;
    RegularLoanAdapter regularLoanAdapter;

    private RegularLoanAdapter.RecyclerViewClickListener listener;

    ArrayList<EmergencyLoanModel> listEmergency;
    EmergencyLoanAdapter emergencyLoanAdapter;

    private EmergencyLoanAdapter.RecyclerViewClickListener listenerEmergency;

    ArrayList<RegularLoanModel> listSpecial;
    SpecialLoanAdapter specialLoanAdapter;

    private SpecialLoanAdapter.RecyclerViewClickListener listenerSpecial;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this,R.color.white));
        setContentView(R.layout.admin_all_loans_layout);

        open_menu = (ImageView) findViewById(R.id.open_menu);

        linearRegularLoans = (LinearLayout) findViewById(R.id.linearRegularLoans);
        linearEmergencyLoans = (LinearLayout) findViewById(R.id.linearEmergencyLoans);
        linearSpecialLoans = (LinearLayout) findViewById(R.id.linearSpecialLoans);
        viewRegularLoans = (RecyclerView) findViewById(R.id.viewRegularLoans);
        viewEmergencyLoans = (RecyclerView) findViewById(R.id.viewEmergencyLoans);
        viewSpecialLoans = (RecyclerView) findViewById(R.id.viewSpecialLoans);

        btnRegular = (Button) findViewById(R.id.btnRegular);
        btnEmergency = (Button) findViewById(R.id.btnEmergency);
        btnSpecial = (Button) findViewById(R.id.btnSpecial);


        dialog = new Dialog(this);
        loadingDialog = new Dialog(this);
        dialog2 =  new Dialog(this);

        db = FirebaseDatabase.getInstance();
        userDatabase = db.getReference("UserAccount");
        regularLoanDatabase = db.getReference("AdminRegularLoan");
        specialLoanDatabase = db.getReference("AdminSpecialLoan");
        emergencyLoanDatabase = db.getReference("AdminEmergencyLoan");

        vibrator = (Vibrator)getSystemService(VIBRATOR_SERVICE);

        setOnClickListenerRegular();
        list         = new ArrayList<>();
        viewRegularLoans.setLayoutManager(new LinearLayoutManager(this));
        regularLoanAdapter  = new RegularLoanAdapter(this, list, listener);
        viewRegularLoans.setAdapter(regularLoanAdapter);

        setOnClickListenerEmergency();
        listEmergency         = new ArrayList<>();
        viewEmergencyLoans.setLayoutManager(new LinearLayoutManager(this));
        emergencyLoanAdapter  = new EmergencyLoanAdapter(this, listEmergency, listenerEmergency);
        viewEmergencyLoans.setAdapter(emergencyLoanAdapter);

        setOnClickListenerSpecial();
        listSpecial         = new ArrayList<>();
        viewSpecialLoans.setLayoutManager(new LinearLayoutManager(this));
        specialLoanAdapter  = new SpecialLoanAdapter(this, listSpecial, listenerSpecial);
        viewSpecialLoans.setAdapter(specialLoanAdapter);

        getRegularLoanData();
        getEmergencyLoanData();
        getSpecialLoanData();


        open_menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                showMenu();
            }
        });

        btnRegular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                linearRegularLoans.setVisibility(View.VISIBLE);
                linearEmergencyLoans.setVisibility(View.GONE);
                linearSpecialLoans.setVisibility(View.GONE);

            }
        });
        btnEmergency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                linearRegularLoans.setVisibility(View.GONE);
                linearEmergencyLoans.setVisibility(View.VISIBLE);
                linearSpecialLoans.setVisibility(View.GONE);
            }
        });
        btnSpecial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                linearRegularLoans.setVisibility(View.GONE);
                linearEmergencyLoans.setVisibility(View.GONE);
                linearSpecialLoans.setVisibility(View.VISIBLE);
            }
        });


    }
    private void getRegularLoanData() {
        regularLoanDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        RegularLoanModel user = dataSnapshot.getValue(RegularLoanModel.class);
                        if (user != null && "Pending".equals(user.getStatus())) {
                            list.add(user);
                        }
                    }
                    viewRegularLoans.setVisibility(View.VISIBLE);
                    // infoShow.setVisibility(View.GONE);
                    regularLoanAdapter.notifyDataSetChanged();
                } else {
                    viewRegularLoans.setVisibility(View.GONE);
                    //  infoShow.setVisibility(View.VISIBLE);
                }

                loadingDialog.dismiss();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                loadingDialog.dismiss();
                showToast("Something went wrong");
            }
        });
    }
    private void setOnClickListenerRegular() {
        listener = new RegularLoanAdapter.RecyclerViewClickListener() {
            @Override
            public void onClick(View v, int position) {
                String selectedLoan = list.get(position).getTimestamp();
                String selectedID = list.get(position).getEmployeeID();
                String name = list.get(position).getName();
                String type = list.get(position).getLoanType();
                String amount = list.get(position).getLoanAmount();
                showDataRegular(selectedID,name,type,amount,selectedLoan);
            }
        };
    }
    private void getEmergencyLoanData() {
        emergencyLoanDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listEmergency.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        EmergencyLoanModel user = dataSnapshot.getValue(EmergencyLoanModel.class);
                        if (user != null && "Pending".equals(user.getStatus())) {
                            listEmergency.add(user);
                        }
                    }
                    viewEmergencyLoans.setVisibility(View.VISIBLE);
                    // infoShow.setVisibility(View.GONE);
                    emergencyLoanAdapter.notifyDataSetChanged();
                } else {
                    viewEmergencyLoans.setVisibility(View.GONE);
                    //  infoShow.setVisibility(View.VISIBLE);
                }

                loadingDialog.dismiss();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                loadingDialog.dismiss();
                showToast("Something went wrong");
            }
        });
    }
    private void setOnClickListenerEmergency() {
        listenerEmergency = new EmergencyLoanAdapter.RecyclerViewClickListener() {
            @Override
            public void onClick(View v, int position) {
                String selectedLoan = listEmergency.get(position).getTimestamp();
                String selectedID = listEmergency.get(position).getEmployeeID();
                String name = listEmergency.get(position).getName();
                String type = listEmergency.get(position).getLoanType();
                String amount = listEmergency.get(position).getLoanAmount();
                showDataEmergency(selectedID,name,type,amount,selectedLoan);
            }
        };
    }
    private void getSpecialLoanData() {
        specialLoanDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listSpecial.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        RegularLoanModel user = dataSnapshot.getValue(RegularLoanModel.class);
                        if (user != null && "Pending".equals(user.getStatus())) {
                            listSpecial.add(user);
                        }
                    }
                    viewSpecialLoans.setVisibility(View.VISIBLE);
                    // infoShow.setVisibility(View.GONE);
                    specialLoanAdapter.notifyDataSetChanged();
                } else {
                    viewSpecialLoans.setVisibility(View.GONE);
                    //  infoShow.setVisibility(View.VISIBLE);
                }

                loadingDialog.dismiss();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                loadingDialog.dismiss();
                showToast("Something went wrong");
            }
        });
    }
    private void setOnClickListenerSpecial() {
        listenerSpecial = new SpecialLoanAdapter.RecyclerViewClickListener() {
            @Override
            public void onClick(View v, int position) {
                String selectedLoan = listSpecial.get(position).getTimestamp();
                String selectedID = listSpecial.get(position).getEmployeeID();
                String name = listSpecial.get(position).getName();
                String type = listSpecial.get(position).getLoanType();
                String amount = listSpecial.get(position).getLoanAmount();
                showDataSpecial(selectedID,name,type,amount,selectedLoan);
            }
        };
    }

    private void showDataRegular(String userID,String name, String type, String amount, String selectedID){
        dialog2.setContentView(R.layout.manage_loan_dialog);
        dialog2.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog2.setCancelable(false);
        Button btnApprove= dialog2.findViewById(R.id.btnApprove);
        Button btnReject = dialog2.findViewById(R.id.btnReject);
        Button btnCancel = dialog2.findViewById(R.id.btnCancel);
        TextView txtName = dialog2.findViewById(R.id.txtName);
        TextView loan_amount = dialog2.findViewById(R.id.loan_amount);
        TextView loan_type = dialog2.findViewById(R.id.loan_type);
        TextView txtId = dialog2.findViewById(R.id.txtId);

        txtName.setText(name);
        loan_type.setText(type);
        loan_amount.setText(amount);
        txtId.setText("Employee ID : "+userID);


        btnApprove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                regularLoanDatabase.child(selectedID).child("status").setValue("Approved");
                showToast("Loan has been approved");
                getRegularLoanData();
                dialog2.dismiss();
            }
        });
        btnReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                regularLoanDatabase.child(selectedID).child("status").setValue("Rejected");
                showToast("Loan has been Rejected");
                getRegularLoanData();
                dialog2.dismiss();
            }
        });
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog2.dismiss();
            }
        });
        dialog2.show();
    }
    private void showDataEmergency(String userID,String name, String type, String amount, String selectedID){
        dialog2.setContentView(R.layout.manage_loan_dialog);
        dialog2.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog2.setCancelable(false);
        Button btnApprove= dialog2.findViewById(R.id.btnApprove);
        Button btnReject = dialog2.findViewById(R.id.btnReject);
        Button btnCancel = dialog2.findViewById(R.id.btnCancel);
        TextView txtName = dialog2.findViewById(R.id.txtName);
        TextView loan_amount = dialog2.findViewById(R.id.loan_amount);
        TextView loan_type = dialog2.findViewById(R.id.loan_type);
        TextView txtId = dialog2.findViewById(R.id.txtId);

        txtName.setText(name);
        loan_type.setText(type);
        loan_amount.setText(amount);
        txtId.setText("Employee ID : "+userID);


        btnApprove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                emergencyLoanDatabase.child(selectedID).child("status").setValue("Approved");
                showToast("Emergency Loan has been approved");
                getEmergencyLoanData();
                dialog2.dismiss();
            }
        });
        btnReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                emergencyLoanDatabase.child(selectedID).child("status").setValue("Rejected");
                showToast("Emergency Loan has been Rejected");
                getEmergencyLoanData();
                dialog2.dismiss();
            }
        });
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog2.dismiss();
            }
        });
        dialog2.show();
    }
    private void showDataSpecial(String userID,String name, String type, String amount, String selectedID){
        dialog2.setContentView(R.layout.manage_loan_dialog);
        dialog2.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog2.setCancelable(false);
        Button btnApprove= dialog2.findViewById(R.id.btnApprove);
        Button btnReject = dialog2.findViewById(R.id.btnReject);
        Button btnCancel = dialog2.findViewById(R.id.btnCancel);
        TextView txtName = dialog2.findViewById(R.id.txtName);
        TextView loan_amount = dialog2.findViewById(R.id.loan_amount);
        TextView loan_type = dialog2.findViewById(R.id.loan_type);
        TextView txtId = dialog2.findViewById(R.id.txtId);

        txtName.setText(name);
        loan_type.setText(type);
        loan_amount.setText(amount);
        txtId.setText("Employee ID : "+userID);


        btnApprove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                specialLoanDatabase.child(selectedID).child("status").setValue("Approved");
                showToast("Special Loan has been approved");
                getSpecialLoanData();
                dialog2.dismiss();
            }
        });
        btnReject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                specialLoanDatabase.child(selectedID).child("status").setValue("Rejected");
                showToast("Special Loan has been Rejected");
                getSpecialLoanData();
                dialog2.dismiss();
            }
        });
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog2.dismiss();
            }
        });
        dialog2.show();
    }


    private void showMenu(){
        dialog.setContentView(R.layout.admin_all_loans_dialog);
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



        nav_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminAllLoans.this, AdminDashboard.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminAllLoans.this);
                finish();
            }
        });
        //approved loans
        nav_regular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminAllLoans.this, AdminApprovedLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminAllLoans.this);
                finish();
            }
        });
        //rejected loans
        nav_emergency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminAllLoans.this, AdminRejectedLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminAllLoans.this);
                finish();
            }
        });
        // All Loans
        nav_special.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();

            }
        });
        // User Data
        nav_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminAllLoans.this, AdminManageUser.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminAllLoans.this);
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
        Intent intent = new Intent(AdminAllLoans.this, Login.class);
        startActivity(intent);
        Animatoo.animateSwipeRight(AdminAllLoans.this);
        finish();
    }
    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(AdminAllLoans.this, AdminDashboard.class);
        startActivity(intent);
        Animatoo.animateSwipeLeft(AdminAllLoans.this);
        finish();
    }

}
