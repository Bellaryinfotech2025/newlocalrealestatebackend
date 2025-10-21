package in.bellaryinfotech.com.LreRealStateProject.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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

    private double price;

    private String features;

    private double areaincents;

    private double arealinsqrt;

    private String city;



    private String imageUrl;

    private String vedioUrl;
}
