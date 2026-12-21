// Football on TV in a country this week, with every channel showing each match.
// Run: TVG_KEY=tvg_live_... java -cp target/tvguideapi-java-1.0.0.jar examples/SportOnTv.java GB football
// Docs: https://tvguideapi.com/documentation/events and https://tvguideapi.com/documentation/events-id-broadcasts
import com.tvguideapi.TVGuideAPI;
import java.util.List;
import java.util.Map;

public class SportOnTv {
    public static void main(String[] args) {
        TVGuideAPI tvg = new TVGuideAPI(System.getenv("TVG_KEY"));
        String cc = args.length > 0 ? args[0] : "GB", sport = args.length > 1 ? args[1] : "football";
        for (Map<String, Object> e : tvg.events(Map.of("country", cc, "sport", sport, "days", 7)).list()) {
            Object ch = e.getOrDefault("channels", e.get("broadcasts"));
            int n = ch instanceof List ? ((List<?>) ch).size() : 0;
            System.out.printf("%s  %-45s %-25s %d channels%n", String.valueOf(e.get("start")).substring(0, 16), e.get("name"), e.getOrDefault("league", ""), n);
        }
    }
}
