import javax.swing.JFrame;	//JFrame
import java.awt.*;			//Dimension, Canvas
import java.util.*;
import java.awt.event.*;
import java.awt.image.BufferStrategy;

import javax.imageio.*;
import java.io.*;

import java.applet.Applet;
import java.applet.AudioClip;

public class Space_Collapse extends Canvas implements Runnable
{
	static final int WIDTH = 1500, HEIGHT = 930;
	static KeyInput skeleton = new KeyInput();
	private Thread thread;
	private boolean running = false;
	static int shopcounter = 0;
	static int time = 0;
	static double totaltime = 0;
	static int coins = 0;
	static int score = 0;
	static boolean shopping = false;
	static boolean playing = false;
	static boolean died = false;
	static boolean moving = false;

	static ArrayList<Thing> list = new ArrayList<Thing>();
	static ArrayList<Character> player = new ArrayList<Character>();
	static ArrayList<Asteroid> asteroids = new ArrayList<Asteroid>();
	static ArrayList<Coin> currency = new ArrayList<Coin>();

	static Image character;
	static Image coin;
	static Image asteroid;
	static Image background;


	public Space_Collapse()//Constructor
	{
		new Window(WIDTH,HEIGHT,"Space Collapse",this);
		this.addKeyListener(skeleton);
		requestFocus();
	}

