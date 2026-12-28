package dev.couchcraft.render;

public final class MipCacheTest {
    private static class Sprite implements MipCache.Entry {
        long time;
        int releases;
        Sprite(long time) { this.time = time; }
        public long lastUpload() { return time; }
        public long discardCopies() { releases++; return 1024*1024; }
    }

    public static void main(String[] args) throws InterruptedException {
        long now = System.nanoTime();
        Sprite hot = new Sprite(now), closed = new Sprite(0);
        Sprite old = new Sprite(now-700_000_000_000L), second = new Sprite(old.time);
        MipCache.add(hot);
        MipCache.add(closed);
        MipCache.add(old);
        MipCache.add(second);
        MipCache.tick();
        if (old.releases + second.releases > 1) throw new AssertionError("budget");
        for (int i=0; i<5; i++) {
            Thread.sleep(55);
            MipCache.tick();
        }
        if (hot.releases!=0 || closed.releases!=0 || old.releases!=1 || second.releases!=1)
            throw new AssertionError("lifetime");
    }
}
