package in.bellaryinfotech.com.LreRealStateProject.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class RealStateEntity {

     @Id
    private String id;

    private String title;


    private String location;

    @Positive(message="price should be positive")
    private double price;

    private String features;

    @Positive(message="areaincents should be positive")
    private double areaincents;

    @Positive(message="arealinsqrt should be positive")
    private double arealinsqrt;

    private String city;



   private double area;

    private String imageUrl;

    private String vedioUrl;
}