	public synchronized void start()
	{
		try
		{
			character = ImageIO.read(getClass().getResource("valatrum.png"));
			coin = ImageIO.read(getClass().getResource("coin.png"));
			asteroid = ImageIO.read(getClass().getResource("asteroid.png"));
			background = ImageIO.read(getClass().getResource("nebula.png"));
		}
		catch(Exception e)
		{

		}
		thread = new Thread(this);
		thread.start();
		running = true;
	}
	public synchronized void stop()
	{
		try
		{
			thread.join();
			running=false;
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
	}
	public void run()
	{
		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 /amountOfTicks;
		double delta = 0;
		long timer = System.currentTimeMillis();
		int frames=0;
		while(running)
		{
			long now = System.nanoTime();
			delta += (now - lastTime) / ns;
			lastTime=now;
			while(delta>=1)
			{
				//tick
				delta--;
			}
			if(running)
				render();
			frames++;
			if(System.currentTimeMillis() - timer > 1000)
			{
				timer+=1000;
				System.out.println("FPS: "+frames);
				frames=0;
			}
		}
		stop();
	}
	public void render()
	{
		BufferStrategy bs = this.getBufferStrategy();
		if(bs == null)
		{
			this.createBufferStrategy(3);
			return;
		}
		Graphics g = bs.getDrawGraphics();

		g.setColor(Color.DARK_GRAY);
		//g.fillRect(0,0,WIDTH,HEIGHT);
		g.drawImage(Space_Collapse.background,0,0,WIDTH,HEIGHT,null);

		skeleton.update();

		if(playing)
		{
			g.setColor(Color.WHITE);
			g.setFont(new Font("Monospaced",0,30));
			g.drawString(score + " Score",WIDTH-165,30);
			g.drawString(coins + " Coins",30,30);
			g.drawString(player.get(0).boost + " Boost",30,60);
			g.drawString(player.get(0).jumps + " Jumps",30,90);


			if(time >= 1440 && !shopping)
			{
				Space_Collapse.shopping = true;
				time = 0;
				score += 20;
				shopcounter++;
				player.get(0).jumps = player.get(0).maxjumps;
			}
			if(time <= 1440 && !shopping)
			{
				time++;
				totaltime++;
			}

			for(int index = 0; index < list.size(); index++)
			{
				for(int other = index+1; other < list.size(); other++)
				{
					if(list.get(index).collide(list.get(other)))
					{
						if(list.get(index) instanceof Character)
						{
							if(list.get(other) instanceof Coin)
							{
								list.get(other).reset();
								coins++;
								score++;
								Sound.COIN.play();
							}
							if(list.get(other) instanceof Asteroid)
							{
								int cool = player.get(0).collide2(list.get(other));
								if(cool == 1)
								{
									//System.out.println("Bottom");
									/*player.get(0).dy=0;
									player.get(0).y+=list.get(other).h;*/
								}
								if(cool == 2)
								{
									//System.out.println("Top");
									player.get(0).dy=0;
									if(!moving)
									{
										player.get(0).dx = list.get(other).dx;
									}

									player.get(0).y = list.get(other).y-player.get(0).h;
									Space_Collapse.player.get(0).jumps = Space_Collapse.player.get(0).maxjumps;
								}
								if(cool == 3)
								{
									//System.out.println("Right");
									player.get(0).dx=0;
									player.get(0).x = list.get(other).x+player.get(0).w;
								}
								if(cool == 4)
								{
									//System.out.println("Left");
									player.get(0).dx=0;
									player.get(0).x=list.get(other).x-player.get(0).w;
								}
							}
						}
						if(list.get(other) instanceof Character)
						{
							if(list.get(index) instanceof Coin)
							{
								list.get(index).reset();
								coins++;
							}
							if(list.get(index) instanceof Asteroid)
							{
								player.get(0).collide = true;
								Space_Collapse.player.get(0).jumps = Space_Collapse.player.get(0).maxjumps;
								//list.get(other).dx=list.get(index).dx;
							}
						}
						if(list.get(index) instanceof Asteroid && list.get(other) instanceof Asteroid)
						{
							list.get(index).dy*=-1;
							list.get(other).dy*=-1;
						}
					}
				}
				list.get(index).draw(g);
			}
			player.get(0).collide = false;
			//try{Thread.sleep(5);}catch(Exception e){}


		}

		if(!playing && !shopping)
		{
			g.setColor(Color.DARK_GRAY);
			g.drawImage(Space_Collapse.background,0,0,WIDTH,HEIGHT,null);
			g.setColor(Color.WHITE);
			g.setFont(new Font("Monospaced",0,100));
			g.drawString("Space Collapse",WIDTH/2-420,HEIGHT/3);
			g.setFont(new Font("Monospaced",0,30));
			g.drawString("Press P to play",WIDTH/2-135,HEIGHT/2);
			g.drawString("Controls:",WIDTH/2-198,HEIGHT/3*2);
			g.drawString("A/D to move left/right",WIDTH/2-198,HEIGHT/3*2+30);
			g.drawString("W or Space to jump",WIDTH/2-198,HEIGHT/3*2+60);
			g.drawString("Q to boost",WIDTH/2-198,HEIGHT/3*2+90);

		}

		if(shopping)
		{
			g.setColor(Color.DARK_GRAY);
			g.drawImage(Space_Collapse.background,0,0,WIDTH,HEIGHT,null);
			g.setColor(Color.WHITE);
			g.setFont(new Font("Monospaced",0,30));
			g.drawString(coins + " Coins",30,30);
			g.drawString(player.get(0).boost + " Boost",30,60);
			g.drawString(player.get(0).maxjumps + " Max Jumps",30,90);
			g.drawString(score + " Score",WIDTH-162,30);

			g.drawString("Kirisame Magic Shop", WIDTH/2-171, HEIGHT/8);
			g.drawString("Press M to leave!", WIDTH/2-144, HEIGHT/8+30);

			g.drawString("Press 1 to Buy", WIDTH/4-126, HEIGHT/2-30);
			g.drawString("Buy a Boost", WIDTH/4-99, HEIGHT/2);
			g.drawString("4 Coins", WIDTH/4-63, HEIGHT/2+30);

			g.drawString("Press 2 to Buy", WIDTH/2-126, HEIGHT/2-30);
			g.drawString("More Jumps", WIDTH/2-90, HEIGHT/2);
			g.drawString("20 Coins",WIDTH/2-72, HEIGHT/2+30);

			g.drawString("Press 3 to Buy", WIDTH*3/4-126, HEIGHT/2-30);
			g.drawString("1 Points", WIDTH*3/4-72, HEIGHT/2);
			g.drawString("1 Coins", WIDTH*3/4-63, HEIGHT/2+30);
		}

		if(died)
		{
			g.setColor(Color.DARK_GRAY);
			g.drawImage(Space_Collapse.background,0,0,WIDTH,HEIGHT,null);
			g.setColor(Color.WHITE);
			g.setFont(new Font("Monospaced",0,30));
			g.drawString("You have fallen into the vast depths of space, never to be seen again.",WIDTH/2-630,HEIGHT/2-30);
			g.drawString("Score: " + score,WIDTH/2-99,HEIGHT/2);
			g.drawString("You survived for " + (int)(totaltime/72) + " seconds.",WIDTH/2-252,HEIGHT/2+30);
			g.drawString("Press P to play again",WIDTH/2-189,HEIGHT/2+60);
		}

		g.dispose();
		bs.show();
	}

	public static void main(String args[])
	{
		Character valatrum = new Character();
		player.add(valatrum);

		list.add(valatrum);
		list.add(new Asteroid());
		list.add(new Asteroid());
		list.add(new Asteroid());
		list.add(new Asteroid());
		list.add(new Asteroid());
		list.add(new Coin());
		list.add(new Coin());
		list.add(new Coin());
		new Space_Collapse();
	}
}

class Window extends Canvas
{
	public Window(int w, int h, String s, Space_Collapse game)
	{
		JFrame frame = new JFrame(s);
		frame.setPreferredSize(new Dimension(w,h));
		frame.setMinimumSize(new Dimension(w,h));
		frame.setMaximumSize(new Dimension(w,h));
		frame.setResizable(true);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.add(game);
		frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
		frame.setUndecorated(true);
		frame.setVisible(true);
		game.start();
	}
}
class Game
{

}
class Thing
{
	int x,y,w,h,r,g,b;
	double dx,dy;
	Color color;

