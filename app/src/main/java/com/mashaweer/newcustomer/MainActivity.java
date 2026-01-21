package com.mashaweer.newcustomer;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBreaks, editTextHours;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBreaks = findViewById(R.id.editTextBreaks);
        editTextHours = findViewById(R.id.editTextHours);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDensity();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDensity() {
        String breaksStr = editTextBreaks.getText().toString().trim();
        String hoursStr = editTextHours.getText().toString().trim();

        if (breaksStr.isEmpty() || hoursStr.isEmpty()) {
            Toast.makeText(this, "Enter both breaks and work hours.", Toast.LENGTH_SHORT).show();
            return;
        }

        int breaks;
        double hours;
        try {
            breaks = Integer.parseInt(breaksStr);
            hours = Double.parseDouble(hoursStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers for breaks and hours.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (breaks < 0 || hours <= 0) {
            resultText = "Breaks must be ≥0, work hours >0.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        double density = breaks / hours;
        DecimalFormat df = new DecimalFormat("#.##");

        String label;
        if (density >= 2) label = "Ultra high! Frequent breaks";
        else if (density >= 1) label = "High break density";
        else if (density >= 0.5) label = "Healthy pattern";
        else if (density > 0) label = "Low density, consider more breaks";
        else label = "No breaks taken!";

        resultText = "Break density: " + df.format(density) + " breaks/hour\n" + label;
        textResult.setText(resultText);

        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("BreakDensity Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBreaks.setText("");
        editTextHours.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}