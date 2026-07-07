package ram.witerm.CustomViews;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.StaggeredGridLayoutManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.h6ah4i.android.widget.advrecyclerview.utils.AbstractDraggableItemViewHolder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ram.witerm.R;

/**
 * Created by Kamilla on 3/2/2018.
 */

public class DraggableStaggeredGridHorizontalAdapter extends RecyclerView.Adapter<DraggableStaggeredGridHorizontalAdapter.MyViewHolder> implements ItemTouchHelperAdapter {

    private static final String PREFS_TAG = "SharedPrefsH";
    private static final String PRODUCT_TAG = "MyProductH";

    List<ButtonItem> items;
    private static ClickListener mClickListener;
    private Context context;

    public DraggableStaggeredGridHorizontalAdapter(Context context, List<ButtonItem> buttons) {
        setHasStableIds(true);
        items = buttons;
        this.context = context;
    }

    public List<ButtonItem> getItems() {
        return items;
    }

    public void setItems(List<ButtonItem> items) {
        this.items = items;
    }

    public void setClickListener(ClickListener callback) {
        mClickListener = callback;
    }


    @Override
    public int getItemViewType(int position) {
        if(position == 32){
            return 1;
        }else if(position == 38){
            return 3;
        }else if(position == 39){
            return 4;
        }else {
            return 0;
        }

    }

    @Override
    public DraggableStaggeredGridHorizontalAdapter.MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        if(viewType == 0){
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_layout, parent, false);


            int height = (parent.getMeasuredHeight() / 5) * 1;
            int width = itemView.getMeasuredWidth();

            itemView.getLayoutParams().height = (parent.getMeasuredHeight() / 4) * 1;
            DraggableStaggeredGridHorizontalAdapter.MyViewHolder holder = new DraggableStaggeredGridHorizontalAdapter.MyViewHolder(itemView);
            return holder;
        }else if(viewType == 1){
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_layout2, parent, false);


            itemView.getLayoutParams().height = (parent.getMeasuredHeight() / 4) * 2;
            DraggableStaggeredGridHorizontalAdapter.MyViewHolder holder = new DraggableStaggeredGridHorizontalAdapter.MyViewHolder(itemView);

            return holder;
        }else if(viewType == 3){
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_layout, parent, false);


            int height = (parent.getMeasuredHeight() / 4) * 1;
            int width = itemView.getMeasuredWidth();

            itemView.getLayoutParams().height = (parent.getMeasuredHeight() / 4) * 1;
            itemView.getLayoutParams().width = (parent.getMeasuredWidth()/11) * 2;
            DraggableStaggeredGridHorizontalAdapter.MyViewHolder holder = new DraggableStaggeredGridHorizontalAdapter.MyViewHolder(itemView);
            return holder;

            /////////////////////
        }else{
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_layout, parent, false);


            int height = (parent.getMeasuredHeight() / 4) * 1;
            int width = itemView.getMeasuredWidth();

            itemView.getLayoutParams().height = (parent.getMeasuredHeight() / 4) * 1;
            DraggableStaggeredGridHorizontalAdapter.MyViewHolder holder = new DraggableStaggeredGridHorizontalAdapter.MyViewHolder(itemView);
            return holder;
        }


    }

    @Override
    public void onBindViewHolder(DraggableStaggeredGridHorizontalAdapter.MyViewHolder holder, int position) {
        holder.button.setText(items.get(position).getButtonText());
        holder.button.setBackgroundColor(Color.parseColor(items.get(position).getBackgroundColor()));
        holder.button.setTextColor(Color.parseColor(items.get(position).getTextColor()));




    }

    @Override
    public boolean onItemMove(int fromPosition, int toPosition) {
        /*
        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Collections.swap(items, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Collections.swap(items, i, i - 1);
            }
        }
            */


        Collections.swap(items, fromPosition, toPosition);
        //notifyItemChanged(toPosition);
        //notifyAll();
        notifyItemMoved(fromPosition, toPosition);
        return true;
    }

    @Override
    public boolean canDropOver(RecyclerView recyclerView, RecyclerView.ViewHolder current, RecyclerView.ViewHolder target){
        return current.getItemViewType() == target.getItemViewType();
    }

    @Override
    public void onItemRelease() {

        notifyDataSetChanged();
        //setDataFromSharedPreferences(items);
    }


    @Override
    public void onItemDismiss(int position) {

    }

    public static class MyViewHolder extends AbstractDraggableItemViewHolder implements View.OnClickListener{
        TextView button;
        View dragHandle;

        public MyViewHolder(View v) {
            super(v);
            button = (TextView) v.findViewById(android.R.id.text1);
            dragHandle = v.findViewById(R.id.drag_handle);
            v.setOnClickListener(this);

        }


        @Override
        public void onClick(View view) {
            mClickListener.onClick(view, getAdapterPosition());
        }
    }






    @Override
    public int getItemCount() {
        return items.size();
    }







}
