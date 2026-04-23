package model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

public class Snake {
	private static final int BLOCK_WIDTH = SnakeFrame.BLOCK_WIDTH;
	private static final int BLOCK_HEIGHT = SnakeFrame.BLOCK_HEIGHT;
	
	private Node head = null;
	private Node tail = null;	
	
	private SnakeFrame sf;
	private Node node = new Node(5,5,Direction.D);
	
	private int size = 0;
	public Snake(SnakeFrame sf) {
		head = node;
		tail = node;
		size ++;
		this.sf = sf ;
		
	}

	public void draw(Graphics g){
		if(head==null){
			return ;
		}
		move();
		int index = 0;
		for(Node node = head;node!=null;node = node.next){
			node.draw(g, index, size);
			index++;
		}	
	}
	
	public void move() {
		addNodeInHead();
		checkDead();
		deleteNodeInTail();
	}

	private void checkDead() {
		if(head.row<2||head.row>SnakeFrame.ROW-1||head.col<0||head.col>SnakeFrame.COL-1){
			this.sf.gameOver();
		}
		
		for(Node node =head.next;node!=null;node = node.next){
			if(head.row==node.row&&head.col == node.col){
				this.sf.gameOver();
			}
		}
	}

	private void deleteNodeInTail() {
		Node node = tail.pre;
		tail = null;
		node.next = null;
		tail = node;
	}

	private void addNodeInHead() {
		Node node = null;
		switch(head.dir){
		case L:
			node = new Node(head.row,head.col-1,head.dir);
			break;
		case U:
			node = new Node(head.row-1,head.col,head.dir);
			break;
		case R:
			node = new Node(head.row,head.col+1,head.dir);
			break;
		case D:
			node = new Node(head.row+1,head.col,head.dir);
			break;
		}
		
		node.next = head;
		head.pre = node;
		head = node;

	}

	public void keyPressed(KeyEvent e) {
		int key = e.getKeyCode();
		switch(key){
		case KeyEvent.VK_LEFT :
			if(head.dir!=Direction.R){
				head.dir = Direction.L;
			}
			break;
		case KeyEvent.VK_UP :
			if(head.dir!=Direction.D){
				head.dir = Direction.U;
			}
			break;
		case KeyEvent.VK_RIGHT :
			if(head.dir!=Direction.L){
				head.dir = Direction.R;
			}
			break;
		case KeyEvent.VK_DOWN :
			if(head.dir!=Direction.U){
				head.dir = Direction.D;
			}
			break;
		}
	}
	
	public Rectangle getRect(){
		return new Rectangle(head.col*BLOCK_WIDTH, head.row*BLOCK_HEIGHT, BLOCK_WIDTH, BLOCK_HEIGHT);
	}
	
	public boolean eatEgg(Egg egg){
		
		if(this.getRect().intersects(egg.getRect())){
			addNodeInHead();
			egg.reAppear();
			return true;
		}
		else{
			return false;
		}
	}
	
	public class Node {
		
		private int row;
		private int col;
		private Direction dir ;
		
		private Node pre;
		private Node next;
		
		public Node(int row, int col, Direction dir) {
			this.row = row;
			this.col = col;
			this.dir = dir;
		}

		public void draw(Graphics g, int index, int totalSize){
			Graphics2D g2d = (Graphics2D) g;
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			
			Color c = g.getColor();
			
			int x = col * BLOCK_WIDTH;
			int y = row * BLOCK_HEIGHT;
			int width = BLOCK_WIDTH;
			int height = BLOCK_HEIGHT;
			
			int margin = 1;
			
			if (index == 0) {
				g.setColor(new Color(0, 100, 0));
				g.fillRoundRect(x + margin, y + margin, width - 2*margin, height - 2*margin, 6, 6);
				
				g.setColor(new Color(34, 139, 34));
				g.fillRoundRect(x + margin + 1, y + margin + 1, width - 2*margin - 2, height - 2*margin - 2, 4, 4);
				
				g.setColor(Color.WHITE);
				int eyeSize = 3;
				int eyeOffset = 2;
				
				switch(dir) {
				case L:
					g.fillOval(x + eyeOffset, y + 3, eyeSize, eyeSize);
					g.fillOval(x + eyeOffset, y + height - 3 - eyeSize, eyeSize, eyeSize);
					break;
				case R:
					g.fillOval(x + width - eyeOffset - eyeSize, y + 3, eyeSize, eyeSize);
					g.fillOval(x + width - eyeOffset - eyeSize, y + height - 3 - eyeSize, eyeSize, eyeSize);
					break;
				case U:
					g.fillOval(x + 3, y + eyeOffset, eyeSize, eyeSize);
					g.fillOval(x + width - 3 - eyeSize, y + eyeOffset, eyeSize, eyeSize);
					break;
				case D:
					g.fillOval(x + 3, y + height - eyeOffset - eyeSize, eyeSize, eyeSize);
					g.fillOval(x + width - 3 - eyeSize, y + height - eyeOffset - eyeSize, eyeSize, eyeSize);
					break;
				}
				
				g.setColor(Color.BLACK);
				int pupilSize = 2;
				switch(dir) {
				case L:
					g.fillOval(x + eyeOffset, y + 3 + 1, pupilSize, pupilSize);
					g.fillOval(x + eyeOffset, y + height - 3 - eyeSize + 1, pupilSize, pupilSize);
					break;
				case R:
					g.fillOval(x + width - eyeOffset - eyeSize + 1, y + 3 + 1, pupilSize, pupilSize);
					g.fillOval(x + width - eyeOffset - eyeSize + 1, y + height - 3 - eyeSize + 1, pupilSize, pupilSize);
					break;
				case U:
					g.fillOval(x + 3 + 1, y + eyeOffset, pupilSize, pupilSize);
					g.fillOval(x + width - 3 - eyeSize + 1, y + eyeOffset, pupilSize, pupilSize);
					break;
				case D:
					g.fillOval(x + 3 + 1, y + height - eyeOffset - eyeSize, pupilSize, pupilSize);
					g.fillOval(x + width - 3 - eyeSize + 1, y + height - eyeOffset - eyeSize, pupilSize, pupilSize);
					break;
				}
				
			} else {
				float ratio = (float) index / totalSize;
				int green = (int) (180 - ratio * 80);
				int blue = (int) (80 + ratio * 40);
				
				g.setColor(new Color(0, green, blue));
				g.fillRoundRect(x + margin, y + margin, width - 2*margin, height - 2*margin, 5, 5);
				
				g.setColor(new Color(50, green + 50, blue + 30));
				g.fillRoundRect(x + margin + 1, y + margin + 1, width - 2*margin - 2, height - 2*margin - 2, 3, 3);
				
				if (index % 2 == 0 && index < totalSize - 1) {
					g.setColor(new Color(0, green - 30, blue - 20));
					int markSize = 2;
					g.fillOval(x + width/2 - markSize/2, y + height/2 - markSize/2, markSize, markSize);
				}
			}
			
			g.setColor(c);		
		}
	}


}
