package com.project.firstgolden.paldotres;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.security.auth.login.LoginException;

public class LoginActivity extends AppCompatActivity {

    final String msgDivider = "@msg@";
    final String colDivider = "@col@";
    final String rowDivider = "@row@";

    private String agentID;
    private String pinNo;
    private String isLogin = "1";
    private AlertDialog progressDialog;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    TextView titleBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Objects.requireNonNull(getSupportActionBar()).setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
        getSupportActionBar().setCustomView(R.layout.layout_action_bar_login);
        View view = getSupportActionBar().getCustomView();
        titleBar = (TextView) view.findViewById(R.id.layout_log_in_title);
        titleBar.setText(R.string.label_action_bar_login);

        Button closeButton = (Button) findViewById(R.id.login_button_cancel);
        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        Button logInButton = (Button) findViewById(R.id.login_button_login);
        logInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                AuthenticatorTask authenticatorTask = new AuthenticatorTask(LoginActivity.this, ProgressDialog.STYLE_SPINNER);
//                authenticatorTask.execute();
                LoginAuthenticateTask();
            }
        });
    }
    //new codes to replace async task
    private void LoginAuthenticateTask() {
        showProgressDialog();
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);

        EditText agentIDEditText = (EditText) findViewById(R.id.login_edittext_agent_id);
        EditText passwordEditText = (EditText) findViewById(R.id.login_edittext_password);

        agentID = agentIDEditText.getText().toString();
        pinNo = passwordEditText.getText().toString();
        executorService.execute(()->{
            try {
                isLogin = WebService.invokeLogin2WS(agentID, pinNo, CebuTresApp.GetAppVersionNo(), "Login2");
                //Toast.makeText(LoginActivity.this, isLogin, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                e.printStackTrace();
            }
            mainThreadHandler.post(()-> {
                hideProgressDialog();
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
                SaveLogin();
            });
        });
    }

    private void SaveLogin(){
        String[] loginTableArray;
        String[] loginMessageArray;
        String loginResultArray;
        loginTableArray = isLogin.split(msgDivider, -1);
        loginMessageArray = loginTableArray[0].split(colDivider);
        loginResultArray = loginTableArray[1]; // loginMessageArray[0];

        if (loginMessageArray[0].equals("0")) {
            if (loginResultArray.isEmpty()) {
                Toast.makeText(LoginActivity.this, "User has no default game no set", Toast.LENGTH_LONG).show();
                return;
            }
        }

        //Toast.makeText(LoginActivity.this, loginTableArray[0], Toast.LENGTH_LONG).show();
        switch (loginMessageArray[0]) {
            case "0":
                break;
            case "1":
                //Store values to shared preferences
                SharedPreferences prefs = getSharedPreferences("lcky3.s3.saved.agentID.pref", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("agentID", agentID);
                editor.putString("password", pinNo);
                editor.putString("gameNo", loginResultArray);//added
                editor.putString("gameNoList", loginResultArray);
                editor.apply();
                CebuTresApp cebuTresApp = new CebuTresApp();
                cebuTresApp.setAgentID(agentID);
                cebuTresApp.setGameNo(loginResultArray);//added
                cebuTresApp.setGameNoList(loginResultArray);
                Intent intent = new Intent(LoginActivity.this, GameNoActivity.class);
                startActivity(intent);
                finish();
                break;
            case "9":
                Toast.makeText(LoginActivity.this, "Newer version detected, app will download the newest version.", Toast.LENGTH_LONG).show();
                Uri uri = Uri.parse("http://lcky32017-001-site1.ftempurl.com/Installer/lck3.apk"); // missing 'http://' will cause crashed
                Intent URLIntent = new Intent(Intent.ACTION_VIEW, uri);
                startActivity(URLIntent);
                finish();
                break;
            default:
                Toast.makeText(LoginActivity.this, loginMessageArray[1].replace("@",""), Toast.LENGTH_LONG).show();
                //Toast.makeText(LoginActivity.this, loginMessageArray[1], Toast.LENGTH_LONG).show();
                break;
        }
    }

    //region Progress Dialog
    @SuppressLint("SetTextI18n")
    private void showProgressDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
        builder.setCancelable(false); // if you want to block user interaction

        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.progress_dialog_layout, null); // Create a new layout file for this
        builder.setView(dialogView);

        // Optional: Add a message to your custom layout
        TextView message = dialogView.findViewById(R.id.progress_message);
        message.setText("Logging, Please wait...");

        progressDialog = builder.create();
        progressDialog.show();
    }

    // Method to hide the dialog
    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
    //endregion

    //old codes
    class AuthenticatorTask extends AsyncTask<Boolean, Integer, Void> {

        private Exception e;
//        private String agentID;
//        private String pinNo;
//        private String isLogin = "1";

        private Context mContext;
        ProgressDialog mProgress;
        private int mProgressDialog = 0;

        public AuthenticatorTask(Context context, int progressDialog) {
            this.mContext = context;
            this.mProgressDialog = progressDialog;
        }


        @Override
        protected void onPreExecute() {
            EditText agentIDEditText = (EditText) findViewById(R.id.login_edittext_agent_id);
            EditText passwordEditText = (EditText) findViewById(R.id.login_edittext_password);

            agentID = agentIDEditText.getText().toString();
            pinNo = passwordEditText.getText().toString();

            super.onPreExecute();

            mProgress = new ProgressDialog(mContext);
            mProgress.setMessage("Logging In, Please wait...");
            if (mProgressDialog == ProgressDialog.STYLE_HORIZONTAL) {
                mProgress.setIndeterminate(false);
                mProgress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                mProgress.setCancelable(true);
            }
            mProgress.show();
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            if (mProgressDialog == ProgressDialog.STYLE_HORIZONTAL) {
                mProgress.setProgress(values[0]);
            }
        }


        @Override
        protected Void doInBackground(Boolean... params) {

            try {
                isLogin = WebService.invokeLogin2WS(agentID, pinNo, CebuTresApp.GetAppVersionNo(), "Login2");
                //Toast.makeText(LoginActivity.this, isLogin, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                this.e = e;
            }
            return null;
        }


        protected void onPostExecute(Void result) {
            mProgress.dismiss();
            if (e != null) {
                Toast.makeText(LoginActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("LogInActivity", "Error Log In.", e);
                return;
            }

            String[] loginTableArray;
            String[] loginMessageArray;
            String loginResultArray;
            loginTableArray = isLogin.split(msgDivider, -1);
            loginMessageArray = loginTableArray[0].split(colDivider);
            loginResultArray = loginTableArray[1];

            if (loginMessageArray[0].equals("1")) {
                if (loginResultArray.length() <= 0) {
                    Toast.makeText(LoginActivity.this, "User has no default game no set", Toast.LENGTH_LONG).show();
                    return;
                }
            }

            //Toast.makeText(LoginActivity.this, loginTableArray[0], Toast.LENGTH_LONG).show();
            switch (loginMessageArray[0]) {
                case "0":
                    //Store values to shared preferences
                    SharedPreferences prefs = getSharedPreferences("lcky3.s3.saved.agentID.pref", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("agentID", agentID);
                    editor.putString("password", pinNo);
                    editor.putString("gameNoList", loginResultArray);
                    editor.apply();
                    CebuTresApp cebuTresApp = new CebuTresApp();
                    cebuTresApp.setAgentID(agentID);
                    cebuTresApp.setGameNoList(loginResultArray);
                    Intent intent = new Intent(LoginActivity.this, GameNoActivity.class);
                    startActivity(intent);
                    finish();
                    break;
                case "9":
                    Toast.makeText(LoginActivity.this, "Newer version detected, app will download the newest version.", Toast.LENGTH_LONG).show();
                    Uri uri = Uri.parse("http://lcky32017-001-site1.ftempurl.com/Installer/lck3.apk"); // missing 'http://' will cause crashed
                    Intent URLIntent = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(URLIntent);
                    finish();
                    break;
                default:
                    Toast.makeText(LoginActivity.this, "MANALO", Toast.LENGTH_LONG).show();
                    //Toast.makeText(LoginActivity.this, loginMessageArray[1], Toast.LENGTH_LONG).show();
            }
        }
    }
}
