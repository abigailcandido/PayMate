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
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Currency;

public class LoanStatus extends AppCompatActivity {

    ImageView open_menu;
    Vibrator vibrator;
    Button btnRegular,btnEmergency,btnSpecial;

    String employeeID,fullName;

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
        setContentView(R.layout.loan_status_layout);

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

        employeeID = getIntent().getStringExtra("employeeID");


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

        getRegularLoanData(employeeID);
        getEmergencyLoanData(employeeID);
        getSpecialLoanData(employeeID);

        getUserData(employeeID);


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
    private void getRegularLoanData(String employeeID) {
        Query checkUser = regularLoanDatabase.orderByChild("employeeID").equalTo(employeeID);
        checkUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        RegularLoanModel user = dataSnapshot.getValue(RegularLoanModel.class);
                        if (user != null) {
                            list.add(user); // Add all records regardless of status
                        }
                    }
                    if (!list.isEmpty()) {
                        viewRegularLoans.setVisibility(View.VISIBLE);
                    } else {
                        viewRegularLoans.setVisibility(View.GONE);
                    }
                    regularLoanAdapter.notifyDataSetChanged();
                } else {
                    viewRegularLoans.setVisibility(View.GONE);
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

            }
        };
    }

    private void getEmergencyLoanData(String employeeID) {
        Query checkUser = emergencyLoanDatabase.orderByChild("employeeID").equalTo(employeeID);
        checkUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listEmergency.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        EmergencyLoanModel user = dataSnapshot.getValue(EmergencyLoanModel.class);
                        if (user != null) {
                            listEmergency.add(user); // Add all records regardless of status
                        }
                    }
                    if (!listEmergency.isEmpty()) {
                        viewEmergencyLoans.setVisibility(View.VISIBLE);
                    } else {
                        viewEmergencyLoans.setVisibility(View.GONE);
                    }
                    emergencyLoanAdapter.notifyDataSetChanged();
                } else {
                    viewEmergencyLoans.setVisibility(View.GONE);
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

            }
        };
    }

    private void getSpecialLoanData(String employeeID) {
        Query checkUser = specialLoanDatabase.orderByChild("employeeID").equalTo(employeeID);
        checkUser.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listSpecial.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        RegularLoanModel user = dataSnapshot.getValue(RegularLoanModel.class);
                        if (user != null) {
                            listSpecial.add(user); // Add all records regardless of status
                        }
                    }
                    if (!listSpecial.isEmpty()) {
                        viewSpecialLoans.setVisibility(View.VISIBLE);
                    } else {
                        viewSpecialLoans.setVisibility(View.GONE);
                    }
                    specialLoanAdapter.notifyDataSetChanged();
                } else {
                    viewSpecialLoans.setVisibility(View.GONE);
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

            }
        };
    }




    private void showMenu(){
        dialog.setContentView(R.layout.user_menu_status_dialog);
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
                Intent intent = new Intent(LoanStatus.this, UserDashboard.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(LoanStatus.this);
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
                Intent intent = new Intent(LoanStatus.this, EmergencyLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(LoanStatus.this);
                finish();
            }
        });
        nav_special.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(LoanStatus.this, SpecialLoan.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(LoanStatus.this);
                finish();
            }
        });
        nav_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(LoanStatus.this, LoanStatus.class);
                intent.putExtra("employeeID", employeeID);
                startActivity(intent);
                Animatoo.animateSwipeLeft(LoanStatus.this);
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
        Intent intent = new Intent(LoanStatus.this, Login.class);
        startActivity(intent);
        Animatoo.animateSwipeRight(LoanStatus.this);
        finish();
    }
    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(LoanStatus.this, UserDashboard.class);
        intent.putExtra("employeeID", employeeID);
        startActivity(intent);
        Animatoo.animateSwipeLeft(LoanStatus.this);
        finish();
    }

}
