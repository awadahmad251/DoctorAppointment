package com.doctorappointment.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.doctorappointment.R;
import com.doctorappointment.models.Doctor;
import com.google.android.material.button.MaterialButton;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    private Context context;
    private List<Doctor> doctorList;
    private OnDoctorClickListener listener;

    public interface OnDoctorClickListener {
        void onDoctorClick(Doctor doctor);
        void onFavoriteClick(Doctor doctor, int position);
        void onBookClick(Doctor doctor);
    }

    public DoctorAdapter(Context context, List<Doctor> doctorList, OnDoctorClickListener listener) {
        this.context = context;
        this.doctorList = doctorList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_doctor, parent, false);
        return new DoctorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        Doctor doctor = doctorList.get(position);
        holder.bind(doctor, position);
    }

    @Override
    public int getItemCount() {
        return doctorList.size();
    }

    class DoctorViewHolder extends RecyclerView.ViewHolder {
        CircleImageView imgDoctor;
        TextView tvDoctorName, tvSpecialization, tvRating, tvExperience, tvPatients;
        ImageView imgFavorite;
        MaterialButton btnBook;

        DoctorViewHolder(@NonNull View itemView) {
            super(itemView);
            imgDoctor = itemView.findViewById(R.id.imgDoctor);
            tvDoctorName = itemView.findViewById(R.id.tvDoctorName);
            tvSpecialization = itemView.findViewById(R.id.tvSpecialization);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvExperience = itemView.findViewById(R.id.tvExperience);
            tvPatients = itemView.findViewById(R.id.tvPatients);
            imgFavorite = itemView.findViewById(R.id.imgFavorite);
            btnBook = itemView.findViewById(R.id.btnBook);
        }

        void bind(Doctor doctor, int position) {
            tvDoctorName.setText(doctor.getName());
            tvSpecialization.setText(doctor.getSpecialization());
            tvRating.setText(String.valueOf(doctor.getRating()));
            tvExperience.setText(doctor.getExperience() + " Years Exp.");
            
            if (tvPatients != null) {
                tvPatients.setText(doctor.getPatients() + "+ Patients");
            }
            
            // Set default profile image
            imgDoctor.setImageResource(R.drawable.ic_profile_placeholder);

            // Set favorite icon
            imgFavorite.setImageResource(doctor.isFavorite() 
                ? R.drawable.ic_heart 
                : R.drawable.ic_favorite_border);

            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDoctorClick(doctor);
                }
            });

            imgFavorite.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteClick(doctor, position);
                }
            });

            if (btnBook != null) {
                btnBook.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onBookClick(doctor);
                    }
                });
            }
        }
    }
}
