package ram.witerm.CustomViews;

import android.graphics.Color;
import android.widget.Button;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Kamilla on 2/28/2018.
 */

public class DefaultKeyboard {

    List<ButtonItem> keyboard;

    public List<ButtonItem> getDefaultKeysHorizontal(){

        keyboard = new ArrayList<>();

        ButtonItem button = new ButtonItem();

        button.setId(0);
        button.setButtonText("A");
        button.setButtonValue("A"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        ///////8
        button = new ButtonItem();
        button.setId(1);
        button.setButtonText("B");
        button.setButtonValue("B"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);


        button = new ButtonItem();
        button.setId(2);
        button.setButtonText("C");
        button.setButtonValue("C"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);


        button = new ButtonItem();
        button.setId(3);
        button.setButtonText("D");
        button.setButtonValue("D"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);


        button = new ButtonItem();
        button.setId(4);
        button.setButtonText("E");
        button.setButtonValue("E"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(5);
        button.setButtonText("F");
        button.setButtonValue("F"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(6);
        button.setButtonText("G");
        button.setButtonValue("G"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(7);
        button.setButtonText("7");
        button.setButtonValue("7"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(8);
        button.setButtonText("8");
        button.setButtonValue("8"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(9);
        button.setButtonText("9");
        button.setButtonValue("9"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(10);
        button.setButtonText("<<");
        button.setButtonValue(String.valueOf((char) 8)); //
        button.setBackgroundColor("#f5e641");
        button.setTextColor("#555555");

        keyboard.add(button);



        button = new ButtonItem();
        button.setId(11);
        button.setButtonText("H");
        button.setButtonValue("H"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(12);
        button.setButtonText("I");
        button.setButtonValue("I"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(13);
        button.setButtonText("J");
        button.setButtonValue("J"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(14);
        button.setButtonText("K");
        button.setButtonValue("K"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(15);
        button.setButtonText("L");
        button.setButtonValue("L"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(16);
        button.setButtonText("M");
        button.setButtonValue("M"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(17);
        button.setButtonText("N");
        button.setButtonValue("N"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(18);
        button.setButtonText("4");
        button.setButtonValue("4"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(19);
        button.setButtonText("5");
        button.setButtonValue("5"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(20);
        button.setButtonText("6");
        button.setButtonValue("6"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(21);
        button.setButtonText("DEL");
        button.setButtonValue(String.valueOf((char) 27)); //
        button.setBackgroundColor("#be565b");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(22);
        button.setButtonText("O");
        button.setButtonValue("O"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(23);
        button.setButtonText("P");
        button.setButtonValue("P"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(24);
        button.setButtonText("Q");
        button.setButtonValue("Q"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(25);
        button.setButtonText("R");
        button.setButtonValue("R"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(26);
        button.setButtonText("S");
        button.setButtonValue("S"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(27);
        button.setButtonText("T");
        button.setButtonValue("T"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);


        button = new ButtonItem();
        button.setId(28);
        button.setButtonText("U");
        button.setButtonValue("U"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(29);
        button.setButtonText("1");
        button.setButtonValue("1"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(30);
        button.setButtonText("2");
        button.setButtonValue("2"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(31);
        button.setButtonText("3");
        button.setButtonValue("3"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(32);
        button.setButtonText("E\nN\nT\nE\nR");
        button.setButtonValue(String.valueOf((char) 13)); //
        button.setBackgroundColor("#589f7d");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(33);
        button.setButtonText("V");
        button.setButtonValue("V"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(34);
        button.setButtonText("W");
        button.setButtonValue("W"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(35);
        button.setButtonText("X");
        button.setButtonValue("X"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(36);
        button.setButtonText("Y");
        button.setButtonValue("Y"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(37);
        button.setButtonText("Z");
        button.setButtonValue("Z"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(38);
        button.setButtonText("SPACE");
        button.setButtonValue(String.valueOf((char) 32)); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);
        //

        button = new ButtonItem();
        button.setId(39);
        button.setButtonText("");
        button.setButtonValue(String.valueOf((char) 32)); //
        button.setBackgroundColor("#00FFFFFF");
        button.setTextColor("#555555");

        keyboard.add(button);


        button = new ButtonItem();
        button.setId(40);
        button.setButtonText(".");
        button.setButtonValue(".");
        button.setBackgroundColor("#0a0502");
        button.setTextColor("#fefefe");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(41);
        button.setButtonText("0");
        button.setButtonValue("0"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        button = new ButtonItem();
        button.setId(42);
        button.setButtonText(",");
        button.setButtonValue(",");
        button.setBackgroundColor("#0a0502");
        button.setTextColor("#fefefe");

        keyboard.add(button);

        return keyboard;
    }

    public List<ButtonItem> getDefaultKeys(){

        keyboard = new ArrayList<>();

        ///////F1
        ButtonItem button = new ButtonItem();
        button.setId(0);
        button.setButtonText("F1");
        button.setButtonValue("55");
        button.setBackgroundColor("#0a0502");
        button.setTextColor("#fefefe");

        keyboard.add(button);


        ///////F2
        button = new ButtonItem();
        button.setId(1);
        button.setButtonText("F2");
        button.setButtonValue("55");
        button.setBackgroundColor("#0a0502");
        button.setTextColor("#fefefe");

        keyboard.add(button);

        ///////F3
        button = new ButtonItem();
        button.setId(2);
        button.setButtonText("F3");
        button.setButtonValue("55");
        button.setBackgroundColor("#0a0502");
        button.setTextColor("#fefefe");

        keyboard.add(button);

        ///////F4
        button = new ButtonItem();
        button.setId(3);
        button.setButtonText("F4");
        button.setButtonValue("55");
        button.setBackgroundColor("#0a0502");
        button.setTextColor("#fefefe");

        keyboard.add(button);

        ///////7
        button = new ButtonItem();
        button.setId(4);
        button.setButtonText("7");
        button.setButtonValue("7"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        ///////8
        button = new ButtonItem();
        button.setId(5);
        button.setButtonText("8");
        button.setButtonValue("8"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);


        ///////9
        button = new ButtonItem();
        button.setId(6);
        button.setButtonText("9");
        button.setButtonValue("9"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        ///////<< BACKSPACE
        button = new ButtonItem();
        button.setId(7);
        button.setButtonText("<<");
        button.setButtonValue(String.valueOf((char) 8)); //
        button.setBackgroundColor("#f5e641");
        button.setTextColor("#555555");

        keyboard.add(button);


        ///////4
        button = new ButtonItem();
        button.setId(8);
        button.setButtonText("4");
        button.setButtonValue("4"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        ///////5
        button = new ButtonItem();
        button.setId(9);
        button.setButtonText("5");
        button.setButtonValue("5"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        ///////6
        button = new ButtonItem();
        button.setId(10);
        button.setButtonText("6");
        button.setButtonValue("6"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        ///////DEL
        button = new ButtonItem();
        button.setId(11);
        button.setButtonText("DEL");
        button.setButtonValue(String.valueOf((char) 27)); //
        button.setBackgroundColor("#be565b");
        button.setTextColor("#555555");

        keyboard.add(button);

        ///////1
        button = new ButtonItem();
        button.setId(12);
        button.setButtonText("1");
        button.setButtonValue("1"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        ///////2
        button = new ButtonItem();
        button.setId(13);
        button.setButtonText("2");
        button.setButtonValue("2"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        ///////3
        button = new ButtonItem();
        button.setId(14);
        button.setButtonText("3");
        button.setButtonValue("3"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);


        ///////ENTER
        button = new ButtonItem();
        button.setId(15);
        button.setButtonText("ENTER");

        button.setButtonValue(String.valueOf((char) 13)); //
        button.setBackgroundColor("#589f7d");
        button.setTextColor("#555555");

        keyboard.add(button);

        /////// .
        button = new ButtonItem();
        button.setId(16);
        button.setButtonText("F5");
        button.setButtonValue("46"); //
        button.setBackgroundColor("#0a0502");
        button.setTextColor("#fefefe");

        keyboard.add(button);


        /////// 0
        button = new ButtonItem();
        button.setId(17);
        button.setButtonText("0");
        button.setButtonValue("0"); //
        button.setBackgroundColor("#A7A7A7");
        button.setTextColor("#555555");

        keyboard.add(button);

        /////// ,
        button = new ButtonItem();
        button.setId(18);
        button.setButtonText("F6");
        button.setButtonValue("44"); //
        button.setBackgroundColor("#0a0502");
        button.setTextColor("#fefefe");

        keyboard.add(button);


        return keyboard;
    }

}
