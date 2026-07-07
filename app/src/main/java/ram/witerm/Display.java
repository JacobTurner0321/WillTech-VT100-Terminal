package ram.witerm;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Layout;
import android.text.Selection;
import android.util.Log;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import org.w3c.dom.CharacterData;
import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.concurrent.TimeoutException;

/**
 * Created by RAM on 02/12/2015.
 */
public class Display {

    public static final int LINHAS = 4;
    public static final int COLUNAS = 20;
    public static final int TAMANHO_BUFFER = LINHAS * COLUNAS;

    public static final int LIMPAR_LINHA = 1;
    public static final int LIMPAR_LINHA_FIM_TELA = 2;
    public static final int LIMPAR_DAQUI_ATE_FIM_LINHA = 3;
    public static final int LIMPAR_DAQUI_ATE_FIM_TELA = 4;

    private Context context;

    private int _Linhas, _Colunas;
    private int _x, _y;

    private ArrayList<Character> chars;

    private EditText editText;

    private byte[] buffer;
    private TextView _txLinha1,
            _txLinha2,
            _txLinha3,
            _txLinha4;

    // construtor
    public Display(TextView txLinha1, TextView txLinha2, TextView txLinha3, TextView txLinha4) {

        _txLinha1 = txLinha1;
        _txLinha2 = txLinha2;
        _txLinha3 = txLinha3;
        _txLinha4 = txLinha4;

        buffer = new byte[TAMANHO_BUFFER];
        Limpar();

        _Linhas = 4;
        _Colunas = 20;

    }

    public void backspace(){
        int pos = editText.getSelectionStart();
        if(pos == 22 || pos == 43 || pos == 64){
            chars.remove(chars.size() - 1);
            chars.remove(chars.size() - 1);
        }else{
            if(chars.size() > 0){
                chars.remove(chars.size() - 1);
            }
        }
    }

    public void delete(){
        int pos = editText.getSelectionStart();

        if(pos < chars.size() - 1){

            chars.remove(pos + 1);

        }
    }

    public void linefeed(){
        chars.add('\n');
    }

    public Display(EditText eT, Context c) {
        buffer = new byte[TAMANHO_BUFFER];
        this.editText = eT;
        chars = new ArrayList<Character>();
        context = c;
        _Linhas = 4;
        _Colunas = 20;
    }

    // ----------------------------------------------------------------------------------------------

    // definir a quantidade de linhas e colunas
    public void Definir_Linhas_e_Colunas(int Linhas, int Colunas) {

        _Linhas = Linhas;
        _Colunas = Colunas;

        Atualizar();

    }
    // ----------------------------------------------------------------------------------------------

    // envia buffer para tela emulada
    public void Atualizar() {

        /*
        StringBuilder S = new StringBuilder("");
        if( buffer != null){
            for (int i = 0; i < buffer.length; i++){
                S.append((char) buffer[i]);
            }
            editText.setText(S.toString());
        }
        */

        StringBuilder S = new StringBuilder("");
        if( chars != null){
            for (int i = 0; i < chars.size(); i++){
                S.append(chars.get(i));
            }
            editText.setText(S.toString());
            Log.d("Texto", S.toString());
            String text = S.toString();
            for(int i = 0; i < text.length(); i++){
                int c = (int) text.charAt(i);
                Log.d("Texto", "Index" + String.valueOf(i) + " value: " + String.valueOf(c));
            }
        }



        /*
        String result = Buffer_Para_String(1);
        result = result + Buffer_Para_String(2);
        if(_Linhas > 2) {
            result = result + Buffer_Para_String(3);
            result = result + Buffer_Para_String(4);
        }

        editText.setText(result);
        */

    }
    // ----------------------------------------------------------------------------------------------

    // helper: converte buffer para string
    private String Buffer_Para_String(int Linha) {

        if (Linha < 1 || Linha > _Linhas)
            return "";

        int pos = (Linha - 1) * COLUNAS;

        StringBuilder S = new StringBuilder("");
        for (int i = 0; i < _Colunas; i++)
            S.append((char) buffer[pos + i]);

        return S.toString();

    }
    // ----------------------------------------------------------------------------------------------

