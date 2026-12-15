package dev.lanterngrove.play

import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.view.View
import kotlin.math.*

class Garden(context: Context): View(context) {
    var round=Round()
    private val p=Paint(Paint.ANTI_ALIAS_FLAG)
    private val stars=List(62) { i -> PointF((i*211%360).toFloat(),(i*i*37%247).toFloat()) }
    private fun paint(c:String) {p.shader=null;p.color=Color.parseColor(c);p.style=Paint.Style.FILL}
    override fun onDraw(c:Canvas) {
        super.onDraw(c)
        if(width==0 || height==0)return
        val s=min(width/360f,height/390f)
        c.save()
        c.translate((width-360*s)/2,(height-390*s)/2)
        c.scale(s,s)
        val t=SystemClock.uptimeMillis()/1000.0
        p.shader=LinearGradient(0f,0f,0f,390f,intArrayOf(0xff08172c.toInt(),0xff244163.toInt(),0xff13565b.toInt(),0xff08172c.toInt()),null,Shader.TileMode.CLAMP)
        c.drawRoundRect(0f,0f,360f,390f,22f,22f,p)
        stars.forEachIndexed { i,v ->
            paint("#FFECCC");p.alpha=(125+88*sin(i+t)).toInt()
            c.drawCircle(v.x,v.y,if(i%4==0)1.35f else .75f,p)
        }
        paint("#FFE6AE");c.drawCircle(275f,69f,31f,p)
        paint("#152A46");c.drawCircle(264f,60f,29f,p)
        for(i in 0..2) {
            paint(listOf("#284965","#193A51","#102F3D")[i])
            val hill=Path()
            hill.moveTo(0f,277f)
            for(x in 0..360 step 3)hill.lineTo(x.toFloat(),196f+30*i+22f*sin(x*.021f+i*2)+10f*cos(x*.042f))
            hill.lineTo(360f,278f);hill.close();c.drawPath(hill,p)
        }
        for(i in 0..43) {
            paint("#6ACCC3");p.alpha=75;p.strokeWidth=1.4f
            val x=(i*67%325).toFloat();val y=282f+(i*41%99)
            c.drawLine(x,y,x+8+6*sin(t+i).toFloat(),y,p)
        }
        val anchors=floatArrayOf(34f,107f,180f,253f,326f)
        val heights=floatArrayOf(140f,103f,168f,131f,183f)
        for(i in 0..4) {
            val lit=i<round.lights
            val x=anchors[i];val y=heights[i]+4*sin(t*1.8+i).toFloat()-(if(lit) 49f else 0f)
            if(lit) {
                p.shader=RadialGradient(x,y,56f,0xAAFFA144.toInt(),0x00ffcc88,Shader.TileMode.CLAMP)
                c.drawCircle(x,y,56f,p)
                for(j in 0..9) {
                    paint("#FFCF77");p.alpha=170-13*j;p.strokeWidth=2f
                    val dx=sin(t*3+j+i).toFloat()*5f
                    c.drawLine(x-9+dx,290f+j*7,x+9+dx,290f+j*7,p)
                }
            }
            paint(if(lit)"#FF9466" else "#356081")
            c.drawRoundRect(x-21,y-25,x+21,y+25,13f,13f,p)
            paint(if(lit)"#FFDF81" else "#52799A")
            c.drawOval(x-14,y-25,x+14,y+25,p)
            paint(if(lit)"#FFF5C1" else "#89ACC2")
            c.drawOval(x-6,y-23,x+6,y+23,p)
            paint("#0F2335")
            for(d in listOf(-26f,21f))c.drawRoundRect(x-13,y+d,x+13,y+d+6,3f,3f,p)
            paint(if(lit)"#FF9165" else "#80A5B7");p.strokeWidth=2f
            c.drawLine(x,y+27,x,y+39,p)
            c.drawCircle(x,y+41,3.3f,p)
            if(i==round.lights) {
                paint("#96FFE2");p.style=Paint.Style.STROKE;p.strokeWidth=2f
                c.drawArc(x-28,y-33,x+28,y+33,-90f,360f*max(.02f,round.progress),false,p)
            }
        }
        paint("#BFF8EA");p.textSize=11f;p.typeface=Typeface.DEFAULT_BOLD
        c.drawText("LIGHTS    "+round.lights+" / 5",18f,28f,p)
        
        c.restore()
        postInvalidateDelayed(32)
    }
}
