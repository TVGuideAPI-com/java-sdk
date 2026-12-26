// Football on TV in a country this week, with every channel that shows each match live.
// Run: TVG_KEY=tvg_live_... java -cp target/tvguideapi-java-1.0.1.jar examples/SportOnTv.java GB football
// Docs: https://tvguideapi.com/documentation/events and https://tvguideapi.com/documentation/events-id-broadcasts
import com.tvguideapi.TVGuideAPI;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SportOnTv {
    public static void main(String[] args) {
        TVGuideAPI tvg = new TVGuideAPI(System.getenv("TVG_KEY"));
        String cc = args.length > 0 ? args[0] : "GB", sport = args.length > 1 ? args[1] : "football";
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Map<String, Object> week = Map.of("country", cc, "sport", sport, "from", today.toString(), "to", today.plusDays(7).toString(), "include", "broadcasts");
        for (Map<String, Object> e : tvg.paginate("/v1/events", week)) {
            Object shown = e.get("broadcasts"), league = e.get("league");
            String live = (shown instanceof List ? (List<?>) shown : List.of()).stream().map(b -> (Map<?, ?>) b)
                .filter(b -> "live".equals(b.get("status"))).map(b -> String.valueOf(b.get("channel_name"))).distinct().collect(Collectors.joining(", "));
            System.out.printf("%s  %-45s %-25s %s%n", String.valueOf(e.get("start")).substring(0, 16), e.get("name"), league instanceof Map ? ((Map<?, ?>) league).get("name") : "", live);
        }
    }
}