    // limpar tela
    public void Limpar() {

        chars = new ArrayList<Character>();

        editText.setText("");

    }
    // ----------------------------------------------------------------------------------------------

    // limpar tela parcialmente
    public void Limpar_Parcial(int Modo) {

        int pos = 0,
                l = 0;
        Log.d("LIMPARPARCIAL", String.valueOf(Modo));

        ArrayList<Integer> indexes = new ArrayList<Integer>();
        String a = "";
        StringBuilder S = new StringBuilder("");
        if( chars != null){
            for (int i = 0; i < chars.size(); i++){
                S.append(chars.get(i));
            }
            a = S.toString();
        }


        String linha1 = "";
        String linha2 = "";
        String linha3 = "";
        String linha4 = "";
        System.out.println("Indexes");
        indexes = new ArrayList<Integer>();
        for(int i = 0; i < chars.size(); i++){
            if(chars.get(i).equals('\n')){
                indexes.add(i);
                Log.d("INDEXES", String.valueOf(i));
            }
        }


        if(chars.size() > 0){
            if(indexes.size() == 0){
                linha1 = a;
                linha2 = "\n";
                linha3 = "\n";
                linha4 = "\n";
            }else if(indexes.size() == 1){
                linha1 = a.substring(0, indexes.get(0));
                linha2 = a.substring(indexes.get(0));
                linha3 = "\n";
                linha4 = "\n";
            }else if(indexes.size() == 2){
                linha1 = a.substring(0, indexes.get(0));
                linha2 = a.substring(indexes.get(0), indexes.get(1));
                linha3 = a.substring(indexes.get(1));
                linha4 = "\n";
            }else if(indexes.size() == 3){
                linha1 = a.substring(0, indexes.get(0));
                linha2 = a.substring(indexes.get(0), indexes.get(1));
                linha3 = a.substring(indexes.get(1), indexes.get(2));
                linha4 = a.substring(indexes.get(2));
            }

            Log.d("LIMPARLINHA", a);
            Log.d("LIMPARLINHAL1", linha1);
            Log.d("LIMPARLINHAL2", linha2);
            Log.d("LIMPARLINHAL3", linha3);
            Log.d("LIMPARLINHAL4", linha4);


        }

        switch (Modo) {


            case LIMPAR_LINHA:


                int cursorPosition = editText.getSelectionStart();

                if(cursorPosition == 0){
                    a = a.replace(linha1, "");
                }else if(cursorPosition == 1){
                    a = a.replace(linha2, "");
                }else if(cursorPosition == 2){
                    a = a.replace(linha3, "");
                }else if(cursorPosition == 3){
                    a = a.replace(linha4, "");
                }

                Log.d("LIMPARLINHA", a);
                Log.d("LIMPARLINHAL1", linha1);
                Log.d("LIMPARLINHAL2", linha2);
                Log.d("LIMPARLINHAL3", linha3);
                Log.d("LIMPARLINHAL4", linha4);

                chars = new ArrayList<Character>();

                for(int i = 0; i < a.length(); i++){
                    chars.add(a.charAt(i));
                }

                break;
            case LIMPAR_LINHA_FIM_TELA:

                a = a.replace(linha4, "");
                chars = new ArrayList<Character>();

                for(int i = 0; i < a.length(); i++){
                    chars.add(a.charAt(i));
                }


                break;
            case LIMPAR_DAQUI_ATE_FIM_LINHA:

                int cp = editText.getSelectionStart();
                int j = -1;

                for(int k = 0; k < indexes.size(); k++){
                    if(indexes.size() > j){
                        j = indexes.get(k);
                        break;
                    }
                }

                if(j == -1){
                    j = chars.size();
                }

                for(int i = j - 1; i > cp; i--){
                    chars.remove(i);
                }


                break;
            case LIMPAR_DAQUI_ATE_FIM_TELA:

                int cursorpos = editText.getSelectionStart();

                for(int i = chars.size() - 1; i >= cursorpos; i--){
                    chars.remove(i);
                }

                break;
        }

        //for (int i = pos; i <= l; i++)
        //    buffer[i] = (byte) ' ';

    }
    // ----------------------------------------------------------------------------------------------

