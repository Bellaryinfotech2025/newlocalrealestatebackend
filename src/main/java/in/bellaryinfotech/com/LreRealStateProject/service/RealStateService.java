package in.bellaryinfotech.com.LreRealStateProject.service;

import in.bellaryinfotech.com.LreRealStateProject.request.RealStateRequest;
import in.bellaryinfotech.com.LreRealStateProject.response.RealStateResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface RealStateService {

   String  uploadFile(MultipartFile file);

   String  uploadVideo(MultipartFile file);
    RealStateResponse uploadRealStateFile(RealStateRequest request, MultipartFile imageFile, MultipartFile videoFile);

    List<RealStateResponse> getAllRecords();

    RealStateResponse getRecordById(String id);

    boolean deleteFile(String filename);

   void  deleteRealState(String id);
}
