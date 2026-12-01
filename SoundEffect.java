package project;
import javax.sound.*;
import javax.sound.sampled.*;
import java.io.*;
public class SoundEffect {
	private Clip clip;
	public SoundEffect(String filePath) {
		try {
			File soundFile=new File(filePath);
			AudioInputStream audioIn=AudioSystem.getAudioInputStream(soundFile);
			clip=AudioSystem.getClip();
			clip.open(audioIn);
		} catch(UnsupportedAudioFileException|IOException| LineUnavailableException e) {
			System.err.println("Could not load sound: "+filePath);
			e.printStackTrace();
		}
	}
	public boolean isRunning() {return clip != null && clip.isRunning();}
	public void play() {
		if(clip==null) return;
		if(!clip.isRunning()) {
			clip.setFramePosition(0);
			clip.start();
		}
	}
}

