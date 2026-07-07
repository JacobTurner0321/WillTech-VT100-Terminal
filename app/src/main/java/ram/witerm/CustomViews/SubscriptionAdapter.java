package ram.witerm.CustomViews;

import android.app.Activity;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.anjlab.android.iab.v3.BillingProcessor;

import java.util.ArrayList;

import ram.witerm.R;

/**
 * Created by Kamilla on 3/16/2018.
 */

public class SubscriptionAdapter extends RecyclerView.Adapter<SubscriptionAdapter.MyViewHolder1> {


    private ArrayList<Subscription> subscriptions;
    private BillingProcessor bp;
    private Activity activity;

    public SubscriptionAdapter(ArrayList<Subscription> subscriptions, BillingProcessor bp, Activity act) {
        this.subscriptions = subscriptions;
        this.bp = bp;
        this.activity = act;
    }



    public class MyViewHolder1 extends RecyclerView.ViewHolder {
        public TextView titleTextView;
        public TextView descriptionTextView;
        public TextView priceTextView;

        public Button buyButton;


        public MyViewHolder1(View view) {
            super(view);
            titleTextView = (TextView) view.findViewById(R.id.shop_list_row_titleTextView);
            descriptionTextView = (TextView) view.findViewById(R.id.shop_list_row_descriptionTextView);
            priceTextView = (TextView) view.findViewById(R.id.shop_list_row_priceTextView);

            buyButton = (Button) view.findViewById(R.id.shop_list_row_buyButton);
        }
    }


    @Override
    public SubscriptionAdapter.MyViewHolder1 onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.shop_item, parent, false);

        return new MyViewHolder1(itemView);
    }

    @Override
    public void onBindViewHolder(SubscriptionAdapter.MyViewHolder1 holder, int position) {
        Subscription shopData = subscriptions.get(position);
        String key = shopData.getId();
        holder.titleTextView.setText(shopData.getName());
        holder.descriptionTextView.setText(shopData.getDescription());
        holder.priceTextView.setText(shopData.getPrice());

//        Log.d("SubAdapter", shopData.getName());
//        Log.d("SubAdapter", shopData.getDescription());

        final int fposition = position;


        String url = "https://api.fixer.io/latest?";

        //Double newPrice = currencyRate * Double.parseDouble(shopData.getPrice());
        //Log.d("Preco: " + shopData.getPrice(), String.valueOf(newPrice));
        //holder.priceTextView.setText(String.format("%.2f", newPrice));
        holder.priceTextView.setText(shopData.getPrice());
        // holder.priceTextView.showCurrencySymbol();





//        Typeface font= Typeface.createFromAsset(holder.titleTextView.getContext().getAssets(),"fonts/CenturyGothicRegular.ttf");
//        holder.titleTextView.setTypeface(font);
//        holder.descriptionTextView.setTypeface(font);
//        holder.priceTextView.setTypeface(font);


        holder.buyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                   bp.subscribe(activity, subscriptions.get(fposition).getId());



            }
        });

    }

    @Override
    public int getItemCount() {
        return subscriptions.size();
    }
}
