package net.sf.jscan2052.model.scan2052;
import java.io.File;
import java.io.IOException;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * AudioPlayer.java
 * JScan2052
 */

public class AudioPlayer {
	private static final int	EXTERNAL_BUFFER_SIZE = 128000;
// Need to optimize this code, so that the stream could stay open as
// much as possible, and play the sound more quickly, rather than opening
// the file, the input, and the line out every time we need to play.
	public void play(String defaultSound) {
		File soundFile = new File(defaultSound);
		AudioInputStream audioInputStream = null;
		try {
			audioInputStream = AudioSystem.getAudioInputStream(soundFile);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		AudioFormat	audioFormat = audioInputStream.getFormat();
		SourceDataLine line = null;
		DataLine.Info info = new DataLine.Info(SourceDataLine.class, audioFormat);
		try	{
			line = (SourceDataLine) AudioSystem.getLine(info);
			line.open(audioFormat);
		} catch (LineUnavailableException eu) {
			eu.printStackTrace();
		} catch (Exception el) {
			el.printStackTrace();
		}
		line.start();
		int	nBytesRead = 0;
		byte[] abData = new byte[EXTERNAL_BUFFER_SIZE];
		while (nBytesRead != -1) {
			try	{
				nBytesRead = audioInputStream.read(abData, 0, abData.length);
			} catch (IOException ei)	{
				ei.printStackTrace();
			}
			if (nBytesRead >= 0) {
				line.write(abData, 0, nBytesRead);
			}
		}
		line.drain();
		line.close();
	}
}
