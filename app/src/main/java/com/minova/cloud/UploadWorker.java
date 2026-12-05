package com.minova.cloud;

import android.content.Context;
import android.net.Uri;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public final class UploadWorker extends Worker {
    public UploadWorker(Context context,WorkerParameters parameters){super(context,parameters);}
    @Override public Result doWork(){
        CloudApi api=new CloudApi(getApplicationContext());String user=getInputData().getString("user");
        if(api.session==null||!api.userId().equals(user))return Result.failure();
        if(!TransferWork.LOCK.tryAcquire())return Result.retry();
        try{
            Uri uri=Uri.parse(getInputData().getString("uri"));String folder=getInputData().getString("path");if(folder==null)folder="";
            UploadEngine engine=new UploadEngine(api,this::isStopped);UploadEngine.Info info=engine.info(uri);MediaAsset phoneMedia=null;try{phoneMedia=MediaAsset.read(getApplicationContext(),uri);}catch(java.io.IOException ignored){}
            if(info.size>256L*1024*1024){setForegroundAsync(TransferWork.foreground(getApplicationContext())).get();engine.allowLongTransfer();}
            TransferWork.status(getApplicationContext(),user,"Preparing "+info.name,false);
            String hash=engine.checksum(uri);if(!folder.isEmpty())api.ensureFolder(folder);
            String uploaded=engine.upload(uri,info,(folder.isEmpty()?"":folder+"/")+info.name,hash,false,(name,sent,size)->TransferWork.status(getApplicationContext(),user,"Uploading "+name+" · "+(size==0?100:sent*100/size)+"%",false));
            if(phoneMedia!=null){try{SafeOffload.current(getApplicationContext(),user);SafeOffload.source(getApplicationContext(),phoneMedia);if(hash.equals(engine.checksum(phoneMedia.uri))){SafeOffload.source(getApplicationContext(),phoneMedia);try(BackupStore receipts=new BackupStore(getApplicationContext())){receipts.record(user,phoneMedia.assetKey(),uploaded);}}}catch(Exception ignored){/* Upload stays available; phone cleanup still requires a verified receipt. */}}
            String album=getInputData().getString("album");if(album!=null&&!album.isEmpty())try{api.request("/api/albums/items","POST",new org.json.JSONObject().put("id",album).put("paths",new org.json.JSONArray().put(uploaded)));}catch(Exception error){TransferWork.status(getApplicationContext(),user,"Uploaded "+info.name+"; could not add it to the album. Find it in All photos or Files.",true);return Result.failure();}
            TransferWork.status(getApplicationContext(),user,"Uploaded "+info.name,false);return Result.success();
        }catch(Exception error){
            boolean retry=!(error instanceof CloudApi.ApiException)||((CloudApi.ApiException)error).status>=500||((CloudApi.ApiException)error).status==429;
            TransferWork.status(getApplicationContext(),user,(retry?"Waiting to retry: ":"")+error.getMessage(),true);return retry?Result.retry():Result.failure();
        }finally{TransferWork.LOCK.release();}
    }
}
