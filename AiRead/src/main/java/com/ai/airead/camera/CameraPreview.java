package com.ai.airead.camera;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PaintFlagsDrawFilter;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;
import android.os.Build;
import android.util.AttributeSet;
import android.view.SurfaceHolder;

import com.ai.airead.view.ratio.AspectRatioSurfaceView;


/**
 * Author: star
 * Time: 2021/4/26    11:12
 * Description: CameraPreview
 */
public class CameraPreview extends AspectRatioSurfaceView implements SurfaceHolder.Callback {

    private static final String TAG = CameraPreview.class.getSimpleName();

    private Context mContext;

    private SurfaceStateCallback mSurfaceStateCallback;

    public CameraPreview(Context context) {
        super(context);
        mContext = context;
        getHolder().addCallback(this);
    }

    public CameraPreview(Context context, AttributeSet attrs) {
        super(context, attrs);
        mContext = context;
        getHolder().addCallback(this);
    }

    public CameraPreview(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        mContext = context;
        getHolder().addCallback(this);
    }

    public interface SurfaceStateCallback {
        void onSurfaceCreated(SurfaceHolder holder);

        void onSurfaceChanged();

        void onSurfaceDestroyed();
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        if (mSurfaceStateCallback != null)
            mSurfaceStateCallback.onSurfaceCreated(holder);
        setWillNotDraw(false);
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        if (mSurfaceStateCallback != null)
            mSurfaceStateCallback.onSurfaceChanged();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        if (mSurfaceStateCallback != null)
            mSurfaceStateCallback.onSurfaceDestroyed();
    }


    public void setSurfaceStateCallback(SurfaceStateCallback callback) {
        this.mSurfaceStateCallback = callback;
    }

    @Override
    public void draw(Canvas canvas) {
        Path path = new Path();
        int w = getWidth();
        int h = getHeight();
        RectF rectF = new RectF(0,0,w,h);
        path.addRoundRect(rectF,h/2,w/2, Path.Direction.CW);
        canvas.setDrawFilter(new PaintFlagsDrawFilter(0, Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG));

        if (Build.VERSION.SDK_INT >= 26) {
            canvas.clipPath(path);
        } else {
            canvas.clipPath(path, Region.Op.REPLACE);
        }

        super.draw(canvas);
    }
}

