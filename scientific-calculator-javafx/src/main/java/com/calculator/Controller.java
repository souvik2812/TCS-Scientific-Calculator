package com.calculator;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Controller {

    @FXML
    private TextField display;
    @FXML
    private TextField displayHistory;
    @FXML
    private Label memoryIndicator;
    @FXML
    private Button helpButton;
    @FXML
    private VBox calculatorView;
    @FXML
    private ScrollPane helpView;
    @FXML
    private Button minMaxButton;
    @FXML
    private Label headerLabel;
    @FXML
    private ToggleGroup angleMode;

    private final CalculatorEngine engine = new CalculatorEngine();
    private double xOffset = 0;
    private double yOffset = 0;

    @FXML
    public void initialize() {
        if (angleMode != null) {
            angleMode.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal instanceof RadioButton rb) {
                    engine.setMode("Rad".equals(rb.getText()) ? "rad" : "deg");
                }
            });
        }
        syncUI();
    }

    private void syncUI() {
        display.setText(engine.getDisplay());
        displayHistory.setText(engine.getHistory());
        if (memoryIndicator != null) {
            memoryIndicator.setVisible(engine.hasMemory());
        }
    }

    @FXML
    private void handleWindowDrag(MouseEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        xOffset = stage.getX() - event.getScreenX();
        yOffset = stage.getY() - event.getScreenY();
    }

    @FXML
    private void handleWindowMove(MouseEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setX(event.getScreenX() + xOffset);
        stage.setY(event.getScreenY() + yOffset);
    }

    @FXML
    private void handleClose(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    private void handleMinimize(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setIconified(true);
    }

    @FXML
    private void handleHelp(ActionEvent event) {
        boolean isHelpVisible = helpView.isVisible();
        helpView.setVisible(!isHelpVisible);
        calculatorView.setVisible(isHelpVisible);
        helpButton.setId(!isHelpVisible ? "keyPad_Helpback" : "keyPad_Help");
    }

    @FXML
    private void handleDigit(ActionEvent event) {
        String digit = ((Button) event.getSource()).getText();
        engine.pressDigit(digit);
        syncUI();
    }

    @FXML
    private void handleOperator(ActionEvent event) {
        String text = ((Button) event.getSource()).getText();
        String opId = switch (text) {
            case "+" -> "plus";
            case "-" -> "minus";
            case "*" -> "mult";
            case "/" -> "div";
            case "%", "\\%" -> "percent";
            case "Exp" -> "exp";
            case "xʸ" -> "ypowx";
            case "mod" -> "mod";
            case "ʸ√x" -> "yrootx";
            case "logᵧx" -> "ylogx";
            case "(" -> "open";
            case ")" -> "close";
            default -> "";
        };
        if (!opId.isEmpty()) {
            engine.pressBinaryOp(opId);
            syncUI();
        }
    }

    @FXML
    private void handleEqual(ActionEvent event) {
        engine.pressCommand("enter");
        syncUI();
    }

    @FXML
    private void handleScientific(ActionEvent event) {
        String func = ((Button) event.getSource()).getText();
        String opId = switch (func) {
            case "+/-" -> "sign";
            case "1/x" -> "inv";
            case "x²" -> "square";
            case "√" -> "sqrt";
            case "x³" -> "cube";
            case "∛" -> "cuberoot";
            case "ln" -> "ln";
            case "log" -> "log";
            case "log₂x" -> "log2";
            case "eˣ" -> "exp";
            case "10ˣ" -> "10x";
            case "n!" -> "fact";
            case "|x|" -> "abs";
            case "sin" -> "sin";
            case "cos" -> "cos";
            case "tan" -> "tan";
            case "sin⁻¹", "asin" -> "asin";
            case "cos⁻¹", "acos" -> "acos";
            case "tan⁻¹", "atan" -> "atan";
            case "sinh" -> "sinh";
            case "cosh" -> "cosh";
            case "tanh" -> "tanh";
            case "sinh⁻¹" -> "asinh";
            case "cosh⁻¹" -> "acosh";
            case "tanh⁻¹" -> "atanh";
            default -> "";
        };
        if (!opId.isEmpty()) {
            engine.pressUnaryOp(opId);
            syncUI();
        }
    }

    @FXML
    private void handleConstant(ActionEvent event) {
        String constancy = ((Button) event.getSource()).getText();
        if ("π".equals(constancy)) {
            engine.pressConstant("pi");
        } else if ("e".equals(constancy)) {
            engine.pressConstant("e");
        }
        syncUI();
    }

    @FXML
    private void handleMemory(ActionEvent event) {
        String action = ((Button) event.getSource()).getText();
        engine.pressMemory(action);
        syncUI();
    }

    @FXML
    private void handleCommand(ActionEvent event) {
        String cmd = ((Button) event.getSource()).getText();
        if ("←".equals(cmd)) {
            engine.pressCommand("back");
            syncUI();
        }
    }

    @FXML
    private void handleClear(ActionEvent event) {
        engine.pressCommand("allclr");
        syncUI();
    }
}
