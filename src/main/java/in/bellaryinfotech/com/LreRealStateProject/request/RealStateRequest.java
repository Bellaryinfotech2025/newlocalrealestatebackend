package in.bellaryinfotech.com.LreRealStateProject.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RealStateRequest {

    private String title;

    private double price;

    private String location;

    private String features;

    private double areaincents;

    private double arealinsqrt;

    private String city;

    private double area;



}
