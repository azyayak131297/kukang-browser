package id.kukang.browser;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.database.Cursor;
import android.os.Environment;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.SslErrorHandler;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends Activity {
    private static final String HOME = "about:home";
    private static final int CURRENT_VERSION_CODE = 27;
    private static final String CURRENT_VERSION_NAME = "0.27";
    private static final String UPDATE_URL =
            "https://github.com/azyayak131297/kukang-browser/releases/latest/download/update.json";
    private static final String UA_TV = "Mozilla/5.0 (SMART-TV; Linux; Tizen 6.0) AppleWebKit/537.36 (KHTML, like Gecko) SamsungBrowser/4.0 Chrome/76.0.3809.146 TV Safari/537.36";
    private static final String UA_DESKTOP = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/106.0.0.0 Safari/537.36";
    private static final String UA_ANDROID = "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";
    private static final int MODE_TV = 0;
    private static final int MODE_DESKTOP = 1;
    private static final int MODE_ANDROID = 2;
    private static final Set<String> AD_HOSTS = new HashSet<String>(Arrays.asList(
            "doubleclick.net", "googlesyndication.com", "googleadservices.com", "adservice.google.com",
            "pagead2.googlesyndication.com", "ads.youtube.com", "ad.doubleclick.net", "stats.g.doubleclick.net",
            "amazon-adsystem.com", "adsystem.amazon.com", "taboola.com", "outbrain.com", "mgid.com",
            "propellerads.com", "popads.net", "popcash.net", "adsterra.com", "exoclick.com", "juicyads.com",
            "trafficjunky.net", "hilltopads.net", "clickadu.com", "adcash.com", "bidvertiser.com",
            "revcontent.com", "content.ad", "zergnet.com", "sharethrough.com", "criteo.com", "criteo.net",
            "rubiconproject.com", "pubmatic.com", "openx.net", "appnexus.com", "adnxs.com", "smartadserver.com",
            "yieldmo.com", "indexww.com", "casalemedia.com", "media.net", "infolinks.com", "kontera.com",
            "viglink.com", "skimresources.com", "hotjar.com", "fullstory.com", "mouseflow.com", "clarity.ms",
            "connect.facebook.net", "analytics.twitter.com", "ads-twitter.com", "ads.linkedin.com",
            "bat.bing.com", "ads.yahoo.com", "gemini.yahoo.com", "advertising.com", "adform.net",
            "moatads.com", "doubleverify.com", "iasds01.com", "scorecardresearch.com", "quantserve.com",
            "adroll.com", "mathtag.com", "bluekai.com", "exelator.com", "demdex.net", "omtrdc.net",
            "everesttech.net", "serving-sys.com", "flashtalking.com", "sizmek.com", "adition.com",
            "yieldlab.net", "stroeerdigitalmedia.de", "plista.com", "ligatus.com", "teads.tv",
            "spotxchange.com", "spotx.tv", "springserve.com", "connatix.com", "dianomi.com",
            "freeskreen.com", "adsrvr.org", "bidswitch.net", "smaato.net", "inmobi.com", "mopub.com",
            "unityads.unity3d.com", "applovin.com", "vungle.com", "chartboost.com", "ironsrc.com",
            "tapjoy.com", "adcolony.com", "fyber.com", "startapp.com", "leadbolt.com", "airpush.com",
            "onclickads.net", "popunder.net", "trafficstars.com", "ero-advertising.com", "plugrush.com",
            "adxpansion.com", "trafficfactory.biz", "adnium.com", "ad-maven.com", "admaven.com",
            "richads.com", "pushground.com", "evadav.com", "rollerads.com", "push.house", "datspush.com"
    ));

    private WebView web;
    private EditText address;
    private TextView status;
    private TextView cursor;
    private ProgressBar progress;
    private LinearLayout homePanel;
    private android.widget.ScrollView homeScroll;
    private FrameLayout root;
    private View customView;
    private WebChromeClient.CustomViewCallback customCallback;
    private SharedPreferences prefs;
    private boolean adBlock = true;
    private int browserMode = MODE_TV;
    private boolean cursorMode = true;
    private int blocked = 0;
    private float cursorX = 480f;
    private float cursorY = 300f;
    private long pendingDownloadId = -1;
    private long promptedDownloadId = -1;
    private String pendingSha256 = "";
    private BroadcastReceiver updateReceiver;
    private final Handler cursorHandler = new Handler(Looper.getMainLooper());
    private final Runnable hideCursorRunnable = new Runnable() {
        public void run() { cursor.setVisibility(View.GONE); }
    };

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) d.setStroke(dp(strokeDp), strokeColor);
        return d;
    }

    private StateListDrawable focusBg(int normal, int focused, int radiusDp) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused},
                rounded(focused, radiusDp, Color.rgb(0, 168, 255), 2));
        states.addState(new int[]{android.R.attr.state_pressed},
                rounded(focused, radiusDp, Color.rgb(0, 168, 255), 2));
        states.addState(new int[]{}, rounded(normal, radiusDp, Color.argb(70, 255, 255, 255), 1));
        return states;
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(17);
        b.setFocusable(true);
        b.setAllCaps(false);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setBackground(focusBg(Color.argb(55, 255, 255, 255), Color.rgb(18, 54, 94), 14));
        b.setPadding(dp(4), 0, dp(4), 0);
        return b;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final Thread.UncaughtExceptionHandler lama = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread t, Throwable e) {
                try { java.io.FileWriter w = new java.io.FileWriter(new java.io.File(getExternalFilesDir(null), "crash.txt"));
                    w.write(android.util.Log.getStackTraceString(e)); w.close(); } catch (Exception ignored) {}
                if (lama != null) lama.uncaughtException(t, e);
            }
        });
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("kukang_browser", MODE_PRIVATE);
        adBlock = prefs.getBoolean("adblock", true);
        browserMode = prefs.getInt("browser_mode", prefs.getBoolean("desktop_ua", false) ? MODE_DESKTOP : MODE_TV);
        cursorMode = prefs.getBoolean("cursor", true);
        pendingDownloadId = prefs.getLong("pending_download_id", -1);
        pendingSha256 = prefs.getString("pending_sha256", "");
        buildUi();
        showHome();
        try { java.io.File cf = new java.io.File(getExternalFilesDir(null), "crash.txt");
            if (cf.exists() && cf.length() > 0) { byte[] buf = new byte[(int) Math.min(cf.length(), 3000)];
                java.io.FileInputStream in = new java.io.FileInputStream(cf); int n = in.read(buf); in.close(); cf.delete();
                new AlertDialog.Builder(this).setTitle("Crash terakhir tercatat")
                    .setMessage(new String(buf, 0, Math.max(n,0))).setPositiveButton("Tutup", null).show(); }
        } catch (Exception ignored) {}
        if (prefs.getBoolean("auto_update", true)) checkForUpdate(false);
    }

    private void buildUi() {
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(5, 10, 18));

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        root.addView(column, new FrameLayout.LayoutParams(-1, -1));

        boolean portrait = getResources().getDisplayMetrics().widthPixels <
                getResources().getDisplayMetrics().heightPixels;
        LinearLayout barWrap = new LinearLayout(this);
        barWrap.setOrientation(LinearLayout.VERTICAL);
        barWrap.setPadding(dp(10), dp(8), dp(10), dp(5));
        GradientDrawable barBg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.rgb(5, 10, 18), Color.rgb(10, 22, 38), Color.rgb(16, 20, 42)});
        barWrap.setBackground(barBg);
        column.addView(barWrap, new LinearLayout.LayoutParams(-1, portrait ? dp(112) : dp(66)));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(portrait ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(6), dp(6), dp(6), dp(6));
        bar.setBackground(rounded(Color.argb(220, 8, 17, 30), 20, Color.argb(110, 0, 168, 255), 1));
        barWrap.addView(bar, new LinearLayout.LayoutParams(-1, -1));

        Button back = button("\u2039");
        Button forward = button("\u203a");
        Button reload = button("\u21bb");
        Button home = button("\u2302");
        Button menu = button("\u2630");
        Button go = button("GO");
        go.setTextSize(14);
        go.setTextColor(Color.WHITE);
        go.setBackground(focusBg(Color.rgb(229, 9, 20), Color.rgb(255, 42, 50), 15));

        address = new EditText(this);
        address.setSingleLine(true);
        address.setTextColor(Color.WHITE);
        address.setHintTextColor(Color.rgb(165, 184, 205));
        address.setHint("\uD83D\uDD12  Ketik alamat atau pencarian\u2026");
        address.setTextSize(15);
        address.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        address.setBackground(focusBg(Color.rgb(13, 27, 46), Color.rgb(18, 42, 71), 15));
        address.setPadding(dp(14), 0, dp(14), 0);
        address.setSelectAllOnFocus(true);

        if (portrait) {
            LinearLayout addressRow = new LinearLayout(this);
            addressRow.setOrientation(LinearLayout.HORIZONTAL);
            addressRow.setGravity(Gravity.CENTER_VERTICAL);
            bar.addView(addressRow, new LinearLayout.LayoutParams(-1, 0, 1f));
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, -1, 1f);
            alp.setMargins(0, 0, dp(6), 0);
            addressRow.addView(address, alp);
            addressRow.addView(go, new LinearLayout.LayoutParams(dp(62), -1));
            LinearLayout navRow = new LinearLayout(this);
            navRow.setOrientation(LinearLayout.HORIZONTAL);
            navRow.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, 0, 1f);
            nlp.setMargins(0, dp(6), 0, 0);
            bar.addView(navRow, nlp);
            Button[] nav = new Button[]{back, forward, reload, home, menu};
            for (int i = 0; i < nav.length; i++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
                lp.setMargins(i == 0 ? 0 : dp(5), 0, 0, 0);
                navRow.addView(nav[i], lp);
            }
        } else {
            Button[] left = new Button[]{back, forward, reload};
            for (int i = 0; i < left.length; i++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(46), -1);
                lp.setMargins(i == 0 ? 0 : dp(5), 0, 0, 0);
                bar.addView(left[i], lp);
            }
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, -1, 1f);
            alp.setMargins(dp(8), 0, dp(8), 0);
            bar.addView(address, alp);
            bar.addView(go, new LinearLayout.LayoutParams(dp(64), -1));
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(46), -1);
            hlp.setMargins(dp(6), 0, 0, 0);
            bar.addView(home, hlp);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(dp(46), -1);
            mlp.setMargins(dp(5), 0, 0, 0);
            bar.addView(menu, mlp);
        }

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);
        column.addView(progress, new LinearLayout.LayoutParams(-1, dp(4)));

        FrameLayout stage = new FrameLayout(this);
        column.addView(stage, new LinearLayout.LayoutParams(-1, 0, 1f));

        web = new WebView(this);
        web.setFocusable(true);
        web.setFocusableInTouchMode(true);
        stage.addView(web, new FrameLayout.LayoutParams(-1, -1));
        setupWebView();

        homePanel = new LinearLayout(this);
        homePanel.setOrientation(LinearLayout.VERTICAL);
        homePanel.setGravity(Gravity.CENTER_HORIZONTAL);
        homePanel.setPadding(dp(portrait ? 18 : 42), dp(14), dp(portrait ? 18 : 42), dp(12));
        GradientDrawable homeBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.rgb(5, 10, 18), Color.rgb(8, 20, 38), Color.rgb(11, 11, 22)});
        homePanel.setBackground(homeBg);
        homeScroll = new android.widget.ScrollView(this);
        homeScroll.setFillViewport(true);
        homeScroll.addView(homePanel, new android.widget.ScrollView.LayoutParams(-1, -2));
        stage.addView(homeScroll, new FrameLayout.LayoutParams(-1, -1));

        FrameLayout hero = new FrameLayout(this);
        hero.setBackground(rounded(Color.rgb(13, 27, 46), 24, Color.argb(170, 0, 168, 255), 1));
        hero.setPadding(dp(3), dp(3), dp(3), dp(3));
        LinearLayout.LayoutParams heroLp = new LinearLayout.LayoutParams(
                -1, portrait ? dp(210) : dp(220));
        heroLp.gravity = Gravity.CENTER_HORIZONTAL;
        homePanel.addView(hero, heroLp);
        ImageView mascot = new ImageView(this);
        int mascotId = getResources().getIdentifier(portrait ? "kukang_portrait" : "kukang_landscape", "drawable", getPackageName());
        if (mascotId != 0) mascot.setImageResource(mascotId);
        mascot.setScaleType(ImageView.ScaleType.FIT_CENTER);
        hero.addView(mascot, new FrameLayout.LayoutParams(-1, -1));
        TextView badge = new TextView(this);
        badge.setText("  BADAK JAWA LAUNCHER  ");
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(12);
        badge.setBackground(rounded(Color.rgb(229, 9, 20), 8, 0, 0));
        badge.setPadding(dp(8), dp(5), dp(8), dp(5));
        FrameLayout.LayoutParams badgeLp = new FrameLayout.LayoutParams(-2, -2);
        badgeLp.gravity = Gravity.TOP | Gravity.LEFT;
        badgeLp.setMargins(dp(14), dp(14), 0, 0);
        hero.addView(badge, badgeLp);

        View scrim = new View(this);
        GradientDrawable scrimBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.TRANSPARENT, Color.argb(55, 0, 0, 0), Color.argb(225, 3, 8, 16)});
        scrim.setBackground(scrimBg);
        hero.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout heroText = new LinearLayout(this);
        heroText.setOrientation(LinearLayout.VERTICAL);
        heroText.setPadding(dp(18), 0, dp(18), dp(14));
        FrameLayout.LayoutParams heroTextLp = new FrameLayout.LayoutParams(-1, -2);
        heroTextLp.gravity = Gravity.BOTTOM | Gravity.LEFT;
        hero.addView(heroText, heroTextLp);

        TextView title = new TextView(this);
        title.setText("Badak Jawa");
        title.setTextColor(Color.WHITE);
        title.setTextSize(portrait ? 30 : 36);
        title.setShadowLayer(8, 0, 2, Color.BLACK);
        heroText.addView(title, new LinearLayout.LayoutParams(-1, dp(44)));

        TextView sub = new TextView(this);
        sub.setText("Launcher semua project kamu di STB");
        sub.setTextColor(Color.rgb(170, 216, 255));
        sub.setTextSize(14);
        sub.setShadowLayer(6, 0, 1, Color.BLACK);
        heroText.addView(sub, new LinearLayout.LayoutParams(-1, dp(26)));

        LinearLayout cta = new LinearLayout(this);
        cta.setOrientation(LinearLayout.HORIZONTAL);
        cta.setPadding(0, dp(10), 0, 0);
        heroText.addView(cta, new LinearLayout.LayoutParams(-1, dp(48)));
        addHomeButton(cta, "\u25b6 Buka Launcher", "https://str99max-hub.vercel.app", true);
        addHomeButton(cta, "Tonton Kukang", "https://kukangjawa.vercel.app", false);

        LinearLayout chips = new LinearLayout(this);
        chips.setOrientation(LinearLayout.HORIZONTAL);
        chips.setPadding(0, dp(12), 0, 0);
        homePanel.addView(chips, new LinearLayout.LayoutParams(-1, dp(44)));
        addChip(chips, "Semua", null, true);
        addChip(chips, "Film", "https://kukangjawa.vercel.app", false);
        addChip(chips, "Series", "https://kukangjawa.vercel.app", false);
        addChip(chips, "Anime", "https://kukangjawa.vercel.app", false);
        addChip(chips, "Live TV", "https://www.youtube.com/tv", false);

        LinearLayout searchRow = new LinearLayout(this);
        searchRow.setOrientation(LinearLayout.HORIZONTAL);
        searchRow.setGravity(Gravity.CENTER_VERTICAL);
        searchRow.setPadding(dp(6), dp(4), dp(6), dp(4));
        searchRow.setBackground(rounded(Color.rgb(13, 27, 46), 999, Color.rgb(36, 64, 95), 1));
        homePanel.addView(searchRow, new LinearLayout.LayoutParams(-1, dp(56)));
        final EditText homeSearch = new EditText(this);
        homeSearch.setHint("Cari\u2026");
        homeSearch.setHintTextColor(Color.rgb(140, 165, 190));
        homeSearch.setTextColor(Color.WHITE);
        homeSearch.setTextSize(16);
        homeSearch.setSingleLine(true);
        homeSearch.setBackgroundColor(Color.TRANSPARENT);
        homeSearch.setPadding(dp(14), 0, dp(8), 0);
        searchRow.addView(homeSearch, new LinearLayout.LayoutParams(0, -1, 1f));
        addSearchButton(searchRow, "Google", homeSearch, false);
        addSearchButton(searchRow, "YouTube", homeSearch, true);

        TextView section = new TextView(this);
        section.setText("Project kamu");
        section.setTextColor(Color.rgb(0, 168, 255));
        section.setTextSize(14);
        section.setPadding(dp(4), dp(12), 0, dp(4));
        homePanel.addView(section, new LinearLayout.LayoutParams(-1, dp(36)));

        String[][] projects = new String[][]{
                {"\uD83C\uDFAC\nKukang Jawa\nFilm & Series", "https://kukangjawa.vercel.app"},
                {"\uD83D\uDCC8\nLutung Jawa\nTrading Desk", "https://trading-desk-xau-btcusd.vercel.app"},
                {"\uD83D\uDDA5\nLanHub\nJaringan kantor", "http://satrio:5174"},
                {"\uD83D\uDC31\nMochi\nAnimasi desktop", "https://mochi-desktop-animasi.vercel.app"},
                {"\u25b6\nYouTube TV\nyoutube.com/tv", "https://www.youtube.com/tv"},
                {"\uD83D\uDD0E\nGoogle\ngoogle.com", "https://www.google.com"},
                {"\uD83E\uDD8F\nBadak Jawa Web\nLauncher online", "https://str99max-hub.vercel.app"},
                {"\uD83C\uDF10\nWikipedia\nid.wikipedia.org", "https://id.wikipedia.org"}
        };
        int perRow = portrait ? 2 : 4;
        for (int i = 0; i < projects.length; i += perRow) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            homePanel.addView(row, new LinearLayout.LayoutParams(-1, dp(92)));
            for (int k = i; k < Math.min(i + perRow, projects.length); k++) {
                addBookmark(row, projects[k][0], projects[k][1]);
            }
        }

        TextView help = new TextView(this);
        help.setText("D-pad: pilih \u00b7 OK: buka \u00b7 Back: kembali \u00b7 Menu: AdBlock / Mode / update");
        help.setTextColor(Color.rgb(150, 178, 205));
        help.setTextSize(13);
        help.setGravity(Gravity.CENTER);
        help.setPadding(dp(12), dp(8), dp(12), 0);
        homePanel.addView(help, new LinearLayout.LayoutParams(-1, dp(42)));

        status = new TextView(this);
        status.setTextColor(Color.rgb(185, 220, 240));
        status.setTextSize(13);
        status.setPadding(dp(12), dp(4), dp(12), dp(4));
        status.setBackground(rounded(Color.rgb(5, 10, 18), 0, 0, 0));
        column.addView(status, new LinearLayout.LayoutParams(-1, dp(28)));

        cursor = new TextView(this);
        cursor.setText("➤");
        cursor.setTextColor(Color.rgb(242, 181, 68));
        cursor.setTextSize(30);
        cursor.setShadowLayer(4, 2, 2, Color.BLACK);
        cursor.setVisibility(View.GONE);
        root.addView(cursor, new FrameLayout.LayoutParams(dp(42), dp(42)));

        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { goBack(); }
        });
        forward.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { if (web.canGoForward()) web.goForward(); }
        });
        reload.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { if (homePanel.getVisibility() != View.VISIBLE) web.reload(); }
        });
        home.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showHome(); }
        });
        menu.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showMenu(); }
        });
        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openAddress(address.getText().toString()); }
        });
        address.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                openAddress(address.getText().toString());
                return true;
            }
        });

        setContentView(root);
        updateStatus("Siap");
    }

    private void addHomeButton(LinearLayout row, String text, final String url, boolean primary) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(primary ? Color.BLACK : Color.WHITE);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setFocusable(true);
        b.setBackground(focusBg(primary ? Color.WHITE : Color.argb(70, 255, 255, 255), Color.rgb(0, 168, 255), 14));
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { loadUrl(url); }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1f);
        lp.setMargins(dp(4), 0, dp(4), 0);
        row.addView(b, lp);
    }

    private void addChip(LinearLayout row, String text, final String url, boolean active) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(active ? Color.rgb(0, 24, 42) : Color.rgb(199, 215, 232));
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setFocusable(true);
        b.setMinWidth(0);
        b.setBackground(focusBg(active ? Color.rgb(0, 168, 255) : Color.rgb(13, 27, 46), Color.rgb(0, 168, 255), 999));
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (url == null) showHome(); else loadUrl(url);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38), 1f);
        lp.setMargins(dp(3), 0, dp(3), 0);
        row.addView(b, lp);
    }

    private void addSearchButton(LinearLayout row, String text, final EditText input, final boolean youtube) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setFocusable(true);
        b.setBackground(focusBg(youtube ? Color.rgb(229, 9, 20) : Color.rgb(0, 120, 215), Color.rgb(0, 168, 255), 999));
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String q = input.getText().toString().trim();
                try {
                    String encoded = java.net.URLEncoder.encode(q, "UTF-8");
                    if (q.length() == 0) {
                        loadUrl(youtube ? "https://www.youtube.com/tv" : "https://www.google.com");
                    } else if (youtube) {
                        loadUrl("https://www.youtube.com/results?search_query=" + encoded);
                    } else {
                        loadUrl("https://www.google.com/search?q=" + encoded);
                    }
                } catch (Exception e) {
                    loadUrl(youtube ? "https://www.youtube.com/tv" : "https://www.google.com");
                }
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(92), dp(44));
        lp.setMargins(dp(3), 0, dp(3), 0);
        row.addView(b, lp);
    }

    private void addBookmark(LinearLayout row, String label, final String url) {
        Button b = button(label);
        b.setTextSize(16);
        b.setLineSpacing(0, 1.12f);
        b.setGravity(Gravity.CENTER);
        b.setBackground(focusBg(Color.argb(225, 13, 27, 46), Color.rgb(18, 54, 94), 20));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(88), 1f);
        lp.setMargins(dp(6), dp(6), dp(6), dp(6));
        row.addView(b, lp);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { loadUrl(url); }
        });
    }

    private String modeName() {
        return browserMode == MODE_ANDROID ? "Android" : browserMode == MODE_DESKTOP ? "Desktop" : "TV";
    }

    private void applyModeSettings(WebSettings s) {
        boolean android = browserMode == MODE_ANDROID;
        s.setUserAgentString(android ? UA_ANDROID : browserMode == MODE_DESKTOP ? UA_DESKTOP : UA_TV);
        // Android: layout mengikuti lebar layar perangkat (mobile responsif).
        // TV/Desktop: viewport lebar seperti layar besar.
        s.setUseWideViewPort(!android);
        s.setLoadWithOverviewMode(!android);
        s.setTextZoom(100);
    }

    private void setupWebView() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadsImagesAutomatically(true);
        s.setBlockNetworkImage(false);
        applyModeSettings(s);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportMultipleWindows(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setAllowUniversalAccessFromFileURLs(false);
        s.setAllowFileAccessFromFileURLs(false);
        if (Build.VERSION.SDK_INT >= 21) {
            s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        }
        CookieManager.getInstance().setAcceptCookie(true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url == null) return false;
                String lower = url.toLowerCase(Locale.US);
                if (lower.startsWith("intent:") || lower.startsWith("market:") ||
                        lower.startsWith("whatsapp:") || lower.startsWith("tg:")) {
                    toast("Link aplikasi diblokir di browser TV");
                    return true;
                }
                if (lower.contains("playmogo") || lower.contains("dood") || lower.contains(".m3u8") || lower.contains(".mp4")) {
                    try { startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))); }
                    catch (Exception e) { toast("Tidak ada player luar"); }
                    return true;
                }
                if (adBlock && isAdUrl(url)) {
                    blocked++;
                    updateStatus("Redirect iklan diblokir");
                    return true;
                }
                return false;
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                if (adBlock && request != null && request.getUrl() != null) {
                    String url = request.getUrl().toString();
                    if (isAdUrl(url)) {
                        blocked++;
                        return new WebResourceResponse("text/plain", "UTF-8",
                                new ByteArrayInputStream(new byte[0]));
                    }
                }
                return null;
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                if (url != null && !HOME.equals(url)) address.setText(url);
                updateStatus("Memuat…");
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (url != null) address.setText(url);
                updateStatus("Selesai");
                String lowerUrl = url == null ? "" : url.toLowerCase(Locale.US);
                boolean dood = lowerUrl.contains("playmogo") || lowerUrl.contains("dood");
                if (!dood) {
                    if (adBlock) injectCosmeticBlock(view);
                    /* player minimal: tanpa injeksi */
                } else {
                    updateStatus("DoodStream mode aman");
                }
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                updateStatus("Gagal memuat: " + description);
            }

            @Override
            public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
                updateStatus("Mesin web crash, kembali ke launcher");
                toast("Streaming crash, kembali ke launcher Badak Jawa");
                showHome();
                return true;
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                handler.cancel();
                toast("Sertifikat situs tidak valid, halaman dibatalkan");
                updateStatus("SSL dibatalkan demi keamanan");
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progress.setProgress(newProgress);
                progress.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onPermissionRequest(PermissionRequest request) {
                // Izinkan protected-media (DRM/streaming) dari situs yang dibuka.
                request.deny();
            }


            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                // Player aman: video tetap inline, tidak fullscreen paksa.
                // Fullscreen custom view adalah pemicu crash di WebView tua.
                callback.onCustomViewHidden();
                toast("Video diputar inline (mode aman)");
            }

            @Override
            public void onHideCustomView() {
                hideCustomView();
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture,
                                          android.os.Message resultMsg) {
                toast("Pop-up diblokir");
                blocked++;
                updateStatus("Pop-up diblokir");
                return false;
            }
        });

        web.setDownloadListener(new DownloadListener() {
            public void onDownloadStart(String url, String userAgent, String contentDisposition,
                                        String mimeType, long contentLength) {
                toast("Download tidak dijalankan otomatis di STB");
                updateStatus("Download dicegah: " + url);
            }
        });
    }

    private boolean isStreamingUrl(String url) {
        String lower = url.toLowerCase(Locale.US);
        return lower.contains("googlevideo.com") || lower.contains("youtube.com") ||
                lower.contains("youtube-nocookie.com") || lower.contains("drive.google.com") ||
                lower.contains("dood") || lower.contains(".m3u8") || lower.contains(".mpd") ||
                lower.contains(".mp4") || lower.contains(".webm") || lower.contains(".ts?");
    }

    private boolean isAdUrl(String url) {
        if (isStreamingUrl(url)) return false;
        try {
            String host = Uri.parse(url).getHost();
            if (host == null) return false;
            host = host.toLowerCase(Locale.US);
            for (String ad : AD_HOSTS) {
                if (host.equals(ad) || host.endsWith("." + ad)) return true;
            }
            String lower = url.toLowerCase(Locale.US);
            return lower.contains("/pagead/") || lower.contains("/ads/") ||
                    lower.contains("googlesyndication") || lower.contains("doubleclick") ||
                    lower.contains("popunder") || lower.contains("popads");
        } catch (Exception e) {
            return false;
        }
    }

    private void injectStreamingFix(WebView view) {
        String js = "javascript:(function(){try{var fix=function(){var vs=document.querySelectorAll('video');" +
                "for(var i=0;i<vs.length;i++){vs[i].setAttribute('playsinline','');" +
                "vs[i].setAttribute('webkit-playsinline','');if(!vs[i].getAttribute('preload'))vs[i].setAttribute('preload','metadata');}};" +
                "fix();setInterval(fix,2000);}catch(e){}})()";
        view.loadUrl(js);
    }

    private void injectCosmeticBlock(WebView view) {
        String js = "javascript:(function(){try{var s=document.createElement('style');" +
                "s.innerHTML='.ads,.ad,.advertisement,.banner-ad,[id*=\\\"google_ads\\\"],[class*=\\\"adsbygoogle\\\"]," +
                "[id*=\\\"taboola\\\"],[class*=\\\"taboola\\\"],[id*=\\\"outbrain\\\"],[class*=\\\"outbrain\\\"]{display:none!important}';" +
                "document.head.appendChild(s);}catch(e){}})()";
        view.loadUrl(js);
    }

    private void showHome() {
        if (homeScroll != null) homeScroll.setVisibility(View.VISIBLE);
        homePanel.setVisibility(View.VISIBLE);
        web.setVisibility(View.INVISIBLE);
        cursor.setVisibility(View.GONE);
        address.setText("");
        updateStatus("Beranda");
        homePanel.requestFocus();
    }

    private void loadUrl(String url) {
        if (url != null && (url.contains("kukangjawa") || url.contains("ztr99max"))) {
            try { android.content.Intent i = new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url));
                i.setPackage("com.android.chrome"); startActivity(i); }
            catch (Exception e) {
                try { startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))); }
                catch (Exception e2) { toast("Chrome tidak ditemukan"); }
            }
            toast("Kukang Jawa dibuka di Chrome. Aktifkan DNS anti-iklan: dns.adguard-dns.com");
            return;
        }
        if (homeScroll != null) homeScroll.setVisibility(View.GONE);
        homePanel.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        web.bringToFront();
        address.setText(url);
        web.loadUrl(url);
        web.requestFocus();
        placeCursorCenter();
    }

    private void openAddress(String raw) {
        if (raw == null) return;
        String text = raw.trim();
        if (text.length() == 0) return;
        String url;
        if (text.startsWith("http://") || text.startsWith("https://")) {
            url = text;
        } else if (text.contains(".") && !text.contains(" ")) {
            url = "https://" + text;
        } else {
            url = "https://www.google.com/search?q=" + Uri.encode(text);
        }
        loadUrl(url);
    }

    private void goBack() {
        if (customView != null) {
            hideCustomView();
        } else if (homePanel.getVisibility() == View.VISIBLE) {
            finish();
        } else if (web.canGoBack()) {
            web.goBack();
        } else {
            showHome();
        }
    }

    private void hideCustomView() {
        if (customView != null) {
            root.removeView(customView);
            customView = null;
        }
        if (customCallback != null) {
            customCallback.onCustomViewHidden();
            customCallback = null;
        }
        cursor.setVisibility(View.GONE);
    }

    private void showMenu() {
        final String[] items = new String[]{
                "AdBlock: " + (adBlock ? "ON" : "OFF"),
                "Mode: " + modeName() + " (ketuk untuk ganti)",
                "Kursor remote: " + (cursorMode ? "ON" : "OFF"),
                "Hapus cache & cookie",
                "Cek update sekarang (versi " + CURRENT_VERSION_NAME + ")",
                "Download / install update",
                "Folder download update (custom)",
                "Update otomatis: " + (prefs.getBoolean("auto_update", true) ? "ON" : "OFF"),
                "Beranda",
                "Tentang / batas Android 6"
        };
        new AlertDialog.Builder(this)
                .setTitle("Kukang Browser v" + CURRENT_VERSION_NAME)
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            adBlock = !adBlock;
                            prefs.edit().putBoolean("adblock", adBlock).apply();
                            toast("AdBlock " + (adBlock ? "ON" : "OFF"));
                            if (homePanel.getVisibility() != View.VISIBLE) web.reload();
                        } else if (which == 1) {
                            browserMode = (browserMode + 1) % 3;
                            prefs.edit().putInt("browser_mode", browserMode).apply();
                            applyModeSettings(web.getSettings());
                            if (browserMode == MODE_ANDROID) cursor.setVisibility(View.GONE);
                            toast("Mode " + modeName() + (browserMode == MODE_ANDROID ? " - layout mengikuti Android" : ""));
                            if (homePanel.getVisibility() != View.VISIBLE) web.reload();
                        } else if (which == 2) {
                            cursorMode = !cursorMode;
                            prefs.edit().putBoolean("cursor", cursorMode).apply();
                            if (cursorMode && homePanel.getVisibility() != View.VISIBLE) showCursorBriefly();
                            else cursor.setVisibility(View.GONE);
                            toast("Kursor remote " + (cursorMode ? "ON" : "OFF"));
                        } else if (which == 3) {
                            web.clearCache(true);
                            web.clearHistory();
                            CookieManager.getInstance().removeAllCookies(null);
                            CookieManager.getInstance().flush();
                            blocked = 0;
                            toast("Cache & cookie dibersihkan");
                        } else if (which == 4) {
                            checkForUpdate(true);
                        } else if (which == 5) {
                            showDownloadManager();
                        } else if (which == 6) {
                            showFolderOptions();
                        } else if (which == 7) {
                            boolean next = !prefs.getBoolean("auto_update", true);
                            prefs.edit().putBoolean("auto_update", next).apply();
                            toast("Update otomatis " + (next ? "ON" : "OFF"));
                        } else if (which == 8) {
                            showHome();
                        } else {
                            new AlertDialog.Builder(MainActivity.this)
                                    .setTitle("Kukang Browser v" + CURRENT_VERSION_NAME)
                                    .setMessage("Versi " + CURRENT_VERSION_NAME + " (kode " + CURRENT_VERSION_CODE + "). UI dan AdBlock native, mesin web memakai WebView bawaan Android 6. " +
                                            "Situs modern tertentu bisa putih/error. Iklan di dalam video YouTube tidak bisa diblokir browser biasa.")
                                    .setPositiveButton("OK", null)
                                    .show();
                        }
                        updateStatus("Menu");
                    }
                })
                .show();
    }


    private void checkForUpdate(final boolean manual) {
        if (manual) toast("Mengecek update…");
        new Thread(new Runnable() {
            public void run() {
                try {
                    HttpURLConnection conn = (HttpURLConnection) new URL(UPDATE_URL).openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);
                    conn.setRequestProperty("User-Agent", "KukangBrowser/0.27");
                    int code = conn.getResponseCode();
                    if (code != 200) throw new Exception("HTTP " + code);
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                    reader.close();
                    JSONObject json = new JSONObject(sb.toString());
                    final int versionCode = json.optInt("versionCode", 0);
                    final String versionName = json.optString("versionName", "");
                    final String apkUrl = json.optString("apkUrl", "");
                    final String sha256 = json.optString("sha256", "");
                    final String notes = json.optString("notes", "");
                    runOnUiThread(new Runnable() {
                        public void run() {
                            if (versionCode > CURRENT_VERSION_CODE && apkUrl.length() > 0) {
                                showUpdateDialog(versionName, apkUrl, sha256, notes);
                            } else if (manual) {
                                toast("Sudah versi terbaru: v" + CURRENT_VERSION_NAME);
                                updateStatus("Update: v" + CURRENT_VERSION_NAME + " terbaru");
                            }
                        }
                    });
                } catch (final Exception e) {
                    if (manual) {
                        runOnUiThread(new Runnable() {
                            public void run() {
                                toast("Gagal cek update: " + e.getMessage());
                                updateStatus("Update gagal dicek");
                            }
                        });
                    }
                }
            }
        }).start();
    }

    private void showUpdateDialog(String versionName, final String apkUrl,
                                  final String sha256, String notes) {
        String message = "Versi baru " + versionName + " tersedia. Versi terinstall: " + CURRENT_VERSION_NAME + ".";
        if (notes != null && notes.length() > 0) message += "\n\n" + notes;
        message += "\n\nDownload sekarang? Sesudah selesai, Android akan meminta izin install.";
        new AlertDialog.Builder(this)
                .setTitle("Update Kukang Browser")
                .setMessage(message)
                .setPositiveButton("Download", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        downloadUpdate(apkUrl, sha256);
                    }
                })
                .setNegativeButton("Nanti", null)
                .show();
        updateStatus("Update tersedia: " + versionName);
    }

    private void downloadUpdate(final String apkUrl, String sha256) {
        if (android.os.Build.VERSION.SDK_INT < 29
                && checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 77);
            toast("Izinkan akses penyimpanan, lalu klik Download lagi");
            updateStatus("Butuh izin penyimpanan untuk folder Download");
            return;
        }
        pendingSha256 = sha256 == null ? "" : sha256.trim().toLowerCase(Locale.US);
        prefs.edit().putString("pending_sha256", pendingSha256).apply();
        toast("Update mulai diunduh");
        updateStatus("Mengunduh update\u2026 0%");
        new Thread(new Runnable() {
            public void run() {
                try {
                    File target = updateFile();
                    if (target == null) throw new Exception("folder Download tidak tersedia");
                    File parent = target.getParentFile();
                    if (parent != null && !parent.exists()) parent.mkdirs();
                    File temp = new File(parent, "KukangBrowser-update.apk.part");
                    if (temp.exists()) temp.delete();

                    HttpURLConnection conn = (HttpURLConnection) new URL(apkUrl).openConnection();
                    conn.setConnectTimeout(15000);
                    conn.setReadTimeout(30000);
                    conn.setInstanceFollowRedirects(true);
                    conn.setRequestProperty("User-Agent", "KukangBrowser/" + CURRENT_VERSION_NAME);
                    int code = conn.getResponseCode();
                    if (code != 200) throw new Exception("HTTP " + code);
                    int total = conn.getContentLength();
                    InputStream in = conn.getInputStream();
                    java.io.FileOutputStream out = new java.io.FileOutputStream(temp);
                    MessageDigest digest = MessageDigest.getInstance("SHA-256");
                    byte[] buffer = new byte[16384];
                    long done = 0;
                    int read;
                    int lastPercent = -1;
                    while ((read = in.read(buffer)) > 0) {
                        out.write(buffer, 0, read);
                        digest.update(buffer, 0, read);
                        done += read;
                        if (total > 0) {
                            final int percent = (int) (done * 100 / total);
                            if (percent != lastPercent) {
                                lastPercent = percent;
                                runOnUiThread(new Runnable() {
                                    public void run() {
                                        updateStatus("Mengunduh update\u2026 " + percent + "%");
                                    }
                                });
                            }
                        }
                    }
                    out.flush();
                    out.close();
                    in.close();
                    conn.disconnect();

                    StringBuilder hex = new StringBuilder();
                    for (byte b : digest.digest()) hex.append(String.format("%02x", b));
                    if (pendingSha256.length() == 64 && !pendingSha256.equals(hex.toString())) {
                        temp.delete();
                        throw new Exception("SHA256 tidak cocok, update dibatalkan");
                    }
                    if (target.exists()) target.delete();
                    if (!temp.renameTo(target)) throw new Exception("gagal menyimpan file update");
                    pendingDownloadId = 1;
                    prefs.edit().putLong("pending_download_id", pendingDownloadId).apply();
                    runOnUiThread(new Runnable() {
                        public void run() {
                            updateStatus("Update siap diinstall");
                            showInstallReadyDialog(updateContentUri());
                        }
                    });
                } catch (final Exception e) {
                    runOnUiThread(new Runnable() {
                        public void run() {
                            toast("Update gagal: " + e.getMessage());
                            updateStatus("Update gagal: " + e.getMessage());
                        }
                    });
                }
            }
        }).start();
    }

    private Uri updateContentUri() {
        return Uri.parse("content://id.kukang.browser.updatefile/KukangBrowser-update.apk");
    }

    private void finishUpdateDownload(long downloadId) {
        File file = updateFile();
        if (file != null && file.exists() && file.length() > 0) {
            showInstallReadyDialog(updateContentUri());
        } else {
            toast("File update belum ada, unduh dulu lewat Cek update");
            updateStatus("File update belum ada");
        }
    }

    private File updateFile() {
        String loc = prefs.getString("download_location", "download");
        File dir;
        if ("app".equals(loc)) {
            dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        } else if ("documents".equals(loc)) {
            dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        } else {
            dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        }
        return dir == null ? null : new File(dir, "KukangBrowser-update.apk");
    }

    private void showFolderOptions() {
        final String[] labels = new String[]{
                "Download umum (Download/)",
                "Dokumen (Documents/)",
                "Folder aplikasi (Android/data/...)",
                "Pindah file lama ke Download umum"
        };
        new AlertDialog.Builder(this)
                .setTitle("Folder download update")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 3) {
                            moveOldUpdateToDownload();
                            return;
                        }
                        String value = which == 0 ? "download" : (which == 1 ? "documents" : "app");
                        prefs.edit().putString("download_location", value).apply();
                        toast("Folder update: " + labels[which]);
                        showDownloadManager();
                    }
                })
                .show();
    }

    private void moveOldUpdateToDownload() {
        try {
            File from = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                    "KukangBrowser-update.apk");
            File toDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!toDir.exists()) toDir.mkdirs();
            File to = new File(toDir, "KukangBrowser-update.apk");
            if (!from.exists()) {
                toast("File lama tidak ditemukan");
                return;
            }
            java.io.FileInputStream in = new java.io.FileInputStream(from);
            java.io.FileOutputStream out = new java.io.FileOutputStream(to);
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            out.close();
            prefs.edit().putString("download_location", "download").apply();
            toast("File dipindah ke Download/KukangBrowser-update.apk");
            showDownloadManager();
        } catch (Exception e) {
            toast("Gagal memindah: " + e.getMessage());
        }
    }

    private void showInstallReadyDialog(final Uri apkUri) {
        File file = updateFile();
        String path = file == null ? "folder Download aplikasi" : file.getAbsolutePath();
        new AlertDialog.Builder(this)
                .setTitle("Update siap diinstall")
                .setMessage("File update sudah terunduh dan terverifikasi.\n\nLokasi: " + path)
                .setPositiveButton("Install sekarang", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        installApk(apkUri);
                    }
                })
                .setNegativeButton("Nanti", null)
                .show();
    }

    private void installApk(Uri apkUri) {
        try {
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(apkUri, "application/vnd.android.package-archive");
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(install);
        } catch (Exception e) {
            toast("Tidak bisa membuka installer: " + e.getMessage());
            openAndroidDownloads();
        }
    }

    private void openAndroidDownloads() {
        try {
            startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS));
        } catch (Exception e) {
            toast("Download Manager Android tidak tersedia");
        }
    }

    private void showDownloadManager() {
        File file = updateFile();
        boolean exists = file != null && file.exists();
        String message = exists
                ? "File update ditemukan (" + Math.max(1, file.length() / 1024) + " KB).\n\nLokasi: " + file.getAbsolutePath()
                : "Belum ada file update terunduh. Gunakan Cek update sekarang untuk mengunduh versi baru.";
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Download / install update")
                .setMessage(message)
                .setNeutralButton("Download Manager Android", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        openAndroidDownloads();
                    }
                })
                .setNegativeButton("Tutup", null);
        if (exists) {
            builder.setPositiveButton("Install update", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    promptedDownloadId = -1;
                    finishUpdateDownload(pendingDownloadId);
                }
            });
        }
        builder.show();
    }

    private void checkPendingDownload() {
        // File update dicek lewat menu Download / install update.
    }

    private void updateStatus(String text) {
        if (status == null) return;
        status.setText("🛡 AdBlock " + (adBlock ? "ON" : "OFF") + " · " + blocked +
                " diblokir · " + modeName() + " · " + text);
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private void placeCursorCenter() {
        root.post(new Runnable() {
            public void run() {
                cursorX = root.getWidth() / 2f;
                cursorY = root.getHeight() / 2f;
                moveCursor(0, 0, false);
            }
        });
    }

    private void showCursorBriefly() {
        cursor.setVisibility(View.VISIBLE);
        cursorHandler.removeCallbacks(hideCursorRunnable);
        cursorHandler.postDelayed(hideCursorRunnable, 4000);
    }

    private void moveCursor(float dx, float dy) {
        moveCursor(dx, dy, true);
    }

    private void moveCursor(float dx, float dy, boolean show) {
        int w = Math.max(root.getWidth(), 320);
        int h = Math.max(root.getHeight(), 240);
        cursorX = Math.max(0, Math.min(w - dp(20), cursorX + dx));
        cursorY = Math.max(dp(66), Math.min(h - dp(20), cursorY + dy));
        cursor.setX(cursorX);
        cursor.setY(cursorY);
        if (show && cursorMode && homePanel.getVisibility() != View.VISIBLE && customView == null) {
            showCursorBriefly();
        }
    }

    private void clickCursor() {
        showCursorBriefly();
        float x = cursorX;
        float y = cursorY - dp(getResources().getDisplayMetrics().widthPixels < getResources().getDisplayMetrics().heightPixels ? 112 : 66);
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 80, MotionEvent.ACTION_UP, x, y, 0);
        web.dispatchTouchEvent(down);
        web.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            cursorHandler.removeCallbacks(hideCursorRunnable);
            cursor.setVisibility(View.GONE);
        }
        return super.dispatchTouchEvent(event);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            int code = event.getKeyCode();
            if (code == KeyEvent.KEYCODE_MENU) {
                showMenu();
                return true;
            }
            if (code == KeyEvent.KEYCODE_BACK) {
                goBack();
                return true;
            }
            boolean browsing = homePanel.getVisibility() != View.VISIBLE && customView == null;
            boolean editing = address.hasFocus();
            if (browsing && cursorMode && !editing) {
                float step = event.getRepeatCount() > 4 ? dp(72) : dp(34);
                if (code == KeyEvent.KEYCODE_DPAD_LEFT) { moveCursor(-step, 0); return true; }
                if (code == KeyEvent.KEYCODE_DPAD_RIGHT) { moveCursor(step, 0); return true; }
                if (code == KeyEvent.KEYCODE_DPAD_UP) { moveCursor(0, -step); return true; }
                if (code == KeyEvent.KEYCODE_DPAD_DOWN) { moveCursor(0, step); return true; }
                if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER ||
                        code == KeyEvent.KEYCODE_NUMPAD_ENTER) {
                    clickCursor();
                    return true;
                }
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    protected void onPause() {
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
        checkPendingDownload();
    }

    @Override
    protected void onDestroy() {
        if (updateReceiver != null) {
            try { unregisterReceiver(updateReceiver); } catch (Exception ignored) {}
            updateReceiver = null;
        }
        if (web != null) {
            ViewGroup parent = (ViewGroup) web.getParent();
            if (parent != null) parent.removeView(web);
            web.stopLoading();
            web.destroy();
        }
        super.onDestroy();
    }
}
