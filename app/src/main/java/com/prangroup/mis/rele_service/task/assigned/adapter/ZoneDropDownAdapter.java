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
import com.prgmis.libservice.models.Zone;

import java.util.ArrayList;
import java.util.List;

public class ZoneDropDownAdapter extends ArrayAdapter<Zone> {
    private final List<Zone> zones;

    public ZoneDropDownAdapter(@NonNull Context context, @NonNull List<Zone> zoneList) {
        super(context, 0, zoneList);
        zones = new ArrayList<>(zoneList);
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
        Zone zone = getItem(position);
        if (zone != null) {
            tvName.setText(zone.getZoneName() /*+ "[" + zone.getStaffId() + "]"*/);
        }
        return convertView;
    }

    private final Filter shopFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            FilterResults results = new FilterResults();
            List<Zone> suggestions = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                suggestions.addAll(zones);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();

                for (Zone item : zones) {
                    if (item.getZoneName().toLowerCase().contains(filterPattern) ||
                            item.getZoneId().toLowerCase().contains(filterPattern)) {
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
            return ((Zone) resultValue).getZoneName() /*+ "[" + ((Zone) resultValue).getStaffId() + "]"*/;
        }
    };
}
