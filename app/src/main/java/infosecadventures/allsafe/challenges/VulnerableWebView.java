
package infosecadventures.allsafe.challenges;

import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;

import infosecadventures.allsafe.R;
import infosecadventures.allsafe.utils.SnackUtil;

public class VulnerableWebView extends Fragment {

    private static final String ALLOWED_HOST = "infosecadventures.io";

    private boolean isAllowedUrl(String url) {
        if (url == null) {
            return false;
        }

        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme();
        String host = uri.getHost();

        return scheme != null
                && scheme.equalsIgnoreCase("https")
                && host != null
                && (host.equalsIgnoreCase(ALLOWED_HOST)
                || host.toLowerCase(Locale.ROOT)
                .endsWith("." + ALLOWED_HOST));
    }

    private WebResourceResponse blockedResponse() {
        return new WebResourceResponse(
                "text/plain",
                "UTF-8",
                403,
                "Blocked",
                null,
                new ByteArrayInputStream(
                        "Resource blocked".getBytes(StandardCharsets.UTF_8)
                )
        );
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_vulnerable_web_view,
                container,
                false
        );

        TextInputEditText payload = view.findViewById(R.id.payload);
        WebView webView = view.findViewById(R.id.webView);

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(false);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setDomStorageEnabled(false);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.setSafeBrowsingEnabled(true);
        }

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request) {
                return !isAllowedUrl(request.getUrl().toString());
            }

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    String url) {
                return !isAllowedUrl(url);
            }

            @Nullable
            @Override
            public WebResourceResponse shouldInterceptRequest(
                    WebView view,
                    WebResourceRequest request) {

                if (!request.isForMainFrame()
                        && !isAllowedUrl(request.getUrl().toString())) {
                    return blockedResponse();
                }

                return super.shouldInterceptRequest(view, request);
            }
        });

        view.findViewById(R.id.execute).setOnClickListener(v -> {
            String input = Objects.requireNonNull(payload.getText())
                    .toString()
                    .trim();

            if (input.isEmpty()) {
                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "No payload provided!"
                );
                return;
            }

            if (input.regionMatches(true, 0, "https://", 0, 8)) {
                if (isAllowedUrl(input)) {
                    webView.loadUrl(input);
                } else {
                    SnackUtil.INSTANCE.simpleMessage(
                            requireActivity(),
                            "URL not allowed!"
                    );
                }
            } else if (input.matches("(?is).*<[a-z][^>]*>.*")) {
                webView.loadDataWithBaseURL(
                        null,
                        input,
                        "text/html",
                        "UTF-8",
                        null
                );
            } else {
                SnackUtil.INSTANCE.simpleMessage(
                        requireActivity(),
                        "Only HTML content or an authorized HTTPS URL is allowed!"
                );
            }
        });

        return view;
    }

    @Override
    public void onDestroyView() {
        View view = getView();

        if (view != null) {
            WebView webView = view.findViewById(R.id.webView);

            if (webView != null) {
                webView.stopLoading();
                webView.loadUrl("about:blank");
                webView.removeAllViews();
                webView.destroy();
            }
        }

        super.onDestroyView();
    }
}
