package com.stealthcam
import android.app.*
import android.content.*
import android.os.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.*
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors

class RecordingService : LifecycleService() {
    private var recording: Recording?=null
    private var wakeLock: PowerManager.WakeLock?=null
    private val stopReceiver=object:BroadcastReceiver(){ override fun onReceive(c:Context?,i:Intent?){ stopRecordingService() } }
    override fun onCreate(){
        super.onCreate()
        val pm=getSystemService(POWER_SERVICE) as PowerManager
        wakeLock=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "StealthCam::RecordingLock")
        registerReceiver(stopReceiver, IntentFilter("com.stealthcam.STOP"), RECEIVER_NOT_EXPORTED)
        val nm=getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("rec","تسجيل",NotificationManager.IMPORTANCE_LOW))
        val stopIntent=PendingIntent.getBroadcast(this,0,Intent("com.stealthcam.STOP"), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notif=NotificationCompat.Builder(this,"rec").setContentTitle("StealthCam").setContentText("جاري التسجيل...").setSmallIcon(android.R.drawable.ic_btn_speak_now).setOngoing(true).addAction(0,"ايقاف",stopIntent).build()
        startForeground(1, notif)
    }
    override fun onStartCommand(intent:Intent?, flags:Int, startId:Int):Int{
        super.onStartCommand(intent,flags,startId)
        wakeLock?.acquire(10*60*60*1000L)
        startCamera(intent?.getBooleanExtra("front",false) ?: false)
        return START_STICKY
    }
    private fun startCamera(front:Boolean){
        val future=ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider=future.get()
            val recorder=Recorder.Builder().setQualitySelector(QualitySelector.from(Quality.HD)).build()
            val videoCapture=VideoCapture.withOutput(recorder)
            val selector=if(front) androidx.camera.core.CameraSelector.DEFAULT_FRONT_CAMERA else androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA
            try{
                provider.unbindAll(); provider.bindToLifecycle(this, selector, videoCapture)
                val dir=File(getExternalFilesDir(null),"StealthCam"); if(!dir.exists()) dir.mkdirs()
                val name="VID_"+SimpleDateFormat("yyyyMMdd_HHmmss",Locale.US).format(Date())+".mp4"
                val out=FileOutputOptions.Builder(File(dir,name)).build()
                recording=videoCapture.output.prepareRecording(this, out).withAudioEnabled().start(ContextCompat.getMainExecutor(this)){ }
            }catch(e:Exception){ e.printStackTrace() }
        }, ContextCompat.getMainExecutor(this))
    }
    private fun stopRecordingService(){
        try{ recording?.stop(); recording?.close() }catch(e:Exception){}
        if(wakeLock?.isHeld==true) wakeLock?.release()
        stopForeground(STOP_FOREGROUND_REMOVE); stopSelf()
    }
    override fun onDestroy(){ super.onDestroy(); try{unregisterReceiver(stopReceiver)}catch(e:Exception){} }
}
