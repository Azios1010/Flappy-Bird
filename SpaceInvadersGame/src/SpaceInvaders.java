import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.ImageIcon;
import javax.swing.JPanel;


public class SpaceInvaders extends JPanel implements KeyListener {
	
	class Block {
		int x, y;
		int width, height;
		
		Image img;
		boolean alive = true;
		boolean used = false;
		
		Block(int x, int y, int width, int height, Image img) {
			this.x = x;
			this.y = y;
			this.width = width;
			this.height = height;
			this.img = img;
		}
	}
	int tileSize = 32;
	int columnCount = 16;
	int rowCount = 16;
	
	Image alienImage;
	Image alienCyanImage;
	Image alienMagentaImage;
	Image alienYellowImage;
	Image shipImage;
	
	ArrayList<Image> alienImages;
	
	int boardWidth = rowCount * tileSize;
	int boardHeight = columnCount * tileSize;
	
	//ship
	int shipWidth = tileSize * 2;
	int shipHeight = tileSize;
	int shipX = tileSize*columnCount/2 - tileSize;
	int shipY = boardHeight - tileSize*2;
	
	Block ship;
	
	int shipVelocityX = tileSize;
	
	ArrayList<Block> alienArray;
	int alienWidth = tileSize * 2;
	int alienHeight = tileSize;
	int alienX = tileSize;
	int alienY = tileSize;
	
	int alienRows = 2;
	int alienColumns = 3;
	int alienCount = 6;
	
	int alienVelocityX = 1;
	
	//bullet
	ArrayList<Block> bulletsArrayList;
	int bulletWidth = tileSize / 8;
	int bulletHeight = tileSize / 2;
	int bulletVelocityY = -10;
	
	boolean gameOver = false;
	int score = 0;
	
	//game loop
	Timer gameLoop;
	
