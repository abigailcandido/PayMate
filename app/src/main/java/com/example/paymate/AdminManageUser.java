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
import com.example.paymate.adapters.UserAdapter;
import com.example.paymate.models.UserModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.makeramen.roundedimageview.RoundedImageView;
import com.squareup.picasso.Picasso;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Currency;

public class AdminManageUser extends AppCompatActivity {

    ImageView open_menu;
    Vibrator vibrator;
    FirebaseDatabase db;

    RecyclerView viewUsers;
    Dialog dialog,loadingDialog,dialog2;
    DatabaseReference userDatabase,regularLoanDatabase,specialLoanDatabase,emergencyLoanDatabase;

    ArrayList<UserModel> list;
    UserAdapter userAdapter;

    private UserAdapter.RecyclerViewClickListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this,R.color.white));
        setContentView(R.layout.admin_manage_user_layout);

        open_menu = (ImageView) findViewById(R.id.open_menu);
        viewUsers = (RecyclerView) findViewById(R.id.viewUsers);


        dialog = new Dialog(this);
        loadingDialog = new Dialog(this);
        dialog2 =  new Dialog(this);

        db = FirebaseDatabase.getInstance();
        userDatabase = db.getReference("UserAccount");
        regularLoanDatabase = db.getReference("RegularLoan");
        specialLoanDatabase = db.getReference("SpecialLoan");
        emergencyLoanDatabase = db.getReference("EmergencyLoan");

        vibrator = (Vibrator)getSystemService(VIBRATOR_SERVICE);

        setOnClickListener();
        list         = new ArrayList<>();
        viewUsers.setLayoutManager(new LinearLayoutManager(this));
        userAdapter  = new UserAdapter(this, list, listener);
        viewUsers.setAdapter(userAdapter);

        getUserData();


        open_menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                showMenu();
            }
        });



    }
    private void showLoadingDialog() {
        loadingDialog.setContentView(R.layout.loading_dialog);
        loadingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        loadingDialog.setCancelable(false);
        TextView progress_text = loadingDialog.findViewById(R.id.progress_text);
        progress_text.setText("Loading Data");

        loadingDialog.show();
    }
    private void getUserData() {
        showLoadingDialog();
        userDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                        UserModel user = dataSnapshot.getValue(UserModel.class);
                        if (user != null) {
                            list.add(user);
                        }
                    }
                    viewUsers.setVisibility(View.VISIBLE);
                   // infoShow.setVisibility(View.GONE);
                    userAdapter.notifyDataSetChanged();
                } else {
                    viewUsers.setVisibility(View.INVISIBLE);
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

    private void setOnClickListener() {
        listener = new UserAdapter.RecyclerViewClickListener() {
            @Override
            public void onClick(View v, int position) {
                String selectedID = list.get(position).getEmployeeID();
                String name = list.get(position).getName();
                String salary = list.get(position).getBasicSalary();
                String hired = list.get(position).getDateHired();

                showUser(selectedID,name,salary,hired);

            }
        };
    }

    private void showUser(String userID,String name, String salary, String hired){
        dialog2.setContentView(R.layout.manage_user_dialog);
        dialog2.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog2.setCancelable(false);
        Button btnDelete = dialog2.findViewById(R.id.btnDelete);
        Button btnCancel = dialog2.findViewById(R.id.btnCancel);
        TextView txtName = dialog2.findViewById(R.id.txtName);
        TextView txtSalary = dialog2.findViewById(R.id.txtSalary);
        TextView txtHired = dialog2.findViewById(R.id.txtHired);
        TextView txtId = dialog2.findViewById(R.id.txtId);

        txtName.setText(name);
        txtHired.setText("Date hired : "+hired);
        txtId.setText("Employee ID : "+userID);

        if (salary != null && !salary.isEmpty()) {
            try {
                // Parse the salary to a double
                double salaryValue = Double.parseDouble(salary);

                // Format the salary with the peso sign and commas
                NumberFormat formatter = NumberFormat.getCurrencyInstance();
                formatter.setCurrency(Currency.getInstance("PHP")); // Set the currency to PHP
                String formattedSalary = formatter.format(salaryValue);

                // Set the formatted salary to the TextView
                txtSalary.setText("Basic Salary : "+formattedSalary);
            } catch (NumberFormatException e) {
                txtSalary.setText("Invalid salary value");
            }
        } else {
            txtSalary.setText("Salary not available");
        }






        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog2.dismiss();
                userDatabase.child(userID).removeValue();
                getUserData();
                showToast("User Deleted Successfully");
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
        dialog.setContentView(R.layout.admin_view_records_dialog);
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
                Intent intent = new Intent(AdminManageUser.this, AdminDashboard.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminManageUser.this);
                finish();
            }
        });
        //approved loans
        nav_regular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminManageUser.this, AdminApprovedLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminManageUser.this);
                finish();
            }
        });
        //rejected loans
        nav_emergency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminManageUser.this, AdminRejectedLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminManageUser.this);
                finish();
            }
        });
        // All Loans
        nav_special.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminManageUser.this, AdminAllLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminManageUser.this);
                finish();
            }
        });
        // User Data
        nav_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();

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
        Intent intent = new Intent(AdminManageUser.this, Login.class);
        startActivity(intent);
        Animatoo.animateSwipeRight(AdminManageUser.this);
        finish();
    }
    private void showToast(String message){
        Toast.makeText(getApplicationContext(),message,Toast.LENGTH_SHORT).show();
    }
    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        Intent intent = new Intent(AdminManageUser.this, AdminDashboard.class);
        startActivity(intent);
        Animatoo.animateSwipeLeft(AdminManageUser.this);
        finish();
    }

}
