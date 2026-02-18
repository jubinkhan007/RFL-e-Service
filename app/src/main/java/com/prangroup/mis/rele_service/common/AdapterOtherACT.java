package com.prangroup.mis.rele_service.common;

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
import com.prgmis.libservice.models.OtherPart;

import java.util.ArrayList;
import java.util.List;

public class AdapterOtherACT extends ArrayAdapter<OtherPart> {
    private final List<OtherPart> techList;

    public AdapterOtherACT(@NonNull Context context, @NonNull List<OtherPart> techs) {
        super(context, 0, techs);
        techList = new ArrayList<>(techs);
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
        OtherPart tech = getItem(position);
        if (tech != null) {
            tvName.setText(tech.getName() + "[" + tech.getId() + "]");
        }
        return convertView;
    }

    private final Filter shopFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults results = new FilterResults();
            List<OtherPart> suggestions = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                suggestions.addAll(techList);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();

                for (OtherPart item : techList) {
                    if (item.getName().toLowerCase().contains(filterPattern)) {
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
            return (((OtherPart) resultValue).getName()) + "[" + (((OtherPart) resultValue).getName()) + "]";

        }
    };
}
