import java.awt.Color;
import java.awt.DisplayMode;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferStrategy;

public class Main extends Frame implements KeyListener {
	private static final String TITLE = "Particle Life";
	private static final int BUFFERS = 2;
	
	private int width;
	private int height;
	
	public static void main(String[] args) {
		GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
		GraphicsDevice device = env.getDefaultScreenDevice();
		
		Main program = new Main(device);
	}
	
	public Main(GraphicsDevice device) {
		super(TITLE, device.getDefaultConfiguration());
		
		try {
			DisplayMode dm = device.getDisplayMode();
			width = dm.getWidth();
			height = dm.getHeight();
			
			setUndecorated(true);
			setIgnoreRepaint(true);
			device.setFullScreenWindow(this);
			device.setDisplayMode(dm);
			
			createBufferStrategy(BUFFERS);
			BufferStrategy bufferStrategy = getBufferStrategy();
			
			addKeyListener(this);
			
			// Setup game
			Universe universe = new Universe(100, 1000, width, height);
			universe.reSeed(-0.01f, 0.04f, 0.0f, 20.0f, 10.0f, 60.0f, 0.05f, true);
			
			while (true) {
				for (int i = 0; i < BUFFERS; i++) {
					Graphics2D g = (Graphics2D)bufferStrategy.getDrawGraphics();
					g.setColor(Color.BLACK);
					g.fillRect(0, 0, width, height);
					g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					
					if (!bufferStrategy.contentsLost()) {
						long nanos = System.nanoTime();
						universe.step();
						float duration = (System.nanoTime() - nanos) / 1000000.0f;
						universe.draw(g);
						g.setColor(Color.WHITE);
						g.drawString(String.format("%1.2fms", duration), 10, 10);
						
						bufferStrategy.show();
						g.dispose();
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			device.setFullScreenWindow(null);
		}
	}
	
	// KeyListener methods
	public void keyTyped(KeyEvent ke)
	{
	}
	
	public void keyPressed(KeyEvent ke)
	{
		switch (ke.getKeyCode())
		{
			case KeyEvent.VK_ESCAPE :
				System.exit(0);
				break;
		}
	}
	
	public void keyReleased(KeyEvent ke)
	{
	}
}
