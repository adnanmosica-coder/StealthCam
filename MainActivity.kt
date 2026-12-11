package com.stealthcam
import android.Manifest
import android.content.*
import android.content.pm.PackageManager
import android.os.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private var isFront=false; private var isRecording=false
    private lateinit var btnRecord:Button; private lateinit var tvStatus:TextView; private lateinit var tvTimer:TextView
    private var timer:CountDownTimer?=null; private var startTime=0L
    override fun onCreate(s:Bundle?){
        super.onCreate(s); setContentView(R.layout.activity_main)
        btnRecord=findViewById(R.id.btnRecord)
        tvStatus=findViewById(R.id.tvStatus); tvTimer=findViewById(R.id.tvTimer)
        findViewById<Button>(R.id.btnCamera).setOnClickListener{ isFront=!isFront; Toast.makeText(this, if(isFront) "كاميرا أمامية" else "كاميرا خلفية", Toast.LENGTH_SHORT).show() }
        btnRecord.setOnClickListener{ if(!isRecording) startRecording() else stopRecording() }
        findViewById<Button>(R.id.btnBlack).setOnClickListener{ startActivity(Intent(this, BlackScreenActivity::class.java)) }
        val perms=listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO).filter{ ContextCompat.checkSelfPermission(this,it)!=PackageManager.PERMISSION_GRANTED }
        if(perms.isNotEmpty()) ActivityCompat.requestPermissions(this, perms.toTypedArray(), 100)
    }
    private fun startRecording(){
        val intent=Intent(this, RecordingService::class.java).apply{ putExtra("front", isFront) }
        ContextCompat.startForegroundService(this, intent)
        isRecording=true; btnRecord.text="ايقاف التصوير"; tvStatus.text="جاري التسجيل... تقدر تطفي الشاشة الآن"
        startTime=System.currentTimeMillis()
        timer=object:CountDownTimer(Long.MAX_VALUE,1000){ override fun onTick(m:Long){ val el=(System.currentTimeMillis()-startTime)/1000; tvTimer.text=String.format("%02d:%02d", el/60, el%60)} override fun onFinish(){} }.start()
        Toast.makeText(this,"بدأ التصوير - تقدر تطفي الشاشة الآن",Toast.LENGTH_LONG).show()
    }
    private fun stopRecording(){
        sendBroadcast(Intent("com.stealthcam.STOP")); isRecording=false; btnRecord.text="ابدأ التصوير"; tvStatus.text="تم الحفظ في مجلد StealthCam"; timer?.cancel(); tvTimer.text="00:00"
    }
}
