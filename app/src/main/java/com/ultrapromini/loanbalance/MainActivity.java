package com.ultrapromini.loanbalance;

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

public class MainActivity extends AppCompatActivity {

    private EditText editTextPaidEMI, editTextTotalEMI;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textLoanBalanceResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPaidEMI = findViewById(R.id.editTextPaidEMI);
        editTextTotalEMI = findViewById(R.id.editTextTotalEMI);
        btnCalculate = findViewById(R.id.btnCalculateLoanBalance);
        btnCopy = findViewById(R.id.btnCopyLoanBalance);
        btnShare = findViewById(R.id.btnShareLoanBalance);
        btnReset = findViewById(R.id.btnResetLoanBalance);
        resultCard = findViewById(R.id.resultCardLoanBalance);
        textLoanBalanceResult = findViewById(R.id.textLoanBalanceResult);

        resultCard.setVisibility(View.VISIBLE);
        textLoanBalanceResult.setText("Remaining balance will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateLoanBalance();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateLoanBalance() {
        String paidEMIStr = editTextPaidEMI.getText().toString().trim();
        String totalEMIStr = editTextTotalEMI.getText().toString().trim();

        if (paidEMIStr.isEmpty() || totalEMIStr.isEmpty()) {
            Toast.makeText(this, "Enter paid and total EMI.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int paid = Integer.parseInt(paidEMIStr);
            int total = Integer.parseInt(totalEMIStr);

            if (paid < 0 || total <= 0) {
                resultText = "Paid EMI must be non-negative, total EMI positive.";
            } else if (paid > total) {
                resultText = "Paid EMI can't exceed total EMI.";
            } else {
                int left = total - paid;
                resultText = String.format("Remaining EMI: %d\nPaid: %d\nTotal EMI: %d", left, paid, total);
            }
            textLoanBalanceResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("LoanBalance Result", resultText);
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
        editTextPaidEMI.setText("");
        editTextTotalEMI.setText("");
        resultText = "";
        textLoanBalanceResult.setText("Remaining balance will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}