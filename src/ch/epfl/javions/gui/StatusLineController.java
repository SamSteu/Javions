/*
 *	Author:      Samuel Steullet
 *	Date:        11.05.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet
 *	Date:        11.05.2023
 */

import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;

public final class StatusLineController {
    private IntegerProperty aircraftCountProperty;
    private LongProperty messageCountProperty;
    private BorderPane pane;
    public StatusLineController(){
        aircraftCountProperty = new SimpleIntegerProperty(0);
        messageCountProperty = new SimpleLongProperty(0);

        pane = new BorderPane();
        pane.getStylesheets().add("status.css");

        //create the text to be placed left, create the binding and place it left :
        Text visiblePlaneText = new Text();
        visiblePlaneText.textProperty().bind(Bindings.format("Aéronefs visibles : " + "%s", aircraftCountProperty));
        pane.setLeft(visiblePlaneText);

        //create the text to be placed right, create the binding and place it right :
        Text numberMessageText = new Text();
        numberMessageText.textProperty().bind(Bindings.format("Messages reçus : " + "%s", messageCountProperty));
        pane.setRight(numberMessageText);
    }
    public Pane pane(){
        return pane;
    }
    public IntegerProperty aircraftCountProperty(){
        return aircraftCountProperty;
    }
    public LongProperty messageCountProperty(){
        return messageCountProperty;
    }
}
