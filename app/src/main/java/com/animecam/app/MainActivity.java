package com.animecam.app;
import android.Manifest;import android.app.Activity;import android.os.Bundle;import android.content.pm.PackageManager;import android.webkit.*;import androidx.webkit.WebViewAssetLoader;
public class MainActivity extends Activity {
 WebView web; PermissionRequest pending;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894);getWindow().addFlags(128);
 web=new WebView(this);setContentView(web);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);s.setAllowFileAccess(false);s.setAllowContentAccess(false);
 WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
 web.setWebViewClient(new WebViewClient(){@Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return loader.shouldInterceptRequest(r.getUrl());}@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !"appassets.androidplatform.net".equals(r.getUrl().getHost());}});
 web.setWebChromeClient(new WebChromeClient(){@Override public void onPermissionRequest(PermissionRequest r){runOnUiThread(()->{if(!"appassets.androidplatform.net".equals(r.getOrigin().getHost())||!"https".equals(r.getOrigin().getScheme())){r.deny();return;}boolean camera=false;for(String x:r.getResources())if(x.equals(PermissionRequest.RESOURCE_VIDEO_CAPTURE))camera=true;if(!camera){r.deny();return;}if(checkSelfPermission(Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)r.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});else{pending=r;requestPermissions(new String[]{Manifest.permission.CAMERA},7);}});}});
 web.loadUrl("https://appassets.androidplatform.net/assets/index.html");}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==7&&pending!=null){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)pending.grant(new String[]{PermissionRequest.RESOURCE_VIDEO_CAPTURE});else pending.deny();pending=null;}}
 @Override protected void onStop(){super.onStop();web.evaluateJavascript("window.stopCamera && stopCamera()",null);web.onPause();}
 @Override protected void onResume(){super.onResume();if(web!=null)web.onResume();}
 @Override protected void onDestroy(){web.destroy();super.onDestroy();}
}