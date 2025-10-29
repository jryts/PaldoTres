package com.project.firstgolden.paldotres;

/**
 * Created by Administrator on 3/3/2016.
 */

import android.content.res.Resources;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.PropertyInfo;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

public class WebService {
//    //Namespace of the Webservice - can be found in WSDL
//    private static String NAMESPACE = "http://tempuri.org/";
//    //Webservice URL - WSDL File location
//    private static String URL = "http://122.54.133.34/FirstGolden/WS/LoginService.asmx";//Make sure you changed IP address
//    //SOAP Action URI again Namespace + Web method name
//    private static String SOAP_ACTION = "http://tempuri.org/";

    private static final String colDivider = "@col@";
    private static final String msgDivider = "@msg@";
    private static final String defaultMessage = "0" + colDivider + "No JOEL Internet Connection" + msgDivider;

    public static Resources resources;

    //region Login Method
    public static boolean invokeLoginWS(String agentID, String passWord, String webMethName) {

        //Namespace of the Webservice - can be found in WSDL
        String NAMESPACE = "http://tempuri.org/";
        //Webservice URL - WSDL File location
        //String URL = "http://122.54.8.236/CebuTresWebService/Account/LoginWS.asmx";//Make sure you changed IP address
        String URL = "http://swertres2025-001-site1.ktempurl.com/LoginWS/LoginWS.asmx";
        //SOAP Action URI again Namespace + Web method name
        String SOAP_ACTION = "http://tempuri.org/";

        boolean loginStatus = false;
        // Create request
        SoapObject request = new SoapObject(NAMESPACE, webMethName);
        // Property which holds input parameters
        PropertyInfo agentIdPI = new PropertyInfo();
        PropertyInfo passwordPI = new PropertyInfo();

        // Set Agent ID
        agentIdPI.setName("pAgentID");
        // Set Value
        agentIdPI.setValue(agentID);
        // Set dataType
        agentIdPI.setType(String.class);
        // Add the property to request object
        request.addProperty(agentIdPI);

        //Set Password
        passwordPI.setName("pPassword");
        //Set dataType
        passwordPI.setValue(passWord);
        //Set dataType
        passwordPI.setType(String.class);
        //Add the property to request object
        request.addProperty(passwordPI);
        // Create envelope


        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(
                SoapEnvelope.VER11);
        envelope.dotNet = true;
        // Set output SOAP object
        envelope.setOutputSoapObject(request);
        // Create HTTP call object
        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL);

