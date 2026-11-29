package com.rt.zene.panel;
import android.widget.SeekBar;
public abstract class SimpleSeek implements SeekBar.OnSeekBarChangeListener {
    @Override public void onStartTrackingTouch(SeekBar sb) {}
    @Override public void onStopTrackingTouch(SeekBar sb) {}
}
