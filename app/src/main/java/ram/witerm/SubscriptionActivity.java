package ram.witerm;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.DefaultItemAnimator;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.widget.TextView;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.SkuDetails;
import com.anjlab.android.iab.v3.TransactionDetails;

import java.util.ArrayList;

import ram.witerm.CustomViews.Subscription;
import ram.witerm.CustomViews.SubscriptionAdapter;

public class SubscriptionActivity extends AppCompatActivity  implements BillingProcessor.IBillingHandler{

    BillingProcessor bp;

    private RecyclerView recyclerView;
    private SubscriptionAdapter mAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscription);

        bp = BillingProcessor.newBillingProcessor(this, "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAliYGmyLhA1pxGkxY6VgajNPe/iXhzufONPoxu69d3T2Z/+L/Ifwrq7ki6VrNdHt9kO4Km2rlZCKnl0m8bhNjxU4Y2UDqTcWiAafTXYrY7aEAQ7U41dHnnYgtHDYqTbJT10ndsZpsZewxCLM95R7b2Rh79KaQCpiPl4qDQC+U8mTp1IvgQIDJJtPA84v/AKcWZByA68nQoTJefJ+Itha8mOUtVgkEU0UbKDusVnK3+S8XLA729ZK7S1pp2fSGnoa0Vhq9UatH8vItJdxNQc601bNEZtJDSWivc2VEkLllpd5N9clMj++fQ09ymso6UxEc2b5s39j30Tno1peBF2N2IwIDAQAB", this); // doesn't bind
        bp.initialize(); // binds

        recyclerView = (RecyclerView) findViewById(R.id.subRecycler);
        ArrayList<Subscription> s = new ArrayList<>();
        mAdapter = new SubscriptionAdapter(s, bp, SubscriptionActivity.this);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(SubscriptionActivity.this);
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setAdapter(mAdapter);


    }

    @Override
    public void onDestroy() {
        if (bp != null) {
            bp.release();
        }
        super.onDestroy();
    }


    @Override
    public void onBillingInitialized() {
    /*
    * Called when BillingProcessor was initialized and it's ready to purchase
    */

        ArrayList<String> ids = new ArrayList<>();
        ArrayList<Subscription> subs = new ArrayList<>();

        ids.add("licencamensal");
        ids.add("licenca_trimestral");
        ids.add("licenca_semestral");
        ids.add("licenca_anual");


        boolean isAvailable = BillingProcessor.isIabServiceAvailable(SubscriptionActivity.this);
        Log.d("SkuDetails", String.valueOf(isAvailable));
        if(isAvailable) {

            for(int i = 0; i < ids.size(); i++){

                try {
                    SkuDetails skuDetails = bp.getSubscriptionListingDetails(ids.get(i));
                    if (skuDetails != null) {
                        Log.d("Billing", skuDetails.productId);
                        Log.d("Billing", skuDetails.title);
                        Log.d("Billing", skuDetails.description);
                        Log.d("Billing", skuDetails.priceText);
                        Subscription subscription = new Subscription();
                        subscription.setId(skuDetails.productId);
                        subscription.setName(skuDetails.title);
                        subscription.setDescription(skuDetails.description);
                        subscription.setPrice(skuDetails.priceText);
                        subs.add(subscription);


                    }


                } catch (Exception e) {
                    Log.d("Billing", e.getMessage());
                }
            }

            mAdapter = new SubscriptionAdapter(subs, bp, SubscriptionActivity.this);

            recyclerView.setAdapter(mAdapter);



        }


    }

    @Override
    public void onProductPurchased(String productId, TransactionDetails details) {
    /*
    * Called when requested PRODUCT ID was successfully purchased
    */

        bp.consumePurchase(productId);
        SharedPreferences _Preferencias = getApplicationContext().getSharedPreferences("nanodev.terminal.configuracoes", Context.MODE_PRIVATE);
        int orientation = _Preferencias.getInt("Orientacao", 1);
        if(orientation == 2){
            Intent i = new Intent(this, Main2Activity.class);
            startActivity(i);
            finish();
        }else{
            Intent i = new Intent(SubscriptionActivity.this, MainActivity.class);
            startActivity(i);
            finish();
        }

    }

    @Override
    public void onBillingError(int errorCode, Throwable error) {
    /*
    * Called when some error occurred. See Constants class for more details
    *
    * Note - this includes handling the case where the user canceled the buy dialog:
    * errorCode = Constants.BILLING_RESPONSE_RESULT_USER_CANCELED
    */
    }

    @Override
    public void onPurchaseHistoryRestored() {
    /*
    * Called when purchase history was restored and the list of all owned PRODUCT ID's
    * was loaded from Google Play
    */
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (!bp.handleActivityResult(requestCode, resultCode, data)) {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

}
