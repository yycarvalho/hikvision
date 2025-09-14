package com.controleacesso.service.image;

import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class ImageQualityService {
    
    private static final Logger logger = LoggerFactory.getLogger(ImageQualityService.class);
    
    @Value("${image-quality.min-score:0.7}")
    private double minScore;
    
    @Value("${image-quality.face-size-threshold:0.1}")
    private double faceSizeThreshold;
    
    @Value("${image-quality.eye-open-threshold:0.5}")
    private double eyeOpenThreshold;
    
    @Value("${image-quality.pose-threshold:30.0}")
    private double poseThreshold;
    
    @Value("${image-quality.blur-threshold:0.3}")
    private double blurThreshold;
    
    static {
        // Carregar biblioteca OpenCV
        nu.pattern.OpenCV.loadShared();
    }
    
    public ImageQualityResult assessImageQuality(String base64Image) {
        try {
            // Decodificar imagem base64
            byte[] imageBytes = Base64.getDecoder().decode(base64Image);
            Mat image = Imgcodecs.imdecode(new MatOfByte(imageBytes), Imgcodecs.IMREAD_COLOR);
            
            if (image.empty()) {
                return ImageQualityResult.builder()
                        .valid(false)
                        .score(0.0)
                        .message("Imagem inválida ou corrompida")
                        .build();
            }
            
            // Detectar face
            Rect faceRect = detectFace(image);
            if (faceRect == null) {
                return ImageQualityResult.builder()
                        .valid(false)
                        .score(0.0)
                        .message("Nenhuma face detectada na imagem")
                        .build();
            }
            
            // Extrair região da face
            Mat faceImage = new Mat(image, faceRect);
            
            // Calcular métricas de qualidade
            Map<String, Double> metrics = new HashMap<>();
            
            // 1. Tamanho da face
            double faceSizeScore = calculateFaceSizeScore(faceImage, image);
            metrics.put("faceSize", faceSizeScore);
            
            // 2. Iluminação
            double lightingScore = calculateLightingScore(faceImage);
            metrics.put("lighting", lightingScore);
            
            // 3. Nitidez/Blur
            double sharpnessScore = calculateSharpnessScore(faceImage);
            metrics.put("sharpness", sharpnessScore);
            
            // 4. Pose (orientação da face)
            double poseScore = calculatePoseScore(faceImage);
            metrics.put("pose", poseScore);
            
            // 5. Olhos abertos
            double eyeOpenScore = calculateEyeOpenScore(faceImage);
            metrics.put("eyeOpen", eyeOpenScore);
            
            // 6. Centralização
            double centeringScore = calculateCenteringScore(faceRect, image);
            metrics.put("centering", centeringScore);
            
            // Calcular score geral (média ponderada)
            double overallScore = calculateOverallScore(metrics);
            
            boolean isValid = overallScore >= minScore && 
                            faceSizeScore >= faceSizeThreshold &&
                            sharpnessScore >= blurThreshold &&
                            poseScore >= (1.0 - poseThreshold / 90.0) &&
                            eyeOpenScore >= eyeOpenThreshold;
            
            return ImageQualityResult.builder()
                    .valid(isValid)
                    .score(overallScore)
                    .faceRect(faceRect)
                    .metrics(metrics)
                    .message(isValid ? "Imagem aprovada" : "Imagem rejeitada - qualidade insuficiente")
                    .build();
                    
        } catch (Exception e) {
            logger.error("Erro ao processar imagem: {}", e.getMessage(), e);
            return ImageQualityResult.builder()
                    .valid(false)
                    .score(0.0)
                    .message("Erro ao processar imagem: " + e.getMessage())
                    .build();
        }
    }
    
    private Rect detectFace(Mat image) {
        try {
            // Carregar classificador de face (Haar Cascade)
            CascadeClassifier faceDetector = new CascadeClassifier();
            String cascadePath = getClass().getResource("/haarcascades/haarcascade_frontalface_alt.xml").getPath();
            
            if (!faceDetector.load(cascadePath)) {
                // Fallback para detecção simples baseada em contornos
                return detectFaceByContours(image);
            }
            
            MatOfRect faceDetections = new MatOfRect();
            faceDetector.detectMultiScale(image, faceDetections);
            
            Rect[] faces = faceDetections.toArray();
            if (faces.length > 0) {
                // Retornar a maior face detectada
                Rect largestFace = faces[0];
                for (Rect face : faces) {
                    if (face.area() > largestFace.area()) {
                        largestFace = face;
                    }
                }
                return largestFace;
            }
            
            return null;
        } catch (Exception e) {
            logger.warn("Erro na detecção de face com Haar Cascade, usando método alternativo: {}", e.getMessage());
            return detectFaceByContours(image);
        }
    }
    
    private Rect detectFaceByContours(Mat image) {
        // Implementação simplificada de detecção de face baseada em contornos
        Mat gray = new Mat();
        Imgproc.cvtColor(image, gray, Imgproc.COLOR_BGR2GRAY);
        
        Mat blurred = new Mat();
        Imgproc.GaussianBlur(gray, blurred, new Size(5, 5), 0);
        
        Mat edges = new Mat();
        Imgproc.Canny(blurred, edges, 50, 150);
        
        // Buscar contornos
        Mat hierarchy = new Mat();
        MatOfPoint contours = new MatOfPoint();
        Imgproc.findContours(edges, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);
        
        // Encontrar o maior contorno retangular (aproximação de face)
        double maxArea = 0;
        Rect bestRect = null;
        
        for (int i = 0; i < contours.total(); i++) {
            MatOfPoint contour = new MatOfPoint();
            contours.get(i, 0, contour.toArray());
            
            Rect rect = Imgproc.boundingRect(contour);
            double area = rect.area();
            
            // Verificar se o retângulo tem proporções razoáveis para uma face
            double aspectRatio = (double) rect.width / rect.height;
            if (area > maxArea && aspectRatio > 0.7 && aspectRatio < 1.4) {
                maxArea = area;
                bestRect = rect;
            }
        }
        
        return bestRect;
    }
    
    private double calculateFaceSizeScore(Mat faceImage, Mat originalImage) {
        double faceArea = faceImage.rows() * faceImage.cols();
        double imageArea = originalImage.rows() * originalImage.cols();
        double faceRatio = faceArea / imageArea;
        
        // Score baseado na proporção da face na imagem
        if (faceRatio >= 0.15) return 1.0;
        if (faceRatio >= 0.10) return 0.8;
        if (faceRatio >= 0.05) return 0.6;
        return 0.3;
    }
    
    private double calculateLightingScore(Mat faceImage) {
        Mat gray = new Mat();
        Imgproc.cvtColor(faceImage, gray, Imgproc.COLOR_BGR2GRAY);
        
        Scalar mean = Core.mean(gray);
        double brightness = mean.val[0] / 255.0;
        
        // Score baseado na iluminação (ideal entre 0.3 e 0.7)
        if (brightness >= 0.3 && brightness <= 0.7) return 1.0;
        if (brightness >= 0.2 && brightness <= 0.8) return 0.8;
        if (brightness >= 0.1 && brightness <= 0.9) return 0.6;
        return 0.3;
    }
    
    private double calculateSharpnessScore(Mat faceImage) {
        Mat gray = new Mat();
        Imgproc.cvtColor(faceImage, gray, Imgproc.COLOR_BGR2GRAY);
        
        Mat laplacian = new Mat();
        Imgproc.Laplacian(gray, laplacian, CvType.CV_64F);
        
        MatOfDouble mean = new MatOfDouble();
        MatOfDouble stddev = new MatOfDouble();
        Core.meanStdDev(laplacian, mean, stddev);
        
        double sharpness = stddev.get(0, 0)[0];
        
        // Normalizar score de nitidez
        if (sharpness >= 100) return 1.0;
        if (sharpness >= 50) return 0.8;
        if (sharpness >= 25) return 0.6;
        return 0.3;
    }
    
    private double calculatePoseScore(Mat faceImage) {
        // Implementação simplificada - verificar simetria da face
        Mat gray = new Mat();
        Imgproc.cvtColor(faceImage, gray, Imgproc.COLOR_BGR2GRAY);
        
        // Dividir face ao meio e comparar simetria
        int midX = faceImage.cols() / 2;
        Mat leftHalf = new Mat(gray, new Rect(0, 0, midX, faceImage.rows()));
        Mat rightHalf = new Mat(gray, new Rect(midX, 0, faceImage.cols() - midX, faceImage.rows()));
        
        // Espelhar metade direita para comparação
        Mat rightHalfFlipped = new Mat();
        Core.flip(rightHalf, rightHalfFlipped, 1);
        
        // Redimensionar para mesma dimensão
        if (leftHalf.cols() != rightHalfFlipped.cols()) {
            Imgproc.resize(rightHalfFlipped, rightHalfFlipped, new Size(leftHalf.cols(), leftHalf.rows()));
        }
        
        // Calcular diferença
        Mat diff = new Mat();
        Core.absdiff(leftHalf, rightHalfFlipped, diff);
        
        Scalar meanDiff = Core.mean(diff);
        double symmetry = 1.0 - (meanDiff.val[0] / 255.0);
        
        return Math.max(0.0, Math.min(1.0, symmetry));
    }
    
    private double calculateEyeOpenScore(Mat faceImage) {
        // Implementação simplificada - detectar olhos baseado em intensidade
        Mat gray = new Mat();
        Imgproc.cvtColor(faceImage, gray, Imgproc.COLOR_BGR2GRAY);
        
        // Região dos olhos (parte superior da face)
        int eyeRegionHeight = faceImage.rows() / 3;
        Mat eyeRegion = new Mat(gray, new Rect(0, 0, faceImage.cols(), eyeRegionHeight));
        
        // Aplicar threshold para detectar olhos (regiões escuras)
        Mat thresh = new Mat();
        Imgproc.threshold(eyeRegion, thresh, 100, 255, Imgproc.THRESH_BINARY_INV);
        
        // Contar pixels escuros (olhos)
        int darkPixels = Core.countNonZero(thresh);
        double eyeRatio = (double) darkPixels / (eyeRegion.rows() * eyeRegion.cols());
        
        // Score baseado na presença de olhos
        if (eyeRatio >= 0.05 && eyeRatio <= 0.15) return 1.0;
        if (eyeRatio >= 0.03 && eyeRatio <= 0.20) return 0.8;
        if (eyeRatio >= 0.01 && eyeRatio <= 0.25) return 0.6;
        return 0.3;
    }
    
    private double calculateCenteringScore(Rect faceRect, Mat image) {
        int imageCenterX = image.cols() / 2;
        int imageCenterY = image.rows() / 2;
        
        int faceCenterX = faceRect.x + faceRect.width / 2;
        int faceCenterY = faceRect.y + faceRect.height / 2;
        
        double distanceX = Math.abs(faceCenterX - imageCenterX);
        double distanceY = Math.abs(faceCenterY - imageCenterY);
        
        double maxDistanceX = image.cols() * 0.3;
        double maxDistanceY = image.rows() * 0.3;
        
        double scoreX = Math.max(0.0, 1.0 - (distanceX / maxDistanceX));
        double scoreY = Math.max(0.0, 1.0 - (distanceY / maxDistanceY));
        
        return (scoreX + scoreY) / 2.0;
    }
    
    private double calculateOverallScore(Map<String, Double> metrics) {
        // Pesos para cada métrica
        double faceSizeWeight = 0.2;
        double lightingWeight = 0.15;
        double sharpnessWeight = 0.25;
        double poseWeight = 0.2;
        double eyeOpenWeight = 0.15;
        double centeringWeight = 0.05;
        
        return metrics.getOrDefault("faceSize", 0.0) * faceSizeWeight +
               metrics.getOrDefault("lighting", 0.0) * lightingWeight +
               metrics.getOrDefault("sharpness", 0.0) * sharpnessWeight +
               metrics.getOrDefault("pose", 0.0) * poseWeight +
               metrics.getOrDefault("eyeOpen", 0.0) * eyeOpenWeight +
               metrics.getOrDefault("centering", 0.0) * centeringWeight;
    }
}