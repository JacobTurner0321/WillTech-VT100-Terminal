package ram.witerm;

import android.content.Context;
import android.icu.text.RelativeDateTimeFormatter;
import android.util.Log;

import java.util.ArrayList;

/**
 * Created by RAM on 02/12/2015.
 */
public class Protocolo {

    /*
        O protocolo é implementado aqui.
     */

    public static final int CMD_CONFIGURAR = 1;
    public static final int CMD_LIMPAR = 2;
    public static final int CMD_LIMPAR_PARCIAL = 3;
    public static final int CMD_POSICIONAR = 4;
    public static final int CMD_POSICIONAR_RELATIVO = 5;
    public static final int CMD_ESCREVER = 6;
    public static final int CMD_ESCREVER_STX = 10;
    public static final int CMD_STATUS_STX = 11;
    public static final int CMD_ATUALIZAR = 7;
    public static final int CMD_BACKSPACE = 8;
    public static final int CMD_LINEFEED = 9;



    private int _St = 0, _Pn, _PnPos;
    private char[] _ParamBuffer = new char[40];
    private String[] _Param = new String[4];

    private Protocolo_Callback _Callback;
    private Context context;

    public Protocolo(Protocolo_Callback Callback, Context context) {

        _St = 0;
        _Callback = Callback;
        this.context = context;
    }

    private void ConstruirParametro(byte Caracter) {

        if (_PnPos + 1 <= 40) {
            _ParamBuffer[_PnPos] = (char) Caracter;
            _PnPos++;
        }

    }

    public void receiveMessageSTX(String message){




    }

