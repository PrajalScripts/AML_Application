//package com.xcelore.Screenig.service.impl;
//
//import com.xcelore.Screenig.config.WeaviateClient;
//import com.xcelore.Screenig.document.PepDocument;
//import org.springframework.stereotype.Service;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Service
//
//public class WeaviateService {
//
//    private final WeaviateClient weaviateClient;
//
//    public WeaviateService(WeaviateClient weaviateClient) {
//        this.weaviateClient = weaviateClient;
//    }
//
//    public String addPep(PepDocument pep) {
//        return weaviateClient.addObject("PEP", convertToMap(pep));
//    }
//
//    public void updatePep(String objectId, PepDocument pep) {
//        weaviateClient.updateObject(objectId, convertToMap(pep));
//    }
//
//    public void deletePep(String objectId) {
//        weaviateClient.deleteObject(objectId);
//    }
//
//    private Map<String, Object> convertToMap(PepDocument pep) {
//        Map<String, Object> map = new HashMap<>();
//        map.put("pepId", pep.getPepId());
//        map.put("name", pep.getName());
//        map.put("shortName", pep.getShortName());
//        map.put("designation", pep.getDesignation());
//        map.put("party", pep.getParty());
//        map.put("birthDate", pep.getBirthDate());
//        map.put("gender", pep.getGender());
//        map.put("imageUrl", pep.getImageUrl());
//        map.put("father", pep.getFather());
//        map.put("mother", pep.getMother());
//        map.put("spouse", pep.getSpouse());
//        map.put("relatives", pep.getRelatives());
//        map.put("source", pep.getSource());
//        return map;
//    }
//}