        try {
            // Invoke web service
            androidHttpTransport.call(SOAP_ACTION + webMethName, envelope);
            // Get the response
            SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
            // Assign it to  boolean variable variable
            loginStatus = Boolean.parseBoolean(response.toString());

        } catch (Exception e) {
            //Assign Error Status true in static variable 'errored'
//            CheckDNLoginActivity.errored = true;
            e.printStackTrace();
        }
        //Return booleam to calling object
        return loginStatus;
    }
    //endregion

    //region Login2 Method
    public static String invokeLogin2WS(String agentID, String PINNo, String appVersion, String webMethName) {

        //Namespace of the Webservice - can be found in WSDL
        String NAMESPACE = "http://tempuri.org/";
        //Webservice URL - WSDL File location
        //String URL = "http://122.54.8.236/CebuTresWebService/Account/LoginWS.asmx";//Make sure you changed IP address
        String URL = "http://swertres2025-001-site1.ktempurl.com/LoginWS/LoginWS.asmx";
        //SOAP Action URI again Namespace + Web method name
        String SOAP_ACTION = "http://tempuri.org/";

        String loginStatus = defaultMessage;

        // Create request
        SoapObject request = new SoapObject(NAMESPACE, webMethName);
        // Property which holds input parameters
        PropertyInfo agentIdPI = new PropertyInfo();
        PropertyInfo passwordPI = new PropertyInfo();
        PropertyInfo appVersionPI = new PropertyInfo();

        // Set Agent ID
        agentIdPI.setName("pAgentID");
        // Set Value
        agentIdPI.setValue(agentID);
        // Set dataType
        agentIdPI.setType(String.class);
        // Add the property to request object
        request.addProperty(agentIdPI);

        //Set PIN No
        passwordPI.setName("pPINNo");
        //Set dataType
        passwordPI.setValue(PINNo);
        //Set dataType
        passwordPI.setType(String.class);
        //Add the property to request object
        request.addProperty(passwordPI);

        //Set App Version
        appVersionPI.setName("pAppVersion");
        //Set dataType
        appVersionPI.setValue(appVersion);
        //Set dataType
        appVersionPI.setType(String.class);
        //Add the property to request object
        request.addProperty(appVersionPI);

        // Create envelope
        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(
                SoapEnvelope.VER11);
        envelope.dotNet = true;
        // Set output SOAP object
        envelope.setOutputSoapObject(request);
        // Create HTTP call object
        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL);

        try {
            // Invoke web service
            androidHttpTransport.call(SOAP_ACTION + webMethName, envelope);
            // Get the response
            SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
            // Assign it to  boolean variable variable
            loginStatus = response.toString();

        } catch (Exception e) {
            //Assign Error Status true in static variable 'errored'
//            CheckDNLoginActivity.errored = true;
            e.printStackTrace();
        }
        //Return string to calling object
        return loginStatus;
    }
    //endregion

    //region Save Bet Details Updated Method
    public static String invokeBetDetails(String betDetails, String webMethName) {
        String vBetDetails = "Failed to save bet no.";

        //Namespace of the Webservice - can be found in WSDL
        String NAMESPACE = "http://tempuri.org/";
        //Webservice URL - WSDL File location
        //String URL = "http://122.54.8.236/CebuTresWebService/Bet/BetWS.asmx";//Make sure you changed IP address
        String URL = "http://swertres2025-001-site1.ktempurl.com/Bet/BetWS.asmx";
        //SOAP Action URI again Namespace + Web method name
        String SOAP_ACTION = "http://tempuri.org/";
        // Create request

        SoapObject request = new SoapObject(NAMESPACE, webMethName);
        // Property which holds input parameters

        PropertyInfo betDetailsPI = new PropertyInfo();
        // Set Username
        betDetailsPI.setName("pBetDetails");
        // Set Value
        betDetailsPI.setValue(betDetails);
        // Set dataType
        betDetailsPI.setType(String.class);
        // Add the property to request object
        request.addProperty(betDetailsPI);

        // Create envelope
        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(
                SoapEnvelope.VER11);
        envelope.dotNet = true;
        // Set output SOAP object
        envelope.setOutputSoapObject(request);
        // Create HTTP call object
        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL);

        try {
            // Invoke web service
            androidHttpTransport.call(SOAP_ACTION + webMethName, envelope);
            //androidHttpTransport.call(SOAP_ACTION, envelope);

            // Get the response
            //Use soap object if the response is DataTable or Objects
            //SoapObject response = (SoapObject) envelope.bodyIn;
//            for (int i = 0; i < response.getPropertyCount(); i++) {
//                PropertyInfo pi = new PropertyInfo();
//                response.getPropertyInfo(i, pi);
//                vBetDetails = pi.name + " : " + response.getProperty(i).toString();
//            }

            //Use soap primitive if 1 record only same like ExecuteScalar
            SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
            vBetDetails = response.toString();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return vBetDetails;
    }
    //endregion

    //region Get Tally Sheet Method
    public static String invokeGetTallySheet(String pAgentId, String pDrawNo, String pGameNo, String webMethName) {


        //Namespace of the Webservice - can be found in WSDL
        String NAMESPACE = "http://tempuri.org/";
        //Webservice URL - WSDL File location
        //String URL = "http://122.54.8.236/CebuTresWebService/TallySheet/TallySheetWS.asmx";//Make sure you changed IP address
        String URL = "http://swertres2025-001-site1.ktempurl.com/TallySheet/TallySheetWS.asmx";
        //SOAP Action URI again Namespace + Web method name
        String SOAP_ACTION = "http://tempuri.org/";

        String x;
        x = "";
        // Create request
        SoapObject request = new SoapObject(NAMESPACE, webMethName);
        // Property which holds input parameters
        PropertyInfo userIdPI = new PropertyInfo();
        // Set Username
        userIdPI.setName("pAgentId");
        // Set Value
        userIdPI.setValue(pAgentId);
        // Set dataType
        userIdPI.setType(String.class);
        // Add the property to request object
        request.addProperty(userIdPI);

        // Property which holds input parameters
        PropertyInfo drawNoPI = new PropertyInfo();
        // Set Username
        drawNoPI.setName("pDrawNo");
        // Set Value
        drawNoPI.setValue(pDrawNo);
        // Set dataType
        drawNoPI.setType(String.class);
        // Add the property to request object
        request.addProperty(drawNoPI);

        // Property which holds input parameters
        PropertyInfo gameNoPI = new PropertyInfo();
        // Set Username
        gameNoPI.setName("pGameNo");
        // Set Value
        gameNoPI.setValue(pGameNo);
        // Set dataType
        gameNoPI.setType(String.class);
        // Add the property to request object
        request.addProperty(gameNoPI);

        // Create envelope
        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(
                SoapEnvelope.VER11);
        envelope.dotNet = true;
        // Set output SOAP object
        envelope.setOutputSoapObject(request);
        // Create HTTP call object
        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL);

        try {
            // Invoke web service
            androidHttpTransport.call(SOAP_ACTION + webMethName, envelope);
            //androidHttpTransport.call(SOAP_ACTION, envelope);

            //Use soap primitive if 1 record only same like ExecuteScalar
            SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
            x = response.toString();

        } catch (Exception e) {
            e.printStackTrace();
        }
        //Return booleam to calling object
        return x;
    }
    //endregion

    //region Save Bet Details Updated Method
    public static String invokeSaveBetDetails(String betDetails, String webMethName) {
        String vBetDetails = "";

        //Namespace of the Webservice - can be found in WSDL
        String NAMESPACE = "http://tempuri.org/";
        //Webservice URL - WSDL File location
        //String URL = "http://122.54.8.236/CebuTresWebService/Bet/BetWS.asmx";//Make sure you changed IP address
        String URL = "http://swertres2025-001-site1.ktempurl.com/Bet/BetWS.asmx";
        //SOAP Action URI again Namespace + Web method name
        String SOAP_ACTION = "http://tempuri.org/";
        // Create request

        SoapObject request = new SoapObject(NAMESPACE, webMethName);
        // Property which holds input parameters

        PropertyInfo betDetailsPI = new PropertyInfo();
        // Set Username
        betDetailsPI.setName("pBetDetails");
        // Set Value
        betDetailsPI.setValue(betDetails);
        // Set dataType
        betDetailsPI.setType(String.class);
        // Add the property to request object
        request.addProperty(betDetailsPI);

        // Create envelope
        SoapSerializationEnvelope envelope = new SoapSerializationEnvelope(
                SoapEnvelope.VER11);
        envelope.dotNet = true;
        // Set output SOAP object
        envelope.setOutputSoapObject(request);
        // Create HTTP call object
        HttpTransportSE androidHttpTransport = new HttpTransportSE(URL);

        try {
            // Invoke web service
            androidHttpTransport.call(SOAP_ACTION + webMethName, envelope);
            //androidHttpTransport.call(SOAP_ACTION, envelope);

            // Get the response
            //Use soap object if the response is DataTable or Objects
            //SoapObject response = (SoapObject) envelope.bodyIn;
//            for (int i = 0; i < response.getPropertyCount(); i++) {
//                PropertyInfo pi = new PropertyInfo();
//                response.getPropertyInfo(i, pi);
//                vBetDetails = pi.name + " : " + response.getProperty(i).toString();
//            }

            //Use soap primitive if 1 record only same like ExecuteScalar
            SoapPrimitive response = (SoapPrimitive) envelope.getResponse();
            vBetDetails = response.toString();

        } catch (Exception e) {
            e.printStackTrace();
        }
//        e = {SoapFault@22895} "SoapFault - faultcode: 'soap:Server' faultstring: 'System.Web.Services.Protocols.SoapException: Server was unable to process request. ---> System.IndexOutOfRangeException: Index was outside the bounds of the array.\n   at LCK3.BetWS.SaveBetDetails(String pBetDetails) in D:\SRC\LCK3\Bet\BetWS.asmx.vb:line 56\n   --- End of inner exception stack trace ---' faultactor: 'null' detail: org.kxml2.kdom.Node@6af1d30"… View
        return vBetDetails;
    }
    //endregion

}
