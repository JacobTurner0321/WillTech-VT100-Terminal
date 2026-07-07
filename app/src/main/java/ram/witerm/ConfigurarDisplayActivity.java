package ram.witerm;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.support.annotation.IdRes;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;

public class ConfigurarDisplayActivity extends Activity {

    private Configuracoes _Configuracoes;

    private RadioGroup modoRadioGroup;
    private RadioGroup orientacaoRadioGroup;

    private RadioButton modo1RadioButton;
    private RadioButton modo2RadioButton;

    private RadioButton horizontalRadioButton;
    private RadioButton verticalRadioButton;

    private ImageView modoImageView;
    private ImageView orientacaoImageView;

    private Button salvarButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configurar_display);

        _Configuracoes = new Configuracoes(getApplicationContext());

        modoRadioGroup = (RadioGroup) findViewById(R.id.activity_configurar_RadioGroupModo);
        orientacaoRadioGroup = (RadioGroup) findViewById(R.id.activity_configurar_RadioGroupOrientacao);

        modo1RadioButton = (RadioButton) findViewById(R.id.activity_configurar_display_radioButtonModo1);
        modo2RadioButton = (RadioButton) findViewById(R.id.activity_configurar_display_radioButtonModo2);

        horizontalRadioButton = (RadioButton) findViewById(R.id.activity_configurar_display_radioButtonOrientacaoHorizontal);
        verticalRadioButton = (RadioButton) findViewById(R.id.activity_configurar_display_radioButtonOrientacaoVertical);

        modoImageView = (ImageView) findViewById(R.id.activity_configurar_display_modoImageview);
        orientacaoImageView = (ImageView) findViewById(R.id.activity_configurar_display_orientacaoImageview);

        salvarButton = (Button) findViewById(R.id.activity_configurar_display_button);

        modoRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, @IdRes int i) {
                if(i == R.id.activity_configurar_display_radioButtonModo1){
                    modoImageView.setImageDrawable(getResources().getDrawable(R.drawable.displaymodo1));
                }else if(i == R.id.activity_configurar_display_radioButtonModo2){
                    modoImageView.setImageDrawable(getResources().getDrawable(R.drawable.displaymodo2));
                }
            }
        });

        orientacaoRadioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, @IdRes int i) {
                if(i == R.id.activity_configurar_display_radioButtonOrientacaoVertical){
                    orientacaoImageView.setImageDrawable(getResources().getDrawable(R.drawable.displayvertical));
                }else if(i == R.id.activity_configurar_display_radioButtonOrientacaoHorizontal){
                    orientacaoImageView.setImageDrawable(getResources().getDrawable(R.drawable.displayhorizontal));
                }
            }
        });


        salvarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int selectedMode = modoRadioGroup.getCheckedRadioButtonId();
                int selectedOrientation = orientacaoRadioGroup.getCheckedRadioButtonId();
                int mode = 1;
                int orientation = 1;


                if(selectedMode == modo2RadioButton.getId()){
                    mode = 2;
                }else {
                    mode = 1;
                }

                if(selectedOrientation == horizontalRadioButton.getId()){
                    orientation = 2;
                }else {
                    orientation = 1;
                }

                SharedPreferences.Editor Editor = getSharedPreferences("nanodev.terminal.configuracoes", Context.MODE_PRIVATE).edit();
                Editor.putInt("Modo", mode);
                Editor.putInt("Orientacao", orientation);

                Editor.commit();

                finish();

            }
        });



    }




}
