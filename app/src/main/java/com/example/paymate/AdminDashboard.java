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

public class AdminDashboard extends AppCompatActivity {

    ImageView open_menu;
    CardView cardApproved,cardRejected,cardAll,cardUser;
    Vibrator vibrator;
    FirebaseDatabase db;
    Dialog dialog,loadingDialog,dialog2;
    DatabaseReference userDatabase,regularLoanDatabase,specialLoanDatabase,emergencyLoanDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this,R.color.white));
        setContentView(R.layout.admin_dashboard_layout);

        open_menu = (ImageView) findViewById(R.id.open_menu);
        cardApproved = (CardView) findViewById(R.id.cardApproved);
        cardRejected = (CardView) findViewById(R.id.cardRejected);
        cardAll = (CardView) findViewById(R.id.cardAll);
        cardUser = (CardView) findViewById(R.id.cardUser);

        dialog = new Dialog(this);
        loadingDialog = new Dialog(this);
        dialog2 =  new Dialog(this);

        db = FirebaseDatabase.getInstance();
        userDatabase = db.getReference("UserAccount");
        regularLoanDatabase = db.getReference("RegularLoan");
        specialLoanDatabase = db.getReference("SpecialLoan");
        emergencyLoanDatabase = db.getReference("EmergencyLoan");

        vibrator = (Vibrator)getSystemService(VIBRATOR_SERVICE);


        open_menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                showMenu();
            }
        });
        cardApproved.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(AdminDashboard.this, AdminApprovedLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminDashboard.this);
                finish();
            }
        });
        cardRejected.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(AdminDashboard.this, AdminRejectedLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminDashboard.this);
                finish();
            }
        });
        cardAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(AdminDashboard.this, AdminAllLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminDashboard.this);
                finish();
            }
        });
        cardUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                Intent intent = new Intent(AdminDashboard.this, AdminManageUser.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminDashboard.this);
                finish();
            }
        });


    }

    private void showMenu(){
        dialog.setContentView(R.layout.admin_menu_dialog);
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
            }
        });
        //approved loans
        nav_regular.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminDashboard.this, AdminApprovedLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminDashboard.this);
                finish();
            }
        });
        //rejected loans
        nav_emergency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminDashboard.this, AdminRejectedLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminDashboard.this);
                finish();
            }
        });
        // All Loans
        nav_special.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminDashboard.this, AdminAllLoans.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminDashboard.this);
                finish();
            }
        });
        // User Data
        nav_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vibrator.vibrate(80);
                dialog.dismiss();
                Intent intent = new Intent(AdminDashboard.this, AdminManageUser.class);
                startActivity(intent);
                Animatoo.animateSwipeLeft(AdminDashboard.this);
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
        Intent intent = new Intent(AdminDashboard.this, Login.class);
        startActivity(intent);
        Animatoo.animateSwipeRight(AdminDashboard.this);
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
