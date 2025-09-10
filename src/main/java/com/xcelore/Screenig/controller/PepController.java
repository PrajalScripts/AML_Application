package com.xcelore.Screenig.controller;

import com.xcelore.Screenig.document.PepDocument;
import com.xcelore.Screenig.response.GenericResponse;
import com.xcelore.Screenig.service.impl.PepServiceImpl;
import lombok.RequiredArgsConstructor;
import org.elasticsearch.client.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/pep")

public class PepController {

  @Autowired
  private PepServiceImpl pepService;

    @PostMapping("/save")
    public ResponseEntity<GenericResponse<Void>> savePepData(@RequestBody List<PepDocument> list ){
         GenericResponse<Void> response=pepService.bulkSave(list);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/delete")
    public ResponseEntity<GenericResponse<String>> delete(@RequestBody List<String> list){
        GenericResponse<String> response = pepService.bulkDelete(list);
        return ResponseEntity.ok(response);
    }
}