    public void receiveMessage(String message){

        Log.d("Message", message);

        Configuracoes _Configuracoes = new Configuracoes(context);
        _Configuracoes.Carregar();

        int protocolo = _Configuracoes.Protocolo();

        if(protocolo == 1){
            //Entrou no caso do STX
            int comm1 = checkCommandSTX(message);

            Log.d("receiveMessage", String.valueOf(comm1));

            if(comm1 == 13){
                _Callback.Protocolo(CMD_LIMPAR, (char)0, null, Display.LIMPAR_DAQUI_ATE_FIM_TELA, 0, 0, 0);
            }else if(comm1 == 14){
                Log.d("TesteProtocolo", "PosicionaCursor");
                Log.d("TesteProtocolo", message);
                String linha = String.valueOf(message.charAt(2));
                String coluna = message.substring(3, 5);
                int ll = Integer.parseInt(linha);
                int cc = Integer.parseInt(coluna);
                Log.d("TesteProtocoloLinha", String.valueOf(ll));
                Log.d("TesteProtocoloColuna", String.valueOf(cc));

                _Callback.Protocolo(CMD_POSICIONAR, (char)0, null, cc, ll, 0, 0);
            }else if(comm1 == 8){
                char stx = (char) 2;
                char etx = (char) 3;
                char ascii = (char) 13;
                String enter = String.valueOf(stx) + String.valueOf((char) 68) + String.valueOf(ascii) + String.valueOf(etx);
                _Callback.Protocolo(CMD_ESCREVER_STX, (char) 13, enter, 0, 0, 0, 0);
            }else if(comm1 == 17){
                _Callback.Protocolo(CMD_BACKSPACE, (char)0, null, 1, 0, 0, 0);
            }else{
                _Callback.Protocolo(CMD_ESCREVER_STX, message.charAt(0), message, 0, 0, 0, 0);
            }
        }else {
            ArrayList<String> commands = getCommands();
            ArrayList<Integer> indexes = new ArrayList<Integer>();
            //Count ESCS and find indexes
            int counter = 0;
            for( int i=0; i< message.length(); i++ ) {
                if( message.charAt(i) == 27 ) {
                    counter++;
                    indexes.add(i);
                }
            }

            for(int i = 0; i < message.length(); i++){

                if(message.charAt(i) == (char)8) {
                    Log.d("TesteBackspace", String.valueOf(message.charAt(i)));
                    _Callback.Protocolo(CMD_BACKSPACE, (char)0, null, 1, 0, 0, 0);
                }else if(message.charAt(i) == (char) 10){
                    Log.d("TesteLinefeed", String.valueOf(message.charAt(i)));
                    //Comando enter


                }else if(message.charAt(i) == (char) 27){
                    String command;
                    int index = indexes.indexOf(i);
                    if(counter > 1){


                        if((index + 1) == indexes.size() ){
                            command = message.substring(indexes.get(index));
                        }else {
                            command = message.substring(indexes.get(index), indexes.get(index+1));
                        }
                    }else {
                        command = message.substring(indexes.get(index));
                    }

                    int comm = checkCommand(command);

                    if(comm == -1){
                        //ERROR
                    }else if(comm == 0){
                        //CursorHome
                        _Callback.Protocolo(CMD_POSICIONAR, (char)0, null, 1, 1, 0, 0);
                    }else if(comm == 1){
                        //Apaga ate o fim da tela
                        _Callback.Protocolo(CMD_LIMPAR_PARCIAL, (char)0, null, Display.LIMPAR_DAQUI_ATE_FIM_TELA, 0, 0, 0);
                    }else if(comm == 2){
                        //apaga ate o fim da linha
                        _Callback.Protocolo(CMD_LIMPAR_PARCIAL, (char)0, null, Display.LIMPAR_DAQUI_ATE_FIM_LINHA, 0, 0, 0);
                    }else if(comm == 3){
                        //Cursor vai pra linha de cima
                        _Callback.Protocolo(CMD_POSICIONAR_RELATIVO, (char)0, null, 0, -1, 0, 0);
                    }else if(comm == 4){
                        //Cursor desloca uma posicao para direita
                        _Callback.Protocolo(CMD_POSICIONAR_RELATIVO, (char)0, null, 1, 0, 0, 0);
                    }else if(comm == 5){
                        //backspace
                        Log.d("TesteProtocolo", "Backspace");
                        _Callback.Protocolo(CMD_BACKSPACE, (char)0, null, 1, 0, 0, 0);
                    }else if(comm == 6){
                        //linefeed
                        Log.d("TesteProtocolo", "Linefeed");
                    }else if(comm == 7){
                        //desabilita impressão simultânea ESC[4i
                        Log.d("TesteProtocolo", "desabilita impressão simultânea");
                        _Callback.Protocolo(CMD_CONFIGURAR, (char)0, null, 0, 0, 0, 0);
                    }else if(comm == 8){
                        //habilita impressão simultânea ESC[5i
                        Log.d("TesteProtocolo", "habilita impressão simultânea");
                        _Callback.Protocolo(CMD_CONFIGURAR, (char)0, null, 0, 1, 0, 0);
                    }else if(comm == 9){
                        //seleciona impressora default Serial(default) ESC[?24h
                        Log.d("TesteProtocolo", "default Serial(default)");
                        _Callback.Protocolo(CMD_CONFIGURAR, (char)0, null, 0, 2, 0, 0);
                    }else if(comm == 10){
                        // seleciona impressora default Paralela
                        Log.d("TesteProtocolo", "impressora default Paralela");
                    }else if(comm == 11){
                        //seleciona impressora default acionamento
                        Log.d("TesteProtocolo", "impressora default acionamento");
                    }else if(comm == 12){
                        Log.d("TesteProtocolo", "PosicionaCursor");
                        Log.d("TesteProtocolo", command);
                        String linha = command.substring(2, 4);
                        String coluna = command.substring(5, 7);
                        int ll = Integer.parseInt(linha);
                        int cc = Integer.parseInt(coluna);
                        Log.d("TesteProtocoloLinha", String.valueOf(ll));
                        Log.d("TesteProtocoloColuna", String.valueOf(cc));

                        _Callback.Protocolo(CMD_POSICIONAR, (char)0, null, cc, ll, 0, 0);
                        //_Callback.Protocolo(CMD_POSICIONAR, (char)0, null, cc, ll, 0, 0);

                    }
                    if(comm != -1){
                        if(comm == 12){
                            i = i + 7;
                        }else {
                            i = i + getCommands().get(comm).length() - 1;
                        }
                    }
                }else{
                    _Callback.Protocolo(CMD_ESCREVER, message.charAt(i), null, 0, 0, 0, 0);
                }
            }
        }

    }