	public Thing()
	{
		r = (int)(Math.random()*156+100);
		g = (int)(Math.random()*156+100);
		b = (int)(Math.random()*156+100);
		color = new Color(r,g,b);
	}

	public boolean collide(Thing other)
	{
		if(this.x+this.w>other.x && this.y+this.h>other.y && this.x<other.x+other.w && this.y<other.y+other.h)
		{
			return true;
		}
		return false;
	}

	public int collide2(Thing other)
	{
		if(other.collision(x+w/3, y+h) || other.collision(x+w-w/3, y+h))
		{
			return 2;
			//Top of character
		}
		if(other.collision(x+w, y+h/3) || other.collision(x+w, y+h-h/3))
		{
			return 4;
			//Left side
		}
		if(other.collision(x, y+h/3) || other.collision(x, y+h-h/3))
		{
			return 3;
			//Right side of character
		}
		if(other.collision(x+w/3, y) || other.collision(x+w-w/3, y))
		{
			return 1;
			//Bottom of character
		}

		return 0;
		//other checks v2 tops, sides, and bottom and does stuff based on it
		//other engulfs this's points
	}

	public boolean collision(int Ox, int Oy)
	{
		//player calls v2
		if(this.x+this.w > Ox && this.y+this.h > Oy && this.x < Ox && this.y < Oy)
		{
			return true;
		}
		return false;
	}

	public void draw(Graphics g)
	{
	}

	public void reset()
	{

	}
}

class Asteroid extends Thing
{
	public Asteroid()
	{
		super();
		reset();
	}

	public void reset()
	{
		dx=dy=w=h=x=y=0;
		randomize();
		/*dx=-10;
		dy=0;
		w=h=200;
		x=Space_Collapse.WIDTH/2;
		y=Space_Collapse.HEIGHT/2;*/
	}

	public void randomize()
	{
		while(dx<5 && dx >-5)
		{
			dx = Math.random()*-10-4;
		}
		dx = dx + (Space_Collapse.shopcounter * 2);
		while(dy<0.30 && dy >-0.30)
		{
			if((int)(Math.random()*2)==0)
			{
				dy = Math.random()*-2;
			}
			else
			{
				dy = Math.random()*2;
			}
		}
		while(w < 100 || w > 300)
		{
			w = (int)(Math.random()*200+100);
		}
		while(h < 50 || h > 150)
		{
			h = (int)(Math.random()*100+50);
		}
		while(x < Space_Collapse.WIDTH || x > Space_Collapse.WIDTH+200)
		{
			x = (int)(Math.random()*200+Space_Collapse.WIDTH);
		}
		while(y > Space_Collapse.HEIGHT || y <= 0)
		{
			y = (int)(Math.random()*1400+50);
		}
	}

