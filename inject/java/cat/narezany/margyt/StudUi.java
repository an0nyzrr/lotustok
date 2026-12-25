package cat.narezany.margyt;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.List;

/** Android rendering of TemporaryLooker22's Stud UI. See assets/StudUI-LICENSE.txt. */
final class StudUi {
    private static final String KEY = "settings_stud_ui";
    static boolean enabled(Context c) {
        return c.getSharedPreferences(Margy.PREFS, 0).getBoolean(KEY, false);
    }
    static void enable(Context c, boolean on) {
        c.getSharedPreferences(Margy.PREFS, 0).edit().putBoolean(KEY, on).apply();
    }
    static String title() { return Local.of("Оформление Stud UI"); }

    // Top, middle, bottom, lower lip, outer border, lettering stroke.
    static final int[] BLUE = {0xff8fe3fc,0xff4fb4fd,0xff0c78ef,0xff02447d,0xff012e33,0xff022826};
    static final int[] GREEN = {0xfff3fe55,0xffaeff00,0xff32fb10,0xff088306,0xff0f3304,0xff1a2402};
    static final int[] RED = {0xfffd027a,0xffff004d,0xffef020e,0xff8c0000,0xff2a0410,0xff26020a};
    private static final int[] GOLD = {0xfffff082,0xffffce32,0xffffa000,0xffaa6400,0xff3c2000,0xff462800};
    private static final int[] PURPLE = {0xffe282ff,0xffaa3cff,0xff7814e6,0xff5a0a96,0xff1e0032,0xff28003c};
    private static final int[][] COLORS = {GOLD, BLUE, PURPLE, GREEN, RED};

    private static int dp(Context c, int n) {
        return Math.round(c.getResources().getDisplayMetrics().density * n);
    }

    static void face(View view, int[] theme) {
        view.setBackground(new Face(theme, view.getResources().getDisplayMetrics().density));
    }

    private static final class Face extends Drawable {
        final int[] colors;
        final float u;
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path streak = new Path();
        Shader gradient;

        Face(int[] colors, float density) { this.colors = colors; u = density; }

