package project;
import javax.sound.*;
import javax.swing.*;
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
	public void fadeOut(Clip clip) {
	    FloatControl volume = (FloatControl) clip.getControl(
	        FloatControl.Type.MASTER_GAIN
	    );

	    Timer fadeTimer = new Timer(50, null);

	    fadeTimer.addActionListener(e -> {
	        float current = volume.getValue();

	        if (current > volume.getMinimum()) {
	            volume.setValue(Math.max(
	                volume.getMinimum(), current - 2f
	            ));
	        } else {
	            fadeTimer.stop();
	            clip.stop();
	        }
	    });

	    fadeTimer.start();
	}
}

