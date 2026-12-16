package com.mhdy.networkmodepro

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.app.ActivityCompat

class MainActivity : Activity() {
    private val cyan = Color.rgb(27,215,242)
    private val navy = Color.rgb(5,17,42)
    private val panel = Color.rgb(12,34,73)
    private lateinit var tm: TelephonyManager
    private lateinit var info: TextView
    private lateinit var check: TextView
    private lateinit var simSpinner: Spinner
    private var sims: List<SubscriptionInfo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tm = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        window.statusBarColor = navy
        window.navigationBarColor = navy
        render()
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED)
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_PHONE_STATE), 41)
        else loadSims()
        refresh()
    }

    private fun shape(color: Int, radius: Float = 18f, stroke: Int = 0) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius; if (stroke != 0) setStroke(2, stroke)
    }
    private fun label(s: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(this).apply { text=s; textSize=size; setTextColor(color); gravity=Gravity.CENTER_VERTICAL; if(bold) setTypeface(typeface,Typeface.BOLD) }
    private fun params() = LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=9 }
    private fun render() {
        val root=LinearLayout(this).apply { orientation=1; setBackgroundColor(navy) }
        val scroll=ScrollView(this)
        val body=LinearLayout(this).apply { orientation=1; setPadding(18,18,18,28) }
        val hero=LinearLayout(this).apply { orientation=1; gravity=Gravity.CENTER; setPadding(16,22,16,22); background=shape(Color.rgb(8,42,100),25f,cyan) }
        hero.addView(label("NETWORK MODE PRO",25f,Color.WHITE,true).apply{gravity=Gravity.CENTER})
        hero.addView(label("مدير أوضاع الشبكة",21f,cyan,true).apply{gravity=Gravity.CENTER})
        hero.addView(label("إدارة الشبكة • معلومات الجهاز • فحص التوافق",12f,Color.LTGRAY).apply{gravity=Gravity.CENTER})
        body.addView(hero,params())
        body.addView(label("اختيار الشريحة",18f,cyan,true),params())
        simSpinner=Spinner(this).apply { background=shape(panel,14f,cyan) }
        body.addView(simSpinner,params())
        simSpinner.onItemSelectedListener=object:AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p:AdapterView<*>?) {}
            override fun onItemSelected(p:AdapterView<*>?,v:View?,pos:Int,id:Long) {
                if(sims.isNotEmpty() && pos<sims.size) { tm=(getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager).createForSubscriptionId(sims[pos].subscriptionId); refresh() }
            }
        }
        body.addView(label("أوضاع الشبكة العشرة",18f,cyan,true),params())
        body.addView(label("اضغط لفتح إعدادات النظام الرسمية، ثم اختر نوع الشبكة إذا كان متاحاً على هاتفك.",12f,Color.LTGRAY),params())
        val modes=listOf("2G Only • GSM فقط","3G Only • WCDMA فقط","4G LTE Only • LTE فقط","5G Only • NR فقط","5G / 4G Auto","4G / 3G / 2G Auto","3G / 2G Auto","LTE / 3G Auto","5G / LTE / 3G / 2G","Network Auto • تلقائي")
        modes.forEachIndexed { i,m ->
            body.addView(Button(this).apply {
                text=(i+1).toString()+". "+m; isAllCaps=false; textSize=14f; setTextColor(Color.WHITE)
                background=shape(if(i==2) Color.rgb(13,104,180) else panel,15f,if(i==2) cyan else Color.rgb(38,75,130))
                setOnClickListener { openSettings(m) }
            },LinearLayout.LayoutParams(-1,53).apply{bottomMargin=7})
        }
        body.addView(label("معلومات الجهاز والشريحة والإشارة",18f,cyan,true),params())
        info=label("جارٍ قراءة البيانات…",13f).apply{background=shape(panel);setPadding(15,14,15,14)}
        body.addView(info,params())
        body.addView(label("فحص التوافق",18f,cyan,true),params())
        check=label("",13f).apply{background=shape(Color.rgb(7,52,55),18f,Color.rgb(28,190,150));setPadding(15,14,15,14)}
        body.addView(check,params())
        body.addView(Button(this).apply{text="تحديث المعلومات";isAllCaps=false;setOnClickListener{refresh()}},params())
        body.addView(label("ملاحظة مهمة: Android يحمي تغيير وضع المودم بصلاحيات نظام. التطبيق لا يستخدم Root ولا يدّعي فرض التغيير؛ إتمام الاختيار يتم داخل إعدادات الشركة المصنّعة.",12f,Color.LTGRAY).apply{setPadding(6,14,6,6)},params())
        scroll.addView(body);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(root)
    }

    private fun loadSims() {
        try {
            if(ActivityCompat.checkSelfPermission(this,Manifest.permission.READ_PHONE_STATE)!=PackageManager.PERMISSION_GRANTED) {
                simSpinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("إذن الهاتف غير ممنوح"));return
            }
            val sm=getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
            sims=sm.activeSubscriptionInfoList ?: emptyList()
            val names=sims.mapIndexed { i,s -> "SIM "+(i+1)+" • "+(s.carrierName ?: "مشغل غير معروف") }.ifEmpty{listOf("الشريحة الافتراضية / غير متاحة")}
            simSpinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,names)
            if(sims.isNotEmpty()) tm=(getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager).createForSubscriptionId(sims[0].subscriptionId)
        } catch(_:Exception) { simSpinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("تعذر قراءة الشرائح")) }
    }

    private fun openSettings(mode:String) {
        val intents=listOf(
            Intent("android.intent.action.MAIN").setClassName("com.android.settings","com.android.settings.RadioInfo"),
            Intent("android.intent.action.MAIN").setClassName("com.android.phone","com.android.phone.settings.RadioInfo"),
            Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS),
            Intent(Settings.ACTION_WIRELESS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for(it in intents) try {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(it)
            Toast.makeText(this,"اختر Preferred network type: "+mode+" إن ظهر الخيار",Toast.LENGTH_LONG).show();return
        } catch(_:Exception) {}
        Toast.makeText(this,"إعدادات نوع الشبكة غير متاحة من الشركة المصنّعة",Toast.LENGTH_LONG).show()
    }

    private fun refresh() {
        val granted=ActivityCompat.checkSelfPermission(this,Manifest.permission.READ_PHONE_STATE)==PackageManager.PERMISSION_GRANTED
        try {
            val operator=tm.networkOperatorName?.takeIf{it.isNotBlank()} ?: "غير معروف"
            val carrier=tm.simOperatorName?.takeIf{it.isNotBlank()} ?: "غير معروف"
            val simState=when(tm.simState){TelephonyManager.SIM_STATE_READY->"جاهزة";TelephonyManager.SIM_STATE_ABSENT->"غير موجودة";TelephonyManager.SIM_STATE_PIN_REQUIRED->"تتطلب PIN";else->"غير معروفة"}
            val net=networkName(tm.dataNetworkType)
            val sig=if(Build.VERSION.SDK_INT>=28) tm.signalStrength?.level?.let{it.toString()+"/4"} ?: "غير متاح" else "غير مدعوم"
            info.text="الشركة: "+Build.MANUFACTURER+"\nالطراز: "+Build.MODEL+"\nAndroid: "+Build.VERSION.RELEASE+" (API "+Build.VERSION.SDK_INT+")\nالمشغل: "+operator+"\nمشغل SIM: "+carrier+"\nحالة SIM: "+simState+"\nنوع البيانات: "+net+"\nمستوى الإشارة: "+sig+"\nشرائح نشطة: "+sims.size+"\nإذن الهاتف: "+if(granted) "ممنوح" else "غير ممنوح"
            check.text="✓ يعمل دون Root\n✓ فحص إصدار Android والشركة المصنعة\n"+(if(granted)"✓ إذن قراءة حالة الهاتف ممنوح" else "• امنح إذن حالة الهاتف لقراءة معلومات SIM")+
                "\n• خيارات الشبكة تعتمد على واجهة الشركة المصنعة\n• لا يمكن لتطبيق عادي ضمان فرض 2G/3G/4G/5G على كل الأجهزة"
        } catch(_:SecurityException) { info.text="يلزم منح إذن قراءة حالة الهاتف.";check.text="الإذن غير متاح." }
        catch(_:Exception) { info.text="تعذر قراءة بعض معلومات الهاتف.";check.text="قد تكون بعض المعلومات محمية من النظام." }
    }

    override fun onRequestPermissionsResult(r:Int,p:Array<out String>,g:IntArray) {
        super.onRequestPermissionsResult(r,p,g)
        if(r==41) { loadSims();refresh() }
    }
    private fun networkName(t:Int):String = when(t) {
        TelephonyManager.NETWORK_TYPE_GPRS,TelephonyManager.NETWORK_TYPE_EDGE,TelephonyManager.NETWORK_TYPE_CDMA,TelephonyManager.NETWORK_TYPE_1xRTT,TelephonyManager.NETWORK_TYPE_IDEN,TelephonyManager.NETWORK_TYPE_GSM -> "2G"
        TelephonyManager.NETWORK_TYPE_UMTS,TelephonyManager.NETWORK_TYPE_EVDO_0,TelephonyManager.NETWORK_TYPE_EVDO_A,TelephonyManager.NETWORK_TYPE_HSDPA,TelephonyManager.NETWORK_TYPE_HSUPA,TelephonyManager.NETWORK_TYPE_HSPA,TelephonyManager.NETWORK_TYPE_EVDO_B,TelephonyManager.NETWORK_TYPE_EHRPD,TelephonyManager.NETWORK_TYPE_HSPAP,TelephonyManager.NETWORK_TYPE_TD_SCDMA -> "3G"
        TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
        TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
        TelephonyManager.NETWORK_TYPE_IWLAN -> "IWLAN"
        else -> "غير محدد ("+t+")"
    }
}
