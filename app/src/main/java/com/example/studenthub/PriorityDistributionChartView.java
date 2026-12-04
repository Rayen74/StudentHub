package com.example.studenthub;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.content.ContextCompat;

public class PriorityDistributionChartView extends View {
    private int highCount = 0;
    private int mediumCount = 0;
    private int lowCount = 0;

    private Paint paintHigh;
    private Paint paintMedium;
    private Paint paintLow;
    private Paint paintText;
    private Paint paintBg;

    public PriorityDistributionChartView(Context context) {
        super(context);
        init();
    }

    public PriorityDistributionChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paintHigh = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintHigh.setColor(ContextCompat.getColor(getContext(), R.color.error));
        paintHigh.setStyle(Paint.Style.FILL);

        paintMedium = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintMedium.setColor(ContextCompat.getColor(getContext(), R.color.warning));
        paintMedium.setStyle(Paint.Style.FILL);

        paintLow = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintLow.setColor(ContextCompat.getColor(getContext(), R.color.primary));
        paintLow.setStyle(Paint.Style.FILL);

        paintBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintBg.setColor(ContextCompat.getColor(getContext(), R.color.borders));
        paintBg.setStyle(Paint.Style.FILL);

        paintText = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintText.setTextSize(34f);
        paintText.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
    }

    public void setData(int high, int medium, int low) {
        this.highCount = high;
        this.mediumCount = medium;
        this.lowCount = low;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();

        int total = highCount + mediumCount + lowCount;
        float startX = 40f;
        float barHeight = 40f;
        float y = (height / 2f) - (barHeight / 2f) - 20f;
        float maxWidth = width - 80f;

        if (total == 0) {
            RectF bgRect = new RectF(startX, y, startX + maxWidth, y + barHeight);
            canvas.drawRoundRect(bgRect, 20f, 20f, paintBg);
            paintText.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(getContext().getString(R.string.no_tasks), width / 2f, y + 30f, paintText);
            return;
        }

        float highWidth = ((float) highCount / total) * maxWidth;
        float medWidth = ((float) mediumCount / total) * maxWidth;
        float lowWidth = ((float) lowCount / total) * maxWidth;

        float currentX = startX;
        if (highWidth > 0) {
            RectF r = new RectF(currentX, y, currentX + highWidth, y + barHeight);
            canvas.drawRect(r, paintHigh);
            currentX += highWidth;
        }
        if (medWidth > 0) {
            RectF r = new RectF(currentX, y, currentX + medWidth, y + barHeight);
            canvas.drawRect(r, paintMedium);
            currentX += medWidth;
        }
        if (lowWidth > 0) {
            RectF r = new RectF(currentX, y, currentX + lowWidth, y + barHeight);
            canvas.drawRect(r, paintLow);
        }

        paintText.setTextSize(30f);
        paintText.setTextAlign(Paint.Align.LEFT);
        float legendY = y + barHeight + 50f;

        canvas.drawText("High: " + highCount, startX, legendY, paintHigh);
        canvas.drawText("Med: " + mediumCount, startX + 220f, legendY, paintMedium);
        canvas.drawText("Low: " + lowCount, startX + 440f, legendY, paintLow);
    }
}