	public void draw(Graphics g)
	{
		g.drawImage(Space_Collapse.asteroid,x,y,w,h,null);
		move();
	}

	public void move()
	{
		if(!Space_Collapse.shopping)
		{
			x = (int)(x+dx);
			y = (int)(y+dy);
			/*if(x+w>Space_Collapse.WIDTH||x<0)
			{
				dx=-dx;
			}*/
			if(y+h>Space_Collapse.HEIGHT+100|| y<-50)
			{
				reset();
			}
			if(x<-(50+w) || x>Space_Collapse.WIDTH+100)
			{
				reset();
			}
		}
		else
		{

		}
	}
}

class Coin extends Thing
{
	public Coin()
	{
		super();
		reset();
	}
	public void reset()
	{
		dx=dy=x=y=0;
		while(dx<8 && dx >-8)
		{
			dx = Math.random()*-6-4;
		}
		w=20;
		h=30;
		while(x < Space_Collapse.WIDTH || x > Space_Collapse.WIDTH+50)
		{
			x = (int)(Math.random()*50+Space_Collapse.WIDTH);
		}
		while(y > Space_Collapse.HEIGHT-50 || y <= 50)
		{
			y = (int)(Math.random()*1400+50);
		}
	}
	public void draw(Graphics g)
	{
		g.setColor(Color.YELLOW);
		//g.fillOval(x,y,w,h);
		g.drawImage(Space_Collapse.coin,x,y,w,h,null);
		move();
	}
	public void move()
	{
		if(!Space_Collapse.shopping)
		{
				x = (int)(x+dx);
			if(x<-100)
			{
				reset();
			}
		}
		else
		{
		}
	}
}
class Character extends Thing
{
 	int boost;
	int jumps;
	int maxjumps;
	boolean collide;

	public Character()
	{
		super();
		h=100;
		w=100;
		y = 200;
		x = 200;
		boost = 3;
		maxjumps = 2;
		jumps = maxjumps;
		collide = false;
	}

	public void reset()
	{
		y = 200;
		x = 200;
		boost = 3;
		maxjumps = 2;
		jumps = maxjumps;
		collide = false;
		dy = 0;
		dx = 0;
	}

	public void draw(Graphics g)
	{
		g.setColor(Color.RED);
		g.drawImage(Space_Collapse.character,x,y,w,h,null);

		if(Space_Collapse.shopping)
		{
			return;
		}

		if(Space_Collapse.skeleton.right)
		{
			if(dx < 10)
			{
				dx++;
				Space_Collapse.moving = true;
			}
		}
		if(Space_Collapse.skeleton.left)
		{
			if(dx > -10)
			{
				dx--;
				Space_Collapse.moving = true;
			}
		}
		if(!Space_Collapse.skeleton.left && !Space_Collapse.skeleton.right)
		{
			if(dx>0)
			{
				dx--;
			}
			if(dx<0)
			{
				dx++;
			}
			Space_Collapse.moving = false;
		}
		if(!Space_Collapse.skeleton.down && !Space_Collapse.skeleton.down && !collide)
		{
			if(dy < 3)
			{
				dy+=0.75;
			}
			if(dy > 3)
			{
				dy-=0.75;
			}
		}

		if(Space_Collapse.skeleton.down)
		{
			if(dy < 15)
			{
				dy+=0.5;
			}
		}

		if(collide)
		{
			dy-=dy;
		}

		if(y>Space_Collapse.HEIGHT+200)
		{
			Space_Collapse.died = true;
			Space_Collapse.playing = false;
			Space_Collapse.shopping = false;
		}
		move();
	}

