package ram.witerm.CustomViews;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.support.v7.widget.RecyclerView;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.h6ah4i.android.widget.advrecyclerview.draggable.DraggableItemAdapter;
import com.h6ah4i.android.widget.advrecyclerview.draggable.ItemDraggableRange;
import com.h6ah4i.android.widget.advrecyclerview.utils.AbstractDraggableItemViewHolder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ram.witerm.R;

/**
 * Created by Kamilla on 2/20/2018.
 */



public class DraggableStaggeredGridAdapter  extends RecyclerView.Adapter<DraggableStaggeredGridAdapter.MyViewHolder> implements ItemTouchHelperAdapter {

    private static final String PREFS_TAG = "SharedPrefs";
    private static final String PRODUCT_TAG = "MyProduct";

    List<ButtonItem> items;
    private static ClickListener mClickListener;
    private Context context;

    public DraggableStaggeredGridAdapter(Context context, List<ButtonItem> buttons) {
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
        if(position == 15){
            return 1;
        }else {
            return 0;
        }

    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        if(viewType == 0){
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_layout, parent, false);


            int height = (parent.getMeasuredHeight() / 5) * 1;
            int width = itemView.getMeasuredWidth();

            itemView.getLayoutParams().height = (parent.getMeasuredHeight() / 5) * 1;
            MyViewHolder holder = new  MyViewHolder(itemView);
            return holder;
        }else{
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_layout2, parent, false);


            itemView.getLayoutParams().height = (parent.getMeasuredHeight() / 5) * 2;
            MyViewHolder holder = new  MyViewHolder(itemView);

            return holder;
        }


    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {

        holder.button.setText(items.get(position).getButtonText());
        holder.button.setBackgroundColor(Color.parseColor(items.get(position).getBackgroundColor()));
        holder.button.setTextColor(Color.parseColor(items.get(position).getTextColor()));
        holder.button.setTextSize(20);
        if(items.get(position).getButtonText().equals("ENTER")){
            holder.button.setTextSize(15);
            //holder.button.setTextColor(Color.parseColor("#2e3190"));
        }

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

    private List<ButtonItem> getDataFromSharedPreferences(){
        Gson gson = new Gson();
        List<ButtonItem> productFromShared = new ArrayList<>();
        SharedPreferences sharedPref = context.getApplicationContext().getSharedPreferences(PREFS_TAG, Context.MODE_PRIVATE);
        String jsonPreferences = sharedPref.getString(PRODUCT_TAG, "");

        Type type = new TypeToken<List<ButtonItem>>() {}.getType();
        productFromShared = gson.fromJson(jsonPreferences, type);



        return productFromShared;
    }

    private void setDataFromSharedPreferences(List<ButtonItem> curProduct){
        Gson gson = new Gson();
        String jsonCurProduct = gson.toJson(curProduct);
        Log.d("SharedPreferences", jsonCurProduct);
        SharedPreferences sharedPref = context.getApplicationContext().getSharedPreferences(PREFS_TAG, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();

        editor.putString(PRODUCT_TAG, jsonCurProduct);
        editor.commit();
    }


}
