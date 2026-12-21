// What is on now on every channel in a country, in one call.
// Run (Java 11+, from the repository root after mvn package):
//   TVG_KEY=tvg_live_... java -cp target/tvguideapi-java-1.0.0.jar examples/WhatsOnNow.java GB
// Docs: https://tvguideapi.com/documentation/countries-country-now
import com.tvguideapi.TVGuideAPI;
import java.util.Map;

public class WhatsOnNow {
    public static void main(String[] args) {
        TVGuideAPI tvg = new TVGuideAPI(System.getenv("TVG_KEY"));
        for (Map<String, Object> row : tvg.countryNow(args.length > 0 ? args[0] : "GB").list()) {
            Map<?, ?> now = (Map<?, ?>) row.get("now");
            if (now == null) continue;
            Map<?, ?> next = (Map<?, ?>) row.get("next");
            System.out.printf("%-28s %-40s then %s%n", row.getOrDefault("name", row.get("channel")), now.get("title"), next == null ? "" : next.get("title"));
        }
    }
}
