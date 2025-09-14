package com.controleacesso.service.image;

import org.opencv.core.Rect;

import java.util.Map;

public class ImageQualityResult {
    private boolean valid;
    private double score;
    private String message;
    private Rect faceRect;
    private Map<String, Double> metrics;
    
    private ImageQualityResult(Builder builder) {
        this.valid = builder.valid;
        this.score = builder.score;
        this.message = builder.message;
        this.faceRect = builder.faceRect;
        this.metrics = builder.metrics;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public boolean isValid() {
        return valid;
    }
    
    public double getScore() {
        return score;
    }
    
    public String getMessage() {
        return message;
    }
    
    public Rect getFaceRect() {
        return faceRect;
    }
    
    public Map<String, Double> getMetrics() {
        return metrics;
    }
    
    public static class Builder {
        private boolean valid;
        private double score;
        private String message;
        private Rect faceRect;
        private Map<String, Double> metrics;
        
        public Builder valid(boolean valid) {
            this.valid = valid;
            return this;
        }
        
        public Builder score(double score) {
            this.score = score;
            return this;
        }
        
        public Builder message(String message) {
            this.message = message;
            return this;
        }
        
        public Builder faceRect(Rect faceRect) {
            this.faceRect = faceRect;
            return this;
        }
        
        public Builder metrics(Map<String, Double> metrics) {
            this.metrics = metrics;
            return this;
        }
        
        public ImageQualityResult build() {
            return new ImageQualityResult(this);
        }
    }
}