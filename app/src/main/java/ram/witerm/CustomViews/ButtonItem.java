package ram.witerm.CustomViews;

/**
 * Created by Kamilla on 2/20/2018.
 */

public class ButtonItem {

    private long id;
    private String buttonText;
    private String buttonValue;
    private String backgroundColor;
    private String textColor;


    public ButtonItem(){

    }

    public String getBackgroundColor() {
        return backgroundColor;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }

    public String getTextColor() {
        return textColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getButtonText() {
        return buttonText;
    }

    public void setButtonText(String buttonText) {
        this.buttonText = buttonText;
    }

    public String getButtonValue() {
        return buttonValue;
    }

    public void setButtonValue(String buttonValue) {
        this.buttonValue = buttonValue;
    }

    public long getId(){
        return id;
    }


}
