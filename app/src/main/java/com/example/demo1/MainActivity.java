package com.example.demo1;

import android.content.DialogInterface;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int MAX_STREAMS = 5;

    private SoundPool soundPool;
    private int bellSoundId;
    private int hammerSoundId;
    private int bellStreamId;
    private int hammerStreamId;

    private boolean bellLoaded;
    private boolean hammerLoaded;

    private float bellLeft = 0.5f;
    private float bellRight = 0.5f;
    private float bellRate = 1.0f;
    private float hammerLeft = 0.5f;
    private float hammerRight = 0.5f;
    private float hammerRate = 1.0f;

    private AlertDialog dialog;

    private final DecimalFormat decimalFormat =
            new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.US));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (savedInstanceState != null) {
            bellLeft = savedInstanceState.getFloat("bellLeft", bellLeft);
            bellRight = savedInstanceState.getFloat("bellRight", bellRight);
            bellRate = savedInstanceState.getFloat("bellRate", bellRate);
            hammerLeft = savedInstanceState.getFloat("hammerLeft", hammerLeft);
            hammerRight = savedInstanceState.getFloat("hammerRight", hammerRight);
            hammerRate = savedInstanceState.getFloat("hammerRate", hammerRate);
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(MAX_STREAMS)
                .setAudioAttributes(attributes)
                .build();

        soundPool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            @Override
            public void onLoadComplete(SoundPool pool, int sampleId, int status) {
                if (status != 0) {
                    return;
                }
                if (sampleId == bellSoundId) {
                    bellLoaded = true;
                }
                if (sampleId == hammerSoundId) {
                    hammerLoaded = true;
                }
                if (bellLoaded && hammerLoaded) {
                    findViewById(R.id.ivBell).setEnabled(true);
                    findViewById(R.id.ivHammer).setEnabled(true);
                }
            }
        });

        try {
            File bellFile = SoundGenerator.writeTone(
                    new File(getFilesDir(), "bell.wav"), 880.0, 1200, 4.0);
            File hammerFile = SoundGenerator.writeTone(
                    new File(getFilesDir(), "hammer.wav"), 180.0, 250, 20.0);
            bellSoundId = soundPool.load(bellFile.getAbsolutePath(), 1);
            hammerSoundId = soundPool.load(hammerFile.getAbsolutePath(), 1);
        } catch (IOException e) {
            Toast.makeText(this, "Sound files failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        buildDialog();
    }

    public void btnClick(View v) {
        int id = v.getId();
        if (id == R.id.ivBell) {
            bellStreamId = soundPool.play(bellSoundId, bellLeft, bellRight, 1, 0, bellRate);
        } else if (id == R.id.ivHammer) {
            hammerStreamId = soundPool.play(hammerSoundId, hammerLeft, hammerRight, 1, 0, hammerRate);
        }
    }

    public void fabClick(View v) {
        dialog.show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putFloat("bellLeft", bellLeft);
        outState.putFloat("bellRight", bellRight);
        outState.putFloat("bellRate", bellRate);
        outState.putFloat("hammerLeft", hammerLeft);
        outState.putFloat("hammerRight", hammerRight);
        outState.putFloat("hammerRate", hammerRate);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
        soundPool.release();
    }

    private void buildDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_config, null);

        final TextView tvBellLeft = dialogView.findViewById(R.id.tvBellLeft);
        final TextView tvBellRight = dialogView.findViewById(R.id.tvBellRight);
        final TextView tvBellRate = dialogView.findViewById(R.id.tvBellRate);
        final TextView tvHammerLeft = dialogView.findViewById(R.id.tvHammerLeft);
        final TextView tvHammerRight = dialogView.findViewById(R.id.tvHammerRight);
        final TextView tvHammerRate = dialogView.findViewById(R.id.tvHammerRate);

        final SeekBar sbBellLeft = dialogView.findViewById(R.id.sbBellLeft);
        final SeekBar sbBellRight = dialogView.findViewById(R.id.sbBellRight);
        final SeekBar sbBellRate = dialogView.findViewById(R.id.sbBellRate);
        final SeekBar sbHammerLeft = dialogView.findViewById(R.id.sbHammerLeft);
        final SeekBar sbHammerRight = dialogView.findViewById(R.id.sbHammerRight);
        final SeekBar sbHammerRate = dialogView.findViewById(R.id.sbHammerRate);

        tvBellLeft.setText(decimalFormat.format(bellLeft));
        tvBellRight.setText(decimalFormat.format(bellRight));
        tvBellRate.setText(decimalFormat.format(bellRate));
        tvHammerLeft.setText(decimalFormat.format(hammerLeft));
        tvHammerRight.setText(decimalFormat.format(hammerRight));
        tvHammerRate.setText(decimalFormat.format(hammerRate));

        sbBellLeft.setProgress(Math.round(bellLeft * 100f));
        sbBellRight.setProgress(Math.round(bellRight * 100f));
        sbBellRate.setProgress(Math.round((bellRate - 0.5f) / 0.015f));
        sbHammerLeft.setProgress(Math.round(hammerLeft * 100f));
        sbHammerRight.setProgress(Math.round(hammerRight * 100f));
        sbHammerRate.setProgress(Math.round((hammerRate - 0.5f) / 0.015f));

        SeekBar.OnSeekBarChangeListener listener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int id = seekBar.getId();
                if (id == R.id.sbBellLeft) {
                    tvBellLeft.setText(volumeText(progress));
                } else if (id == R.id.sbBellRight) {
                    tvBellRight.setText(volumeText(progress));
                } else if (id == R.id.sbBellRate) {
                    tvBellRate.setText(rateText(progress));
                } else if (id == R.id.sbHammerLeft) {
                    tvHammerLeft.setText(volumeText(progress));
                } else if (id == R.id.sbHammerRight) {
                    tvHammerRight.setText(volumeText(progress));
                } else if (id == R.id.sbHammerRate) {
                    tvHammerRate.setText(rateText(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        };

        sbBellLeft.setOnSeekBarChangeListener(listener);
        sbBellRight.setOnSeekBarChangeListener(listener);
        sbBellRate.setOnSeekBarChangeListener(listener);
        sbHammerLeft.setOnSeekBarChangeListener(listener);
        sbHammerRight.setOnSeekBarChangeListener(listener);
        sbHammerRate.setOnSeekBarChangeListener(listener);

        dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_title)
                .setView(dialogView)
                .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        sbBellLeft.setProgress(Math.round(bellLeft * 100f));
                        sbBellRight.setProgress(Math.round(bellRight * 100f));
                        sbBellRate.setProgress(Math.round((bellRate - 0.5f) / 0.015f));
                        sbHammerLeft.setProgress(Math.round(hammerLeft * 100f));
                        sbHammerRight.setProgress(Math.round(hammerRight * 100f));
                        sbHammerRate.setProgress(Math.round((hammerRate - 0.5f) / 0.015f));
                    }
                })
                .setPositiveButton(R.string.apply, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        bellLeft = sbBellLeft.getProgress() / 100f;
                        bellRight = sbBellRight.getProgress() / 100f;
                        bellRate = 0.5f + sbBellRate.getProgress() * 0.015f;
                        hammerLeft = sbHammerLeft.getProgress() / 100f;
                        hammerRight = sbHammerRight.getProgress() / 100f;
                        hammerRate = 0.5f + sbHammerRate.getProgress() * 0.015f;
                    }
                })
                .create();
    }

    private String volumeText(int progress) {
        return decimalFormat.format(progress / 100f);
    }

    private String rateText(int progress) {
        return decimalFormat.format(0.5f + progress * 0.015f);
    }
}