/*
 * JScan2052 - Copyright (c) 2007-2026 mallocwithoutfree and contributors.
 * Licensed under the GNU General Public License, version 2 or (at your option)
 * any later version. See LICENSE.
 */
package net.sf.jscan2052.model.scan2052;

import java.io.File;
import java.io.IOException;
import java.lang.System.Logger.Level;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/** Plays a short alert sound without blocking the caller. */
public final class AudioPlayer {

    private static final System.Logger LOG = System.getLogger(AudioPlayer.class.getName());

    private AudioPlayer() {
    }

    /**
     * Starts playing the file and returns at once. A missing file or audio
     * device is logged, never thrown: the sound is a courtesy, not a function.
     */
    public static void play(String path) {
        if (path == null || path.isBlank()) {
            return;
        }
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new File(path))) {
            Clip clip = AudioSystem.getClip();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.open(stream);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException e) {
            LOG.log(Level.WARNING, "Cannot play " + path + ": " + e.getMessage());
        }
    }
}
