package edu.jsu.mcis.cs408.androidmvctest;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.beans.PropertyChangeEvent;

import edu.jsu.mcis.cs408.androidmvctest.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements AbstractView {

    private ActivityMainBinding  binding;
    private TextView             display;
    private CalculatorController controller;

    private static final int KEYS_WIDTH  = 5;
    private static final int KEYS_HEIGHT = 4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        CalculatorModel model = new CalculatorModel();
        controller = new CalculatorController(model);
        controller.addView(this);

        initLayout();
    }

    @Override
    public void modelPropertyChange(final PropertyChangeEvent evt) {
        if (CalculatorModel.DISPLAY_PROPERTY.equals(evt.getPropertyName())) {
            String newDisplay = evt.getNewValue() != null
                    ? evt.getNewValue().toString()
                    : CalculatorModel.DISPLAY_ZERO;

            runOnUiThread(() -> {
                if (display != null) display.setText(newDisplay);
            });
        }
    }

    private void initLayout() {
        ConstraintLayout layout = binding.rootLayout;
        ConstraintSet set = new ConstraintSet();

        display = new TextView(this);
        display.setId(View.generateViewId());
        display.setText(CalculatorModel.DISPLAY_ZERO);
        display.setTextSize(48);
        display.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);

        layout.addView(display);
        set.clone(layout);

        set.connect(display.getId(), ConstraintSet.TOP,
                R.id.guideNorth, ConstraintSet.BOTTOM, 0);
        set.connect(display.getId(), ConstraintSet.START,
                R.id.guideWest, ConstraintSet.END, 0);
        set.connect(display.getId(), ConstraintSet.END,
                R.id.GuideEast, ConstraintSet.START, 0);
        set.constrainWidth(display.getId(), ConstraintSet.MATCH_CONSTRAINT);
        set.constrainHeight(display.getId(), ConstraintSet.WRAP_CONTENT);

        String[] texts = getResources().getStringArray(R.array.buttons);
        String[] tags  = getResources().getStringArray(R.array.button_id);

        int[][] horizontals = new int[KEYS_HEIGHT][KEYS_WIDTH];
        int[][] verticals   = new int[KEYS_WIDTH][KEYS_HEIGHT];

        CalculatorClickHandler handler = new CalculatorClickHandler();

        int index = 0;
        for (int row = 0; row < KEYS_HEIGHT; row++) {
            for (int col = 0; col < KEYS_WIDTH; col++) {

                Button btn = new Button(this);
                int id = View.generateViewId();
                btn.setId(id);
                btn.setText(texts[index]);
                btn.setTag(texts[index]);
                btn.setTextSize(18f);
                btn.setAllCaps(false);
                btn.setOnClickListener(handler);

                layout.addView(btn);
                horizontals[row][col] = id;
                verticals[col][row]   = id;
                set.constrainWidth(id, 0);
                set.constrainHeight(id, 0);
                index++;
            }
        }

        for (int row = 0; row < KEYS_HEIGHT; row++) {
            set.createHorizontalChain(
                    R.id.guideWest, ConstraintSet.RIGHT,
                    R.id.GuideEast, ConstraintSet.LEFT,
                    horizontals[row], null,
                    ConstraintSet.CHAIN_SPREAD
            );
        }

        for (int col = 0; col < KEYS_WIDTH; col++) {
            set.createVerticalChain(
                    display.getId(), ConstraintSet.BOTTOM,
                    R.id.guideSouth, ConstraintSet.TOP,
                    verticals[col], null,
                    ConstraintSet.CHAIN_SPREAD
            );
        }

        set.applyTo(layout);
    }

    class CalculatorClickHandler implements View.OnClickListener {
        @Override
        public void onClick(View view) {
            String tag = view.getTag() != null ? view.getTag().toString() : "";
            controller.processInput(tag);
        }
    }
}