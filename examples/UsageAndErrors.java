// Your plan, what is left of it, and how each error comes back.
// Docs: https://tvguideapi.com/documentation/me and https://tvguideapi.com/documentation/usage
import com.tvguideapi.ApiException;
import com.tvguideapi.Response;
import com.tvguideapi.TVGuideAPI;

public class UsageAndErrors {
    public static void main(String[] args) {
        TVGuideAPI tvg = new TVGuideAPI(System.getenv("TVG_KEY"));
        try {
            Response u = tvg.usage();
            System.out.println("Left this minute: " + u.rateLimitRemaining() + ", left in the quota: " + u.quotaRemaining());
            tvg.countryNow("GB");
        } catch (ApiException.Authentication e) {
            System.out.println("Key missing or not valid: https://tvguideapi.com/account");
        } catch (ApiException.UpgradeRequired e) {
            System.out.println("Today and the days ahead need a paid plan: https://tvguideapi.com/pricing");
        } catch (ApiException.RateLimit e) {
            System.out.println("Slow down, try again in " + e.retryAfter() + " s");
        } catch (ApiException e) {
            System.out.println(e.code() + ": " + e.getMessage());
        }
    }
}
