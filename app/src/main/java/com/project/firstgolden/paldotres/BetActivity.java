package com.project.firstgolden.paldotres;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
//import android.support.v4.content.ContextCompat;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class BetActivity extends AppCompatActivity {

    //region Printer Constants
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"); // Standard SPP UUID
    private static final String PRINTER_NAME = "PT-210";
    // Common ESC/POS commands for text alignment
    public static final byte[] ALIGN_CENTER = new byte[] {0x1B, 0x61, 0x01};
    public static final byte[] ALIGN_LEFT = new byte[] {0x1B, 0x61, 0x00};
    public static final byte[] ALIGN_RIGHT = new byte[] {0x1B, 0x61, 0x02};
    // Standard ESC/POS commands
    public static final byte[] ESC_INIT = {0x1B, 0x40}; // Initialize printer
    public static final byte[] FONT_LARGE = {0x1B, 0x21, 0x30}; // Double height and double width
    public static final byte[] FONT_NORMAL = {0x1B, 0x21, 0x00}; // Normal font

    // Barcode commands
    public static final byte[] CODE128_CMD = {0x1D, 0x6B, 0x49}; // Print Code 128
    public static final byte[] HEIGHT_BARCODE = {0x1D, 0x68, (byte) 100}; // Barcode height
    public static final byte[] HRI_FONT_B = {0x1D, 0x66, 0x01}; // Human readable text under barcode

    //endregion
    EditText editTextAmount;
    RadioButton radioButtonBetModeSingle;
    Spinner spinnerFirstNo;
    Spinner spinnerSecondNo;
    Spinner spinnerThirdNo;
    List<String> listBackgroundData;
    List<String> listBackgroundDataForPrinting;
    ListView listViewBetList;
    String stringConfirmationCode;
    //    ArrayList<HashMap<String, String>> arrayFeedList;
     ArrayList<HashMap> arrayFeedList;

    HashMap<String, String> hashmapList;
    SplitSaveAndDisplay splitSaveAndDisplay = new SplitSaveAndDisplay();
    Button buttonAddToList;
    Button buttonSubmit;
    Button buttonClose;
    Button buttonClear;

    TextView textViewAgentID;
    TextView textViewGameNo;
    String strAgentID;
    String strPinNo;
    String strGameNo;

    TextView titleBar;

    static final String STR_BET_NO = "BetNo";
    static final String STR_BET_AMOUNT = "BetAmount";
    static final String STR_BET_TYPE = "BetType";
    static final String STR_CONFIRMATION_NO = "ConfirmationNo";

    private AlertDialog progressDialog;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    //region OnCreate Method
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bet);

        //region Initialize View OnCreate
        listBackgroundData = new ArrayList<String>();
//        arrayFeedList = new ArrayList<HashMap<String, String>>();
        arrayFeedList = new ArrayList<HashMap>();
        hashmapList = new HashMap<String, String>();
        editTextAmount = (EditText) findViewById(R.id.bet_edittext_bet_amount);

        stringConfirmationCode = "Failed to save bet no.";

        Objects.requireNonNull(getSupportActionBar()).setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
        getSupportActionBar().setCustomView(R.layout.layout_action_bar_login);
        View view = getSupportActionBar().getCustomView();
