package model;

import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class SnakeFrame extends Frame{
	public static final int BLOCK_WIDTH = 12;
	public static final int BLOCK_HEIGHT = 12;
	public static final int ROW = 60;
	public static final int COL = 60;
	
	private int score = 0;
	
	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}
	
	private MyPaintThread paintThread = new MyPaintThread();

	private Image offScreenImage = null;
	
	private Snake snake = new Snake(this);
	
	private Egg egg = new Egg();
	
	private static SnakeFrame sf =null;
	
	private boolean isReady = true;
	private boolean isStarted = false;
	
	private JButton startButton;
	private JButton pauseButton;
	
	public static void main(String[] args) {
		sf = new SnakeFrame();
		sf.launch();
	}
	
	public void launch(){
		
		this.setTitle("Snake");
		this.setSize(ROW*BLOCK_HEIGHT + 15, COL*BLOCK_WIDTH + 40);
		this.setLocation(30, 40);
		this.setBackground(new Color(34, 139, 34));
		this.setLayout(null);
		
		this.addWindowListener(new WindowAdapter() {

			@Override
			public void windowClosing(WindowEvent e) {
				System.exit(0);
			}
			
		});
		
		startButton = new JButton("开始游戏");
		startButton.setBounds((ROW*BLOCK_WIDTH)/2 - 60, (COL*BLOCK_HEIGHT)/2 - 20, 120, 40);
		startButton.setFont(new Font("微软雅黑", Font.BOLD, 18));
		startButton.setBackground(new Color(50, 205, 50));
		startButton.setForeground(Color.WHITE);
		startButton.setFocusPainted(false);
		startButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				startGame();
			}
		});
		this.add(startButton);
		
		pauseButton = new JButton("暂停");
		pauseButton.setBounds(10, 30, 80, 30);
		pauseButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
		pauseButton.setBackground(new Color(255, 165, 0));
		pauseButton.setForeground(Color.WHITE);
		pauseButton.setFocusPainted(false);
		pauseButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				pauseGame();
			}
		});
		pauseButton.setVisible(false);
		this.add(pauseButton);
		
		this.setResizable(false);
		this.setVisible(true);
		
		this.addKeyListener(new KeyMonitor());
		
		new Thread(paintThread).start();
	}
	
	private void startGame() {
		isReady = false;
		isStarted = true;
		startButton.setVisible(false);
		pauseButton.setVisible(true);
		paintThread.recover();
		this.requestFocus();
	}
	
	private void pauseGame() {
		if (isStarted && !paintThread.pause) {
			paintThread.pause();
			showPauseDialog();
		}
	}
	
	private void showPauseDialog() {
		final JDialog dialog = new JDialog(this, "游戏暂停", true);
		dialog.setSize(300, 180);
		dialog.setLocationRelativeTo(this);
		dialog.setLayout(null);
		dialog.setResizable(false);
		
		JLabel label = new JLabel("游戏已暂停！");
		label.setFont(new Font("微软雅黑", Font.BOLD, 20));
		label.setForeground(new Color(220, 20, 60));
		label.setBounds(90, 30, 150, 40);
		dialog.add(label);
		
		JButton continueButton = new JButton("继续游戏");
		continueButton.setBounds(90, 90, 120, 40);
		continueButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
		continueButton.setBackground(new Color(50, 205, 50));
		continueButton.setForeground(Color.WHITE);
		continueButton.setFocusPainted(false);
		continueButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dialog.dispose();
				paintThread.recover();
				sf.requestFocus();
			}
		});
		dialog.add(continueButton);
		
		dialog.setVisible(true);
	}
	
	private boolean b_gameOver = false;

	public void gameOver(){
		b_gameOver = true;
		isStarted = false;
		pauseButton.setVisible(false);
		startButton.setText("重新开始");
		startButton.setVisible(true);
	}
	
	@Override
	public void update(Graphics g) {
		if(offScreenImage==null){
			offScreenImage = this.createImage(ROW*BLOCK_HEIGHT, COL*BLOCK_WIDTH);
		}
		Graphics offg = offScreenImage.getGraphics();
		paint(offg);
		g.drawImage(offScreenImage, 0, 0, null);
		
		if (isReady) {
			drawReadyScreen(offg);
			g.drawImage(offScreenImage, 0, 0, null);
			return;
		}
		
		if(b_gameOver){
			Color c = g.getColor();
			g.setColor(new Color(220, 20, 60));
			g.setFont(new Font("微软雅黑", Font.BOLD, 30));
			g.drawString("游戏结束！", ROW/2*BLOCK_HEIGHT - 90, COL/2*BLOCK_WIDTH);
			g.setFont(new Font("微软雅黑", Font.BOLD, 18));
			g.drawString("最终得分: " + score, ROW/2*BLOCK_HEIGHT - 60, COL/2*BLOCK_WIDTH + 40);
			g.setColor(c);
			paintThread.dead();
		}
		
		snake.draw(g);
		boolean b_Success=snake.eatEgg(egg);
		if(b_Success){
			score+=5;
		}
		egg.draw(g);
		displaySomeInfor(g);
	}
	
	private void drawReadyScreen(Graphics g) {
		Color c = g.getColor();
		g.setColor(new Color(0, 100, 0, 200));
		g.fillRect(0, 0, ROW*BLOCK_WIDTH, COL*BLOCK_HEIGHT);
		
		g.setColor(Color.WHITE);
		g.setFont(new Font("微软雅黑", Font.BOLD, 40));
		g.drawString("贪吃蛇游戏", ROW/2*BLOCK_HEIGHT - 120, COL/2*BLOCK_WIDTH - 80);
		
		g.setFont(new Font("微软雅黑", Font.PLAIN, 18));
		g.setColor(new Color(240, 255, 240));
		g.drawString("使用方向键控制蛇的移动方向", ROW/2*BLOCK_HEIGHT - 130, COL/2*BLOCK_WIDTH - 20);
		g.drawString("吃蛋得分，避免撞墙和自己", ROW/2*BLOCK_HEIGHT - 110, COL/2*BLOCK_WIDTH + 10);
		
		g.setColor(c);
	}
	
	public void displaySomeInfor(Graphics g){
		Color c = g.getColor();
		g.setColor(Color.WHITE);
		g.setFont(new Font("微软雅黑", Font.BOLD, 16));
		g.drawString("得分: " + score, 100, 50);
		g.setColor(c);
	}

	@Override
	public void paint(Graphics g) {
		Graphics2D g2d = (Graphics2D) g;
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		
		Color c = g.getColor();
		
		g.setColor(new Color(34, 139, 34));
		g.fillRect(0, 0, ROW*BLOCK_WIDTH, COL*BLOCK_HEIGHT);
		
		g.setColor(new Color(46, 139, 87));
		for(int i = 0;i<ROW;i++){
			for(int j = 0;j<COL;j++){
				if((i + j) % 2 == 0){
					g.fillRect(j*BLOCK_WIDTH, i*BLOCK_HEIGHT, BLOCK_WIDTH, BLOCK_HEIGHT);
				}
			}
		}
		
		g.setColor(new Color(139, 69, 19));
		g.fillRect(0, 0, ROW*BLOCK_WIDTH, BLOCK_HEIGHT * 3);
		g.fillRect(0, COL*BLOCK_HEIGHT - BLOCK_HEIGHT, ROW*BLOCK_WIDTH, BLOCK_HEIGHT);
		g.fillRect(0, 0, BLOCK_WIDTH, COL*BLOCK_HEIGHT);
		g.fillRect(ROW*BLOCK_WIDTH - BLOCK_WIDTH, 0, BLOCK_WIDTH, COL*BLOCK_HEIGHT);
		
		g.setColor(new Color(160, 82, 45));
		g.fillRect(0, 0, ROW*BLOCK_WIDTH, BLOCK_HEIGHT);
		g.fillRect(0, COL*BLOCK_HEIGHT - BLOCK_HEIGHT, ROW*BLOCK_WIDTH, BLOCK_HEIGHT);
		g.fillRect(0, 0, BLOCK_WIDTH, COL*BLOCK_HEIGHT);
		g.fillRect(ROW*BLOCK_WIDTH - BLOCK_WIDTH, 0, BLOCK_WIDTH, COL*BLOCK_HEIGHT);
		
		g.setColor(c);
	}
	
	private class MyPaintThread implements Runnable{
		private static final boolean  running = true;
		private boolean  pause = true;
		@Override
		public void run() {
			while(running){
				if(pause){
					try {
						Thread.sleep(50);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
					continue;
				}
				repaint();
				try {
					Thread.sleep(100);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			
		}
		
		public void pause(){
			pause = true;
		}
		
		public void recover(){
			pause = false;
		}
		
		public void dead(){
			pause = true;
		}
		
		public void reStart(){
			sf.b_gameOver = false;
			this.pause = false;
			snake = new Snake(sf);
			sf.score = 0;
			sf.isReady = false;
			sf.isStarted = true;
			sf.startButton.setVisible(false);
			sf.pauseButton.setVisible(true);
		}
		
	}
	
	private class KeyMonitor extends KeyAdapter{
		
		@Override
		public void keyPressed(KeyEvent e) {
			int key = e.getKeyCode();
			if(key == KeyEvent.VK_SPACE){
				if (isStarted && !paintThread.pause) {
					paintThread.pause();
					showPauseDialog();
				}
			}
			else if(key == KeyEvent.VK_B){
				if (!isStarted && isReady) {
					startGame();
				} else if (paintThread.pause && !b_gameOver) {
					paintThread.recover();
				}
			}
			else if(key == KeyEvent.VK_F2){
				paintThread.reStart();
			}
			else{
				snake.keyPressed(e);
			}			
		}
		
	}
	
}
