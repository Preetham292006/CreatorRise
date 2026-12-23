package com.example.creatorrise.ui.analytics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Native custom Bar Chart View for Creator Analytics.
 * Renders performance trajectory (views, retention, CTR) across uploads.
 * Pure Java 11 & Android Canvas — zero external charting library dependencies.
 */
public class AnalyticsBarChartView extends View {

    public static class BarData {
        public final String label;
        public final float value;
        public final String displayValue;

        public BarData(String label, float value, String displayValue) {
            this.label = label;
            this.value = value;
            this.displayValue = displayValue;
        }
    }

    private final List<BarData> barDataList = new ArrayList<>();
    private String metricUnit = "Views";

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint peakBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();

    private float maxValue = 100f;
    private int peakIndex = -1;

    public AnalyticsBarChartView(Context context) {
        super(context);
        init();
    }

    public AnalyticsBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AnalyticsBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Bar color: CreatorRise brand cyan #38BDF8
        barPaint.setColor(Color.parseColor("#38BDF8"));
        barPaint.setStyle(Paint.Style.FILL);

        // Peak bar color: vibrant indigo #818CF8
        peakBarPaint.setColor(Color.parseColor("#818CF8"));
        peakBarPaint.setStyle(Paint.Style.FILL);

        // Grid lines: subtle slate #334155
        gridPaint.setColor(Color.parseColor("#334155"));
        gridPaint.setStrokeWidth(dpToPx(1f));
        gridPaint.setStyle(Paint.Style.STROKE);

        // X-axis label text
        textPaint.setColor(Color.parseColor("#94A3B8"));
        textPaint.setTextSize(spToPx(11f));
        textPaint.setTextAlign(Paint.Align.CENTER);

        // Bar value text
        valuePaint.setColor(Color.parseColor("#F1F5F9"));
        valuePaint.setTextSize(spToPx(10f));
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setFakeBoldText(true);
    }

    public void setChartData(List<BarData> data, String unit) {
        this.barDataList.clear();
        this.metricUnit = unit != null ? unit : "";
        this.maxValue = 10f;
        this.peakIndex = -1;

        if (data != null && !data.isEmpty()) {
            this.barDataList.addAll(data);
            float highest = 0f;
            for (int i = 0; i < barDataList.size(); i++) {
                BarData bd = barDataList.get(i);
                if (bd.value > highest) {
                    highest = bd.value;
                    peakIndex = i;
                }
            }
            this.maxValue = highest > 0 ? highest * 1.2f : 100f;
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;

        float paddingLeft = dpToPx(16f);
        float paddingRight = dpToPx(16f);
        float paddingTop = dpToPx(24f);
        float paddingBottom = dpToPx(32f);

        float chartHeight = height - paddingTop - paddingBottom;
        float chartWidth = width - paddingLeft - paddingRight;

        // Draw horizontal grid lines (0%, 50%, 100%)
        float baselineY = paddingTop + chartHeight;
        float midY = paddingTop + (chartHeight / 2f);
        canvas.drawLine(paddingLeft, baselineY, width - paddingRight, baselineY, gridPaint);
        canvas.drawLine(paddingLeft, midY, width - paddingRight, midY, gridPaint);
        canvas.drawLine(paddingLeft, paddingTop, width - paddingRight, paddingTop, gridPaint);

        if (barDataList.isEmpty()) {
            Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            emptyPaint.setColor(Color.parseColor("#64748B"));
            emptyPaint.setTextSize(spToPx(13f));
            emptyPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("No video records logged yet. Tap + to log video performance.",
                    width / 2f, height / 2f, emptyPaint);
            return;
        }

        int count = barDataList.size();
        float slotWidth = chartWidth / count;
        float barWidth = Math.min(dpToPx(28f), slotWidth * 0.6f);
        float cornerRadius = dpToPx(5f);

        for (int i = 0; i < count; i++) {
            BarData item = barDataList.get(i);
            float centerX = paddingLeft + (i * slotWidth) + (slotWidth / 2f);
            float barRatio = Math.max(0.05f, Math.min(1.0f, item.value / maxValue));
            float barTop = baselineY - (chartHeight * barRatio);

            barRect.set(centerX - (barWidth / 2f), barTop, centerX + (barWidth / 2f), baselineY);
            Paint currentPaint = (i == peakIndex) ? peakBarPaint : barPaint;
            canvas.drawRoundRect(barRect, cornerRadius, cornerRadius, currentPaint);

            // Draw value text above bar
            canvas.drawText(item.displayValue, centerX, Math.max(dpToPx(14f), barTop - dpToPx(5f)), valuePaint);

            // Draw label below baseline
            canvas.drawText(item.label, centerX, baselineY + dpToPx(18f), textPaint);
        }
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private float spToPx(float sp) {
        return sp * getResources().getDisplayMetrics().scaledDensity;
    }
}
