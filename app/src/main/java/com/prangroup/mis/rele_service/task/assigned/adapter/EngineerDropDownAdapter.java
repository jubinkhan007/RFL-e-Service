package com.prangroup.mis.rele_service.task.assigned.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.prangroup.mis.rele_service.R;
import com.prgmis.libservice.models.Engineer;

import java.util.ArrayList;
import java.util.List;

public class EngineerDropDownAdapter extends ArrayAdapter<Engineer> {
    private final List<Engineer> engineers;

    public EngineerDropDownAdapter(@NonNull Context context, @NonNull List<Engineer> engineerList) {
        super(context, 0, engineerList);
        engineers = new ArrayList<>(engineerList);
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return shopFilter;
    }

    @SuppressLint("SetTextI18n")
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(
                    R.layout.item_sp_option, parent, false
            );
        }
        TextView tvName = convertView.findViewById(R.id.tv_sp_option);
        Engineer engineer = getItem(position);
        if (engineer != null) {
            tvName.setText(engineer.getEngineerName() /*+ "[" + engineer.getStaffId() + "]"*/);
        }
        return convertView;
    }

    private final Filter shopFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults results = new FilterResults();
            List<Engineer> suggestions = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                suggestions.addAll(engineers);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();

                for (Engineer item : engineers) {
                    if (item.getEngineerName().toLowerCase().contains(filterPattern) ||
                            item.getStaffId().toLowerCase().contains(filterPattern)) {
                        suggestions.add(item);
                    }
                }
            }

            results.values = suggestions;
            results.count = suggestions.size();

            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            clear();
            addAll((List) results.values);
            notifyDataSetChanged();
        }

        @Override
        public CharSequence convertResultToString(Object resultValue) {
            return ((Engineer) resultValue).getEngineerName() /*+ "[" + ((Engineer) resultValue).getStaffId() + "]"*/;
        }
    };
}
