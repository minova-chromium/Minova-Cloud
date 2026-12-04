package com.minova.cloud;
import org.json.*;import java.util.*;
final class CloudTrash {
    interface Progress {void changed(int completed,int total);}
    static final class Result {final Set<String> removed=new LinkedHashSet<>();final Map<String,String> failed=new LinkedHashMap<>();}
    static Result move(CloudApi api,List<JSONObject> selected,Progress progress){Result result=new Result();int done=0;for(JSONObject item:selected){String path=item.optString("path");try{SafeOffload.current(api.context,api.userId());if(path.isEmpty()||item.has("_share")||item.optBoolean("isDirectory"))throw new java.io.IOException("Only your own cloud photos and videos can be selected.");api.request("/api/trash","POST",new JSONObject().put("path",path));result.removed.add(path);}catch(Exception error){result.failed.put(path,error.getMessage());}progress.changed(++done,selected.size());}return result;}
}
