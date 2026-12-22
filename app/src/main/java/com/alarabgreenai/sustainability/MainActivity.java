package com.alarabgreenai.sustainability;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.view.WindowInsets;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Collections;

public class MainActivity extends Activity {
    private static final String HOST = "app.alarabgreenai.local";
    private static final String HOME = "https://" + HOST + "/index.html";
    private static final int SAVE_CSV = 305;
    private static final Set<String> ASSETS = new HashSet<>(Arrays.asList("index.html","style.css","app.js","privacy.html"));
    private WebView web;
    private String pendingCsv;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(18,61,54));
        web = new WebView(this);
        root.addView(web, new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);
        // Account for edge-to-edge enforcement and keyboard on recent Android versions.
        root.setOnApplyWindowInsetsListener((v,insets)->{
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(bars.left,bars.top,bars.right,bars.bottom);
            } else {
                v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        root.requestApplyInsets();
        WebSettings ws=web.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setAllowFileAccess(false);
        ws.setAllowContentAccess(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        ws.setSupportMultipleWindows(false);
        ws.setJavaScriptCanOpenWindowsAutomatically(false);
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new AppBridge(), "AndroidApp");
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest req) {
                Uri u=req.getUrl();
                if (!isLocal(u)) return blocked();
                String path=u.getPath();
                String file=path==null||!path.startsWith("/")?"":path.substring(1);
                if (!ASSETS.contains(file)) return blocked();
                String mime=file.endsWith(".html")?"text/html":file.endsWith(".js")?"application/javascript":"text/css";
                try {return new WebResourceResponse(mime,"UTF-8",200,"OK",Collections.singletonMap("Cache-Control","no-store"),getAssets().open(file));}
                catch(IOException ex){return blocked();}
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest req) {
                Uri u=req.getUrl();
                if(isLocal(u)) return false;
                // Never load remote sites in the WebView with the JavaScript bridge.
                if(req.isForMainFrame() && "https".equalsIgnoreCase(u.getScheme())) {
                    try {startActivity(new Intent(Intent.ACTION_VIEW,u));}
                    catch(ActivityNotFoundException e){toast("No web browser is available.");}
                }
                return true;
            }
        });
        if(saved!=null) pendingCsv=saved.getString("pendingCsv");
        if(saved==null||web.restoreState(saved)==null) web.loadUrl(HOME);
    }

    private boolean isLocal(Uri u){return u!=null && "https".equalsIgnoreCase(u.getScheme()) && HOST.equalsIgnoreCase(u.getHost()) && (u.getPort()==-1||u.getPort()==443);}
    private WebResourceResponse blocked(){return new WebResourceResponse("text/plain","UTF-8",404,"Not Found",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
    private void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putString("pendingCsv",pendingCsv);web.saveState(out);}

    private class AppBridge {
        @JavascriptInterface public void printReport(){
            runOnUiThread(()->{
                if(web.getUrl()==null||!isLocal(Uri.parse(web.getUrl())))return;
                try {
                    PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);
                    if(pm!=null)pm.print("VERDAXIS GLOBAL Assessment",web.createPrintDocumentAdapter("VERDAXIS GLOBAL Assessment"),new PrintAttributes.Builder().build());
                } catch(RuntimeException e){toast("Printing is not available on this device.");}
            });
        }
        @JavascriptInterface public void exportCsv(String report){
            if(report==null||report.length()>1_000_000)return;
            runOnUiThread(()->{
                if(web.getUrl()==null||!isLocal(Uri.parse(web.getUrl())))return;
                pendingCsv=report;
                Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.setType("text/csv");intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.putExtra(Intent.EXTRA_TITLE,"Verdaxis-Global-Assessment.csv");
                try{startActivityForResult(intent,SAVE_CSV);}
                catch(ActivityNotFoundException ex){pendingCsv=null;toast("No file picker is available.");}
            });
        }
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=SAVE_CSV)return;
        String report=pendingCsv;pendingCsv=null;
        if(result!=RESULT_OK||data==null||data.getData()==null||report==null)return;
        try(OutputStream out=getContentResolver().openOutputStream(data.getData())){
            if(out==null)throw new IOException("No output stream");
            out.write(("\uFEFF"+report).getBytes(StandardCharsets.UTF_8));
            toast("CSV saved / تم حفظ التقرير");
        }catch(IOException|SecurityException e){toast("Unable to save CSV / تعذّر حفظ التقرير");}
    }
    @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
    @Override protected void onDestroy(){web.removeJavascriptInterface("AndroidApp");web.destroy();super.onDestroy();}
}
