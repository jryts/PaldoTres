package com.project.firstgolden.paldotres;


import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Objects;


public class DashboardActivity extends AppCompatActivity {
    final String msgDivider = "@msg@";
    final String colDivider = "@col@";
    final String rowDivider = "@row@";
    TextView titleBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        findViewById(R.id.dashboard_button_bet_online).setOnClickListener(betButton_ClickListener);
        findViewById(R.id.dashboard_button_tally_sheet).setOnClickListener(tallySheetButton_ClickListener);
        findViewById(R.id.dashboard_button_exit).setOnClickListener(exitButton_ClickListener);

        Objects.requireNonNull(getSupportActionBar()).setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
        getSupportActionBar().setCustomView(R.layout.layout_action_bar_login);
        View view = getSupportActionBar().getCustomView();
        titleBar = (TextView) view.findViewById(R.id.layout_log_in_title);
        titleBar.setText(R.string.label_action_bar_dashboard);

        if (!CebuTresApp.isFromLogin) {
            ValidateUserAndAppTask validateUserAndAppTask = new ValidateUserAndAppTask(DashboardActivity.this, ProgressDialog.STYLE_SPINNER);
            validateUserAndAppTask.execute();
        }

    }

    //region OnClickListener View Event
    final View.OnClickListener tallySheetButton_ClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            Intent intent = new Intent(DashboardActivity.this, TallySheetActivity.class);
            startActivity(intent);
        }
    };
    final View.OnClickListener exitButton_ClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            //Remove Items on shared preferences
            SharedPreferences prefs = getSharedPreferences("lcky3.s3.saved.agentID.pref", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.remove("agentID");
            editor.remove("password");
            editor.remove("gameNo");
            editor.remove("gameNoList");
            editor.apply();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    };
    final View.OnClickListener betButton_ClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            Intent intent = new Intent(DashboardActivity.this, BetActivity.class);
            startActivity(intent);
        }
    };
    //endregion

    //region Async Task Validate Existing User
    private class ValidateUserAndAppTask extends AsyncTask<Boolean, Integer, Void> {

        private Exception e;
        private String agentID;
        private String pinNo;
        private String gameNo;
        private String isLogin = "0" + colDivider + "Cannot Connect to Database" + msgDivider + "";

        private Context mContext;
        ProgressDialog mProgress;
        private int mProgressDialog = 0;

        private ValidateUserAndAppTask(Context context, int progressDialog) {
            this.mContext = context;
            this.mProgressDialog = progressDialog;
        }


        @Override
        protected void onPreExecute() {

            SharedPreferences prefs = getSharedPreferences("lcky3.s3.saved.agentID.pref", MODE_PRIVATE);
            agentID = prefs.getString("agentID", "");
            pinNo = prefs.getString("password", "");
            gameNo = prefs.getString("gameNo", "");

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
            } catch (Exception e) {
                this.e = e;
            }
            return null;
        }

        protected void onPostExecute(Void result) {
            mProgress.dismiss();
            if (e != null) {
                Toast.makeText(DashboardActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e("LogInActivity", "Error Log In.", e);
                return;
            }
            String[] loginTableArray;
            String[] loginMessageArray;
            loginTableArray = isLogin.split(msgDivider, -1);
            loginMessageArray = loginTableArray[0].split(colDivider);

            switch (loginMessageArray[0]) {
                case "1":
                    break;
                case "9":
                    Toast.makeText(DashboardActivity.this, "Newer version detected, app will download the newest version.", Toast.LENGTH_LONG).show();
                    Uri uri = Uri.parse("http://lcky32017-001-site1.ftempurl.com/Installer/lck3.apk"); // missing 'http://' will cause crashed
                    Intent URLIntent = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(URLIntent);
                    finish();
                    break;
                default:
                    SharedPreferences prefs = getSharedPreferences("lcky3.s3.saved.agentID.pref",MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.remove("agentID");
                    editor.remove("password");
                    editor.remove("gameNo");
                    editor.remove("gameNoList");
                    editor.apply();

                    Toast.makeText(DashboardActivity.this, loginMessageArray[1], Toast.LENGTH_LONG).show();
                    finish();
            }
        }
    }
    //endregion

}