    // posicionar
    public void Posicionar(int Y, int X) {

        Log.d("Posicionar", String.valueOf(X) + " " + String.valueOf(Y));

        ArrayList<Integer> indexes = new ArrayList<Integer>();
        String a = "";
        StringBuilder S = new StringBuilder("");
        if( chars != null){
            for (int i = 0; i < chars.size(); i++){
                S.append(chars.get(i));
            }
            a = S.toString();
        }


        String linha1 = "";
        String linha2 = "";
        String linha3 = "";
        String linha4 = "";
        System.out.println("Indexes");
        indexes = new ArrayList<Integer>();
        for(int i = 0; i < chars.size(); i++){
            if(chars.get(i).equals('\n')){
                indexes.add(i);
                Log.d("INDEXES", String.valueOf(i));
            }
        }

        if(chars.size() > 0){
            if(indexes.size() == 0){
                linha1 = a;
                linha2 = "\n";
                linha3 = "\n";
                linha4 = "\n";
            }else if(indexes.size() == 1){
                linha1 = a.substring(0, indexes.get(0));
                linha2 = a.substring(indexes.get(0));
                linha3 = "\n";
                linha4 = "\n";
            }else if(indexes.size() == 2){
                linha1 = a.substring(0, indexes.get(0));
                linha2 = a.substring(indexes.get(0), indexes.get(1));
                linha3 = a.substring(indexes.get(1));
                linha4 = "\n";
            }else if(indexes.size() == 3){
                linha1 = a.substring(0, indexes.get(0));
                linha2 = a.substring(indexes.get(0), indexes.get(1));
                linha3 = a.substring(indexes.get(1), indexes.get(2));
                linha4 = a.substring(indexes.get(2));
            }

            Log.d("Posicionar", a);
            Log.d("PosicionarLINHAL1", linha1);
            Log.d("PosicionarLINHAL2", linha2);
            Log.d("PosicionarLINHAL3", linha3);
            Log.d("PosicionarLINHAL4", linha4);
            /*

            if(editText.getText().toString().length() > 0){
                if(X == 1){
                    Log.d("CURSORPOSITION", String.valueOf(Y - 1));
                    editText.setSelection(Y-1);
                }else if(X == 2){
                    Log.d("CURSORPOSITION", String.valueOf(linha1.length() + Y -1));
                    editText.setSelection(linha1.length() + Y -1);
                }else if(X == 3){
                    Log.d("CURSORPOSITION", String.valueOf(linha1.length() + linha2.length() +  Y -1));
                    editText.setSelection(linha1.length() + linha2.length() +  Y -1);
                }else if(X == 4){
                    Log.d("CURSORPOSITION", String.valueOf(linha1.length() + linha2.length() + linha3.length() + Y -1));
                    editText.setSelection(linha1.length() + linha2.length() + linha3.length() + Y -1);
                }
            }
               */

        }

        Log.d("DisplayPosicionar", String.valueOf(Y));
        Log.d("DisplayPosicionar", String.valueOf(X));

        //
        int cursorPosition = 0;
        int mode = 1;

        SharedPreferences _Preferencias = context.getSharedPreferences("nanodev.terminal.configuracoes", Context.MODE_PRIVATE);

        mode = _Preferencias.getInt("Modo", 1);

        if(mode == 2){
            if(X == 1){
                cursorPosition = Y - 1;
            }else if(X == 2){
                cursorPosition =20 + Y;
                //editText.setSelection(21 + X);
            }else if(X == 3){
                cursorPosition =41 + Y;
                //editText.setSelection(42 + X);
            }else if(X == 4){
                cursorPosition = 62 + Y;
                //editText.setSelection(63 + X);
            }
        }else {
            if(X == 0){
                cursorPosition = Y;
            }else if(X == 1){
                cursorPosition =20 + Y;
                //editText.setSelection(21 + X);
            }else if(X == 2){
                cursorPosition =41 + Y;
                //editText.setSelection(42 + X);
            }else if(X == 3){
                cursorPosition = 62 + Y;
                //editText.setSelection(63 + X);
            }
        }


        Log.d("CURSORPOSITION", String.valueOf(cursorPosition));
        Log.d("CHARSSIZE", String.valueOf(chars.size()));

        if(chars.size() < cursorPosition){
            Log.d("ENTERED IF", "CHARS<CURSOR");
            while(chars.size() < cursorPosition){
                if(chars.size() == 20 || chars.size() == 41 || chars.size() == 62){
                    chars.add('\n');
                }else {
                    chars.add(' ');
                }
            }

        }

        this.Atualizar();
        if(editText.getText().toString().length() > 0) {
            editText.setSelection(cursorPosition);
        }


        /*
        if(editText.getText().toString().length() > 0){
            if(((X*Y) - 1) <= 0){
                editText.setSelection(0);
            }else {
                editText.setSelection((X*Y) - 1);
            }
        }


        if(X == 1){
            if(Y > linha1.length()){
                while (linha1.length() < (Y - 1)){
                    linha1 = linha1 + " ";
                }

            }
            if(editText.getText().toString().length() >0) {
                editText.setSelection(Y - 1);
            }
        }else if(X == 2){
            if(Y > linha2.length()){
                while (linha2.length() < (Y - 1)){
                    linha2 = linha2 + " ";
                }

            }
            if(editText.getText().toString().length() >0) {
                editText.setSelection((X * Y) - 1);
            }
        }else if(X == 3){
            if(Y > linha3.length()){
                while (linha3.length() < (Y - 1)){
                    linha3 = linha3 + " ";
                }

            }
            if(editText.getText().toString().length() >0) {
                editText.setSelection((X * Y) - 1);
            }
        }else if(X == 4){
            if(Y > linha4.length()){
                while (linha4.length() < (Y - 1)){
                    linha4 = linha4 + " ";
                }

            }
            if(editText.getText().toString().length() >0) {
                editText.setSelection((X * Y) - 1);
            }
        }
        */
    }
    // ---------------------------------------------------------------------------------------------

