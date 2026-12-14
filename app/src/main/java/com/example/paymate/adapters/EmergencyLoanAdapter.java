package com.example.paymate.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.paymate.R;
import com.example.paymate.models.EmergencyLoanModel;
import com.example.paymate.models.RegularLoanModel;

import java.util.ArrayList;

public class EmergencyLoanAdapter extends RecyclerView.Adapter<EmergencyLoanAdapter.MyViewHolder> {
    Context context;
    ArrayList<EmergencyLoanModel> listEmergency;

    private RecyclerViewClickListener listenerEmergency;


    public EmergencyLoanAdapter(Context context, ArrayList<EmergencyLoanModel> list, RecyclerViewClickListener listener) {
        this.context = context;
        this.listEmergency = list;
        this.listenerEmergency = listener;

    }

    @NonNull
    @Override
    public EmergencyLoanAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.emergency_loan_details_display,parent,false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull EmergencyLoanAdapter.MyViewHolder holder, int position) {
        EmergencyLoanModel user = listEmergency.get(position);
        holder.user_FullName.setText(user.getName());
        holder.user_ID.setText(user.getEmployeeID());
        holder.loan_type.setText(user.getLoanType());
        holder.loan_amount.setText(user.getLoanAmount());
        holder.loan_months.setText(user.getMonthsPay());
        holder.loan_interest_rate.setText(user.getInterestRate());
        holder.loan_interest.setText(user.getLoanInterest());
        holder.loan_charge.setText(user.getServiceCharge());
        holder.loan_monthly.setText(user.getMonthlyAmortization());
        holder.take_home_loan.setText(user.getTakeHomeLoan());
        holder.payment_mode.setText(user.getPaymentMode());
        holder.loan_status.setText(user.getStatus());

    }

    @Override
    public int getItemCount() {
        return listEmergency.size();
    }

    public interface RecyclerViewClickListener{
        void onClick(View v, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView user_FullName,user_ID,loan_type,loan_amount,loan_months,loan_interest_rate,loan_interest,loan_charge,loan_monthly,take_home_loan,payment_mode,loan_status;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            user_FullName = itemView.findViewById(R.id.user_FullName);
            user_ID = itemView.findViewById(R.id.employee_id);
            loan_type = itemView.findViewById(R.id.loan_type);
            loan_amount = itemView.findViewById(R.id.loan_amount);
            loan_months = itemView.findViewById(R.id.loan_months);
            loan_interest_rate = itemView.findViewById(R.id.loan_interest_rate);
            loan_interest = itemView.findViewById(R.id.loan_interest);
            loan_charge = itemView.findViewById(R.id.loan_charge);
            loan_monthly = itemView.findViewById(R.id.loan_monthly);
            take_home_loan = itemView.findViewById(R.id.take_home_loan);
            payment_mode = itemView.findViewById(R.id.payment_mode);
            loan_status = itemView.findViewById(R.id.loan_status);


            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View itemView) {
            listenerEmergency.onClick(itemView, getAdapterPosition());
        }
    }
}

