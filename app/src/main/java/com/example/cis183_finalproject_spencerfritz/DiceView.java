//===============================================
//Name    : Spencer Fritz
//Date Due: 13 December 2026
//Desc.   : Shut the Box
//===============================================

package com.example.cis183_finalproject_spencerfritz;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class DiceView extends View
{
    //dice information
    private int diceValue = 0;

    //drawing tools
    private final Paint dicePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public DiceView(Context context)
    {
        super(context);
        setupPaint();
    }

    public DiceView(Context context, AttributeSet attrs)
    {
        super(context, attrs);
        setupPaint();
    }

    public DiceView(Context context, AttributeSet attrs, int defStyleAttr)
    {
        super(context, attrs, defStyleAttr);
        setupPaint();
    }

    //setup dice colors
    private void setupPaint()
    {
        dicePaint.setColor(Color.WHITE);
        dicePaint.setStyle(Paint.Style.FILL);

        borderPaint.setColor(Color.rgb(142, 69, 133));
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(6f);

        pipPaint.setColor(Color.rgb(74, 74, 74));
        pipPaint.setStyle(Paint.Style.FILL);
    }

    //change dice number
    public void setDiceValue(int value)
    {
        if (value < 0 || value > 6)
        {
            return;
        }

        diceValue = value;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas)
    {
        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();

        float padding = 6f;

        RectF diceRectangle = new RectF(padding, padding, width - padding, height - padding);

        //draw dice
        canvas.drawRoundRect(diceRectangle, 18f, 18f, dicePaint);
        canvas.drawRoundRect(diceRectangle, 18f, 18f, borderPaint);

        if (diceValue == 0)
        {
            return;
        }

        //pip positions
        float left = width * 0.28f;
        float centerX = width * 0.50f;
        float right = width * 0.72f;

        float top = height * 0.28f;
        float centerY = height * 0.50f;
        float bottom = height * 0.72f;

        float pipRadius = width * 0.075f;

        //draw correct pips
        if (diceValue == 1)
        {
            drawPip(canvas, centerX, centerY, pipRadius);
        }
        else if (diceValue == 2)
        {
            drawPip(canvas, left, top, pipRadius);
            drawPip(canvas, right, bottom, pipRadius);
        }
        else if (diceValue == 3)
        {
            drawPip(canvas, left, top, pipRadius);
            drawPip(canvas, centerX, centerY, pipRadius);
            drawPip(canvas, right, bottom, pipRadius);
        }
        else if (diceValue == 4)
        {
            drawPip(canvas, left, top, pipRadius);
            drawPip(canvas, right, top, pipRadius);
            drawPip(canvas, left, bottom, pipRadius);
            drawPip(canvas, right, bottom, pipRadius);
        }
        else if (diceValue == 5)
        {
            drawPip(canvas, left, top, pipRadius);
            drawPip(canvas, right, top, pipRadius);
            drawPip(canvas, centerX, centerY, pipRadius);
            drawPip(canvas, left, bottom, pipRadius);
            drawPip(canvas, right, bottom, pipRadius);
        }
        else if (diceValue == 6)
        {
            drawPip(canvas, left, top, pipRadius);
            drawPip(canvas, right, top, pipRadius);
            drawPip(canvas, left, centerY, pipRadius);
            drawPip(canvas, right, centerY, pipRadius);
            drawPip(canvas, left, bottom, pipRadius);
            drawPip(canvas, right, bottom, pipRadius);
        }
    }

    //draw one pip
    private void drawPip(Canvas canvas, float x, float y, float radius)
    {
        canvas.drawCircle(x, y, radius, pipPaint);
    }
}
