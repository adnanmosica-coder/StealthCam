package com.stealthcam
import android.os.Bundle
import android.view.*
import androidx.appcompat.app.AppCompatActivity
class BlackScreenActivity: AppCompatActivity(){
    private var taps=0; private var lastTap=0L
    override fun onCreate(s:Bundle?){
        super.onCreate(s)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val v=View(this); v.setBackgroundColor(android.graphics.Color.BLACK)
        v.setOnClickListener{
            val now=System.currentTimeMillis()
            if(now-lastTap<500) taps++ else taps=1
            lastTap=now
            if(taps>=3) finish()
        }
        setContentView(v)
    }
}
