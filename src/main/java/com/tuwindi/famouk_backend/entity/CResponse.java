package com.tuwindi.famouk_backend.entity;

import java.util.List;

// public class CResponse {
//     private String httpStatus;
//     private HeadImage headImage;
//     private String message;
//      public CResponse(String httpStatus, String message){
//         this.httpStatus = httpStatus;
//         this.message = message;
//      }
//      public CResponse(String message, HeadImage headImage){
//         this.message = message;
//         this.headImage = headImage;
//      }

//      public static CResponse success(String msg) {
//         return new CResponse("success", msg);
//     }
//     public static CResponse error(String msg) {
//         return new CResponse("failed", msg);
//     }

//     public static Object success(String message, HeadImage headImage) {
//         return new CResponse(message,headImage);
//     }
// }

public class CResponse {
    private String httpStatus;
    private HeadImage headImage;
    private List<HeadImage> headImages;
    private String message;

    public CResponse() {}

    public CResponse(String httpStatus, String message){
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public CResponse(String message, HeadImage headImage){
        this.message = message;
        this.headImage = headImage;
    }
    public CResponse(String message, List<HeadImage> headImages){
        this.message = message;
        this.headImages = headImages;
    }

    // ✅ Ajoute ces getters et setters :
    public String getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(String httpStatus) {
        this.httpStatus = httpStatus;
    }

    public HeadImage getHeadImage() {
        return headImage;
    }

    public void setHeadImage(HeadImage headImage) {
        this.headImage = headImage;
    }

   public List<HeadImage> getHeadImages() {
    return headImages;
}

public void setHeadImages(List<HeadImage> headImages) {
    this.headImages = headImages;
}

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // ✅ Méthodes utilitaires
    public static CResponse success(String msg) {
        return new CResponse("success", msg);
    }

    public static CResponse error(String msg) {
        return new CResponse("failed", msg);
    }

    public static CResponse success(String message, HeadImage headImage) {
        return new CResponse(message, headImage);
    }

    public static  CResponse success(String message, List<HeadImage> headImages) {
        return new CResponse(message, headImages);
    }
}
