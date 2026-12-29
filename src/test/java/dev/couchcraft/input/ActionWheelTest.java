package dev.couchcraft.input;

public final class ActionWheelTest {
    public static void main(String[] args) {
        for(float axis:new float[]{-1f,1f}){
            if(!ActionWheel.waitingForCenter(0,axis,0,.16f)
                || !ActionWheel.waitingForCenter(999_999_999L,0,axis,.16f)
                || ActionWheel.waitingForCenter(1_000_000_000L,axis,0,.16f)
                || ActionWheel.waitingForCenter(10_000_000L,.16f,-.15f,.16f))
                throw new AssertionError("Wheel release must end at centre or after one second");
        }
        if (ActionWheel.sector(0, 0,9) != -1 || ActionWheel.sector(.2f, -.2f,8) != -1)
            throw new AssertionError("Stick drift must cancel");
        if(ActionWheel.nextPage(0,-1)!=2 || ActionWheel.nextPage(2,1)!=0)throw new AssertionError();
        for(int count:new int[]{8,9})for (int slot = 0; slot < count; slot++) {
            for (int offset : new int[]{-19, 0, 19}) {
                double a = Math.toRadians(360/count * slot + offset);
                int result = ActionWheel.sector((float)Math.sin(a), (float)-Math.cos(a),count);
                if (result != slot) throw new AssertionError(slot + " vs " + result);
            }
        }
    }
}
