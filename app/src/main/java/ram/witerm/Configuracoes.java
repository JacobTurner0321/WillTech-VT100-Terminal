package ram.witerm;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.EditText;

/**
 * Created by RAM on 03/12/2015.
 */
public class Configuracoes {

    private Context _Contexto;
    SharedPreferences _Preferencias;

    private String _Servidor;
    private int _Porta;
    private int _Protocolo;
    private String _MicroTerminal;
    private String _MascaradeRede;
    private String _Gateway;
    private int _F1;
    private int _F2;
    private int _F3;
    private int _F4;
    private int mode;
    private int orientation; // 1 = Vertical, 2 = Horizontal


    public void Servidor(String Endereco) {
        _Servidor = Endereco;
    }

    public String Servidor() {
        return _Servidor;
    }

    public void Porta(int Numero) {
        _Porta = Numero;
    }

    public int Porta() {
        return _Porta;
    }

    public void Protocolo(int Codigo) {
        _Protocolo = Codigo;
    }

    public int Protocolo() {
        return _Protocolo;
    }


    public String get_MicroTerminal() {
        return _MicroTerminal;
    }

    public void set_MicroTerminal(String _MicroTerminal) {
        this._MicroTerminal = _MicroTerminal;
    }

    public String get_MascaradeRede() {
        return _MascaradeRede;
    }

    public void set_MascaradeRede(String _MascaradeRede) {
        this._MascaradeRede = _MascaradeRede;
    }

    public String get_Gateway() {
        return _Gateway;
    }

    public void set_Gateway(String _Gateway) {
        this._Gateway = _Gateway;
    }

    public int get_F1() {
        return _F1;
    }

    public void set_F1(int _F1) {
        this._F1 = _F1;
    }

    public int get_F2() {
        return _F2;
    }

    public void set_F2(int _F2) {
        this._F2 = _F2;
    }

    public int get_F3() {
        return _F3;
    }

    public void set_F3(int _F3) {
        this._F3 = _F3;
    }

    public int get_F4() {
        return _F4;
    }

    public void set_F4(int _F4) {
        this._F4 = _F4;
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    public int getOrientation() {
        return orientation;
    }

    public void setOrientation(int orientation) {
        this.orientation = orientation;
    }

    public Configuracoes(Context Contexto) {

        _Contexto = Contexto;

        _Preferencias = _Contexto.getSharedPreferences(
                "nanodev.terminal.configuracoes", Context.MODE_PRIVATE);

    }

    public void Carregar() {

        _Servidor = _Preferencias.getString("Servidor", "192.168.0.1");
        _MicroTerminal = _Preferencias.getString("MicroTerminal", "192.168.0.10");
        _MascaradeRede = _Preferencias.getString("MascaradeRede", "255.255.255.0");
        _Gateway = _Preferencias.getString("Gateway", "192.168.0.4");
        _F1 = _Preferencias.getInt("F1", 55);
        _F2 = _Preferencias.getInt("F2", 55);
        _F3 = _Preferencias.getInt("F3", 55);
        _F4 = _Preferencias.getInt("F4", 55);
        _Porta = _Preferencias.getInt("Porta", 1001);
        _Protocolo = _Preferencias.getInt("Protocolo", 0);
        mode = _Preferencias.getInt("Modo", 1);
        Log.d("CarregarModo", String.valueOf(mode));
        orientation = _Preferencias.getInt("Orientacao", 1);
        Log.d("CarregarOrientacao", String.valueOf(orientation));
    }

    public void Salvar() {

        SharedPreferences.Editor Editor = _Preferencias.edit();
        Editor.putString("Servidor", _Servidor);
        Editor.putString("MicroTerminal", _MicroTerminal);
        Editor.putString("MascaradeRede", _MascaradeRede);
        Editor.putString("Gateway", _Gateway);
        Editor.putInt("Porta", _Porta);
        Editor.putInt("Protocolo", _Protocolo);
        Editor.putInt("F1", _F1);
        Editor.putInt("F2", _F2);
        Editor.putInt("F3", _F3);
        Editor.putInt("F4", _F4);
        Editor.putInt("Modo", mode);
        Editor.putInt("Orientacao", orientation);

        Editor.commit();

    }

    public void set_Servidor(String s) {
        _Servidor = s;
    }

    public void Servidor_Para_EditText(EditText e1, EditText e2, EditText e3, EditText e4) {


        String S = _Servidor;
        int l = S.length();

        // octeto 1
        int p = S.indexOf(".");
        if (p > 0) {
            e1.setText(S.substring(0, p));
            S = S.substring(p + 1, l);
            l = S.length();
        }

        // octeto 2
        p = S.indexOf(".");
        if (p > 0) {
            e2.setText(S.substring(0, p));
            S = S.substring(p + 1, l);
            l = S.length();
        }

        // octeto 3
        p = S.indexOf(".");
        if (p > 0) {
            e3.setText(S.substring(0, p));
            S = S.substring(p + 1, l);
            l = S.length();
        }

        // octeto 4
        if (l > 0)
            e4.setText(S);

    }


    public String get_Servidor(){
        return _Servidor;
    }

    public String EditText_Para_Servidor(EditText e1, EditText e2, EditText e3, EditText e4) {

        return e1.getText().toString().trim() + "." +
                e2.getText().toString().trim() + "." +
                e3.getText().toString().trim() + "." +
                e4.getText().toString().trim();

    }

}
