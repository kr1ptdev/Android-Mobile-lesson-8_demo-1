package com.example.demo1;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public final class SoundGenerator {

    private static final int SAMPLE_RATE = 44100;

    private SoundGenerator() { }

    public static File writeTone(File out, double freqHz, int durationMs, double decay) throws IOException {
        int samples = (int) (SAMPLE_RATE * durationMs / 1000.0);
        short[] pcm = new short[samples];
        for (int i = 0; i < samples; i++) {
            double t = i / (double) SAMPLE_RATE;
            double envelope = Math.exp(-decay * t);
            double value = Math.sin(2.0 * Math.PI * freqHz * t) * envelope * 0.8;
            pcm[i] = (short) (value * Short.MAX_VALUE);
        }
        writeWav(out, pcm);
        return out;
    }

    private static void writeWav(File out, short[] pcm) throws IOException {
        int dataSize = pcm.length * 2;
        try (DataOutputStream dos = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(out)))) {
            writeAscii(dos, "RIFF");
            writeIntLE(dos, 36 + dataSize);
            writeAscii(dos, "WAVE");
            writeAscii(dos, "fmt ");
            writeIntLE(dos, 16);
            writeShortLE(dos, 1);
            writeShortLE(dos, 1);
            writeIntLE(dos, SAMPLE_RATE);
            writeIntLE(dos, SAMPLE_RATE * 2);
            writeShortLE(dos, 2);
            writeShortLE(dos, 16);
            writeAscii(dos, "data");
            writeIntLE(dos, dataSize);
            for (short s : pcm) {
                writeShortLE(dos, s);
            }
        }
    }

    private static void writeAscii(DataOutputStream dos, String s) throws IOException {
        for (int i = 0; i < s.length(); i++) {
            dos.writeByte(s.charAt(i));
        }
    }

    private static void writeIntLE(DataOutputStream dos, int v) throws IOException {
        dos.writeByte(v & 0xFF);
        dos.writeByte((v >> 8) & 0xFF);
        dos.writeByte((v >> 16) & 0xFF);
        dos.writeByte((v >> 24) & 0xFF);
    }

    private static void writeShortLE(DataOutputStream dos, int v) throws IOException {
        dos.writeByte(v & 0xFF);
        dos.writeByte((v >> 8) & 0xFF);
    }
}