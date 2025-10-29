package com.project.firstgolden.paldotres;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GameNoActivity extends AppCompatActivity {
    String gameNo;
    Spinner gameNoSpinner;
    Button nextButton;
    Button backButton;
    Button cancelButton;

    LoadToSpinner loadToSpinner = new LoadToSpinner();
    List<String> listGameNo;
    final String msgDivider = "@msg@";
    final String colDivider = "@col@";
    final String rowDivider = "@row@";

TextView titleBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_no);

        //region Initialize View
        gameNoSpinner = (Spinner) findViewById(R.id.game_no_spinner_game_no);
        nextButton = (Button) findViewById(R.id.game_no_button_next);
        backButton = (Button) findViewById(R.id.game_no_button_back);
        cancelButton = (Button) findViewById(R.id.game_no_button_cancel);

        Objects.requireNonNull(getSupportActionBar()).setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
        getSupportActionBar().setCustomView(R.layout.layout_action_bar_login);
        View view = getSupportActionBar().getCustomView();
        titleBar = (TextView) view.findViewById(R.id.layout_log_in_title);
        titleBar.setText(R.string.label_action_bar_select_game_no);

        //endregion

        //region Click Event
        nextButton.setOnClickListener(new MyOnClickListener());
        backButton.setOnClickListener(new MyOnClickListener());
        cancelButton.setOnClickListener(new MyOnClickListener());
        //endregion

        //region Load default Game No. to Spinner
//            loadToSpinner.splitGameNo(CebuTresApp.getGameNoList());
            gameNoSpinner.setSelection(Integer.parseInt(CebuTresApp.getGameNo())); //added
        //endregion
    }


    //region Click Event
    private class MyOnClickListener implements View.OnClickListener {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(GameNoActivity.this);

        @Override
        public void onClick(View v) {
            if (v == cancelButton) {
                alertDialog.setTitle("Confirm exit...");
                alertDialog.setMessage("Are you sure you want to exit?");
                alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        SharedPreferences prefs = getSharedPreferences("lcky3.s3.saved.agentID.pref",MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.remove("agentID");
                        editor.remove("password");
                        editor.remove("gameNo");
                        editor.remove("gameNoList");
                        editor.apply();
                        finish();
                    }
                });
                alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
                // Showing Alert Message
                alertDialog.show();
            } else if (v == backButton) {
                SharedPreferences prefs = getSharedPreferences("lcky3.s3.saved.agentID.pref",MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.remove("agentID");
                editor.remove("password");
                editor.remove("gameNo");
                editor.remove("gameNoList");
                editor.apply();

                Intent intent = new Intent(GameNoActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            } else if (v == nextButton) {

//                Map.Entry<String, String> item = (Map.Entry<String, String>) gameNoSpinner.getSelectedItem();
//                gameNo = item.getValue();
//                gameNo = "1";
                //replaced to this code to use game no selected by user
                gameNo=gameNoSpinner.getSelectedItem().toString();

                //Store values to shared preferences
                SharedPreferences prefs = getSharedPreferences("lcky3.s3.saved.agentID.pref", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("gameNo", gameNo);
                editor.apply();
                CebuTresApp cebuTresApp = new CebuTresApp();
                cebuTresApp.setGameNo(gameNo);
                Intent intent = new Intent(GameNoActivity.this, DashboardActivity.class);
                startActivity(intent);
                finish();
            }
        }
    }
    //endregion

    //region LoadToSpinner class
    private class LoadToSpinner {
        //region Load Game No to spinner
        public void splitGameNo(String pForSplitString) {
            Integer rowCount = 0;
            String[] perRow;
            LinkedHashMap<String, String> hashMapGameNo;
            hashMapGameNo = new LinkedHashMap<String, String>();
            perRow = pForSplitString.split(colDivider);
            listGameNo = Arrays.asList(perRow);
            if (!listGameNo.isEmpty()) {
                for (String string : listGameNo) {
                    hashMapGameNo.put(rowCount.toString(), string);
                    rowCount += 1;
                }
                LinkedHashMapAdapter adapter;
                adapter = new LinkedHashMapAdapter<String, String>(GameNoActivity.this, android.R.layout.simple_spinner_item, hashMapGameNo);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                gameNoSpinner.setAdapter(adapter);
            }
        }
        //endregion
    }
    //endregion
}
