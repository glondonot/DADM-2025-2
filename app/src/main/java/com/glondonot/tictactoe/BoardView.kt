package com.glondonot.tictactoe

import android.content.Context
import android.graphics.*
import android.media.AudioManager
import android.media.ToneGenerator
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat

class BoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val GRID_WIDTH = 6f
    }

    // Game reference
    private var mGame: TicTacToeGame? = null

    // Drawing objects
    private val mPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val mLinePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Bitmaps for X and O
    private var mXBitmap: Bitmap? = null
    private var mOBitmap: Bitmap? = null

    // Board dimensions
    private var mBoardWidth = 0f
    private var mBoardHeight = 0f
    private var mCellWidth = 0f
    private var mCellHeight = 0f

    // Touch callback
    private var mOnCellClickListener: ((position: Int) -> Unit)? = null

    // Sound effects
    private var mToneGenerator: ToneGenerator? = null

    init {
        initialize()
    }

    private fun initialize() {
        // Setup paint for grid lines
        mLinePaint.apply {
            color = ContextCompat.getColor(context, android.R.color.black)
            strokeWidth = GRID_WIDTH
            style = Paint.Style.STROKE
        }

        // Load bitmaps from vector drawables
        loadBitmaps()
        
        // Initialize sound effects
        initializeSounds()
    }

    private fun loadBitmaps() {
        try {
            // Create bitmaps from vector drawables
            val xDrawable = ContextCompat.getDrawable(context, R.drawable.x_mark)
            val oDrawable = ContextCompat.getDrawable(context, R.drawable.o_mark)

            if (xDrawable != null && oDrawable != null) {
                val size = 200 // Base size for bitmaps
                
                // Create X bitmap
                mXBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val xCanvas = Canvas(mXBitmap!!)
                xDrawable.setBounds(0, 0, size, size)
                xDrawable.draw(xCanvas)

                // Create O bitmap
                mOBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val oCanvas = Canvas(mOBitmap!!)
                oDrawable.setBounds(0, 0, size, size)
                oDrawable.draw(oCanvas)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun initializeSounds() {
        try {
            // Create ToneGenerator for sound effects
            mToneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 50) // 50% volume
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setGame(game: TicTacToeGame) {
        mGame = game
    }

    fun setOnCellClickListener(listener: (position: Int) -> Unit) {
        mOnCellClickListener = listener
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)
        
        // Make it square
        val size = minOf(width, height)
        
        mBoardWidth = size.toFloat()
        mBoardHeight = size.toFloat()
        mCellWidth = mBoardWidth / 3
        mCellHeight = mBoardHeight / 3

        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw the grid
        drawGrid(canvas)

        // Draw X's and O's
        drawMarks(canvas)
    }

    private fun drawGrid(canvas: Canvas) {
        // Draw vertical lines
        for (i in 1..2) {
            val x = i * mCellWidth
            canvas.drawLine(x, 0f, x, mBoardHeight, mLinePaint)
        }

        // Draw horizontal lines
        for (i in 1..2) {
            val y = i * mCellHeight
            canvas.drawLine(0f, y, mBoardWidth, y, mLinePaint)
        }

        // Draw border
        canvas.drawRect(0f, 0f, mBoardWidth, mBoardHeight, mLinePaint)
    }

    private fun drawMarks(canvas: Canvas) {
        mGame?.let { game ->
            for (i in 0..8) {
                val row = i / 3
                val col = i % 3
                
                val occupant = game.getBoardOccupant(i)
                
                if (occupant != TicTacToeGame.OPEN_SPOT) {
                    val left = col * mCellWidth
                    val top = row * mCellHeight
                    val right = left + mCellWidth
                    val bottom = top + mCellHeight
                    
                    val bitmap = if (occupant == TicTacToeGame.HUMAN_PLAYER) mXBitmap else mOBitmap
                    
                    bitmap?.let {
                        val destRect = RectF(
                            left + mCellWidth * 0.1f,
                            top + mCellHeight * 0.1f,
                            right - mCellWidth * 0.1f,
                            bottom - mCellHeight * 0.1f
                        )
                        canvas.drawBitmap(it, null, destRect, mPaint)
                    }
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = event.x
            val y = event.y
            
            // Calculate which cell was touched
            val col = (x / mCellWidth).toInt()
            val row = (y / mCellHeight).toInt()
            
            if (col in 0..2 && row in 0..2) {
                val position = row * 3 + col
                mOnCellClickListener?.invoke(position)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    fun playSound(isHuman: Boolean) {
        try {
            mToneGenerator?.let { tg ->
                if (isHuman) {
                    // Higher pitched tone for human player
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP, 150) // 150ms duration
                } else {
                    // Lower pitched tone for computer player  
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 150) // 150ms duration
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playWinSound() {
        try {
            mToneGenerator?.let { tg ->
                // Victory sound - ascending tones
                tg.startTone(ToneGenerator.TONE_PROP_ACK, 200)
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    tg.startTone(ToneGenerator.TONE_DTMF_1, 300)
                }, 250)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playLoseSound() {
        try {
            mToneGenerator?.let { tg ->
                // Defeat sound - descending tones
                tg.startTone(ToneGenerator.TONE_PROP_NACK, 400)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playTieSound() {
        try {
            mToneGenerator?.let { tg ->
                // Tie sound - neutral tone
                tg.startTone(ToneGenerator.TONE_PROP_PROMPT, 300)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun releaseSounds() {
        try {
            mToneGenerator?.release()
            mToneGenerator = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getCellWidth(): Float = mCellWidth
    fun getCellHeight(): Float = mCellHeight
}