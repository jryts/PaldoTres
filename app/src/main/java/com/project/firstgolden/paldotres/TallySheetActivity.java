package com.project.firstgolden.paldotres;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.AsyncTask;
//import androidx.appcompat.content.ContextCompat;
import androidx.appcompat.app.ActionBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.os.Bundle;
import android.text.Layout;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.SimpleAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;


public class TallySheetActivity extends AppCompatActivity {
    String rawTallySheetData;
    String[] tallySheetRow;
    SplitSaveAndDisplay splitSaveAndDisplay;
    ListView listview;
    //    ArrayList<HashMap<String, String>> feedList;
    ArrayList<HashMap> feedList;
    HashMap<String, String> map;
    Double totalAmount;
    TextView totalAmountTextview;

    Spinner spinnerSelectDrawNo;
    TextView tvAgentID;
    TextView tvGameNo;
    TextView tvSelectDrawNo;
    String agentIDString;
    String drawNoString;
    String gameNoString;

    static final String STR_BET_NO = "BetNo";
    static final String STR_BET_AMOUNT = "BetAmount";
    static final String STR_BET_TYPE = "BetType";
    static final String STR_DRAW_DATE = "DrawDate";
    static final String STR_DRAW_NO = "DrawNo";
    static final String STR_CONFIRMATION_NO = "ConfirmationNo";
    TextView titleBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tally_sheet);

        findViewById(R.id.tallysheet_button_refresh).setOnClickListener(refreshButton_OnclickListener);
        findViewById(R.id.tallysheet_button_close).setOnClickListener(closeButton_OnclickListener);

        listview = (ListView) findViewById(R.id.tallysheet_listview_tally_list);
        splitSaveAndDisplay = new SplitSaveAndDisplay();