        @Override protected void onBoundsChange(Rect b) {
            gradient = new LinearGradient(0, 0, 0, Math.max(1, b.height()-6*u),
                    new int[]{colors[0],colors[1],colors[2]}, null, Shader.TileMode.CLAMP);
        }
        @Override public boolean isStateful() { return true; }
        @Override protected boolean onStateChange(int[] state) {
            invalidateSelf();
            return true;
        }
        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width(), h = b.height();
            float down = 0;
            for (int state : getState()) if (state == android.R.attr.state_pressed) down = 3*u;
            canvas.save();
            canvas.translate(b.left, b.top);
            p.setColor(colors[4]);
            canvas.drawRect(0,down,w,h,p);
            p.setColor(colors[3]);
            canvas.drawRect(2*u,2*u+down,w-2*u,h-2*u,p);
            canvas.clipRect(2*u,2*u+down,w-2*u,h-6*u+down);
            canvas.translate(0, down);
            p.setShader(gradient);
            canvas.drawPaint(p);
            p.setShader(null);
            for (float y=10*u; y<h; y+=17*u) {
                for (float x=9*u; x<w; x+=17*u) {
                    p.setColor(0x27002042);
                    canvas.drawCircle(x,y+u,5*u,p);
                    p.setColor(0x38ffffff);
                    canvas.drawCircle(x,y-u,5*u,p);
                }
            }
            stripe(canvas,w*.22f,h,18*u,0x33ffffff);
            stripe(canvas,w*.75f,h,9*u,0x19002042);
            p.setColor(0x99ffffff);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(u);
            canvas.drawRect(2.5f*u,2.5f*u,w-2.5f*u,h-6.5f*u,p);
            p.setStyle(Paint.Style.FILL);
            canvas.restore();
        }
        void stripe(Canvas c,float x,float h,float width,int color) {
            streak.reset();
            streak.moveTo(x,0);
            streak.rLineTo(width,0);
            streak.rLineTo(-h*.6f,h);
            streak.rLineTo(-width,0);
            streak.close();
            p.setColor(color);
            c.drawPath(streak,p);
        }
        @Override public void setAlpha(int alpha) { p.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { p.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static Typeface font;
    private static Typeface font(Context c, int weight) {
        if (font == null) {
            try { font = Typeface.createFromAsset(c.getAssets(), "margyt/Montserrat.ttf"); }
            catch (RuntimeException missing) { font = Typeface.DEFAULT_BOLD; }
        }
        return Typeface.create(font, weight, false);
    }

    private static final class Lettering extends TextView {
        final int ink;
        Lettering(Context c, String text, int size, int ink) {
            super(c);
            this.ink = ink;
            setText(text);
            setTextColor(Color.WHITE);
            setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
            setTypeface(font(c, 900));
            setGravity(Gravity.CENTER);
            setPadding(dp(c,5), dp(c,3), dp(c,5), dp(c,7));
        }
        @Override protected void onDraw(Canvas canvas) {
            Paint p = getPaint();
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(dp(getContext(),3));
            p.setStyle(Paint.Style.FILL_AND_STROKE);
            p.setColor(ink);
            canvas.save();
            canvas.translate(getCompoundPaddingLeft(), getExtendedPaddingTop()
                    + Math.max(0, getHeight()-getExtendedPaddingTop()-getExtendedPaddingBottom()-getLayout().getHeight())/2f);
            getLayout().draw(canvas);
            canvas.translate(0,dp(getContext(),2));
            getLayout().draw(canvas);
            canvas.restore();
            p.setStyle(Paint.Style.FILL);
            super.onDraw(canvas);
        }
    }

    static TextView banner(Context c, String text) {
        TextView v = new Lettering(c,text,18,RED[5]);
        face(v, RED);
        v.setMinimumHeight(dp(c,48));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(c,12),dp(c,14),dp(c,12),dp(c,6));
        v.setLayoutParams(lp);
        return v;
    }

    static View button(Context c, String text, Runnable tap, int[] theme) {
        TextView v = new Lettering(c,text,15,theme[5]);
        face(v,theme);
        v.setOnClickListener(clicked -> tap.run());
        Motion.touch(v);
        return v;
    }

    static View sections(Context c, List<SettingsHome.Section> list) {
        LinearLayout panel = new LinearLayout(c);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(0xee142739);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(c,12),dp(c,12),dp(c,12),0);
        panel.setLayoutParams(lp);
        TextView header = banner(c, Local.of("РАЗДЕЛЫ"));
        panel.addView(header, new LinearLayout.LayoutParams(-1,-2));
        for (int i=0; i<list.size(); i++) {
            SettingsHome.Section item = list.get(i);
            int[] theme = COLORS[i % COLORS.length];
            LinearLayout row = new LinearLayout(c);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundColor(0xff30495e);
            int pad = dp(c,8);
            row.setPadding(pad,pad,pad,pad);
            ImageView icon = new ImageView(c);
            icon.setImageDrawable(SettingsGlyph.make(item.icon,theme[4]));
            icon.setPadding(pad,pad,pad,pad+dp(c,4));
            icon.setRotation(-6);
            icon.setDuplicateParentStateEnabled(true);
            face(icon,theme);
            row.addView(icon,dp(c,46),dp(c,48));
            LinearLayout copy = new LinearLayout(c);
            copy.setOrientation(LinearLayout.VERTICAL);
            copy.setPadding(pad,0,pad,0);
            Lettering name = new Lettering(c,item.title,16,0xff110d20);
            name.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            name.setPadding(dp(c,2),0,dp(c,2),dp(c,3));
            copy.addView(name);
            if (!item.note.isEmpty()) {
                TextView note = new TextView(c);
                note.setText(item.note);
                note.setTextColor(0xffe0f1ff);
                note.setTextSize(12);
                note.setTypeface(font(c,700));
                copy.addView(note);
            }
            row.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
            ImageView arrow = new ImageView(c);
            arrow.setImageDrawable(SettingsGlyph.make("arrow_forward",theme[4]));
            arrow.setPadding(pad,pad,pad,pad+dp(c,4));
            arrow.setDuplicateParentStateEnabled(true);
            face(arrow,theme);
            row.addView(arrow,dp(c,40),dp(c,40));
            row.setContentDescription(item.title + ". " + item.note);
            row.setOnClickListener(v -> item.open.run());
            Motion.touch(row);
            LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(-1,-2);
            at.setMargins(dp(c,3),dp(c,3),dp(c,3),0);
            panel.addView(row,at);
        }
        panel.setPadding(0,0,0,dp(c,3));
        return panel;
    }
}
