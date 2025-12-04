import javax.swing.JFrame;

public class Main {

	public static void main(String[] args) {
		int columnCount = 16, rowCount = 16;
		int tileSize = 32;
		int boardWidth = rowCount * tileSize, boardHeight = columnCount * tileSize;
		
		JFrame frame = new JFrame("Space Invaders");
		
		frame.setSize(boardWidth, boardHeight);
		frame.setVisible(true);
		frame.setResizable(false);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		SpaceInvaders spaceInvadersGame = new SpaceInvaders();
		frame.add(spaceInvadersGame);
		frame.pack();
		
		spaceInvadersGame.requestFocus();
	}

}