//        feedList = new ArrayList<HashMap<String, String>>();
        feedList = new ArrayList<HashMap>();
        map = new HashMap<String, String>();
        rawTallySheetData = "";
        totalAmount = 0.00;
        totalAmountTextview = (TextView) findViewById(R.id.tallysheet_textview_amount);

        getSupportActionBar().setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM);
        getSupportActionBar().setCustomView(R.layout.layout_action_bar_login);
        View view = getSupportActionBar().getCustomView();
        titleBar = (TextView) view.findViewById(R.id.layout_log_in_title);
        titleBar.setText(R.string.label_action_bar_tally_sheet);

        spinnerSelectDrawNo = (Spinner) findViewById(R.id.tallysheet_spinner_draw_no);
        tvAgentID = (TextView) findViewById(R.id.tallysheet_textview_agent_id);
        tvGameNo = (TextView) findViewById(R.id.tallysheet_textview_game_no);
        tvSelectDrawNo = (TextView) findViewById(R.id.tallysheet_textview_draw_no);

        agentIDString = "Agent ID.: " + CebuTresApp.getAgentID();
        tvAgentID.setText(agentIDString);

        gameNoString = "Game No.: " + CebuTresApp.getGameNo();
        tvGameNo.setText(gameNoString);


        feedList.clear();
        map = new HashMap<String, String>();
        map.put("BetNo", "Bet");
        map.put("BetAmount", "Amt");
        map.put("BetType", "Mode");
        map.put("DrawDate", "Draw Date");
        map.put("DrawNo", "Draw No.");
        map.put("ConfirmationNo", "Ref. No.");
        feedList.add(map);
        splitSaveAndDisplay.displaySplitData();

    }

    final View.OnClickListener refreshButton_OnclickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            agentIDString = CebuTresApp.getAgentID();
            drawNoString = spinnerSelectDrawNo.getSelectedItem().toString();
            gameNoString = CebuTresApp.getGameNo();
            AsyncCallWS task = new AsyncCallWS(TallySheetActivity.this, ProgressDialog.STYLE_SPINNER);
            task.execute();
        }
    };

    final View.OnClickListener closeButton_OnclickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            finish();
        }
    };

    //region AsyncTask Class
    private class AsyncCallWS extends AsyncTask<String, Integer, Void> {
        private Context mContext;
        ProgressDialog mProgress;
        private int mProgressDialog = 0;


        private AsyncCallWS(Context context, int progressDialog) {
            this.mContext = context;
            this.mProgressDialog = progressDialog;

        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mProgress = new ProgressDialog(mContext);
            mProgress.setMessage("Loading data, Please wait...");
            if (mProgressDialog == ProgressDialog.STYLE_HORIZONTAL) {
                mProgress.setIndeterminate(false);
                //mProgress.setMax(listCount);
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
            try {
                rawTallySheetData = WebService.invokeGetTallySheet(agentIDString, drawNoString, gameNoString, "GetTallySheet");
                Thread.sleep(500);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        protected void onPostExecute(Void result) {
            mProgress.dismiss();
//            if (!rawTallySheetData.equals("")){
            splitSaveAndDisplay.splitData();
            splitSaveAndDisplay.displaySplitData();
//            }
        }
    }

    //endregion

    //region ListView class
    private class SplitSaveAndDisplay {
        //region for display
        private void displaySplitData() {
//            SimpleAdapter simpleAdapter = new SimpleAdapter(TallySheetActivity.this, feedList, R.layout.layout_tally_sheet, new String[]{"BetNo", "BetAmount", "BetType", "DrawDate", "DrawNo", "ConfirmationNo"}, new int[]{R.id.tallysheet_layout_textview_bet_no, R.id.tallysheet_layout_textview_bet_amount, R.id.tallysheet_layout_textview_bet_type, R.id.tallysheet_layout_textview_draw_date, R.id.tallysheet_layout_textview_draw_no, R.id.tallysheet_layout_textview_confirmation_no});
//            listview.setAdapter(simpleAdapter);

            MyHashMapListViewAdapter adapter = new MyHashMapListViewAdapter(TallySheetActivity.this, feedList);
            listview.setAdapter(adapter);

            DecimalFormat decimalFormat = new DecimalFormat("#.00");
            totalAmountTextview.setText(decimalFormat.format(totalAmount));

        }

        //endregion
        //region for split
        private void splitData() {
            String[] displaySplit;
            feedList.clear();
            totalAmount = 0.00;
            map = new HashMap<String, String>();
            map.put(STR_BET_NO, "Bet");
            map.put(STR_BET_AMOUNT, "Amt");
            map.put(STR_BET_TYPE, "Mode");
            map.put(STR_DRAW_DATE, "Draw Date");
            map.put(STR_DRAW_NO, "Draw No.");
            map.put(STR_CONFIRMATION_NO, "Ref. No.");
            feedList.add(map);

            if (!rawTallySheetData.equals("")) {
                tallySheetRow = rawTallySheetData.split("#");
                for (String perRow : Reversed.reversed(Arrays.asList(tallySheetRow))) {
                    displaySplit = perRow.split("@");
                    map = new HashMap<String, String>();
                    map.put(STR_BET_NO, displaySplit[0]);
                    map.put(STR_BET_AMOUNT, displaySplit[2]);
                    map.put(STR_BET_TYPE, displaySplit[3]);
                    map.put(STR_DRAW_DATE, displaySplit[5]);
                    map.put(STR_DRAW_NO, displaySplit[6]);
                    map.put(STR_CONFIRMATION_NO, displaySplit[7]);
                    totalAmount += Double.parseDouble(displaySplit[2]);
                    feedList.add(map);
                }
            } else {
                map = new HashMap<String, String>();
                map.put(STR_BET_NO, "");
                map.put(STR_BET_AMOUNT, "");
                map.put(STR_BET_TYPE, "");
                map.put(STR_DRAW_DATE, "");
                map.put(STR_DRAW_NO, "");
                map.put(STR_CONFIRMATION_NO, "");
                totalAmount += Double.parseDouble("0.00");
                feedList.add(map);
                Toast.makeText(TallySheetActivity.this, "No records found.", Toast.LENGTH_LONG).show();
            }
        }
        //endregion
    }
    //endregion


    //region Custom ListView adapter class
    private class MyHashMapListViewAdapter extends BaseAdapter {

        int color1 = ContextCompat.getColor(TallySheetActivity.this, R.color.colorLightOrange);
        int color2 = ContextCompat.getColor(TallySheetActivity.this, R.color.colorLightTeal);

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
            TextView txtDrawDate;
            TextView txtDrawNo;
            TextView txtConfirmationNo;

        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final MyViewHolder holder;
            LayoutInflater inflater = activity.getLayoutInflater();

            if (convertView == null) {
                convertView = inflater.inflate(R.layout.layout_tally_sheet, parent, false);
                holder = new MyViewHolder();
                holder.txtBetNo = (TextView) convertView.findViewById(R.id.tallysheet_layout_textview_bet_no);
                holder.txtBetAmount = (TextView) convertView.findViewById(R.id.tallysheet_layout_textview_bet_amount);
                holder.txtBetType = (TextView) convertView.findViewById(R.id.tallysheet_layout_textview_bet_type);
                holder.txtDrawDate = (TextView) convertView.findViewById(R.id.tallysheet_layout_textview_draw_date);
                holder.txtDrawNo = (TextView) convertView.findViewById(R.id.tallysheet_layout_textview_draw_no);
                holder.txtConfirmationNo = (TextView) convertView.findViewById(R.id.tallysheet_layout_textview_confirmation_no);

                convertView.setTag(holder);
            } else {
                holder = (MyViewHolder) convertView.getTag();
            }
            HashMap map = list.get(position);
            holder.txtBetNo.setText(map.get(STR_BET_NO).toString());
            holder.txtBetAmount.setText(map.get(STR_BET_AMOUNT).toString());
            holder.txtBetType.setText(map.get(STR_BET_TYPE).toString());
            holder.txtDrawDate.setText(map.get(STR_DRAW_DATE).toString());
            holder.txtDrawNo.setText(map.get(STR_DRAW_NO).toString());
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


