import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class Universe {
	private static float RADIUS = 5.0f;
	private static float DIAMETER = 2.0f * RADIUS;
	private static float R_SMOOTH = 2.0f;

	private float centreX;
	private float centreY;
	private boolean wrap;

	private int numTypes;
	private Color[] colour;
	private float[][] attract;
	private float[][] minr;
	private float[][] maxr;
	
	private int numParticles;
	private List<Particle> particles;
	private int gridWidth;
	private int gridHeight;
	private float width;
	private float height;
	private List<Set<Particle>> grid;

	private float attractMean;
	private float attractStd;
	private float minrLower;
	private float minrUpper;
	private float maxrLower;
	private float maxrUpper;
	private float friction;
	private boolean flatForce;

	public Universe(int numTypes, int numParticles, int width, int height) {
		this.numTypes = numTypes;
		this.numParticles = numParticles;
		setPopulation();
		
		gridWidth = width / 10;
		gridHeight = height / 10;
		grid = new ArrayList<>();
		for (int i = 0; i < gridWidth; i++) {
			for (int j = 0; j < gridHeight; j++) {
				grid.add(new HashSet<>());
			}
		}
		
		this.width = width;
		this.height = height;
		centreX = width * 0.5f;
		centreY = height * 0.5f;
		wrap = true;
		attractMean = 0.0f;
		attractStd = 0.0f;
		minrLower = 0.0f;
		minrUpper = 0.0f;
		maxrLower = 0.0f;
		maxrUpper = 0.0f;
		friction = 0.0f;
		flatForce = false;
	}

	public void reSeed(float attractMean, float attractStd, float minrLower, float minrUpper, float maxrLower,
			float maxrUpper, float friction, boolean flatForce) {
		this.attractMean = attractMean;
		this.attractStd = attractStd;
		this.minrLower = minrLower;
		this.minrUpper = minrUpper;
		this.maxrLower = maxrLower;
		this.maxrUpper = maxrUpper;
		this.friction = friction;
		this.flatForce = flatForce;
		setRandomTypes();
		setRandomParticles();
	}

	public void setPopulation() {
		colour = new Color[numTypes];
		attract = new float[numTypes][numTypes];
		minr = new float[numTypes][numTypes];
		maxr = new float[numTypes][numTypes];
		particles = new ArrayList<>(numParticles);
	}

	public void setRandomTypes() {
		Random randAttr = new Random();
		Random randMinr = new Random();
		Random randMaxr = new Random();
		for (int i = 0; i < attract.length; i++) {
			colour[i] = Color.getHSBColor((float) i / attract.length, 1.0f, (float) (i % 2) * 0.5f + 0.5f);
			for (int j = 0; j < attract.length; j++) {
				if (i == j) {
					attract[i][j] = -((float) randAttr.nextGaussian() * attractStd + attractMean);
					minr[i][j] = DIAMETER;
				} else {
					attract[i][j] = (float) randAttr.nextGaussian() * attractStd + attractMean;
					minr[i][j] = Math.max((minrUpper - minrLower) * randMinr.nextFloat() + minrLower, DIAMETER);
				}
				maxr[i][j] = Math.max((maxrUpper - maxrLower) * randMaxr.nextFloat() + maxrLower, minr[i][j]);

				// Keep radii symmetric
				maxr[j][i] = maxr[i][j];
				minr[j][i] = minr[i][j];
			}
		}
		
		/*
		attract = new float[][] {
			{-0.0168f,0.0613f,0.0517f,-0.0414f,-0.0416f,0.0429f,-0.0026f,-0.0065f,-0.0077f,-0.0589f,0.0135f,0.0363f},
			{-0.0265f,-0.0171f,-0.0258f,-0.0134f,-0.0210f,0.0162f,-0.0118f,-0.0029f,-0.0285f,0.0682f,-0.0135f,0.0453f},
			{0.0172f,-0.0019f,-0.0154f,-0.0354f,-0.0317f,0.0038f,-0.0882f,0.0302f,-0.0024f,-0.0139f,-0.0920f,-0.0067f},
			{-0.0477f,-0.0051f,-0.0750f,-0.0296f,-0.0496f,-0.0066f,-0.0624f,-0.0487f,0.0100f,0.0602f,-0.0019f,-0.0471f},
			{0.0158f,-0.0368f,-0.0718f,0.0142f,-0.0155f,-0.0386f,0.0715f,0.0121f,0.0597f,0.0400f,0.0097f,-0.0528f},
			{0.0297f,-0.0373f,0.0108f,0.0039f,-0.0828f,-0.0598f,-0.0023f,-0.0100f,0.0060f,0.0366f,0.0156f,0.0402f},
			{-0.0264f,-0.0810f,-0.0510f,0.0460f,0.0920f,-0.0372f,-0.0052f,-0.0040f,-0.0009f,-0.0011f,-0.0272f,-0.0133f},
			{-0.0160f,0.0196f,-0.0178f,0.0478f,-0.0651f,-0.0343f,-0.0487f,-0.0064f,-0.0489f,-0.0643f,-0.0494f,0.0444f},
			{-0.0308f,0.0595f,-0.0273f,0.0620f,-0.0024f,-0.0339f,-0.0421f,0.0472f,-0.0079f,-0.0716f,0.0762f,-0.0657f},
			{0.0527f,0.0083f,0.0401f,0.0301f,-0.0088f,-0.0027f,-0.0734f,-0.0632f,-0.0234f,-0.0004f,-0.0031f,-0.0479f},
			{0.0236f,-0.0935f,-0.0120f,-0.0627f,0.0266f,-0.0222f,-0.0014f,0.0385f,0.0484f,0.0271f,-0.0633f,-0.0097f},
			{-0.0054f,0.0337f,0.0029f,-0.0691f,-0.0034f,-0.0537f,-0.0787f,0.0529f,0.0427f,0.0502f,-0.0109f,-0.0166f}
		};
		
		minr = new float[][] {
			{10.0000f,13.3701f,18.4094f,12.7118f,10.7328f,10.0000f,14.7433f,10.0000f,10.0000f,19.9507f,10.0000f,15.0821f},
			{13.3701f,10.0000f,10.0000f,12.7252f,10.0000f,14.4365f,13.0823f,10.0000f,16.1902f,10.0000f,12.8351f,10.4696f},
			{18.4094f,10.0000f,10.0000f,10.0000f,12.4638f,10.0000f,12.9684f,16.0645f,10.0000f,10.0000f,10.5742f,10.0000f},
			{12.7118f,12.7252f,10.0000f,10.0000f,15.0143f,18.1083f,10.0000f,16.1208f,17.0770f,16.7219f,10.0000f,17.2975f},
			{10.7328f,10.0000f,12.4638f,15.0143f,10.0000f,16.9456f,10.0000f,10.9557f,10.0000f,10.0000f,10.0000f,10.0000f},
			{10.0000f,14.4365f,10.0000f,18.1083f,16.9456f,10.0000f,18.4946f,10.2666f,16.5732f,12.2477f,15.2720f,12.6362f},
			{14.7433f,13.0823f,12.9684f,10.0000f,10.0000f,18.4946f,10.0000f,10.9353f,10.0000f,18.9975f,18.2669f,10.0000f},
			{10.0000f,10.0000f,16.0645f,16.1208f,10.9557f,10.2666f,10.9353f,10.0000f,10.0000f,10.0000f,10.0000f,10.0000f},
			{10.0000f,16.1902f,10.0000f,17.0770f,10.0000f,16.5732f,10.0000f,10.0000f,10.0000f,10.0000f,10.0000f,19.4036f},
			{19.9507f,10.0000f,10.0000f,16.7219f,10.0000f,12.2477f,18.9975f,10.0000f,10.0000f,10.0000f,10.0000f,19.7896f},
			{10.0000f,12.8351f,10.5742f,10.0000f,10.0000f,15.2720f,18.2669f,10.0000f,10.0000f,10.0000f,10.0000f,10.5119f},
			{15.0821f,10.4696f,10.0000f,17.2975f,10.0000f,12.6362f,10.0000f,10.0000f,19.4036f,19.7896f,10.5119f,10.0000f}
		};
		
		maxr = new float[][] {
			{25.8436f,28.5939f,45.1745f,12.7118f,54.3762f,53.3011f,52.2228f,43.2474f,38.2163f,21.9316f,29.9572f,40.6664f},
			{28.5939f,32.7094f,53.9073f,12.7252f,11.3152f,14.4365f,37.1197f,55.0603f,27.3687f,52.0709f,26.7603f,24.4071f},
			{45.1745f,53.9073f,40.0998f,58.8208f,32.0249f,14.7562f,42.6921f,52.8661f,17.3300f,52.6130f,48.3378f,49.3273f},
			{12.7118f,12.7252f,58.8208f,11.5661f,52.3503f,29.9741f,18.5577f,39.6290f,25.2386f,35.6514f,16.0709f,43.4552f},
			{54.3762f,11.3152f,32.0249f,52.3503f,53.9814f,48.7758f,42.9585f,40.0143f,57.1727f,15.9781f,54.8399f,18.1103f},
			{53.3011f,14.4365f,14.7562f,29.9741f,48.7758f,30.3827f,36.3991f,18.8331f,45.9608f,57.3530f,54.7096f,49.2945f},
			{52.2228f,37.1197f,42.6921f,18.5577f,42.9585f,36.3991f,17.7996f,32.0059f,20.7176f,29.8219f,42.5681f,26.2216f},
			{43.2474f,55.0603f,52.8661f,39.6290f,40.0143f,18.8331f,32.0059f,12.3441f,45.9793f,53.9975f,28.0648f,17.9324f},
			{38.2163f,27.3687f,17.3300f,25.2386f,57.1727f,45.9608f,20.7176f,45.9793f,11.1440f,56.8239f,10.1989f,39.8965f},
			{21.9316f,52.0709f,52.6130f,35.6514f,15.9781f,57.3530f,29.8219f,53.9975f,56.8239f,16.3650f,55.5031f,42.4270f},
			{29.9572f,26.7603f,48.3378f,16.0709f,54.8399f,54.7096f,42.5681f,28.0648f,10.1989f,55.5031f,19.0585f,59.0761f},
			{40.6664f,24.4071f,49.3273f,43.4552f,18.1103f,49.2945f,26.2216f,17.9324f,39.8965f,42.4270f,59.0761f,11.0404f}

		};
		*/
	}

	public void setRandomParticles() {
		Random randType = new Random();
		Random randUni = new Random();
		Random randNorm = new Random();
		for (int i = 0; i < numParticles; i++) {
			Particle p = new Particle();
			p.type = randType.nextInt(numTypes);
			p.colour = colour[p.type];
			p.x = (randUni.nextFloat() * 0.5f + 0.25f) * width;
			p.y = (randUni.nextFloat() * 0.5f + 0.25f) * height;
			p.vx = (float) randNorm.nextGaussian() * 0.2f;
			p.vy = (float) randNorm.nextGaussian() * 0.2f;
			particles.add(p);
			
			int index = (int)(p.x/10) + (int)(p.y/10) * gridWidth;
			grid.get(index).add(p);
		}
	}

	public void step() {
		for (int i = 0; i < numParticles; i++) {
			// Current particle
			Particle p = particles.get(i);

			// Interactions
			for (int j = 0; j < numParticles; j++) {
				if (i == j) {
					continue;
				}
				// Other particle
				final Particle q = particles.get(j);

				// Get deltas
				float dx = q.x - p.x;
				float dy = q.y - p.y;
				if (wrap) {
					if (dx > width * 0.5f) {
						dx -= width;
					} else if (dx < -width * 0.5f) {
						dx += width;
					}
					if (dy > height * 0.5f) {
						dy -= height;
					} else if (dy < -height * 0.5f) {
						dy += height;
					}
				}

				// Get distance squared
				final float r2 = dx * dx + dy * dy;
				final float minr = this.minr[p.type][q.type];
				final float maxr = this.maxr[p.type][q.type];

				if (r2 > maxr * maxr || r2 < 0.01f) {
					continue;
				}

				// Normalise displacement
				final float r = (float) Math.sqrt(r2);
				dx /= r;
				dy /= r;

				// Calculate force
				float f = 0.0f;
				if (r > minr) {
					if (flatForce) {
						f = attract[p.type][q.type];
					} else {
						final float numer = 2.0f * Math.abs(r - 0.5f * (maxr + minr));
						final float denom = maxr - minr;
						f = attract[p.type][q.type] * (1.0f - numer / denom);
					}
				} else {
					f = R_SMOOTH * minr * (1.0f / (minr + R_SMOOTH) - 1.0f / (r + R_SMOOTH));
				}

				// Apply force
				p.vx += f * dx;
				p.vy += f * dy;
			}
		}

		// Update position
		for (int i = 0; i < numParticles; i++) {
			// Current particle
			Particle p = particles.get(i);

			// Update position and velocity
			p.x += p.vx;
			p.y += p.vy;
			p.vx *= (1.0f - friction);
			p.vy *= (1.0f - friction);

			// Check for wall collisions
			if (wrap) {
				if (p.x < 0) {
					p.x += width;
				} else if (p.x >= width) {
					p.x -= width;
				}
				if (p.y < 0) {
					p.y += height;
				} else if (p.y >= height) {
					p.y -= height;
				}
			} else {
				if (p.x <= DIAMETER) {
					p.vx = -p.vx;
					p.x = DIAMETER;
				} else if (p.x >= width - DIAMETER) {
					p.vx = -p.vx;
					p.x = width - DIAMETER;
				}
				if (p.y <= DIAMETER) {
					p.vy = -p.vy;
					p.y = DIAMETER;
				} else if (p.y >= height - DIAMETER) {
					p.vy = -p.vy;
					p.y = height - DIAMETER;
				}
			}
		}
	}

	public void draw(Graphics2D g2) {
		final float r = RADIUS;
		for (int i = 0; i < numParticles; i++) {
			final Particle p = particles.get(i);
			final float x = p.x - r;
			final float y = p.y - r;
			g2.setColor(p.colour);
			g2.fillOval(Math.round(x), Math.round(y), Math.round(r+r), Math.round(r+r));
		}
	}

	class Particle {
		public Color colour;
		public int type;
		public float x;
		public float y;
		public float vx;
		public float vy;
	}
}