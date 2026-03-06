package edu.jsu.mcis.cs408.androidmvctest;

public class CalculatorController extends AbstractController {

    private CalculatorModel calculatorModel;

    public CalculatorController(CalculatorModel model) {
        super();
        this.calculatorModel = model;
        addModel(model);
    }

    public void processInput(String tag) {
        if (calculatorModel != null) {
            calculatorModel.processInput(tag);
        }
    }
}