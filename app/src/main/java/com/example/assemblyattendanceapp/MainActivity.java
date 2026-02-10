package com.example.assemblyattendanceapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Button btnScanEmployee, btnScanWorkstation, btnSubmit;

    String employeeID = "";
    String workstationID = "";

    int scanMode = 0; // 1 = employee, 2 = workstation
    String WEB_APP_URL = "https://script.google.com/macros/s/AKfycbzGlBhgQLKhwZ22YRAnyKK0nZVA5M2c_VTXbLqOoKEXTf7PwBlmhMOSyyowiwv28Ngo/exec";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnScanEmployee = findViewById(R.id.btnScanEmployee);
        btnScanWorkstation = findViewById(R.id.btnScanWorkstation);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> {

            if(employeeID.isEmpty() || workstationID.isEmpty()) {

                Toast.makeText(this,
                        "Scan both QR codes first",
                        Toast.LENGTH_SHORT).show();

            } else {

                sendDataToSheets();  // ✅ sends to Google Sheets

            }

        });

        btnScanEmployee.setOnClickListener(v -> {
            scanMode = 1;
            scanQR("Scan Employee QR");
        });

        btnScanWorkstation.setOnClickListener(v -> {
            scanMode = 2;
            scanQR("Scan Workstation QR");
        });

        btnSubmit.setOnClickListener(v -> {

            if(employeeID.isEmpty() || workstationID.isEmpty()) {

                Toast.makeText(this,
                        "Scan both QR codes first",
                        Toast.LENGTH_SHORT).show();

            } else {

                sendDataToSheets();  // ✅ sends to Google Sheets

            }

        });
    }

    private void scanQR(String prompt) {

        ScanOptions options = new ScanOptions();
        options.setPrompt(prompt);
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);

        barcodeLauncher.launch(options);
    }

    private final androidx.activity.result.ActivityResultLauncher<ScanOptions> barcodeLauncher =
            registerForActivityResult(new ScanContract(), result -> {

                if(result.getContents() != null) {

                    if(scanMode == 1) {

                        employeeID = result.getContents();

                        Toast.makeText(this,
                                "Employee ID saved: " + employeeID,
                                Toast.LENGTH_SHORT).show();

                    }
                    else if(scanMode == 2) {

                        workstationID = result.getContents();

                        Toast.makeText(this,
                                "Workstation ID saved: " + workstationID,
                                Toast.LENGTH_SHORT).show();
                    }

                }
            });
    private void sendDataToSheets() {

        new Thread(() -> {

            try {

                String date = new SimpleDateFormat(
                        "dd-MM-yyyy",
                        Locale.getDefault()
                ).format(new Date());

                String time = new SimpleDateFormat(
                        "HH:mm:ss",
                        Locale.getDefault()
                ).format(new Date());

                String urlString =
                        WEB_APP_URL
                                + "?employeeID=" + employeeID
                                + "&workstationID=" + workstationID
                                + "&date=" + date
                                + "&time=" + time;

                java.net.URL url = new java.net.URL(urlString);

                java.net.HttpURLConnection conn =
                        (java.net.HttpURLConnection) url.openConnection();

                conn.setRequestMethod("GET");

                conn.getResponseCode();

                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Data saved to Google Sheets",
                                Toast.LENGTH_LONG).show()
                );

            }
            catch (Exception e) {

                runOnUiThread(() ->
                        Toast.makeText(this,
                                "Error sending data",
                                Toast.LENGTH_LONG).show()
                );
            }

        }).start();
        runOnUiThread(() -> {

            Toast.makeText(this,
                    "Data saved to Google Sheets",
                    Toast.LENGTH_LONG).show();

            employeeID = "";
            workstationID = "";

        });
    }
}