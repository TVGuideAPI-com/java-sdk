// A channel's past schedules from the archive (Archive plan), every page followed.
// Run: TVG_KEY=tvg_archive_... java -cp target/tvguideapi-java-1.0.1.jar examples/ArchiveHistory.java ch_32gwq228 2015-12-24 2015-12-26
// Docs: https://tvguideapi.com/documentation/channels-id-history
import com.tvguideapi.TVGuideAPI;
import java.util.Map;

public class ArchiveHistory {
    public static void main(String[] args) {
        TVGuideAPI tvg = new TVGuideAPI(System.getenv("TVG_KEY"));
        String id = args.length > 0 ? args[0] : "ch_32gwq228";
        Map<String, Object> window = Map.of("from", args.length > 1 ? args[1] : "2015-12-24", "to", args.length > 2 ? args[2] : "2015-12-26");
        for (Map<String, Object> slot : tvg.paginate("/v1/channels/" + id + "/history", window)) {
            System.out.println(slot.get("start") + "  " + slot.get("title"));
        }
    }
}
