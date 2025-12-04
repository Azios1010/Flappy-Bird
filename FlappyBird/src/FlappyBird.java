import java.awt.Color;
import java.awt.Dimension;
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

public class FlappyBird extends JPanel implements KeyListener {
	
	int boardWidth = 360;
	int boardHeight = 640;
	
	Image flappyBird;
	Image flappyBirdBg;
	Image bottomPipe;
	Image topPipe;
	
	int birdX = boardWidth / 8;
	int birdY = boardHeight / 2;
	int birdWidth = 34;
	int birdHeight = 24;
	
	class Bird {
		int x = birdX;
		int y = birdY;
		int width = birdWidth;
		int height = birdHeight;
		Image img;
		
		Bird(Image img) {
			this.img = img;
		}
	}
	
	Bird bird;
	
	int pipeX = boardWidth;
	int pipeY = 0;
	int pipeWidth = 64;
	int pipeHeight = 512;
	
	class Pipe {
		int x = pipeX;
		int y = pipeY;
		int width = pipeWidth;
		int height = pipeHeight;
		Image img;
		boolean passed = false;
		
		Pipe(Image img) {
			this.img = img;
		}
	}
	
	//game loop
	Timer gameLoop;
	Timer placePipes;
	
	int velocityY = 0;
	int velocityX = -4;
	int gravity = 1;
	
	ArrayList<Pipe> pipes;
	Random random;
	
	boolean gameOver = false;
	int score = 0;
	
	public FlappyBird() {
		setPreferredSize(new Dimension(boardWidth, boardHeight));
		setBackground(Color.blue);
		addKeyListener(this);
		setFocusable(true);
		
		//load Image 
		flappyBird = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();
		flappyBirdBg = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
		bottomPipe = new ImageIcon(getClass().getResource("./bottompipe.png")).getImage();
		topPipe = new ImageIcon(getClass().getResource("./toppipe.png")).getImage();
		
		bird = new Bird(flappyBird);
		
		pipes = new ArrayList<>();
		placePipes = new Timer();
		placePipes.scheduleAtFixedRate(new TimerTask() {
			
			@Override
			public void run() {
				placePipe();
			}
		}, 0, 1500);
		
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
	
	public void placePipe() {
		int randomPipeY = (int) (pipeY - pipeHeight / 4 - Math.random() * pipeHeight / 2);
		Pipe top = new Pipe(topPipe);
		top.y = randomPipeY;
		pipes.add(top);
		
		int openSpace = boardHeight / 4;
		int botPipeY = top.y + pipeHeight + openSpace;
		Pipe bot = new Pipe(bottomPipe);
		bot.y = botPipeY;
		pipes.add(bot);
	}
	
	boolean collision(Bird a, Pipe b) {
		return a.x < b.x + b.width &&   
	           a.x + a.width > b.x && 
	           a.y < b.y + b.height &&  
	           a.y + a.height > b.y; 
				
	}
	
	public void move() {
		velocityY += gravity;
		bird.y += velocityY;
		
		bird.y = Math.max(bird.y, 0);
		
		for (Pipe pipe : pipes) {
			pipe.x += velocityX;
			
			if(!pipe.passed && bird.x > pipe.x + pipe.width) {
				pipe.passed = true;
				score++;
			}
			
			if(collision(bird, pipe)) {
				gameOver = true;
			}
			
			if(bird.y > boardHeight) {
				gameOver = true;
			}
		}
	}
	
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		draw(g);
	}
	
	public void draw(Graphics g) {
		// draw background
		g.drawImage(flappyBirdBg, 0, 0, boardWidth, boardHeight, null);
		
		//bird
		g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);
		
		//pipe
		for (Pipe pipe : pipes) {
			g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
		}
	}


	@Override
	public void keyTyped(KeyEvent e) {}

	@Override
	public void keyPressed(KeyEvent e) {
		if(e.getKeyCode() == KeyEvent.VK_SPACE) {
			velocityY = -9;
		}
		
	}

	@Override
	public void keyReleased(KeyEvent e) {}
}
