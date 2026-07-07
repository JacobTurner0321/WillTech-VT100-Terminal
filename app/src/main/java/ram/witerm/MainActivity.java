package ram.witerm;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.net.LinkAddress;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.opengl.EGLDisplay;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.support.annotation.NonNull;


import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.StaggeredGridLayoutManager;
import android.support.v7.widget.helper.ItemTouchHelper;
import android.text.Editable;
import android.text.InputType;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.format.Formatter;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.SkuDetails;
import com.anjlab.android.iab.v3.TransactionDetails;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.w3c.dom.Text;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.net.InetAddress;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;


import ram.witerm.CustomViews.ButtonItem;
import ram.witerm.CustomViews.ClickListener;
import ram.witerm.CustomViews.DefaultKeyboard;
import ram.witerm.CustomViews.DraggableStaggeredGridAdapter;
import ram.witerm.CustomViews.SimpleItemTouchHelperCallback;


public class MainActivity extends Activity implements Protocolo_Callback, ClickListener /*, BillingProcessor.IBillingHandler*/ {


    private static final int ZBAR_CAMERA_PERMISSION = 1;
    private static final int CODE_ID = 2;

    private Display _Display;
    private ConexaoCliente _ConexaoCliente;
    private Thread _Thread;
    private EditText display;

    private static final String PREFS_TAG = "SharedPrefs";
    private static final String PRODUCT_TAG = "MyProduct";

    private StaggeredGridLayoutManager _sGridLayoutManager;

    private RecyclerView recyclerView;
    private DraggableStaggeredGridAdapter rcAdapter;


    private WifiConfiguration wifiConfiguration;

    private Button scanButton;





    final int maxLineLength = 21;


    private String[] Tecla = new String[44];

    private Toast t;

    BillingProcessor bp;


    @Override
    protected void onDestroy() {
        /*
        if (bp != null) {
            bp.release();
        }

         */
        super.onDestroy();
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d("Startou", "STARTOU");
        ConfigurarTeclas();
        SharedPreferences _Preferencias = getApplicationContext().getSharedPreferences("nanodev.terminal.configuracoes", Context.MODE_PRIVATE);
        int orientation = _Preferencias.getInt("Orientacao", 1);
        if(orientation == 2){
            Intent i = new Intent(this, Main2Activity.class);
            startActivity(i);
            finish();
        }

        String androidOS = Build.VERSION.RELEASE;



        //bp = new BillingProcessor(this, "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAliYGmyLhA1pxGkxY6VgajNPe/iXhzufONPoxu69d3T2Z/+L/Ifwrq7ki6VrNdHt9kO4Km2rlZCKnl0m8bhNjxU4Y2UDqTcWiAafTXYrY7aEAQ7U41dHnnYgtHDYqTbJT10ndsZpsZewxCLM95R7b2Rh79KaQCpiPl4qDQC+U8mTp1IvgQIDJJtPA84v/AKcWZByA68nQoTJefJ+Itha8mOUtVgkEU0UbKDusVnK3+S8XLA729ZK7S1pp2fSGnoa0Vhq9UatH8vItJdxNQc601bNEZtJDSWivc2VEkLllpd5N9clMj++fQ09ymso6UxEc2b5s39j30Tno1peBF2N2IwIDAQAB", this);
        //bp = BillingProcessor.newBillingProcessor(this, "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAliYGmyLhA1pxGkxY6VgajNPe/iXhzufONPoxu69d3T2Z/+L/Ifwrq7ki6VrNdHt9kO4Km2rlZCKnl0m8bhNjxU4Y2UDqTcWiAafTXYrY7aEAQ7U41dHnnYgtHDYqTbJT10ndsZpsZewxCLM95R7b2Rh79KaQCpiPl4qDQC+U8mTp1IvgQIDJJtPA84v/AKcWZByA68nQoTJefJ+Itha8mOUtVgkEU0UbKDusVnK3+S8XLA729ZK7S1pp2fSGnoa0Vhq9UatH8vItJdxNQc601bNEZtJDSWivc2VEkLllpd5N9clMj++fQ09ymso6UxEc2b5s39j30Tno1peBF2N2IwIDAQAB", this); // doesn't bind
        //bp.initialize();
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();

        scanButton = (Button) findViewById(R.id.mainScanButton);

        scanButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA)
                        != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions(MainActivity.this,
                            new String[]{Manifest.permission.CAMERA}, ZBAR_CAMERA_PERMISSION);
                } else {
                    Intent i = new Intent(MainActivity.this, FullScannerActivity.class);
                    startActivityForResult(i, CODE_ID);
                }
            }
        });

        //Intent test = new Intent(MainActivity.this, TestActivity.class);
        //startActivity(test);
        //finish();




