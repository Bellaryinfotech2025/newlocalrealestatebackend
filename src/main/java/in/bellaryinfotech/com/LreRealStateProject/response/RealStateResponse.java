package in.bellaryinfotech.com.LreRealStateProject.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RealStateResponse {

    private String title;

    private double price;


    private String location;

    private String features;

    private double areaincents;

    private double arealinsqrt;

    private String city;

    private String id;

    private String imageUrl;

    private String vedioUrl;


    private double area;
}
