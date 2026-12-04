import javax.sound.sampled.*;
import javax.swing.Timer;

import java.io.*;

class SoundEffect {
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
	
	public boolean isRunning() { return clip != null && clip.isRunning(); }
	public void play() {
		if(clip==null) return;
		if(!clip.isRunning()) {
			clip.setFramePosition(0);
			clip.start();
		}
	}
	public void fadeOut() {
	    if(clip==null) return;
	    FloatControl volume=(FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
	    Timer fadeTimer=new Timer(50, null);
	    fadeTimer.addActionListener(_ -> {
	        float current=volume.getValue();
	        if(current>volume.getMinimum()) volume.setValue(Math.max(volume.getMinimum(), current-2f));
	        else {
	            fadeTimer.stop();
	            clip.stop();
	        }
	    });
	    fadeTimer.start();
	}
}