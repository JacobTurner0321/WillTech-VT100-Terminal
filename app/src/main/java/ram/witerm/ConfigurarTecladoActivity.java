package ram.witerm;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import ram.witerm.CustomViews.ButtonItem;
import ram.witerm.CustomViews.DefaultKeyboard;

public class ConfigurarTecladoActivity extends AppCompatActivity {

    private static final String PREFS_TAG = "SharedPrefs";
    private static final String PRODUCT_TAG = "MyProduct";

    private static final String PREFS_TAGH = "SharedPrefsH";
    private static final String PRODUCT_TAGH = "MyProductH";

    private EditText F1LabelEditText;
    private EditText F2LabelEditText;
    private EditText F3LabelEditText;
    private EditText F4LabelEditText;
    private EditText F5LabelEditText;
    private EditText F6LabelEditText;

    private EditText F1ValueEditText;
    private EditText F2ValueEditText;
    private EditText F3ValueEditText;
    private EditText F4ValueEditText;
    private EditText F5ValueEditText;
    private EditText F6ValueEditText;

    private TextView F1_TextView;
    private TextView F2_TextView;
    private TextView F3_TextView;
    private TextView F4_TextView;
    private TextView F5_TextView;
    private TextView F6_TextView;

    private RadioButton radioButton1;
    private RadioButton radioButton2;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configurar_teclado);


        F1LabelEditText = (EditText) findViewById(R.id.textViewF1);
        F2LabelEditText = (EditText) findViewById(R.id.textViewF2);
        F3LabelEditText = (EditText) findViewById(R.id.textViewF3);
        F4LabelEditText = (EditText) findViewById(R.id.textViewF4);
        F5LabelEditText = (EditText) findViewById(R.id.textViewF5);
        F6LabelEditText = (EditText) findViewById(R.id.textViewF6);

        F1ValueEditText = (EditText) findViewById(R.id.activity_configurar_f1Edittext);
        F2ValueEditText = (EditText) findViewById(R.id.activity_configurar_f2Edittext);
        F3ValueEditText = (EditText) findViewById(R.id.activity_configurar_f3Edittext);
        F4ValueEditText = (EditText) findViewById(R.id.activity_configurar_f4Edittext);
        F5ValueEditText = (EditText) findViewById(R.id.activity_configurar_f5Edittext);
        F6ValueEditText = (EditText) findViewById(R.id.activity_configurar_f6Edittext);


        F1_TextView = (TextView) findViewById(R.id.activity_configurar_f1Textview);
        F2_TextView = (TextView) findViewById(R.id.activity_configurar_f2Textview);
        F3_TextView = (TextView) findViewById(R.id.activity_configurar_f3Textview);
        F4_TextView = (TextView) findViewById(R.id.activity_configurar_f4Textview);
        F5_TextView = (TextView) findViewById(R.id.activity_configurar_f5Textview);
        F6_TextView = (TextView) findViewById(R.id.activity_configurar_f6Textview);

        radioButton1 = (RadioButton) findViewById(R.id.radioButton1);
        radioButton2 = (RadioButton) findViewById(R.id.radioB2);

        F1ValueEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if(F1ValueEditText.getText().length() > 0 ){
                    try {
                        int ch = Integer.parseInt(F1ValueEditText.getText().toString());
                        String s = Character.toString((char) ch);
                        F1_TextView.setText(s);
                    }catch (Exception e){

                    }
                }



            }
        });

        F2ValueEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if(F2ValueEditText.getText().length() > 0 ){
                    try {
                        int ch = Integer.parseInt(F2ValueEditText.getText().toString());
                        String s = Character.toString((char) ch);
                        F2_TextView.setText(s);
                    }catch (Exception e){

                    }
                }
            }
        });

        F3ValueEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if(F3ValueEditText.getText().length() > 0 ){
                    try {
                        int ch = Integer.parseInt(F3ValueEditText.getText().toString());
                        String s = Character.toString((char) ch);
                        F3_TextView.setText(s);
                    }catch (Exception e){

                    }
                }
            }
        });

        F4ValueEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if(F4ValueEditText.getText().length() > 0 ){
                    try {
                        int ch = Integer.parseInt(F4ValueEditText.getText().toString());
                        String s = Character.toString((char) ch);
                        F4_TextView.setText(s);
                    }catch (Exception e){

                    }
                }
            }
        });

        F5ValueEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if(F5ValueEditText.getText().length() > 0 ){
                    try {
                        int ch = Integer.parseInt(F5ValueEditText.getText().toString());
                        String s = Character.toString((char) ch);
                        F5_TextView.setText(s);
                    }catch (Exception e){

                    }
                }
            }
        });

        F6ValueEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if(F6ValueEditText.getText().length() > 0 ){
                    try {
                        int ch = Integer.parseInt(F6ValueEditText.getText().toString());
                        String s = Character.toString((char) ch);
                        F6_TextView.setText(s);
                    }catch (Exception e){

                    }
                }
            }
        });


        //GET KEYS DATA


        List<ButtonItem> buttons = new ArrayList<>();
        buttons = getDataFromSharedPreferences();

        if(buttons == null || buttons.size() == 0){
            DefaultKeyboard defaultKeyboard = new DefaultKeyboard();
            setDataFromSharedPreferences(defaultKeyboard.getDefaultKeys());
            buttons = defaultKeyboard.getDefaultKeys();
        }
        for(int i = 0; i < buttons.size(); i++){
            if(buttons.get(i).getId() == 0){
                F1LabelEditText.setText(buttons.get(i).getButtonText());
                F1ValueEditText.setText(buttons.get(i).getButtonValue());
            }else if(buttons.get(i).getId() == 1){
                F2LabelEditText.setText(buttons.get(i).getButtonText());
                F2ValueEditText.setText(buttons.get(i).getButtonValue());
            }else if(buttons.get(i).getId() == 2){
                F3LabelEditText.setText(buttons.get(i).getButtonText());
                F3ValueEditText.setText(buttons.get(i).getButtonValue());
            }else if(buttons.get(i).getId() == 3){
                F4LabelEditText.setText(buttons.get(i).getButtonText());
                F4ValueEditText.setText(buttons.get(i).getButtonValue());
            }else if(buttons.get(i).getId() == 16){
                F5LabelEditText.setText(buttons.get(i).getButtonText());
                F5ValueEditText.setText(buttons.get(i).getButtonValue());
            }else if(buttons.get(i).getId() == 18){
                F6LabelEditText.setText(buttons.get(i).getButtonText());
                F6ValueEditText.setText(buttons.get(i).getButtonValue());
            }else if(buttons.get(i).getId() == 11){
                //DEL
                if(buttons.get(i).getButtonValue().equals(String.valueOf((char) 27))){
                    radioButton1.setChecked(true);
                }else{
                    radioButton2.setChecked(true);
                }
            }
        }


        //Salvar Teclas

        Button salvarTeclas = (Button) findViewById(R.id.salvarTeclasButton);
        salvarTeclas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                List<ButtonItem> buttons = getDataFromSharedPreferences();

                for(int i = 0; i < buttons.size(); i++){
                    if(buttons.get(i).getId() == 0){
                        buttons.get(i).setButtonText(F1LabelEditText.getText().toString());
                        buttons.get(i).setButtonValue(F1ValueEditText.getText().toString());
                    }else if(buttons.get(i).getId() == 1){
                        buttons.get(i).setButtonText(F2LabelEditText.getText().toString());
                        buttons.get(i).setButtonValue(F2ValueEditText.getText().toString());
                    }else if(buttons.get(i).getId() == 2){
                        buttons.get(i).setButtonText(F3LabelEditText.getText().toString());
                        buttons.get(i).setButtonValue(F3ValueEditText.getText().toString());
                    }else if(buttons.get(i).getId() == 3){
                        buttons.get(i).setButtonText(F4LabelEditText.getText().toString());
                        buttons.get(i).setButtonValue(F4ValueEditText.getText().toString());
                    }else if(buttons.get(i).getId() == 16){
                        buttons.get(i).setButtonText(F5LabelEditText.getText().toString());
                        buttons.get(i).setButtonValue(F5ValueEditText.getText().toString());
                    }else if(buttons.get(i).getId() == 18){
                        buttons.get(i).setButtonText(F6LabelEditText.getText().toString());
                        buttons.get(i).setButtonValue(F6ValueEditText.getText().toString());
                    }
                    else if(buttons.get(i).getId() == 11){
                        if(radioButton1.isChecked()){
                            buttons.get(i).setButtonValue(String.valueOf((char) 27));
                        }else{
                            buttons.get(i).setButtonValue(String.valueOf((char) 127));
                        }
                    }
                }

                setDataFromSharedPreferences(buttons);


            }
        });



        //Resetar teclado

        Button resetarTecladoVertical = (Button) findViewById(R.id.resetKVButton);

        resetarTecladoVertical.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DefaultKeyboard defaultKeyboard = new DefaultKeyboard();

                setDataFromSharedPreferences(defaultKeyboard.getDefaultKeys());

                List<ButtonItem> buttons = getDataFromSharedPreferences();

                for(int i = 0; i < buttons.size(); i++){
                    if(buttons.get(i).getId() == 0){
                        F1LabelEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonText());
                        F1ValueEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonValue());
                    }else if(buttons.get(i).getId() == 1){
                        F2LabelEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonText());
                        F2ValueEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonValue());
                    }else if(buttons.get(i).getId() == 2){
                        F3LabelEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonText());
                        F3ValueEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonValue());
                    }else if(buttons.get(i).getId() == 3){
                        F4LabelEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonText());
                        F4ValueEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonValue());
                    }else if(buttons.get(i).getId() == 16){
                        F5LabelEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonText());
                        F5ValueEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonValue());
                    }else if(buttons.get(i).getId() == 18){
                        F6LabelEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonText());
                        F6ValueEditText.setText(defaultKeyboard.getDefaultKeys().get(i).getButtonValue());
                    }else if(buttons.get(i).getId() == 11){
                        //DEL
                        radioButton1.setChecked(true);

                    }
                }
            }
        });


        //Resetar Teclado Horizontal

        Button resetarTecladoHorizontal = (Button) findViewById(R.id.resetKHButton);

        resetarTecladoHorizontal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DefaultKeyboard defaultKeyboard = new DefaultKeyboard();

                setHorizontalDataFromSharedPreferences(defaultKeyboard.getDefaultKeysHorizontal());

            }
        });


        //Editar Teclado Vertical

        Button editarVertical = (Button) findViewById(R.id.configKVButton);

        editarVertical.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ConfigurarTecladoActivity.this, EditTecladoVerticalActivity.class);
                startActivity(intent);
            }
        });

        //Editar Teclado Horizontal

        Button editarHorizontal = (Button) findViewById(R.id.configKHButton);

        editarHorizontal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ConfigurarTecladoActivity.this, EditTecladoHorizontalActivity.class);
                startActivity(intent);
            }
        });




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
}
