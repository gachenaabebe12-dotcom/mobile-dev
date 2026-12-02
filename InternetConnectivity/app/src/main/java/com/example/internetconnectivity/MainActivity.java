package com.example.internetconnectivity;

import android.annotation.SuppressLint;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    @SuppressLint("StaticFieldLeak")
    static TextView txtView;
    EditText editTextName,editTextEmail;
    Button btnsubmit;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        txtView=findViewById(R.id.txtView);
        editTextName=findViewById(R.id.name_edit);
        editTextEmail=findViewById(R.id.email_edit);
        btnsubmit=findViewById(R.id.submit);

        btnsubmit.setOnClickListener(n-> {

            String name_text = editTextName.getText().toString();
            String email_text = editTextEmail.getText().toString();
            @SuppressWarnings("deprecation")
            PostDataTask task = new PostDataTask();
            task.execute("register", name_text, email_text);
        });
    }

    private static class PostDataTask extends AsyncTask<String, Void, String> {
    @Override
    protected String doInBackground(String... params) {
        String url_register = "https://abajifartech.com/mad/insert_data.php";
        String operation = params[0];
        String name = params[1];
        String email = params[2];
        if (operation.equals("register")) {
            try {
                URL url = new URL(url_register);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);

                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                String postData = "name=" + java.net.URLEncoder.encode(name, "UTF-8") + "&email=" + java.net.URLEncoder.encode(email, "UTF-8");

                OutputStream outputStream = connection.getOutputStream();
                outputStream.write(postData.getBytes());
                outputStream.flush();
                outputStream.close();

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                connection.disconnect();
                return response.toString();
            } catch (Exception e) {
                Log.e(TAG, "Error posting data", e);
                return null;
            }
        }
        return null;
    }
    @Override
        protected void onPostExecute(String result) {
        super.onPostExecute(result);
            if (result != null) {
                txtView.setText(result);
                Log.d(TAG, "Server Response: " + result);
            } else {
                Log.d(TAG, "Failed to get server response");

            }
        }
    }
}