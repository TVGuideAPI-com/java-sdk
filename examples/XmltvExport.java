// A whole country as an XMLTV file for Kodi, Plex, Jellyfin, TiviMate or any IPTV player.
// Run: TVG_KEY=tvg_live_... java -cp target/tvguideapi-java-1.0.1.jar examples/XmltvExport.java GB guide.xml
// Docs: https://tvguideapi.com/documentation/xmltv
import com.tvguideapi.TVGuideAPI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

public class XmltvExport {
    public static void main(String[] args) throws Exception {
        TVGuideAPI tvg = TVGuideAPI.builder().apiKey(System.getenv("TVG_KEY")).timeout(Duration.ofMinutes(2)).build();
        String xml = tvg.xmltv(Map.of("country", args.length > 0 ? args[0] : "GB", "days", 7));
        Files.writeString(Path.of(args.length > 1 ? args[1] : "guide.xml"), xml);
        System.out.println("Saved " + xml.length() + " characters");
    }
}