	public SpaceInvaders() {
		setPreferredSize(new Dimension(boardWidth, boardHeight));
		setBackground(Color.black);
		setFocusable(true);
		addKeyListener(this);
		
		shipImage = new ImageIcon(getClass().getResource("./ship.png")).getImage();
		alienImage = new ImageIcon(getClass().getResource("./alien.png")).getImage();
		alienCyanImage = new ImageIcon(getClass().getResource("./alien-cyan.png")).getImage();
		alienMagentaImage = new ImageIcon(getClass().getResource("./alien-magenta.png")).getImage();
		alienYellowImage = new ImageIcon(getClass().getResource("./alien-yellow.png")).getImage();
		
		alienImages = new ArrayList<Image>();
		alienImages.add(alienImage);
		alienImages.add(alienCyanImage);
		alienImages.add(alienMagentaImage);
		alienImages.add(alienYellowImage);
		
		ship = new Block(shipX, shipY, shipWidth, shipHeight, shipImage);
		
		alienArray = new ArrayList<>();
		createAliens();
		
		bulletsArrayList = new ArrayList<>();
		
		gameLoop = new Timer();
		
		gameLoop.scheduleAtFixedRate(new TimerTask() {
			
			@Override
			public void run() {
				move();
				repaint();
				
				if(gameOver) {
					gameLoop.cancel();
				}
			}
		}, 0, 30);
	}
	
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		draw(g);
	}
	
	public void draw(Graphics g) {
		//ship
		g.drawImage(ship.img, ship.x, ship.y, ship.width, ship.height, null);
		
		//alien
		
		for (Block alien : alienArray) {
			if(alien.alive) {
				g.drawImage(alien.img, alien.x, alien.y, alien.width, alien.height, null);
			}
		}
		
		//bullet
		g.setColor(Color.white);
		for (Block bulletBlock : bulletsArrayList) {
			if(!bulletBlock.used) {
				g.fillRect(bulletBlock.x, bulletBlock.y, bulletBlock.width, bulletBlock.height);
			}
		}
		if(gameOver) {
			g.setColor(Color.red);
			Font font = new Font("Arial", Font.BOLD, 32);
			g.setFont(font);
			g.drawString("Game Over: " +  score, tileSize, tileSize);
		} else {
			g.setColor(Color.white);
			Font font = new Font("Arial", Font.PLAIN, 24);
			g.setFont(font);
			g.drawString("Score: " + score, tileSize - 10, tileSize - 10);
		}
	}
	
	public boolean collision(Block aBlock, Block bBlock) {
		return aBlock.x < bBlock.x + bBlock.width && 
				aBlock.x + aBlock.width > bBlock.x &&
				aBlock.y < bBlock.y + bBlock.height &&
				aBlock.y + aBlock.height > bBlock.y;
	}
	
	public void createAliens() {
		Random random = new Random();
		for (int i = 0; i < alienRows; i++) {
			for (int j = 0; j < alienColumns; j++) {
				int randomAlienImageIdx = random.nextInt(alienImages.size());
				Block alien = new Block(alienX + j * alienWidth,
						alienY + i * alienHeight, 
						alienWidth,
						alienHeight, 
						alienImages.get(randomAlienImageIdx));
				alienArray.add(alien);
			}
		}
	}
	
	public void move() {
		//alien
		for (Block alienBlock : alienArray) {
			if(alienBlock.alive) {
				alienBlock.x += alienVelocityX;
				
				if(alienBlock.x + alienBlock.width >= boardWidth || alienBlock.x <= 0) {
					alienVelocityX *= -2;
					alienBlock.x += alienVelocityX * 2;
					
					for (Block alien2Block : alienArray) {
						if(alien2Block.alive) {
							alien2Block.y += alienHeight;
						}
					}
				}
				
				if(alienBlock.y == ship.y) {
					gameOver = true;
				}
			}
		}
		
		//bullet
		
		for (Block bulletBlock : bulletsArrayList) {
			bulletBlock.y += bulletVelocityY;
			
			for (Block alienBlock : alienArray) {
				if(alienBlock.alive && !bulletBlock.used && collision(alienBlock, bulletBlock)) {
					alienBlock.alive = false;
					bulletBlock.used = true;
					--alienCount;
					score += 100;
				}
			}
		}
		
		while(bulletsArrayList.size() > 0 && (bulletsArrayList.get(0).used || bulletsArrayList.get(0).y < 0)) {
			bulletsArrayList.remove(0);
		}
		
		if(alienCount == 0) {
			score += 1000;
			alienColumns = Math.min(alienColumns + 1, columnCount / 2 - 2);
			alienRows = Math.min(alienRows + 1, rowCount - 6);
			alienArray.clear();
			bulletsArrayList.clear();
			alienCount = alienColumns * alienRows;
			createAliens();
		}
	}

	@Override
	public void keyTyped(KeyEvent e) {}

	@Override
	public void keyPressed(KeyEvent e) {
		if(gameOver) {
			if(e.getKeyCode() == KeyEvent.VK_R) {
				gameRestart();
			}
		}
		
		if(e.getKeyCode() == KeyEvent.VK_A && ship.x - shipVelocityX >= 0) {
			ship.x -= shipVelocityX;
		} else if(e.getKeyCode() == KeyEvent.VK_D && ship.x + shipVelocityX + ship.width <= boardWidth) {
			ship.x += shipVelocityX;
		} else if(e.getKeyCode() == KeyEvent.VK_SPACE) {
			Block bulletBlock = new Block(ship.x + shipWidth*15/32, ship.y, bulletWidth, bulletHeight, null);
			bulletsArrayList.add(bulletBlock);
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {}
	
	public void gameRestart() {
		score = 0;
		gameOver = false;
		alienCount = 6;
		alienArray.clear();
		bulletsArrayList.clear();
		createAliens();
		
		gameLoop = new Timer();
		
		gameLoop.scheduleAtFixedRate(new TimerTask() {
			
			@Override
			public void run() {
				move();
				repaint();
				if(gameOver) {
					gameLoop.cancel();
				}
			}
		}, 0, 30);
	}
}