    public void Posicionar_Relativo(int X, int Y) {

        _x += X;
        if (_x < 1)
            _x = 1;
        if (_x > _Colunas)
            _x = _Colunas;

        _y += Y;
        if (_y < 1)
            _y = 1;
        if (_y > _Linhas)
            _y = _Linhas;

    }
    // ----------------------------------------------------------------------------------------------

    public String getText(){
        return editText.getText().toString();
    }

    public void Escrever(String Texto) {
        /*
        int l, pos;

        l = Texto.length();
        if (l != 0) {
            for (int i = 0; i < l; i++) {
                if (_x > _Colunas)
                    break;
                pos = (_y - 1) * COLUNAS + (_x - 1);
                _x++;
                buffer[pos] = (byte) Texto.charAt(i);
            }
        }
        */
        for(int i = 0; i < Texto.length(); i++){

            if(chars.size() < ((COLUNAS * LINHAS) + 3)){
                if(chars.size() == 20 || chars.size() == 41 || chars.size() == 62){
                    chars.add('\n');
                }
                chars.add(Texto.charAt(i));
                Log.d("CURSOR", String.valueOf(Texto.charAt(i)));
                //Log.d("LinhaCursor", String.valueOf(getCurrentCursorLine(editText)));
                //editText.append(Texto);
            }
        }

    }




    // ----------------------------------------------------------------------------------------------


    public int getCurrentCursorLine()
    {

        int selectionStart = Selection.getSelectionStart(editText.getText());
        Layout layout = editText.getLayout();

        if (!(selectionStart == -1)) {
            return layout.getLineForOffset(selectionStart);
        }

        return -1;
    }
}


