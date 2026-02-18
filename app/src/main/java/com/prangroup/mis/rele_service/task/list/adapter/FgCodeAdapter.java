package com.prangroup.mis.rele_service.task.list.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import com.prangroup.mis.rele_service.R;
import com.prgmis.libservice.models.ModelCode;

import java.util.ArrayList;
import java.util.List;

public class FgCodeAdapter extends BaseAdapter implements Filterable {

    private final List<ModelCode> models;
    private List<ModelCode> filters;
    private final Context context;
    private final FgCodeItemClickListener fgCodeItemClickListener;

    public FgCodeAdapter(Context context, List<ModelCode> models, FgCodeItemClickListener fgCodeItemClickListener) {
        this.models = models;
        this.filters = models;
        this.context = context;
        this.fgCodeItemClickListener = fgCodeItemClickListener;
    }

    @Override
    public int getCount() {
        return filters.size();
    }

    @Override
    public Object getItem(int position) {
        return filters.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }


    public static class ViewHolder {
        TextView code;
        TextView name;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        final ViewHolder holder;
        if (view == null) {
            holder = new ViewHolder();
            view = View.inflate(context, R.layout.item_fg_code, null);
            // init
            holder.name = view.findViewById(R.id.tv_name);
            holder.code = view.findViewById(R.id.tv_code);
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }
        // set
        holder.code.setText(filters.get(i).getFgCode());
        holder.name.setText(filters.get(i).getName());
        // click listener
        view.setOnClickListener(view1 -> fgCodeItemClickListener.itemClick(filters.get(i), i));
        return view;
    }


    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {

                FilterResults filterResults = new FilterResults();
                if (constraint == null || constraint.length() == 0) {
                    filterResults.count = models.size();
                    filterResults.values = models;

                } else {
                    List<ModelCode> resultsModel = new ArrayList<>();
                    String searchStr = constraint.toString().toLowerCase().trim();

                    for (ModelCode itemsModel : models) {
                        if (itemsModel.getName().toLowerCase().trim().contains(searchStr) || itemsModel.getFgCode().contains(searchStr)) {
                            resultsModel.add(itemsModel);

                        }
                        filterResults.count = resultsModel.size();
                        filterResults.values = resultsModel;
                    }
                }
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                filters = (List<ModelCode>) results.values;
                notifyDataSetChanged();
            }
        };
    }

}