// And catch the result like this:


        //


        t = Toast.makeText(getApplicationContext(), "Erro na conexão, reinicie o app",
                Toast.LENGTH_LONG);
        _ConexaoCliente = new ConexaoCliente(getApplicationContext(), this, t);





        wifiInfo = wifiManager.getConnectionInfo();
        String ip = Formatter.formatIpAddress(wifiInfo.getIpAddress());

        Log.d("WIFIINFO", ip);


        List<ButtonItem> b = new ArrayList<>();
        List<ButtonItem> saved = getDataFromSharedPreferences();


        final DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int height = displayMetrics.heightPixels;
        int width = displayMetrics.widthPixels;



        recyclerView = (RecyclerView) findViewById(R.id.llTeclas);

        LinearLayout testdisplay = (LinearLayout) findViewById(R.id.llDisplay);

        display = (EditText) findViewById(R.id.activity_main_display);


        float size = display.getTextSize();

        recyclerView.getLayoutParams().height = ((height - 60)/7) * 5;
        testdisplay.getLayoutParams().height = ((height - 60)/7) * 2;
        float textSize = display.getTextSize();
        final int displaySize = display.getMeasuredWidth();


        display.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {
                Log.d("TextSize", String.valueOf(String.valueOf(display.getTextSize())));
                Log.d("DisplaySize", String.valueOf(String.valueOf(view.getWidth())));
                Log.d("DisplaySizeH", String.valueOf(String.valueOf(view.getHeight())));
                Log.d("LineSpacingExtraSize", String.valueOf(String.valueOf(display.getLineSpacingExtra())));
                Log.d("LineSpacingMultSize", String.valueOf(String.valueOf(display.getLineSpacingMultiplier())));
                int s = view.getWidth()/19;
                //display.getLineSpacingExtra();
                float h = (view.getHeight()/(6*display.getTextSize()));
                display.setLineSpacing(1, h);
                display.setTextSize(TypedValue.COMPLEX_UNIT_PX, s);

                //float sp = display.getTextSize() / getResources().getDisplayMetrics().scaledDensity;
                //float pixels = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10, getResources().getDisplayMetrics());
            }
        });


        if(saved != null){
            b = saved;
        }else{
            DefaultKeyboard defaultKeyboard = new DefaultKeyboard();
            b = defaultKeyboard.getDefaultKeys();
        }



        recyclerView.setHasFixedSize(true);

        _sGridLayoutManager = new StaggeredGridLayoutManager(4,
                StaggeredGridLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(_sGridLayoutManager);
        /*
        _sGridLayoutManager = new SpannedGridLayoutManager(this,4,
                StaggeredGridLayoutManager.VERTICAL, false);
        */


        rcAdapter = new DraggableStaggeredGridAdapter(
                MainActivity.this, b);

        int spacingInPixels = 10;
        recyclerView.addItemDecoration(new MainActivity.GridSpacingItemDecoration(4, 10, true));



        rcAdapter.setClickListener(this);

        ItemTouchHelper.Callback callback =
                new SimpleItemTouchHelperCallback(rcAdapter){
                    @Override
                    public boolean isLongPressDragEnabled() {
                        return false;
                    }
                };

        ItemTouchHelper touchHelper = new ItemTouchHelper(callback);

        touchHelper.attachToRecyclerView(recyclerView);

        recyclerView.setAdapter(rcAdapter);



        _Display = new Display(display, this);
        Atualizar_BarraDeStatus();

        display.setText("");



        disableSoftKeyboard(display);

        display.addTextChangedListener(new TextWatcher() {
            final Integer mark = 1;
            String textBeforeEdit = null;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                textBeforeEdit = s.toString().substring(start, start + count);

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                display.getText().setSpan(mark, start, start + count, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
            }

            @Override
            public void afterTextChanged(Editable s) {

                display.setSelection(display.getText().toString().length());
            }
        });




        _Thread = new Thread(_ConexaoCliente);
        _Thread.start();
        ((ImageView) findViewById(R.id.imLogo)).setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) {

                LayoutInflater layoutInflater = LayoutInflater.from(MainActivity.this);

                View promptView = layoutInflater.inflate(R.layout.passwordprompt, null);

                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(MainActivity.this);

                // set prompts.xml to be the layout file of the alertdialog builder
                alertDialogBuilder.setView(promptView);

                final EditText input = (EditText) promptView.findViewById(R.id.password_editText);

                // setup a dialog window
                alertDialogBuilder
                        .setCancelable(false)
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // get user input and set it to result

                                if (input.getText().toString().equals("ATUSZXCV")) {
                                    Intent it = new Intent(getApplicationContext(), ConfigurarActivity.class);
                                    //startActivityForResult(it, 0);
                                    startActivity(it);
                                    finish();
                                } else {
                                    dialog.cancel();
                                }

                            }
                        })
                        .setNegativeButton("Cancel",
                                new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int id) {
                                        dialog.cancel();
                                    }
                                });

                // create an alert dialog
                AlertDialog alertD = alertDialogBuilder.create();

                alertD.show();

                return true;
            }
        });

        Atualizar_BarraDeStatus();

    }


    @Override
    public void onBackPressed() {

            //super.onBackPressed();
            final AlertDialog.Builder builder;
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.HONEYCOMB) {
                builder = new AlertDialog.Builder(MainActivity.this);
            }
            else
            {
                builder = new AlertDialog.Builder(MainActivity.this, AlertDialog.BUTTON_NEUTRAL);
            }
            builder.setTitle("");
            builder.setMessage("Deseja fechar o aplicativo?");
            builder.setNegativeButton("Não",
                    new DialogInterface.OnClickListener()
                    {
                        public void onClick(DialogInterface dialog,
                                            int which)
                        {
                            dialog.dismiss();
                        }
                    });
            builder.setPositiveButton("Sim",
                    new DialogInterface.OnClickListener()
                    {
                        public void onClick(DialogInterface dialog,
                                            int which)
                        {
                            Intent homeIntent = new Intent(Intent.ACTION_MAIN);
                            homeIntent.addCategory( Intent.CATEGORY_HOME );
                            homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(homeIntent);
                        }
                    });

            builder.show();


    }

    private List<ButtonItem> getDataFromSharedPreferences(){
        Gson gson = new Gson();
        List<ButtonItem> productFromShared = new ArrayList<>();
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences(PREFS_TAG, Context.MODE_PRIVATE);
        String jsonPreferences = sharedPref.getString(PRODUCT_TAG, "");
        Log.d("GETSharedPreferences", jsonPreferences);
        Type type = new TypeToken<List<ButtonItem>>() {}.getType();
        productFromShared = gson.fromJson(jsonPreferences, type);



        return productFromShared;
    }

    private void setDataFromSharedPreferences(ButtonItem curProduct){
        Gson gson = new Gson();
        String jsonCurProduct = gson.toJson(curProduct);

        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences(PREFS_TAG, Context.MODE_PRIVATE);
        sharedPref.edit().remove(PREFS_TAG).commit();
        SharedPreferences.Editor editor = sharedPref.edit();

        editor.putString(PRODUCT_TAG, jsonCurProduct);
        editor.commit();
    }

    @Override
    public void onClick(View view, int position) {

        List<ButtonItem> buttons = rcAdapter.getItems();
        //Toast.makeText(MainActivity.this, buttons.get(position).getButtonValue(),
        //        Toast.LENGTH_SHORT).show();
        Configuracoes _Configuracoes = new Configuracoes(this);
        _Configuracoes.Carregar();

        int protocolo = _Configuracoes.Protocolo();
        //STX = 1; VT-100 = 0;
        Log.d("OnClickProtocolo", String.valueOf(protocolo));

        //int i = Integer.parseInt(((Button) v).getTag().toString());
        if(buttons.get(position).getId() >=0 && buttons.get(position).getId() < 4){
            int string = Integer.parseInt(buttons.get(position).getButtonValue());

            char ascii = (char) string;
            _ConexaoCliente.Escrever(String.valueOf(ascii));

        }else if(buttons.get(position).getId() == 16 || buttons.get(position).getId() == 18){
            int string = Integer.parseInt(buttons.get(position).getButtonValue());
            char ascii = (char) string;
            _ConexaoCliente.Escrever(String.valueOf(ascii));
        } else {
            _ConexaoCliente.Escrever(buttons.get(position).getButtonValue());
        }
    }


    @Override
    protected void onStop() {
        super.onStop();

    }

    @Override
    protected void onPause() {
        super.onPause();

    }

    /*
    @Override
    public void onProductPurchased(@NonNull String productId, @Nullable TransactionDetails details) {

    }

    @Override
    public void onPurchaseHistoryRestored() {

    }

    @Override
    public void onBillingError(int errorCode, @Nullable Throwable error) {

        //bp.getSubscriptionTransactionDetails(...)
    }

    @Override
    public void onBillingInitialized() {


        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference();
        databaseReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String android_id = Settings.Secure.getString(getApplicationContext().getContentResolver(),
                        Settings.Secure.ANDROID_ID);



                Log.d("DeviceID", android_id);

                if(!dataSnapshot.child("Devices").child(android_id).exists()){
                    //Save Device Id to database and time and date
                    Date currentTime = Calendar.getInstance().getTime();
                    DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
                    DateFormat formatter2 = new SimpleDateFormat("HH:mm");
                    DateFormat fullFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");


                    Log.d("CurrentTime", formatter2.format(currentTime));
                    Log.d("CurrentDate", formatter.format(currentTime));
                    Log.d("CurrentFullDate", fullFormat.format(currentTime));


                    FirebaseDatabase.getInstance().getReference().child("Devices").child(android_id).child("Date").setValue(formatter.format(currentTime));
                    FirebaseDatabase.getInstance().getReference().child("Devices").child(android_id).child("Time").setValue(formatter2.format(currentTime));
                    FirebaseDatabase.getInstance().getReference().child("Devices").child(android_id).child("FullDate").setValue(fullFormat.format(currentTime));
                    Toast.makeText(MainActivity.this, "Você tem 10 dias para testar o Aplicativo!",
                            Toast.LENGTH_LONG).show();


                }else{

                    String d = dataSnapshot.child("Devices").child(android_id).child("Date").getValue().toString();
                    String t = dataSnapshot.child("Devices").child(android_id).child("Time").getValue().toString();
                    String fd = dataSnapshot.child("Devices").child(android_id).child("FullDate").getValue().toString();

                    try{
                        DateFormat fullFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                        Date date = fullFormat.parse(fd);


                        Log.d("ParsedDate", date.toString());

                        Date currentTime = Calendar.getInstance().getTime();
                        long daysDiff = getDaysDifference(date, currentTime);

                        if(daysDiff < 10){
                            long daysLeft = 10 - daysDiff;
                            Toast.makeText(MainActivity.this, "Você ainda tem " + String.valueOf(daysLeft) + " dias para testar o Aplicativo!",
                                    Toast.LENGTH_LONG).show();
                        }else{
                            ArrayList<String> ids = new ArrayList<>();
                            ids.add("licencamensal");
                            ids.add("licenca_trimestral");
                            ids.add("licenca_semestral");
                            ids.add("licenca_anual");
                            bp.loadOwnedPurchasesFromGoogle();
                            List<SkuDetails> subs = bp.getSubscriptionListingDetails(ids);
                            Boolean isSubscribed = false;
                            Log.d("OnBilling", String.valueOf(isSubscribed));
                            for(int i = 0; i < subs.size(); i++){
                                String id = subs.get(i).productId;
                                TransactionDetails transactionDetails = bp.getSubscriptionTransactionDetails(id);
                                if(transactionDetails != null){
                                    if(transactionDetails.purchaseInfo.purchaseData.autoRenewing){
                                        isSubscribed = true;
                                    }
                                }

                            }
                            Log.d("OnBilling", String.valueOf(isSubscribed));
                            if(!isSubscribed){
//                                Toast.makeText(MainActivity.this, "Not Subscribed!",
//                                        Toast.LENGTH_LONG).show();
                                Log.d("Billing", "Not Subscribed");
                                Intent i = new Intent(MainActivity.this, SubscriptionActivity.class);
                                startActivity(i);
                                finish();

                            }


                        }
                        //printDifference(date, currentTime);
                    }catch (Exception e){
                        Log.d("ParsedDateError", e.getMessage());
                    }



                    Log.d("OldTime", d);
                    Log.d("OldDate", t);
                    Log.d("OldFullDate", fd);
                }

            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });




    }


     */
    public long getDaysDifference(Date startDate, Date endDate) {
        //milliseconds
        long different = endDate.getTime() - startDate.getTime();

        System.out.println("startDate : " + startDate);
        System.out.println("endDate : "+ endDate);
        System.out.println("different : " + different);

        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;
        long daysInMilli = hoursInMilli * 24;

        long elapsedDays = different / daysInMilli;
        different = different % daysInMilli;

        long elapsedHours = different / hoursInMilli;
        different = different % hoursInMilli;

        long elapsedMinutes = different / minutesInMilli;
        different = different % minutesInMilli;

        long elapsedSeconds = different / secondsInMilli;
        Log.d("elapsedDaysDiff", String.valueOf(elapsedDays));
        Log.d("SecondsDiff", String.valueOf(elapsedSeconds));
        Log.d("MinutesDiff", String.valueOf(elapsedMinutes));

//        System.out.printf(
//                "%d days, %d hours, %d minutes, %d seconds%n",
//                elapsedDays, elapsedHours, elapsedMinutes, elapsedSeconds);
        return elapsedDays;
    }


    public class SpanningGridLayoutManager extends GridLayoutManager {

        public SpanningGridLayoutManager(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
            super(context, attrs, defStyleAttr, defStyleRes);
        }

        public SpanningGridLayoutManager(Context context, int spanCount) {
            super(context, spanCount);
        }

        public SpanningGridLayoutManager(Context context, int spanCount, int orientation, boolean reverseLayout) {
            super(context, spanCount, orientation, reverseLayout);
        }

        @Override
        public RecyclerView.LayoutParams generateDefaultLayoutParams() {
            return spanLayoutSize(super.generateDefaultLayoutParams());
        }

        @Override
        public RecyclerView.LayoutParams generateLayoutParams(Context c, AttributeSet attrs) {
            return spanLayoutSize(super.generateLayoutParams(c, attrs));
        }

        @Override
        public RecyclerView.LayoutParams generateLayoutParams(ViewGroup.LayoutParams lp) {
            return spanLayoutSize(super.generateLayoutParams(lp));
        }

        @Override
        public boolean checkLayoutParams(RecyclerView.LayoutParams lp) {
            return super.checkLayoutParams(lp);
        }

        private RecyclerView.LayoutParams spanLayoutSize(RecyclerView.LayoutParams layoutParams){
            if(getOrientation() == HORIZONTAL){
                layoutParams.width = (int) Math.round(getHorizontalSpace() / Math.ceil(getItemCount() / getSpanCount()));
            }
            else if(getOrientation() == VERTICAL){
                layoutParams.height = (int) Math.round(getVerticalSpace() / Math.ceil(getItemCount() / getSpanCount()));
            }
            return layoutParams;
        }

        @Override
        public boolean canScrollVertically() {
            return false;
        }
        @Override
        public boolean canScrollHorizontally() {
            return false;
        }

        private int getHorizontalSpace() {
            return getWidth() - getPaddingRight() - getPaddingLeft();
        }

        private int getVerticalSpace() {
            return getHeight() - getPaddingBottom() - getPaddingTop();
        }
    }


    public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

        private int spanCount;
        private int spacing;
        private boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }



        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view); // item position
            int column = position % spanCount; // item column

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount; // spacing - column * ((1f / spanCount) * spacing)
                outRect.right = (column + 1) * spacing / spanCount; // (column + 1) * ((1f / spanCount) * spacing)

                if (position < spanCount) { // top edge
                    outRect.top = spacing;
                }
                outRect.bottom = spacing; // item bottom
            } else {
                outRect.left = column * spacing / spanCount; // column * ((1f / spanCount) * spacing)
                outRect.right = spacing - (column + 1) * spacing / spanCount; // spacing - (column + 1) * ((1f /    spanCount) * spacing)
                if (position >= spanCount) {
                    outRect.top = spacing; // item top
                }
            }
        }
    }

    private void ConfigurarTeclas() {

        Tecla[0] = "0";
        Tecla[1] = "1";
        Tecla[2] = "2";
        Tecla[3] = "3";
        Tecla[4] = "4";
        Tecla[5] = "5";
        Tecla[6] = "6";
        Tecla[7] = "7";
        Tecla[8] = "8";
        Tecla[9] = "9";
        Tecla[10] = ".";
        Tecla[11] = ",";
        Tecla[12] = String.valueOf((char) 8);
        Tecla[13] = String.valueOf((char) 127);
        Tecla[14] = String.valueOf((char) 13);
        Tecla[15] = String.valueOf((char) 13);

        SharedPreferences _Preferencias =  getApplicationContext().getSharedPreferences("nanodev.terminal.configuracoes", Context.MODE_PRIVATE);
        _Preferencias.getInt("F1", 55);

        Tecla[16] = String.valueOf((char) _Preferencias.getInt("F1", 55));
        Tecla[17] = String.valueOf((char) _Preferencias.getInt("F2", 55));
        Tecla[18] = String.valueOf((char) _Preferencias.getInt("F3", 55));
        Tecla[19] = String.valueOf((char) _Preferencias.getInt("F4", 55));





    }

    public void OnClick_Tecla(View v) {

        //Vibrator vb = (Vibrator) getSystemService(getApplicationContext().VIBRATOR_SERVICE);
        //vb.vibrate(100);

        int i = Integer.parseInt(((Button) v).getTag().toString());

        _ConexaoCliente.Escrever(Tecla[i]);

        //display.append(Tecla[i]);

    }

    @Override
    public void Protocolo(final int Comando, final char Caracter, final String Texto, final int Param1, final int Param2, final int Param3, final int Param4) {

        runOnUiThread(new Runnable() {
            public void run() {
                char esc = (char) 27;

                switch (Comando) {
                    case Protocolo.CMD_ATUALIZAR:
                        Log.d("PROTOCOLO", "CMD_ATualizar");
                        _Display.Atualizar();
                        break;
                    case Protocolo.CMD_LIMPAR:
                        Log.d("PROTOCOLO", "CMD_lIMPAR");
                        _Display.Limpar();
                        break;
                    case Protocolo.CMD_LIMPAR_PARCIAL:
                        Log.d("PROTOCOLO", "CMD_LIMPARPARCIAL");
                        _Display.Limpar_Parcial(Param1);
                        break;
                    case Protocolo.CMD_POSICIONAR:
                        Log.d("PROTOCOLO", "CMD_POSICIONAR");
                        _Display.Posicionar(Param1, Param2);
                        break;
                    case Protocolo.CMD_POSICIONAR_RELATIVO:
                        Log.d("PROTOCOLO", "CMD_POSICIONARRELATIVO");
                        //_Display.Posicionar_Relativo(Param1, Param2);
                        break;
                    case Protocolo.CMD_BACKSPACE:
                        Log.d("PROTOCOLO", "CMD_BACKSPACE");
                        _Display.backspace();
                        _Display.Atualizar();
                        break;
                    case Protocolo.CMD_LINEFEED:
                        Log.d("PROTOCOLO", "CMD_LINEFEED");
                        int actualine = _Display.getCurrentCursorLine();
                        _Display.Posicionar(0, actualine + 1);

                        break;
                    case Protocolo.CMD_ESCREVER:
                        Log.d("PROTOCOLO", "ESCREVER");
                        _Display.Escrever(String.valueOf(Caracter));
                        break;
                    case Protocolo.CMD_ESCREVER_STX:
                        Log.d("PROTOCOLO", "ESCREVER_STX");
                        //if(String.valueOf(Texto.substring(2, Texto.length() - 1)).equalsIgnoreCase(String.valueOf((char) 13))){
                            //String.valueOf((char) 13)
                            //_Display.Escrever(String.valueOf(Texto.substring(2, Texto.length() - 1)));
                            //_ConexaoCliente.Escrever(String.valueOf((char) 13));
                        //}else {
                            _Display.Escrever(String.valueOf(Texto.substring(2, Texto.length() - 1)));
                        //}
                        break;
                    case Protocolo.CMD_STATUS_STX:
                        Log.d("PROTOCOLO", "ESCREVER_STX");
                        String status = String.valueOf((char) 2) + String.valueOf((char) 27) + "10000000" + String.valueOf((char) 3);
                        _Display.Escrever(status);
                        break;
                    case Protocolo.CMD_CONFIGURAR:
                        if(Param1 == 0){
                            String command;
                            command = String.valueOf(esc);
                            command = command + "[4i";
                            //bt.send(command, true);
                        }else if(Param1 == 1){
                            String command;
                            command = String.valueOf(esc);
                            command = command + "[5i";
                            //bt.send(command, true);

                        }else if(Param1 == 2){
                            String command;
                            command = String.valueOf(esc);
                            command = command + "[?24h";
                            //bt.send(command, true);

                        }

                }

            }
        });

    }

    public static void disableSoftKeyboard(final EditText v) {
        if (Build.VERSION.SDK_INT >= 11) {
            v.setRawInputType(InputType.TYPE_CLASS_TEXT);
            v.setTextIsSelectable(true);
        } else {
            v.setRawInputType(InputType.TYPE_NULL);
            v.setFocusable(true);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        //if (!bp.handleActivityResult(requestCode, resultCode, data)) {

            if (requestCode == CODE_ID) {
                if(resultCode == Activity.RESULT_OK){
                    String code=data.getStringExtra("code");
                    String barForm =data.getStringExtra("format");

                    Log.d("BARCODE", code);
                    Log.d("BARCODEFORM", barForm);

//                    for(int i = 0; i < code.length(); i++){
//                        _ConexaoCliente.Escrever(String.valueOf(code.charAt(i)));
//                    }

                    String newCode = code.concat(String.valueOf((char) 13));
                    _ConexaoCliente.Escrever(newCode);
                    //_ConexaoCliente.Escrever(String.valueOf((char) 13));

                }
                if (resultCode == Activity.RESULT_CANCELED) {
                    //Write your code if there's no result
                }
            }else{
                _ConexaoCliente.Desconectar();
                _Thread.interrupt();

                _ConexaoCliente = new ConexaoCliente(getApplicationContext(), this, t);
                _Thread = new Thread(_ConexaoCliente);
                _Thread.start();

                Atualizar_BarraDeStatus();
            }

        //}



    }

    @Override
    public void onRequestPermissionsResult(int requestCode,  String permissions[], int[] grantResults) {
        switch (requestCode) {
            case ZBAR_CAMERA_PERMISSION:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                    Intent intent = new Intent(this, FullScannerActivity.class);
                    startActivityForResult(intent, CODE_ID);

                } else {
                    Toast.makeText(this, "Please grant camera permission to use the QR Scanner", Toast.LENGTH_SHORT).show();
                }
                return;
        }
    }

    private void Atualizar_BarraDeStatus() {

        Configuracoes _Configuracoes = new Configuracoes(getApplicationContext());
        _Configuracoes.Carregar();

        String Servidor = _Configuracoes.Servidor();
        String Porta = String.valueOf(_Configuracoes.Porta());

        ((TextView) findViewById(R.id.txServidorPorta)).setText(Servidor + ":" + Porta);


    }




}
