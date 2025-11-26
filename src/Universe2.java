public class Universe2 {
    private static final int RADIUS = 5;
    private static final int DIAMETER = RADIUS * 2;
    private static final int R_SMOOTH = 2;
    private static final float MIN_R = 0.01f;
    private static final boolean WRAP = true;

    private static final int NUM_TYPES = 256;
    private static final int MAX_ATTRACT = 9999;
    private static final int MIN_ATTRACT = -9999;
    private static final int NUM_PARTICLES = 20;

    private int numParticles;
    private short[][] attract;
    private short[][] minr;
    private short[][] maxr;
    private short[] particles;
    private float[] x;
    private float[] y;
    private float[] vx;
    private float[] vy;

    private int width;
    private int height;

    public Universe2(int numParticles, int width, int height) {
        this.numParticles = numParticles;
        this.width = width;
        this.height = height;

        init();
    }

    private void init() {
        attract = new short[NUM_TYPES][NUM_TYPES];
        for (int x = 0; x < NUM_TYPES; x++) {
            for (int y = 0; y < NUM_TYPES; y++) {
                attract[x][y] = (short) ((Math.random() * (MAX_ATTRACT - MIN_ATTRACT + 2)) - 9999);
            }
        }

        for (int p = 0; p < NUM_PARTICLES; p++) {
            particles[p] = (short) (Math.random() * (NUM_TYPES + 1));
        }
    }

    public void step() {
        for (int p = 0; p < NUM_PARTICLES; p++) {
            for (int q = 0; q < NUM_PARTICLES; q++) {
                // Get deltas
                float dx = x[q] - x[p];
                float dy = y[q] - y[p];
                if (WRAP) {
                    if (dx > width * 0.5f) {
                        dx -= width;
                    } else if (dx < -width * 0.5f) {
                        dx += width;
                    }
                    if (dy > height * 0.5f) {
                        dy -= width;
                    } else if (dy < -height * 0.5f) {
                        dy += width;
                    }
                }

                // Get distance squared
                final float r2 = dx * dx + dy * dy;
                if (r2 > maxr[p][q] * maxr[p][q] || r2 < MIN_R) {
                    continue;
                }
            }
        }
    }
}
