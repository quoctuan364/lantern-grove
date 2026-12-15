package dev.lanterngrove.play
import org.junit.Test
import org.junit.Assert.*
class RoundTest {
    @Test fun needsRelease() {
        val r = Round()
        repeat(80) { r.sample(it*100L,true,false) }
        assertEquals(0,r.lights)
        repeat(5) { r.sample(8000+it*100L,false,true) }
        repeat(80) { r.sample(9000+it*100L,true,false) }
        assertEquals(1,r.lights)
    }
    @Test fun missingFramesDisarm() {
        val r=Round()
        r.sample(0,false,true); r.sample(400,false,true)
        r.sample(500,true,false); r.sample(2400,true,false)
        assertFalse(r.armed); assertEquals(0,r.lights)
    }
    @Test fun fiveLanterns() {
        val r=Round()
        repeat(8) { i ->
            val t=i*2000L
            r.sample(t,false,true); r.sample(t+400,false,true)
            r.sample(t+500,true,false); r.sample(t+1200,true,false)
        }
        assertEquals(5,r.lights)
    }
}
