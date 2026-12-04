package com.example.studenthub;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.content.ContextCompat;
import java.util.List;

public class WeeklyProductivityChartView extends View {
    private List<Integer> dailyCounts;
    private List<String> dayLabels;

    private Paint paintBar;
    private Paint paintText;

    public WeeklyProductivityChartView(Context context) {
        super(context);
        init();
    }

    public WeeklyProductivityChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paintBar = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintBar.setColor(ContextCompat.getColor(getContext(), R.color.success));
        paintBar.setStyle(Paint.Style.FILL);

        paintText = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintText.setTextSize(32f);
        paintText.setTextAlign(Paint.Align.CENTER);
        paintText.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
    }

    public void setData(List<Integer> counts, List<String> labels) {
        this.dailyCounts = counts;
        this.dayLabels = labels;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (dailyCounts == null || dailyCounts.isEmpty() || dayLabels == null) return;

        int width = getWidth();
        int height = getHeight();
        float paddingBottom = 60f;
        float paddingTop = 40f;
        float paddingHorizontal = 40f;

        float chartWidth = width - (paddingHorizontal * 2);
        float chartHeight = height - paddingBottom - paddingTop;

        int maxVal = 1;
        for (int c : dailyCounts) {
            if (c > maxVal) maxVal = c;
        }

        int count = dailyCounts.size();
        float barWidth = chartWidth / (count * 2f);
        float spacing = barWidth;

        for (int i = 0; i < count; i++) {
            int val = dailyCounts.get(i);
            float x = paddingHorizontal + i * (barWidth + spacing) + spacing / 2f;
            float barHeight = ((float) val / maxVal) * (chartHeight - 30f);
            float y = height - paddingBottom - barHeight;

            RectF rectF = new RectF(x, y, x + barWidth, height - paddingBottom);
            canvas.drawRoundRect(rectF, 12f, 12f, paintBar);

            String label = dayLabels.get(i);
            canvas.drawText(label, x + (barWidth / 2f), height - 20f, paintText);

            if (val > 0) {
                canvas.drawText(String.valueOf(val), x + (barWidth / 2f), y - 10f, paintText);
            }
        }
    }
}
