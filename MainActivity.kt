package dev.lanterngrove.play

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.SystemClock
import android.text.InputType
import android.view.*
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.*
import androidx.lifecycle.lifecycleScope
import com.presagetech.smartspectra.CameraSelection
import com.presagetech.smartspectra.SmartSpectraSdk
import com.presagetech.smartspectra.proto.MetricTypesProto.MetricType
import com.presagetech.smartspectra.proto.MetricsProto.ExpressionType
import kotlinx.coroutines.*

class MainActivity: ComponentActivity() {
    private val sdk by lazy { SmartSpectraSdk.shared }
    private lateinit var key: EditText
    private lateinit var consent: CheckBox
    private lateinit var play: Button
    private lateinit var garden: Garden
    private lateinit var cue: TextView
    private lateinit var meter: TextView
    private lateinit var form: LinearLayout
    private var active=false
    private var starting: Job?=null
    private var tick: Job?=null
    private var inPermission=false
    private val ask=registerForActivityResult(ActivityResultContracts.RequestPermission()) { yes ->
        inPermission=false
        if(yes && consent.isChecked) begin() else cue.text="Camera permission required to play"
    }
    private fun label(s:String,size:Float,hex:String="#DBE9E9")=TextView(this).apply {
        text=s; textSize=size; setTextColor(Color.parseColor(hex)); gravity=Gravity.CENTER
        setPadding(0,7,0,7)
    }
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        val screen=LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#08172C"))
            gravity=Gravity.CENTER_HORIZONTAL
        }
        val margin=(16*resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(screen) { v,ins ->
            val b=ins.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(margin+b.left,b.top+margin,margin+b.right,b.bottom+margin/2);ins
        }
        screen.addView(label("L A N T E R N   G R O V E",20f,"#FFD698").apply {typeface=Typeface.SERIF})
        screen.addView(label("SMARTSPECTRA   /   EXPRESSIONS",11f,"#89DECF"))
        garden=Garden(this)
        screen.addView(garden,LinearLayout.LayoutParams(-1,0,1f))
        cue=label("Relax, then smile to light each lantern",17f)
        meter=label("CAMERA OFF",13f,"#89DECF")
        screen.addView(cue);screen.addView(meter)
        form=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        key=EditText(this).apply {
            hint="Your Presage API key";isSingleLine=true;isSaveEnabled=false
            inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            importantForAutofill=View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
            setTextColor(Color.WHITE);setHintTextColor(Color.LTGRAY)
        }
        consent=CheckBox(this).apply {
            isSaveEnabled=false
            text="I agree to front-camera expression processing with Presage. Internet required. No app recording or analytics. SDK telemetry off. Stop anytime."
            setTextColor(Color.WHITE);textSize=14f
        }
        form.addView(key);form.addView(consent);screen.addView(form)
        play=Button(this).apply {
            text="Start with camera";setBackgroundColor(Color.parseColor("#91E3CB"))
            setTextColor(Color.parseColor("#08172C"))
            setOnClickListener {
                if(active) end("Session stopped")
                else if(!consent.isChecked || key.text.isBlank()) cue.text="Enter your key and consent to play"
                else if(checkSelfPermission(Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED) begin()
                else {inPermission=true;ask.launch(Manifest.permission.CAMERA)}
            }
        }
        screen.addView(play,LinearLayout.LayoutParams(-1,-2))
        setContentView(screen)
    }
    private fun begin() {
        if(active)return
        WindowCompat.getInsetsController(window, key).hide(WindowInsetsCompat.Type.ime())
        val token=key.text.toString().trim()
        key.text.clear();form.visibility=View.GONE
        val round=Round();garden.round=round
        active=true;play.text="Stop camera";cue.text="Look toward the front camera"
        meter.text="CONNECTING"
        starting=lifecycleScope.launch {
            yield()
            try {
                sdk.config.enableTelemetry=false
                sdk.config.apiKey=token
                sdk.config.imageOutputEnabled=false
                sdk.config.requestedMetrics=listOf(MetricType.EXPRESSIONS)
                sdk.useCamera(CameraSelection.Front)
                sdk.start()
                if(!active)return@launch
                var first=true
                sdk.metrics.observe(this@MainActivity) { m ->
                    if(!active || m==null || !m.hasFace())return@observe
                    val top=m.face.expressionList.lastOrNull()?.scoresList
                        ?.filter { it.confidence>0f }?.maxByOrNull { it.confidence } ?: return@observe
                    val smile=top.type==ExpressionType.HAPPY
                    val neutral=top.type==ExpressionType.NEUTRAL
                    if(first){first=false;return@observe}
                    round.sample(SystemClock.elapsedRealtime(),smile,neutral)
                    meter.text="LIVE   /   "+(if(smile)"SMILE" else if(neutral)"NEUTRAL" else "OTHER")+
                        "    •    "+(round.progress*100).toInt()+"% HOLD"
                    cue.text=if(round.armed)"Smile to light the next lantern" else "Relax your expression to recharge"
                    if(round.lights==5)end("Dawn! All five lanterns are glowing.")
                }
                sdk.error.observe(this@MainActivity) { e -> if(active && e!=null)end("Check connection, lighting and key") }
                tick=lifecycleScope.launch {
                    val start=SystemClock.elapsedRealtime()
                    while(active) {
                        delay(300)
                        if(!active)break
                        val now=SystemClock.elapsedRealtime()
                        if(now-start>120000){ end("Time is up. Camera stopped.");break }
                        if(round.stale(now)){
                            round.clearSignal();meter.text="WAITING FOR SIGNAL";cue.text="Face the camera in even light"
                        }
                    }
                }
            } catch(e:CancellationException){throw e}
            catch(e:Exception){end("Could not start. Check key and network.")}
        }
    }
    private fun end(message:String) {
        if(!active)return
        active=false;tick?.cancel();play.isEnabled=false
        sdk.metrics.removeObservers(this);sdk.error.removeObservers(this)
        cue.text=message;meter.text="STOPPING";consent.isChecked=false
        lifecycleScope.launch {
            starting?.join()
            val stopped=runCatching { sdk.stop() }.isSuccess
            meter.text=if(stopped)"CAMERA OFF" else "STOP FAILED • CLOSE APP"
            play.text="Start with camera";form.visibility=View.VISIBLE;play.isEnabled=stopped
        }
    }
    override fun onPause() {
        if(!inPermission && active)end("Paused. Start again when ready.")
        super.onPause()
    }
}
