package com.example.studenthub;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.content.ContextCompat;

public class DonutChartView extends View {
    private int completedCount = 0;
    private int inProgressCount = 0;
    private int todoCount = 0;

    private Paint paintCompleted;
    private Paint paintInProgress;
    private Paint paintTodo;
    private Paint paintText;
    private final RectF rectF = new RectF();

    public DonutChartView(Context context) {
        super(context);
        init();
    }

    public DonutChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paintCompleted = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintCompleted.setStyle(Paint.Style.STROKE);
        paintCompleted.setStrokeWidth(36f);
        paintCompleted.setColor(ContextCompat.getColor(getContext(), R.color.success));

        paintInProgress = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintInProgress.setStyle(Paint.Style.STROKE);
        paintInProgress.setStrokeWidth(36f);
        paintInProgress.setColor(ContextCompat.getColor(getContext(), R.color.warning));

        paintTodo = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintTodo.setStyle(Paint.Style.STROKE);
        paintTodo.setStrokeWidth(36f);
        paintTodo.setColor(ContextCompat.getColor(getContext(), R.color.primary));

        paintText = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintText.setTextSize(48f);
        paintText.setTextAlign(Paint.Align.CENTER);
        paintText.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
        paintText.setFakeBoldText(true);
    }

    public void setData(int completed, int inProgress, int todo) {
        this.completedCount = completed;
        this.inProgressCount = inProgress;
        this.todoCount = todo;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int size = Math.min(width, height);
        float padding = 40f;
        rectF.set(padding, padding, size - padding, size - padding);

        int total = completedCount + inProgressCount + todoCount;
        if (total == 0) {
            Paint paintEmpty = new Paint(Paint.ANTI_ALIAS_FLAG);
            paintEmpty.setStyle(Paint.Style.STROKE);
            paintEmpty.setStrokeWidth(36f);
            paintEmpty.setColor(ContextCompat.getColor(getContext(), R.color.borders));
            canvas.drawArc(rectF, 0, 360, false, paintEmpty);

            canvas.drawText("0%", width / 2f, height / 2f + 16f, paintText);
            return;
        }

        float completedAngle = (float) completedCount / total * 360f;
        float inProgressAngle = (float) inProgressCount / total * 360f;
        float todoAngle = (float) todoCount / total * 360f;

        float startAngle = -90f;
        if (completedAngle > 0) {
            canvas.drawArc(rectF, startAngle, completedAngle, false, paintCompleted);
            startAngle += completedAngle;
        }
        if (inProgressAngle > 0) {
            canvas.drawArc(rectF, startAngle, inProgressAngle, false, paintInProgress);
            startAngle += inProgressAngle;
        }
        if (todoAngle > 0) {
            canvas.drawArc(rectF, startAngle, todoAngle, false, paintTodo);
        }

        int percentage = (int) Math.round(((double) completedCount / total) * 100.0);
        canvas.drawText(percentage + "%", width / 2f, height / 2f + 16f, paintText);
    }
}
