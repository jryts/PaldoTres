package com.project.firstgolden.paldotres;

import android.app.Application;

import java.util.List;

/**
 * Created by Administrator on 2/18/2016.
 */
public class CebuTresApp extends Application {
    private static CebuTresApp instance;
    private static String agentID;
    private static String gameNo;
    private static String gameNoList;
    private final static String appVersionNo = "1.0.0";
    public static Boolean isFromLogin;
    private static List<String> betDetails;
    private static String totalAmount;

    public CebuTresApp() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static String GetAppVersionNo() {
        return appVersionNo;
    }

    public static CebuTresApp getInstance() {
        return instance;
    }

    // global declaration
    public static String getAgentID() {
        return agentID;
    }
    public static String getGameNo() {
        return gameNo;
    }
    public static String getGameNoList() {
        return gameNoList;
    }

    public void setAgentID(String agentID) {
        CebuTresApp.agentID = agentID;
    }
    public void setGameNo(String gameNo) {
        CebuTresApp.gameNo = gameNo;
    }
    public void setGameNoList(String gameNoList) {
        CebuTresApp.gameNoList = gameNoList;
    }

    public static void setBetDetails(List<String> _betDetails) {
        //TODO set bet details
        betDetails = _betDetails;

//        combinations="";
//        double amount=0;
        if(betDetails != null){
            double amount = 0;
            for(String betDetail : betDetails){
                String[] betList = betDetail.split("@");
//                if(combinations == null || combinations.isEmpty()){
//                    combinations = betList[0];
//                }else{
//                    combinations = String.format("%s,%s", combinations, betList[0]);
//                }
//                refNo = betList[2];
//                mode=betList[4];
                amount = amount + Double.parseDouble(betList[3]);
            }
            totalAmount = String.valueOf(amount);
        }
    }
    public String GetTotalAmount(){
        return totalAmount;
    }

}
