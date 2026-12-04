package com.minova.cloud;
import android.content.*;import android.os.Build;import org.json.*;import java.io.*;import java.util.*;
final class DeviceIdentity {
    static SharedPreferences settings(Context context,String user){return context.getSharedPreferences("backup-"+user,0);}
    static synchronized String id(Context context,String user){SharedPreferences values=settings(context,user);String id=values.getString("device",null);if(id==null){id=UUID.randomUUID().toString().substring(0,8);if(!values.edit().putString("device",id).commit())throw new IllegalStateException("Could not save this phone's backup identity.");}return id;}
    static String name(Context context,String user){return settings(context,user).getString("deviceName","");}
    static String suggestion(){return (Build.MANUFACTURER+" "+Build.MODEL).trim();}
    static String folder(Context context,String user){return settings(context,user).getString("deviceFolder","Pictures/Phone backups/Android-"+id(context,user));}
    static void validate(String name)throws IOException{String base=name.contains(".")?name.substring(0,name.indexOf('.')):name;boolean reserved=Arrays.asList("con","prn","aux","nul").contains(base.toLowerCase(Locale.ROOT))||base.matches("(?i)(com|lpt)[0-9]");if(name.isEmpty()||name.length()>60||name.chars().anyMatch(value->value<32||value==34||value==92||"<>:/|?*".indexOf(value)>=0)||name.endsWith(".")||name.endsWith(" ")||reserved||name.equals(".")||name.equals(".."))throw new IOException("Use up to 60 characters without slashes or Windows filename symbols.");}
    static JSONObject configure(CloudApi api,String name)throws Exception{validate(name);String user=api.userId();SafeOffload.current(api.context,user);JSONObject result=api.request("/api/backup-device","POST",new JSONObject().put("deviceId",id(api.context,user)).put("name",name));SafeOffload.current(api.context,user);if(!settings(api.context,user).edit().putString("deviceName",name).putString("deviceFolder",result.getString("path")).commit())throw new IOException("Could not save the device name. Try again.");return result;}
}
