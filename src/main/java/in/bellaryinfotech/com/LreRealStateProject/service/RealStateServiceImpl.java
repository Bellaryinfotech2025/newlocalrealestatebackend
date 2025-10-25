package in.bellaryinfotech.com.LreRealStateProject.service;

import in.bellaryinfotech.com.LreRealStateProject.model.RealStateEntity;
import in.bellaryinfotech.com.LreRealStateProject.repository.RealStateRepository;
import in.bellaryinfotech.com.LreRealStateProject.request.RealStateRequest;
import in.bellaryinfotech.com.LreRealStateProject.response.RealStateResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class RealStateServiceImpl implements RealStateService {

    @Autowired
    private S3Client s3Client;

    @Value("${aws.bucketname}")
    private String bucketName;

    @Autowired
    private RealStateRepository realStateRepository;

    @Override
    public String uploadVideo(MultipartFile file) {
        String fileExtension = file.getOriginalFilename()
                .substring(file.getOriginalFilename().lastIndexOf(".") + 1);
        String key = UUID.randomUUID().toString() + "." + fileExtension;

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName) // ✅ Use injected bucket name
                    .key(key)
                    .acl("public-read")
                    .contentType(file.getContentType())
                    .build();

            PutObjectResponse response = s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));

            if (response.sdkHttpResponse().isSuccessful()) {
                return "https://" + bucketName + ".s3.amazonaws.com/" + key;
            } else {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Video upload failed");
            }

        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred while uploading video", ex);
        }
    }

    @Override
    public String uploadFile(MultipartFile file) {
        String fileExtension = file.getOriginalFilename()
                .substring(file.getOriginalFilename().lastIndexOf(".") + 1);
        String key = UUID.randomUUID().toString() + "." + fileExtension;

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .acl("public-read")
                    .contentType(file.getContentType())
                    .build();

            PutObjectResponse response = s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));

            if (response.sdkHttpResponse().isSuccessful()) {
                return "https://" + bucketName + ".s3.amazonaws.com/" + key;
            } else {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Upload failed");
            }

        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred while uploading file", ex);
        }
    }

//     inserting data into cloud and database
    @Override
    public RealStateResponse uploadRealStateFile(RealStateRequest request, MultipartFile imageFile, MultipartFile videoFile) {
        RealStateEntity entity = convertToEntity(request);

        if (imageFile != null && !imageFile.isEmpty()) {
            String imageUrl = uploadFile(imageFile);
            entity.setImageUrl(imageUrl);
        }

        if (videoFile != null && !videoFile.isEmpty()) {
            String videoUrl = uploadVideo(videoFile);
            entity.setVedioUrl(videoUrl);
        }

        entity = realStateRepository.save(entity);
        return convertToResponse(entity);
    }


    private RealStateEntity convertToEntity(RealStateRequest request) {
        return RealStateEntity.builder()
                .id(UUID.randomUUID().toString())
                .title(request.getTitle())
                .areaincents(request.getAreaincents())
                .arealinsqrt(request.getArealinsqrt())
                .price(request.getPrice())
                .features(request.getFeatures())
                .city(request.getCity())
                .area(request.getArea())
                .location(request.getLocation())
                .build();
    }

    private RealStateResponse convertToResponse(RealStateEntity entity) {
        return RealStateResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .areaincents(entity.getAreaincents())
                .arealinsqrt(entity.getArealinsqrt())
                .price(entity.getPrice())
                .features(entity.getFeatures())
                .city(entity.getCity())
                .imageUrl(entity.getImageUrl())
                .vedioUrl(entity.getVedioUrl())
                .area(entity.getArea())
                .location(entity.getLocation())
                .build();
    }


//     fetching all records from database


    @Override
    public List<RealStateResponse> getAllRecords() {

                    List<RealStateEntity>realstateentity=realStateRepository.findAll();

                  return  realstateentity.stream().map(this::convertToResponse).toList();

    }
// fetch record by id
    @Override
    public RealStateResponse getRecordById(String id) {

        RealStateEntity realstateentity=realStateRepository.findById(id).orElseThrow(()->new RuntimeException("Record not found"));


        return convertToResponse(realstateentity);
    }

    //Helper method to delete a file from AWS S3
    @Override
    public boolean deleteFile(String filename) {
        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(filename)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
            System.out.println("Deleted file from S3: " + filename);
            return true;

        } catch (Exception e) {
            System.err.println("Failed to delete file from S3: " + filename + " | " + e.getMessage());
            return false;
        }
    }

    //  Main method to delete RealState record (image + video + DB record)
    @Override
    public void deleteRealState(String id) {
        // Step 1: Fetch record by ID
        RealStateResponse realStateResponse = getRecordById(id);

        if (realStateResponse == null) {
            throw new RuntimeException("Record not found with ID: " + id);
        }

        // Step 2: Extract filenames from URLs
        String imageUrl = realStateResponse.getImageUrl();
        String videoUrl = realStateResponse.getVedioUrl();

        String imageFilename = null;
        String videoFilename = null;

        if (imageUrl != null && !imageUrl.isEmpty()) {
            imageFilename = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
        }

        if (videoUrl != null && !videoUrl.isEmpty()) {
            videoFilename = videoUrl.substring(videoUrl.lastIndexOf("/") + 1);
        }

//       Delete files from S3
        boolean imageDeleted = true;
        boolean videoDeleted = true;

        if (imageFilename != null) {
            imageDeleted = deleteFile(imageFilename);
        }

        if (videoFilename != null) {
            videoDeleted = deleteFile(videoFilename);
        }

//         Step 4: Delete DB record only if both deletions succeed
        if (imageDeleted && videoDeleted) {
            realStateRepository.deleteById(realStateResponse.getId());
            System.out.println("Successfully deleted record with ID: " + id);
        } else {
            throw new RuntimeException("File deletion failed — record not removed from database.");
        }
    }

}
