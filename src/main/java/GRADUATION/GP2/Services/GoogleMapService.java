package GRADUATION.GP2.Services;

import com.google.api.client.util.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import org.json.JSONObject;
import org.json.JSONArray;


@Service
public class GoogleMapService {
    @Value("${google.maps.api.key}")
    private  String API_KEY ;
    private final String BASE_URL = "https://maps.googleapis.com/maps/api/distancematrix/json";



    public String getDistance(String origin, String destination) {
        RestTemplate restTemplate = new RestTemplate();

        String uri = UriComponentsBuilder.fromHttpUrl(BASE_URL)
                .queryParam("origins", origin)
                .queryParam("destinations", destination)
                .queryParam("mode", "driving")
                .queryParam("key", API_KEY)
                .toUriString();

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(uri, String.class);
            JSONObject json = new JSONObject(response.getBody());

            System.out.println("Distance Matrix API raw response: " + json);

            if (!"OK".equals(json.optString("status"))) {
                System.out.println("API returned status: " + json.optString("status"));
                return "Unavailable";
            }

            JSONObject element = json.getJSONArray("rows")
                    .getJSONObject(0)
                    .getJSONArray("elements")
                    .getJSONObject(0);

            if (!"OK".equals(element.optString("status"))) {
                System.out.println("Element returned status: " + element.optString("status"));
                return "Unavailable";
            }

            return element.getJSONObject("duration").getString("text");

        } catch (Exception e) {
            System.out.println("Error fetching distance: " + e.getMessage());
            return "Unavailable";
        }
    }

}
