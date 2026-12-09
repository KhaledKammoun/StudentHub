package com.example.gestioncomptes;

import android.content.Context;
import android.util.AttributeSet;

import com.google.android.material.chip.ChipGroup;

public class FilterChipGroup extends ChipGroup {

    public FilterChipGroup(Context context) {
        super(context);
        initialize();
    }

    public FilterChipGroup(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize();
    }

    public FilterChipGroup(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initialize();
    }

    private void initialize() {
        setSingleSelection(true);
        setSelectionRequired(true);
        setSingleLine(true);
        int spacing = getResources().getDimensionPixelSize(R.dimen.space_8);
        setChipSpacingHorizontal(spacing);
        setChipSpacingVertical(spacing);
    }
}