    public ArrayList<String> getCommands(){
        ArrayList<String> commandList = new ArrayList<String>();
        char esc = (char) 27;

        //Cursor Home - 0
        String command = String.valueOf(esc);
        command = command + "[H";
        commandList.add(command);

        //Apaga ate o fim da tela - 1
        command = String.valueOf(esc);
        command = command + "[J";
        commandList.add(command);

        //Apaga ate o fim da linha - 2
        command = String.valueOf(esc);
        command = command + "[K";
        commandList.add(command);

        //Cursor vai para a linha de cima - 3
        command = String.valueOf(esc);
        command = command + "[A";
        commandList.add(command);

        //Cursor desloca uma posição para a direita - 4
        command = String.valueOf(esc);
        command = command + "[J";
        commandList.add(command);

        //Backspace - 5
        command = "^H";
        commandList.add(command);

        //Line feed - 6
        command = "^J";
        commandList.add(command);

        //Desabilita impressão simultanea - 7
        command = String.valueOf(esc);
        command = command + "[4i";
        commandList.add(command);

        //Habilita impressão simultanea - 8
        command = String.valueOf(esc);
        command = command + "[5i";
        commandList.add(command);

        //Seleciona impressora default Serial - 9
        command = String.valueOf(esc);
        command = command + "[?24h";
        commandList.add(command);

        //Seleciona impressora default Paralela - 10
        command = String.valueOf(esc);
        command = command + "[?24l";
        commandList.add(command);

        //Seleciona impressora default acionamento - 11
        command = String.valueOf(esc);
        command = command + "[?24c";
        commandList.add(command);

        //Seleciona impressora default Serial 0 - 12
        command = String.valueOf(esc);
        command = command + "[?24r";
        commandList.add(command);

        //posiciona cursor
        //command = String.valueOf(esc);
        //command = command + "[?24h";
        //commandList.add(command);
        return commandList;
    }


    private int checkCommandSTX(String command){


        ArrayList<Character> characters = new ArrayList<>();

        String aux = command + " - ";

        for(int i = 0; i < command.length(); i++){
            aux = aux.concat(String.valueOf((int) command.charAt(i))).concat(" ");
        }

        Log.d("checkCommandSTX", aux);

        char esc = (char) 27;
        char stx = (char) 2;
        char etx = (char) 3;

        String prefixCursor = String.valueOf(stx) + "C";
        String prefixDados = String.valueOf(stx) + "D";

        //Comando apaga tela
        String apaga_tela = String.valueOf(stx) + "L" + String.valueOf(etx);
        String apaga_tela2 = String.valueOf(stx) + (char) 0 + "L" + String.valueOf(etx);

        //Comando apaga charactere
        String apaga_char = String.valueOf(stx) + (char) 68 + (char) 8 + String.valueOf(etx);

        //Comando Status
        String status = String.valueOf(stx) + "T" + String.valueOf(etx);

        //9 Comando enter
        String enter_command = String.valueOf(stx) + (char) 68 + (char) 13 + String.valueOf(etx);

        if(command.equalsIgnoreCase(apaga_tela) || command.equalsIgnoreCase(apaga_tela2)){
            return 13;
        }else if(command.startsWith(prefixCursor)){
            return 14;
        }else if(command.startsWith(apaga_char)){
            return 17;
        }else if(command.startsWith(enter_command)){
            return 8;
        }else if(command.startsWith(prefixDados)){
            return 15;
        }else if(command.equalsIgnoreCase(status)){
            return 16;
        }



        return 12;
    }

    private int checkCommand(String command){



        ArrayList<String> commands = getCommands();

        for(int i = 0; i < commands.size(); i++){
            if(command.contains(commands.get(i))){
                return  i;
            }else if(command.contains(";")){
                return 12;
            }
        }




        return -1;
    }

    private void ParamBuffer_Para_Param() {

        if (_Pn + 1 <= 4) {
            StringBuilder S = new StringBuilder("");
            for (int i = 0; i < _PnPos; i++)
                S.append(_ParamBuffer[i]);
            _Param[_Pn] = S.toString();
            _Pn++;
            _PnPos = 0;
        }

    }



}
