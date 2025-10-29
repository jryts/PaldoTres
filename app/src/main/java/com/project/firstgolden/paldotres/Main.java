package com.project.firstgolden.paldotres;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Created by Administrator on 2/18/2016.
 */
public class Main extends AppCompatActivity {
    public Main() {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (checkIfSignIn()) {
            CebuTresApp.isFromLogin = false;
            this.startActivity(new Intent(this, DashboardActivity.class));
        } else {
            CebuTresApp.isFromLogin = true;
            this.startActivity(new Intent(this, LoginActivity.class));
        }
        this.finish();
    }

    private boolean checkIfSignIn() {
        //check if there's already login credentials saved on the Shared Preferences
        SharedPreferences prefs = getSharedPreferences("lcky3.s3.saved.agentID.pref", MODE_PRIVATE);
        if (prefs.getString("agentID", "") != "") {
            CebuTresApp cebuTresApp = new CebuTresApp();
            cebuTresApp.setAgentID(prefs.getString("agentID", ""));
            cebuTresApp.setGameNo(prefs.getString("gameNo", ""));
        }
        return prefs.getString("agentID", "") != "";
    }
}
