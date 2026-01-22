package hausa.novels;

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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTasks, editTextAvgTime;
    private AppCompatButton btnCalcFinish, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTasks = findViewById(R.id.editTextTasks);
        editTextAvgTime = findViewById(R.id.editTextAvgTime);
        btnCalcFinish = findViewById(R.id.btnCalcFinish);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Finish time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalcFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateFinishTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateFinishTime() {
        String tasksStr = editTextTasks.getText().toString().trim();
        String avgStr = editTextAvgTime.getText().toString().trim();

        if (tasksStr.isEmpty() || avgStr.isEmpty()) {
            Toast.makeText(this, "Enter both tasks and average time per task.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int tasks = Integer.parseInt(tasksStr);
            int avgTime = Integer.parseInt(avgStr);

            if (tasks <= 0 || avgTime <= 0) {
                resultText = "Both values must be positive.";
            } else {
                int totalMinutes = tasks * avgTime;

                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.MINUTE, totalMinutes);
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
                String finishTime = sdf.format(cal.getTime());

                int hours = totalMinutes / 60;
                int mins = totalMinutes % 60;
                resultText = String.format("Finish time: %s (in %dh %dm)", finishTime, hours, mins);
            }
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TaskFinishX Result", resultText);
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
        editTextTasks.setText("");
        editTextAvgTime.setText("");
        resultText = "";
        textResult.setText("Finish time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}