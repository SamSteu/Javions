/*
 *	Author:      Samuel Steullet
 *	Date:        11.05.2023
 */
package ch.epfl.javions.gui;
/*
 *	Author:      Samuel Steullet, Dàniel Hliva
 *	Date:        11.05.2023
 *  Samuel Steullet SCIPER      363873
 *  Dàniel Hliva SCIPER         364034
 */

import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;

/**
 * class that take care of the line separating the map and the table.
 * This line displays the number of visible planes and the number of received messages.
 */
public final class StatusLineController {
    private IntegerProperty aircraftCountProperty;
    private LongProperty messageCountProperty;
    private BorderPane pane;

    /**
     * initialize the properties, put the style sheets and create the bindings
     * for the text (for the number of visible planes and the number of messages
     * received)
     */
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

    /**
     * @return the pane
     */
    public Pane pane(){
        return pane;
    }

    /**
     * @return the property of the number of visible planes
     */
    public IntegerProperty aircraftCountProperty(){
        return aircraftCountProperty;
    }

    /**
     * @return the property of the number of messages received
     */
    public LongProperty messageCountProperty(){
        return messageCountProperty;
    }
}
