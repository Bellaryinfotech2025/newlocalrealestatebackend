package in.bellaryinfotech.com.LreRealStateProject.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.bellaryinfotech.com.LreRealStateProject.request.RealStateRequest;
import in.bellaryinfotech.com.LreRealStateProject.response.RealStateResponse;
import in.bellaryinfotech.com.LreRealStateProject.service.RealStateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/realstate")
@CrossOrigin("*")
public class RealStateController {

    @Autowired
    private RealStateService realStateService;

    public RealStateController(RealStateService realStateService) {
        this.realStateService = realStateService;
    }

    @PostMapping("/upload")
    public RealStateResponse uploadRealStateFile(
            @RequestPart("realState") String realstateString,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestPart(value = "videoFile", required = false) MultipartFile videoFile) {

        ObjectMapper mapper = new ObjectMapper();
        RealStateRequest realStateRequest;

        try {
            realStateRequest = mapper.readValue(realstateString, RealStateRequest.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Invalid JSON for RealStateRequest", e);
        }

        // Call service to upload both image and video
        return realStateService.uploadRealStateFile(realStateRequest, imageFile, videoFile);
    }

//    fetch all records from database

    @GetMapping
    public List<RealStateResponse> getAllRecords(){
        return realStateService.getAllRecords();
    }

//    fetch record by id

    @GetMapping("/{id}")
    public RealStateResponse getRecordById(@PathVariable String id){
        return realStateService.getRecordById(id);
    }

//    deleting record from database and  aws cloud
    @DeleteMapping("/{id}")
    public void deleteRecordById(@PathVariable String id){
        realStateService.deleteRealState(id);
    }
}