	public void move()
	{
		x = (int)(x+dx);
		y = (int)(y+dy);
	}
}

class KeyInput implements KeyListener
{
	private boolean[] keys = new boolean[1200];
	public boolean up,down,left,right,space,q,p,m,one,two,three,u;

	public void update()
	{
		up = keys[KeyEvent.VK_W];
		down = keys[KeyEvent.VK_S];
		left = keys[KeyEvent.VK_A];
		right = keys[KeyEvent.VK_D];
		space = keys[KeyEvent.VK_SPACE];
		q = keys[KeyEvent.VK_Q];
		p = keys[KeyEvent.VK_P];
		m = keys[KeyEvent.VK_M];
		one = keys[KeyEvent.VK_1];
		two = keys[KeyEvent.VK_2];
		three = keys[KeyEvent.VK_3];
		u = keys[KeyEvent.VK_U];
	}

	public void keyPressed(KeyEvent e)
	{

		keys[e.getKeyCode()] = true;
		update();
		if(q && Space_Collapse.player.get(0).boost > 0 && !Space_Collapse.shopping)
		{
			Space_Collapse.player.get(0).y-=5;
			Space_Collapse.player.get(0).dy=-20;
			Space_Collapse.player.get(0).boost--;
			Sound.BOOST.play();
		}
		if(space && Space_Collapse.player.get(0).jumps > 0 && !Space_Collapse.shopping || up && Space_Collapse.player.get(0).jumps > 0 && !Space_Collapse.shopping)
		{
			Space_Collapse.player.get(0).y-=5;
			Space_Collapse.player.get(0).dy=-15;
			Space_Collapse.player.get(0).jumps--;
			Sound.JUMP.play();
		}

		if(p)
		{
			if(Space_Collapse.died && !Space_Collapse.playing)
			{
				Space_Collapse.playing = true;
				Space_Collapse.died = false;
				Space_Collapse.shopping = false;
				Space_Collapse.time = 0;
				Space_Collapse.totaltime = 0;
				Space_Collapse.coins = 0;
				Space_Collapse.score = 0;

				for(int a = 0; a < Space_Collapse.list.size(); a++)
				{
					Space_Collapse.list.get(a).reset();
				}

			}
			else
			{
				Space_Collapse.playing = true;
			}
		}

		if(m && Space_Collapse.shopping)
		{
			Space_Collapse.shopping = false;
			Space_Collapse.player.get(0).jumps = Space_Collapse.player.get(0).maxjumps;
		}

		if(one && Space_Collapse.coins>=4 && Space_Collapse.shopping)
		{
			Space_Collapse.player.get(0).boost++;
			Space_Collapse.coins-=4;
		}
		if(two && Space_Collapse.coins>=20 && Space_Collapse.shopping)
		{
			Space_Collapse.player.get(0).maxjumps++;
			Space_Collapse.coins-=20;
		}
		if(three && Space_Collapse.coins>=1 && Space_Collapse.shopping)
		{
			Space_Collapse.coins-=1;
			Space_Collapse.score+=1;
		}
	}
	public void keyReleased(KeyEvent e)
	{
		keys[e.getKeyCode()] = false;
	}
	public void keyTyped(KeyEvent e)
	{
	}
}

class Sound
{
	public static final AudioClip COIN = Applet.newAudioClip(Sound.class.getResource("coin.wav"));
	public static final AudioClip JUMP = Applet.newAudioClip(Sound.class.getResource("jump.wav"));
	public static final AudioClip BOOST = Applet.newAudioClip(Sound.class.getResource("jump.wav"));
	//public static final AudioClip GAME = Applet.newAudioClip(Sound.class.getResource("game.wav"));
	/*public static final AudioClip WALK = Applet.newAudioClip(Sound.class.getResource(""));
	public static final AudioClip INTRO = Applet.newAudioClip(Sound.class.getResource("intro.wav"));

	public static final AudioClip SHOP = Applet.newAudioClip(Sound.class.getResource(""));
	public static final AudioClip OUTRO = Applet.newAudioClip(Sound.class.getResource(""));*/

}