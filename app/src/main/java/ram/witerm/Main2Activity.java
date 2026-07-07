package ram.witerm;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.StaggeredGridLayoutManager;
import android.support.v7.widget.helper.ItemTouchHelper;
import android.text.Editable;
import android.text.InputType;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.format.Formatter;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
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

import java.lang.reflect.Type;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import ram.witerm.CustomViews.ButtonItem;
import ram.witerm.CustomViews.ClickListener;
import ram.witerm.CustomViews.DefaultKeyboard;
import ram.witerm.CustomViews.DisplayHorizontal;
import ram.witerm.CustomViews.DraggableStaggeredGridAdapter;
import ram.witerm.CustomViews.DraggableStaggeredGridHorizontalAdapter;
import ram.witerm.CustomViews.SimpleItemTouchHelperCallback;

public class Main2Activity extends Activity implements Protocolo_Callback, ClickListener /*, BillingProcessor.IBillingHandler */{


    private static final int ZBAR_CAMERA_PERMISSION = 1;
    private static final int CODE_ID = 2;

    private DisplayHorizontal _Display;
    private ConexaoCliente _ConexaoCliente;
    private Thread _Thread;
    private EditText display;

    private StaggeredGridLayoutManager _sGridLayoutManager;

    private RecyclerView recyclerView;
    private DraggableStaggeredGridHorizontalAdapter rcAdapter;

    private static final String PREFS_TAGH = "SharedPrefsH";
    private static final String PRODUCT_TAGH = "MyProductH";

    private WifiConfiguration wifiConfiguration;

    private Button scanButton;

    final int maxLineLength = 21;

    private String[] Tecla = new String[46];


    BillingProcessor bp;
    private Toast t;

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
        setContentView(R.layout.activity_main2);

        Log.d("Startou", "STARTOU");
        ConfigurarTeclas();

        String androidOS = Build.VERSION.RELEASE;

        //bp = new BillingProcessor(this, "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAliYGmyLhA1pxGkxY6VgajNPe/iXhzufONPoxu69d3T2Z/+L/Ifwrq7ki6VrNdHt9kO4Km2rlZCKnl0m8bhNjxU4Y2UDqTcWiAafTXYrY7aEAQ7U41dHnnYgtHDYqTbJT10ndsZpsZewxCLM95R7b2Rh79KaQCpiPl4qDQC+U8mTp1IvgQIDJJtPA84v/AKcWZByA68nQoTJefJ+Itha8mOUtVgkEU0UbKDusVnK3+S8XLA729ZK7S1pp2fSGnoa0Vhq9UatH8vItJdxNQc601bNEZtJDSWivc2VEkLllpd5N9clMj++fQ09ymso6UxEc2b5s39j30Tno1peBF2N2IwIDAQAB", this);

        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        WifiInfo wifiInfo = wifiManager.getConnectionInfo();



        wifiInfo = wifiManager.getConnectionInfo();
        String ip = Formatter.formatIpAddress(wifiInfo.getIpAddress());

        Log.d("WIFIINFO", ip);

        scanButton = (Button) findViewById(R.id.main2scanButton);


        scanButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (ContextCompat.checkSelfPermission(Main2Activity.this, Manifest.permission.CAMERA)
                        != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions(Main2Activity.this,
                            new String[]{Manifest.permission.CAMERA}, ZBAR_CAMERA_PERMISSION);
                } else {
                    Intent i = new Intent(Main2Activity.this, FullScannerActivity.class);
                    startActivityForResult(i, CODE_ID);
                }

            }
        });



        display = (EditText) findViewById(R.id.activity_main_display2);

        //////////////////////////////////

        recyclerView = (RecyclerView) findViewById(R.id.keyboardRecyclerViewH);

        List<ButtonItem> b = new ArrayList<>();
        List<ButtonItem> saved = getHorizontalDataFromSharedPreferences();
        if(saved == null){
            DefaultKeyboard defaultKeyboard = new DefaultKeyboard();
            b = defaultKeyboard.getDefaultKeysHorizontal();
        }else {
            b = saved;
        }


        Gson gson = new Gson();

        Log.d("SeeJson", gson.toJson(getHorizontalDataFromSharedPreferences()));







        final DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int height = displayMetrics.heightPixels;
        int width = displayMetrics.widthPixels;




        //recyclerView.getLayoutParams().height = (height/6) * 5;
        //buttonContainer.getLayoutParams().height = (height/6) * 1;

        recyclerView.getLayoutParams().height = ((height)/5) * 3;
        display.getLayoutParams().height = ((height)/5) * 2;




        display.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {
                Log.d("TextSize", String.valueOf(String.valueOf(display.getTextSize())));
                Log.d("DisplaySize", String.valueOf(String.valueOf(view.getWidth())));
                Log.d("DisplaySizeH", String.valueOf(String.valueOf(view.getHeight())));
                Log.d("LineSpacingExtraSize", String.valueOf(String.valueOf(display.getLineSpacingExtra())));
                Log.d("LineSpacingMultSize", String.valueOf(String.valueOf(display.getLineSpacingMultiplier())));
                int s = view.getWidth()/39;
                //display.getLineSpacingExtra();
                float h = (view.getHeight()/(6*display.getTextSize()));
                display.setLineSpacing(1, h);

                display.setTextSize(TypedValue.COMPLEX_UNIT_PX, s);

                //float sp = display.getTextSize() / getResources().getDisplayMetrics().scaledDensity;
                //float pixels = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10, getResources().getDisplayMetrics());
            }
        });


        disableSoftKeyboard(display);
        recyclerView.setHasFixedSize(true);

        _sGridLayoutManager = new StaggeredGridLayoutManager(11,
                StaggeredGridLayoutManager.VERTICAL);


        recyclerView.setLayoutManager(_sGridLayoutManager);
        /*
        _sGridLayoutManager = new SpannedGridLayoutManager(this,4,
                StaggeredGridLayoutManager.VERTICAL, false);
        */


        rcAdapter = new DraggableStaggeredGridHorizontalAdapter(
                Main2Activity.this, b);

        int spacingInPixels = 10;
        recyclerView.addItemDecoration(new Main2Activity.GridSpacingItemDecoration(11, 10, true));



        rcAdapter.setClickListener(this);

        ItemTouchHelper.Callback callback =
                new SimpleItemTouchHelperCallback(rcAdapter);
        ItemTouchHelper touchHelper = new ItemTouchHelper(callback);
        touchHelper.attachToRecyclerView(recyclerView);

        recyclerView.setAdapter(rcAdapter);



        //////////////////////


        Atualizar_BarraDeStatus();

        display.setText("");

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

        _Display = new DisplayHorizontal(display, this);
        t = Toast.makeText(getApplicationContext(), "Erro na conexão, reinicie o app",
                Toast.LENGTH_LONG);
        _ConexaoCliente = new ConexaoCliente(getApplicationContext(), this, t);
        _Thread = new Thread(_ConexaoCliente);
        _Thread.start();

        ((ImageView) findViewById(R.id.imLogo2)).setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) {

                LayoutInflater layoutInflater = LayoutInflater.from(Main2Activity.this);

                View promptView = layoutInflater.inflate(R.layout.passwordprompt, null);

                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(Main2Activity.this);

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
    protected void onStop() {
        super.onStop();


    }

    @Override
    public void onBackPressed() {

        //super.onBackPressed();
        final AlertDialog.Builder builder;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.HONEYCOMB) {
            builder = new AlertDialog.Builder(Main2Activity.this);
        }
        else
        {
            builder = new AlertDialog.Builder(Main2Activity.this, AlertDialog.BUTTON_NEUTRAL);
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

                    Toast.makeText(Main2Activity.this, "Você tem 10 dias para testar o Aplicativo!",
                            Toast.LENGTH_LONG).show();


                }else{

                    String d = dataSnapshot.child("Devices").child(android_id).child("Date").getValue().toString();
                    String t = dataSnapshot.child("Devices").child(android_id).child("Time").getValue().toString();
                    String fd = dataSnapshot.child("Devices").child(android_id).child("FullDate").getValue().toString();
                    DateFormat f = new SimpleDateFormat("dd/MM/yyyy HH:mm");


                    try{
                        DateFormat fullFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
                        Date date = fullFormat.parse(fd);


                        Log.d("ParsedDate", date.toString());

                        Date currentTime = Calendar.getInstance().getTime();
                        long daysDiff = getDaysDifference(date, currentTime);

                        if(daysDiff < 10){
                            long daysLeft = 10 - daysDiff;
                            Toast.makeText(Main2Activity.this, "Você ainda tem " + String.valueOf(daysLeft) + " dias para testar o Aplicativo!",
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

                            for(int i = 0; i < subs.size(); i++){
                                String id = subs.get(i).productId;
                                TransactionDetails transactionDetails = bp.getSubscriptionTransactionDetails(id);
                                if(transactionDetails != null){
                                    if(transactionDetails.purchaseInfo.purchaseData.autoRenewing){
                                        isSubscribed = true;
                                    }
                                }

                            }

                            if(!isSubscribed){
//                                Toast.makeText(Main2Activity.this, "Not Subscribed!",
//                                        Toast.LENGTH_LONG).show();
                                Log.d("Billing", "Not Subscribed");
                                Intent i = new Intent(Main2Activity.this, SubscriptionActivity.class);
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

    @Override
    public void onClick(View view, int position) {

        List<ButtonItem> buttons = rcAdapter.getItems();
        //Toast.makeText(MainActivity.this, buttons.get(position).getButtonValue(),
        //        Toast.LENGTH_SHORT).show();

        //int i = Integer.parseInt(((Button) v).getTag().toString());

        _ConexaoCliente.Escrever(buttons.get(position).getButtonValue());





    }

    private List<ButtonItem> getHorizontalDataFromSharedPreferences(){
        Gson gson = new Gson();
        List<ButtonItem> productFromShared = new ArrayList<>();
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences(PREFS_TAGH, Context.MODE_PRIVATE);
        String jsonPreferences = sharedPref.getString(PRODUCT_TAGH, "");
        Log.d("GETSharedPreferences", jsonPreferences);
        Type type = new TypeToken<List<ButtonItem>>() {}.getType();
        productFromShared = gson.fromJson(jsonPreferences, type);



        return productFromShared;
    }

    private void setHorizontalDataFromSharedPreferences(List<ButtonItem> curProduct){
        Gson gson = new Gson();
        String jsonCurProduct = gson.toJson(curProduct);
        Log.d("SharedPreferences", jsonCurProduct);
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences(PREFS_TAGH, Context.MODE_PRIVATE);
        sharedPref.edit().remove(PREFS_TAGH).commit();
        SharedPreferences.Editor editor = sharedPref.edit();

        editor.putString(PRODUCT_TAGH, jsonCurProduct);
        editor.commit();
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
        Tecla[12] = String.valueOf((char) 8); //BACKSPACE
        Tecla[13] = String.valueOf((char) 127); //DEL
        Tecla[14] = String.valueOf((char) 13); //ENTER
        Tecla[15] = String.valueOf((char) 32); //SPACE

        SharedPreferences _Preferencias =  getApplicationContext().getSharedPreferences("nanodev.terminal.configuracoes", Context.MODE_PRIVATE);
        _Preferencias.getInt("F1", 55);

        Tecla[16] = String.valueOf((char) _Preferencias.getInt("F1", 55));
        Tecla[17] = String.valueOf((char) _Preferencias.getInt("F2", 55));
        Tecla[18] = String.valueOf((char) _Preferencias.getInt("F3", 55));
        Tecla[19] = String.valueOf((char) _Preferencias.getInt("F4", 55));
        Tecla[20] = "A";
        Tecla[21] = "B";
        Tecla[22] = "C";
        Tecla[23] = "D";
        Tecla[24] = "F";
        Tecla[25] = "E";
        Tecla[26] = "G";
        Tecla[27] = "H";
        Tecla[28] = "I";
        Tecla[29] = "J";
        Tecla[30] = "K";
        Tecla[31] = "L";
        Tecla[32] = "M";
        Tecla[33] = "N";
        Tecla[34] = "O";
        Tecla[35] = "P";
        Tecla[36] = "Q";
        Tecla[37] = "R";
        Tecla[38] = "S";
        Tecla[39] = "T";
        Tecla[40] = "U";
        Tecla[41] = "V";
        Tecla[42] = "W";
        Tecla[43] = "X";
        Tecla[44] = "Y";
        Tecla[45] = "Z";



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
                    case Protocolo.CMD_ESCREVER:
                        Log.d("PROTOCOLO", "ESCREVER");
                        _Display.Escrever(String.valueOf(Caracter));
                        break;
                }

            }
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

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



    }

    private void Atualizar_BarraDeStatus() {

        Configuracoes _Configuracoes = new Configuracoes(getApplicationContext());
        _Configuracoes.Carregar();

        String Servidor = _Configuracoes.Servidor();
        String Porta = String.valueOf(_Configuracoes.Porta());

        ((TextView) findViewById(R.id.txServidorPorta2)).setText(Servidor + ":" + Porta);


    }



}