//        titleBar = (TextView) view.findViewById(R.id.bet_textview_bet_no);
        titleBar = (TextView) view.findViewById(R.id.layout_log_in_title);
        titleBar.setText(R.string.label_action_bar_bet);

        //region Set Spinner Values
        spinnerFirstNo = (Spinner) findViewById(R.id.bet_spinner_first_digit);
        spinnerSecondNo = (Spinner) findViewById(R.id.bet_spinner_second_digit);
        spinnerThirdNo = (Spinner) findViewById(R.id.bet_spinner_third_digit);
        if (CebuTresApp.getGameNo().equals("1")) {
            ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this, R.array.array_zero_to_nine, android.R.layout.simple_spinner_item);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFirstNo.setAdapter(spinnerAdapter);
            spinnerSecondNo.setAdapter(spinnerAdapter);
            spinnerThirdNo.setAdapter(spinnerAdapter);
        } else if (CebuTresApp.getGameNo().equals("2")) {
            ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this, R.array.array_zero_to_ten, android.R.layout.simple_spinner_item);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFirstNo.setAdapter(spinnerAdapter);
            spinnerSecondNo.setAdapter(spinnerAdapter);
            spinnerThirdNo.setAdapter(spinnerAdapter);
        } else if (CebuTresApp.getGameNo().equals("3")) {
            ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this, R.array.array_one_to_ten, android.R.layout.simple_spinner_item);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFirstNo.setAdapter(spinnerAdapter);
            spinnerSecondNo.setAdapter(spinnerAdapter);
            spinnerThirdNo.setAdapter(spinnerAdapter);
        } else if (CebuTresApp.getGameNo().equals("4")) {
            ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(this, R.array.array_zero_to_nine, android.R.layout.simple_spinner_item);
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFirstNo.setAdapter(spinnerAdapter);
            spinnerSecondNo.setAdapter(spinnerAdapter);
            spinnerThirdNo.setAdapter(spinnerAdapter);
        }
        //endregion

        radioButtonBetModeSingle = (RadioButton) findViewById(R.id.bet_radiobutton_mode_single);
        listViewBetList = (ListView) findViewById(R.id.bet_listview_betlist);


        buttonAddToList = (Button) findViewById(R.id.bet_button_add_to_list);
        buttonSubmit = (Button) findViewById(R.id.bet_button_submit);
        buttonClose = (Button) findViewById(R.id.bet_button_close);
        buttonClear = (Button) findViewById(R.id.bet_button_clear_list);
        //editTextAmount.setText("5");

        textViewAgentID = (TextView) findViewById(R.id.bet_textview_agent_id);
        textViewGameNo = (TextView) findViewById(R.id.bet_textview_game_no);

        strAgentID = "Agent ID: " + CebuTresApp.getAgentID();
        textViewAgentID.setText(strAgentID);

        strGameNo = "Game No.: " + CebuTresApp.getGameNo();
        textViewGameNo.setText(strGameNo);

        splitSaveAndDisplay.splitData(listBackgroundData);
        splitSaveAndDisplay.displaySplitData();
        //endregion

        //region Key Press Event
        editTextAmount.addTextChangedListener(inputTextWatcher);

        //endregion

        //region Button Click Event
        buttonAddToList.setOnClickListener(new buttonClick());
        buttonSubmit.setOnClickListener(new buttonClick());
        buttonClear.setOnClickListener(new buttonClick());
        buttonClose.setOnClickListener(new buttonClick());

        //endregion
    }
    //endregion

    //region onRestoreInstanceState Method
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
    }
    //endregion

    //region Save Bet AsyncTask Class
    private class AsyncCallWS extends AsyncTask<String, Integer, Void> {
        private Context mContext;
        ProgressDialog mProgress;
        private int mProgressDialog = 0;
        private int listCount = listBackgroundData.size();

        public AsyncCallWS(Context context, int progressDialog) {
            this.mContext = context;
            this.mProgressDialog = progressDialog;

        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mProgress = new ProgressDialog(mContext);
            mProgress.setMessage("Saving, Please wait...");
            if (mProgressDialog == ProgressDialog.STYLE_HORIZONTAL) {
                mProgress.setIndeterminate(false);
                mProgress.setMax(listCount);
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
        protected Void doInBackground(String... params) {
            //Call Web Method
            try {
                int x;
                String y;
                for (x = 0; x < listCount; x++) {
                    if (!IsConfirmed(listBackgroundData.get(x))) {
                        y = listBackgroundData.get(x);
                        stringConfirmationCode = WebService.invokeBetDetails(y, "SaveBet");
                        //removeLast = ((y.lastIndexOf("@") + 1 > -1) ? y.substring(0, y.lastIndexOf("@") + 1) : y);
                        listBackgroundData.set(x, ((y.lastIndexOf("@") + 1 > -1) ? y.substring(0, y.lastIndexOf("@") + 1) : y) + stringConfirmationCode);
                    }
                    //Thread.sleep(500);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        protected void onPostExecute(Void result) {
            mProgress.dismiss();
            splitSaveAndDisplay.splitData(listBackgroundData);
            splitSaveAndDisplay.displaySplitData();
        }
    }
    //endregion

    //region Check if bet entry was already confirmed Method
    private boolean IsConfirmed(String pString) {
//        boolean IsConfirmed = true;
        String[] splitString = pString.split("@");
        if (splitString[7].equals("-") || splitString[7].equals("Closed") || splitString[7].equals("Failed to save bet no.")) {
            return false;
        }
        return true;
    }
    //endregion

    //region Validation Method
    private boolean isValidated() {
        boolean x = true;
        String y = editTextAmount.getText().toString();
        if (y.equals("0") || y.isEmpty()) {
            x = false;
        }
        return x;
    }
    //endregion

    //region ClearView Method
    private void ClearView() {
        editTextAmount.setText("");
        radioButtonBetModeSingle.setChecked(true);
    }
    //endregion

    //region Progress Dialog
    @SuppressLint("SetTextI18n")
    private void showProgressDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(BetActivity.this);
        builder.setCancelable(false); // if you want to block user interaction

        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.progress_dialog_layout, null); // Create a new layout file for this
        builder.setView(dialogView);

        // Optional: Add a message to your custom layout
        TextView message = dialogView.findViewById(R.id.progress_message);
        message.setText("Saving, Please wait...");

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

    //region Button Click Events Class
    public class buttonClick implements View.OnClickListener {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(BetActivity.this);

        @Override
        public void onClick(View v) {
            if (v == buttonSubmit) {
                alertDialog.setTitle("Confirm save...");
                alertDialog.setMessage("Are you sure you want to save now?");
                //alertDialog.setIcon(R.drawable.);
                // Setting Positive "Yes" Button
                alertDialog.setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Write your code here to invoke YES event
                        if (!listBackgroundData.isEmpty()) {
//                            AsyncCallWS task = new AsyncCallWS(BetActivity.this, ProgressDialog.STYLE_SPINNER);
//                            AsyncCallSaveBetWS task = new AsyncCallSaveBetWS(BetActivity.this, ProgressDialog.STYLE_SPINNER);
//                            task.execute();
                            //AsyncTask was replaced
                            ExecuteSaveBetWS();
                        }
                    }
                });
                // Setting Negative "NO" Button
                alertDialog.setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Write your code here to invoke NO event
                        //Toast.makeText(getApplicationContext(), "You clicked on NO", Toast.LENGTH_SHORT).show();
                        dialog.cancel();
                    }
                });
                // Showing Alert Message
                alertDialog.show();
            } else if (v == buttonClear) {
                listBackgroundData.clear();
                splitSaveAndDisplay.splitData(listBackgroundData);
                splitSaveAndDisplay.displaySplitData();
            } else if (v == buttonClose) {
                finish();
            } else if (v == buttonAddToList) {
                if (!isValidated()) {
                    Toast.makeText(BetActivity.this, "Please enter bet amount.", Toast.LENGTH_SHORT).show();
                    return;
                }
                splitSaveAndDisplay.concatData();
                splitSaveAndDisplay.splitData(listBackgroundData);
                splitSaveAndDisplay.displaySplitData();
                ClearView();
            }
        }
    }


    //endregion

    //region ListView class
    private class SplitSaveAndDisplay {
        //region for display
        private void displaySplitData() {
//            SimpleAdapter simpleAdapter = new SimpleAdapter(BetActivity.this, arrayFeedList, R.layout.layout_bet, new String[]{"BetNo", "BetAmount", "BetType", "ConfirmationNo"}, new int[]{R.id.bet_layout_textview_bet_no, R.id.bet_layout_textview_bet_amount, R.id.bet_layout_textview_bet_type, R.id.bet_layout_textview_confirmation_no});
//            listViewBetList.setAdapter(simpleAdapter);

            MyHashMapListViewAdapter adapter = new MyHashMapListViewAdapter(BetActivity.this, arrayFeedList);
            listViewBetList.setAdapter(adapter);
        }

        //endregion

        //region for split
        private void splitData(List<String> pString) {
            String[] displaySplit = new String[0];
            arrayFeedList.clear();

            hashmapList = new HashMap<String, String>();
            hashmapList.put(STR_BET_NO, "Bet");
            hashmapList.put(STR_BET_AMOUNT, "Amt");
            hashmapList.put(STR_BET_TYPE, "Mode");
            hashmapList.put(STR_CONFIRMATION_NO, "Ref. No.");
            arrayFeedList.add(hashmapList);

            for (String string : Reversed.reversed(pString)) {
                displaySplit = string.split("@");
                hashmapList = new HashMap<String, String>();
                hashmapList.put(STR_BET_NO, displaySplit[0]);
                hashmapList.put(STR_BET_AMOUNT, displaySplit[3]);
                hashmapList.put(STR_BET_TYPE, displaySplit[4]);
                hashmapList.put(STR_CONFIRMATION_NO, displaySplit[7].equals("-") ? "" : displaySplit[7]);
                arrayFeedList.add(hashmapList);
            }
        }

        //endregion

        //region for concat
        private void concatData() {
            //Concat in order: BetNo, GameNo, BetAmt, BetType, AgentID, ConfirmationNo
            Calendar calendar = Calendar.getInstance();
            int month = calendar.get(Calendar.MONTH) + 1;
            int year = calendar.get(Calendar.YEAR);

            String betDetails = CebuTresApp.getGameNo();
            @SuppressLint("SimpleDateFormat") Format formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String BetTransTime = formatter.format(GregorianCalendar.getInstance().getTime());
            UUID uniqueKey = UUID.randomUUID();
            betDetails += "@" + uniqueKey.toString() + String.valueOf(year) + String.valueOf(month);
            Double betAmount = Double.valueOf(editTextAmount.getText().toString());
            String firstDigit = spinnerFirstNo.getSelectedItem().toString();
            String secondDigit = spinnerSecondNo.getSelectedItem().toString();
            String thirdDigit = spinnerThirdNo.getSelectedItem().toString();
            int NoOfCombination;
            DecimalFormat decimalFormat = new DecimalFormat("#.00");

            //two decimal places only
//            betAmount = Double.parseDouble(decimalFormat.format(betAmount));
//            betDetails += "@" + betAmount + "@" +(radioButtonBetModeSingle.isChecked()?"S":"R");
//            betDetails += "@" + CebuTresApp.getAgentID() + "@" + BetTransTime + "@-";
//            listBackgroundDataForPrinting.add(firstDigit + "-" + secondDigit + "-" + thirdDigit + "@" + betDetails);
            if (radioButtonBetModeSingle.isChecked()) {
                betAmount = Double.parseDouble(decimalFormat.format(betAmount));
                betDetails += "@" + betAmount + "@" + getString(R.string.letter_s);
                betDetails += "@" + CebuTresApp.getAgentID() + "@" + BetTransTime + "@-";
                //betDetails += "@" + "ASA1234" + "@" + "-";
                listBackgroundData.add(firstDigit + "-" + secondDigit + "-" + thirdDigit + "@" + betDetails);
            } else {
                if (firstDigit.equals(secondDigit) && firstDigit.equals(thirdDigit)) {
                    NoOfCombination = 1;
                } else if (firstDigit.equals(secondDigit) || firstDigit.equals(thirdDigit) || secondDigit.equals(thirdDigit)) {
                    NoOfCombination = 3;
                    betAmount = betAmount / NoOfCombination;
                } else {
                    NoOfCombination = 6;
                    betAmount = betAmount / NoOfCombination;
                }
                //two decimal places only
                betAmount = Double.parseDouble(decimalFormat.format(betAmount));
                betDetails += "@" + betAmount + "@" + getString(R.string.letter_r);
                betDetails += "@" + CebuTresApp.getAgentID() + "@" + BetTransTime + "@-";

                if (NoOfCombination == 6) {
                    listBackgroundData.add(firstDigit + "-" + secondDigit + "-" + thirdDigit + "@" + betDetails);
                    listBackgroundData.add(firstDigit + "-" + thirdDigit + "-" + secondDigit + "@" + betDetails);
                    listBackgroundData.add(secondDigit + "-" + firstDigit + "-" + thirdDigit + "@" + betDetails);
                    listBackgroundData.add(secondDigit + "-" + thirdDigit + "-" + firstDigit + "@" + betDetails);
                    listBackgroundData.add(thirdDigit + "-" + firstDigit + "-" + secondDigit + "@" + betDetails);
                    listBackgroundData.add(thirdDigit + "-" + secondDigit + "-" + firstDigit + "@" + betDetails);
                } else if (NoOfCombination == 3) {
                    listBackgroundData.add(firstDigit + "-" + secondDigit + "-" + thirdDigit + "@" + betDetails);
                    listBackgroundData.add(secondDigit + "-" + thirdDigit + "-" + firstDigit + "@" + betDetails);
                    listBackgroundData.add(thirdDigit + "-" + firstDigit + "-" + secondDigit + "@" + betDetails);
                } else if (NoOfCombination == 1) {
                    listBackgroundData.add(firstDigit + "-" + secondDigit + "-" + thirdDigit + "@" + betDetails);
                }
            }
        }
        //endregion
    }
    //endregion

    //region New Save Bet AsyncTask Class
    private class AsyncCallSaveBetWS extends AsyncTask<String, Integer, Void> {
        private Context mContext;
        ProgressDialog mProgress;
        private int mProgressDialog = 0;
        private int listCount = listBackgroundData.size();

        private String saveBetDetails = "";

        private AsyncCallSaveBetWS(Context context, int progressDialog) {
            this.mContext = context;
            this.mProgressDialog = progressDialog;

        }
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mProgress = new ProgressDialog(mContext);
            mProgress.setMessage("Saving, Please wait...");
            if (mProgressDialog == ProgressDialog.STYLE_HORIZONTAL) {
                mProgress.setIndeterminate(false);
                mProgress.setMax(listCount);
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
        protected Void doInBackground(String... params) {
            //Call Web Method
            try {
                int x;
                String y;
                String iAppUniqueKey = "";
                for (x = 0; x < listCount; x++) {
                    if (!IsConfirmed(listBackgroundData.get(x))) {
                        y = listBackgroundData.get(x);
                        //Check if Rumble
                        if (IsRamble(y)) {
                            if (!iAppUniqueKey.equals(GetAppUniqueKey(y))) {
                                saveBetDetails = SaveBetDetail(GetAppUniqueKey(y), y, true);
                                UpdateBetConfirmationCode(saveBetDetails, true, GetAppUniqueKey(y));
                                iAppUniqueKey = GetAppUniqueKey(y);
                            }
                        } else {
                            saveBetDetails = SaveBetDetail("", y, false);
                            UpdateBetConfirmationCode(saveBetDetails, false, GetAppUniqueKey(y));
                            iAppUniqueKey = GetAppUniqueKey(y);
                        }
                    }
                    //Thread.sleep(500);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        protected void onPostExecute(Void result) {
            mProgress.dismiss();
            splitSaveAndDisplay.splitData(listBackgroundData);
            splitSaveAndDisplay.displaySplitData();
        }
    }

    private void ExecuteSaveBetWS(){
        showProgressDialog();
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        //todo the logic to save bet that runs in background
        executorService.execute(() -> {
            String saveBetDetails = SaveBetDetail("", "", false);
            int listCount = listBackgroundData.size();
            listBackgroundDataForPrinting = new ArrayList<String>();
            try{
                String iAppUniqueKey = "";
                for(int x = 0; x < listCount; x++){
                    if(!IsConfirmed(listBackgroundData.get(x))) {
                        String y = listBackgroundData.get(x);
                        listBackgroundDataForPrinting.add(y);//added for printing
                        if(IsRamble(y)){
                            if(!iAppUniqueKey.equals(GetAppUniqueKey(y))){
                                saveBetDetails = SaveBetDetail(GetAppUniqueKey(y), y, true);
                                UpdateBetConfirmationCode(saveBetDetails, true, GetAppUniqueKey(y));
                                iAppUniqueKey = GetAppUniqueKey(y);
                            }
                        }else{
                            saveBetDetails = SaveBetDetail("", y, false);
                            UpdateBetConfirmationCode(saveBetDetails, false, GetAppUniqueKey(y));
                            iAppUniqueKey = GetAppUniqueKey(y);
                        }
                    }
                }
                //wait 1 second to finish updating the ref no
                Thread.sleep(1000);
                mainThreadHandler.post(()-> {
                    hideProgressDialog();
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
                    //Print receipt
                    try {
                        PrintReceipt();
                    } catch (IOException | WriterException e) {
                        e.printStackTrace();
                    } finally {
                        listBackgroundDataForPrinting.clear();
                        listBackgroundData.clear();
                        splitSaveAndDisplay.splitData(listBackgroundData);
                        splitSaveAndDisplay.displaySplitData();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });


    }
    private boolean IsRamble(String BackGroundString) {
        boolean isRamble = false;
        String[] MyString;
        if (!BackGroundString.isEmpty()) {
            MyString = BackGroundString.split("@");
            if (MyString.length > 0) {
                if (MyString[4].equals("R")) {
                    isRamble = true;
                }
            }
        }
        return isRamble;
    }

    private String GetAppUniqueKey(String BackGroundString) {
        String appUniqueKey = "";
        String[] MyString;
        if (!BackGroundString.isEmpty()) {
            MyString = BackGroundString.split("@");
            if (MyString.length > 0) {
                appUniqueKey = MyString[2];
            }
        }
        return appUniqueKey;
    }

    private String SaveBetDetail(String appUniqueKey, String betDetails, Boolean isRamble) {
        String saveBetDetails = "";
        int listCount = listBackgroundData.size();
        int x;
        String y;
        StringBuilder iConcat;
        if (isRamble) {
            iConcat = new StringBuilder("R@header@");
            for (x = 0; x < listCount; x++) {
                if (!IsConfirmed(listBackgroundData.get(x))) {
                    y = listBackgroundData.get(x);
                    if (appUniqueKey.equals(GetAppUniqueKey(y))) {
                        iConcat.append(y).append("@row@");
                    }
                }
            }
            saveBetDetails = WebService.invokeSaveBetDetails(iConcat.toString(), "SaveBetDetails");
        } else {
            iConcat = new StringBuilder("S@header@" + betDetails);
            saveBetDetails = WebService.invokeSaveBetDetails(iConcat.toString(), "SaveBetDetails");
        }
        return saveBetDetails;
    }

    private void UpdateBetConfirmationCode(String betDetails, Boolean isRamble, String appUniqueKey) {
        int listCount = listBackgroundData.size();
        int x;
        String y;
        String[] betDetailsRow;
        String[] betDetailsCol;
        String[] backgroundBetCol;
        if (!betDetails.isEmpty()) {
            if (isRamble) {
                betDetailsRow = betDetails.split("@row@");
                for (String string : betDetailsRow) {
                    betDetailsCol = string.split("@col@");
                    for (x = 0; x < listCount; x++) {
                        if (!IsConfirmed(listBackgroundData.get(x))) {
                            y = listBackgroundData.get(x);
                            backgroundBetCol = y.split("@");
                            if (betDetailsCol[0].equals(backgroundBetCol[0]) && betDetailsCol[1].equals(backgroundBetCol[2])) {
                                listBackgroundData.set(x, ((y.lastIndexOf("@") + 1 > -1) ? y.substring(0, y.lastIndexOf("@") + 1) : y) + betDetailsCol[2]+"@" + betDetailsCol[3]);
                            }
                        }
                    }
                }
            } else {
                betDetailsCol = betDetails.split("@col@");
                for (x = 0; x < listCount; x++) {
                    if (!IsConfirmed(listBackgroundData.get(x))) {
                        y = listBackgroundData.get(x);
                        backgroundBetCol = y.split("@");
                        if (betDetailsCol[0].equals(backgroundBetCol[0]) && betDetailsCol[1].equals(backgroundBetCol[2])) {
                            listBackgroundData.set(x, ((y.lastIndexOf("@") + 1 > -1) ? y.substring(0, y.lastIndexOf("@") + 1) : y) + betDetailsCol[2]+"@" + betDetailsCol[3]);
                        }
                    }
                }

            }
        } else {
            for (x = 0; x < listCount; x++) {
                if (!IsConfirmed(listBackgroundData.get(x))) {
                    y = listBackgroundData.get(x);
                    backgroundBetCol = y.split("@");
                    if (appUniqueKey.equals(backgroundBetCol[2])) {
                        listBackgroundData.set(x, ((y.lastIndexOf("@") + 1 > -1) ? y.substring(0, y.lastIndexOf("@") + 1) : y) + "Failed to save bet no.");
                    }
                }
            }
        }
    }
    private void UpdateBetConfirmationCodeForPrinting(String betDetails, String appUniqueKey) {
        int listCount = listBackgroundDataForPrinting.size();
        int x;
        String y;
        String[] betDetailsCol;
        String[] backgroundBetCol;
        if (!betDetails.isEmpty()) {
            betDetailsCol = betDetails.split("@col@");
            for (x = 0; x < listCount; x++) {
                if (!IsConfirmed(listBackgroundDataForPrinting.get(x))) {
                    y = listBackgroundDataForPrinting.get(x);
                    backgroundBetCol = y.split("@");
                    if (betDetailsCol[0].equals(backgroundBetCol[0]) && betDetailsCol[1].equals(backgroundBetCol[2])) {
                        listBackgroundDataForPrinting.set(x, ((y.lastIndexOf("@") + 1 > -1) ? y.substring(0, y.lastIndexOf("@") + 1) : y) + betDetailsCol[2] + "@" + betDetailsCol[3]);
                    }
                }
            }
        }
    }

    private void PrintReceipt() throws IOException, WriterException {
        GenerateReceiptData();
    }
    @SuppressLint("DefaultLocale")
    private void GenerateReceiptData() throws WriterException, IOException {
        String cashierCode = "";
        @SuppressLint("SimpleDateFormat") String drawDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        String refNo = listBackgroundData.get(0).split("@")[7];
        String drawTime = ""; // listBackgroundData.get(0).split("@")[8].replace("1","2PM").replace("2","5PM").replace("3","9PM");
        switch (listBackgroundData.get(0).split("@")[8]) {
            case "1": drawTime = "2PM"; break;
            case "2": drawTime = "5PM"; break;
            case "3": drawTime = "9PM"; break;
            default:  break;
        }
        String mode = "";
        String totalAmount = "";
        double amount = 0;
        List<String> combinationAmount = new ArrayList<String>();
        if (listBackgroundData != null) {
            for (String betDetail : listBackgroundData) {
                String[] betList = betDetail.split("@");
                mode = betList[4];
                cashierCode = betList[5];
                drawDate = betList[6];
//                refNo = betList[7];
//                switch (betList[8]) {
//                    case "1": drawTime = "2PM"; break;
//                    case "2": drawTime = "5PM"; break;
//                    case "3": drawTime = "9PM"; break;
//                    default:  break;
//                }
                amount = amount + Double.parseDouble(betList[3]);
                //combinations and each amount to be individually
                combinationAmount.add(String.format("%s  - %s", betList[0], betList[3] + (mode.equals("R") ?mode:"")) );
            }
            DecimalFormat decimalFormat = new DecimalFormat("0.00");
            totalAmount = decimalFormat.format(Math.round(amount));
        }
        StringBuilder combinations = new StringBuilder();
        if (combinationAmount.size() > 1) {
            combinations.append("Combination: ");
            for (String combination_amount : combinationAmount) {
                combinations.append("\n\t").append(combination_amount);
            }
        } else {
            combinations.append("Combination: ").append(combinationAmount.get(0).split(" - ")[0]);
            combinations.append("\nAmount: ").append(combinationAmount.get(0).split(" - ")[1]);
            combinations.append("\nMode: ").append(mode);
        }
        //form the receipt labels
        StringBuilder receiptLabel = new StringBuilder("Cashier Code: " + cashierCode + "\n"
                + "Date: " + drawDate + "\n"
                + "Draw Time.: " + drawTime + "\n"
                + "Ref. No.: " + refNo + "\n"
                + combinations + "\n"
                + "Total Amount: " + totalAmount);

        Bitmap barcodeData = generateBarcode(receiptLabel.toString(), 100, 100);
        Bitmap qrCodeData = generateQRCode(receiptLabel.toString(), 100, 100);
        //convert QRCode to byte array
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        barcodeData.compress(Bitmap.CompressFormat.PNG, 100, stream);
        byte[] qrByteArray =  stream.toByteArray();

//        printLabel();
        BluetoothSocket socket =  connectToPrinter("LCK3", receiptLabel.toString(), refNo);

    }
    public Bitmap generateBarcode(String content, int width, int height) throws WriterException {
        MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
        try {
            BitMatrix bitMatrix = multiFormatWriter.encode(content, BarcodeFormat.CODE_128, width, height);
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    bitmap.setPixel(i, j, bitMatrix.get(i, j) ? Color.BLACK : Color.WHITE);
                }
            }
            return bitmap;
        } catch (WriterException e) {
            e.printStackTrace();
            return null; // Return null on failure
        }
    }
    public Bitmap generateQRCode(String data, int width, int height) throws WriterException {
        MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
        try {
            BitMatrix bitMatrix = multiFormatWriter.encode(data, BarcodeFormat.QR_CODE, width, height);
            int[] pixels = new int[width * height];
            for (int y = 0; y < height; y++) {
                int offset = y * width;
                for (int x = 0; x < width; x++) {
                    pixels[offset + x] = bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF; // Black or white
                }
            }
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
            return bitmap;
        } catch (WriterException e) {
            e.printStackTrace();
            return null; // Return null on failure
        }
    }

    public void printLabel(String title, String data, String barcodeData, OutputStream outputStream) throws IOException {

//        byte[] qrCodeBytes = BitmapConverter.bitmapToByteArray(qrCodeBitmap);
        outputStream.write(ESC_INIT);
        // Print title (large font, centered)
        outputStream.write(ALIGN_CENTER);
        outputStream.write(FONT_LARGE);
        outputStream.write((title + "\n").getBytes());

        // Print data (normal font, left-aligned)
        outputStream.write(ALIGN_LEFT);
        outputStream.write(FONT_NORMAL);
        outputStream.write((data + "\n").getBytes());

        // Print barcode
        outputStream.write(ALIGN_CENTER);
        outputStream.write(HEIGHT_BARCODE);
        outputStream.write(HRI_FONT_B);
//        outputStream.write(barcodeData);
        outputStream.write(CODE128_CMD); //CODE128_CMD
        outputStream.write((byte) barcodeData.length()); // Send length of barcode data
        outputStream.write(barcodeData.getBytes());
        // Add a line break and cut the paper
        outputStream.write("\n\n".getBytes());
        byte[] ESC_CUT_PAPER = {0x1D, 0x56, 0x41, 0x10};
        outputStream.write(ESC_CUT_PAPER);

        outputStream.flush();
    }

    public BluetoothSocket connectToPrinter(String title, String data, String barcodeData) throws IOException {
        BluetoothSocket socket = null;
        BluetoothDevice printerDevice = null;
        try {
            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            // Most printers use the standard SPP UUID
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{
                                    Manifest.permission.BLUETOOTH_CONNECT,
                                    Manifest.permission.BLUETOOTH_SCAN
                            },101); // MY_CAMERA_PERMISSION_REQUEST_CODE is an integer constant
                }
            }

            Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
            for (BluetoothDevice device : pairedDevices) {
                if (device.getName().equals(PRINTER_NAME)) { // Replace with your printer's name
                    printerDevice = device;
                    break;
                }
            }

            assert printerDevice != null;
            socket = printerDevice.createRfcommSocketToServiceRecord(SPP_UUID);
            socket.connect();
            // Send data to the printer
            OutputStream outputStream = socket.getOutputStream();
            printLabel(title,data,barcodeData, outputStream);
            outputStream.close();
            outputStream.flush();
            socket.close();
        } catch (IOException e) {
            // Handle connection errors
            Toast.makeText(BetActivity.this,e.getMessage(),Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            try {
                if (socket != null) {
                    socket.close();
                }
            } catch (IOException closeException) {
                // Handle close errors
                closeException.printStackTrace();
            }
            throw e;
        }
        return socket;
    }

    //endregion

    //region Textwatcher Event
    private TextWatcher inputTextWatcher = new TextWatcher() {
        public void afterTextChanged(Editable s) {
            if (editTextAmount.getText().toString().matches("0^")) {
                editTextAmount.setText("");
            }
        }

        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (editTextAmount.getText().toString().matches("^0")) {
                editTextAmount.setText("");
            }
        }
    };
    //endregion

    //region Custom ListView adapter class
    private class MyHashMapListViewAdapter extends BaseAdapter {

        int color1 = ContextCompat.getColor(BetActivity.this, R.color.colorLightOrange);
        int color2 = ContextCompat.getColor(BetActivity.this, R.color.colorLightTeal);

        private ArrayList<HashMap> list;
        Activity activity;

        private MyHashMapListViewAdapter(Activity activity, ArrayList<HashMap> list) {
            super();
            this.activity = activity;
            this.list = list;
        }

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public Object getItem(int position) {
            return list.get(position);
        }

        @Override
        public long getItemId(int position) {
            return 1;
        }

        private class MyViewHolder {
            TextView txtBetNo;
            TextView txtBetAmount;
            TextView txtBetType;
            TextView txtConfirmationNo;

        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final MyViewHolder holder;
            LayoutInflater inflater = activity.getLayoutInflater();

            if (convertView == null) {
                convertView = inflater.inflate(R.layout.layout_bet, parent, false);
                holder = new MyViewHolder();
                holder.txtBetNo = (TextView) convertView.findViewById(R.id.bet_layout_textview_bet_no);
                holder.txtBetAmount = (TextView) convertView.findViewById(R.id.bet_layout_textview_bet_amount);
                holder.txtBetType = (TextView) convertView.findViewById(R.id.bet_layout_textview_bet_type);
                holder.txtConfirmationNo = (TextView) convertView.findViewById(R.id.bet_layout_textview_confirmation_no);

                convertView.setTag(holder);
            } else {
                holder = (MyViewHolder) convertView.getTag();
            }
            HashMap map = list.get(position);
            holder.txtBetNo.setText(map.get(STR_BET_NO).toString());
            holder.txtBetAmount.setText(map.get(STR_BET_AMOUNT).toString());
            holder.txtBetType.setText(map.get(STR_BET_TYPE).toString());
            holder.txtConfirmationNo.setText(map.get(STR_CONFIRMATION_NO).toString());

            if (position % 2 == 0) {
                convertView.setBackgroundColor(color1);
            } else {
                convertView.setBackgroundColor(color2);
            }

            return convertView;
        }
    }
    //endregion

}

//region Reversed Collection Class

class Reversed<T> implements Iterable<T> {
    private final List<T> original;

    public Reversed(List<T> original) {
        this.original = original;
    }

    public Iterator<T> iterator() {
        final ListIterator<T> i = original.listIterator(original.size());

        return new Iterator<T>() {
            public boolean hasNext() {
                return i.hasPrevious();
            }

            public T next() {
                return i.previous();
            }

            public void remove() {
                i.remove();
            }
        };
    }

    public static <T> Reversed<T> reversed(List<T> original) {
        return new Reversed<T>(original);
    }
}
//endregion


