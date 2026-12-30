package com.tieedenn.backend.common;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;

public final class HtmlSanitizer {

    private static final String BASE_URI = "http://localhost";

    private static final Safelist SAFELIST = Safelist.relaxed()
            .addTags("h2", "h3", "h4", "span")
            .addAttributes("a", "target")
            .preserveRelativeLinks(true);

    private HtmlSanitizer() {
    }

    public static String sanitize(String html) {
        return html == null ? ""
                : Jsoup.clean(html, BASE_URI, SAFELIST, new Document.OutputSettings());
    }

    public static boolean hasText(String cleanHtml) {
        return cleanHtml != null && !Jsoup.parse(cleanHtml).text().isBlank();
    }
}
