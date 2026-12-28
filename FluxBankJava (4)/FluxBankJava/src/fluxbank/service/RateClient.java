package fluxbank.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Downloads today's rates (units per 1 USD) from exchangerate-api.com. */
public final class RateClient {
    private static final String ADDRESS = "https://open.er-api.com/v6/latest/USD";

    private RateClient() { }

    public static Map<String, BigDecimal> download() {
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(ADDRESS).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(8000);
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream body = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n = in.read(buffer); n >= 0; n = in.read(buffer)) body.write(buffer, 0, n);
                return parse(body.toString("UTF-8"));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not download rates. Check your internet connection.", e);
        }
    }

    static Map<String, BigDecimal> parse(String json) {
        Matcher block = Pattern.compile("\"rates\"\\s*:\\s*\\{([^}]*)}").matcher(json);
        if (!block.find()) throw new IllegalStateException("The rate service sent an unexpected reply.");
        Map<String, BigDecimal> rates = new LinkedHashMap<>();
        Matcher pair = Pattern.compile("\"([A-Z]{3})\"\\s*:\\s*([0-9]+(\\.[0-9]+)?([eE][+-]?[0-9]+)?)")
                .matcher(block.group(1));
        while (pair.find()) {
            BigDecimal rate = new BigDecimal(pair.group(2)).setScale(6, RoundingMode.HALF_UP);
            if (rate.signum() > 0) rates.put(pair.group(1), rate);
        }
        return rates;
    }
}
