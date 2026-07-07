package ram.witerm;

import android.content.Context;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import org.apache.http.conn.ConnectTimeoutException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import static android.R.attr.data;

public class ConexaoCliente implements Runnable {

    /*
        Essa classe implementa um Runnable. E faz a conexão do app com o sistema desktop pelo IP e porta
        especificados na configuração


     */

    private Socket _Socket;
    private InputStream _In;
    private OutputStream _Out;

    private String tex;
    private Context context;

    Protocolo _Protocolo;
    private Protocolo_Callback _Callback;
    //private Toast t;
    private Toast c;
    private boolean _Conectado, _Finalizar;
    private String _Servidor;
    private EditText displayEditText;
    private int _Porta;

    private int counter = 0;

    public ConexaoCliente(Context Contexto, Protocolo_Callback Callback, Toast toast) {


        //Classe configurações que existe pra guardar as configurações setadas
        Configuracoes _Configuracoes = new Configuracoes(Contexto);
        //Pega as configurações salvas
        _Configuracoes.Carregar();
        context = Contexto;
        //t = toast;

        //Ip do servidor
        _Servidor = _Configuracoes.Servidor();
        //Porta
        _Porta = _Configuracoes.Porta();

        //Protocolo
        _Protocolo = new Protocolo(Callback, context);
        _Callback = Callback;

        _Conectado = false;
        _Finalizar = false;

    }

    public void Conectar() {

        try {
            Log.d("Socket", _Servidor);
            SocketAddress Endereco = new InetSocketAddress(_Servidor, _Porta);
            Log.d("Sochet", Endereco.toString());
            _Socket = new Socket();
            Log.d("Socket", "Conectando");

            Log.d("CONEXAO CLIENTE", "SET TEXT");
            _Socket.connect(Endereco, 5000);


            //_Socket.setKeepAlive(true);
            _Out = _Socket.getOutputStream();
            _In = _Socket.getInputStream();

            _Conectado = true;

        } catch (UnknownHostException e1) {
            e1.printStackTrace();
            //t.show();
        } catch (IOException e) {
            e.printStackTrace();
            //t.show();

        }
    }

    public void Desconectar() {

        _Finalizar = true;
        while (_Finalizar) ;

        _Conectado = false;

    }

    public void Finalizar()  {
        try {
            this.finalize();
        }catch (Throwable e){
            Log.d("aaa", "aaa");
        }

    }

    public boolean Conectado() {

        return _Conectado;

    }

    public void EscreverCode(String Texto){
        this.Escrever(Texto);
        this.Escrever(String.valueOf((char) 13));
    }

    public void Escrever(String Texto) {
        Log.d("ConexaoClienteEsc", String.valueOf((int) Texto.charAt(0)));
        tex = Texto;

        Configuracoes _Configuracoes = new Configuracoes(context);
        _Configuracoes.Carregar();

        int protocolo = _Configuracoes.Protocolo();
        //String prefix = String.valueOf((char) 2).concat("D");
        //String sufix = String.valueOf((char) 3);


        tex = Texto;



        Runnable wr = new Runnable() {
            @Override
            public void run() {
                if (!_Conectado) {
                    Log.d("ESCREVER", "Nao conectado");
                    //this.run();
                    return;
                }
                try {
                    if (_Out != null && tex != null) {
                        _Out.write(tex.getBytes(), 0, tex.length());
                        _Out.flush();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    _Conectado = false;
                    //t.show();
                }
            }
        };

        Thread tr = new Thread(wr);

        tr.start();

    }

    @Override
    public void run() {

        int i, l;
        byte[] buffer = new byte[1024];
        int counter = 0;


        while(!_Conectado && counter < 5){
            Conectar();
            //displayEditText.setText("(" + String.valueOf(counter) + ")Tentando conectar...");
            //t.setText("(" + String.valueOf(counter) +  ")Tentando Conectar..." );
            //t.setDuration(Toast.LENGTH_SHORT);
            //t.show();
            counter = counter + 1;
        }

        if (!_Conectado){
            //displayEditText.setText("Reveja Configurações");
            //t.setText("Não foi possível conectar. Reveja Configurações");
            //t.show();
            return;
        }


        try {

            do {

                l = _In.available();

                if (l > 0) {

                    /*
                    StringBuilder S = new StringBuilder("");
                if( chars != null){
            for (int i = 0; i < chars.size(); i++){
                S.append(chars.get(i));
            }
            editText.setText(S.toString());
            Log.d("Texto", S.toString());
        }


                     */
                    StringBuilder S = new StringBuilder("");

                    _In.read(buffer, 0, l);
                    for (i = 0; i < l; i++) {
                        //_Protocolo.InserirCaracter(buffer[i]);
                        Log.d("InserirCaracterb " + i , Character.toString ((char) buffer[i]));
                        S.append((char) buffer[i]);
                    }
                    _Protocolo.receiveMessage(S.toString());
                    Log.d("ConexaoCliente", "InseriuCaractere");
                    _Callback.Protocolo(Protocolo.CMD_ATUALIZAR, (char) 0, null, 0, 0, 0, 0);

                }

            } while (!_Finalizar && _Socket.isConnected());

            _Socket.close();
            while (!_Socket.isClosed()) ;

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            _Finalizar = false;


        } catch (IOException e) {

            //e.printStackTrace();

        }


    }

}