package ram.witerm;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.net.wifi.p2p.WifiP2pManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.Formatter;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.w3c.dom.Text;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import ram.witerm.CustomViews.ButtonItem;
import ram.witerm.CustomViews.DefaultKeyboard;
import ram.witerm.CustomViews.IPEditText;
import ram.witerm.CustomViews.SpannedGridLayoutManager;


public class ConfigurarActivity extends Activity {

    private static final String PREFS_TAG = "SharedPrefs";
    private static final String PRODUCT_TAG = "MyProduct";

    private Configuracoes _Configuracoes;

    private IPEditText servidorEditText;
    private TextView microTerminalEditText;
    private IPEditText mascaraderedeEditText;
    private IPEditText gatewayEditText;
    private TextView bluetoothTextView;

    private TextView modeTextView;
    private TextView orientationTextView;



    private Button displayConfig;
    private Button bluetoothConfig;



    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configurar);



        Button configKeyboard = (Button) findViewById(R.id.configKeyboardButton);

        configKeyboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent i = new Intent(ConfigurarActivity.this, ConfigurarTecladoActivity.class);
                startActivity(i);


            }
        });




        // protocolos
        Spinner sp = (Spinner) findViewById(R.id.spProtocolo);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.protocolos, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(adapter);

        servidorEditText = (IPEditText) findViewById(R.id.servidorEditText);
        microTerminalEditText = (TextView) findViewById(R.id.microTerminalIP);



        displayConfig = (Button) findViewById(R.id.configurar_activity_configurarDisplayButton);


        modeTextView = (TextView) findViewById(R.id.configurar_activity_displayModeTextView);
        orientationTextView = (TextView) findViewById(R.id.configurar_activity_displayOrientationTextView);






        displayConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), ConfigurarDisplayActivity.class);
                startActivity(intent);
            }
        });

        _Configuracoes = new Configuracoes(getApplicationContext());
        _Configuracoes.Carregar();

        String ip = _Configuracoes.get_Servidor();
        String ips[] = ip.split("\\.");

        Log.d("Servidor", ip);

        servidorEditText.setmFirstIP(ips[0]);
        servidorEditText.setmSecondIP(ips[1]);
        servidorEditText.setmThirdIP(ips[2]);
        servidorEditText.setmFourthIP(ips[3]);



        int mode = _Configuracoes.getMode();
        if(mode == 2){
            modeTextView.setText("Modo 2");
        }else {
            modeTextView.setText("Modo 1");
        }

        int orientation = _Configuracoes.getOrientation();
        Log.d("ORIENTATION", String.valueOf(orientation));
        if(orientation == 2){
            orientationTextView.setText("Horizontal (40x4)");
        }else{
            orientationTextView.setText("Vertical (20x4)");
        }



        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        String ipAddress = Formatter.formatIpAddress(wifiManager.getConnectionInfo().getIpAddress());
        microTerminalEditText.setText(ipAddress);



    /*
    EditText e1 = (EditText)findViewById(R.id.edEndereco1);
    EditText e2 = (EditText)findViewById(R.id.edEndereco2);
    EditText e3 = (EditText)findViewById(R.id.edEndereco3);
    EditText e4 = (EditText)findViewById(R.id.edEndereco4);
    _Configuracoes.Servidor_Para_EditText(e1, e2, e3, e4);
    */

        //_Configuracoes.set_Servidor(ipEditText.getText(ConfigurarActivity.this));
        servidorEditText.setmText(_Configuracoes.Servidor());

        ((EditText) findViewById(R.id.edPorta)).setText(String.valueOf(_Configuracoes.Porta()));
        ((Spinner) findViewById(R.id.spProtocolo)).setSelection(_Configuracoes.Protocolo());


    }

    public void onStart() {
        super.onStart();

    }

    public void OnClick_Salvar(View v) {

      /*
    _Configuracoes.Servidor(_Configuracoes.EditText_Para_Servidor((EditText) findViewById(R.id.edEndereco1),
        (EditText) findViewById(R.id.edEndereco2),
        (EditText) findViewById(R.id.edEndereco3),
        (EditText) findViewById(R.id.edEndereco4)));
        */

        Log.d("IP", servidorEditText.getText(ConfigurarActivity.this));
        _Configuracoes.set_Servidor(servidorEditText.getText(ConfigurarActivity.this));
        _Configuracoes.Porta(Integer.parseInt(((EditText) findViewById(R.id.edPorta)).getText().toString()));
        _Configuracoes.Protocolo((int) ((Spinner) findViewById(R.id.spProtocolo)).getSelectedItemPosition());
        Spinner s = (Spinner) findViewById(R.id.spProtocolo);
        Log.d("Protocolo", String.valueOf(s.getSelectedItemPosition()));
        _Configuracoes.Salvar();

        Intent it = new Intent(getApplicationContext(), MainActivity.class);
        //startActivityForResult(it, 0);
        startActivity(it);
        finish();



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

    private void setDataFromSharedPreferences(List<ButtonItem> curProduct){
        Gson gson = new Gson();
        String jsonCurProduct = gson.toJson(curProduct);
        Log.d("SharedPreferences", jsonCurProduct);
        SharedPreferences sharedPref = getApplicationContext().getSharedPreferences(PREFS_TAG, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPref.edit();

        editor.putString(PRODUCT_TAG, jsonCurProduct);
        editor.commit();
    }

    /*
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        bt = new BluetoothSPP(this);
        if(requestCode == BluetoothState.REQUEST_CONNECT_DEVICE) {
            if(resultCode == Activity.RESULT_OK) {

                try{
                    bt.connect(data);

                    bluetoothTextView.setText(bt.getPairedDeviceName().toString());
                    Log.d("Bluetooth", "RESULT_OK");
                }catch(Exception e){
                    Toast.makeText(this, "Erro Bluetooth 1", Toast.LENGTH_LONG).show();
                }

            }
        } else if(requestCode == BluetoothState.REQUEST_ENABLE_BT) {
            if(resultCode == Activity.RESULT_OK) {
                try{
                    bt.setupService();
                    bt.startService(BluetoothState.DEVICE_ANDROID);
                    bluetoothTextView.setText(bt.getPairedDeviceName().toString());
                    Log.d("Bluetooth", "RESULT_OK 2");
                }catch(Exception e){
                    Toast.makeText(this, "Erro Bluetooth 2", Toast.LENGTH_LONG).show();
                }

               // setup();
            } else {
                // Do something if user doesn't choose any device (Pressed back)
                bluetoothTextView.setText("Nenhum");
                Log.d("Bluetooth", "Nenhum");
            }
        }
    }
    */

    @Override
    protected void onResume() {
        super.onResume();
        _Configuracoes.Carregar();

        int mode = _Configuracoes.getMode();
        if(mode == 2){
            modeTextView.setText("Modo 2");
        }else {
            modeTextView.setText("Modo 1");
        }

        int orientation = _Configuracoes.getOrientation();

        if(orientation == 2){
            orientationTextView.setText("Horizontal (40x4)");
        }else{
            orientationTextView.setText("Vertical (20x4)");
        }

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
