package edu.jsu.mcis.cs408.androidmvctest;
public class CalculatorModel extends AbstractModel {

    public static final String DISPLAY_PROPERTY = "DISPLAY";
    public static final String DISPLAY_ERROR     = "Error";
    public static final String DISPLAY_ZERO      = "0";

    private String  display         = DISPLAY_ZERO;
    private double  firstOperand    = 0;
    private String  pendingOperator = "";
    private boolean isNewOperand    = true;
    private boolean inError         = false;

    public String getDisplay() {
        return display;
    }
    private void setDisplay(String newDisplay) {
        String old = display;
        display    = newDisplay;
        firePropertyChange(DISPLAY_PROPERTY, null, newDisplay);
    }

    public void processInput(String tag) {
        if (tag == null || tag.isEmpty()) return;

        if (inError) {
            if ("C".equals(tag)) clear();
            return;
        }

        switch (tag) {
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
                inputDigit(tag);
                break;
            case ".":
                inputDecimal();
                break;
            case "+": case "−": case "×": case "÷":
                setOperator(tag);
                break;
            case "=":
                calculate();
                break;
            case "C":
                clear();
                break;
            case "±":
                negate();
                break;
            case "√":
                squareRoot();
                break;
            case "%":
                percent();
                break;
            default:
                break;
        }
    }

    private void inputDigit(String digit) {
        if (isNewOperand) {
            setDisplay(digit);
            isNewOperand = false;
        } else {
            if ("0".equals(display)) setDisplay(digit);
            else                      setDisplay(display + digit);
        }
    }

    private void inputDecimal() {
        if (isNewOperand) {
            setDisplay("0.");
            isNewOperand = false;
        } else if (!display.contains(".")) {
            setDisplay(display + ".");
        }
    }

    private void setOperator(String op) {
        if (!pendingOperator.isEmpty() && !isNewOperand) {
            calculate();
        }
        firstOperand    = parseDisplay();
        pendingOperator = op;
        isNewOperand    = true;
    }

    private void calculate() {
        if (pendingOperator.isEmpty()) return;

        double second = parseDisplay();
        double result = 0;
        boolean error = false;

        switch (pendingOperator) {
            case "+": result = firstOperand + second;  break;
            case "−": result = firstOperand - second;  break;
            case "×": result = firstOperand * second;  break;
            case "÷":
                if (second == 0) error = true;
                else result = firstOperand / second;
                break;
            default:
                result = second;
                break;
        }

        if (error) {
            setDisplay(DISPLAY_ERROR);
            inError         = true;
            pendingOperator = "";
        } else {
            setDisplay(formatResult(result));
            firstOperand    = result;
            pendingOperator = "";
            isNewOperand    = true;
        }
    }

    private void clear() {
        display         = DISPLAY_ZERO;
        firstOperand    = 0;
        pendingOperator = "";
        isNewOperand    = true;
        inError         = false;
        firePropertyChange(DISPLAY_PROPERTY, null, DISPLAY_ZERO);
    }

    private void negate() {
        if ("0".equals(display)) return;
        if (display.startsWith("-")) setDisplay(display.substring(1));
        else                          setDisplay("-" + display);
    }

    private void squareRoot() {
        double v = parseDisplay();
        if (v < 0) {
            setDisplay(DISPLAY_ERROR);
            inError = true;
        } else {
            setDisplay(formatResult(Math.sqrt(v)));
            isNewOperand = true;
        }
    }

    private void percent() {
        double current = parseDisplay();
        if (!pendingOperator.isEmpty()) {
            setDisplay(formatResult(firstOperand * current / 100.0));
        } else {
            setDisplay(formatResult(current / 100.0));
        }
        isNewOperand = true;
    }

    private double parseDisplay() {
        if (display.isEmpty() || DISPLAY_ERROR.equals(display)) return 0;
        try { return Double.parseDouble(display); }
        catch (NumberFormatException e) { return 0; }
    }

    private static String formatResult(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return DISPLAY_ERROR;
        if (value == Math.floor(value) && Math.abs(value) <= 1e15) {
            return String.valueOf((long) value);
        }
        String s = String.valueOf(value);
        if (s.endsWith(".0")) return s.substring(0, s.length() - 2);
        return s;
    }
}